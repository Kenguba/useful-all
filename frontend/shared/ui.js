/* shared source: ui application logic. Loaded by BOTH the standalone
 * page (frontend/pages/ui-design/index.html) and the hub module
 * (hub/modules/ui) — one copy; hub integration hooks live in the
 * module plumbing, not here. */

var allThemes = window.SiteCommon.THEMES;
var CATALOG = { inspiration: null, resources: null, tools: null, portfolios: null };
var ALL_CATS = ["Galleries", "Reading", "Type & Colour", "Components", "Motion & 3D", "Icons", "Development", "Capture & Media", "Design & Canvas", "Productivity & Desktop", "AI & Agents", "Founders & Makers", "Design", "Creative Development", "Design Engineering", "Studios"];
var FINDS = null;

/* ================= 状态与板块文案 ================= */
var SECTION_META = {
  inspiration: { n: 137, titleEn: "Inspiration", titleZh: "Inspiration · 灵感画廊",
    descEn: "Galleries and references of interfaces that move and read well.",
    descZh: "精选动效流畅、排版考究的界面设计与网页灵感画廊" },
  resources: { n: 205, titleEn: "Resources", titleZh: "Resources · 设计与组件资源",
    descEn: "Fonts, colour, icons, imagery and reusable building blocks.",
    descZh: "字体、色彩、图标、视觉素材与可直接复用的前端组件原语" },
  tools: { n: 158, titleEn: "Tools", titleZh: "Tools · 设计与开发利器",
    descEn: "Practical software for designing, building and shipping.",
    descZh: "提升设计、编码、图像压缩与产品交付效率的实用软件工具" },
  portfolios: { n: 170, titleEn: "Portfolios", titleZh: "Portfolios · 创作者作品集",
    descEn: "Personal sites of designers, engineers and makers worth studying.",
    descZh: "值得深入研读的设计工程师、独立创作者与前端极客个人主页" }
};
var COLLECTIONS = ["inspiration", "resources", "tools", "portfolios"];
var PAGE = 24;

var state = { q: "", tag: "all", expanded: {}, themeIdx: 11, dark: false, black: false, lang: "zh" };

function esc(s){ return String(s == null ? "" : s).replace(/[&<>"']/g, function(c){ return {"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]; }); }
function pricingLabel(p){ return p === "free" ? "Free" : p === "freemium" ? "Freemium" : p === "paid" ? "Paid" : ""; }
function zh(){ return state.lang === "zh"; }

/* ================= 偏好存储：Cookie A 优先，其次本站 localStorage =================
   Cookie A 格式：第 1 位语言（0 中文 / 1 英语）、第 2 位日夜（0 黑 / 1 浅）、其余主题号 1–12
   无 A 且无本站记录时只用默认值，不写任何种子 */
function readCookieA(){
  var a = window.SiteCommon.readA();
  return a ? { idx: a.t - 1, dark: a.m === "0" || a.m === "2", black: a.m === "2", lang: a.l === "1" ? "en" : "zh" } : null;
}
function loadPrefs(){
  var a = readCookieA();
  if (a) return a;
  var p = { idx: 11, dark: false, black: false, lang: "zh" };
  try {
    var ti = localStorage.getItem("ui-theme-idx");
    if (ti !== null) { var n = parseInt(ti, 10); if (n >= 0 && n < 12) p.idx = n; }
    var dk = localStorage.getItem("ui-dark");
    if (dk !== null) p.dark = dk === "1";
    var bk = localStorage.getItem("ui-black");
    if (bk !== null) p.black = bk === "1";
    var lg = localStorage.getItem("ui-lang");
    if (lg === "en" || lg === "zh") p.lang = lg;
  } catch (e) {}
  /* black is a sub-state of dark (Cookie A maps m=2 to both): never accept
   * black without dark — an inconsistent stored pair (ui-black=1, ui-dark=0)
   * otherwise puts data-mode="black" on the root with light state, and the
   * hub shell paints the root pure black while the app renders light. */
  if (p.black) p.dark = true;
  return p;
}
function savePrefs(){
  try {
    localStorage.setItem("ui-theme-idx", String(state.themeIdx));
    localStorage.setItem("ui-dark", state.dark ? "1" : "0");
    localStorage.setItem("ui-black", state.black ? "1" : "0");
    localStorage.setItem("ui-lang", state.lang);
  } catch (e) {}
  window.SiteCommon.writeA({ lang: state.lang, mode: state.black ? "black" : (state.dark ? "dark" : "light"), themeIdx: state.themeIdx });
}

