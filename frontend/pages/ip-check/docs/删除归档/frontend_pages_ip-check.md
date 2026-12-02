# 删除归档：frontend/pages/ip-check

本文件是源目录 `frontend/pages/ip-check` 的删除归档：该目录下源文件被移除的代码集中存放在此，不直接删除。归档不参与运行、不计入生产代码量；恢复时按每条的原位置锚点原位放回。
「删除字节」口径：所存原文自身字节数（UTF-8，不含行尾换行）。

## index.html

### [D1] favicon 内联 data-URI 行

- 原位置锚点：frontend/pages/ip-check/index.html 第 9 行 `<head>` 内（b11c95d 基线）；全站 19 页每页各一份、逐字相同，此处只存一份
- 删除原因：19 页逐字重复的内联图标行；D1-3 外置为 shared/favicon.svg、各页改短链接后移除内联行
- 删除字节：232 B
- 原文：

```html
<link rel="icon" href="data:image/svg+xml,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'><path d='M26.5 5.5C17.5 5.5 8.5 10.2 6.2 21.8C5.9 23.3 6.8 25.1 8.2 25.8C19.8 23.5 26.5 14.5 26.5 5.5Z' fill='%23229A4E'/></svg>">
```

### [D1] 函数 openSnapshotModal

- 原位置锚点：frontend/pages/ip-check/index.html 第 1554 行（b11c95d 基线）
- 删除原因：全站零调用的死函数（D1-2 AST 全量解析 + 全文词界检索确认，快照弹窗改走 spaPush/modalVisual 直调）
- 删除字节：69 B
- 原文：

```js
function openSnapshotModal(){spaPush({modal:true});modalVisual(true)}
```

### [D1] 函数 closeSnapshotModal

- 原位置锚点：frontend/pages/ip-check/index.html 第 1555 行（b11c95d 基线）
- 删除原因：全站零调用的死函数（D1-2 同上）
- 删除字节：162 B
- 原文：

```js
function closeSnapshotModal(){
  if(history.state&&history.state.spa&&history.state.spa.modal){history.back();return}
  spaState.modal=false;modalVisual(false);
}
```

### [D1] 函数 flagEmoji

- 原位置锚点：frontend/pages/ip-check/index.html 第 1700 行（b11c95d 基线）
- 删除原因：全站零调用的死函数（D1-2 同上，国旗统一走共享 flagImg）
- 删除字节：143 B
- 原文：

```js
function flagEmoji(cc){if(!cc||cc.length!==2)return"🌐";return String.fromCodePoint(...[...cc.toUpperCase()].map(c=>127397+c.charCodeAt(0)))}
```

### [D1] 函数 ipToNum

- 原位置锚点：frontend/pages/ip-check/index.html 第 1714 行（b11c95d 基线）
- 删除原因：全站零调用的死函数（D1-2 同上，数字地址走 ipToBig）
- 删除字节：102 B
- 原文：

```js
function ipToNum(ip){if(!isIPv4(ip))return null;return ip.split(".").reduce((a,o)=>a*256+Number(o),0)}
```

### [D3] 状态声明三行（let curThemeIdx / darkMode / curLang）

- 原位置锚点：frontend/pages/ip-check/index.html 第 1391–1393 行（a6fe550 基线）
- 删除原因：主题双状态根治：首页 IIFE 局部状态与共享层 window 绑定是两套正本，D3-1 统一为共享层 window 单一正本、首页 init 改为覆写同一绑定后，此局部声明移除
- 删除字节：57 B
- 原文：

```js
let curThemeIdx=11;
let darkMode=false;
let curLang="zh";
```

### [D3] 函数 writeA

- 原位置锚点：frontend/pages/ip-check/index.html 第 1399 行（a6fe550 基线）
- 删除原因：与共享层 writeA 逐字等价（引号归一后全等）；状态统一后首页私有份冗余，D3-1 移除
- 删除字节：302 B
- 原文：

```js
function writeA(){try{var h=location.hostname,s='A='+(curLang==="en"?'1':'0')+(darkMode?'0':'1')+(curThemeIdx+1)+';path=/;max-age=31536000;SameSite=Lax';if(h==='jpedu.asia'||h.slice(-11)==='.jpedu.asia')s+=';domain=jpedu.asia';if(location.protocol==='https:')s+=';Secure';document.cookie=s;}catch(e){}}
```

### [D3] 函数 applyTheme

- 原位置锚点：frontend/pages/ip-check/index.html 第 1402–1420 行（a6fe550 基线）
- 删除原因：与共享层 applyTheme 的差异仅 data-holo 处理，该处理已并入共享版（+92 B）；状态统一后首页私有份冗余，D3-1 移除
- 删除字节：946 B
- 原文：

