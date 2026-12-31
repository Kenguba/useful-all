// xyzt-kv-backup: C++ KV 备份服务，LevelDB(LSM) 存储，key=id_时间戳
#include <leveldb/db.h>
#include <leveldb/write_batch.h>
#include <arpa/inet.h>
#include <netdb.h>
#include <netinet/in.h>
#include <sys/socket.h>
#include <sys/stat.h>
#include <sys/time.h>
#include <unistd.h>
#include <openssl/crypto.h>
#include <openssl/hmac.h>
#include <openssl/sha.h>
#include <openssl/ssl.h>
#include <algorithm>
#include <cctype>
#include <chrono>
#include <cstdlib>
#include <cstring>
#include <iostream>
#include <string>
#include <thread>
#include <vector>
#include <map>
#include <mutex>
#include <shared_mutex>
#include <cmath>

static std::string SIGNING_KEY, BASE_DIR = "/data";
static std::string MAIL_API_BASE = "https://mail-api.jpedu.asia";
static std::string MAIL_SCHEME, MAIL_HOST, MAIL_PORT, MAIL_PREFIX;
static bool ALLOW_INSECURE_LOCAL_MAIL_API = false;
static long long TOKEN_TTL_SEC = 86400;
static long long INTRO_CACHE_TTL_SEC = 60;
static int INTRO_TIMEOUT_SEC = 4;
// app 隔离：一个 app 一个 LevelDB 目录 BASE_DIR/<app>，各自动态字典与锁
struct Ctx {
  std::string name; leveldb::DB* ldb = nullptr;
  std::map<std::string,int> dynKeyId_, dynValId_, keyCnt_, valCnt_;
  std::map<int,std::string> dynKeyStr_, dynValStr_;
  int lowK_ = 127, lowV_ = 127, highK_ = 128, highV_ = 128;
  bool healthy = true, ro = false;
  std::shared_mutex mu;
};
static std::map<std::string, Ctx*> apps;
static std::mutex appsMu;
static thread_local Ctx* cur = nullptr;
#define db (cur->ldb)
#define dynKeyId (cur->dynKeyId_)
#define dynValId (cur->dynValId_)
#define keyCnt (cur->keyCnt_)
#define valCnt (cur->valCnt_)
#define dynKeyStr (cur->dynKeyStr_)
#define dynValStr (cur->dynValStr_)
#define lowK (cur->lowK_)
#define lowV (cur->lowV_)
#define highK (cur->highK_)
#define highV (cur->highV_)
#define dictHealthy (cur->healthy)
#define dictRo (cur->ro)