/* ================= Toast ================= */
var toastTimer = null;
function showToast(msg){
  var banner = document.getElementById("toastBanner");
  banner.textContent = msg;
  banner.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(function(){ banner.classList.remove("show"); }, 2400);
}

/* ================= 12 色主题 ================= */
function applyThemeByGlobalIndex(index){
  state.themeIdx = index;
  var themeObj = allThemes[index];
  if (!themeObj) return;
  var root = document.documentElement;
  root.style.setProperty("--orb-color-1", themeObj.orb1);
  root.style.setProperty("--orb-color-2", themeObj.orb2);
  root.style.setProperty("--refresh-btn-bg", themeObj.refreshBg);
  root.style.setProperty("--send-circle-bg", themeObj.sendCircleBg);
  root.style.setProperty("--theme-accent", themeObj.accent);
  root.style.setProperty("--theme-tag-bg", themeObj.tagBg);
  root.style.setProperty("--theme-tag-text", themeObj.tagText);
  root.style.setProperty("--search-glow", themeObj.glow);
  if (themeObj.isHolo) root.setAttribute("data-holo", "true");
  else root.removeAttribute("data-holo");
  if (!state.dark) root.style.setProperty("--page-bg", themeObj.pageBg);
  updateSwatchActiveState();
  syncTc();
}
function renderThemeSwatches(){
  var grid = document.getElementById("themeSwatchGrid");
  grid.innerHTML = allThemes.map(function(t, idx){
    var label = zh() ? t.name : t.nameEn;
    var isActive = idx === state.themeIdx ? " active" : "";
    var holoClass = t.isHolo ? " holo-animated" : "";
    return '<div class="theme-swatch-item' + isActive + '" data-theme-idx="' + idx + '">' +
      '<span class="swatch-orb-preview' + holoClass + '" style="background: linear-gradient(135deg, ' + t.orb1 + ' 0%, ' + t.orb2 + ' 65%, ' + t.refreshBg + ' 100%);"></span>' +
      '<span class="swatch-label">' + esc(label) + "</span></div>";
  }).join("");
  grid.querySelectorAll(".theme-swatch-item").forEach(function(el){
    el.addEventListener("click", function(){ selectThemeFromPanel(Number(el.getAttribute("data-theme-idx"))); });
  });
}
function updateSwatchActiveState(){
  document.querySelectorAll(".theme-swatch-item").forEach(function(el){
    el.classList.toggle("active", Number(el.getAttribute("data-theme-idx")) === state.themeIdx);
  });
}
function openThemePanel(){
  document.getElementById("themePopover").classList.add("open");
  document.getElementById("themeBackdrop").classList.add("open");
  if (navigator.vibrate) navigator.vibrate(18);
}
function closeThemePanel(){
  document.getElementById("themePopover").classList.remove("open");
  document.getElementById("themeBackdrop").classList.remove("open");
  document.querySelectorAll(".theme-swatch-item").forEach(function(el){ el.classList.remove("sliding-hover"); });
}
function selectThemeFromPanel(idx){
  applyThemeByGlobalIndex(idx);
  savePrefs();
  closeThemePanel();
  var t = allThemes[idx];
  showToast(zh() ? "已切换主题：" + t.name : "Theme applied: " + t.nameEn);
}
document.getElementById("themeBackdrop").addEventListener("click", closeThemePanel);

