const KINDS = new Set(['text', 'num', 'email', 'url', 'pw'])
const SEL = 'input:not([type=hidden]),textarea,[contenteditable="true"]'

const parse = (v) => {
  const p = String(v || 'text/next/off').split('/')
  const k = KINDS.has(p[0])
  return { kind: k ? p[0] : 'text', ek: (k ? p[1] : p[0]) || 'next', ac: (k ? p[2] : p[1]) || 'off' }
}

const applyAttrs = (t, c) => {
  if (!t) return
  t.setAttribute('enterkeyhint', c.ek)
  t.setAttribute('autocomplete', c.ac)
  if (t.tagName === 'INPUT') {
    if (c.kind === 'email' || c.kind === 'url') {
      if (t.type !== c.kind) t.type = c.kind
      t.setAttribute('inputmode', c.kind)
    } else if (c.kind === 'num') {
      t.setAttribute('inputmode', 'numeric')
    } else if (c.kind === 'text') {
      t.setAttribute('inputmode', 'text')
    }
    if (c.kind !== 'text') {
      t.setAttribute('autocapitalize', 'off')
      t.setAttribute('autocorrect', 'off')
      t.setAttribute('spellcheck', 'false')
    }
  }
}

const sync = (el, c) => {
  applyAttrs(el.matches?.(SEL) ? el : el.querySelector?.(SEL), c)
}

const focusNext = (el, cur) => {
  const root = el.closest?.('form,.n-modal,.n-drawer,.n-tab-pane,.n-card') || document
  const list = [...root.querySelectorAll(SEL)].filter((n) => {
    if (n.disabled || n.readOnly || n.tabIndex < 0) return false
    const s = getComputedStyle(n)
    return s.display !== 'none' && s.visibility !== 'hidden' && n.getClientRects().length > 0
  })
  const i = list.indexOf(cur)
  if (i >= 0 && list[i + 1]) list[i + 1].focus()
  else cur?.blur?.()
}

export const bindEditorKb = (editor) => {
  const t = editor?.getEditableContainer?.()?.querySelector?.('[contenteditable="true"]')
  applyAttrs(t, { kind: 'text', ek: 'enter', ac: 'off' })
}

export const vKb = {
  mounted(el, b) {
    const st = { cfg: parse(b.value), blur: !!b.modifiers?.blur }
    st.onFocus = (e) => { if (e.target?.matches?.(SEL)) applyAttrs(e.target, st.cfg) }
    st.onKey = (e) => {
      if (e.isComposing || e.keyCode === 229 || e.key !== 'Enter') return
      if (el.classList?.contains('n-select') || st.cfg.ek === 'enter') return
      if (st.cfg.ek === 'next') { e.preventDefault(); focusNext(el, e.target) }
      else if (st.cfg.ek === 'done' || st.blur) e.target?.blur?.()
    }
    el._kb = st
    sync(el, st.cfg)
    el.addEventListener('focusin', st.onFocus, true)
    el.addEventListener('keydown', st.onKey)
  },
  updated(el, b) {
    if (!el._kb) return
    el._kb.cfg = parse(b.value)
    el._kb.blur = !!b.modifiers?.blur
    sync(el, el._kb.cfg)
  },
  unmounted(el) {
    if (!el._kb) return
    el.removeEventListener('focusin', el._kb.onFocus, true)
    el.removeEventListener('keydown', el._kb.onKey)
    delete el._kb
  },
}
