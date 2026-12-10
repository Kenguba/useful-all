<script setup>
import {
  darkTheme,
} from 'naive-ui'
import { computed, onMounted, watch, watchEffect } from 'vue'
import { useHead } from '@unhead/vue'
import { useI18n } from 'vue-i18n'
import { useGlobalState } from './store'
import { useIsMobile } from './utils/composables'
import Header from './views/Header.vue';
import Footer from './views/Footer.vue';
import { api } from './api'
import { getNaiveLocaleConfig } from './i18n/naive-locale'
import { DEFAULT_LOCALE, isSupportedLocale } from './i18n/utils'
import { APP_CONFIG } from './config'
import { HOUSE_THEMES, houseThemeIdx, houseMode, applyHouseTheme, readHousePref, mixHex } from './utils/house-theme'

const {
  isDark, useSideMargin, telegramApp, isTelegram
} = useGlobalState()

/* ken 家主题家族初始化：Cookie A → localStorage → 默认（12 号幻彩全息） */
const housePref = readHousePref()
houseThemeIdx.value = housePref.idx
if (housePref.mode !== null) { houseMode.value = housePref.mode; isDark.value = housePref.mode !== "light" }
watch([houseThemeIdx, houseMode], () => applyHouseTheme(houseThemeIdx.value, houseMode.value), { immediate: true })
watch(isDark, (d) => { if ((houseMode.value !== "light") !== d) houseMode.value = d ? "dark" : "light" })
const adClient = APP_CONFIG.GOOGLE_AD_CLIENT;
const adSlot = APP_CONFIG.GOOGLE_AD_SLOT;
const { locale } = useI18n({ useScope: 'global' });
const theme = computed(() => isDark.value ? darkTheme : null)

const FONT_FAMILY = '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif'

const lightThemeOverrides = {
  common: {
    primaryColor: '#0c5a43',
    primaryColorHover: '#0e6d51',
    primaryColorPressed: '#084733',
    primaryColorSuppl: '#0e6d51',
    infoColor: '#33698c',
    infoColorHover: '#3d7ca6',
    infoColorPressed: '#2a5878',
    infoColorSuppl: '#3d7ca6',
    successColor: '#1e9e6a',
    successColorHover: '#25b47b',
    successColorPressed: '#178257',
    successColorSuppl: '#25b47b',
    borderRadius: '8px',
    borderRadiusSmall: '6px',
    fontFamily: FONT_FAMILY,
    bodyColor: '#f3f8fa',
  },
  Card: {
    borderRadius: '12px',
    color: '#ffffff', colorEmbedded: '#ffffff',
    borderColor: '#e2eae6',
  },
  Message: {
    padding: '10px 18px',
    borderRadius: '10px',
    maxWidth: 'min(560px, 90vw)',
    boxShadow: '0 6px 24px rgba(6, 32, 24, 0.14)',
  },
  Notification: {
    color: 'rgba(233, 243, 252, 0.94)',
  },
}

const darkThemeOverrides = {
  common: {
    primaryColor: '#35b184',
    primaryColorHover: '#4cc298',
    primaryColorPressed: '#2a9673',
    primaryColorSuppl: '#4cc298',
    infoColor: '#5b93b8',
    infoColorHover: '#6fa5c9',
    infoColorPressed: '#4a7ea3',
    infoColorSuppl: '#6fa5c9',
    successColor: '#3cb179',
    successColorHover: '#4ec48c',
    successColorPressed: '#2f9967',
    successColorSuppl: '#4ec48c',
    borderRadius: '8px',
    borderRadiusSmall: '6px',
    fontFamily: FONT_FAMILY,
    bodyColor: '#090d16',
    modalColor: '#151f32',
    popoverColor: '#1b273d',
  },
  Card: {
    borderRadius: '12px',
    color: '#151f32', colorEmbedded: '#151f32',
    borderColor: 'rgba(255, 255, 255, 0.09)',
  },
  Message: {
    padding: '10px 18px',
    borderRadius: '10px',
    maxWidth: 'min(560px, 90vw)',
    boxShadow: '0 6px 24px rgba(0, 0, 0, 0.5)',
  },
  Notification: {
    color: 'rgba(21, 41, 66, 0.94)',
  },
  Drawer: { color: '#151f32' },
  Dialog: { color: '#151f32' },
  Popover: { color: '#1b273d' },
  Dropdown: { color: '#1b273d' },
}

