<script setup>
import { ref, watch, onUnmounted } from 'vue'

/* 管理后台全项抽屉（Google 管理控制台式：左侧抽屉分组列全 + 每项 Pin 钉到外面一排）。
   遮罩与全站面板同口径（浅 rgba(15,23,42,.82) / 深 rgba(3,7,18,.9)）；
   动效缓入缓出、关闭更快淡出；长按三件套（contextmenu 抑制 + touch-callout + user-select）。 */
const props = defineProps({
    show: { type: Boolean, default: false },
    groups: { type: Array, default: () => [] },
    currentL1: { type: String, default: '' },
    currentSubs: { type: Object, default: () => ({}) },
    pinsL1: { type: Array, default: () => [] },
    pinsL2: { type: Object, default: () => ({}) },
    titleText: { type: String, default: '' },
    pinnedText: { type: String, default: '' },
})
const emit = defineEmits(['close', 'select-l1', 'select-sub', 'toggle-pin-l1', 'toggle-pin-l2'])

const rendered = ref(false)
const open = ref(false)
let timer = null
watch(() => props.show, (v) => {
    clearTimeout(timer)
    if (v) {
        rendered.value = true
        requestAnimationFrame(() => requestAnimationFrame(() => { open.value = true }))
        document.body.style.overflow = 'hidden'
    } else {
        open.value = false
        timer = setTimeout(() => { rendered.value = false }, 200)
        document.body.style.overflow = ''
    }
})
onUnmounted(() => { clearTimeout(timer); document.body.style.overflow = '' })

const isPinnedL1 = (name) => props.pinsL1.includes(name)
const isPinnedL2 = (g, s) => (props.pinsL2[g] || []).includes(s)
const STAR = '<path d="M12 3.6l2.47 5.36 5.87.56-4.4 3.95 1.24 5.76L12 16.28l-5.18 2.95 1.24-5.76-4.4-3.95 5.87-.56z"/>'
</script>

<template>
    <Teleport to="body">
        <div v-if="rendered" class="an-root" :class="{ open }" @contextmenu.prevent>
            <div class="an-mask" @click="emit('close')"></div>
            <aside class="an-panel" role="dialog" aria-modal="true">
                <div class="an-hd">
                    <span class="an-title">{{ titleText }}</span>
                    <button type="button" class="an-close" aria-label="close" @click="emit('close')">
                        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round">
                            <line x1="5" y1="5" x2="19" y2="19"></line>
                            <line x1="19" y1="5" x2="5" y2="19"></line>
                        </svg>
                    </button>
                </div>
                <div class="an-list">
                    <section v-for="g in groups" :key="g.name" class="an-group">
                        <div class="an-row an-row-l1" :class="{ cur: g.name === currentL1 }"
                            @click="emit('select-l1', g.name)">
                            <span class="an-label">{{ g.label }}</span>
                            <button type="button" class="an-pin" :class="{ on: isPinnedL1(g.name) }"
                                :aria-label="pinnedText" @click.stop="emit('toggle-pin-l1', g.name)">
                                <svg viewBox="0 0 24 24" width="17" height="17"
                                    :fill="isPinnedL1(g.name) ? 'currentColor' : 'none'" stroke="currentColor"
                                    stroke-width="1.7" stroke-linejoin="round" v-html="STAR"></svg>
                            </button>
                        </div>
                        <div v-for="s in (g.children || [])" :key="g.name + ':' + s.name"
                            class="an-row an-row-l2"
                            :class="{ cur: g.name === currentL1 && currentSubs[g.name] === s.name }"
                            @click="emit('select-sub', g.name, s.name)">
                            <span class="an-label">{{ s.label }}</span>
                            <button type="button" class="an-pin" :class="{ on: isPinnedL2(g.name, s.name) }"
                                :aria-label="pinnedText" @click.stop="emit('toggle-pin-l2', g.name, s.name)">
                                <svg viewBox="0 0 24 24" width="15" height="15"
                                    :fill="isPinnedL2(g.name, s.name) ? 'currentColor' : 'none'" stroke="currentColor"
                                    stroke-width="1.7" stroke-linejoin="round" v-html="STAR"></svg>
                            </button>
                        </div>
                    </section>
                </div>
            </aside>
        </div>
    </Teleport>
</template>

<style scoped>
.an-root {
    position: fixed;
    inset: 0;
    z-index: 200;
    user-select: none;
    -webkit-user-select: none;
    -webkit-touch-callout: none;
}

.an-mask {
    position: absolute;
    inset: 0;
    background: rgba(15, 23, 42, .82);
    opacity: 0;
    transition: opacity .18s ease-out;
}

.an-root.open .an-mask {
    opacity: 1;
    transition: opacity .3s cubic-bezier(.25, .8, .25, 1);
}

:global(html[data-dark="true"] .an-mask) {
    background: rgba(3, 7, 18, .9);
}

.an-panel {
    position: absolute;
    top: 0;
    left: 0;
    bottom: 0;
    width: min(320px, 86vw);
    background: var(--card-bg, #fff);
    color: var(--tp, #0f172a);
    box-shadow: 12px 0 32px rgba(15, 23, 42, .18);
    transform: translateX(-102%);
    transition: transform .18s ease-out;
    display: flex;
    flex-direction: column;
}

.an-root.open .an-panel {
    transform: translateX(0);
    transition: transform .32s cubic-bezier(.25, .8, .25, 1);
}

.an-hd {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 16px 10px;
}

.an-title {
    font-size: 16px;
    font-weight: 700;
}

.an-close {
    border: var(--bd);
    background: var(--pill-surface, #fff);
    color: inherit;
    width: 32px;
    height: 32px;
    border-radius: 999px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
}

.an-list {
    overflow-y: auto;
    padding: 2px 10px 18px;
    scrollbar-width: none;
}

.an-list::-webkit-scrollbar {
    display: none;
}

.an-group {
    padding: 6px 0 2px;
}

.an-group + .an-group {
    border-top: 1px solid var(--card-border, rgba(15, 23, 42, .08));
    margin-top: 6px;
}

.an-row {
    display: flex;
    align-items: center;
    gap: 8px;
    border-radius: 10px;
    padding: 9px 8px 9px 12px;
    cursor: pointer;
    -webkit-tap-highlight-color: transparent;
}

.an-row:active {
    background: var(--cs);
}

.an-row-l1 .an-label {
    font-size: 14.5px;
    font-weight: 600;
}

.an-row-l2 {
    padding-left: 28px;
}

.an-row-l2 .an-label {
    font-size: 13.5px;
    font-weight: 400;
}

.an-row.cur {
    background: var(--cs);
}

.an-row.cur .an-label {
    color: var(--theme-accent, #1989AC);
    font-weight: 700;
}

.an-label {
    flex: 1;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.an-pin {
    flex: none;
    border: none;
    background: transparent;
    color: var(--theme-accent, #1989AC);
    opacity: .38;
    width: 30px;
    height: 30px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    border-radius: 999px;
}

.an-pin.on {
    opacity: 1;
}
</style>
