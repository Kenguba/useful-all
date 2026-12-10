import { ref } from 'vue'

/* ken 家主题家族：12 套主题逐值对齐公共件 SiteCommon 正本（useful-budget/frontend/shared/site-common.js）。
   日夜三态：light / dark / black（纯黑底 #000000 + 独立中性黑表面套，见 assets/house.css 的 [data-black] 段，不沿用深色藏青套）。
   偏好存储家族口径：本站 localStorage（mail-theme-idx / mail-mode，mail-dark 为旧键同步）
   + 跨子域名 Cookie A 双写，A 优先；A 第 2 位 0 深色 / 1 浅色 / 2 纯黑，主题号只许 1–12。 */

export const HOUSE_THEMES = [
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
    { name: "12 · 幻彩全息", nameEn: "12 · Gemini Holo", isHolo: true, orb1: "#8FDBB8", orb2: "#9CC8F7", orb3: "#B9CFF8", refreshBg: "#4FA8F6", sendCircleBg: "#9EE0C5", accent: "#1989AC", tagBg: "#E6F4EA", tagText: "#137333", pageBg: "#F2F8FA", glow: "rgba(143, 219, 184, 0.54)" },
]

export const DEFAULT_THEME_IDX = 11

export const houseThemeIdx = ref(DEFAULT_THEME_IDX)

/* ---------- Cookie A（家族跨子域名偏好：语言位 + 日夜位 + 主题号 1–12） ---------- */
export function readCookieARaw() {
    try {
        const m = document.cookie.match(/(?:^|;\s*)A=(\d+)(?:;|$)/)
        return m ? m[1] : null
    } catch (e) { return null }
}

export function readCookieA() {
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

/* 读取初始偏好：Cookie A 优先，其次 localStorage，最后默认。
   已存主题号越界（如旧 13）一律回落默认 11，且下一次 persist 会把 A 改写为合法值，不再写出 13 */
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
    /* 语言位只有 0 中 / 1 英：zh 写 0、en 写 1，其他语言不传 langBit，A 语言位保持原值不动 */
    if (locale !== undefined) patch.langBit = locale === "en" ? "1" : (locale === "zh" ? "0" : undefined)
    writeCookieA(patch)
}

/* ---------- 主题应用：写 CSS 变量（与 ipc applyTheme 同一组变量） ---------- */
export const houseMode = ref("light")

export function applyHouseTheme(idx, modeOrDark) {
    const t = HOUSE_THEMES[idx]
    if (!t || typeof document === "undefined") return
    const mode = modeOrDark === undefined ? houseMode.value
        : typeof modeOrDark === "string" ? modeOrDark : (modeOrDark ? "dark" : "light")
    const root = document.documentElement
    root.style.setProperty("--orb-color-1", t.orb1)
    root.style.setProperty("--orb-color-2", t.orb2)
    root.style.setProperty("--orb-color-3", t.orb3 || t.orb1)
    root.style.setProperty("--refresh-btn-bg", t.refreshBg)
    root.style.setProperty("--send-circle-bg", t.sendCircleBg)
    root.style.setProperty("--theme-accent", t.accent)
    root.style.setProperty("--theme-tag-bg", t.tagBg)
    root.style.setProperty("--theme-tag-text", t.tagText)
    root.style.setProperty("--search-glow", t.glow)
    if (t.isHolo) root.setAttribute("data-holo", "true"); else root.removeAttribute("data-holo")
    if (mode === "black") {
        root.setAttribute("data-dark", "true")
        root.setAttribute("data-black", "true")
        root.style.setProperty("--page-bg", "#000000")
    } else if (mode === "dark") {
        root.setAttribute("data-dark", "true")
        root.removeAttribute("data-black")
        root.style.setProperty("--page-bg", "#090D16")
    } else {
        root.removeAttribute("data-dark")
        root.removeAttribute("data-black")
        root.style.setProperty("--page-bg", t.pageBg)
    }
    const mt = document.querySelector('meta[name="theme-color"]')
    if (mt) {
        /* 首个 meta 原带 media=(prefers-color-scheme: light)：系统深色时它不生效、会输给第二条静态深色 meta，
           导致切换三态后浏览器头部不跟色。摘掉 media 让它成为无条件值，切换即同步 */
        mt.removeAttribute("media")
        mt.setAttribute("content", mode === "black" ? "#000000" : mode === "dark" ? "#090D16" : t.pageBg)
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

/* 颜色混合（深色模式主色提亮用） */
export function mixHex(hex, target, ratio) {
    const p = (h) => [parseInt(h.slice(1, 3), 16), parseInt(h.slice(3, 5), 16), parseInt(h.slice(5, 7), 16)]
    try {
        const a = p(hex), b = p(target)
        const c = a.map((v, i) => Math.round(v + (b[i] - v) * ratio))
        return "#" + c.map((v) => v.toString(16).padStart(2, "0")).join("")
    } catch (e) { return hex }
}
