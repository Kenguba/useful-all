<script setup>
/* 浮动标签输入框（Material 描边式）：标签平时停在框内，聚焦或有内容时上浮到上边框处。
   缺口用市面通用做法（Material / MUI 同款）：边框由一层 fieldset 绘制，legend 随
   标签上浮展开、在边框上真实挖出缺口，标签本身不带任何背景——不存在垫片色对齐
   问题，任意表面（卡面/弹窗/任意主题）都成立。单框时 Naive 自带的两个边框子
   元素（__border/__state-border）直接隐藏，边框只由 fieldset 一家绘制；标签字号
   与缩放倍数只在组件根上各存一份变量，legend 里的量宽字按公式取缩小后的字号，
   两份字共用一个源头。验证码框是输入组（带发送按钮），
   fieldset 不覆盖它，其标签上浮后边框线从文字后穿过。
   传 value 时启用假显层：真实输入框的文字本体透明（浏览器自动填充的强制底色只染在
   输入框本体上、随之一并透明），值由假显层按主题色重画；点击落在真实输入框上，
   输入、填充、回车提交照常联动。mask 时假显层画圆点并自带眼睛按钮切换明文，
   真实输入框保持 password 类型不变（原生的 show-password-on 不再使用）。 */
import { computed, ref } from 'vue'

const props = defineProps({
    label: { type: String, default: '' },
    required: { type: Boolean, default: false },
    filled: { type: Boolean, default: false },
    value: { type: String, default: null },
    mask: { type: Boolean, default: false },
})
const revealed = ref(false)
const fake = computed(() => props.value !== null)
const display = computed(() => (props.mask && !revealed.value)
    ? '•'.repeat((props.value || '').length)
    : (props.value || ''))
</script>

<template>
    <div class="float-field" :class="{ filled, 'has-fake': fake }">
        <slot />
        <fieldset class="float-notch" aria-hidden="true">
            <legend><span><i v-if="required" class="float-star">* </i>{{ label }}</span></legend>
        </fieldset>
        <div v-if="fake" class="float-display">
            <span class="float-value">{{ display }}</span>
            <button v-if="mask" type="button" class="float-eye" tabindex="-1" @click="revealed = !revealed">
                <svg v-if="revealed" viewBox="0 0 24 24"><path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 1.34 3-3-1.34-3-3-3z"/></svg>
                <svg v-else viewBox="0 0 24 24"><path d="M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.43-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z"/></svg>
            </button>
        </div>
        <span class="float-label"><i v-if="required" class="float-star">* </i>{{ label }}</span>
    </div>
</template>

<style scoped>
.float-field {
    --float-label-size: 14px;
    --float-label-scale: .82;
    --float-notch-h: 10px;
    position: relative;
    margin: 16px 0 18px;
    text-align: left;
}

.float-field :deep(.n-input) {
    --n-border: 1px solid color-mix(in srgb, var(--text-muted) 45%, transparent);
    --n-border-hover: 1px solid color-mix(in srgb, var(--text-muted) 75%, transparent);
    --n-color-focus: var(--n-color);
}

/* 单框（非输入组）时边框改由 fieldset 绘制：Naive 的两个边框子元素直接隐藏，
   聚焦阴影环一并关掉，页面上只剩 fieldset 一家边框 */
.float-field:not(:has(.n-input-group)) :deep(.n-input) {
    --n-border: 1px solid transparent;
    --n-border-hover: 1px solid transparent;
    --n-border-focus: 1px solid transparent;
    --n-box-shadow-focus: none;
}

.float-field:not(:has(.n-input-group)) :deep(.n-input__border),
.float-field:not(:has(.n-input-group)) :deep(.n-input__state-border) {
    display: none;
}

.float-notch {
    position: absolute;
    inset: calc(var(--float-notch-h) / -2) 0 0;
    margin: 0;
    padding: 0;
    min-width: 0;
    border: 1px solid color-mix(in srgb, var(--text-muted) 45%, transparent);
    border-radius: var(--rd-md, 10px);
    pointer-events: none;
    transition: border-color .18s var(--ease-out);
}

.float-field:hover .float-notch {
    border-color: color-mix(in srgb, var(--text-muted) 75%, transparent);
}

.float-field:focus-within .float-notch {
    border-color: var(--theme-accent);
}

.float-field:has(.n-input-group) .float-notch {
    display: none;
}

.float-notch legend {
    margin-left: 9px;
    padding: 0;
    height: var(--float-notch-h);
    line-height: normal;
    max-width: 0.01px;
    overflow: hidden;
    transition: max-width .18s var(--ease-out);
}

.float-field:focus-within .float-notch legend,
.float-field.filled .float-notch legend {
    max-width: 100%;
}

.float-notch legend > span {
    display: block;
    padding: 0 4px;
    font-size: calc(var(--float-label-size) * var(--float-label-scale));
    white-space: nowrap;
    visibility: hidden;
}

/* 假显层启用时，真实输入框的文字本体（含自动填充强制底色）透明 */
.has-fake :deep(.n-input__input-el) {
    opacity: 0;
}

.float-display {
    position: absolute;
    inset: 0;
    z-index: 1;
    display: flex;
    align-items: center;
    padding: 0 12px;
    pointer-events: none;
}

.float-value {
    font-size: 14px;
    color: var(--text-primary);
    white-space: pre;
    overflow: hidden;
}

.float-eye {
    pointer-events: auto;
    margin-left: auto;
    display: flex;
    align-items: center;
    padding: 4px;
    background: none;
    border: none;
    color: var(--text-muted);
    cursor: pointer;
}

.float-eye svg {
    width: 20px;
    height: 20px;
    fill: currentColor;
}

@media (hover: none) and (pointer: coarse) and (max-width: 1024px) {
    .float-value {
        font-size: 16px;
    }
}

.float-label {
    position: absolute;
    left: 10px;
    top: 0;
    z-index: 1;
    padding: 0 5px;
    font-size: var(--float-label-size);
    line-height: 1.2;
    color: var(--text-muted);
    pointer-events: none;
    transform: translateY(9px);
    transform-origin: left center;
    transition: transform .18s var(--ease-out), color .18s var(--ease-out);
}

.float-field:focus-within .float-label,
.float-field.filled .float-label {
    transform: translateY(-50%) scale(var(--float-label-scale));
    color: var(--theme-accent);
}

.float-star {
    font-style: normal;
    color: var(--color-error);
}
</style>
