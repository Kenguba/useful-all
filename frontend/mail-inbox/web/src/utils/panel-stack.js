/* 弹窗栈：移植自 ip-check shared/ipc-common.js 的 IPC.stack（ken 家全站唯一实现）。
   一层共享 backdrop、同一时刻只开一个面板；开新先关旧、切换全程 backdrop 不落不闪；
   面板关闭走 closing 快速淡出；滚动锁只在栈由空↔非空时各动一次；
   面板滚动位置按类型存 sessionStorage，重开恢复。
   与 ip 的一处有意偏差：不接 history/pushState——邮箱是 vue-router SPA，
   ip 自身在 SPA 路由在场时也改走 dismiss 语义（只关面板、不消费历史）。 */

let bd = null, openEl = null, locked = false
let lockCount = 0, lockY = 0

function lockScroll() {
    if (lockCount++ > 0) return
    lockY = window.scrollY || 0
    document.documentElement.classList.add("ipc-lock")
    if (document.body) document.body.classList.add("ipc-lock")
}
function unlockScroll() {
    if (lockCount === 0) return
    if (--lockCount > 0) return
    document.documentElement.classList.remove("ipc-lock")
    if (document.body) document.body.classList.remove("ipc-lock")
    if (window.scrollY !== lockY) window.scrollTo(0, lockY)
}

function ensureBd() {
    if (bd && document.contains(bd)) return bd
    bd = document.querySelector(".ipc-backdrop")
    if (!bd) { bd = document.createElement("div"); bd.className = "ipc-backdrop"; document.body.appendChild(bd) }
    if (!bd._ipcBound) {
        bd._ipcBound = true;
        ["touchmove", "wheel"].forEach(ev => bd.addEventListener(ev, e => e.preventDefault(), { passive: false }))
        bd.addEventListener("click", () => requestClose())
    }
    return bd
}

function scrollKey(el) {
    const id = el.id || ""
    return "mailPScroll:" + (/theme/i.test(id) ? "theme" : /lang/i.test(id) ? "lang" : "nav")
}

function visClose(el) {
    el.classList.add("closing"); el.classList.remove("open")
    el.querySelectorAll(".sliding-hover").forEach(x => x.classList.remove("sliding-hover"))
    setTimeout(() => el.classList.remove("closing"), 180)
}

function show(el) {
    if (!el || openEl === el) return
    if (openEl) visClose(openEl)
    openEl = el; ensureBd().classList.add("open")
    el.classList.remove("closing"); el.classList.add("open")
    const sk = scrollKey(el)
    if (!el._mailSB) {
        el._mailSB = true
        el.addEventListener("scroll", () => { try { sessionStorage.setItem(sk, String(el.scrollTop)) } catch (e) { /* ignore */ } }, { passive: true })
    }
    try { const v = sessionStorage.getItem(sk); if (v !== null) el.scrollTop = parseInt(v, 10) || 0 } catch (e) { /* ignore */ }
    if (!locked) { locked = true; lockScroll() }
}

function hide(el) {
    if (!el || openEl !== el) return
    visClose(el); openEl = null
    if (bd) bd.classList.remove("open")
    if (locked) { locked = false; unlockScroll() }
}

function requestClose() { if (openEl) hide(openEl) }

let escBound = false
function ensureEsc() {
    if (escBound) return
    escBound = true
    document.addEventListener("keydown", e => { if (e.key === "Escape") requestClose() })
}
ensureEsc()

export const panelStack = {
    open: show,
    close: hide,
    requestClose,
    toggle: el => { if (openEl === el) requestClose(); else show(el) },
    isOpen: el => openEl === el,
    top: () => openEl,
}