/* 日夜切换（单击主题按钮） */
var SUN_ICON = '<circle cx="12" cy="12" r="4"></circle>' +
  '<line x1="12" y1="2" x2="12" y2="4.5"></line><line x1="12" y1="19.5" x2="12" y2="22"></line>' +
  '<line x1="4.93" y1="4.93" x2="6.7" y2="6.7"></line><line x1="17.3" y1="17.3" x2="19.07" y2="19.07"></line>' +
  '<line x1="2" y1="12" x2="4.5" y2="12"></line><line x1="19.5" y1="12" x2="22" y2="12"></line>' +
  '<line x1="4.93" y1="19.07" x2="6.7" y2="17.3"></line><line x1="17.3" y1="6.7" x2="19.07" y2="4.93"></line>';
var HALF_ICON = '<circle cx="12" cy="12" r="9"></circle><path d="M12 3a9 9 0 0 1 0 18z" fill="currentColor" stroke="none"></path>';
var MOON_ICON = '<path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" fill="currentColor" stroke="none"></path>';
/* 三态 mode：light / dark / black（对应 Cookie A 日夜位 1 / 0 / 2），图标按 mode 三值切换：light 太阳、dark 半实心圆、black 全实心月亮；界面不显示状态名 */
var ICON_PATHS = { light: SUN_ICON, dark: HALF_ICON, black: MOON_ICON };
function modeOf(){ return state.black ? "black" : (state.dark ? "dark" : "light"); }
var iconMode = null, iconTimer = null;
function swapModeIcon(mode){
  var icon = document.getElementById("sunMoonIcon"); if (!icon) return;
  if (iconMode === null) { icon.innerHTML = ICON_PATHS[mode]; iconMode = mode; return; }
  if (iconMode === mode) return; iconMode = mode;
  icon.classList.add("icon-out");
  clearTimeout(iconTimer);
  iconTimer = setTimeout(function(){ icon.innerHTML = ICON_PATHS[mode]; icon.classList.remove("icon-out"); }, 210);
}
function syncTc(){var m=document.getElementById("tcMeta");if(m){var v=getComputedStyle(document.documentElement).getPropertyValue("--page-bg").trim();if(v)m.setAttribute("content",v)}}
function setDark(on){
  state.dark = on; if (!on) state.black = false;
  var root = document.documentElement;
  if (on) {
    root.setAttribute("data-dark", "true");
    if (state.black) root.style.removeProperty("--page-bg"); else root.style.setProperty("--page-bg", "#090D16");
  } else {
    root.removeAttribute("data-dark");
    applyThemeByGlobalIndex(state.themeIdx);
  }
  root.setAttribute("data-mode", modeOf());
  swapModeIcon(modeOf());
  syncTc();
}
function toggleDarkMode(){
  var btn = document.getElementById("darkModeBtn");
  btn.classList.add("rotating");
  setTimeout(function(){ btn.classList.remove("rotating"); }, 450);
  if (!state.dark) { state.black = false; setDark(true); }
  else if (!state.black) { state.black = true; setDark(true); }
  else setDark(false);
  savePrefs();
}

/* 主题按钮手势：单击切日夜，长按开 12 色面板并可滑动预览 */
(function initThemeButtonGestures(){
  const btn=document.getElementById("darkModeBtn");
  window.SiteCommon.pressDrag({el:btn,itemSelector:".theme-swatch-item",
    onTap:()=>{const popover=document.getElementById("themePopover"); if(popover.classList.contains("open")) closeThemePanel(); else toggleDarkMode();},
    onOpen:()=>{openThemePanel()},
    onSlide:item=>{if(item){applyThemeByGlobalIndex(Number(item.getAttribute("data-theme-idx"))); if(navigator.vibrate)try{navigator.vibrate(8)}catch(e){}}},
    onSelect:()=>{savePrefs(); closeThemePanel()},
    onMiss:()=>{closeThemePanel()}
  });
})();

