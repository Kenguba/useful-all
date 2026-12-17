package asia.jpedu.mail.notification

import android.content.Context
import androidx.work.*
import androidx.work.ExistingWorkPolicy.*
import androidx.work.ListenableWorker.Result
import asia.jpedu.mail.data.local.*
import asia.jpedu.mail.data.model.*
import asia.jpedu.mail.data.remote.ApiClientFactory.create
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.*
import okhttp3.ResponseBody
import retrofit2.Response
import java.security.MessageDigest
import java.util.concurrent.TimeUnit.*
import kotlin.coroutines.resume

object FcmDeviceSyncManager {
  private const val WORK = "jmail_fcm_sync"; private const val MAX_R = 5; private const val MAX_Q = 24; private const val DAY = 86_400_000L
  private fun key(s: SessionData) = if (s.isLoggedIn && SessionStore.hasCanonicalAccountKey(s)) SessionStore.accountKey(s) else null
  private fun norm(s: SessionData) = s.copy(baseUrl = SessionStore.normalizeBaseUrl(s.baseUrl))
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
  private val lock = Mutex()
  fun onNewToken(c: Context, t: String) { val v = t.trim().ifEmpty { return }; val a = c.applicationContext; go(a) { SessionStore(a).updMeta { it.copy(tok = v) } } }
  fun syncCurrent(c: Context) = go(c.applicationContext) {}
  fun onLogout(c: Context, old: SessionData, del: Boolean = false, markOut: Boolean = false) {
    val a = c.applicationContext; val k = key(old)
    if (markOut && !del && k != null) SessionStore(a).setLo(k, true)
    go(a) {
      if (k == null) return@go
      val st = SessionStore(a); val q = !del
      if (!q) drop(st) { it.k == k }
      val prev = st.fcmMeta().reg[k]
      st.updMeta { it.copy(reg = it.reg - k, fp = it.fp - k) }
      if (prev == null || prev.st == 0 || prev.t.isBlank()) return@go
      if (q && st.isPrefsEncrypted) addP(st, FcmUnreg(k, prev.t, norm(old), System.currentTimeMillis())) else unreg(old, prev.t)
    }
  }
  private fun go(a: Context, pre: suspend () -> Unit) { scope.launch { try { lock.withLock { pre(); sync(a, true) } } catch (e: CancellationException) { throw e } catch (_: Throwable) {} } }
  suspend fun runWork(c: Context, n: Int): Result = lock.withLock {
    val a = c.applicationContext; val o = sync(a, false)
    if (o > 0L) { enq(a, o, APPEND_OR_REPLACE); Result.success() } else if (o < 0L && n < MAX_R) Result.retry() else Result.success()
  }
  private fun addP(st: SessionStore, p: FcmUnreg) = st.putFcmPend((st.fcmPend().filterNot { it.k == p.k && it.t == p.t } + p).takeLast(MAX_Q))
  private fun drop(st: SessionStore, f: (FcmUnreg) -> Boolean) { st.fcmPend().let { l -> l.filterNot(f).takeIf { it.size != l.size }?.let(st::putFcmPend) } }
  private suspend fun sync(a: Context, sched: Boolean): Long {
    val st = SessionStore(a); val now = System.currentTimeMillis()
    key(st.loadSession())?.let { st.setLo(it, false) }
    val (on, off) = st.activeSessions().entries.partition { st.isAccountNotifEnabled(it.key) }
    var m = st.fcmMeta(); var tok = m.tok; var rt = false
    if (on.isNotEmpty()) { fetchTok(a, st, m, now).let { tok = it.first; rt = it.second }; m = st.fcmMeta() }
    var out = drain(st, on.mapTo(HashSet()) { it.key }, tok, now)
    for ((k, s) in off) {
      val rec = st.fcmMeta().reg[k] ?: continue
      if (rec.st == 0 || rec.t.isBlank()) { st.updMeta { it.copy(reg = it.reg - k) }; continue }
      val r = unreg(s, rec.t)
      if (r == -4L) out = mrg(out, -1L) else if (r > 0L) out = mrg(out, r) else st.updMeta { it.copy(reg = it.reg - k) }
    }
    if (on.isEmpty()) {
      if (st.fcmPend().isEmpty() && out == 0L) { runCatching { WorkManager.getInstance(a).cancelUniqueWork(WORK) }; return 0L }
      return end(a, sched, out)
    }
    if (tok.isEmpty()) return end(a, sched, if (rt) -1L else out)
    for ((k, s) in on) {
      m = st.fcmMeta(); val base = SessionStore.normalizeBaseUrl(s.baseUrl)
      val eu = m.ep[base] ?: 0L; if (eu > now) { out = mrg(out, eu - now); continue }
      val cred = if (s.authMode == AuthMode.ADMIN) s.adminPassword else s.addressJwt
      val fp = MessageDigest.getInstance("SHA-256").digest("${s.authMode}|$base|$cred|${s.customAuth}".toByteArray()).joinToString("") { "%02x".format(it) }
      if (m.fp[k] == fp) continue
      val rec = m.reg[k]
      if (rec != null && rec.st == 2 && rec.t == tok && now - rec.at < 7L * DAY) continue
      val prev = rec?.t?.takeIf { rec.st != 0 && it.isNotBlank() && it != tok }
      val r = withTimeoutOrNull(10_000L) { call { create { s }.registerDevice(DeviceRegisterRequest(tok)) } } ?: -4L
      val ro = when (r) {
        0L -> {
          st.updMeta { it.copy(reg = it.reg + (k to FcmAcct(2, tok, now)), ep = it.ep - base, fp = it.fp - k) }
          if (prev != null) unreg(s, prev).let { u -> if ((u == -4L || u > 0L) && st.isPrefsEncrypted) { addP(st, FcmUnreg(k, prev, norm(s), now, nx = if (u > 0L) now + u else 0L)); if (u == -4L) -1L else u } else 0L } else 0L
        }
        -1L -> { st.updMeta { it.copy(reg = it.reg - k, fp = it.fp + (k to fp)) }; 0L }
        -2L, -3L -> { st.updMeta { it.copy(reg = it.reg - k, ep = it.ep + (base to (now + DAY))) }; if (r == -2L) DAY else 0L }
        -4L -> { if (prev == null) st.updMeta { it.copy(reg = it.reg + (k to FcmAcct(1, tok, now))) }; -1L }
        else -> r
      }
      out = mrg(out, ro)
    }
    return end(a, sched, out)
  }
  private suspend fun drain(st: SessionStore, aks: Set<String>, at: String, now: Long): Long {
    val list = st.fcmPend(); if (list.isEmpty()) return 0L
    val kept = mutableListOf<FcmUnreg>(); var rt = false; var md = Long.MAX_VALUE
    for (p in list) {
      if (p.n >= MAX_R || now - p.at > if (p.s.authMode == AuthMode.ADMIN) DAY else 3L * DAY) continue
      if (at.isNotBlank() && p.k in aks && p.t == at) continue
      if (p.nx > now) { kept += p; md = minOf(md, p.nx - now); continue }
      val r = unreg(p.s, p.t); val nn = p.n + 1
      if (nn < MAX_R && r == -4L) { kept += p.copy(n = nn, nx = now + (30_000L shl (nn * 2).coerceAtMost(10)).coerceAtMost(7_200_000L)); rt = true }
      else if (nn < MAX_R && r > 0L) { kept += p.copy(n = nn, nx = now + r); md = minOf(md, r) }
    }
    st.putFcmPend(kept.takeLast(MAX_Q))
    return if (rt) -1L else if (md < Long.MAX_VALUE) md else 0L
  }
  private suspend fun fetchTok(a: Context, st: SessionStore, m: FcmMeta, now: Long): Pair<String, Boolean> {
    if (m.gms > now || !runCatching { FirebaseApp.getApps(a).isNotEmpty() || FirebaseApp.initializeApp(a) != null }.getOrDefault(false)) return (if (m.gms > now) m.tok else "") to false
    val g = try {
      withTimeoutOrNull(10_000L) { suspendCancellableCoroutine<Pair<String, Boolean>> { c ->
        runCatching { FirebaseMessaging.getInstance().token.addOnCompleteListener { t ->
          if (c.isActive) { val v = if (t.isSuccessful) t.result?.trim().orEmpty() else ""; c.resume(if (v.isNotEmpty()) v to false else "" to (!t.isSuccessful && perm(t.exception))) }
        } }.onFailure { e -> if (c.isActive) c.resume("" to perm(e)) }
      } } ?: ("" to false)
    } catch (e: CancellationException) { throw e } catch (t: Throwable) { "" to perm(t) }
    if (g.first.isNotEmpty()) { st.updMeta { it.copy(tok = g.first, gms = 0L) }; return g.first to false }
    if (g.second) { st.updMeta { it.copy(gms = now + DAY) }; return m.tok to false }
    return m.tok to m.tok.isEmpty()
  }
  private fun perm(t: Throwable?) = generateSequence(t) { it.cause }.any { c -> c is IllegalStateException || c.message.orEmpty().uppercase().let { "MISSING_INSTANCEID" in it || "AUTHENTICATION_FAILED" in it || "FIS_AUTH_ERROR" in it } }
  private suspend fun unreg(s: SessionData, t: String) = withTimeoutOrNull(6_000L) { call { create { s }.unregisterDevice(DeviceUnregisterRequest(t)) } } ?: -4L
  private suspend fun call(b: suspend () -> Response<ResponseBody>): Long = try {
    val r = b()
    try {
      val ct = r.headers()["Content-Type"].orEmpty().lowercase(); val cd = r.code()
      if (r.isSuccessful) if (cd == 204 || ("html" !in ct && ("application/json" in ct || "+json" in ct)) || (ct.isBlank() && r.body()?.contentLength() == 0L)) 0L else -2L else when (cd) {
      401, 403 -> -1L; 404, 405, 410, 501 -> -2L; 400, 422 -> -3L
      429 -> r.headers()["Retry-After"]?.trim()?.toLongOrNull()?.takeIf { it > 0L }?.let { (it * 1000L).coerceIn(60_000L, DAY) } ?: 300_000L
      else -> -4L
      }
    } finally { runCatching { r.body()?.close() }; runCatching { r.errorBody()?.close() } }
  } catch (e: CancellationException) { throw e } catch (_: Throwable) { -4L }
  private fun mrg(a: Long, b: Long) = if (a < 0 || b < 0) -1L else if (a > 0 && b > 0) minOf(a, b) else maxOf(a, b)
  private fun end(a: Context, s: Boolean, o: Long) = o.also { if (s && o != 0L) enq(a, if (o < 0) 30_000L else o, REPLACE) }
  private fun enq(a: Context, ms: Long, p: ExistingWorkPolicy) { runCatching { WorkManager.getInstance(a).enqueueUniqueWork(WORK, p, OneTimeWorkRequestBuilder<FcmDeviceSyncWorker>().setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).setInitialDelay(maxOf(ms, 15_000L), MILLISECONDS).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30L, SECONDS).build()) } }
}
