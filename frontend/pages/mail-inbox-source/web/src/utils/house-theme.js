import { ref } from 'vue'

/* ken 家主题家族：12 套强调色 + 日夜三态单点真源（light 中性 / dark 藏青 / black 苹果阶梯）。
   12 色仅换强调色，不偏底色与卡面；偏好存储沿用 localStorage + 跨子域名 Cookie A 双写（A 优先）。 */

export const HOUSE_THEMES = [
    { name: "01 · 冰川晴空", nameEn: "01 · Glacier Sky", orb1: "#BCE0FD", orb2: "#93C5FD", refreshBg: "#60A5FA", accent: "#1989AC" },
    { name: "02 · 薄荷微风", nameEn: "02 · Mint Breeze", orb1: "#A7F3D0", orb2: "#6EE7B7", refreshBg: "#34D399", accent: "#059669" },
    { name: "03 · 极光青蓝", nameEn: "03 · Aurora Cyan", orb1: "#A5F3FC", orb2: "#818CF8", refreshBg: "#6366F1", accent: "#4F46E5" },
    { name: "04 · 抹茶森屿", nameEn: "04 · Matcha Isle", orb1: "#D9F99D", orb2: "#86EFAC", refreshBg: "#4ADE80", accent: "#16A34A" },
    { name: "05 · 碧海晴空", nameEn: "05 · Azure Lagoon", orb1: "#99F6E4", orb2: "#7DD3FC", refreshBg: "#2DD4BF", accent: "#0D9488" },
    { name: "06 · 深海星雾", nameEn: "06 · Mist Slate", orb1: "#CBD5E1", orb2: "#93C5FD", refreshBg: "#64748B", accent: "#334155" },
    { name: "07 · 星云幻紫", nameEn: "07 · Nebula Violet", orb1: "#E9D5FF", orb2: "#C4B5FD", refreshBg: "#8B5CF6", accent: "#6D28D9" },
    { name: "08 · 蜜桃乌龙", nameEn: "08 · Peach Oolong", orb1: "#FBCFE8", orb2: "#FDA4AF", refreshBg: "#F472B6", accent: "#DB2777" },
    { name: "09 · 晨曦微光", nameEn: "09 · Dawn Amber", orb1: "#FDE68A", orb2: "#FDBA74", refreshBg: "#FB923C", accent: "#EA580C" },
    { name: "10 · 落日粉紫", nameEn: "10 · Sunset Glow", orb1: "#F5D0FE", orb2: "#FECDD3", refreshBg: "#C084FC", accent: "#9333EA" },
    { name: "11 · 香槟流金", nameEn: "11 · Champagne Gold", orb1: "#FEF08A", orb2: "#FDE047", refreshBg: "#EAB308", accent: "#CA8A04" },
    { name: "12 · 幻彩全息", nameEn: "12 · Gemini Holo", orb1: "#8FDBB8", orb2: "#9CC8F7", refreshBg: "#4FA8F6", accent: "#1989AC" },
]

const DEFAULT_THEME_IDX = 11
const FONT_FAMILY = '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif'

export const MODE_SURFACES = {
    light: {
        bg: '#F5F7FA', card: '#FFFFFF', sub: '#F6F8FB', input: '#FFFFFF',
        border: '#E2E8F0', divider: 'rgba(226, 232, 240, 0.9)',
        notif: 'rgba(255, 255, 255, 0.96)', msgShadow: '0 6px 24px rgba(15, 23, 42, 0.14)',
    },
    dark: {
        bg: '#090D16', card: '#151F32', sub: '#1B273D', input: '#1B273D',
        border: 'rgba(255, 255, 255, 0.09)', divider: 'rgba(255, 255, 255, 0.09)',
        notif: 'rgba(21, 31, 50, 0.96)', msgShadow: '0 6px 24px rgba(0, 0, 0, 0.5)',
    },
    black: {
        bg: '#000000', card: '#1C1C1E', sub: '#2C2C2E', input: '#2C2C2E',
        border: '#38383A', divider: '#38383A',
        notif: '#2C2C2E', msgShadow: '0 6px 24px rgba(0, 0, 0, 0.7)',
    },
}

export const houseThemeIdx = ref(DEFAULT_THEME_IDX)

/* ---------- Cookie A（家族跨子域名偏好：语言位 + 日夜位 + 主题号 1–12） ---------- */
function readCookieARaw() {
    try {
        const m = document.cookie.match(/(?:^|;\s*)A=(\d+)(?:;|$)/)
        return m ? m[1] : null
    } catch (e) { return null }
}