/* ================= 语言切换 ================= */
function applyLang(){
  var z = zh();
  document.documentElement.lang = z ? "zh-CN" : "en";
  document.getElementById("langText").textContent = z ? "中文" : "EN";
  document.getElementById("heroMainHeading").textContent = z
    ? "Designeer · 设计师与开发者精选目录"
    : "Designeer is a curated catalogue for designers and developers.";
  document.getElementById("heroLeadParagraph").textContent = z
    ? "设计灵感、UI 资源、开发工具与个人作品集，每一条均由人工审阅；下方展示来自全网的最新视觉佳作"
    : "Design inspiration, UI resources, tools and portfolios, each reviewed by hand. Below, the latest visual work picked from across the web.";
  document.getElementById("updateTime").textContent = z ? "2026-11-06 更新 · 共 827 条精选" : "Updated 6 Nov 2026 · 827 entries";
  document.getElementById("refreshBtnText").textContent = z ? "刷新数据" : "Refresh";
  document.getElementById("search").placeholder = z ? "搜索名称、简介或分类标签..." : "Search names, taglines, categories...";
  document.getElementById("sidebarBrandDesc").textContent = z
    ? "人工严选的界面设计、组件库、AI 工具与创作者资源目录"
    : "A curated collection of interface craft, component libraries, AI tools, and resources for builders.";
  document.getElementById("sidebarBrowseLabel").textContent = z ? "分类浏览" : "BROWSE";
  var navLabels = z
    ? { home: "首页", finds: "海报", inspiration: "灵感", resources: "资源", tools: "工具", portfolios: "作品集" }
    : { home: "Home", finds: "Finds", inspiration: "Inspiration", resources: "Resources", tools: "Tools", portfolios: "Portfolios" };
  document.querySelectorAll("[data-nav]").forEach(function(btn){
    var label = btn.querySelector("[data-nav-label]");
    if (label) label.textContent = navLabels[btn.getAttribute("data-nav")];
  });
  document.getElementById("sidebarSubmitText").textContent = z ? "提交作品" : "Submit Entry";
  document.getElementById("sidebarLoginText").textContent = z ? "策展人登录" : "Curator Sign In";
  document.getElementById("sidebarFooterNote").textContent = z
    ? "每条均经人工审阅；研究复刻版"
    : "Every entry reviewed by hand. Replica built for study.";
  document.getElementById("panelTitle").textContent = z ? "12色弥散主题" : "12 Diffuse Themes";
  document.getElementById("panelHint").textContent = z ? "长按滑动或点击选择" : "Long-press, slide or tap to pick";
  var findsSec = document.getElementById("finds");
  findsSec.querySelector("[data-finds-meta]").textContent = z ? "原站 157 幅 — 最新 24 期海报精选" : "157 on the original — 27 posters from the latest 24 below";
  findsSec.querySelector("[data-finds-desc]").textContent = z ? "来自全网独立设计师与开发者的最新视觉界面佳作" : "The latest visual work picked from across the web.";
  findsSec.querySelector("[data-empty]").textContent = z ? "没有符合搜索的海报" : "No finds match your search.";
  COLLECTIONS.forEach(function(k){
    var sec = document.getElementById(k);
    var meta = SECTION_META[k];
    sec.querySelector("[data-sec-title]").textContent = z ? meta.titleZh : meta.titleEn;
    sec.querySelector("[data-sec-count]").textContent = z ? meta.n + " 条" : meta.n + " entries";
    sec.querySelector("[data-sec-desc]").textContent = z ? meta.descZh : meta.descEn;
    sec.querySelector("[data-empty]").textContent = z ? "没有符合当前筛选的条目" : "No entries match your current filters.";
  });
  renderThemeSwatches();
  buildTagChips();
}
document.getElementById("langBtn").addEventListener("click", function(){
  state.lang = zh() ? "en" : "zh";
  applyLang();
  renderAll();
  savePrefs();
});

