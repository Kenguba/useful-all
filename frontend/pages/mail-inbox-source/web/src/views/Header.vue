<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useScopedI18n } from '@/i18n/app'
import { useHead } from '@unhead/vue'
import { useRoute, useRouter } from 'vue-router'

import { useGlobalState } from '../store'
import { api } from '../api'
import { getRouterPathWithLang, hashPassword } from '../utils'
import { DEFAULT_LOCALE, isSupportedLocale, replaceLocaleInFullPath } from '../i18n/utils'
import { getLocaleLabel, SUPPORTED_LOCALES } from '../i18n/locale-registry'
import Turnstile from '../components/Turnstile.vue'
import { HOUSE_THEMES, houseThemeIdx, houseMode, setHouseTheme, setHouseMode, persistHousePref } from '../utils/house-theme'
import { bindPressDrag } from '../utils/press-drag'
import { panelStack } from '../utils/panel-stack'

const message = useMessage()
const notification = useNotification()

const {
    toggleDark, isDark, isTelegram, showAdminPage, showUserSystem,
    showAuth, auth, loading, openSettings, preferredLocale, userSettings
} = useGlobalState()
const route = useRoute()
const router = useRouter()

const { t, locale } = useScopedI18n('views.Header')
const L = (zh, en) => locale.value === 'zh' ? zh : en

const cfToken = ref('')
const turnstileRef = ref(null)
const authLoading = ref(false)

const authFunc = async () => {
    authLoading.value = true;
    try {
        await api.fetch('/open_api/site_login', {
            method: 'POST',
            body: JSON.stringify({
                password: await hashPassword(auth.value),
                cf_token: cfToken.value
            })
        });
        location.reload()
    } catch (error) {
        message.error(error.message || "error");
        turnstileRef.value?.refresh?.();
        authLoading.value = false;
    }
}

/* ---------- 页头控件组（与 ip-check 页头同实现：胶囊/圆钮/双面板共享一层 mask） ---------- */
const langBtn = ref(null)
const modeBtn = ref(null)
const menuBtn = ref(null)
const langPanel = ref(null)
const themePanel = ref(null)
const navPanel = ref(null)

const toastText = ref('')
const toastShow = ref(false)
let toastTimer = null
function showToast(msg) {
    toastText.value = msg
    toastShow.value = true
    clearTimeout(toastTimer)
    toastTimer = setTimeout(() => { toastShow.value = false }, 1900)
}

const SUN_PATH = "<circle cx='12' cy='12' r='4'></circle><line x1='12' y1='2' x2='12' y2='4.5'></line><line x1='12' y1='19.5' x2='12' y2='22'></line><line x1='4.93' y1='4.93' x2='6.7' y2='6.7'></line><line x1='17.3' y1='17.3' x2='19.07' y2='19.07'></line><line x1='2' y1='12' x2='4.5' y2='12'></line><line x1='19.5' y1='12' x2='22' y2='12'></line><line x1='4.93' y1='19.07' x2='6.7' y2='17.3'></line><line x1='17.3' y1='6.7' x2='19.07' y2='4.93'></line>"
const MOON_PATH = "<path d='M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z'></path>"
const modeIcon = computed(() => isDark.value ? MOON_PATH : SUN_PATH)

const currentLocaleLabel = computed(() => getLocaleLabel(locale.value))

const changeLocale = async (lang) => {
    if (!isSupportedLocale(lang)) {
        return;
    }

    const currentFullPath = route.fullPath;
    const targetFullPath = replaceLocaleInFullPath(currentFullPath, lang);

    if (lang === locale.value && targetFullPath === currentFullPath) {
        panelStack.requestClose();
        return;
    }

    if (lang === DEFAULT_LOCALE) {
        preferredLocale.value = DEFAULT_LOCALE;
    }

    let localeSwitched = false;
    try {
        await router.push({ path: targetFullPath, force: true });
        localeSwitched = router.currentRoute.value.fullPath === targetFullPath;
        if (!localeSwitched) {
            await router.replace({ path: targetFullPath, force: true });
            localeSwitched = router.currentRoute.value.fullPath === targetFullPath;
        }
    } catch (error) {
        console.error('Failed to switch locale', error);
    }

    if (localeSwitched) {
        preferredLocale.value = lang;
        persistHousePref({ locale: lang });
    }
    panelStack.requestClose();
}