```js
function applyTheme(index){
  curThemeIdx=index;
  const t=allThemes[index];if(!t)return;
  const root=document.documentElement;
  root.style.setProperty("--orb-color-1",t.orb1);
  root.style.setProperty("--orb-color-2",t.orb2);
  root.style.setProperty("--refresh-btn-bg",t.refreshBg);
  root.style.setProperty("--send-circle-bg",t.sendCircleBg);
  root.style.setProperty("--theme-accent",t.accent);
  root.style.setProperty("--theme-tag-bg",t.tagBg);
  root.style.setProperty("--theme-tag-text",t.tagText);
  root.style.setProperty("--search-glow",t.glow);
  if(t.isHolo)root.setAttribute("data-holo","true");else root.removeAttribute("data-holo");
  if(!darkMode)root.style.setProperty("--page-bg",t.pageBg);
  const mt=document.querySelector('meta[name="theme-color"]');if(mt)mt.setAttribute("content",darkMode?"#090D16":t.pageBg);
  try{localStorage.setItem("ip-theme-idx",String(index))}catch(e){}
  writeA();
  updateSwatchActiveState();
}
```

### [D3] 函数 updateSwatchActiveState

- 原位置锚点：frontend/pages/ip-check/index.html 第 1429–1431 行（a6fe550 基线）
- 删除原因：共享 applyTheme 已内联同一 swatch 选中态切换逻辑；删首页私有 applyTheme 后此函数零调用，D3-1 移除
- 删除字节：181 B
- 原文：

```js
function updateSwatchActiveState(){
  document.querySelectorAll(".swatch-item").forEach(el=>el.classList.toggle("active",Number(el.getAttribute("data-theme-idx"))===curThemeIdx));
}
```

### [D3] 函数 scoreOf

- 原位置锚点：frontend/pages/ip-check/index.html 第 1700–1710 行（a6fe550 基线）
- 删除原因：与共享层 scoreOf 同口径、仅 why 载荷格式不同（首页为中文字符串数组）；共享版加 s 字符串视图字段后首页改用共享版，私有份冗余，D3-2 移除
- 删除字节：677 B
- 原文：

```js
function scoreOf(d,cls,bl){
  let s=cls.type==="hosting"?42:cls.type==="business"?22:6;const why=[];
  why.push("类型基线 "+(cls.type==="hosting"?"机房 42":cls.type==="business"?"商宽 22":"住宅 6"));
  if(bl&&bl.checked>0){if(bl.hits>0){s+=bl.hits*28;why.push("DNS 黑名单命中 "+bl.hits+" 个 +"+(bl.hits*28))}else why.push("DNS 黑名单 0 命中 +0")}
  if(d.whoisCountry&&d.cc&&d.whoisCountry!==d.cc){s+=12;why.push("注册地 "+d.whoisCountry+" 与定位 "+d.cc+" 不一致 +12")}
  if(!d.host){s+=6;why.push("无反向解析 +6")}
  if(cls.vpn){s+=25;why.push("组织名含 VPN/代理特征 +25")}
  s=Math.max(2,Math.min(97,s));
  return{score:s,why:why};
}
```

### [D3] 函数 showToast

- 原位置锚点：frontend/pages/ip-check/index.html 第 1522 行（a6fe550 基线）
- 删除原因：与共享层 showToast 函数体相同、仅目标元素不同（本页为 toastBanner）；共享版参数化 showToast(msg,id) 后，首页改以 toast 别名定参调用，私有份冗余，D3-3 移除
- 删除字节：178 B
- 原文：

```js
function showToast(msg){const t=$("toastBanner");if(!t)return;t.textContent=msg;t.classList.add("show");clearTimeout(t._tm);t._tm=setTimeout(()=>t.classList.remove("show"),1900)}
```

## index.html（内联样式）

### [E2] 选择器组改 :is() 分组

- 原位置锚点：#ipCard.loading 规则组与深色 .sq-btn／.detect-btn 规则组（7f6f4b49 基线）
- 删除原因：按无伤安全减量 CSS 分组条，公共前缀只写一次；两组括号内权重相等，权重不变
- 日期／版本／状态：2026-12-03／v26／已归档
- 净减字节：42 B（含 JS 改写外的样式部分 41 B 与零头）
- 原文：

```css
#ipCard.loading .main-ip-row,#ipCard.loading .asn-row,#ipCard.loading .layer2-card
[data-dark="true"] .sq-btn:hover, [data-dark="true"] .detect-btn:hover
```
