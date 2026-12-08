/* Hub plumbing for the 2fa module — shell integration ONLY.
 * The application code is a single shared source, frontend/shared/2fa.js
 * (+ 2fa.boot.js), fetched and run inside __boot() below; the standalone
 * page loads the same files. Do not copy app code back in here. */
const __base = '/frontend/pages/2fa-auth/';
let __root = null, __ctx = {}, __booted = false, __standalone = false;

/* ---- listener registry: window/document listeners added by the module are
 * tracked so the shell can suspend them on unmount and resume on re-mount.
 * Element-local listeners live and die with the module DOM, not tracked. */
const __listeners = [];
function __track(t, type, fn, opts) {
  if (typeof fn !== 'function') return;
  const cap = !!(opts && (opts === true || opts.capture));
  if (__listeners.some(e => e.t === t && e.type === type && e.fn === fn && e.cap === cap)) return;
  __listeners.push({ t, type, fn, opts, cap, active: true });
  t.addEventListener(type, fn, opts);
}
function __untrack(t, type, fn, opts) {
  const cap = !!(opts && (opts === true || opts.capture));
  const i = __listeners.findIndex(e => e.t === t && e.type === type && e.fn === fn && e.cap === cap);
  if (i >= 0) { const e = __listeners[i]; if (e.active) t.removeEventListener(type, fn, opts); __listeners.splice(i, 1); }
  else t.removeEventListener(type, fn, opts);
}
function __suspendAll() { for (const e of __listeners) if (e.active) { e.t.removeEventListener(e.type, e.fn, e.opts); e.active = false; } }
function __resumeAll() { for (const e of __listeners) if (!e.active) { e.t.addEventListener(e.type, e.fn, e.opts); e.active = true; } }

/* ---- fetch shadow: relative URLs resolve against the site's real dir ---- */
const __realFetch = window.fetch.bind(window);
const __fetchSession = new Set();
let __fetchSuspended = true;
function __abortFetchSession() {
  for (const ctl of Array.from(__fetchSession)) { try { ctl.abort(); } catch (e) {} }
  __fetchSession.clear();
}
function __fetch(u, o) {
  if (__fetchSuspended) return Promise.reject(new DOMException('hub: module suspended', 'AbortError'));
  if (typeof u === 'string' && u.charAt(0) !== '/' && !/^[a-z][a-z0-9+.-]*:/i.test(u))
    u = new URL(u, location.origin + __base).href;
  const ctl = new AbortController();
  const opts = Object.assign({}, o || {});
  if (opts.signal) {
    const ext = opts.signal;
    if (ext.aborted) ctl.abort();
    else ext.addEventListener('abort', () => ctl.abort(), { once: true });
  }
  opts.signal = ctl.signal;
  __fetchSession.add(ctl);
  let p;
  try { p = __realFetch(u, opts); }
  catch (e) { __fetchSession.delete(ctl); throw e; }
  const settle = () => __fetchSession.delete(ctl);
  if (p && typeof p.then === 'function') p.then(settle, settle);
  return p;
}

/* ---- scoped document: root-first lookups; documentElement/body are the
 * module root so pre-paint theme scripts land on the module, not the shell */
function __rootQS(sel) {
  if (!__root) return null;
  const s = String(sel).trim();
  if (s === 'body' || s === 'html') return __root;
  try { return __root.querySelector(s); } catch (e) { return null; }
}
const __docProxy = new Proxy(document, {
  get(t, k) {
    if (k === 'documentElement' || k === 'body') return __root || t.documentElement;
    if (k === 'head') return t.head;
    if (k === 'getElementById') return id => {
      if (id === '' || id === null || id === undefined) return null;
      if (__root) { try { const el = __root.querySelector('#' + CSS.escape(String(id))); if (el) return el; } catch (e) {} }
      return t.getElementById(id);
    };
    if (k === 'querySelector') return sel => __rootQS(sel) || t.querySelector(sel);
    if (k === 'querySelectorAll') return sel => {
      const s = String(sel).trim();
      if (s === 'body' || s === 'html') return [__root].filter(Boolean);
      if (__root) { const r = __root.querySelectorAll(s); if (r.length) return r; }
      return t.querySelectorAll(sel);
    };
    if (k === 'addEventListener') return (ty, fn, o) => __track(t, ty, fn, o);
    if (k === 'removeEventListener') return (ty, fn, o) => __untrack(t, ty, fn, o);
    const v = Reflect.get(t, k, t);
    return typeof v === 'function' ? v.bind(t) : v;
  },
  set(t, k, v) { t[k] = v; return true; }
});

/* ---- window proxy: listener registration is tracked, everything else
 * passes through to the real window (assignments included, see audit) ---- */
const __winProxy = new Proxy(window, {
  get(t, k) {
    if (k === 'window' || k === 'self' || k === 'globalThis') return __winProxy;
    if (k === 'document') return __docProxy;
    if (k === 'fetch') return __fetch;
    if (k === 'addEventListener') return (ty, fn, o) => __track(t, ty, fn, o);
    if (k === 'removeEventListener') return (ty, fn, o) => __untrack(t, ty, fn, o);
    const v = Reflect.get(t, k, t);
    return typeof v === 'function' ? v.bind(t) : v;
  },
  set(t, k, v) { t[k] = v; return true; },
  has(t, k) { return k in t; }
});