function readCookieA() {
    const v = readCookieARaw()
    if (!v || v.length < 3) return null
    const t = parseInt(v.slice(2), 10)
    if (v.charAt(1) !== "0" && v.charAt(1) !== "1" && v.charAt(1) !== "2") return null
    if (!(t >= 1 && t <= 12)) return null
    return { l: v.charAt(0), m: v.charAt(1), t }
}

function modeFromBit(m) { return m === "0" ? "dark" : m === "2" ? "black" : "light" }
function bitFromMode(mode) { return mode === "dark" ? "0" : mode === "black" ? "2" : "1" }

function writeCookieA({ langBit, mode, dark, idx }) {
    try {
        const raw = readCookieARaw() || ""
        const cur = readCookieA()
        const l = langBit !== undefined ? langBit : (raw.charAt(0) || "0")
        const m = mode !== undefined ? bitFromMode(mode)
            : dark !== undefined ? (dark ? "0" : "1")
            : (cur ? cur.m : (raw.charAt(1) === "0" || raw.charAt(1) === "2" ? raw.charAt(1) : "1"))
        const t = idx !== undefined ? Math.min(Math.max(idx, 0), 11) + 1 : (cur ? cur.t : DEFAULT_THEME_IDX + 1)
        const h = location.hostname
        let str = "A=" + l + m + t + ";path=/;max-age=31536000;SameSite=Lax"
        if (h === "jpedu.asia" || h.slice(-11) === ".jpedu.asia") str += ";domain=jpedu.asia"
        if (location.protocol === "https:") str += ";Secure"
        document.cookie = str
    } catch (e) { /* ignore */ }
}

export function readHousePref() {
    let idx = DEFAULT_THEME_IDX, mode = null
    try {
        const li = localStorage.getItem("mail-theme-idx")
        if (li !== null) { const n = parseInt(li, 10); if (n >= 0 && n < HOUSE_THEMES.length) idx = n }
        const lm = localStorage.getItem("mail-mode")
        if (lm === "light" || lm === "dark" || lm === "black") mode = lm
        else {
            const ld = localStorage.getItem("mail-dark")
            if (ld !== null) mode = ld === "1" ? "dark" : "light"
        }
    } catch (e) { /* ignore */ }
    const raw = readCookieARaw()
    if (raw && raw.length >= 3) {
        const t = parseInt(raw.slice(2), 10)
        if (t >= 1 && t <= 12) idx = t - 1
        if (raw.charAt(1) === "0" || raw.charAt(1) === "1" || raw.charAt(1) === "2") mode = modeFromBit(raw.charAt(1))
    }
    return { idx, mode, dark: mode === null ? null : mode !== "light" }
}

export function persistHousePref({ idx, dark, mode, locale } = {}) {
    const effMode = mode !== undefined ? mode : (dark !== undefined ? (dark ? "dark" : "light") : undefined)
    try {
        if (idx !== undefined) localStorage.setItem("mail-theme-idx", String(Math.min(Math.max(idx, 0), 11)))
        if (effMode !== undefined) {
            localStorage.setItem("mail-mode", effMode)
            localStorage.setItem("mail-dark", effMode === "light" ? "0" : "1")
        }
    } catch (e) { /* ignore */ }
    const patch = { idx, mode: effMode }
    if (locale !== undefined) patch.langBit = locale === "en" ? "1" : (locale === "zh" ? "0" : undefined)
    writeCookieA(patch)
}

/* ---------- 颜色混合与深色强调色对比度保底 ---------- */
export function mixHex(hex, target, ratio) {
    const p = (h) => [parseInt(h.slice(1, 3), 16), parseInt(h.slice(3, 5), 16), parseInt(h.slice(5, 7), 16)]
    try {
        const a = p(hex), b = p(target)
        const c = a.map((v, i) => Math.round(v + (b[i] - v) * ratio))
        return "#" + c.map((v) => v.toString(16).padStart(2, "0")).join("")
    } catch (e) { return hex }
}

function relLuminance(hex) {
    const ch = [1, 3, 5].map((i) => {
        const v = parseInt(hex.slice(i, i + 2), 16) / 255
        return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4)
    })
    return 0.2126 * ch[0] + 0.7152 * ch[1] + 0.0722 * ch[2]
}

