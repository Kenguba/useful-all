/* PDR 按压拖选：逐行移植自 ip-check shared/ipc-common.js 的 IPC.pressDrag（ken 家全站唯一实现）。
   短按走 onTap（指针抬起）/ onClick（真实 click，内部吞掉长按那次）；长按到时 onOpen；
   滑动命中经 itemSelector+closest 解析并切换 highlightClass，高亮变化时回调 onSlide；
   松手命中走 onSelect、未命中走 onMiss；cancelOnLeave 时未达长按前滑出按钮即取消本次按压。
   返回解绑函数。 */
export function bindPressDrag(o) {
    const btn = o.el
    if (!btn) return () => {}
    const threshold = o.threshold || 320, hlClass = o.highlightClass || "sliding-hover"
    let timer = null, down = false, long = false, cancelled = false, cur = null, suppress = false
    function setHover(item) {
        if (o.itemSelector) document.querySelectorAll(o.itemSelector).forEach(x => x.classList.toggle(hlClass, x === item))
        if (item !== cur) { cur = item; if (o.onSlide) o.onSlide(item) }
    }
    function hit(e) {
        if (o.hitItem) return o.hitItem(e)
        const el = document.elementFromPoint(e.clientX, e.clientY)
        return el && o.itemSelector ? el.closest(o.itemSelector) : null
    }
    function onDown(e) {
        if (e.button && e.button !== 0) return
        down = true; long = false; cancelled = false; cur = null; btn.classList.add("pressing")
        try { btn.setPointerCapture(e.pointerId) } catch (_) { /* ignore */ }
        clearTimeout(timer)
        timer = setTimeout(() => { if (!down || cancelled) return; long = true; if (o.onOpen) o.onOpen() }, threshold)
    }
    function onMove(e) {
        if (!down) return
        if (!long) {
            if (o.cancelOnLeave) { const el = document.elementFromPoint(e.clientX, e.clientY); if (el !== btn && !btn.contains(el)) { cancelled = true; clearTimeout(timer) } }
            return
        }
        setHover(hit(e))
    }
    function finish(e) {
        if (!down) return
        down = false; clearTimeout(timer); btn.classList.remove("pressing")
        if (cancelled) { setHover(null); return }
        if (!long) { if (o.onTap) o.onTap(e); return }
        if (e.type === "pointerup") suppress = true
        const item = cur; setHover(null)
        if (item) { if (o.onSelect) o.onSelect(item) } else if (o.onMiss) o.onMiss()
    }
    function onClick(e) { if (suppress) { suppress = false; return } if (o.onClick) o.onClick(e) }
    function onCtx(e) { e.preventDefault() }
    btn.addEventListener("pointerdown", onDown)
    btn.addEventListener("pointermove", onMove)
    btn.addEventListener("pointerup", finish)
    btn.addEventListener("pointercancel", finish)
    if (o.onClick) btn.addEventListener("click", onClick)
    btn.addEventListener("contextmenu", onCtx)
    return () => {
        btn.removeEventListener("pointerdown", onDown)
        btn.removeEventListener("pointermove", onMove)
        btn.removeEventListener("pointerup", finish)
        btn.removeEventListener("pointercancel", finish)
        if (o.onClick) btn.removeEventListener("click", onClick)
        btn.removeEventListener("contextmenu", onCtx)
        clearTimeout(timer)
    }
}