static std::string jesc(const std::string& s) {
  std::string o;
  for (unsigned char c : s) {
    switch (c) {
      case '"': o += "\\\""; break;
      case '\\': o += "\\\\"; break;
      case '\n': o += "\\n"; break;
      case '\r': o += "\\r"; break;
      case '\t': o += "\\t"; break;
      default:
        if (c < 0x20) { char b[8]; snprintf(b, 8, "\\u%04x", c); o += b; }
        else o += c;
    }
  }
  return o;
}
// 取 JSON 字符串字段值（支持转义与 \uXXXX 基本面）
static bool jget(const std::string& j, const std::string& key, std::string& out) {
  std::string pat = "\"" + key + "\"";
  size_t p = j.find(pat);
  if (p == std::string::npos) return false;
  p = j.find(':', p + pat.size());
  if (p == std::string::npos) return false;
  p = j.find('"', p);
  if (p == std::string::npos) return false;
  out.clear();
  for (size_t i = p + 1; i < j.size(); i++) {
    char c = j[i];
    if (c == '"') return true;
    if (c == '\\' && i + 1 < j.size()) {
      char e = j[++i];
      if (e == 'n') out += '\n';
      else if (e == 'r') out += '\r';
      else if (e == 't') out += '\t';
      else if (e == 'u' && i + 4 < j.size()) {
        unsigned cp = strtoul(j.substr(i + 1, 4).c_str(), nullptr, 16);
        i += 4;
        if (cp >= 0xD800 && cp <= 0xDBFF && j.compare(i + 1, 2, "\\u") == 0) {
          unsigned lo = strtoul(j.substr(i + 3, 4).c_str(), nullptr, 16);
          cp = 0x10000 + ((cp - 0xD800) << 10) + (lo - 0xDC00);
          i += 6;
        }
        if (cp < 0x80) out += (char)cp;
        else if (cp < 0x800) { out += (char)(0xC0 | cp >> 6); out += (char)(0x80 | (cp & 63)); }
        else if (cp < 0x10000) { out += (char)(0xE0 | cp >> 12); out += (char)(0x80 | ((cp >> 6) & 63)); out += (char)(0x80 | (cp & 63)); }
        else { out += (char)(0xF0 | cp >> 18); out += (char)(0x80 | ((cp >> 12) & 63)); out += (char)(0x80 | ((cp >> 6) & 63)); out += (char)(0x80 | (cp & 63)); }
      } else out += e;
    } else out += c;
  }
  return false;
}
static std::string qget(const std::string& q, const std::string& k) {
  size_t p = q.find(k + "=");
  if (p == std::string::npos) return "";
  p += k.size() + 1;
  size_t e = q.find('&', p);
  std::string v = q.substr(p, e == std::string::npos ? e : e - p), o;
  for (size_t i = 0; i < v.size(); i++) {
    if (v[i] == '%' && i + 2 < v.size()) { o += (char)strtoul(v.substr(i + 1, 2).c_str(), nullptr, 16); i += 2; }
    else if (v[i] == '+') o += ' ';
    else o += v[i];
  }
  return o;
}
static bool validApp(const std::string& a) {
  if (a.empty() || a.size() > 32) return false;
  for (size_t i = 0; i < a.size(); i++) {
    char c = a[i];
    if (!((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || (c == '-' && i))) return false;
  }
  return true;
}
static bool validId(const std::string& id) {
  if (id.empty() || id.size() > 128) return false;
  for (char c : id) if (!(isalnum((unsigned char)c) || c == '-' || c == '.' || c == '@')) return false;
  return true;
}
static long long nowMs() {
  return std::chrono::duration_cast<std::chrono::milliseconds>(
      std::chrono::system_clock::now().time_since_epoch()).count();
}
static std::vector<std::pair<std::string, std::string>> scanId(const std::string& id) {
  std::vector<std::pair<std::string, std::string>> r;
  std::string pre = id + "_";
  leveldb::Iterator* it = db->NewIterator(leveldb::ReadOptions());
  for (it->Seek(pre); it->Valid() && it->key().starts_with(pre); it->Next())
    r.emplace_back(it->key().ToString(), it->value().ToString());
  delete it;
  return r;
}
// ---- protobuf 线格式编码（服务端，客户端无感）----
// 已知键名/枚举值走映射编号，未知字段原样保存；解析失败回退原文。
// 容灾插槽：副本辈分（代次）0 = 假备份空操作，以后接真机器升代次。
static int REPLICA_GEN = 0;
static void replicaSlot(const std::string&, const std::string&) {
  if (REPLICA_GEN == 0) return;  // 假备份：插槽先走一遍，不真复制
  // 以后有机器时在此接真副本复制
}
static const char* KEY_DICT[] = {"schemaVersion","ui","pages","backup","notifications","data",
  "themeMode","defaultMailView","pageSize","drawerMode","drawerRatios","full_page","overlay",
  "push","swipeLinePercent","drawerSensitivity","springZeta","springOmega",
  "accountsPanelExpanded","predictiveBack","cloudBackupUrl","defaultEnabled",
  "swipeLinePercents","accounts", nullptr};
static const char* VAL_DICT[] = {"SYSTEM","LIGHT","DARK","HTML","TEXT","full_page","overlay",
  "push","https://api.mail.jpedu.asia/kv-backup", nullptr};
static constexpr size_t SK = sizeof(KEY_DICT)/sizeof(*KEY_DICT) - 1, SV = sizeof(VAL_DICT)/sizeof(*VAL_DICT) - 1;
static constexpr int MID = 100000;
static int hFl(size_t S) { return (int)S + 17 > 128 ? (int)S + 17 : 128; }
static int dictId(const char** d, const std::string& s) {
  for (int i = 0; d[i]; i++) if (s == d[i]) return i + 1;
  return 0;
}
static void putVarint(std::string& o, unsigned long long v) {
  while (true) { unsigned char b = v & 127; v >>= 7;
    if (v) o += (char)(b | 128); else { o += (char)b; return; } }
}
static bool getVarint(const std::string& s, size_t& p, unsigned long long& v) {
  v = 0; int sh = 0;
  while (p < s.size()) { unsigned char b = s[p++]; v |= (unsigned long long)(b & 127) << sh;
    if (!(b & 128)) return true; sh += 7; if (sh > 63) return false; }
  return false;
}
static bool parseTs(const std::string& k, unsigned long long& t) {
  size_t u = k.rfind('_'); if (u == std::string::npos || u + 1 >= k.size()) return false;
  char* e = nullptr; t = strtoull(k.c_str() + u + 1, &e, 10); return e && !*e;
}
static std::string readDef(const std::string& id) {
  std::string r; if (!db->Get({}, "d:" + id, &r).ok() || r.empty()) return "";
  unsigned long long t = 0;
  if (r.find('_') != std::string::npos) {
    if (parseTs(r, t)) { std::string d; putVarint(d, t); db->Put({}, "d:" + id, d); }
    return r;
  }
  size_t p = 0; return getVarint(r, p, t) && p == r.size() ? id + "_" + std::to_string(t) : "";
}
// 动态短码v2：保底1..32、动态127向下，差<8扩16并原子迁移
static std::string serDict() {
  std::string o;
  auto put = [&](char t, const std::string& s, unsigned long long n) {
    o += t; putVarint(o, s.size()); o += s; putVarint(o, n); };
  for (auto& kv : dynKeyId) put('K', kv.first, kv.second);
  for (auto& kv : dynValId) put('V', kv.first, kv.second);
  return o;
}
static bool saveDict() { leveldb::WriteOptions wo; wo.sync = true; return db->Put(wo, "__dict__", serDict()).ok(); }
static void loadDict() {
  std::string s; auto st = db->Get({}, "__dict__", &s);
  lowK = lowV = 127; highK = highV = 128;
  if (st.IsNotFound()) return;
  if (!st.ok()) { dictHealthy = false; return; }
  std::map<std::string,int> dk, dv, kc, vc; std::map<int,std::string> dks, dvs;
  bool ok = true, hN = false, hM = false; size_t p = 0;
  while (p < s.size()) {
    char t = s[p++]; unsigned long long l = 0, n = 0;
    if (!getVarint(s, p, l) || l > s.size() - p) { ok = false; break; }
    std::string x = s.substr(p, (size_t)l); p += (size_t)l;
    if (!getVarint(s, p, n)) { ok = false; break; }
    if (t == 'K' || t == 'V') {
      auto& m = t == 'K' ? dk : dv; auto& r = t == 'K' ? dks : dvs;
      if (x.empty() || x.size() > 128 || !n || n > MID || m.size() >= 10000 || m.count(x) || r.count((int)n)) ok = false;
      else { m[x] = (int)n; r[(int)n] = x; }
    } else if (t == 'k' || t == 'v') {
      auto& c = t == 'k' ? kc : vc;
      if (x.empty() || x.size() > 128 || n > 0x7fffffffULL) ok = false; else if (c.size() < 4096) c[x] = (int)n;
    } else if ((t == 'N' || t == 'M') && x.empty() && n >= 1 && n <= MID + 1) {
      bool& h = t == 'N' ? hN : hM; if (h) ok = false; else h = true;
    } else ok = false;
    if (!ok) break;
  }
  if (!ok || p != s.size()) {
    long long ms = nowMs();
    for (int i = 0;; i++) {
      std::string q = "__dict_corrupt_" + std::to_string(ms) + "_" + std::to_string(i) + "__", z;
      if (!db->Get({}, q, &z).ok()) { db->Put({}, q, s); break; }
    }
    dynKeyId={}; dynValId={}; dynKeyStr={}; dynValStr={}; keyCnt={}; valCnt={}; dictHealthy=false; return;
  }
  for (auto& kv : dk) kc.erase(kv.first);
  for (auto& kv : dv) vc.erase(kv.first);
  dynKeyId.swap(dk); dynValId.swap(dv); dynKeyStr.swap(dks); dynValStr.swap(dvs);
  keyCnt.swap(kc); valCnt.swap(vc);
}
static bool dictStr(unsigned long long id, const char** st, size_t S, const std::map<int,std::string>& dS, std::string& o) {
  if (!id || id > MID) return false;
  auto it = dS.find((int)id);
  if (it != dS.end()) { o = it->second; return true; }
  return id <= S ? (o = st[id - 1], true) : false;
}
static int keyIdOf(const std::string& s) {
  int id = dictId(KEY_DICT, s); if (id) return id;
  auto it = dynKeyId.find(s); return it == dynKeyId.end() ? 0 : it->second;
}
static int valIdOf(const std::string& s) {
  int id = dictId(VAL_DICT, s); if (id) return id;
  auto it = dynValId.find(s); return it == dynValId.end() ? 0 : it->second;
}
static int allocDyn(size_t S, const std::map<int,std::string>& dS, int& lo, int& hi) {
  int fl = S <= 24 ? 33 : (int)S + 17;
  while (lo >= fl && dS.count(lo)) lo--;
  if (lo >= fl) return lo--;
  int hf = hFl(S); if (hi < hf) hi = hf;
  while (hi <= MID && dS.count(hi)) hi++;
  return hi <= MID ? hi++ : 0;
}
static bool learnDict(const std::vector<std::string>& keys,
                      const std::vector<std::string>& vals) {
  std::vector<std::pair<std::string,int>> aK, aV; int oLK=lowK, oLV=lowV, oHK=highK, oHV=highV;
  auto step = [&](const std::vector<std::string>& ws, const char** st, size_t S, auto& dI, auto& dS, auto& cnt, int& lo, int& hi, auto& a) {
    for (auto& w : ws) {
      if (w.empty() || w.size() > 128 || dictId(st, w) || dI.count(w)) continue;
      auto it = cnt.find(w);
      if (it == cnt.end()) { if (cnt.size() >= 4096) continue; it = cnt.emplace(w, 0).first; }
      if (++it->second >= 3 && dI.size() < 10000) {
        if (int id = allocDyn(S, dS, lo, hi)) { dI[w] = id; dS[id] = w; a.push_back({w, id}); }
      }
    }
  };
  step(keys, KEY_DICT, SK, dynKeyId, dynKeyStr, keyCnt, lowK, highK, aK);
  step(vals, VAL_DICT, SV, dynValId, dynValStr, valCnt, lowV, highV, aV);
  if (aK.empty() && aV.empty()) return true;
  if (!saveDict()) {
    for (auto& p : aK) { dynKeyId.erase(p.first); dynKeyStr.erase(p.second); }
    for (auto& p : aV) { dynValId.erase(p.first); dynValStr.erase(p.second); }
    lowK=oLK; lowV=oLV; highK=oHK; highV=oHV; return false;
  }
  for (auto& p : aK) keyCnt.erase(p.first);
  for (auto& p : aV) valCnt.erase(p.first);
  return true;
}
struct JParser {
  const std::string& s; size_t p = 0; bool ok = true;
  std::vector<std::string>* collectKeys = nullptr;
  std::vector<std::string>* collectVals = nullptr;
  void ws() { while (p < s.size() && (s[p]==' '||s[p]=='\n'||s[p]=='\r'||s[p]=='\t')) p++; }
  bool eat(char c) { ws(); if (p < s.size() && s[p] == c) { p++; return true; } return false; }
  std::string str() {
    std::string o; if (!eat('"')) { ok = false; return o; }
    while (p < s.size()) { char c = s[p++];
      if (c == '"') return o;
      if (c == '\\' && p < s.size()) { char e = s[p++];
        if (e=='n') o+='\n'; else if (e=='r') o+='\r'; else if (e=='t') o+='\t';
        else if (e=='b') o+='\b'; else if (e=='f') o+='\f';
        else if (e=='u' && p+4<=s.size()) {
          unsigned cp = strtoul(s.substr(p,4).c_str(),nullptr,16); p+=4;
          if (cp>=0xD800&&cp<=0xDBFF&&s.compare(p,2,"\\u")==0) {
            unsigned lo=strtoul(s.substr(p+2,4).c_str(),nullptr,16); p+=6;
            cp=0x10000+((cp-0xD800)<<10)+(lo-0xDC00); }
          if (cp<0x80) o+=(char)cp;
          else if (cp<0x800){o+=(char)(0xC0|cp>>6);o+=(char)(0x80|(cp&63));}
          else if (cp<0x10000){o+=(char)(0xE0|cp>>12);o+=(char)(0x80|((cp>>6)&63));o+=(char)(0x80|(cp&63));}
          else{o+=(char)(0xF0|cp>>18);o+=(char)(0x80|((cp>>12)&63));o+=(char)(0x80|((cp>>6)&63));o+=(char)(0x80|(cp&63));}
        } else o += e;
      } else o += c; }
    ok = false; return o;
  }
  void value(std::string& o) {
    ws(); if (p >= s.size()) { ok = false; return; }
    char c = s[p];
    if (c == '{') { p++; std::string body;
      if (!eat('}')) while (true) {
        std::string k = str(); if (!ok || !eat(':')) { ok = false; return; }
        if (collectKeys) collectKeys->push_back(k);
        int id = keyIdOf(k); putVarint(body, id);
        if (!id) { putVarint(body, k.size()); body += k; }
        value(body); if (!ok) return;
        if (eat(',')) continue; if (eat('}')) break; ok = false; return; }
      putVarint(o, (1<<3)|2); putVarint(o, body.size()); o += body;
    } else if (c == '[') { p++; std::string body;
      if (!eat(']')) while (true) { value(body); if (!ok) return;
        if (eat(',')) continue; if (eat(']')) break; ok = false; return; }
      putVarint(o, (2<<3)|2); putVarint(o, body.size()); o += body;
    } else if (c == '"') { std::string v = str(); if (!ok) return;
      if (collectVals) collectVals->push_back(v);
      int id = valIdOf(v);
      if (id) { putVarint(o, 4<<3); putVarint(o, id); }
      else { putVarint(o, (3<<3)|2); putVarint(o, v.size()); o += v; }
    } else if (s.compare(p,4,"true")==0) { p+=4; putVarint(o,7<<3); putVarint(o,1); }
    else if (s.compare(p,5,"false")==0) { p+=5; putVarint(o,7<<3); putVarint(o,0); }
    else if (s.compare(p,4,"null")==0) { p+=4; putVarint(o,8<<3); putVarint(o,0); }
    else { size_t st = p;
      while (p<s.size() && strchr("-+0123456789.eE", s[p])) p++;
      std::string num = s.substr(st, p-st);
      if (num.empty()) { ok = false; return; }
      if (num.find_first_of(".eE") == std::string::npos) {
        long long v = strtoll(num.c_str(), nullptr, 10);
        putVarint(o, 5<<3); putVarint(o, (unsigned long long)((v<<1) ^ (v>>63)));
      } else { double d = strtod(num.c_str(), nullptr);
        putVarint(o, (6<<3)|1); o.append((char*)&d, 8); }
    }
  }
};
static std::string encodeSchema(const std::string&, bool&);
static bool decodeSchema(const std::string&, std::string&);
static bool encodeValue(const std::string& data, std::string& out, bool learn = true) {
  if (learn) {
    std::vector<std::string> keys, vals;
    JParser jp{data}; jp.collectKeys = &keys; jp.collectVals = &vals;
    std::string dummy; jp.value(dummy); jp.ws();
    if (!jp.ok || jp.p != data.size()) { out = data; return true; }
    if (!learnDict(keys, vals)) return false;
  }
  bool sok = false; std::string sch;
  if (cur->name == "jmail") sch = encodeSchema(data, sok);
  JParser jp{data}; std::string body; jp.value(body); jp.ws();
  if (!jp.ok || jp.p != data.size()) { out = data; return true; }
  std::string gen = std::string("\x02", 1) + body;
  out = (sok && sch.size() < gen.size()) ? sch : gen; return true;
}
static bool decodeInto(const std::string& s, size_t& p, size_t end, std::string& o);
static bool decodeValue(const std::string& s, std::string& out) {
  if (!s.empty() && s[0] == '\x03') return decodeSchema(s, out);
  if (s.empty() || (s[0] != '\x01' && s[0] != '\x02')) { out = s; return true; }
  size_t p = 1; std::string o;
  if (!decodeInto(s, p, s.size(), o) || p != s.size()) return false;
  out = o; return true;
}
static bool decodeInto(const std::string& s, size_t& p, size_t end, std::string& o) {
  unsigned long long tag; if (!getVarint(s, p, tag)) return false;
  int field = tag >> 3, wire = tag & 7; unsigned long long v;
  if (field == 1 && wire == 2) { if (!getVarint(s,p,v) || v > end - p) return false;
    size_t e = p + v; o += '{'; bool first = true;
    while (p < e) { unsigned long long kid; if (!getVarint(s,p,kid)) return false;
      std::string k;
      if (kid) { if (!dictStr(kid, KEY_DICT, SK, dynKeyStr, k)) return false; }
      else { unsigned long long kl; if (!getVarint(s,p,kl) || kl > e - p) return false;
        k = s.substr(p, kl); p += kl; }
      if (!first) o += ','; first = false;
      o += '"'; o += jesc(k); o += "\":";
      if (!decodeInto(s, p, e, o)) return false; }
    o += '}'; return p == e;
  }
  if (field == 2 && wire == 2) { if (!getVarint(s,p,v) || v > end - p) return false;
    size_t e = p + v; o += '['; bool first = true;
    while (p < e) { if (!first) o += ','; first = false;
      if (!decodeInto(s, p, e, o)) return false; }
    o += ']'; return p == e;
  }
  if (field == 3 && wire == 2) { if (!getVarint(s,p,v) || v > end - p) return false;
    o += '"'; o += jesc(s.substr(p, v)); o += '"'; p += v; return true; }
  if (field == 4 && wire == 0) { if (!getVarint(s,p,v) || !v) return false;
    std::string str;
    if (!dictStr(v, VAL_DICT, SV, dynValStr, str)) return false;
    o += '"'; o += jesc(str); o += '"'; return true; }
  if (field == 5 && wire == 0) { if (!getVarint(s,p,v)) return false;
    long long n = (long long)(v >> 1) ^ -(long long)(v & 1);
    o += std::to_string(n); return true; }
  if (field == 6 && wire == 1) { if (p+8 > end) return false;
    double d; memcpy(&d, s.data()+p, 8); p += 8;
    char b[40]; snprintf(b, 40, "%.15g", d); o += b; return true; }
  if (field == 7 && wire == 0) { if (!getVarint(s,p,v)) return false;
    o += v ? "true" : "false"; return true; }
  if (field == 8 && wire == 0) { if (!getVarint(s,p,v)) return false;
    o += "null"; return true; }
  return false;
}
static bool decodeDedup(const std::string&, const std::string&, std::string&);
static std::string storedToData(const std::string& key, const std::string& v) {
  std::string o;
  if (!v.empty() && v[0] == '\x04') return decodeDedup(key, v, o) ? o : v;
  return decodeValue(v, o) ? o : v;
}
// ---- 结构优化档 v3：已知设置字段扁平编号、默认值省略、小数缩放 ----
// 未知字段保留通用编码，不丢数据；解码时补回默认值。
struct JVal {
  int type = 0; //0 null 1 bool 2 int 3 double 4 string 5 array 6 object
  bool b = false; long long i = 0; double d = 0; std::string s;
  std::vector<JVal> a;
  std::vector<std::pair<std::string,JVal>> o;
  JVal* find(const std::string& k) {
    for (auto& kv : o) if (kv.first == k) return &kv.second;
    return nullptr;
  }
};
struct TParser {
  const std::string& s; size_t p = 0; bool ok = true;
  void ws() { while (p<s.size() && strchr(" \n\r\t",s[p])) p++; }
  bool eat(char c) { ws(); if (p<s.size()&&s[p]==c){p++;return true;} return false; }
  std::string str() { JParser jp{s}; jp.p = p; std::string o = jp.str();
    p = jp.p; ok = jp.ok; return o; }
  JVal value() {
    ws(); JVal v; if (p>=s.size()){ok=false;return v;}
    char c=s[p];
    if (c=='{'){p++;v.type=6;if(!eat('}'))while(true){
      std::string k=str(); if(!ok||!eat(':')){ok=false;return v;}
      v.o.push_back({k,value()}); if(!ok)return v;
      if(eat(','))continue; if(eat('}'))break; ok=false;return v;}}
    else if(c=='['){p++;v.type=5;if(!eat(']'))while(true){
      v.a.push_back(value()); if(!ok)return v;
      if(eat(','))continue; if(eat(']'))break; ok=false;return v;}}
    else if(c=='"'){v.type=4;v.s=str();}
    else if(s.compare(p,4,"true")==0){p+=4;v.type=1;v.b=true;}
    else if(s.compare(p,5,"false")==0){p+=5;v.type=1;}
    else if(s.compare(p,4,"null")==0){p+=4;v.type=0;}
    else{size_t st=p;while(p<s.size()&&strchr("-+0123456789.eE",s[p]))p++;
      std::string n=s.substr(st,p-st); if(n.empty()){ok=false;return v;}
      if(n.find_first_of(".eE")==std::string::npos){v.type=2;v.i=strtoll(n.c_str(),nullptr,10);}
      else{v.type=3;v.d=strtod(n.c_str(),nullptr);}}
    return v;
  }
};
static void treeGeneric(const JVal& v, std::string& o) {
  if (v.type==6){std::string body;
    for(auto&kv:v.o){int id=keyIdOf(kv.first);putVarint(body,id);
      if(!id){putVarint(body,kv.first.size());body+=kv.first;}
      treeGeneric(kv.second,body);}
    putVarint(o,(1<<3)|2);putVarint(o,body.size());o+=body;}
  else if(v.type==5){std::string body;
    for(auto&e:v.a)treeGeneric(e,body);
    putVarint(o,(2<<3)|2);putVarint(o,body.size());o+=body;}
  else if(v.type==4){int id=valIdOf(v.s);
    if(id){putVarint(o,4<<3);putVarint(o,id);}
    else{putVarint(o,(3<<3)|2);putVarint(o,v.s.size());o+=v.s;}}
  else if(v.type==2){putVarint(o,5<<3);
    putVarint(o,(unsigned long long)((v.i<<1)^(v.i>>63)));}
  else if(v.type==3){putVarint(o,(6<<3)|1);o.append((char*)&v.d,8);}
  else if(v.type==1){putVarint(o,7<<3);putVarint(o,v.b?1:0);}
  else{putVarint(o,8<<3);putVarint(o,0);}
}
static std::string treeJson(const JVal& v) {
  if(v.type==6){std::string o="{";bool f=true;
    for(auto&kv:v.o){if(!f)o+=',';f=false;o+='"';o+=jesc(kv.first);o+="\":";o+=treeJson(kv.second);}
    return o+'}';}
  if(v.type==5){std::string o="[";bool f=true;
    for(auto&e:v.a){if(!f)o+=',';f=false;o+=treeJson(e);}return o+']';}
  if(v.type==4)return '"'+jesc(v.s)+'"';
  if(v.type==2)return std::to_string(v.i);
  if(v.type==3){char b[40];snprintf(b,40,"%.15g",v.d);return b;}
  if(v.type==1)return v.b?"true":"false";
  return "null";
}
struct SchemaField{const char* sec;const char* key;const char* sub;int kind;const char* defS;long long defI;};
static const SchemaField SCHEMA[]={
 {"","schemaVersion","",2,"",1},
 {"ui","themeMode","",4,"SYSTEM",0},{"ui","defaultMailView","",4,"HTML",0},
 {"ui","pageSize","",2,"",20},{"ui","drawerMode","",4,"full_page",0},
 {"ui","drawerRatios","full_page",2,"",100},{"ui","drawerRatios","overlay",2,"",90},
 {"ui","drawerRatios","push",2,"",90},{"ui","swipeLinePercent","",2,"",30},
 {"ui","drawerSensitivity","",2,"",50},{"ui","springZeta","",3,"",88},
 {"ui","springOmega","",3,"",71},{"ui","accountsPanelExpanded","",1,"",0},
 {"ui","predictiveBack","",1,"",1},
 {"backup","cloudBackupUrl","",4,"https://api.mail.jpedu.asia/kv-backup",0},
 {"notifications","defaultEnabled","",1,"",1},
 {"ui","drawerCloseZonePercent","",2,"",0},
 {"","exportedAt","",2,"",0},
};
static JVal* schemaPtr(JVal& root,const SchemaField& f,bool create){
  JVal* node=&root;
  auto get=[&](JVal* n,const char* k)->JVal*{
    JVal* r=n->find(k); if(r||!create)return r;
    n->o.push_back({k,JVal{}}); return &n->o.back().second;};
  if(f.sec[0]){node=get(node,f.sec);if(!node)return nullptr;
    if(create&&node->type==0)node->type=6; if(node->type!=6)return nullptr;}
  node=get(node,f.key); if(!node)return nullptr;
  if(f.sub[0]){if(create&&node->type==0)node->type=6;
    if(node->type!=6)return nullptr; node=get(node,f.sub);}
  return node;
}
static void eraseSchema(JVal& root,const SchemaField& f){
  JVal* node=&root;
  if(f.sec[0]){node=node->find(f.sec);if(!node||node->type!=6)return;}
  if(f.sub[0]){node=node->find(f.key);if(!node||node->type!=6)return;
    for(size_t i=0;i<node->o.size();i++)if(node->o[i].first==f.sub){
      node->o.erase(node->o.begin()+i);return;}return;}
  for(size_t i=0;i<node->o.size();i++)if(node->o[i].first==f.key){
    node->o.erase(node->o.begin()+i);return;}
}
static bool pruneEmpty(JVal& v){
  if(v.type!=6)return false;
  for(size_t i=0;i<v.o.size();){
    if(pruneEmpty(v.o[i].second))v.o.erase(v.o.begin()+i);else i++;}
  return v.o.empty();
}
static std::string encodeSchema(const std::string& data,bool& okOut){
  TParser tp{data}; JVal root=tp.value(); tp.ws();
  okOut=tp.ok&&tp.p==data.size()&&root.type==6;
  if(!okOut)return data;
  std::string o("\x03",1);
  for(int idx=0;idx<18;idx++){
    auto&f=SCHEMA[idx]; JVal* v=schemaPtr(root,f,false);
    if(!v)continue;
    bool isDef=false; unsigned long long enc=0; bool can=true;
    if(f.kind==4&&v->type==4){isDef=v->s==f.defS;
      int id=valIdOf(v->s);
      if(id)enc=id; else can=false;}
    else if(f.kind==2&&v->type==2){isDef=v->i==f.defI;
      enc=(unsigned long long)((v->i<<1)^(v->i>>63));}
    else if(f.kind==1&&v->type==1){isDef=(v->b?1:0)==f.defI;enc=v->b?1:0;}
    else if(f.kind==3&&(v->type==3||v->type==2)){
      double d=v->type==3?v->d:(double)v->i;
      double mul=idx==10?100.0:10.0;
      long long scaled=llround(d*mul);
      isDef=scaled==f.defI;
      enc=(unsigned long long)((scaled<<1)^(scaled>>63));}
    else can=false;
    if(!can)continue;
    eraseSchema(root,f);
    if(!isDef){putVarint(o,(idx+1)<<3);putVarint(o,enc);}
  }
  pruneEmpty(root);
  if(!root.o.empty()){
    std::string body; treeGeneric(root,body);
    putVarint(o,(100<<3)|2);putVarint(o,body.size());o+=body;
  }
  return o;
}
static void mergeTree(JVal& dst,JVal& src){
  if(dst.type==6&&src.type==6){
    for(auto&kv:src.o){JVal* d=dst.find(kv.first);
      if(d)mergeTree(*d,kv.second);else dst.o.push_back(kv);}
  }else dst=src;
}
static bool decodeSchema(const std::string& s,std::string& out){
  JVal root; root.type=6;
  for(int idx=0;idx<18;idx++){
    auto&f=SCHEMA[idx]; JVal* v=schemaPtr(root,f,true);
    v->type=f.kind;
    if(f.kind==4)v->s=f.defS;
    else if(f.kind==1)v->b=f.defI!=0;
    else if(f.kind==3)v->d=f.defI/(idx==10?100.0:10.0);
    else v->i=f.defI;
  }
  // 补齐空分区
  for(const char* sec:{"pages","data"}){
    if(!root.find(sec)){JVal e;e.type=6;root.o.push_back({sec,e});}}
  if(auto* pg=root.find("pages");pg&&!pg->find("swipeLinePercents")){
    JVal e;e.type=6;pg->o.push_back({"swipeLinePercents",e});}
  if(auto* nt=root.find("notifications");nt&&!nt->find("accounts")){
    JVal e;e.type=6;nt->o.push_back({"accounts",e});}
  size_t p=1;
  while(p<s.size()){
    unsigned long long tag; if(!getVarint(s,p,tag))return false;
    int field=tag>>3,wire=tag&7; unsigned long long v;
    if(field>=1&&field<=18&&wire==0){
      if(!getVarint(s,p,v))return false;
      auto&f=SCHEMA[field-1]; JVal* node=schemaPtr(root,f,true);
      node->type=f.kind;
      if(f.kind==4){
        if(!v)return false;
        if(!dictStr(v,VAL_DICT,SV,dynValStr,node->s))return false;
      }else if(f.kind==1)node->b=v!=0;
      else if(f.kind==3){long long n=(long long)(v>>1)^-(long long)(v&1);
        node->d=n/(field-1==10?100.0:10.0);}
      else node->i=(long long)(v>>1)^-(long long)(v&1);
    }else if(field==100&&wire==2){
      if(!getVarint(s,p,v)||v>s.size()-p)return false;
      std::string sub("\x02",1); sub+=s.substr(p,v); p+=v;
      std::string js; if(!decodeValue(sub,js))return false;
      TParser tp{js}; JVal extra=tp.value();
      if(!tp.ok)return false;
      mergeTree(root,extra);
    }else return false;
  }
  out=treeJson(root); return true;
}
// ---- 去重档 v4：内容与上一条相同（仅 exportedAt 不同）只存标记 ----
static std::string stripExported(const std::string& enc) {
  if (enc.empty() || enc[0] != '\x03') return enc;
  std::string o("\x03", 1); size_t p = 1;
  while (p < enc.size()) {
    size_t start = p; unsigned long long tag, v;
    if (!getVarint(enc, p, tag)) return enc;
    int field = tag >> 3, wire = tag & 7;
    if (wire == 0) { if (!getVarint(enc, p, v)) return enc; }
    else if (wire == 2) { if (!getVarint(enc, p, v) || v > enc.size() - p) return enc; p += v; }
    else return enc;
    if (field != 18) o += enc.substr(start, p - start);
  }
  return o;
}
static long long exportedAtOf(const std::string& data) {
  TParser tp{data}; JVal root = tp.value();
  if (!tp.ok || root.type != 6) return 0;
  JVal* v = root.find("exportedAt");
  return (v && v->type == 2) ? v->i : 0;
}
static bool prevBase(const std::string& id, const std::string& b, std::string& pv) {
  std::string pre = id + "_";
  leveldb::Iterator* it = db->NewIterator({});
  it->Seek(b); if (it->Valid()) it->Prev(); else it->SeekToLast();
  while (it->Valid() && it->key().starts_with(pre)) {
    pv = it->value().ToString();
    if (pv.empty() || pv[0] != '\x04') { delete it; return true; }
    it->Prev();
  }
  delete it; return false;
}
static std::string dedupEncode(const std::string& id, const std::string& data,
                               const std::string& enc) {
  std::string pv; bool ok = false;
  if (enc.empty() || enc[0] != '\x03' || !prevBase(id, id + "`", pv)) return enc;
  std::string pe = encodeSchema(storedToData("", pv), ok);
  if (!ok || stripExported(pe) != stripExported(enc)) return enc;
  long long at = exportedAtOf(data);
  std::string o("\x04", 1);
  putVarint(o, (unsigned long long)((at << 1) ^ (at >> 63)));
  return o;
}
static bool decodeDedup(const std::string& key, const std::string& val,
                        std::string& out) {
  size_t p = 1, us = key.rfind('_'); unsigned long long v; std::string pv;
  if (!getVarint(val, p, v) || us == std::string::npos || !prevBase(key.substr(0, us), key, pv)) return false;
  long long at = (long long)(v >> 1) ^ -(long long)(v & 1);
  TParser tp{storedToData("", pv)}; JVal root = tp.value();
  if (!tp.ok || root.type != 6) return false;
  JVal* e = root.find("exportedAt");
  if (e) { e->type = 2; e->i = at; }
  else { JVal nv; nv.type = 2; nv.i = at; root.o.push_back({"exportedAt", nv}); }
  out = treeJson(root);
  return true;
}
static bool ensureGapLocked() {
  auto need = [](size_t S, const std::map<int,std::string>& dS) { return !dS.empty() && dS.begin()->first - (int)S - 1 < 8; };
  if (!need(SK, dynKeyStr) && !need(SV, dynValStr)) return true;
  auto nKI = dynKeyId, nVI = dynValId; auto nKS = dynKeyStr, nVS = dynValStr;
  int nHK = highK, nHV = highV;
  auto mv = [&](size_t S, auto& nI, auto& nS, int& hi) {
    if (!need(S, nS)) return true;
    std::vector<int> ids;
    for (auto& kv : nS) { if (kv.first > (int)S + 16) break; ids.push_back(kv.first); }
    int hf = hFl(S); if (hi < hf) hi = hf;
    for (int id : ids) {
      while (hi <= MID && nS.count(hi)) hi++;
      if (hi > MID) return false;
      std::string w = nS[id]; nS.erase(id); nI[w] = hi; nS[hi++] = w;
    }
    return true;
  };
  if (!mv(SK, nKI, nKS, nHK) || !mv(SV, nVI, nVS, nHV)) return false;
  struct Rec { std::string k, v, js; }; std::vector<Rec> decs;
  leveldb::Iterator* it = db->NewIterator({});
  for (it->SeekToFirst(); it->Valid(); it->Next()) {
    std::string k = it->key().ToString(), v = it->value().ToString(), js;
    if (k.empty() || k[0] == '_' || !k.rfind("d:", 0) || v.empty() || v[0] < 1 || v[0] > 3) continue;
    if (!decodeValue(v, js)) { delete it; return false; }
    decs.push_back({std::move(k), std::move(v), std::move(js)});
  }
  delete it;
  auto swapD = [&] { dynKeyId.swap(nKI); dynValId.swap(nVI); dynKeyStr.swap(nKS); dynValStr.swap(nVS); };
  swapD();
  leveldb::WriteBatch wb; bool ok = true;
  for (auto& r : decs) {
    std::string enc;
    if (!encodeValue(r.js, enc, false)) { ok = false; break; }
    if (enc != r.v) wb.Put(r.k, enc);
  }
  if (ok) { wb.Put("__dict__", serDict()); leveldb::WriteOptions wo; wo.sync = true; ok = db->Write(wo, &wb).ok(); }
  if (!ok) { swapD(); return false; }
  highK = nHK; highV = nHV; lowK = lowV = 127; return true;
}
// ---- A1/B1: 鉴权、短时签发与邮件上游内省（静态 KV_TOKEN 已退役）----
static std::string toLowerAscii(std::string s) {
  for (char& c : s) c = (char)tolower((unsigned char)c);
  return s;
}
static std::string trimAscii(const std::string& s) {
  size_t a = 0, b = s.size();
  while (a < b && (s[a] == ' ' || s[a] == '\t' || s[a] == '\r' || s[a] == '\n')) a++;
  while (b > a && (s[b - 1] == ' ' || s[b - 1] == '\t' || s[b - 1] == '\r' || s[b - 1] == '\n')) b--;
  return s.substr(a, b - a);
}
static std::string getHeader(const std::string& req, const std::string& name) {
  size_t hdrEnd = req.find("\r\n\r\n");
  if (hdrEnd == std::string::npos) hdrEnd = req.size();
  size_t pos = req.find("\r\n");
  if (pos == std::string::npos || pos >= hdrEnd) return "";
  std::string want = toLowerAscii(name);
  pos += 2;
  while (pos < hdrEnd) {
    size_t nl = req.find("\r\n", pos);
    if (nl == std::string::npos || nl > hdrEnd) nl = hdrEnd;
    size_t col = req.find(':', pos);
    if (col != std::string::npos && col < nl) {
      if (toLowerAscii(trimAscii(req.substr(pos, col - pos))) == want)
        return trimAscii(req.substr(col + 1, nl - col - 1));
    }
    pos = nl + 2;
  }
  return "";
}
static bool jgetInt(const std::string& j, const std::string& key, long long& out) {
  std::string pat = "\"" + key + "\"";
  size_t p = j.find(pat);
  if (p == std::string::npos) return false;
  p = j.find(':', p + pat.size());
  if (p == std::string::npos) return false;
  p++;
  while (p < j.size() && (j[p] == ' ' || j[p] == '\t')) p++;
  if (p >= j.size() || !(isdigit((unsigned char)j[p]) || j[p] == '-')) return false;
  char* e = nullptr;
  long long v = strtoll(j.c_str() + p, &e, 10);
  if (!e || e == j.c_str() + p) return false;
  out = v;
  return true;
}
static std::string b64UrlEnc(const unsigned char* data, size_t len) {
  static const char T[] = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
  std::string out;
  out.reserve((len * 4 + 2) / 3);
  for (size_t i = 0; i < len; i += 3) {
    unsigned v = (unsigned)data[i] << 16;
    if (i + 1 < len) v |= (unsigned)data[i + 1] << 8;
    if (i + 2 < len) v |= (unsigned)data[i + 2];
    out += T[(v >> 18) & 63];
    out += T[(v >> 12) & 63];
    if (i + 1 < len) out += T[(v >> 6) & 63];
    if (i + 2 < len) out += T[v & 63];
  }
  return out;
}
static bool b64UrlDec(const std::string& in, std::string& out) {
  out.clear();
  if (in.size() % 4 == 1) return false;
  unsigned val = 0;
  int valb = -8;
  for (unsigned char c : in) {
    int d = -1;
    if (c >= 'A' && c <= 'Z') d = c - 'A';
    else if (c >= 'a' && c <= 'z') d = c - 'a' + 26;
    else if (c >= '0' && c <= '9') d = c - '0' + 52;
    else if (c == '-') d = 62;
    else if (c == '_') d = 63;
    else return false;
    val = (val << 6) | (unsigned)d;
    valb += 6;
    if (valb >= 0) {
      out += (char)((val >> valb) & 0xFF);
      valb -= 8;
    }
  }
  if (valb > -8 && (val & ((1u << (valb + 8)) - 1u)) != 0) return false;
  return true;
}
static std::string sha256Hex(const std::string& s) {
  unsigned char d[SHA256_DIGEST_LENGTH];
  SHA256((const unsigned char*)s.data(), s.size(), d);
  static const char H[] = "0123456789abcdef";
  std::string o;
  o.reserve(SHA256_DIGEST_LENGTH * 2);
  for (unsigned char b : d) { o += H[b >> 4]; o += H[b & 15]; }
  return o;
}
static bool hmacSha256(const std::string& key, const std::string& msg, unsigned char out[32]) {
  unsigned int len = 0;
  unsigned char* r = HMAC(EVP_sha256(), key.data(), (int)key.size(),
                          (const unsigned char*)msg.data(), msg.size(), out, &len);
  return r != nullptr && len == 32;
}
static bool authReady() {
  return SIGNING_KEY.size() >= 32 && !MAIL_HOST.empty() && !MAIL_PORT.empty();
}
static bool parseMailApiBase(const std::string& raw) {
  std::string u = trimAscii(raw);
  if (u.rfind("https://", 0) == 0) { MAIL_SCHEME = "https"; u = u.substr(8); }
  else if (u.rfind("http://", 0) == 0) { MAIL_SCHEME = "http"; u = u.substr(7); }
  else return false;
  size_t sl = u.find('/');
  std::string hostPort = sl == std::string::npos ? u : u.substr(0, sl);
  MAIL_PREFIX = sl == std::string::npos ? "" : u.substr(sl);
  while (!MAIL_PREFIX.empty() && MAIL_PREFIX.back() == '/') MAIL_PREFIX.pop_back();
  size_t col = hostPort.rfind(':');
  if (col != std::string::npos) {
    MAIL_HOST = hostPort.substr(0, col);
    MAIL_PORT = hostPort.substr(col + 1);
  } else {
    MAIL_HOST = hostPort;
    MAIL_PORT = (MAIL_SCHEME == "https") ? "443" : "80";
  }
  if (MAIL_HOST.empty() || MAIL_PORT.empty()) return false;
  if (MAIL_SCHEME == "http") {
    if (!ALLOW_INSECURE_LOCAL_MAIL_API || (MAIL_HOST != "127.0.0.1" && MAIL_HOST != "localhost"))
      return false;
  }
  return true;
}
static bool isValidTenantSub(const std::string& sub) {
  return validId(sub) && sub != "default@jmail";
}
static std::string issueBackupToken(const std::string& sub, long long& expMsOut) {
  long long nowSec = nowMs() / 1000;
  long long expSec = nowSec + TOKEN_TTL_SEC;
  expMsOut = expSec * 1000;
  std::string payload = "{\"sub\":\"" + jesc(sub) + "\",\"scope\":\"kv-backup\",\"iat\":" +
                        std::to_string(nowSec) + ",\"exp\":" + std::to_string(expSec) + "}";
  std::string b64p = b64UrlEnc((const unsigned char*)payload.data(), payload.size());
  unsigned char sig[32];
  if (!hmacSha256(SIGNING_KEY, b64p, sig)) return "";
  return b64p + "." + b64UrlEnc(sig, 32);
}
static bool verifyBackupToken(const std::string& authHdr, std::string& subOut) {
  if (!authReady() || authHdr.rfind("Bearer ", 0) != 0) return false;
  std::string tok = trimAscii(authHdr.substr(7));
  size_t dot = tok.find('.');
  if (dot == std::string::npos || dot == 0 || dot + 1 >= tok.size() || tok.find('.', dot + 1) != std::string::npos)
    return false;
  std::string b64p = tok.substr(0, dot), b64s = tok.substr(dot + 1);
  std::string rawSig, payload;
  if (!b64UrlDec(b64s, rawSig) || rawSig.size() != 32) return false;
  unsigned char expected[32];
  if (!hmacSha256(SIGNING_KEY, b64p, expected)) return false;
  if (CRYPTO_memcmp(expected, rawSig.data(), 32) != 0) return false;
  if (!b64UrlDec(b64p, payload)) return false;
  std::string sub, scope;
  long long expSec = 0;
  if (!jget(payload, "sub", sub) || !jget(payload, "scope", scope) || !jgetInt(payload, "exp", expSec))
    return false;
  if (scope != "kv-backup" || !isValidTenantSub(sub)) return false;
  if (nowMs() / 1000 >= expSec) return false;
  subOut = sub;
  return true;
}
struct IntroCacheEntry { std::string sub; long long expMs; };
static std::mutex introCacheMu;
static std::map<std::string, IntroCacheEntry> introCache;

static std::string decodeChunkedBody(const std::string& raw) {
  std::string out;
  size_t p = 0;
  while (p < raw.size()) {
    size_t eol = raw.find("\r\n", p);
    if (eol == std::string::npos) break;
    size_t sz = strtoul(raw.substr(p, eol - p).c_str(), nullptr, 16);
    p = eol + 2;
    if (sz == 0) break;
    if (p + sz > raw.size()) { out.append(raw.data() + p, raw.size() - p); break; }
    out.append(raw.data() + p, sz);
    p += sz + 2;
  }
  return out;
}
static int upstreamGet(const std::string& path, const std::vector<std::pair<std::string, std::string>>& hdrs,
                       std::string& respBody) {
  addrinfo hints{}, *res = nullptr;
  hints.ai_family = AF_UNSPEC;
  hints.ai_socktype = SOCK_STREAM;
  if (getaddrinfo(MAIL_HOST.c_str(), MAIL_PORT.c_str(), &hints, &res) != 0 || !res) return 0;
  int fd = -1;
  for (addrinfo* rp = res; rp; rp = rp->ai_next) {
    fd = socket(rp->ai_family, rp->ai_socktype, rp->ai_protocol);
    if (fd < 0) continue;
    timeval tv{}; tv.tv_sec = INTRO_TIMEOUT_SEC; tv.tv_usec = 0;
    setsockopt(fd, SOL_SOCKET, SO_RCVTIMEO, &tv, sizeof(tv));
    setsockopt(fd, SOL_SOCKET, SO_SNDTIMEO, &tv, sizeof(tv));
    if (connect(fd, rp->ai_addr, rp->ai_addrlen) == 0) break;
    close(fd); fd = -1;
  }
  freeaddrinfo(res);
  if (fd < 0) return 0;

  std::string req = "GET " + MAIL_PREFIX + path + " HTTP/1.1\r\nHost: " + MAIL_HOST +
                    "\r\nUser-Agent: xyzt-kv-backup/1.0\r\nAccept: application/json\r\nConnection: close\r\n";
  for (const auto& kv : hdrs) req += kv.first + ": " + kv.second + "\r\n";
  req += "\r\n";

  std::string raw;
  char buf[4096];
  if (MAIL_SCHEME == "https") {
    SSL_CTX* ctx = SSL_CTX_new(TLS_client_method());
    if (!ctx) { close(fd); return 0; }
    SSL_CTX_set_default_verify_paths(ctx);
    SSL_CTX_set_verify(ctx, SSL_VERIFY_PEER, nullptr);
    SSL* ssl = SSL_new(ctx);
    if (!ssl) { SSL_CTX_free(ctx); close(fd); return 0; }
    SSL_set_fd(ssl, fd);
    SSL_set_tlsext_host_name(ssl, MAIL_HOST.c_str());
    SSL_set1_host(ssl, MAIL_HOST.c_str());
    bool ok = SSL_connect(ssl) == 1;
    if (ok) {
      size_t sent = 0;
      while (sent < req.size()) {
        int n = SSL_write(ssl, req.data() + sent, (int)(req.size() - sent));
        if (n <= 0) { ok = false; break; }
        sent += (size_t)n;
      }
      while (ok && raw.size() < 262144) {
        int n = SSL_read(ssl, buf, sizeof(buf));
        if (n <= 0) break;
        raw.append(buf, (size_t)n);
      }
    }
    SSL_shutdown(ssl);
    SSL_free(ssl);
    SSL_CTX_free(ctx);
    close(fd);
    if (!ok || raw.empty()) return 0;
  } else {
    size_t sent = 0;
    bool ok = true;
    while (sent < req.size()) {
      ssize_t n = send(fd, req.data() + sent, req.size() - sent, 0);
      if (n <= 0) { ok = false; break; }
      sent += (size_t)n;
    }
    while (ok && raw.size() < 262144) {
      ssize_t n = recv(fd, buf, sizeof(buf), 0);
      if (n <= 0) break;
      raw.append(buf, (size_t)n);
    }
    close(fd);
    if (!ok || raw.empty()) return 0;
  }

  size_t sp1 = raw.find(' ');
  if (sp1 == std::string::npos) return 0;
  int status = atoi(raw.c_str() + sp1 + 1);
  size_t bp = raw.find("\r\n\r\n");
  if (bp == std::string::npos) return 0;
  std::string body = raw.substr(bp + 4);
  if (toLowerAscii(getHeader(raw, "Transfer-Encoding")).find("chunked") != std::string::npos)
    body = decodeChunkedBody(body);
  respBody = std::move(body);
  return status;
}
// 返回 HTTP 状态码: 200 成功(outSub 已规范化), 401 凭据无效, 503 上游不可用/未配置
static int introspectMailApi(const std::string& authHdr, const std::string& adminAuth,
                             const std::string& customAuth, std::string& outSub) {
  if (!authReady()) return 503;
  std::string mode, cred;
  if (authHdr.rfind("Bearer ", 0) == 0 && !trimAscii(authHdr.substr(7)).empty()) {
    mode = "jwt";
    cred = trimAscii(authHdr.substr(7));
  } else if (!adminAuth.empty()) {
    mode = "admin";
    cred = adminAuth;
  } else {
    return 401;
  }
  std::string cacheKey = sha256Hex(mode + "|" + cred + "|" + customAuth);
  long long now = nowMs();
  {
    std::lock_guard<std::mutex> g(introCacheMu);
    auto it = introCache.find(cacheKey);
    if (it != introCache.end() && it->second.expMs > now) {
      outSub = it->second.sub;
      return 200;
    }
  }
  std::vector<std::pair<std::string, std::string>> hdrs;
  std::string path;
  if (mode == "jwt") {
    path = "/api/settings";
    hdrs.push_back({"Authorization", "Bearer " + cred});
  } else {
    path = "/admin/address?limit=1";
    hdrs.push_back({"x-admin-auth", cred});
  }
  if (!customAuth.empty()) hdrs.push_back({"x-custom-auth", customAuth});

  std::string body;
  int st = upstreamGet(path, hdrs, body);
  if (st == 401 || st == 403) return 401;
  if (st != 200) return 503;

  std::string sub;
  if (mode == "jwt") {
    if (!jget(body, "address", sub)) return 503;
    sub = toLowerAscii(trimAscii(sub));
  } else {
    sub = "admin@" + toLowerAscii(MAIL_HOST);
  }
  if (!isValidTenantSub(sub)) return 401;
  {
    std::lock_guard<std::mutex> g(introCacheMu);
    if (introCache.size() > 1024) {
      for (auto it = introCache.begin(); it != introCache.end(); ) {
        if (it->second.expMs <= now) it = introCache.erase(it);
        else ++it;
      }
    }
    introCache[cacheKey] = {sub, now + INTRO_CACHE_TTL_SEC * 1000};
  }
  outSub = sub;
  return 200;
}
static std::string resp(int code, const std::string& body) {
  return "HTTP/1.1 " + std::to_string(code) + " X\r\nContent-Type: application/json\r\nContent-Length: " +
         std::to_string(body.size()) + "\r\nConnection: close\r\n\r\n" + body;
}
static bool ensureGapLocked();
static void loadDict();
static Ctx* getCtx(const std::string& app) {
  std::lock_guard<std::mutex> g(appsMu);
  auto it = apps.find(app);
  if (it != apps.end()) return it->second;
  mkdir(BASE_DIR.c_str(), 0755);
  std::string dir = BASE_DIR + "/" + app;
  mkdir(dir.c_str(), 0755);
  Ctx* c = new Ctx; c->name = app;
  leveldb::Options opt; opt.create_if_missing = true;
  auto st = leveldb::DB::Open(opt, dir, &c->ldb);
  if (!st.ok()) { std::cerr << app << ": " << st.ToString() << "\n"; delete c; return nullptr; }
  cur = c; loadDict();
  if (dictHealthy && !ensureGapLocked()) dictRo = true;
  apps[app] = c;
  return c;
}
static std::string handle(const std::string& req) {
  size_t sp1 = req.find(' ');
  size_t sp2 = sp1 == std::string::npos ? std::string::npos : req.find(' ', sp1 + 1);
  if (sp1 == std::string::npos || sp2 == std::string::npos)
    return resp(400, "{\"ok\":false,\"error\":\"bad request\"}");
  std::string method = req.substr(0, sp1), path = req.substr(sp1 + 1, sp2 - sp1 - 1);
  size_t bp = req.find("\r\n\r\n");
  std::string body = bp == std::string::npos ? "" : req.substr(bp + 4);
  std::string route = path, query;
  size_t qp = path.find('?');
  if (qp != std::string::npos) { route = path.substr(0, qp); query = path.substr(qp + 1); }
  if (method == "GET" && route == "/health") { Ctx* j = apps.count("jmail") ? apps["jmail"] : nullptr;
    return resp(200, "{\"ok\":true,\"replicaGen\":" + std::to_string(REPLICA_GEN) + ",\"dictHealthy\":" + (j && j->healthy ? "true" : "false") + ",\"dictReadOnly\":" + (j && j->ro ? "true" : "false") + "}"); }
  if (method == "POST" && route == "/api/auth/token") {
    std::string sub;
    int st = introspectMailApi(getHeader(req, "Authorization"), getHeader(req, "x-admin-auth"),
                               getHeader(req, "x-custom-auth"), sub);
    if (st == 401) return resp(401, "{\"ok\":false,\"error\":\"unauthorized\"}");
    if (st != 200) return resp(503, "{\"ok\":false,\"error\":\"auth upstream unavailable\"}");
    long long expMs = 0;
    std::string tok = issueBackupToken(sub, expMs);
    if (tok.empty()) return resp(503, "{\"ok\":false,\"error\":\"token sign failed\"}");
    return resp(200, "{\"ok\":true,\"token\":\"" + jesc(tok) + "\",\"sub\":\"" + jesc(sub) +
                "\",\"expires_at\":" + std::to_string(expMs) + ",\"ttl_seconds\":" + std::to_string(TOKEN_TTL_SEC) + "}");
  }
  std::string authSub;
  if (!verifyBackupToken(getHeader(req, "Authorization"), authSub))
    return resp(401, "{\"ok\":false,\"error\":\"unauthorized\"}");
  std::string app = "jmail", av;
  bool hasApp = method == "POST" ? jget(body, "app", av)
                                 : (query == "app" || query.rfind("app=", 0) == 0 ||
                                    query.find("&app=") != std::string::npos);
  if (hasApp) app = method == "POST" ? av : qget(query, "app");
  if (!validApp(app)) return resp(400, "{\"ok\":false,\"error\":\"bad app\"}");
  Ctx* ctx = getCtx(app);
  if (!ctx) return resp(500, "{\"ok\":false,\"error\":\"app open failed\"}");
  cur = ctx;
  if (!dictHealthy) return resp(503, "{\"ok\":false,\"error\":\"dict corrupted\"}");
  if (dictRo && method != "GET") return resp(503, "{\"ok\":false,\"error\":\"dict readonly\"}");
  std::shared_lock rl(ctx->mu, std::defer_lock); std::unique_lock wl(ctx->mu, std::defer_lock);
  if (method == "GET") rl.lock(); else wl.lock();

  if (method == "POST" && route == "/api/backup") {
    std::string id, data, key;
    if (!jget(body, "id", id) || !validId(id)) return resp(400, "{\"ok\":false,\"error\":\"id/data required\"}");
    if (id != authSub) return resp(403, "{\"ok\":false,\"error\":\"forbidden\"}");
    if (!jget(body, "data", data)) {
      unsigned long long ts = 0;
      if (!jget(body, "key", key) || key.find(id + "_") || !parseTs(key, ts) || !db->Get({}, key, &data).ok())
        return resp(403, "{\"ok\":false}");
      std::string dv; putVarint(dv, ts); db->Put({}, "d:" + id, dv);
      return resp(200, "{\"ok\":true}"); }
    auto ts=nowMs(); key=id+"_"+std::to_string(ts);
    std::string enc, dv;
    if (!encodeValue(data, enc)) return resp(500, "{\"ok\":false,\"error\":\"dict\"}");
    enc = dedupEncode(id, data, enc); putVarint(dv, ts);
    leveldb::WriteBatch b; b.Put(key, enc); b.Put("d:"+id, dv);
    if (!db->Write({}, &b).ok()) return resp(500, "{\"ok\":false,\"error\":\"put failed\"}");
    replicaSlot(key, enc);
    return resp(200, "{\"ok\":true,\"key\":\"" + key + "\"}");
  }
  if (method == "GET" && route == "/api/backup") {
    std::string id = qget(query, "id"), key = qget(query, "key"), val;
    if (!key.empty()) {
      if (key.rfind(authSub + "_", 0) != 0) return resp(403, "{\"ok\":false,\"error\":\"forbidden\"}");
      if (!db->Get({}, key, &val).ok())
        return resp(404, "{\"ok\":false,\"error\":\"not found\"}");
      return resp(200, "{\"ok\":true,\"key\":\"" + jesc(key) + "\",\"data\":\"" + jesc(storedToData(key, val)) + "\"}");
    }
    if (!validId(id)) return resp(400, "{\"ok\":false,\"error\":\"id required\"}");
    if (id != authSub) return resp(403, "{\"ok\":false,\"error\":\"forbidden\"}");
    auto items = scanId(id);
    if (items.empty()) return resp(404, "{\"ok\":false,\"error\":\"not found\"}");
    auto& last = items.back();
    return resp(200, "{\"ok\":true,\"key\":\"" + jesc(last.first) + "\",\"data\":\"" + jesc(storedToData(last.first, last.second)) + "\"}");
  }
  if (method == "DELETE" && route == "/api/backup") {
    std::string key = qget(query, "key"), val;
    if (key.empty()) return resp(400, "{\"ok\":false,\"error\":\"key required\"}");
    if (key.rfind(authSub + "_", 0) != 0) return resp(403, "{\"ok\":false,\"error\":\"forbidden\"}");
    if (!db->Get({}, key, &val).ok())
      return resp(404, "{\"ok\":false,\"error\":\"not found\"}");
    size_t us = key.rfind('_');
    if (us != std::string::npos) {
      for (auto& kv : scanId(key.substr(0, us))) {
        if (kv.first > key) {
          if (!kv.second.empty() && kv.second[0] == '\x04') {
            std::string re;
            if (!encodeValue(storedToData(kv.first, kv.second), re, false) || !db->Put({}, kv.first, re).ok())
              return resp(500, "{\"ok\":false,\"error\":\"dict\"}");
          }
          break;
        }
      }
    }
    auto s = db->Delete({}, key);
    if (!s.ok()) return resp(500, "{\"ok\":false,\"error\":\"delete failed\"}");
    if (us != std::string::npos) {
      std::string id = key.substr(0, us);
      if (readDef(id) == key) db->Delete({}, "d:" + id);
    }
    return resp(200, "{\"ok\":true}");
  }
  if (method == "GET" && route == "/api/list") {
    std::string id = qget(query, "id");
    if (!validId(id)) return resp(400, "{\"ok\":false,\"error\":\"id required\"}");
    if (id != authSub) return resp(403, "{\"ok\":false,\"error\":\"forbidden\"}");
    auto items = scanId(id);
    std::string dk = readDef(id), o = "{\"ok\":true,\"items\":[";
    int di = -1;
    for (size_t i = 0; i < items.size(); i++) {
      if (i) o += ",";
      if (items[i].first == dk) di = (int)i;
      o += "{\"key\":\"" + jesc(items[i].first) + "\",\"size\":" + std::to_string(items[i].second.size()) + "}";
    }
    if (!dictRo && !dk.empty() && di < 0) db->Delete({}, "d:" + id);
    return resp(200, o + "]" + (di >= 0 ? ",\"d\":" + std::to_string(di) : "") + "}");
  }
  if (method == "GET" && route == "/api/export") {
    std::string id = qget(query, "id");
    if (!validId(id)) return resp(400, "{\"ok\":false,\"error\":\"id required\"}");
    if (id != authSub) return resp(403, "{\"ok\":false,\"error\":\"forbidden\"}");
    std::string o = "{\"ok\":true,\"id\":\"" + jesc(id) + "\",\"items\":[";
    bool first = true;
    for (auto& kv : scanId(id)) {
      if (!first) o += ",";
      first = false;
      o += "{\"key\":\"" + jesc(kv.first) + "\",\"data\":\"" + jesc(storedToData(kv.first, kv.second)) + "\"}";
    }
    return resp(200, o + "]}");
  }
  if (method == "POST" && route == "/api/import") {
    std::string id;
    if (!jget(body, "id", id) || !validId(id))
      return resp(400, "{\"ok\":false,\"error\":\"id required\"}");
    if (id != authSub) return resp(403, "{\"ok\":false,\"error\":\"forbidden\"}");
    int n = 0;
    size_t pos = 0;
    while (true) {
      size_t kp = body.find("\"key\"", pos);
      if (kp == std::string::npos) break;
      std::string seg = body.substr(kp), key, data, enc;
      if (!jget(seg, "key", key) || !jget(seg, "data", data)) break;
      if (key.rfind(id + "_", 0) == 0) {
        if (!encodeValue(data, enc)) return resp(500, "{\"ok\":false,\"error\":\"dict\"}");
        if (db->Put({}, key, enc).ok()) n++;
      }
      pos = kp + 5;
    }
    return resp(200, "{\"ok\":true,\"imported\":" + std::to_string(n) + "}");
  }
  return resp(404, "{\"ok\":false,\"error\":\"no route\"}");
}
int main() {
  const char* dir = getenv("KV_DIR");
  const char* port = getenv("KV_PORT");
  const char* sk = getenv("BACKUP_SIGNING_KEY");
  if (sk) SIGNING_KEY = sk;
  const char* mb = getenv("MAIL_API_BASE");
  if (mb && *mb) MAIL_API_BASE = mb;
  const char* allowLocal = getenv("KV_ALLOW_INSECURE_LOCAL_MAIL_API");
  if (allowLocal && strcmp(allowLocal, "1") == 0) ALLOW_INSECURE_LOCAL_MAIL_API = true;
  const char* ttl = getenv("BACKUP_TOKEN_TTL_SEC");
  if (ttl && *ttl) TOKEN_TTL_SEC = std::max(60LL, std::min(86400LL, atoll(ttl)));
  const char* cttl = getenv("INTROSPECT_CACHE_TTL_SEC");
  if (cttl && *cttl) INTRO_CACHE_TTL_SEC = std::max(1LL, std::min(300LL, atoll(cttl)));
  const char* ito = getenv("INTROSPECT_TIMEOUT_SEC");
  if (ito && *ito) INTRO_TIMEOUT_SEC = std::max(1, std::min(10, atoi(ito)));
  const char* rg = getenv("KV_REPLICA_GEN");
  if (rg) REPLICA_GEN = atoi(rg);
  if (dir) BASE_DIR = dir;
  if (SIGNING_KEY.size() < 32) {
    std::cerr << "fatal: BACKUP_SIGNING_KEY must be set and >= 32 bytes (KV_TOKEN is retired)\n";
    return 1;
  }
  if (!parseMailApiBase(MAIL_API_BASE)) {
    std::cerr << "fatal: invalid or insecure MAIL_API_BASE\n";
    return 1;
  }
  // 旧布局守卫：data 根下还有 LevelDB 且无 jmail 子目录时拒绝启动，防误开空库
  if (access((BASE_DIR + "/CURRENT").c_str(), F_OK) == 0 &&
      access((BASE_DIR + "/jmail/CURRENT").c_str(), F_OK) != 0) {
    std::cerr << "old layout: move " << BASE_DIR << " LevelDB files into " << BASE_DIR << "/jmail first\n";
    return 1;
  }
  if (!getCtx("jmail")) return 1;
  int srv = socket(AF_INET, SOCK_STREAM, 0);
  int one = 1;
  setsockopt(srv, SOL_SOCKET, SO_REUSEADDR, &one, sizeof(one));
  sockaddr_in a{};
  a.sin_family = AF_INET;
  a.sin_addr.s_addr = INADDR_ANY;
  a.sin_port = htons(port ? atoi(port) : 4421);
  if (bind(srv, (sockaddr*)&a, sizeof(a)) || listen(srv, 64)) { perror("bind"); return 1; }
  std::cout << "xyzt-kv-backup listening\n" << std::flush;
  while (true) {
    int c = accept(srv, nullptr, nullptr);
    if (c < 0) continue;
    std::thread([c] {
      timeval tv{}; tv.tv_sec = 15; tv.tv_usec = 0;
      setsockopt(c, SOL_SOCKET, SO_RCVTIMEO, &tv, sizeof(tv));
      std::string req;
      char buf[16384];
      size_t need = std::string::npos;
      while (true) {
        ssize_t n = recv(c, buf, sizeof(buf), 0);
        if (n <= 0) break;
        req.append(buf, n);
        size_t bp = req.find("\r\n\r\n");
        if (bp != std::string::npos) {
          std::string clv = getHeader(req, "Content-Length");
          size_t len = clv.empty() ? 0 : strtoul(clv.c_str(), nullptr, 10);
          need = bp + 4 + len;
          if (req.size() >= need) break;
        }
        if (req.size() > 32 * 1024 * 1024) break;
      }
      std::string r = handle(req);
      send(c, r.data(), r.size(), 0);
      close(c);
    }).detach();
  }
}