/* 语言胶囊单击：中文↔English 直切（与 ip 一致）；其他语言时开语言面板 */
const onLangTap = () => {
    if (locale.value === 'zh') changeLocale('en');
    else if (locale.value === 'en') changeLocale('zh');
    else panelStack.open(langPanel.value);
}

/* 主题钮单击：三态循环 浅色 → 深色 → 纯黑 → 浅色；主题面板开着则先收起，其他面板开着先关掉 */
const onModeTap = () => {
    if (panelStack.isOpen(themePanel.value)) { panelStack.requestClose(); return }
    if (panelStack.top()) panelStack.requestClose();
    const next = houseMode.value === "light" ? "dark" : houseMode.value === "dark" ? "black" : "light";
    setHouseMode(next);
    isDark.value = next !== "light";
    const btn = modeBtn.value;
    if (btn) { btn.classList.add('rotating'); setTimeout(() => btn.classList.remove('rotating'), 450) }
    showToast(next === "dark"
        ? L('已开启深色模式（长按可选 12 色主题）', 'Dark mode on (long-press for 12 themes)')
        : next === "black"
            ? L('已开启纯黑模式（长按可选 12 色主题）', 'Pure black on (long-press for 12 themes)')
            : L('已切换浅色模式', 'Light mode on'));
}

const onSwatchPick = (idx) => {
    setHouseTheme(idx);
    panelStack.close(themePanel.value);
    showToast(L('主题已切换', 'Theme changed'));
}

const version = import.meta.env.PACKAGE_VERSION ? `v${import.meta.env.PACKAGE_VERSION}` : "";
const showGithubForCurrentUser = computed(() => {
    if (!openSettings.value.showGithub) return false;
    if (openSettings.value.showGithubForUser) return true;
    return showAdminPage.value;
});

const menuValue = computed(() => {
    if (route.path.includes("user")) return "user";
    if (route.path.includes("admin")) return "admin";
    return "home";
});

const ICON = {
    mail: '<rect x="3" y="5.5" width="18" height="13" rx="2.5"/><path d="M3.5 7.2 12 13l8.5-5.8"/>',
    user: '<circle cx="12" cy="8" r="3.6"/><path d="M5 19.5c1.2-3.2 3.8-4.8 7-4.8s5.8 1.6 7 4.8"/>',
    admin: '<path d="M12 3l7 2.8v5.4c0 4.4-2.9 7.4-7 9.3-4.1-1.9-7-4.9-7-9.3V5.8z"/><path d="M9.3 11.8l2 2 3.6-4.1"/>',
    status: '<path d="M4 12h4l2.5-6 3.5 12 2.5-6H20"/>',
    code: '<path d="M8.5 6 3 12l5.5 6M15.5 6 21 12l-5.5 6"/>',
}

const navItems = computed(() => [
    {
        key: "home", icon: ICON.mail, title: t('mailbox'),
        desc: L('收发邮件的主页', 'Your mailbox home'),
        show: true, cur: menuValue.value === "home",
        go: () => router.push(getRouterPathWithLang('/', locale.value)),
    },
    {
        key: "user", icon: ICON.user, title: t('userCenter'),
        desc: L('账号与地址管理', 'Account & addresses'),
        show: showUserSystem.value && !isTelegram.value, cur: menuValue.value === "user",
        go: () => router.push(getRouterPathWithLang('/user', locale.value)),
    },
    {
        key: "admin", icon: ICON.admin, title: t('admin'),
        desc: L('站点管理与统计', 'Site admin & stats'),
        show: true, cur: menuValue.value === "admin",
        go: async () => {
            loading.value = true;
            await router.push(getRouterPathWithLang('/admin', locale.value));
            loading.value = false;
        },
    },
    {
        key: "status", icon: ICON.status, title: t('status'),
        desc: L('服务运行状态', 'Service status'),
        show: !!openSettings.value?.statusUrl, cur: false,
        href: openSettings.value?.statusUrl,
    },
    {
        key: "github", icon: ICON.code, title: version || 'Github',
        desc: L('开源项目主页', 'Open source project'),
        show: showGithubForCurrentUser.value, cur: false,
        href: "https://github.com/dreamhunter2333/cloudflare_temp_email",
    },
].filter(item => item.show))

const onNavItem = async (item) => {
    panelStack.requestClose();
    if (item.cur) return;
    if (item.go) await item.go();
}

useHead({
    title: () => openSettings.value.title || t('title'),
    meta: [
        { name: "description", content: openSettings.value.description || t('title') },
    ]
});

