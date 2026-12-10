<script setup>
/* 二级导航行：只摆已收藏的二级项 + 排尾「全部」入口（点开全项抽屉定位本组）。
   单行不换行、不溢出；选中态跟随当前项（accent 实底）。 */
defineProps({
    items: { type: Array, default: () => [] },
    value: { type: String, default: '' },
    allText: { type: String, default: '' },
})
const emit = defineEmits(['select', 'open-all'])
</script>

<template>
    <div class="asn-row" @contextmenu.prevent>
        <button v-for="it in items" :key="it.name" type="button" class="asn-chip"
            :class="{ cur: it.name === value }" @click="emit('select', it.name)">
            {{ it.label }}
        </button>
        <button type="button" class="asn-chip asn-all" @click="emit('open-all')">
            <svg viewBox="0 0 24 24" width="14" height="14" fill="currentColor" aria-hidden="true">
                <circle cx="5" cy="5" r="2.1" /><circle cx="12" cy="5" r="2.1" /><circle cx="19" cy="5" r="2.1" />
                <circle cx="5" cy="12" r="2.1" /><circle cx="12" cy="12" r="2.1" /><circle cx="19" cy="12" r="2.1" />
                <circle cx="5" cy="19" r="2.1" /><circle cx="12" cy="19" r="2.1" /><circle cx="19" cy="19" r="2.1" />
            </svg>
            <span>{{ allText }}</span>
        </button>
    </div>
</template>

<style scoped>
.asn-row {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-wrap: nowrap;
    overflow: hidden;
    padding: 2px 0 12px;
    user-select: none;
    -webkit-user-select: none;
    -webkit-touch-callout: none;
}

.asn-chip {
    flex: none;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    border: var(--bd);
    background: var(--pill-surface, #fff);
    color: var(--tp, #0f172a);
    font-size: 13.5px;
    line-height: 1;
    padding: 9px 14px;
    border-radius: 999px;
    cursor: pointer;
    white-space: nowrap;
    -webkit-tap-highlight-color: transparent;
}

.asn-chip.cur {
    background: var(--theme-accent, #1989AC);
    border-color: transparent;
    color: #fff;
    font-weight: 600;
}

.asn-all {
    margin-left: auto;
    color: var(--theme-accent, #1989AC);
    font-weight: 600;
}
</style>
