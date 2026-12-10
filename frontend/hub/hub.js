/* useful-budget hub shell runtime (phase 2: formal pipeline modules)
 * Loading order per repo README spec: UI first -> core data -> light-module
 * idle preload -> in-page lazy -> heavy on demand -> the rest deferred.
 * Modules are built by build-module.py (mechanical carry of each site's own
 * scripts); the shell only loads, mounts and suspends them. Module DOM and
 * state are never unloaded; exit suspends the module's window/document
 * listeners (its own unmount), re-entry resumes them — zero new requests.
 * Single-source markup (2026-12-06): pipeline modules keep NO ui.html copy
 * any more — the shell fetches each site's own index.html from its real
 * directory and extracts the [data-mod] fragment at runtime (see
 * fetchModuleUI), so hub and subdomain serve literally the same markup;
 * styles and app code were already single-sourced in frontend/shared/.
 */
(function () {
  'use strict';
  /* 入口分工（ken 2026-11-09）：总汇只在域名根部署时启用（jpedu.asia——模块
     与短路径全是根绝对路径）；在 github.io 的 /useful-budget/ 子路径部署下
     整体不激活，卡片走页面自带的相对链接跳各自单站，两边跳转逻辑不同。 */
  var hubPrefix = '';
  if (document.currentScript && document.currentScript.src) {
    try { hubPrefix = new URL(document.currentScript.src).pathname.replace(/\/hub\/hub\.js$/, ''); } catch (e) {}
  }
  if (hubPrefix && hubPrefix !== '/frontend') return;
  var BASE = '/frontend/hub/modules/';
  /* 资源版本戳：改任何 hub/模块文件，必须同步 bump 这里的 MV 与根 index.html 里 hub.js/hub.css 的 ?v=，
     否则 CDN 对 .js 有 4 小时缓存，会出现新 ui.html 配旧 module.js 的混搭（2026-11-09 实测 ip 模块中招） */
  var MV = '20261210a';
  var COMMON_V = '20261208a'; /* frontend/shared/common.css: rules shared by the five pipeline sheets, loaded first */
  var MODULES = {
    phone: { proj: 'cloud-phone', dir: '/frontend/pages/phone-cloud/', tier: 'light', cssV: '20261207m4' },
    '2fa': { proj: '2fa-auth',    dir: '/frontend/pages/2fa-auth/',    tier: 'light', cssV: '20261207m4' },
    skill: { proj: 'skill-board', dir: '/frontend/pages/skill-board/', tier: 'light', cssV: '20261207m7' },
    /* ai is on-demand (heaviest): never in the idle preload order; the
     * focus-card warm path downloads ui/css/js only.
     * uiUrl (2026-12-07): the module UI is fetched from the pipeline-
     * generated fragment.html — the [data-mod] markup of the site's own
     * index.html with the inline-board script removed — instead of the
     * full page, whose ~264KB inline board rode along only to be stripped.
     * lazyShops (ken decided 2026-12-07): true — shops.json defers to
     * first directory/search use; the behaviour lives in the shared ai.js
     * (loadShops is lazy in both entries), this flag records the switch. */
    ai:    { proj: 'ai-shop',     dir: '/frontend/pages/ai-shop/',     tier: 'ondemand', lazyShops: true, uiUrl: '/frontend/pages/ai-shop/fragment.html', cssV: '20261208b' },
    /* ip (phase 4; single-sourced 2026-12-06): ip never took the
     * shared-source split the other five did — its hub package stayed a
     * verbatim extraction copy (module.js ~114KB + module.css ~65KB of
     * the site's own code, drifting on every site edit). It therefore
     * joins pan as a sub-application: the frame loads its own index from
     * its real directory, the one copy ip.xxxxx.asia serves. Its code
     * (~187KB) probes realtime APIs the moment it boots, but a subapp
     * frame is created only on first entry and warm() skips subapps, so
     * nothing probes before the user actually enters — same guarantee
     * the ondemand tier gave it. */
    ip:    { proj: 'ip-check',    dir: '/frontend/pages/ip-check/',    tier: 'subapp', subapp: true },
    /* pan (phase 4): the only multi-file self-SPA. NOT extracted — mounted
     * as a sub-application: an iframe in the module root loads its own
     * index from its real directory and bootstraps in its own document
     * (its CSS, document click router and window scroll model are all
     * document-global; same-document mounting would fight the shell).
     * Its internal history entries are unstamped -> the A1 contract treats
     * them as module-internal, exactly like ai/skill state entries. */
    pan:   { proj: 'cloud-pan',   dir: '/frontend/pages/pan-cloud/',   tier: 'subapp', subapp: true },
    /* ui (phase 5, after ken picked slimming plan A): the standalone was
     * split first (data per collection in data/*.json, 27 posters as
     * files), so the pipeline module is ui 19K + css 51K + js 41K ~112K.
     * tier ondemand + focus warm (NOT in PRELOAD_ORDER): entering ui also
     * pulls finds.json + first collection data + near-viewport posters,
     * so idle-preloading only its code would save the smallest share and
     * disturb the verified 3-station preload order; the focus card is
     * the strong intent signal here, exactly like ai/ip. Its runtime
     * poster paths ("assets/posters/..." inside finds.json) are rebased
     * by the pipeline's per-mount relative-URL watcher. */
    ui:    { proj: 'ui-design',   dir: '/frontend/pages/ui-design/',   tier: 'ondemand', cssV: '20261207m5' },
    /* registry-only (ken, 2026-12-06): the six sites that stay OFF the
     * homepage — no portalProjects card, no fly-out entry, no preload.
     * They are registered so the shell can still reach each one as a
     * sub-application (deep link / programmatic entry only); the frame
     * loads the site's own index from its real directory, the single
     * copy its subdomain serves, and the standalone is untouched.
     * pc's architecture page rides inside pc's own directory tree;
     * media's motion sub-site inside media's. */
    pc:     { proj: 'pc-cloud',      dir: '/frontend/pages/pc-cloud/',      tier: 'subapp', subapp: true },
    wechat: { proj: 'wechat-bridge', dir: '/frontend/pages/wechat-bridge/', tier: 'subapp', subapp: true },
    blog:   { proj: 'blog-notes',    dir: '/frontend/pages/blog-notes/',    tier: 'subapp', subapp: true },
    media:  { proj: 'media-notes',   dir: '/frontend/pages/media-notes/',   tier: 'subapp', subapp: true },
    tech:   { proj: 'tech-notes',    dir: '/frontend/pages/tech-notes/',    tier: 'subapp', subapp: true },
    mail:   { proj: 'mail-inbox',    dir: '/frontend/pages/mail-inbox/',    tier: 'subapp', subapp: true }
  };
  var PRELOAD_ORDER = ['phone', '2fa', 'skill']; /* sequential, lightest first; code+ui only, never data */
  var byProj = {};
  Object.keys(MODULES).forEach(function (k) { byProj[MODULES[k].proj] = k; });
  /* card hrefs carry directory names, which differ from project names
   * for phone-cloud/pan-cloud: keyed by directory too, or grid taps on
   * those two miss the interception and navigate away (measured bug). */
  var byDir = {};
  Object.keys(MODULES).forEach(function (k) { byDir[MODULES[k].dir.split('/').slice(-2)[0]] = k; });

  /* ---------- fetch-once caches: a URL is requested at most once ---------- */
  var textCache = {}, jsonCache = {};
  function fetchText(url) {
    if (!textCache[url]) textCache[url] = fetch(url).then(function (r) {
      if (!r.ok) { delete textCache[url]; throw new Error(url + ' ' + r.status); }
      return r.text();
    });
    return textCache[url];
  }
  function fetchJSON(url) {
    if (!jsonCache[url]) jsonCache[url] = fetch(url).then(function (r) {
      if (!r.ok) { delete jsonCache[url]; throw new Error(url + ' ' + r.status); }
      return r.json();
    });
    return jsonCache[url];
  }
  var api = { fetchText: fetchText, fetchJSON: fetchJSON, modules: MODULES };

  /* shared preboot loader (the one copy): fetch a module's boot script
   * (no-cache, non-200 throws) and run it via the module's in-context
   * eval; failures log and fall through -- a module is never blocked. */
  function sharedPreboot(url, name, run) {
    return fetch(url, { cache: 'no-cache' }).then(function (r) {
      if (!r.ok) throw new Error('shared load ' + r.status + ' ' + url);
      return r.text();
    }).then(run).catch(function (err) { console.error('[hub ' + name + '] preboot failed', err); });
  }

  /* single-source module UI: fetch the site's OWN index.html from its
   * real directory and extract its [data-mod] fragment, scripts stripped
   * — exactly what build-module.py used to copy into ui.html by hand.
   * The parsed document is inert (nothing in it executes); the fragment
   * is the same markup the subdomain entry serves. fetchText caches the
   * page, so warm() and entry share the one request. A module with
   * cfg.uiUrl (ai) fetches that instead: the pipeline-generated fragment
   * of the same page — same markup, same extraction, no inline data. */
  function fetchModuleUI(name) {
    var cfg = MODULES[name];
    return fetchText(cfg.uiUrl || cfg.dir).then(function (html) {
      var doc = new DOMParser().parseFromString(html, 'text/html');
      var src = doc.querySelector('[data-mod="' + name + '"]') || doc.querySelector('[data-mod]');
      if (!src) throw new Error('no [data-mod] fragment in ' + cfg.dir);
      var scripts = src.querySelectorAll('script');
      for (var i = scripts.length - 1; i >= 0; i--) scripts[i].remove();
      return src.innerHTML;
    });
  }

  /* ---------- view layer ---------- */
  var view = document.createElement('div'); view.id = 'hubView';
  document.body.appendChild(view);

  var state = {};   // name -> {root, status, mod}
  var current = null;

  function rootFor(name) {
    if (state[name]) return state[name].root;
    var root = document.createElement('div');
    root.className = 'modRoot'; root.setAttribute('data-mod', name);
    view.appendChild(root);
    state[name] = { root: root, status: 'idle', mod: null };
    return root;
  }
  var cssWait = {};
  /* entry waits for this: markup mounts only after styles have landed. */
  function loadCssOnce(name) {
    if (cssWait[name]) return cssWait[name];
    var urls = [BASE + name + '/module.css?v=' + MV], sv = MODULES[name].cssV;
    if (sv) urls.unshift('https://jpedu.asia/frontend/shared/' + name + '.css?v=' + sv);
    urls.unshift('https://jpedu.asia/frontend/shared/common.css?v=' + COMMON_V);
    var p = Promise.all(urls.map(function (href) {
      return new Promise(function (res, rej) {
        var l = document.createElement('link');
        l.rel = 'stylesheet'; l.href = href;
        l.onload = res;
        /* a failed sheet rejects into enterModule's catch (its failure
         * note) instead of silently counting as loaded. */
        l.onerror = function () { rej(new Error('css failed ' + href)); };
        document.head.appendChild(l);
      });
    }));
    cssWait[name] = p;
    p.catch(function () { if (cssWait[name] === p) delete cssWait[name]; });
    return p;
  }
  function showRoot(name) {
    Object.keys(state).forEach(function (k) {
      state[k].root.classList.toggle('on', k === name);
    });
  }

  /* view switch (phase 13): the ONLY place a module becomes visible.
   * Entry used to light the empty #hubView on tap and let styles,
   * markup, app code and data arrive in paintable stages (measured:
   * home 6-7f -> blank 6-15f -> half-built -> finished). Now the
   * current view stays as it is while everything loads, and this runs
   * once, in a single task, after markup + preboot + mount() have all
   * landed. navSeq is the latest-entry token: a superseded load still
   * finishes and stays resident, but no longer switches the view.
   * The switch event is what index.html's fly-out cleanup waits for
   * before resetting the stack transforms — resetting earlier is the
   * ai one-frame home reappearance the old synchronous lighting hid. */
  var navSeq = 0;
  function commitSwitch(name, push) {
    if (current && current !== name) suspend(current);
    current = name;
    view.classList.add('on');
    showRoot(name);
    if (push !== false) {
      try { history.pushState(stamp(name), '', '/' + name); } catch (e) {}
    }
    window.dispatchEvent(new Event('hub:view-switched'));
  }

  function enterModule(name, push) {
    var cfg = MODULES[name]; if (!cfg) return Promise.resolve(false);
    var root = rootFor(name);
    var st = state[name];
    var myNav = ++navSeq;
    if (cfg.subapp) {
      if (st.frame) { commitSwitch(name, push); st.status = 'ready'; return Promise.resolve(true); }
      st.nav = myNav;
      return enterSubapp(name, root, st).then(function () {
        if (st.nav === navSeq) commitSwitch(name, push);
        return true;
      });
    }
    if (st.status === 'ready') {           /* re-entry: resume, zero requests */
      commitSwitch(name, push);
      if (st.mod && st.mod.mount) st.mod.mount(root, { standalone: false, api: api });
      return Promise.resolve(true);
    }
    if (st.status === 'loading') { st.nav = myNav; return st.promise || Promise.resolve(true); }
    st.status = 'loading';
    st.nav = myNav;
    var pushed = false;
    /* no placeholder skeleton (ken, 2026-11-09): the module's own
     * [data-mod] fragment is its real frame, header included; it is
     * injected below while the root is still invisible and the data
     * fills in behind the skeletons that page itself defines. */
    st.promise = Promise.all([loadCssOnce(name), fetchModuleUI(name), import(BASE + name + '/module.js?v=' + MV)]).then(function (r) {
      var mod = r[2];
      /* pre-paint theme (phase 12): module code loads in parallel;
       * preboot (see sharedPreboot) lands the persisted theme inline
       * on the module root BEFORE injection -- injecting first painted
       * the [data-mod] defaults (theme 01 blue) for the boot window. */
      var pre = (mod && mod.preboot) ? mod.preboot(root, sharedPreboot) : Promise.resolve();
      return pre.then(function () {
        root.innerHTML = r[1];                     /* frame + styles + theme land together */
        return mod;
      });
    }).then(function (mod) {
      st.mod = mod;
      /* pushed BEFORE mount, not at commit: ai/skill replaceState their
       * scroll-session state at app boot (inside mount); that write must
       * land on the module's own entry — their popstate logic and the A1
       * routing below assume it. Pushing after mount let it clobber the
       * home entry's {hubNav:0} stamp, so back never exited ai/skill.
       * The view switch still waits for mount in commitSwitch. */
      if (push) { try { history.pushState(stamp(name), '', '/' + name); pushed = true; } catch (e) {} }
      if (mod.mount) return mod.mount(root, { standalone: false, api: api });
      if (mod.init) return mod.init(root, api);
      return true;
    }).then(function () {
      st.status = 'ready';
      if (st.nav === navSeq) commitSwitch(name, pushed ? false : push);
      return true;
    }).catch(function (err) {
      st.status = 'idle'; st.promise = null;
      root.innerHTML = '<div style="padding:28px 18px;font-size:14px">加载失败，点返回后重试</div>';
      if (window.console) console.error('[hub]', name, err);
      /* surface the existing failure note; the view underneath is untouched. */
      if (st.nav === navSeq) commitSwitch(name, pushed ? false : push);
      return false;
    });
    return st.promise;
  }

  /* sub-application mount (pan): the frame is created ONCE and never
   * unloaded; exit only hides the root, so the app keeps its view,
   * scroll and internal history stack and re-entry is a pure
   * visibility switch with zero requests. The frame shows pan's own
   * page as-is — its static header paints first and its data zones
   * fill in behind its own skeletons (ken, 2026-11-09: no imitation
   * boot cover and no other redundant code; the cover that used to
   * sit here duplicated pan's home markup in hub.js/hub.css and is
   * removed for good). */
  function enterSubapp(name, root, st) {
    if (st.frame) { st.status = 'ready'; return Promise.resolve(true); }
    st.status = 'loading';
    root.classList.add('subappRoot');
    root.innerHTML = '';
    var f = document.createElement('iframe');
    f.className = 'subappFrame';
    f.title = name;
    /* resolves on the frame's load; enterModule switches only then. */
    return new Promise(function (res) {
      f.addEventListener('load', function () { attachSubappPtr(f); st.status = 'ready'; res(true); });
      f.src = MODULES[name].dir;
      root.appendChild(f);
      st.frame = f;
    });
  }
  function suspend(name) {
    var st = state[name];
    if (st && st.mod && st.mod.unmount) { try { st.mod.unmount(); } catch (e) {} }
  }
  function exitModule(push) {
    navSeq++;   /* an exit cancels any entry still loading (phase 13) */
    if (current) suspend(current);
    current = null;
    view.classList.remove('on');
    ptrHide();
    if (push) { try { history.pushState(stamp(null), '', '/'); } catch (e) {} }
  }

  /* ---------- history routing (A1 fix, phase 3) ----------
   * The shell stamps every history entry IT creates: {hubNav:n, hub:name}
   * for a module entry, {hubNav:n, hub:null} for a home entry, and stamps
   * the initial entry the same way at startup. popstate decisions are made
   * ONLY from those stamps:
   *   stamped module entry, not current -> enter it
   *   stamped module entry, already current -> nothing (the resident
   *     module's own popstate handlers own this event)
   *   stamped home entry -> leave the current module
   * An UNSTAMPED destination is never the shell's business while a module
   * is resident: it is one of the module's own entries (ai pushes
   * {musePcPopup} / {museSrcPopup} / {leaderNavSession, #grp-…}, skill
   * pushes {secNavSession, #sec-…}) or the module's entry whose stamp the
   * module itself overwrote — ai and skill both run
   * history.replaceState({…NavSession, y}, '', location.href) for their
   * scroll memory, ai at boot already. The old handler treated every
   * unstamped state as "go home", so closing ai's price popup with the
   * back button ejected the whole hub. With no module resident, an
   * unstamped destination whose URL is a module route can only be such a
   * stamp-overwritten module entry, so it is re-entered from the URL.
   * The exit path still works because the entry BELOW a module's entries
   * is always a shell-stamped one: backing past the module's territory
   * lands on a stamped home (or another module's) entry. */
  var hubSeq = 0;
  function stamp(name) { return { hubNav: ++hubSeq, hub: name || null }; }
  try { history.replaceState({ hubNav: 0, hub: null }, '', location.href); } catch (e) {}

  window.addEventListener('popstate', function (ev) {
    var s = ev.state;
    if (s && typeof s.hubNav === 'number') {
      if (s.hub && MODULES[s.hub]) { if (s.hub !== current) enterModule(s.hub, false); }
      else exitModule(false);   /* also when nothing is current: cancels a pending entry */
      return;
    }
    if (current) return; /* module-internal entry: the module handles it */
    var m = /^\/(\w+)$/.exec(location.pathname || '');
    if (m && MODULES[m[1]]) enterModule(m[1], false);
  });

  /* ---------- entry interception: home fly-out + card primary anchors ---- */
  function projFromHref(href) {
    var m = /frontend\/(?:pages\/)?([\w-]+)\//.exec(href || '');
    return m ? (byDir[m[1]] || byProj[m[1]]) : null;
  }
  document.addEventListener('click', function (ev) {
    var a = ev.target && ev.target.closest ? ev.target.closest('a.card-btn-primary') : null;
    if (!a) return;
    var name = projFromHref(a.getAttribute('href'));
    if (name) { ev.preventDefault(); ev.stopPropagation(); enterModule(name, true); }
  }, true);

  /* fly-out finish() in root index.html calls this before location.href */
  window.__hubTryEnter = function (proj) {
    var name = proj && byProj[proj.id];
    if (!name) return false;
    enterModule(name, true);
    return true;
  };

  /* ---------- preload: download only, never execute, never data ----------
   * ui via the same fetchText cache entry path; css via <link rel=preload
   * as=style> (same fetch type as the stylesheet applied later — a fetch()
   * warm + stylesheet apply double-downloads, phase-1 lesson); js via
   * modulepreload (download+parse, no evaluation). */
  var warmed = {};
  var commonWarmed = false;
  function warm(name) {
    if (!commonWarmed) {   /* the common sheet gates every pipeline entry — warm it with the first module */
      commonWarmed = true;
      var pc = document.createElement('link');
      pc.rel = 'preload'; pc.as = 'style'; pc.href = 'https://jpedu.asia/frontend/shared/common.css?v=' + COMMON_V;
      document.head.appendChild(pc);
    }
    if (MODULES[name] && MODULES[name].subapp) return; /* pan: any warm boots the app and fires realtime API calls — entry only */
    if (warmed[name] || (state[name] && state[name].status !== 'idle')) return; warmed[name] = 1;
    fetchText(MODULES[name].uiUrl || MODULES[name].dir).catch(function () {}); /* primes the fetchModuleUI cache key */
    var pl = document.createElement('link');
    pl.rel = 'preload'; pl.as = 'style'; pl.href = BASE + name + '/module.css?v=' + MV;
    document.head.appendChild(pl);
    var sv = MODULES[name].cssV;   /* the shared station sheet is what loadCssOnce actually waits on — warm it too */
    if (sv) {
      var ps = document.createElement('link');
      ps.rel = 'preload'; ps.as = 'style'; ps.href = 'https://jpedu.asia/frontend/shared/' + name + '.css?v=' + sv;
      document.head.appendChild(ps);
    }
    var l = document.createElement('link');
    l.rel = 'modulepreload'; l.href = BASE + name + '/module.js?v=' + MV;
    document.head.appendChild(l);
  }
  /* light tier: idle SEQUENTIAL preload once the home page is interactive.
   * A deep-link entry holds this preload until the landed module is ready:
   * warming other stations while the target module is still loading steals
   * the bandwidth it needs (measured: a /ip deep link pulled ~42K of other
   * stations first). Home entries schedule immediately, exactly as before;
   * the deep boot below releases the hold via scheduleIdlePreload(). */
  function idlePreload() {
    PRELOAD_ORDER.forEach(function (n, i) { setTimeout(function () { warm(n); }, i * 1500); });
  }
  var idleScheduled = false;
  function scheduleIdlePreload() {
    if (idleScheduled) return;
    idleScheduled = true;
    if ('requestIdleCallback' in window) requestIdleCallback(idlePreload, { timeout: 3500 });
    else setTimeout(idlePreload, 2500);
    setTimeout(function () { PRELOAD_ORDER.forEach(function (n) { if (!warmed[n]) warm(n); }); }, 9000);
  }
  var deepMatch = /^\/(\w+)$/.exec(location.pathname || '');
  var deepName = (deepMatch && MODULES[deepMatch[1]]) ? deepMatch[1] : null;
  if (!deepName) scheduleIdlePreload();

  /* focus card = strong intent: warm that module (code+ui only, no data) */
  var stackVp = document.getElementById('stackViewport');
  var warmTapTimer = 0;
  if (stackVp) stackVp.addEventListener('pointerup', function () {
    clearTimeout(warmTapTimer);
    warmTapTimer = setTimeout(function () {
      var cards = stackVp.querySelectorAll('.app-window-card');
      var vr = stackVp.getBoundingClientRect(), cx = vr.left + vr.width / 2, best = null, bd = 1e9;
      cards.forEach(function (c) {
        if (c.style.display === 'none') return;
        var r = c.getBoundingClientRect(), d = Math.abs(r.left + r.width / 2 - cx);
        if (d < bd) { bd = d; best = c; }
      });
      if (!best) return;
      var a = best.querySelector('a.card-btn-primary');
      var name = a && projFromHref(a.getAttribute('href'));
      if (name) warm(name);
    }, 650);
  });

  /* ---------- pull-to-refresh (phase 6 modules, phase 8 home) ----------
   * Standalone, each site scrolls at document level, so Android Chrome's
   * native pull-to-refresh works. In the hub the shell document never
   * scrolls (the root page pins it: overflow hidden + overscroll-behavior
   * none) and module content scrolls inside .modRoot instead — the native
   * gesture has nothing to grab and no in-page gesture replaced it, so
   * pulling at a module's top did nothing at all. The shell therefore
   * tracks the gesture itself and refreshes the current view the way the
   * standalone site would: pipeline modules via location.reload()
   * (a standalone refresh is the same full reload; the deep-link boot
   * then re-mounts the module through the normal path and re-fetches its
   * data), the pan sub-application by reloading only its frame.
   * Phase 8 (ken, on his home screenshot): the home view itself was the
   * last surface without it — trackPull gated on a current module, so a
   * pull on the home stack did literally nothing. The same tracker now
   * runs on the home view too (refresh = location.reload(), identical
   * semantics), gated by the home scroll model instead: the master
   * screen is the only scroller and only in grid mode (in stack mode it
   * is overflow:hidden and gesture-driven, so nothing can be scrolled
   * away from the top and a pull may engage anywhere). The stack's own
   * pointer gestures are unaffected: a downward drag still sinks the
   * focus card at its 0.25 ratio and springs back — and a pull must
   * stay predominantly vertical (see the dominance guard in trackPull),
   * so horizontal card swipes never arm the refresh.
   * A pull engages only while EVERY scrollable ancestor of the touched
   * element sits at its top (checked live on each move, so a gesture that
   * first scrolls a nested list up to its top starts counting from there),
   * and fires only past the threshold on release.
   * Phase 9 (ken): the stream itself is only guaranteed where
   * touch-action forbids the browser claiming the pan — the card
   * viewport had that declaration, the rest of the home did not, and on
   * ken's phone off-card pulls were claimed and cancelled before any
   * move reached this tracker. hub.css therefore declares the whole
   * stack-mode home screen touch-action:none (lifted in grid mode,
   * where the screen scrolls natively and the scrollTop gate rules).
   * Phase 10 (ken): the mirror-image correction — a pull that STARTS
   * on a home card must never refresh. The card surface is card
   * business (damped sink and spring-back, swipe, fly-out, tap), and
   * phases 8/9 arming the tracker there was overreach. The shell
   * tracker therefore takes a skipStart predicate and drops such a
   * touch at touchstart, before any tracking state is set — no disc,
   * no reload, the card's own gestures exactly as standalone. The
   * exclusion covers the focus card and every stacked neighbour's
   * exposed slice, in grid mode too; off-card starts keep the
   * phase-8/9 behaviour. Module views and the pan frame pass no
   * predicate and are tracked exactly as before. */
  var ptrEl = document.createElement('div'); ptrEl.id = 'hubPtr';
  ptrEl.innerHTML = '<svg viewBox="0 0 24 24" fill="none" stroke-width="2.6" stroke-linecap="round"><path d="M20 12a8 8 0 1 1-2.34-5.66"/></svg>';
  document.body.appendChild(ptrEl);
  var PTR_THRESHOLD = 72;
  function ptrShow(dy, spinning) {
    var lift = spinning ? 66 : Math.min(dy * 0.55, 66);
    ptrEl.style.opacity = (dy > 2 || spinning) ? '1' : '0';
    ptrEl.style.transform = 'translateY(' + (-52 + lift) + 'px)';
    ptrEl.classList.toggle('spin', !!spinning);
    if (!spinning) ptrEl.querySelector('svg').style.transform = 'rotate(' + (dy * 2.2) + 'deg)';
  }
  function ptrHide() {
    ptrEl.style.opacity = '0';
    ptrEl.style.transform = 'translateY(-52px)';
    ptrEl.classList.remove('spin');
  }
  function refreshCurrent() {
    var name = current;   /* null = the home view itself */
    ptrShow(0, true);
    setTimeout(function () {
      var st = name && state[name];
      if (name && MODULES[name].subapp && st && st.frame) {
        try { st.frame.contentWindow.location.reload(); ptrHide(); return; } catch (e) {}
      }
      location.reload();
    }, 380);
  }
  function trackPull(doc, scrollTopsOf, activeWhen, skipStart) {
    var startY = null, startX = 0, engX = 0, engaged = false, lastDy = 0, target = null;
    doc.addEventListener('touchstart', function (ev) {
      if (!activeWhen() || ev.touches.length !== 1) { if (engaged || startY !== null) ptrHide(); engaged = false; startY = null; return; }
      if (skipStart && skipStart(ev.target)) { engaged = false; startY = null; return; }
      target = ev.target; startY = ev.touches[0].clientY; startX = ev.touches[0].clientX; engaged = false; lastDy = 0;
    }, { passive: true });
    doc.addEventListener('touchmove', function (ev) {
      if (ev.touches.length !== 1) { if (engaged || startY !== null) { ptrHide(); engaged = false; startY = null; lastDy = 0; } return; }
      if (startY === null || !activeWhen()) return;
      var y = ev.touches[0].clientY, x = ev.touches[0].clientX;
      if (!engaged) {
        var dx = x - startX, dy = y - startY;
        if (dy < -4 || (Math.abs(dx) > 12 && Math.abs(dx) > Math.abs(dy) * 1.15)) {
          startY = null;  /* upward or predominantly-horizontal: not a pull */
          return;
        }
        if (dy <= 8) return;
        var tops = scrollTopsOf(target);
        if (tops && tops.every(function (t) { return t <= 0; })) { engaged = true; startY = y - 8; engX = x; }
        return;
      }
      lastDy = y - startY;
      if (lastDy <= 0) { ptrHide(); return; }
      /* predominantly-vertical guard: a diagonal drag (e.g. a stack
       * card swipe with downward drift, or a chip-row flick inside a
       * module) disarms instead of riding along toward a refresh */
      if (Math.abs(x - engX) > 40 && Math.abs(x - engX) > lastDy * 1.15) {
        ptrHide(); engaged = false; startY = null; lastDy = 0; return;
      }
      ptrShow(lastDy, false);
    }, { passive: true });
    function end() {
      if (engaged && lastDy >= PTR_THRESHOLD) refreshCurrent();
      else if (engaged || startY !== null) ptrHide();
      engaged = false; startY = null; lastDy = 0;
    }
    doc.addEventListener('touchend', end);
    doc.addEventListener('touchcancel', end);
  }
  /* scroll positions that must all be at top for a pull in the shell
   * document: the current module root plus any scrollable ancestor of the
   * touched element inside it */
  function rootScrollTops(target) {
    if (!current || !state[current]) return null;
    var root = state[current].root, tops = [], el = target;
    while (el && el !== view) {
      if (el === root) { tops.push(el.scrollTop); break; }
      if (el.scrollHeight > el.clientHeight + 1 && /(auto|scroll)/.test(getComputedStyle(el).overflowY)) tops.push(el.scrollTop);
      el = el.parentElement;
    }
    return tops.length ? tops : null;
  }
  /* home view: the pull must start inside the phone chassis, the preview
   * modal must be closed (its seller list is a scroller of its own and a
   * pull there is modal business, not a page refresh), the theme panel
   * must be closed too (phase 11, ken: a long-press slide inside the
   * theme panel is theme business, not a page refresh), and every
   * scrollable ancestor must be at its top. In stack mode no ancestor
   * qualifies (the screen is overflow:hidden; the grid-mode chassis class
   * is what turns it into a scroller), so the returned list is empty and
   * "all at top" holds vacuously — a pull may engage anywhere on the
   * stack, including the pinned header ken circled (subject to the
   * phase-10 on-card exclusion at touchstart, below). In grid mode the
   * screen itself is in the list and gates the pull to scrollTop 0. */
  function homeScrollTops(target) {
    var modal = document.getElementById('sameSourceModalBackdrop');
    if (modal && modal.classList.contains('open')) return null;
    var themeBd = document.getElementById('themeBackdrop');
    if (themeBd && themeBd.classList.contains('open')) return null;
    var tops = [], el = target, inHome = false;
    while (el && el !== document.body) {
      if (el.id === 'masterPhoneChassis') { inHome = true; break; }
      if (el.scrollHeight > el.clientHeight + 1 && /(auto|scroll)/.test(getComputedStyle(el).overflowY)) tops.push(el.scrollTop);
      el = el.parentElement;
    }
    return inHome ? tops : null;
  }
  function shellScrollTops(target) {
    return current ? rootScrollTops(target) : homeScrollTops(target);
  }
  /* phase 10: is this touch starting on one of the home view's own
   * cards? The cards are the .app-window-card articles inside the
   * chassis — the stack's <article data-stack-idx> in #stackViewport
   * and the grid's <article> in #contentGrid (root index markup,
   * verified). Module roots live in #hubView and use no such class,
   * and the predicate is additionally gated on the home view being
   * current, so module PTR is untouched by construction. */
  function onHomeCard(target) {
    if (!target || !target.closest) return false;
    var card = target.closest('.app-window-card');
    if (!card) return false;
    var chassis = document.getElementById('masterPhoneChassis');
    return !!chassis && chassis.contains(card);
  }
  trackPull(document, shellScrollTops, function () { return true; }, function (target) {
    return !current && onHomeCard(target);
  });
  /* sub-application frames (pan, ip, the registry-only sites): touches
   * land in the frame's own document, so the same tracker is attached
   * there after every frame load (each reload swaps in a fresh
   * document). The frame is same-origin (its src is the site's own
   * directory on this host), and its scroll model is window-level. */
  function attachSubappPtr(frame) {
    try {
      var doc = frame.contentDocument;
      if (!doc || doc.__hubPtrTracked) return;
      ptrHide();
      doc.__hubPtrTracked = 1;
      trackPull(doc, function () {
        var w = frame.contentWindow; if (!w) return null;
        return [w.scrollY || 0];
      }, function () { return !!(current && MODULES[current] && MODULES[current].subapp); });
    } catch (e) {}
  }

  /* deep link: landed on /phone, /2fa, /skill, /ai (site-router serves the shell
   * for those paths) — mount directly. Harmless on plain static hosting.
   * Once the landed module is ready, release the held idle preload; a plain
   * outer timer bounds the wait so the preload still happens even if the
   * module never settles (it is best-effort, never a dependency). */
  if (deepName) {
    var bootDeep = function () {
      var p = enterModule(deepName, false);
      var st = state[deepName];
      if (MODULES[deepName].subapp) {
        if (st && st.frame && st.status !== 'ready') st.frame.addEventListener('load', scheduleIdlePreload);
        else scheduleIdlePreload();
      } else if (p && p.then) p.then(scheduleIdlePreload);
      setTimeout(scheduleIdlePreload, 12000);
    };
    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', bootDeep);
    else bootDeep();
  }

  window.__hub = { enter: enterModule, exit: exitModule, warm: warm, state: state, api: api };
})();

/* 长按禁原生菜单（ken 定版）：控件 contextmenu 全局委托拦截，输入区放行 */
document.addEventListener("contextmenu",function(e){if(e.target.closest("input,textarea,[contenteditable]"))return;if(e.target.closest("button,a,[role='button']"))e.preventDefault()});