/* ================= 标签筛选（按真实分类生成） ================= */
function buildTagChips(){
  var bar = document.getElementById("subtagFilterBar");
  var cats = ALL_CATS.slice();
  var tags = ["all"].concat(cats).concat(["Free", "Freemium", "Paid"]);
  bar.innerHTML = tags.map(function(t){
    var label = t === "all" ? (zh() ? "全部标签" : "All Tags") : t;
    return '<button type="button" class="subtag-chip' + (state.tag === t ? " active" : "") + '" data-tag="' + esc(t) + '">' + esc(label) + "</button>";
  }).join("");
  bar.querySelectorAll(".subtag-chip").forEach(function(chip){
    chip.addEventListener("click", function(){
      state.tag = chip.getAttribute("data-tag");
      bar.querySelectorAll(".subtag-chip").forEach(function(c){ c.classList.toggle("active", c === chip); });
      renderAll();
    });
  });
}

/* ================= 条目渲染 ================= */
function matches(it){
  if (state.tag !== "all") {
    if (state.tag === "Free" && it.pricing !== "free") return false;
    if (state.tag === "Freemium" && it.pricing !== "freemium") return false;
    if (state.tag === "Paid" && it.pricing !== "paid") return false;
    if (state.tag !== "Free" && state.tag !== "Freemium" && state.tag !== "Paid" && it.cat !== state.tag) return false;
  }
  if (!state.q) return true;
  var hay = (it.name + " " + (it.tagline || "") + " " + (it.descZh || "") + " " + (it.cat || "") + " " + (it.host || "")).toLowerCase();
  return hay.indexOf(state.q) !== -1;
}
function cardHtml(it){
  var desc = zh() ? (it.descZh || it.tagline) : it.tagline;
  if (desc) desc = desc.replace(/\u3002$/, "");
  var chips = "";
  if (it.cat) chips += '<span class="designeer-badge">' + esc(it.cat) + "</span>";
  var pl = pricingLabel(it.pricing);
  if (pl) chips += '<span class="designeer-badge' + (it.pricing === "freemium" ? " pricing-freemium" : it.pricing === "paid" ? " pricing-paid" : "") + '">' + pl + "</span>";
  return '<a class="catalogue-card" href="' + esc(it.url) + '" target="_blank" rel="noopener">' +
    "<div>" +
      '<div class="card-header-line"><span class="card-title-text"><span>' + esc(it.name) + '</span><span class="card-arrow-icon">↗</span></span>' +
      (it.host ? '<span class="card-domain-hint">' + esc(it.host) + "</span>" : "") + "</div>" +
      '<p class="card-desc-text">' + esc(desc) + "</p>" +
    "</div>" +
    '<div class="card-tags-row">' + chips + "</div></a>";
}
var __lastFindsSig = "";
function renderCollection(key){
  if (!CATALOG[key]) { var g0 = document.querySelector('[data-grid="' + key + '"]'); if (g0) g0.innerHTML = ""; var b0 = document.querySelector('[data-more="' + key + '"]'); if (b0) b0.style.display = "none"; var s0 = document.getElementById(key); if (s0) s0.querySelector("[data-empty]").style.display = "none"; return 0; }
  var grid = document.querySelector('[data-grid="' + key + '"]');
  var items = CATALOG[key].filter(matches);
  var showAll = state.expanded[key] || !!state.q || state.tag !== "all";
  var shown = showAll ? items : items.slice(0, PAGE);
  grid.innerHTML = shown.map(cardHtml).join("");
  var btn = document.querySelector('[data-more="' + key + '"]');
  if (!showAll && items.length > PAGE) {
    btn.style.display = "";
    btn.textContent = zh() ? "显示全部 " + items.length + " 条" : "Show all " + items.length + " entries";
  } else { btn.style.display = "none"; }
  var sec = document.getElementById(key);
  sec.querySelector("[data-empty]").style.display = items.length ? "none" : "block";
  return items.length;
}
function renderFinds(){
  var grid = document.getElementById("findsGrid");
  if (!FINDS) { __lastFindsSig = ""; grid.innerHTML = ""; document.getElementById("finds").querySelector("[data-empty]").style.display = "none"; return; }
  var sig = state.tag + "|" + state.q + "|" + FINDS.length;
  if (sig === __lastFindsSig) return;
  __lastFindsSig = sig;
  var items = FINDS.filter(function(f){
    if (state.tag !== "all") return false;
    if (!state.q) return true;
    return (f.name + " " + (f.handle || "")).toLowerCase().indexOf(state.q) !== -1;
  });
  grid.innerHTML = items.map(function(f){
    var ratio = (f.w && f.h) ? ' style="aspect-ratio:' + f.w + "/" + f.h + '"' : "";
    return '<article class="find-poster-card">' +
      '<img class="poster-img" decoding="async" data-src="' + esc(f.local) + '" alt="Find by ' + esc(f.name) + '"' + ratio + ">" +
      '<div class="poster-author-bar"><span class="poster-author-name">' + esc(f.name) + "</span>" +
      (f.handle ? '<span class="poster-author-handle">@' + esc(f.handle) + "</span>" : "") + "</div></article>";
  }).join("");
  bindPosterLazy(grid);
  document.getElementById("finds").querySelector("[data-empty]").style.display = items.length ? "none" : "block";
}
function renderAll(){
  var n = 0;
  COLLECTIONS.forEach(function(k){ n += renderCollection(k); });
  renderFinds();
  var note = document.getElementById("searchNote");
  if (state.q) {
    note.style.display = "block";
    note.textContent = zh() ? "共 " + n + " 条目录条目匹配「" + state.q + "」" : n + " catalogue entries match \u201C" + state.q + "\u201D";
  } else { note.style.display = "none"; }
}
document.querySelectorAll("[data-more]").forEach(function(btn){
  btn.addEventListener("click", function(){
    state.expanded[btn.getAttribute("data-more")] = true;
    renderCollection(btn.getAttribute("data-more"));
  });
});