const blackThemeOverrides = { ...darkThemeOverrides, common: { ...darkThemeOverrides.common, bodyColor: '#000000', modalColor: '#1C1C1E', popoverColor: '#2C2C2E' }, Card: { ...darkThemeOverrides.Card, color: '#1C1C1E', colorEmbedded: '#1C1C1E', borderColor: '#38383A' }, Drawer: { color: '#1C1C1E' }, Dialog: { color: '#1C1C1E' }, Popover: { color: '#2C2C2E' }, Dropdown: { color: '#2C2C2E' }, Notification: { color: '#2C2C2E' }, Input: { color: '#2C2C2E', colorFocus: '#2C2C2E' } }
const themeOverrides = computed(() => houseMode.value === 'black' ? blackThemeOverrides : isDark.value ? darkThemeOverrides : lightThemeOverrides)
const localeConfig = computed(() => getNaiveLocaleConfig(isSupportedLocale(locale.value) ? locale.value : DEFAULT_LOCALE))
const isMobile = useIsMobile()
const showSideMargin = computed(() => !isMobile.value && useSideMargin.value);
const showAd = computed(() => !isMobile.value && adClient && adSlot);
const gridMaxCols = computed(() => showAd.value ? 8 : 12);

watchEffect(() => {
  if (typeof document === 'undefined') return
  document.documentElement.lang = isSupportedLocale(locale.value) ? locale.value : DEFAULT_LOCALE
})

if (showAd.value) {
  useHead({
    script: [{
      src: `https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js?client=${adClient}`,
      async: true,
      crossorigin: 'anonymous',
    }],
  })
}

onMounted(async () => {
  try {
    await api.getUserSettings();
  } catch (error) {
    console.error(error);
  }

  const token = APP_CONFIG.CF_WEB_ANALY_TOKEN;

  const exist = document.querySelector('script[src="https://static.cloudflareinsights.com/beacon.min.js"]') !== null
  if (token && !exist) {
    const script = document.createElement('script');
    script.defer = true;
    script.src = 'https://static.cloudflareinsights.com/beacon.min.js';
    script.dataset.cfBeacon = `{ token: ${token} }`;
    document.body.appendChild(script);
  }

  // check if google ad is enabled
  if (showAd.value) {
    (window.adsbygoogle = window.adsbygoogle || []).push({});
    (window.adsbygoogle = window.adsbygoogle || []).push({});
  }


  // check if telegram is enabled
  const enableTelegram = APP_CONFIG.IS_TELEGRAM;
  if (
    (typeof enableTelegram === 'boolean' && enableTelegram === true)
    ||
    (typeof enableTelegram === 'string' && enableTelegram === 'true')
  ) {
    await new Promise((resolve, reject) => {
      const script = document.createElement('script');
      script.src = 'https://telegram.org/js/telegram-web-app.js';
      script.onload = resolve;
      script.onerror = reject;
      document.body.appendChild(script);
    });
    telegramApp.value = window.Telegram?.WebApp || {};
    isTelegram.value = !!window.Telegram?.WebApp?.initData;
  }
});
</script>

<template>
  <n-config-provider :locale="localeConfig.locale" :date-locale="localeConfig.dateLocale" :theme="theme"
    :theme-overrides="themeOverrides">
    <n-global-style />
    <n-notification-provider container-style="margin-top: 60px;">
      <n-message-provider placement="bottom">
        <n-grid x-gap="12" :cols="gridMaxCols">
            <n-gi v-if="showSideMargin" span="1">
              <div class="side" v-if="showAd">
                <ins class="adsbygoogle" style="display:block" :data-ad-client="adClient" :data-ad-slot="adSlot"
                  data-ad-format="auto" data-full-width-responsive="true"></ins>
              </div>
            </n-gi>
            <n-gi :span="!showSideMargin ? gridMaxCols : (gridMaxCols - 2)">
              <div class="main">
                <div class="layout-stack">
                  <div class="layout-body">
                    <Header />
                    <router-view v-slot="{ Component }">
                      <transition name="route" mode="out-in">
                        <component :is="Component" />
                      </transition>
                    </router-view>
                  </div>
                  <Footer />
                </div>
              </div>
            </n-gi>
            <n-gi v-if="showSideMargin" span="1">
              <div class="side" v-if="showAd">
                <ins class="adsbygoogle" style="display:block" :data-ad-client="adClient" :data-ad-slot="adSlot"
                  data-ad-format="auto" data-full-width-responsive="true"></ins>
              </div>
            </n-gi>
          </n-grid>
        <n-back-top />
      </n-message-provider>
    </n-notification-provider>
  </n-config-provider>
</template>


<style>
.n-switch {
  margin-left: 10px;
  margin-right: 10px;
}

@media (hover: none) and (pointer: coarse) and (max-width: 1024px) {
  :where(input, textarea, select, [contenteditable="true"]) {
    font-size: 16px !important;
  }

  :where(.n-input, .n-input-number, .n-base-selection, .n-input-group-label) {
    --n-font-size: 16px !important;
  }
}
</style>

<style scoped>
.side {
  height: 100vh;
  height: 100dvh;
}

.main {
  min-height: 100vh;
  min-height: 100dvh;
  max-width: 1160px;
  margin: 0 auto;
  padding: 0 16px;
  box-sizing: border-box;
  text-align: left;
  display: flex;
  flex-direction: column;
}

.n-grid {
  flex: 1;
  min-height: 0;
  grid-template-rows: minmax(0, 1fr);
}

.layout-stack {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.layout-body {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.n-gi {
  height: 100%;
}
</style>
