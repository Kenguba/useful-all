"use strict";
/* ================================================================
   跨站公共件 site-common（单一数据源正本）
   - 正本位置：frontend/shared/site-common.js
   - ip-check 部署副本：frontend/pages/ip-check/shared/site-common.js（与正本逐字节一致，改只改正本再同步副本）
   - 其余站批 1 换芯时把正本逐字复制进本站目录后相对引用，不跨目录引用、不改副本内容
     原因：site-router 按子域名把路径强制落回本站目录，相对跨目录引用实测 404；
     写绝对地址又要在仓里写真实域名，仓规不许
   - 内容：12 套主题表（orb3 为 pan-cloud 第三光斑扩展位，ip 不消费）、深色共用值、
     Cookie A 读写、pressDrag 长按拖选、面板栈 createStack（共享 backdrop）、语言胶囊
   - 长按阈值全站定版 320ms（pressDrag 缺省值，调用方不再另传其他数）
   ================================================================ */
window.SiteCommon = (function () {
  var THEMES = [
    { name: "01 · 冰川晴空", nameEn: "01 · Glacier Sky", orb1: "#BCE0FD", orb2: "#93C5FD", orb3: "#DBEAFE", refreshBg: "#60A5FA", sendCircleBg: "#9CCAF9", accent: "#1989AC", tagBg: "#EBF5FF", tagText: "#1D4ED8", pageBg: "#EEF6FA", glow: "rgba(147, 197, 253, 0.49)" },
    { name: "02 · 薄荷微风", nameEn: "02 · Mint Breeze", orb1: "#A7F3D0", orb2: "#6EE7B7", orb3: "#D1FAE5", refreshBg: "#34D399", sendCircleBg: "#86EFAC", accent: "#059669", tagBg: "#ECFDF5", tagText: "#047857", pageBg: "#F2FBF7", glow: "rgba(110, 231, 183, 0.47)" },
    { name: "03 · 极光青蓝", nameEn: "03 · Aurora Cyan", orb1: "#A5F3FC", orb2: "#818CF8", orb3: "#C7D2FE", refreshBg: "#6366F1", sendCircleBg: "#A5B4FC", accent: "#4F46E5", tagBg: "#EEF2FF", tagText: "#4338CA", pageBg: "#F4F6FC", glow: "rgba(129, 140, 248, 0.45)" },
    { name: "04 · 抹茶森屿", nameEn: "04 · Matcha Isle", orb1: "#D9F99D", orb2: "#86EFAC", orb3: "#BBF7D0", refreshBg: "#4ADE80", sendCircleBg: "#BEF264", accent: "#16A34A", tagBg: "#F0FDF4", tagText: "#15803D", pageBg: "#F6FAF5", glow: "rgba(134, 239, 172, 0.47)" },
    { name: "05 · 碧海晴空", nameEn: "05 · Azure Lagoon", orb1: "#99F6E4", orb2: "#7DD3FC", orb3: "#BAE6FD", refreshBg: "#2DD4BF", sendCircleBg: "#67E8F9", accent: "#0D9488", tagBg: "#F0FDFA", tagText: "#0F766E", pageBg: "#F2F9FA", glow: "rgba(125, 211, 252, 0.47)" },
    { name: "06 · 深海星雾", nameEn: "06 · Mist Slate", orb1: "#CBD5E1", orb2: "#93C5FD", orb3: "#E2E8F0", refreshBg: "#64748B", sendCircleBg: "#CBD5E1", accent: "#334155", tagBg: "#F1F5F9", tagText: "#1E293B", pageBg: "#F5F7FA", glow: "rgba(148, 163, 184, 0.43)" },
    { name: "07 · 星云幻紫", nameEn: "07 · Nebula Violet", orb1: "#E9D5FF", orb2: "#C4B5FD", orb3: "#DDD6FE", refreshBg: "#8B5CF6", sendCircleBg: "#A396F8", accent: "#6D28D9", tagBg: "#F3E8FF", tagText: "#6D28D9", pageBg: "#F8F5FD", glow: "rgba(167, 139, 250, 0.49)" },
    { name: "08 · 蜜桃乌龙", nameEn: "08 · Peach Oolong", orb1: "#FBCFE8", orb2: "#FDA4AF", orb3: "#FCE7F3", refreshBg: "#F472B6", sendCircleBg: "#F9A8D4", accent: "#DB2777", tagBg: "#FDF2F8", tagText: "#BE185D", pageBg: "#FDF6F9", glow: "rgba(244, 114, 182, 0.45)" },
    { name: "09 · 晨曦微光", nameEn: "09 · Dawn Amber", orb1: "#FDE68A", orb2: "#FDBA74", orb3: "#FEF3C7", refreshBg: "#FB923C", sendCircleBg: "#FCD34D", accent: "#EA580C", tagBg: "#FFF7ED", tagText: "#C2410C", pageBg: "#FCF9F4", glow: "rgba(251, 146, 60, 0.46)" },
    { name: "10 · 落日粉紫", nameEn: "10 · Sunset Glow", orb1: "#F5D0FE", orb2: "#FECDD3", orb3: "#FAE8FF", refreshBg: "#C084FC", sendCircleBg: "#F0ABFC", accent: "#9333EA", tagBg: "#FAF5FF", tagText: "#7E22CE", pageBg: "#FAF6FC", glow: "rgba(192, 132, 252, 0.46)" },
    { name: "11 · 香槟流金", nameEn: "11 · Champagne Gold", orb1: "#FEF08A", orb2: "#FDE047", orb3: "#FEF9C3", refreshBg: "#EAB308", sendCircleBg: "#FDE047", accent: "#CA8A04", tagBg: "#FEFCE8", tagText: "#A16207", pageBg: "#FAF9F2", glow: "rgba(234, 179, 8, 0.43)" },
    { name: "12 · 幻彩全息", nameEn: "12 · Gemini Holo", isHolo: true, orb1: "#8FDBB8", orb2: "#9CC8F7", orb3: "#B9CFF8", refreshBg: "#4FA8F6", sendCircleBg: "#9EE0C5", accent: "#1989AC", tagBg: "#E6F4EA", tagText: "#137333", pageBg: "#F2F8FA", glow: "rgba(143, 219, 184, 0.54)" }
  ];
  /* 深色 12 套共用值（accent 仍按所选主题） */
  var DARK = { pageBg: "#090D16", cardBg: "#151F32", cardSubBg: "#1B273D", text: "#F8FAFC" };
  var PANEL_TEXT = {
    title: { zh: "12色弥散主题", en: "12 Diffuse Themes" },
    hint: { zh: "长按滑动或点击选择", en: "Long-press, slide or tap to pick" }
  };
  /* ---------- Cookie A：第 1 位语言（0 中 / 1 英）、第 2 位日夜（0 深色 / 1 浅色 / 2 纯黑）、其余主题号 1–12 不补零 ---------- */
  function readARaw() {
    try {
      var m = document.cookie.match(/(?:^|;\s*)A=(\d+)(?:;|$)/);
      return m ? m[1] : null;
    } catch (e) { return null; }
  }
  function readA() {
    var v = readARaw();
    if (!v || v.length < 3) return null;
    var t = parseInt(v.slice(2), 10);
    if (v.charAt(1) !== "0" && v.charAt(1) !== "1" && v.charAt(1) !== "2") return null;
    if (!(t >= 1 && t <= 12)) return null;
    return { l: v.charAt(0), m: v.charAt(1), t: t };
  }
  /* writeA(state)：state 可给 lang（"zh"/"en"）、dark（布尔）、mode（"light"/"dark"/"black"，优先于 dark）、themeIdx（0 起）；
     没给的段位以 readA() 的校验结果为准保留现行 A 的对应位（现行 A 无效或不存在时才用默认值兜底），不许按原始串逐字回填 */
  function writeA(state) {
    state = state || {};
    var cur = readA();
    var l = state.lang != null ? (state.lang === "en" ? "1" : "0") : (cur ? cur.l : "0");
    var m = state.mode != null ? (state.mode === "black" ? "2" : state.mode === "dark" ? "0" : "1") : state.dark != null ? (state.dark ? "0" : "1") : (cur ? cur.m : "1");
    var t = state.themeIdx != null ? String(state.themeIdx + 1) : (cur ? String(cur.t) : "12");
    try {
      var h = location.hostname, s = "A=" + l + m + t + ";path=/;max-age=31536000;SameSite=Lax";
      if (h === "jpedu.asia" || h.slice(-11) === ".jpedu.asia") s += ";domain=jpedu.asia";
      if (location.protocol === "https:") s += ";Secure";
      document.cookie = s;
    } catch (e) {}
  }
  /* ---------- 滚动锁（栈共用，ipc-lock 类与各站 CSS 约定一致） ---------- */
  function makeScrollLock() {
    var count = 0, y = 0;
    return {
      lock: function () {
        if (count++ > 0) return;
        y = window.scrollY || 0;
        document.documentElement.classList.add("ipc-lock");
        if (document.body) document.body.classList.add("ipc-lock");
      },
      unlock: function () {
        if (count === 0) return;
        if (--count > 0) return;
        document.documentElement.classList.remove("ipc-lock");
        if (document.body) document.body.classList.remove("ipc-lock");
        if (window.scrollY !== y) window.scrollTo(0, y);
      }
    };
  }
  /* ---------- PDR 按压拖选：短按 onTap / onClick（内部吞长按那次 click）；长按到时 onOpen；
     滑动命中经 itemSelector+closest（或 hitItem）解析并切换 highlightClass，高亮变化回调 onSlide；
     松手命中 onSelect、未命中 onMiss；cancelOnLeave 时未达长按前滑出按钮即取消本次按压 ---------- */
  function pressDrag(o) {
    var btn = o.el; if (!btn) return;
    var threshold = o.threshold || 320, hlClass = o.highlightClass || "sliding-hover";
    var timer = null, down = false, long = false, cancelled = false, cur = null, suppress = false;
    function setHover(item) {
      if (o.itemSelector) document.querySelectorAll(o.itemSelector).forEach(function (x) { x.classList.toggle(hlClass, x === item); });
      if (item !== cur) { cur = item; if (o.onSlide) o.onSlide(item); }
    }
    function hit(e) {
      if (o.hitItem) return o.hitItem(e);
      var el = document.elementFromPoint(e.clientX, e.clientY);
      return el && o.itemSelector ? el.closest(o.itemSelector) : null;
    }
    btn.addEventListener("pointerdown", function (e) {
      if (e.button && e.button !== 0) return;
      down = true; long = false; cancelled = false; cur = null; btn.classList.add("pressing");
      try { btn.setPointerCapture(e.pointerId); } catch (_) {}
      clearTimeout(timer);
      timer = setTimeout(function () { if (!down || cancelled) return; long = true; if (o.onOpen) o.onOpen(); }, threshold);
    });
    btn.addEventListener("pointermove", function (e) {
      if (!down) return;
      if (!long) {
        if (o.cancelOnLeave) { var el = document.elementFromPoint(e.clientX, e.clientY); if (el !== btn && !btn.contains(el)) { cancelled = true; clearTimeout(timer); } }
        return;
      }
      setHover(hit(e));
    });
    function finish(e) {
      if (!down) return;
      down = false; clearTimeout(timer); btn.classList.remove("pressing");
      if (cancelled) { setHover(null); return; }
      if (!long) { if (o.onTap) o.onTap(e); return; }
      if (e.type === "pointerup") suppress = true;
      var item = cur; setHover(null);
      if (item) { if (o.onSelect) o.onSelect(item); } else if (o.onMiss) o.onMiss();
    }
    btn.addEventListener("pointerup", finish);
    btn.addEventListener("pointercancel", finish);
    if (o.onClick) btn.addEventListener("click", function (e) { if (suppress) { suppress = false; return; } o.onClick(e); });
    btn.addEventListener("contextmenu", function (e) { e.preventDefault(); });
  }
  /* ---------- 面板栈：一层共享 backdrop、同一时刻只开一个面板；开新先关旧、切换全程 backdrop 不落不闪；
     面板关闭走 closing 快速淡出；滚动锁只在栈由空↔非空时各动一次。关闭入口分工：backdrop 点击 / ESC 走
     requestClose；enableHistory 后栈自己 pushState，返回手势经 popstate 关最上层、程序关最后一个面板时
     顺带消费该历史条目；dismiss 只关面板、不消费历史（条目留给在场路由回收） ---------- */
  function createStack(opts) {
    opts = opts || {};
    var sl = opts.lock && opts.unlock ? { lock: opts.lock, unlock: opts.unlock } : makeScrollLock();
    var bd = null, openEl = null, locked = false, histOn = false, histPushed = false;
    function ensureBd() {
      if (bd && document.contains(bd)) return bd;
      bd = document.querySelector(".ipc-backdrop");
      if (!bd) { bd = document.createElement("div"); bd.className = "ipc-backdrop"; document.body.appendChild(bd); }
      if (!bd._ipcBound) {
        bd._ipcBound = true;
        ["touchmove", "wheel"].forEach(function (ev) { bd.addEventListener(ev, function (e) { e.preventDefault(); }, { passive: false }); });
        bd.addEventListener("click", function () { requestClose(); });
      }
      return bd;
    }
    function visClose(el) {
      el.classList.add("closing"); el.classList.remove("open");
      el.querySelectorAll(".sliding-hover").forEach(function (x) { x.classList.remove("sliding-hover"); });
      setTimeout(function () { el.classList.remove("closing"); }, 180);
    }
    function show(el) {
      if (!el || openEl === el) return;
      if (openEl) visClose(openEl);
      openEl = el; ensureBd().classList.add("open");
      el.classList.remove("closing"); el.classList.add("open");
      var sk = "ipcPScroll:" + (/theme/i.test(el.id || "") ? "theme" : "nav");
      if (!el._ipcSB) { el._ipcSB = true; el.addEventListener("scroll", function () { try { sessionStorage.setItem(sk, String(el.scrollTop)); } catch (e) {} }, { passive: true }); }
      try { var v = sessionStorage.getItem(sk); if (v !== null) el.scrollTop = parseInt(v, 10) || 0; } catch (e) {}
      if (!locked) { locked = true; sl.lock(); }
    }
    function hide(el) {
      if (!el || openEl !== el) return;
      visClose(el); openEl = null;
      if (bd) bd.classList.remove("open");
      if (locked) { locked = false; sl.unlock(); }
      if (histPushed) { histPushed = false; try { history.back(); } catch (e) {} }
    }
    function open(el) {
      if (!el || openEl === el) return;
      var wasEmpty = !openEl;
      show(el);
      if (wasEmpty && histOn && !histPushed) { histPushed = true; try { history.pushState({ ipcStack: 1 }, ""); } catch (e) { histPushed = false; } }
    }
    function requestClose() {
      if (!openEl) return;
      if (histPushed) { try { history.back(); } catch (e) { hide(openEl); } }
      else hide(openEl);
    }
    function dismiss() {
      if (!openEl) return;
      histPushed = false;
      hide(openEl);
    }
    document.addEventListener("keydown", function (e) { if (e.key === "Escape") requestClose(); });
    window.addEventListener("popstate", function () { if (histPushed) { histPushed = false; if (openEl) hide(openEl); } });
    return {
      open: open, close: hide, requestClose: requestClose, dismiss: dismiss,
      toggle: function (el) { if (openEl === el) requestClose(); else open(el); },
      set: function (el, on) { if (on) show(el); else hide(el); },
      isOpen: function (el) { return openEl === el; }, top: function () { return openEl; },
      enableHistory: function () { histOn = true; }
    };
  }
  /* ---------- 语言胶囊：顶栏语言钮内芯（图标 + 当前语言名），切换逻辑由各站绑定 click 后调用方处理 ---------- */
  function langCapsuleInner(lang) {
    return "<svg viewBox='0 0 24 24'><circle cx='12' cy='12' r='10'></circle><line x1='2' y1='12' x2='22' y2='12'></line><path d='M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z'></path></svg><span id='langText'>" + (lang === "en" ? "English" : "中文") + "</span>";
  }
  function swatchHTML(lang, curIdx) {
    return THEMES.map(function (t, i) {
      return "<div class='swatch-item" + (i === curIdx ? " active" : "") + "' data-theme-idx='" + i + "'><span class='swatch-orb' style='background:linear-gradient(135deg," + t.orb1 + " 0%," + t.orb2 + " 65%," + t.refreshBg + " 100%)'></span><span class='swatch-label'>" + (lang === "en" ? t.nameEn : t.name) + "</span></div>";
    }).join("");
  }
  /* ---------- 主题按钮图标与面板：单枚流内 SVG（media 家族机制），JS 按当前模式换内容，不叠放、不靠选择器点亮 ---------- */
  var MODE_ICONS = {
    light: '<svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><circle cx="12" cy="12" r="4" stroke="currentColor" stroke-width="1.8"/><path d="M12 3v2.5M12 18.5V21M3 12h2.5M18.5 12H21M5.6 5.6l1.8 1.8M16.6 16.6l1.8 1.8M18.4 5.6l-1.8 1.8M7.4 16.6l-1.8 1.8" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>',
    dark: '<svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><circle cx="12" cy="12" r="8.5" stroke="currentColor" stroke-width="1.8"/><path d="M12 3.5a8.5 8.5 0 0 1 0 17z" fill="currentColor"/></svg>',
    black: '<svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M20 14.5A8.5 8.5 0 1 1 9.5 4a7 7 0 0 0 10.5 10.5Z" fill="currentColor"/></svg>'
  };
  function modeIcon(mode) { return MODE_ICONS[mode] || MODE_ICONS.black; }
  function themePanelHTML(lang) {
    var t = PANEL_TEXT;
    return "<div class='theme-popover-panel' id='themePopover'><div class='panel-header'><span class='panel-title' id='ptTitle'>" + (lang === "en" ? t.title.en : t.title.zh) + "</span><span class='panel-hint' id='ptHint'>" + (lang === "en" ? t.hint.en : t.hint.zh) + "</span></div><div class='theme-swatch-grid' id='themeSwatchGrid'></div></div>";
  }
  return {
    THEMES: THEMES, DARK: DARK, PANEL_TEXT: PANEL_TEXT,
    readA: readA, writeA: writeA,
    pressDrag: pressDrag, createStack: createStack, makeScrollLock: makeScrollLock,
    langCapsuleInner: langCapsuleInner, swatchHTML: swatchHTML,
    modeIcon: modeIcon, themePanelHTML: themePanelHTML,
    PRESS_MS: 320, VIBRATE_OPEN: 18, VIBRATE_SLIDE: 8
  };
})();