/* ================= 搜索与重置 ================= */
var searchInput = document.getElementById("search");
var clearBtn = document.getElementById("clearBtn");
var debounce = null;
searchInput.addEventListener("input", function(){
  clearBtn.classList.toggle("visible", searchInput.value.length > 0);
  clearTimeout(debounce);
  debounce = setTimeout(function(){
    ensureAllData().then(function(){
      state.q = searchInput.value.trim().toLowerCase();
      renderAll();
    });
  }, 120);
});
clearBtn.addEventListener("click", function(){
  searchInput.value = "";
  clearBtn.classList.remove("visible");
  state.q = "";
  renderAll();
  searchInput.focus();
});
function resetFiltersAndHome(){
  state.q = "";
  state.tag = "all";
  searchInput.value = "";
  clearBtn.classList.remove("visible");
  buildTagChips();
  renderAll();
  navigate("home");
  showToast(zh() ? "已重置全部筛选" : "All filters reset");
}
document.getElementById("plusBtn").addEventListener("click", resetFiltersAndHome);
document.getElementById("refreshBtn").addEventListener("click", function(){
  var btn = this;
  btn.classList.add("spinning");
  setTimeout(function(){ btn.classList.remove("spinning"); }, 520);
  resetFiltersAndHome();
});
document.getElementById("searchGoBtn").addEventListener("click", function(){
  if (!searchInput.value.trim()) searchInput.focus();
  else document.getElementById("catalogueBody").scrollIntoView({ behavior: "smooth", block: "start" });
});