export function resolveAccent(hex, dark) {
    if (!dark) return hex
    const l = relLuminance(hex)
    return l < 0.08 ? mixHex(hex, "#FFFFFF", 0.45) : l < 0.22 ? mixHex(hex, "#FFFFFF", 0.35) : hex
}

/* ---------- 主题应用：写 CSS 变量 + Naive UI 单点覆盖 ---------- */
export const houseMode = ref("light")

export function applyHouseTheme(idx, modeOrDark) {
    const t = HOUSE_THEMES[idx]
    if (!t || typeof document === "undefined") return
    const mode = modeOrDark === undefined ? houseMode.value
        : typeof modeOrDark === "string" ? modeOrDark : (modeOrDark ? "dark" : "light")
    const s = MODE_SURFACES[mode] || MODE_SURFACES.light
    const dark = mode !== "light"
    const root = document.documentElement
    root.style.setProperty("--orb-color-1", t.orb1)
    root.style.setProperty("--orb-color-2", t.orb2)
    root.style.setProperty("--theme-accent", resolveAccent(t.accent, dark))
    root.style.setProperty("--page-bg", s.bg)
    if (mode === "black") {
        root.setAttribute("data-dark", "true")
        root.setAttribute("data-black", "true")
    } else if (mode === "dark") {
        root.setAttribute("data-dark", "true")
        root.removeAttribute("data-black")
    } else {
        root.removeAttribute("data-dark")
        root.removeAttribute("data-black")
    }
    const mt = document.querySelector('meta[name="theme-color"]')
    if (mt) {
        mt.removeAttribute("media")
        mt.setAttribute("content", s.bg)
    }
}

export function buildNaiveThemeOverrides(mode, accentHex) {
    const s = MODE_SURFACES[mode] || MODE_SURFACES.light
    const dark = mode !== "light"
    const p = resolveAccent(accentHex || "#1989AC", dark)
    const pHover = dark ? mixHex(p, "#FFFFFF", 0.14) : mixHex(p, "#000000", 0.12)
    const pPress = dark ? mixHex(p, "#000000", 0.14) : mixHex(p, "#000000", 0.22)
    return {
        common: {
            primaryColor: p,
            primaryColorHover: pHover,
            primaryColorPressed: pPress,
            primaryColorSuppl: pHover,
            infoColor: dark ? '#5b93b8' : '#33698c',
            infoColorHover: dark ? '#6fa5c9' : '#3d7ca6',
            infoColorPressed: dark ? '#4a7ea3' : '#2a5878',
            infoColorSuppl: dark ? '#6fa5c9' : '#3d7ca6',
            successColor: dark ? '#3cb179' : '#1e9e6a',
            successColorHover: dark ? '#4ec48c' : '#25b47b',
            successColorPressed: dark ? '#2f9967' : '#178257',
            successColorSuppl: dark ? '#4ec48c' : '#25b47b',
            borderRadius: '10px',
            borderRadiusSmall: '8px',
            fontFamily: FONT_FAMILY,
            bodyColor: s.bg,
            cardColor: s.card,
            modalColor: s.card,
            popoverColor: s.sub,
            tableColor: s.card,
            tableHeaderColor: s.sub,
            borderColor: s.border,
            dividerColor: s.divider,
        },
        Card: {
            borderRadius: '16px',
            color: s.card,
            colorEmbedded: s.card,
            colorModal: s.card,
            colorEmbeddedModal: s.sub,
            colorPopover: s.sub,
            colorEmbeddedPopover: s.sub,
            borderColor: s.border,
        },
        Dialog: { borderRadius: '14px', color: s.card },
        Modal: { color: s.card },
        Drawer: { color: s.card },
        Popover: { borderRadius: '12px', color: s.sub },
        Dropdown: { borderRadius: '12px', color: s.sub },
        Notification: { borderRadius: '14px', color: s.notif },
        Message: {
            padding: '10px 18px',
            borderRadius: '12px',
            maxWidth: 'min(560px, 90vw)',
            boxShadow: s.msgShadow,
        },
        Input: { color: s.input, colorFocus: s.input },
        Tabs: { colorSegment: s.sub },
    }
}

export function setHouseTheme(idx) {
    if (idx < 0 || idx >= HOUSE_THEMES.length) return
    houseThemeIdx.value = idx
    persistHousePref({ idx })
}

export function setHouseMode(mode) {
    if (mode !== "light" && mode !== "dark" && mode !== "black") return
    houseMode.value = mode
    persistHousePref({ mode })
}