/* ---- navigator proxy: serviceWorker hidden in hub mode (a module must
 * never register a SW for the shell's origin); standalone file unaffected -- */
const __navProxy = new Proxy(navigator, {
  get(t, k) {
    if (k === 'serviceWorker' && !__standalone) return undefined;
    const v = Reflect.get(t, k, t);
    return typeof v === 'function' ? v.bind(t) : v;
  },
  has(t, k) {
    if (k === 'serviceWorker' && !__standalone) return false;
    return k in t;
  }
});

/* ---- inline-handler bridge: names referenced by on* attributes in the
 * module markup are exposed on window while the module is mounted and
 * restored on unmount (inline handlers resolve against the global scope) -- */
const __bridgeNames = [];
const __bridgeSaved = {};
function __applyBridge() {
  for (const n of __bridgeNames) {
    if (!(n in __bridgeSaved)) __bridgeSaved[n] = (n in window) ? window[n] : undefined;
    if (typeof __bridgeFns[n] === 'function') window[n] = __bridgeFns[n];
  }
}
function __restoreBridge() {
  for (const n of __bridgeNames) {
    if (__bridgeSaved[n] === undefined) delete window[n]; else window[n] = __bridgeSaved[n];
  }
}
const __bridgeFns = {};
/* harvest trailer: appended to the app source so it runs INSIDE the eval
 * scope — in a strict ES module the eval'd function declarations never leak
 * into the enclosing scope, so the bridge can only collect them from within
 * (the same in-eval pattern 2fa's integration hooks already use). Driven by
 * __bridgeNames; an empty list makes it a no-op. */
const __TRAILER = '\n;__bridgeNames.forEach(function (n) { try { var f = eval(n); if (typeof f === "function") __bridgeFns[n] = f; } catch (e) {} });';

let __modStopOtpTimer = null, __modResumeOtpTimer = null;
function __boot() {
  const document = __docProxy;
  const window = __winProxy;
  const navigator = __navProxy;
  const fetch = __fetch;
  function addEventListener(type, fn, o) { __track(window, type, fn, o); }
  function removeEventListener(type, fn, o) { __untrack(window, type, fn, o); }
  /* ---- shared source loading: one copy of the app code, same files the
   * standalone page loads. boot prefs first, then the app, then the hub
   * integration hooks (timer stop/resume for unmount) appended into the
   * app's own scope. ---- */
  const V = '20261206m3';
  const get = u => __realFetch(u, { cache: 'no-cache' }).then(r => { if (!r.ok) throw new Error('shared load ' + r.status + ' ' + u); return r.text(); });
  return Promise.all([
    get('https://jpedu.asia/frontend/shared/2fa.boot.js?v=' + V),
    get('https://jpedu.asia/frontend/shared/2fa.js?v=' + V)
  ]).then(([bootCode, appCode]) => {
    eval(bootCode);
    eval(appCode + '\n;__modStopOtpTimer = (typeof stopOtpTimer === "function") ? stopOtpTimer : null;' +
      '\n__modResumeOtpTimer = function () { if (!document.hidden) { renderOtpCodes(false); startOtpTimer(); } };' + __TRAILER);
  }).catch(err => { console.error('[hub 2fa] shared source failed to load', err); });
}
/* pre-paint theme (hub): the shell calls this BEFORE injecting the
 * fragment, so the boot's resolved theme (local -> Cookie A, applied
 * once) is already inline on the module root when the markup lands —
 * the [data-mod] stylesheet defaults never get a frame. __boot still
 * re-runs the same boot with the app; identical values, invisible. */
export function preboot(root) {
  __root = root;
  const document = __docProxy;
  const window = __winProxy;
  const navigator = __navProxy;
  const get = u => __realFetch(u, { cache: 'no-cache' }).then(r => { if (!r.ok) throw new Error('shared load ' + r.status + ' ' + u); return r.text(); });
  return get('https://jpedu.asia/frontend/shared/2fa.boot.js?v=20261206m3').then(code => { eval(code); })
    .catch(err => { console.error('[hub 2fa] preboot failed', err); });
}
export function mount(root, ctx) {
  __fetchSuspended = false;
  __root = root; __ctx = ctx || {};
  if (__ctx.standalone) __standalone = true;
  if (!__booted) { __booted = true; return __boot().then(() => { __applyBridge(); return true; }); }
  else { __resumeAll(); if (__modResumeOtpTimer) __modResumeOtpTimer(); }
  __applyBridge();
  return Promise.resolve(true);
}
export function unmount() {
  __fetchSuspended = true;
  if (__modStopOtpTimer) __modStopOtpTimer();
  __abortFetchSession();
  __suspendAll();
  __restoreBridge();
}
export function init(root, api) { return mount(root, { api }); }
