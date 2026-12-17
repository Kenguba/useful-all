/* 基德盘搜 · 12 色弥散主题 + 日夜 + 中英（2026-11-06 接入，与 ai/skill/ip/2fa/phone/ui 同族实现）
   - 主题色值与 ai 站线上 THEMES12 逐值一致，另加 orb3（新稿三光斑的第三色，取自新稿）
   - 偏好存储：本站 localStorage（pan-theme-idx / pan-dark / pan-lang）+ 跨子域名 Cookie A 双写，A 优先
   - 页面壳的早期脚本已按同一口径在首帧写入变量防闪；本文件负责交互（单击切日夜、长按开面板滑动/点选、语言切换）
   - 只管外壳偏好与译文，不碰数据与业务逻辑 */
(function () {
  "use strict";

  var THEMES = window.SiteCommon.THEMES;
  var SUN = '<circle cx="12" cy="12" r="4"></circle><line x1="12" y1="2" x2="12" y2="4.5"></line><line x1="12" y1="19.5" x2="12" y2="22"></line><line x1="4.93" y1="4.93" x2="6.7" y2="6.7"></line><line x1="17.3" y1="17.3" x2="19.07" y2="19.07"></line><line x1="2" y1="12" x2="4.5" y2="12"></line><line x1="19.5" y1="12" x2="22" y2="12"></line><line x1="4.93" y1="19.07" x2="6.7" y2="17.3"></line><line x1="17.3" y1="6.7" x2="19.07" y2="4.93"></line>';
  var HALF = '<circle cx="12" cy="12" r="9"></circle><path d="M12 3a9 9 0 0 1 0 18z" fill="currentColor" stroke="none"></path>';
  var MOON = '<path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" fill="currentColor" stroke="none"></path>';

  /* ---------- 偏好状态：早期脚本已算好（window.__panPref）则直接用，否则同口径重算 ---------- */
  function readSharedA() { return window.SiteCommon.readA(); }
  var pref = window.__panPref || null;
  if (!pref) {
    pref = { t: 11, d: false, b: false, l: "zh", hadLocal: false, hadA: false };
    try {
      var li = localStorage.getItem("pan-theme-idx"), ld = localStorage.getItem("pan-dark"), ll = localStorage.getItem("pan-lang");
      if (li !== null || ld !== null || ll !== null) pref.hadLocal = true;
      if (li !== null) { var n = parseInt(li, 10); if (n >= 0 && n < 12) pref.t = n; }
      if (ld !== null) pref.d = ld === "1";
      var lb = null; try { lb = localStorage.getItem("pan-black"); } catch (e) {}
      if (lb !== null) pref.b = lb === "1";
      if (ll === "en" || ll === "zh") pref.l = ll;
    } catch (e) {}
    var a0 = readSharedA();
    if (a0) { pref.hadA = true; pref.t = a0.t - 1; pref.d = a0.m === "0" || a0.m === "2"; pref.b = a0.m === "2"; pref.l = a0.l === "1" ? "en" : "zh"; }
  }
  var state = { t: pref.t, d: !!pref.d, b: !!pref.b, l: pref.l === "en" ? "en" : "zh" };

  function saveLocal() {
    try {
      localStorage.setItem("pan-theme-idx", String(state.t));
      localStorage.setItem("pan-dark", state.d ? "1" : "0");
      localStorage.setItem("pan-black", state.b ? "1" : "0");
      localStorage.setItem("pan-lang", state.l);
    } catch (e) {}
  }
  function writeSharedA() { window.SiteCommon.writeA({ lang: state.l, mode: state.b ? "black" : (state.d ? "dark" : "light"), themeIdx: state.t }); }
  function commit() { saveLocal(); writeSharedA(); }

  /* ---------- 主题应用 ---------- */
  function applyTheme(idx) {
    var t = THEMES[idx];
    if (!t) return;
    state.t = idx;
    var root = document.documentElement;
    root.style.setProperty("--orb-color-1", t.orb1);
    root.style.setProperty("--orb-color-2", t.orb2);
    root.style.setProperty("--orb-color-3", t.orb3 || t.orb1);
    root.style.setProperty("--refresh-btn-bg", t.refreshBg);
    root.style.setProperty("--send-circle-bg", t.sendCircleBg);
    root.style.setProperty("--theme-accent", t.accent);
    root.style.setProperty("--theme-tag-bg", t.tagBg);
    root.style.setProperty("--theme-tag-text", t.tagText);
    root.style.setProperty("--search-glow", t.glow);
    if (t.isHolo) root.setAttribute("data-holo", "true"); else root.removeAttribute("data-holo");
    if (state.b) root.style.removeProperty("--page-bg");
    else if (state.d) root.style.removeProperty("--page-bg");
    else root.style.setProperty("--page-bg", t.pageBg);
    var mtc = document.querySelector('meta[name="theme-color"]');
    if (mtc) mtc.setAttribute("content", state.b ? "#000000" : (state.d ? "#090D16" : t.pageBg));
    var items = document.querySelectorAll(".theme-swatch-item");
    Array.prototype.forEach.call(items, function (el) {
      el.classList.toggle("active", Number(el.getAttribute("data-theme-idx")) === idx);
    });
  }
  /* 三态 mode：light / dark / black（对应 Cookie A 日夜位 1 / 0 / 2），图标按 mode 三值切换：light 太阳、dark 半实心圆、black 全实心月亮；界面不显示状态名 */
  var ICON_PATHS = { light: SUN, dark: HALF, black: MOON };
  function modeOf() { return state.b ? "black" : (state.d ? "dark" : "light"); }
  var iconMode = null, iconTimer = null;
  function swapModeIcon(mode) {
    var ic = document.getElementById("sunMoonIcon"); if (!ic) return;
    if (iconMode === null) { ic.innerHTML = ICON_PATHS[mode]; iconMode = mode; return; }
    if (iconMode === mode) return; iconMode = mode;
    ic.classList.add("icon-out");
    clearTimeout(iconTimer);
    iconTimer = setTimeout(function () { ic.innerHTML = ICON_PATHS[mode]; ic.classList.remove("icon-out"); }, 210);
  }
  function setDark(on) {
    state.d = !!on; if (!state.d) state.b = false;
    var root = document.documentElement;
    if (state.d) root.setAttribute("data-dark", "true"); else root.removeAttribute("data-dark");
    root.setAttribute("data-mode", modeOf());
    swapModeIcon(modeOf());
    applyTheme(state.t);
  }

  /* ---------- 外壳译文（只译界面框架文案，资源数据原文不动） ---------- */
  var I18N = {
    "搜索首页": "Home", "热播榜": "Trending", "每日更新": "Daily Updates", "热搜榜": "Hot Searches",
    "求片": "Request", "安装": "Install", "全部网盘": "All Clouds", "迅雷": "Xunlei", "磁力": "Magnet",
    "搜索": "Search", "大家都在搜": "Trending now", "站点公告": "Notice", "热门搜索": "Popular Searches",
    "全部更新 →": "All updates →", "浏览每日更新 →": "Browse all updates →", "发现更多 →": "Discover more →", "全部 →": "View all →",
    "影视分类": "Category", "内容": "Type", "排序": "Sort", "推荐": "For You", "全部": "All",
    "本周热门": "This Week", "今日热门": "Today", "该分类暂无快照数据": "No snapshot data in this category",
    "保持联系": "Stay in Touch", "点击放大查看": "Tap to enlarge", "获取资源": "Get Resource", "我知道了": "Got It",
    "告诉我们你需要的资源。邮箱选填。": "Tell us what you are looking for. Email is optional",
    "求片已提交，感谢你的反馈。": "Request submitted. Thank you", "需要的资源": "Resource needed",
    "必填": "Required", "选填": "Optional", "邮箱": "Email", "可留空": "Optional",
    "提交求片": "Submit Request", "完成": "Done", "发现": "Discover", "安装到桌面": "Add to Home Screen",
    "条目视图": "List", "网格视图": "Grid", "网盘筛选": "Cloud Filter", "刷新": "Refresh",
    "无符合条件的更新": "No matching updates", "快照内无符合条件的更新": "No matching updates in snapshot",
    "查看相关资源": "View related resources", "资源详情": "Resource Details", "正在加载…": "Loading…",
    "APP 下载": "App Download", "安卓客户端": "Android App", "苹果桌面版": "iOS Home Screen",
    "申请友情链接": "Apply for a Friend Link", "提交申请": "Submit Application",
    "网站名称": "Site Name", "网站网址": "Site URL", "图标网址（可选）": "Icon URL (optional)",
    "联系方式（仅管理员可见）": "Contact (admin only)", "网站简介": "Site Description",
    "本站信息": "Site Info", "收录要求": "Requirements", "搜索每日更新": "Search daily updates",
    "好内容，": "Great Content, ", "一搜就有": "One Search Away",
    "新发布与追更内容，随时发现更新": "New releases and updates, discover anytime",
    "看看大家正在寻找什么": "See what everyone is looking for",
    "从热门榜单，发现下一部好内容": "Find your next favorite from the charts",
    "新发布与追更内容 · 共 ": "New and updated · ", " 项": " items",
    "电影": "Movies", "剧集": "Series", "动漫": "Anime", "综艺": "Variety",
    "12色弥散主题": "12 Diffuse Themes", "长按滑动或点击选择": "Long-press, slide or tap to pick",
    "⚡ 夸克网盘搜索 · 迅雷会员特权直达 · 磁力聚合": "⚡ Quark Search · Xunlei Privilege Direct · Magnet Index"
  };
  var I18N_REV = {};
  Object.keys(I18N).forEach(function (k) { I18N_REV[I18N[k]] = k; });
  var PH = { "搜索你想找的资源": "Search movies, shows, anime…", "搜索每日更新": "Search daily updates",
    "填写名称，也可补充年份、季度或版本": "Name, plus year, season or version if you like", "可留空": "Optional" };
  var PH_REV = {};
  Object.keys(PH).forEach(function (k) { PH_REV[PH[k]] = k; });

  var i18nBusy = false;
  function applyI18n() {
    if (i18nBusy || !document.body) return;
    var toEn = state.l === "en";
    var dict = toEn ? I18N : I18N_REV, ph = toEn ? PH : PH_REV;
    i18nBusy = true;
    try {
      var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, {
        acceptNode: function (node) {
          var p = node.parentNode;
          if (!p || p.nodeName === "SCRIPT" || p.nodeName === "STYLE" || p.nodeName === "TEXTAREA") return NodeFilter.FILTER_REJECT;
          return dict.hasOwnProperty(node.nodeValue.trim()) ? NodeFilter.FILTER_ACCEPT : NodeFilter.FILTER_SKIP;
        }
      });
      var nodes = [], n;
      while ((n = walker.nextNode())) nodes.push(n);
      nodes.forEach(function (node) {
        var raw = node.nodeValue, key = raw.trim();
        node.nodeValue = raw.replace(key, dict[key]);
      });
      Array.prototype.forEach.call(document.querySelectorAll("input[placeholder], textarea[placeholder]"), function (el) {
        var v = el.getAttribute("placeholder");
        if (v && ph.hasOwnProperty(v)) el.setAttribute("placeholder", ph[v]);
      });
      var lt = document.getElementById("langText");
      if (lt) lt.textContent = toEn ? "EN" : "中文";
      document.documentElement.setAttribute("lang", toEn ? "en" : "zh-CN");
    } catch (e) {}
    i18nBusy = false;
  }
  var i18nTimer = null;
  function watchI18n() {
    if (!window.MutationObserver || !document.body) return;
    var ob = new MutationObserver(function () {
      if (state.l !== "en" || i18nBusy) return;
      clearTimeout(i18nTimer);
      i18nTimer = setTimeout(applyI18n, 60);
    });
    ob.observe(document.body, { childList: true, subtree: true });
  }

  /* ---------- 外壳挂接（app.js renderShell 插入顶栏后调用） ---------- */
  var bound = false;
  function bindShell() {
    if (bound) return;
    var btn = document.getElementById("darkModeBtn");
    if (!btn) return;
    bound = true;

    var grid = document.getElementById("themeSwatchGrid");
    function renderSwatches() {
      if (!grid) return;
      grid.innerHTML = THEMES.map(function (t, idx) {
        return '<div class="theme-swatch-item' + (idx === state.t ? " active" : "") + '" data-theme-idx="' + idx + '">' +
          '<span class="swatch-orb-preview" style="background:linear-gradient(135deg,' + t.orb1 + " 0%," + t.orb2 + " 65%," + t.refreshBg + ' 100%)"></span>' +
          '<span class="swatch-label">' + (state.l === "en" ? t.nameEn : t.name) + "</span></div>";
      }).join("");
      Array.prototype.forEach.call(grid.querySelectorAll(".theme-swatch-item"), function (el) {
        el.addEventListener("click", function () {
          applyTheme(Number(el.getAttribute("data-theme-idx")));
          commit();
          closePanel();
        });
      });
    }
    function openPanel() {
      var pop = document.getElementById("themePopover"), bd = document.getElementById("themeBackdrop");
      if (pop) pop.classList.add("open");
      if (bd) bd.classList.add("open");
      if (navigator.vibrate) try { navigator.vibrate(18); } catch (e) {}
    }
    function closePanel() {
      var pop = document.getElementById("themePopover"), bd = document.getElementById("themeBackdrop");
      if (pop) pop.classList.remove("open");
      if (bd) bd.classList.remove("open");
      Array.prototype.forEach.call(document.querySelectorAll(".theme-swatch-item"), function (el) { el.classList.remove("sliding-hover"); });
    }

    renderSwatches();
    setDark(state.d);
    var bd = document.getElementById("themeBackdrop");
    if (bd) bd.addEventListener("click", closePanel);

    /* 单击切日夜 / 长按开面板，面板内滑动预选、松手定选（与 ai 站同手势） */
    window.SiteCommon.pressDrag({ el: btn, itemSelector: ".theme-swatch-item",
      onTap: function () {
        var pop = document.getElementById("themePopover");
        if (pop && pop.classList.contains("open")) closePanel();
        else { btn.classList.add("rotating"); setTimeout(function () { btn.classList.remove("rotating"); }, 520); if (!state.d) { state.b = false; setDark(true); } else if (!state.b) { state.b = true; setDark(true); } else setDark(false); commit(); }
      },
      onOpen: function () { openPanel(); },
      onSlide: function (item) { if (item) { applyTheme(Number(item.getAttribute("data-theme-idx"))); if (navigator.vibrate) try { navigator.vibrate(8); } catch (err) {} } },
      onSelect: function () { commit(); closePanel(); }
    });

    var langBtn = document.getElementById("langBtn");
    if (langBtn) langBtn.addEventListener("click", function () {
      state.l = state.l === "en" ? "zh" : "en";
      commit();
      renderSwatches();
      applyTheme(state.t);
      applyI18n();
    });

    /* 种子：本站有存量偏好但还没有 Cookie A 时，首次打开把现值写入 A（全站通用规则） */
    if (!pref.hadA && pref.hadLocal) writeSharedA();
    if (state.l === "en") applyI18n();
    watchI18n();
  }

  window.PanTheme = { bindShell: bindShell, themes: THEMES };
})();