/* logo 区：单击回首页；连点 5 次进后台（邮箱既有隐藏入口，保留） */
const logoClickCount = ref(0);
const brandClick = async () => {
    if (!route.path.includes("admin")) {
        logoClickCount.value++;
        if (logoClickCount.value >= 5) {
            logoClickCount.value = 0;
            loading.value = true;
            await router.push(getRouterPathWithLang('/admin', locale.value));
            loading.value = false;
            return;
        }
    } else {
        logoClickCount.value = 0;
    }
    if (menuValue.value !== "home") {
        await router.push(getRouterPathWithLang('/', locale.value));
    }
}

let unbinds = []
onMounted(async () => {
    await api.getOpenSettings(message, notification);
    // make sure user_id is fetched
    if (showUserSystem.value && !userSettings.value.user_id) await api.getUserSettings(message);

    unbinds.push(bindPressDrag({
        el: menuBtn.value, threshold: 320, itemSelector: ".nav-item",
        onOpen: () => { if (!panelStack.isOpen(navPanel.value)) panelStack.open(navPanel.value) },
        onSelect: item => item.click(),
        onClick: () => panelStack.toggle(navPanel.value),
    }))
    unbinds.push(bindPressDrag({
        el: modeBtn.value, threshold: 320, cancelOnLeave: true, itemSelector: ".swatch-item",
        onOpen: () => panelStack.open(themePanel.value),
        onSlide: item => {
            if (item) {
                setHouseTheme(Number(item.getAttribute("data-theme-idx")));
                if (navigator.vibrate) navigator.vibrate(8);
            }
        },
        onSelect: () => { panelStack.close(themePanel.value); showToast(L('主题已切换', 'Theme changed')) },
        onTap: onModeTap,
    }))
    unbinds.push(bindPressDrag({
        el: langBtn.value, threshold: 320, itemSelector: ".locale-item",
        onOpen: () => panelStack.open(langPanel.value),
        onSelect: item => item.click(),
        onTap: onLangTap,
    }))
});

onUnmounted(() => {
    unbinds.forEach(fn => fn());
    unbinds = [];
    clearTimeout(toastTimer);
});
</script>

