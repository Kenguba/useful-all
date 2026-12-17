/* Motion Prompt — theme skin, delegated to the shared SiteCommon component.
   Skin only: the gallery logic (language, day/night toggle, rendering) stays in
   site.js / found.js. The 12-colour table, Cookie A read/write and theme names
   all come from window.SiteCommon (single source of truth at
   https://jpedu.asia/shared/site-common.js, local fallback site-common.js), so
   a theme chosen on any jpedu.asia site applies here too.
   Cookie A format: digit 1 = language (0 Chinese, 1 English), digit 2 =
   day/night (0 dark, 1 light, 2 black), rest = theme 1-12. The day/night
   digit is in two-way sync with the UI: entering with A selects the mode
   (black included, it must not be overwritten by a plain dark write), and
   switching the UI here writes the digit back through SiteCommon.writeA. */
(function () {
  'use strict';
  var root = document.documentElement;

  var THEMES = window.SiteCommon.THEMES;
  var STR = {
    ja: { title: '12色テーマ', hint: '押して選択', pick: 'テーマを選ぶ', panel: 'テーマ' },
    en: { title: '12-colour themes', hint: 'Tap to choose', pick: 'Choose a theme', panel: 'Themes' },
    zh: { title: '12色弥散主题', hint: '长按滑动或点击选择', pick: '选择主题', panel: '主题' }
  };
  function uiLang() { var l = root.lang || 'zh'; return STR[l] ? l : 'zh'; }
  function $(s) { return document.querySelector(s); }
  function store(k, v) { try { localStorage.setItem(k, v); } catch (e) { /* private mode */ } }
  function read(k) { try { return localStorage.getItem(k); } catch (e) { return null; } }

  function readA() {
    var a = window.SiteCommon.readA();
    return a ? { l: a.l, dark: a.m !== '1', black: a.m === '2', idx: a.t - 1 } : null;
  }
  function writeA() {
    window.SiteCommon.writeA({ lang: uiLang(), mode: state.black ? 'black' : state.dark ? 'dark' : 'light', themeIdx: state.idx });
  }

  var state = { idx: 11, dark: false, black: false };
  (function init() {
    var ti = root.getAttribute('data-tidx');
    if (ti !== null) { var n = parseInt(ti, 10); if (n >= 0 && n < 12) state.idx = n; }
    state.dark = root.getAttribute('data-theme') === 'dark';
    state.black = root.getAttribute('data-mode') === 'black';
    if (state.black) state.dark = true;
    /* Seed Cookie A only from this site's own saved records, never from defaults. */
    if (!readA() && (read('mp-theme') !== null || read('mp-theme-idx') !== null)) writeA();
  })();

  function applyVisual(idx) {
    root.style.setProperty('--th-accent', THEMES[idx].accent);
    root.style.setProperty('--th-tag', THEMES[idx].tagBg);
    root.setAttribute('data-tidx', String(idx));
    if (idx === 11) root.setAttribute('data-holo', 'true'); else root.removeAttribute('data-holo');
    var mt = document.querySelector('meta[name="theme-color"]');
    if (mt) mt.setAttribute('content', state.black ? '#000000' : state.dark ? '#090D16' : THEMES[idx].pageBg);
  }

  /* Day/night: site.js / found.js own the #theme button and flip data-theme
     first (their listener was registered earlier); mirror the result into A and mp-theme
     (shared with the media-notes home page). */
  var themeBtn = $('#theme');
  if (themeBtn) themeBtn.addEventListener('click', function () {
    state.dark = root.getAttribute('data-theme') === 'dark';
    state.black = root.getAttribute('data-mode') === 'black';
    if (state.black) state.dark = true;
    applyVisual(state.idx);
    store('mp-theme', state.dark ? 'dark' : 'light');
    writeA();
  });

  /* Language: site.js / found.js own the language buttons and update
     root.lang first (their listeners were registered earlier); mirror the
     new language into Cookie A's language digit, keeping day/night + theme. */
  document.querySelectorAll('[data-lang]').forEach(function (b) {
    b.addEventListener('click', function () { labels(); builtLang = null; writeA(); });
  });

  /* ---------- theme picker ---------- */
  var pickBtn = $('#theme'), pop = $('#themePopover'), bd = $('#themeBackdrop'), grid = $('#themeSwatchGrid');
  if (!pickBtn || !pop || !bd || !grid) { applyVisual(state.idx); return; }

  function labels() {
    var s = STR[uiLang()];
    pop.setAttribute('aria-label', s.panel);
    var tt = $('#themePanelTitle'), hh = $('#themePanelHint');
    if (tt) tt.textContent = s.title;
    if (hh) hh.textContent = s.hint;
  }
  function markActive() {
    grid.querySelectorAll('.theme-swatch-item').forEach(function (el) {
      var on = Number(el.getAttribute('data-theme-idx')) === state.idx;
      el.classList.toggle('active', on);
      el.setAttribute('aria-pressed', on ? 'true' : 'false');
    });
  }
  var builtLang = null;
  var lastHover = null;
  function build(en) {
    builtLang = en;
    lastHover = null;
    grid.innerHTML = THEMES.map(function (t, i) {
      return '<div class="theme-swatch-item' + (i === state.idx ? ' active' : '') + '" data-theme-idx="' + i + '" role="button" tabindex="0" aria-pressed="' + (i === state.idx) + '">' +
        '<span class="swatch-orb-preview' + (t.isHolo ? ' holo-animated' : '') + '" style="background: linear-gradient(135deg, ' + t.orb1 + ' 0%, ' + t.orb2 + ' 65%, ' + t.refreshBg + ' 100%);"></span>' +
        '<span class="swatch-label">' + (en ? t.nameEn : t.name) + '</span></div>';
    }).join('');
  }
  function open() {
    var en = uiLang() === 'en';
    labels();
    if (builtLang !== en) build(en); else markActive();
    pop.classList.add('open'); bd.classList.add('open');
    pickBtn.setAttribute('aria-expanded', 'true');
  }
  function close(commitDone) {
    pop.classList.remove('open'); bd.classList.remove('open');
    pickBtn.setAttribute('aria-expanded', 'false');
    if (lastHover) { lastHover.classList.remove('sliding-hover'); lastHover = null; }
    if (!commitDone) { applyVisual(state.idx); markActive(); }
  }
  function commit(i) {
    state.idx = i;
    applyVisual(i);
    store('mp-theme-idx', String(i));
    writeA();
    markActive();
    close(true);
  }
  grid.addEventListener('pointerover', function (ev) {
    var el = ev.target && ev.target.closest ? ev.target.closest('.theme-swatch-item') : null;
    if (!el || el === lastHover) return;
    if (lastHover) lastHover.classList.remove('sliding-hover');
    el.classList.add('sliding-hover');
    lastHover = el;
    applyVisual(Number(el.getAttribute('data-theme-idx')));
  });
  grid.addEventListener('click', function (ev) {
    var el = ev.target && ev.target.closest ? ev.target.closest('.theme-swatch-item') : null;
    if (el) commit(Number(el.getAttribute('data-theme-idx')));
  });
  grid.addEventListener('keydown', function (ev) {
    if (ev.key !== 'Enter' && ev.key !== ' ') return;
    var el = ev.target && ev.target.closest ? ev.target.closest('.theme-swatch-item') : null;
    if (el) { ev.preventDefault(); commit(Number(el.getAttribute('data-theme-idx'))); }
  });
  /* Sun button: tap toggles day/night (site.js/found.js click), long-press opens the panel like the AI site */
  var longOpened = false;
  pickBtn.addEventListener('click', function (ev) {
    if (longOpened) { longOpened = false; ev.stopPropagation(); ev.preventDefault(); }
  }, true);
  if (window.SiteCommon && SiteCommon.pressDrag) {
    SiteCommon.pressDrag({ el: pickBtn, itemSelector: '.theme-swatch-item',
      onTap: function () { if (pop.classList.contains('open')) { longOpened = true; close(false); } },
      onOpen: function () { longOpened = true; open(); },
      onSlide: function (item) { if (item) applyVisual(Number(item.getAttribute('data-theme-idx'))); },
      onSelect: function (item) { commit(Number(item.getAttribute('data-theme-idx'))); } });
    window.addEventListener('pointerup', function () { setTimeout(function () { longOpened = false; }, 0); });
  }
  bd.addEventListener('click', function () { close(false); });
  document.addEventListener('keydown', function (ev) {
    if (ev.key === 'Escape' && pop.classList.contains('open')) close(false);
  });

  labels();
  applyVisual(state.idx);
})();

/* 长按禁原生菜单（ken 定版）：控件 contextmenu 全局委托拦截，输入区放行 */
document.addEventListener("contextmenu",function(e){if(e.target.closest("input,textarea,[contenteditable]"))return;if(e.target.closest("button,a,[role='button']"))e.preventDefault()});