/* ================= 登录 / 提交 模态框（装饰性） ================= */
var authTabOrder = ["login", "register", "submit"];
function switchAuthTab(tabName){
  var idx = Math.max(0, authTabOrder.indexOf(tabName));
  var indicator = document.getElementById("authTabIndicator");
  if (indicator) indicator.style.transform = "translateX(" + (idx * 100) + "%)";
  document.querySelectorAll(".auth-tab-item").forEach(function(btn){
    btn.classList.toggle("active", btn.getAttribute("data-auth-tab") === tabName);
  });
  authTabOrder.forEach(function(t){
    var pane = document.getElementById("pane-" + t);
    if (pane) pane.classList.toggle("active", t === tabName);
  });
}
function openAuthModal(tab){
  switchAuthTab(tab || "login");
  document.getElementById("authModalBackdrop").classList.add("open");
}
function closeAuthModal(){ document.getElementById("authModalBackdrop").classList.remove("open"); }
document.getElementById("sidebarSubmitBtn").addEventListener("click", function(){ openAuthModal("submit"); });
document.getElementById("sidebarLoginBtn").addEventListener("click", function(){ openAuthModal("login"); });
document.getElementById("mobSubmitBtn").addEventListener("click", function(){ openAuthModal("submit"); });
document.getElementById("authCloseBtn").addEventListener("click", closeAuthModal);
document.getElementById("authModalBackdrop").addEventListener("click", function(e){ if (e.target === this) closeAuthModal(); });
document.querySelectorAll(".auth-tab-item").forEach(function(btn){
  btn.addEventListener("click", function(){ switchAuthTab(btn.getAttribute("data-auth-tab")); });
});
document.querySelectorAll("[data-clear]").forEach(function(btn){
  btn.addEventListener("click", function(){
    var el = document.getElementById(btn.getAttribute("data-clear"));
    if (el) { el.value = ""; el.focus(); }
  });
});
document.querySelectorAll("[data-eye]").forEach(function(btn){
  btn.addEventListener("click", function(){
    var el = document.getElementById(btn.getAttribute("data-eye"));
    if (!el) return;
    el.type = el.type === "password" ? "text" : "password";
    btn.classList.toggle("on", el.type === "text");
  });
});
[["pane-login", "login"], ["pane-register", "register"], ["pane-submit", "submit"]].forEach(function(pair){
  document.getElementById(pair[0]).addEventListener("submit", function(e){
    e.preventDefault();
    var mode = pair[1];
    if (mode === "submit") {
      var name = document.getElementById("subTitleInput").value.trim();
      closeAuthModal();
      showToast(zh() ? "已提交「" + name + "」，等待人工审阅" : 'Submitted "' + name + '" for hand review');
    } else {
      closeAuthModal();
      showToast(zh() ? "验证通过 · 欢迎来到 Designeer" : "Signed in to Designeer Curator Portal");
    }
  });
});
document.querySelectorAll("[data-social]").forEach(function(btn){
  btn.addEventListener("click", function(){
    var provider = btn.getAttribute("data-social");
    closeAuthModal();
    showToast(zh() ? "已通过 " + provider + " 登录" : "Signed in with " + provider);
  });
});