<template>
    <div class="mail-topbar" @contextmenu.prevent>
        <div class="top-nav-bar">
            <a class="mail-brand" @click.prevent="brandClick">
                <span class="mark-wrap" aria-hidden="true">
                    <svg width="30" height="30" viewBox="0 0 32 32" fill="none">
                        <rect x="3" y="7.5" width="21.5" height="17" rx="3.2" fill="url(#mailMarkGrad)" />
                        <path d="M5 10.8 13.8 18 22.5 10.8" stroke="#FFFFFF" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round" />
                        <circle cx="24.6" cy="23.4" r="6.4" fill="#FFFFFF" />
                        <g transform="translate(18.9 17.7) scale(0.475)" stroke="var(--theme-accent, #1989AC)" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round">
                            <circle cx="12" cy="12" r="4" />
                            <path d="M16 8v5a3 3 0 0 0 6 0v-1a10 10 0 1 0-3.92 7.94" />
                        </g>
                        <defs>
                            <linearGradient id="mailMarkGrad" x1="3" y1="25" x2="25" y2="7" gradientUnits="userSpaceOnUse">
                                <stop style="stop-color:var(--theme-accent, #1989AC)" />
                                <stop offset="1" style="stop-color:var(--theme-accent, #1989AC)" stop-opacity=".62" />
                            </linearGradient>
                        </defs>
                    </svg>
                </span>
                <span class="brand-text">{{ openSettings.title || t('title') }}</span>
            </a>
            <div class="top-widgets">
                <button class="lang-btn" ref="langBtn" type="button">
                    <svg viewBox="0 0 24 24">
                        <circle cx="12" cy="12" r="10"></circle>
                        <line x1="2" y1="12" x2="22" y2="12"></line>
                        <path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"></path>
                    </svg>
                    <span>{{ currentLocaleLabel }}</span>
                </button>
                <button class="mode-btn" ref="modeBtn" type="button" aria-label="theme">
                    <svg viewBox="0 0 24 24" v-html="modeIcon"></svg>
                </button>
                <button class="menu-btn" ref="menuBtn" type="button" aria-label="menu">
                    <svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round">
                        <line x1="4" y1="7" x2="20" y2="7"></line>
                        <line x1="4" y1="12" x2="16" y2="12"></line>
                        <line x1="4" y1="17" x2="20" y2="17"></line>
                    </svg>
                </button>
                <div class="ipc-panel" id="mailLangPanel" ref="langPanel">
                    <div class="panel-hd">
                        <span class="panel-title">{{ L('语言', 'Language') }}</span>
                        <span class="panel-hint">{{ L('长按滑动或点击选择', 'Long-press, slide or tap to pick') }}</span>
                    </div>
                    <div class="nav-menu-list">
                        <button v-for="lang in SUPPORTED_LOCALES" :key="lang" type="button"
                            class="nav-item locale-item" :class="{ cur: lang === locale }"
                            :data-locale="lang" @click="changeLocale(lang)">
                            <span class="nav-menu-icon">
                                <svg viewBox="0 0 24 24">
                                    <circle cx="12" cy="12" r="9" />
                                    <path d="M3 12h18M12 3a13.5 13.5 0 0 1 0 18M12 3a13.5 13.5 0 0 0 0 18" />
                                </svg>
                            </span>
                            <span>
                                <span class="nav-menu-title">{{ getLocaleLabel(lang) }}</span>
                            </span>
                        </button>
                    </div>
                </div>
                <div class="ipc-panel" id="mailThemePanel" ref="themePanel">
                    <div class="panel-hd">
                        <span class="panel-title">{{ L('12色弥散主题', '12 Diffuse Themes') }}</span>
                        <span class="panel-hint">{{ L('长按滑动或点击选择', 'Long-press, slide or tap to pick') }}</span>
                    </div>
                    <div class="swatch-grid">
                        <div v-for="(themeItem, i) in HOUSE_THEMES" :key="themeItem.nameEn" class="swatch-item"
                            :class="{ active: i === houseThemeIdx }" :data-theme-idx="i"
                            @click="onSwatchPick(i)">
                            <span class="swatch-orb"
                                :style="{ background: `linear-gradient(135deg, ${themeItem.orb1} 0%, ${themeItem.orb2} 65%, ${themeItem.refreshBg} 100%)` }"></span>
                            <span class="swatch-label">{{ locale === 'zh' ? themeItem.name : themeItem.nameEn }}</span>
                        </div>
                    </div>
                </div>
                <div class="ipc-panel" id="mailNavPanel" ref="navPanel">
                    <div class="panel-hd">
                        <span class="panel-title">{{ L('站点导航', 'Navigation') }}</span>
                        <span class="panel-hint">{{ L('长按滑动或点击选择', 'Long-press, slide or tap to pick') }}</span>
                    </div>
                    <div class="nav-menu-list">
                        <template v-for="item in navItems" :key="item.key">
                            <a v-if="item.href" class="nav-item" :href="item.href" target="_blank"
                                rel="noopener noreferrer" @click="panelStack.requestClose()">
                                <span class="nav-menu-icon"><svg viewBox="0 0 24 24" v-html="item.icon"></svg></span>
                                <span>
                                    <span class="nav-menu-title">{{ item.title }}</span>
                                    <div class="nav-menu-desc">{{ item.desc }}</div>
                                </span>
                            </a>
                            <button v-else type="button" class="nav-item" :class="{ cur: item.cur }"
                                @click="onNavItem(item)">
                                <span class="nav-menu-icon"><svg viewBox="0 0 24 24" v-html="item.icon"></svg></span>
                                <span>
                                    <span class="nav-menu-title">{{ item.title }}</span>
                                    <div class="nav-menu-desc">{{ item.desc }}</div>
                                </span>
                            </button>
                        </template>
                    </div>
                </div>
            </div>
        </div>
        <div class="toast-bar" :class="{ show: toastShow }">{{ toastText }}</div>
        <n-modal v-model:show="showAuth" :closable="false" :closeOnEsc="false" :maskClosable="false" preset="dialog"
            :title="t('accessHeader')">
            <p>{{ t('accessTip') }}</p>
            <n-input v-kb="'pw/go/current-password'" v-model:value="auth" type="password" show-password-on="click" @keydown.enter="!$event.isComposing && authFunc()" />
            <Turnstile ref="turnstileRef" v-if="openSettings.enableGlobalTurnstileCheck" v-model:value="cfToken" />
            <template #action>
                <n-button :loading="authLoading" @click="authFunc" type="primary">
                    {{ t('ok') }}
                </n-button>
            </template>
        </n-modal>
    </div>
</template>

<style scoped>
.n-alert {
    margin-top: 10px;
    margin-bottom: 10px;
    text-align: center;
}

.center {
    display: flex;
    text-align: left;
    place-items: center;
    justify-content: center;
    margin: 20px;
}
</style>