/* ================= 单页视图路由（就地切换 + hash + 返回恢复） ================= */
var VIEWS = ["home", "finds", "inspiration", "resources", "tools", "portfolios"];
var SECTION_IDS = ["finds", "inspiration", "resources", "tools", "portfolios"];
var currentView = "home";
function viewFromHash(){
  var h = (location.hash || "").replace(/^#/, "");
  return VIEWS.indexOf(h) !== -1 ? h : "home";
}
function showView(view, scrollTop){
  if (VIEWS.indexOf(view) === -1) view = "home";
  currentView = view;
  var isHome = view === "home";
  document.getElementById("heroBlock").style.display = isHome ? "" : "none";
  document.getElementById("pageFooter").style.display = isHome ? "" : "none";
  SECTION_IDS.forEach(function(id){
    document.getElementById(id).style.display = (isHome || view === id) ? "" : "none";
  });
  document.querySelectorAll("[data-nav]").forEach(function(btn){
    btn.classList.toggle("active", btn.getAttribute("data-nav") === view);
  });
  if (scrollTop) window.scrollTo(0, 0);
  if (view === "finds") loadFinds();
  else if (COLLECTIONS.indexOf(view) !== -1) loadCollection(view);
}
function navigate(view){
  if (view === currentView && location.hash === "#" + view) { showView(view, true); return; }
  history.pushState(null, "", "#" + view);
  showView(view, true);
}
document.querySelectorAll("[data-nav]").forEach(function(btn){
  btn.addEventListener("click", function(){ navigate(btn.getAttribute("data-nav")); });
});
var brandHome = document.getElementById("brandHome");
brandHome.addEventListener("click", function(){ navigate("home"); });
brandHome.addEventListener("keydown", function(e){ if (e.key === "Enter" || e.key === " ") { e.preventDefault(); navigate("home"); } });
window.addEventListener("hashchange", function(){ showView(viewFromHash(), false); });
window.addEventListener("popstate", function(){ showView(viewFromHash(), false); });

/* ================= 数据按需加载（瘦身拆分：数据在 data/ 下按集合分文件） =================
   打开先出 UI；首个集合与 Finds 紧随拉取，其余集合顺序预热，
   切视图时该集合插队，搜索时先补齐未拉集合再渲染。拉过缓存、不重复请求 */
var __dataPromises = {};
function loadCollection(key){
  if (CATALOG[key]) return Promise.resolve();
  if (!__dataPromises[key]) {
    __dataPromises[key] = fetch("data/" + key + ".json").then(function(r){ return r.json(); }).then(function(d){
      CATALOG[key] = d;
      renderCollection(key);
      if (state.q) renderAll();
    }).catch(function(){ delete __dataPromises[key]; });
  }
  return __dataPromises[key];
}
function loadFinds(){
  if (FINDS) return Promise.resolve();
  if (!__dataPromises.__finds) {
    __dataPromises.__finds = fetch("data/finds.json").then(function(r){ return r.json(); }).then(function(d){
      FINDS = d;
      renderFinds();
    }).catch(function(){ delete __dataPromises.__finds; });
  }
  return __dataPromises.__finds;
}
function ensureAllData(){
  return Promise.all(COLLECTIONS.map(loadCollection).concat([loadFinds()]));
}
function warmRemaining(){
  return Promise.all(COLLECTIONS.map(loadCollection).concat([loadFinds()]));
}

var __posterIO = null;
function bindPosterLazy(scope){
  var imgs = scope.querySelectorAll("img.poster-img[data-src]");
  if (!("IntersectionObserver" in window)) {
    imgs.forEach(function(im){ im.src = im.getAttribute("data-src"); im.removeAttribute("data-src"); });
    return;
  }
  if (!__posterIO) {
    __posterIO = new IntersectionObserver(function(es){
      es.forEach(function(en){
        if (en.isIntersecting) { var im = en.target; im.src = im.getAttribute("data-src"); im.removeAttribute("data-src"); __posterIO.unobserve(im); }
      });
    }, { rootMargin: "300px" });
  }
  imgs.forEach(function(im){ __posterIO.observe(im); });
}

/* ================= 初始化 ================= */
var PREFS = loadPrefs();
state.themeIdx = PREFS.idx;
state.lang = PREFS.lang;
state.black = !!PREFS.black; if (PREFS.dark) setDark(true); else { state.dark = false; document.documentElement.setAttribute("data-mode", modeOf()); swapModeIcon(modeOf()); }
applyThemeByGlobalIndex(state.themeIdx);
applyLang();
renderAll();
var initialView = viewFromHash();
showView(initialView, initialView !== "home");
if (initialView === "home" || initialView === "finds") loadFinds();
loadCollection(COLLECTIONS.indexOf(initialView) !== -1 ? initialView : "inspiration");
setTimeout(warmRemaining, 900);

  
;

/* 长按禁原生菜单（ken 定版）：控件 contextmenu 全局委托拦截，输入区放行 */
document.addEventListener("contextmenu",function(e){if(e.target.closest("input,textarea,[contenteditable]"))return;if(e.target.closest("button,a,[role='button']"))e.preventDefault()});

