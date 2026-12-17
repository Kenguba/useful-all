<script setup>
import { computed, onMounted, ref } from 'vue';
import { useScopedI18n } from '@/i18n/app'
import { useRouter } from 'vue-router'

import { useGlobalState } from '../store'
import { api } from '../api'
import { getRouterPathWithLang, hashPassword } from '../utils'
import { useIsMobile } from '../utils/composables'
import Turnstile from '../components/Turnstile.vue'
import { useStorage } from '@vueuse/core'
import AdminNavDrawer from './admin/AdminNavDrawer.vue'
import AdminSubNav from './admin/AdminSubNav.vue'

import SenderAccess from './admin/SenderAccess.vue'
import Statistics from "./admin/Statistics.vue"
import SendBox from './admin/SendBox.vue';
import Account from './admin/Account.vue';
import CreateAccount from './admin/CreateAccount.vue';
import AccountSettings from './admin/AccountSettings.vue';
import UserManagement from './admin/UserManagement.vue';
import UserSettings from './admin/UserSettings.vue';
import UserOauth2Settings from './admin/UserOauth2Settings.vue';
import RoleAddressConfig from './admin/RoleAddressConfig.vue';
import Mails from './admin/Mails.vue';
import MailsUnknow from './admin/MailsUnknow.vue';
import About from './common/About.vue';
import Maintenance from './admin/Maintenance.vue';
import DatabaseManager from './admin/DatabaseManager.vue';
import Appearance from './common/Appearance.vue';
import Telegram from './admin/Telegram.vue';
import Webhook from './admin/Webhook.vue';
import MailWebhook from './admin/MailWebhook.vue';
import WorkerConfig from './admin/WorkerConfig.vue';
import IpBlacklistSettings from './admin/IpBlacklistSettings.vue';
import AiExtractSettings from './admin/AiExtractSettings.vue';
import RedeemCodes from './admin/RedeemCodes.vue';

const {
  adminAuth, showAdminAuth, adminTab, loading,
  globalTabplacement, showAdminPage, userSettings,
  openSettings, showUserSystem
} = useGlobalState()
const message = useMessage()
const router = useRouter()

const SendMail = defineAsyncComponent(() => {
  loading.value = true;
  return import('./admin/SendMail.vue')
    .finally(() => loading.value = false);
});

const cfToken = ref('')
const turnstileRef = ref(null)

const isMobile = useIsMobile()
const adminTabSize = computed(() => isMobile.value ? 'small' : 'medium')

const authFunc = async () => {
  try {
    await api.fetch('/open_api/admin_login', {
      method: 'POST',
      body: JSON.stringify({
        password: await hashPassword(tmpAdminAuth.value),
        cf_token: cfToken.value
      })
    });
    adminAuth.value = tmpAdminAuth.value;
    location.reload()
  } catch (error) {
    message.error(error.message || "error");
    turnstileRef.value?.refresh?.();
  }
}

const showLogoutModal = ref(false)

const handleLogout = async () => {
  // 清空管理员认证
  adminAuth.value = '';
  // 重置管理员相关状态
  showAdminAuth.value = false;
  adminTab.value = 'account';
  // 显示成功提示并跳转
  message.success(t('logoutSuccess'));
  await router.push(getRouterPathWithLang('/', locale.value));
}

const { t, locale } = useScopedI18n('views.Admin')

const showAdminPasswordModal = computed(() => !showAdminPage.value || showAdminAuth.value)
const tmpAdminAuth = ref('')
// 判断是否通过 admin password 登录（而非用户管理员权限）
const isAdminPasswordLogin = computed(() => !!adminAuth.value)

// 获取当前登录方式
const currentLoginMethod = computed(() => {
  if (adminAuth.value) {
    return t('loginViaPassword');
  } else if (userSettings.value.is_admin) {
    return t('loginViaUserAdmin');
  } else if (openSettings.value.disableAdminPasswordCheck) {
    return t('loginViaDisabledCheck');
  }
  return '';
})

/* ---------- 导航抽屉体系（Google 管理控制台式：常用钉在外面、全项收进左侧抽屉分组列全） ---------- */
const L = (zh, en) => locale.value === 'zh' ? zh : en
const drawerShow = ref(false)
const subTabs = ref({
  qucickSetup: 'database',
  account: 'account',
  user: 'user_management',
  mails: 'mails',
  maintenance: 'database',
})

const navGroups = computed(() => [
  {
    name: 'qucickSetup', label: t('qucickSetup'), children: [
      { name: 'database', label: t('database') },
      { name: 'account_settings', label: t('mailbox_settings') },
      ...(showUserSystem.value ? [{ name: 'user_settings', label: t('user_settings') }] : []),
      { name: 'workerconfig', label: t('workerconfig') },
    ]
  },
  {
    name: 'account', label: t('mailbox_management'), children: [
      { name: 'account', label: t('mailbox_list') },
      { name: 'account_create', label: t('mailbox_create') },
      { name: 'account_settings', label: t('mailbox_settings') },
      { name: 'senderAccess', label: t('senderAccess') },
      { name: 'ipBlacklistSettings', label: t('ipBlacklistSettings') },
      { name: 'aiExtractSettings', label: t('aiExtractSettings') },
      { name: 'webhook', label: t('webhookSettings') },
    ]
  },
  ...(showUserSystem.value ? [{
    name: 'user', label: t('user'), children: [
      { name: 'user_management', label: t('user_management') },
      { name: 'user_settings', label: t('user_settings') },
      { name: 'userOauth2Settings', label: t('userOauth2Settings') },
      { name: 'roleAddressConfig', label: t('roleAddressConfig') },
    ]
  }] : []),
  {
    name: 'mails', label: t('mails'), children: [
      { name: 'mails', label: t('mails') },
      { name: 'unknow', label: t('unknow') },
      { name: 'sendBox', label: t('sendBox') },
      { name: 'sendMail', label: t('sendMail') },
      { name: 'mailWebhook', label: t('mailWebhook') },
    ]
  },
  { name: 'telegram', label: t('telegram'), children: [] },
  { name: 'statistics', label: t('statistics'), children: [] },
  ...(openSettings.value.enableRedeemCode ? [{ name: 'redeemCodes', label: t('redeemCodes'), children: [] }] : []),
  {
    name: 'maintenance', label: t('maintenance'), children: [
      { name: 'database', label: t('database') },
      { name: 'workerconfig', label: t('workerconfig') },
      { name: 'maintenance', label: t('maintenance') },
    ]
  },
  { name: 'appearance', label: t('appearance'), children: [] },
  { name: 'adminAccount', label: t('adminAccount'), children: [] },
  { name: 'about', label: t('about'), children: [] },
])

/* 收藏钉选：跟本站存储口径走 localStorage（VueUse useStorage），刷新后还在 */
const navPins = useStorage('mail-admin-nav-pins', {
  l1: ['account', 'mails', 'user', 'qucickSetup'],
  l2: {
    qucickSetup: ['database'],
    account: ['account'],
    user: ['user_management'],
    mails: ['mails'],
    maintenance: ['database'],
  },
})
const pinsL1 = computed(() => (navPins.value.l1 || []).filter(n => navGroups.value.some(g => g.name === n)))
const pinsL2 = computed(() => navPins.value.l2 || {})
const pinnedL1Items = computed(() => pinsL1.value
  .map(n => navGroups.value.find(g => g.name === n))
  .filter(Boolean)
  .map(g => ({ name: g.name, label: g.label })))
const pinnedSubItems = (group) => {
  const g = navGroups.value.find(x => x.name === group)
  if (!g) return []
  return (pinsL2.value[group] || [])
    .map(n => g.children.find(c => c.name === n))
    .filter(Boolean)
}

const togglePinL1 = (name) => {
  const cur = [...(navPins.value.l1 || [])]
  const i = cur.indexOf(name)
  if (i >= 0) cur.splice(i, 1)
  else {
    if (cur.length >= 6) { message.warning(L('外面最多钉 6 个，其余在抽屉里', 'Up to 6 pinned outside; the rest live in the drawer')); return }
    cur.push(name)
  }
  navPins.value = { ...navPins.value, l1: cur }
}
const togglePinL2 = (group, sub) => {
  const l2 = { ...(navPins.value.l2 || {}) }
  const cur = [...(l2[group] || [])]
  const i = cur.indexOf(sub)
  if (i >= 0) cur.splice(i, 1)
  else {
    if (cur.length >= 4) { message.warning(L('每组最多钉 4 个，其余在抽屉里', 'Up to 4 pinned per group; the rest live in the drawer')); return }
    cur.push(sub)
  }
  l2[group] = cur
  navPins.value = { ...navPins.value, l2 }
}

const selectL1 = (name) => { adminTab.value = name; drawerShow.value = false }
const selectSub = (group, sub) => {
  subTabs.value = { ...subTabs.value, [group]: sub }
  adminTab.value = group
  drawerShow.value = false
}

onMounted(async () => {
  // make sure openSettings is fetched for turnstile check
  if (!openSettings.value.fetched) await api.getOpenSettings(message);
  // make sure user_id is fetched
  if (!userSettings.value.user_id) await api.getUserSettings(message);
})
</script>

<template>
  <div class="admin-root" v-if="openSettings.fetched && userSettings.fetched">
    <n-modal v-model:show="showAdminPasswordModal" :closable="false" :closeOnEsc="false" :maskClosable="false"
      preset="dialog" :title="t('accessHeader')">
      <p>{{ t('accessTip') }}</p>
      <n-input v-kb="'pw/go/current-password'" v-model:value="tmpAdminAuth" type="password" show-password-on="click" @keydown.enter="!$event.isComposing && authFunc()" />
      <Turnstile ref="turnstileRef" v-if="openSettings.enableGlobalTurnstileCheck" v-model:value="cfToken" />
      <template #action>
        <n-button @click="authFunc" type="primary" :loading="loading">
          {{ t('ok') }}
        </n-button>
      </template>
    </n-modal>
    <AdminSubNav v-if="showAdminPage" :items="pinnedL1Items" :value="adminTab"
      :all-text="L('全部', 'All')" @select="selectL1" @open-all="drawerShow = true" />
    <n-tabs v-if="showAdminPage" class="admin-l1-tabs" type="card" v-model:value="adminTab" :placement="globalTabplacement" :size="adminTabSize">
      <n-tab-pane name="qucickSetup" :tab="t('qucickSetup')">
        <AdminSubNav :items="pinnedSubItems('qucickSetup')" :value="subTabs.qucickSetup"
          :all-text="L('全部', 'All')" @select="(n) => selectSub('qucickSetup', n)" @open-all="drawerShow = true" />
        <n-tabs key="quick-setup-tabs" class="admin-l2-tabs" v-model:value="subTabs.qucickSetup" type="bar" :justify-content="isMobile ? 'start' : 'center'" :size="adminTabSize" animated>
          <n-tab-pane name="database" :tab="t('database')">
            <DatabaseManager />
          </n-tab-pane>
          <n-tab-pane name="account_settings" :tab="t('mailbox_settings')">
            <AccountSettings />
          </n-tab-pane>
          <n-tab-pane v-if="showUserSystem" name="user_settings" :tab="t('user_settings')">
            <UserSettings />
          </n-tab-pane>
          <n-tab-pane name="workerconfig" :tab="t('workerconfig')">
            <WorkerConfig />
          </n-tab-pane>
        </n-tabs>
      </n-tab-pane>
      <n-tab-pane name="account" :tab="t('mailbox_management')">
        <AdminSubNav :items="pinnedSubItems('account')" :value="subTabs.account"
          :all-text="L('全部', 'All')" @select="(n) => selectSub('account', n)" @open-all="drawerShow = true" />
        <n-tabs key="account-tabs" class="admin-l2-tabs" v-model:value="subTabs.account" type="bar" :justify-content="isMobile ? 'start' : 'center'" :size="adminTabSize" animated>
          <n-tab-pane name="account" :tab="t('mailbox_list')">
            <Account />
          </n-tab-pane>
          <n-tab-pane name="account_create" :tab="t('mailbox_create')">
            <CreateAccount />
          </n-tab-pane>
          <n-tab-pane name="account_settings" :tab="t('mailbox_settings')">
            <AccountSettings />
          </n-tab-pane>
          <n-tab-pane name="senderAccess" :tab="t('senderAccess')">
            <SenderAccess />
          </n-tab-pane>
          <n-tab-pane name="ipBlacklistSettings" :tab="t('ipBlacklistSettings')">
            <IpBlacklistSettings />
          </n-tab-pane>
          <n-tab-pane name="aiExtractSettings" :tab="t('aiExtractSettings')">
            <AiExtractSettings />
          </n-tab-pane>
          <n-tab-pane name="webhook" :tab="t('webhookSettings')">
            <Webhook />
          </n-tab-pane>
        </n-tabs>
      </n-tab-pane>
      <n-tab-pane v-if="showUserSystem" name="user" :tab="t('user')">
        <AdminSubNav :items="pinnedSubItems('user')" :value="subTabs.user"
          :all-text="L('全部', 'All')" @select="(n) => selectSub('user', n)" @open-all="drawerShow = true" />
        <n-tabs key="user-tabs" class="admin-l2-tabs" v-model:value="subTabs.user" type="bar" :justify-content="isMobile ? 'start' : 'center'" :size="adminTabSize" animated>
          <n-tab-pane name="user_management" :tab="t('user_management')">
            <UserManagement />
          </n-tab-pane>
          <n-tab-pane name="user_settings" :tab="t('user_settings')">
            <UserSettings />
          </n-tab-pane>
          <n-tab-pane name="userOauth2Settings" :tab="t('userOauth2Settings')">
            <UserOauth2Settings />
          </n-tab-pane>
          <n-tab-pane name="roleAddressConfig" :tab="t('roleAddressConfig')">
            <RoleAddressConfig />
          </n-tab-pane>
        </n-tabs>
      </n-tab-pane>
      <n-tab-pane name="mails" :tab="t('mails')">
        <AdminSubNav :items="pinnedSubItems('mails')" :value="subTabs.mails"
          :all-text="L('全部', 'All')" @select="(n) => selectSub('mails', n)" @open-all="drawerShow = true" />
        <n-tabs key="mails-tabs" class="admin-l2-tabs" v-model:value="subTabs.mails" type="bar" :justify-content="isMobile ? 'start' : 'center'" :size="adminTabSize" animated>
          <n-tab-pane name="mails" :tab="t('mails')">
            <Mails />
          </n-tab-pane>
          <n-tab-pane name="unknow" :tab="t('unknow')">
            <MailsUnknow />
          </n-tab-pane>
          <n-tab-pane name="sendBox" :tab="t('sendBox')">
            <SendBox />
          </n-tab-pane>
          <n-tab-pane name="sendMail" :tab="t('sendMail')">
            <SendMail />
          </n-tab-pane>
          <n-tab-pane name="mailWebhook" :tab="t('mailWebhook')">
            <MailWebhook />
          </n-tab-pane>
        </n-tabs>
      </n-tab-pane>
      <n-tab-pane name="telegram" :tab="t('telegram')">
        <Telegram />
      </n-tab-pane>
      <n-tab-pane name="statistics" :tab="t('statistics')">
        <Statistics />
      </n-tab-pane>
      <n-tab-pane v-if="openSettings.enableRedeemCode" name="redeemCodes" :tab="t('redeemCodes')">
        <RedeemCodes />
      </n-tab-pane>
      <n-tab-pane name="maintenance" :tab="t('maintenance')">
        <AdminSubNav :items="pinnedSubItems('maintenance')" :value="subTabs.maintenance"
          :all-text="L('全部', 'All')" @select="(n) => selectSub('maintenance', n)" @open-all="drawerShow = true" />
        <n-tabs key="maintenance-tabs" class="admin-l2-tabs" v-model:value="subTabs.maintenance" type="bar" :justify-content="isMobile ? 'start' : 'center'" :size="adminTabSize" animated>
          <n-tab-pane name="database" :tab="t('database')">
            <DatabaseManager />
          </n-tab-pane>
          <n-tab-pane name="workerconfig" :tab="t('workerconfig')">
            <WorkerConfig />
          </n-tab-pane>
          <n-tab-pane name="maintenance" :tab="t('maintenance')">
            <Maintenance />
          </n-tab-pane>
        </n-tabs>
      </n-tab-pane>
      <n-tab-pane name="appearance" :tab="t('appearance')">
        <Appearance />
      </n-tab-pane>
      <n-tab-pane name="adminAccount" :tab="t('adminAccount')">
        <div style="display: flex; justify-content: center; padding: 20px;">
          <n-card style="width: 100%; max-width: 600px;">
            <n-space vertical>
              <n-text strong>{{ t('loginMethod') }}</n-text>
              <n-text>{{ currentLoginMethod }}</n-text>
              <n-divider v-if="isAdminPasswordLogin" />
              <n-button v-if="isAdminPasswordLogin" type="warning" @click="showLogoutModal = true" block>
                {{ t('logout') }}
              </n-button>
            </n-space>
          </n-card>
        </div>
      </n-tab-pane>
      <n-tab-pane name="about" :tab="t('about')">
        <About />
      </n-tab-pane>
    </n-tabs>
    <AdminNavDrawer :show="drawerShow" :groups="navGroups" :current-l1="adminTab"
      :current-subs="subTabs" :pins-l1="pinsL1" :pins-l2="pinsL2"
      :title-text="L('全部功能', 'All features')" :pinned-text="L('钉到外面', 'Pin outside')"
      @close="drawerShow = false" @select-l1="selectL1" @select-sub="selectSub"
      @toggle-pin-l1="togglePinL1" @toggle-pin-l2="togglePinL2" />
    <n-modal v-model:show="showLogoutModal" preset="dialog" :title="t('logoutConfirmTitle')">
      <p>{{ t('logoutConfirmContent') }}</p>
      <template #action>
        <n-button :loading="loading" @click="handleLogout" size="small" tertiary type="warning">
          {{ t('confirm') }}
        </n-button>
      </template>
    </n-modal>
  </div>
</template>

<style scoped>
.n-pagination {
  margin-top: 10px;
  margin-bottom: 10px;
}
</style>
<style scoped>
/* 导航改抽屉体系后，Naive 自带两级页签条整体隐藏：
   一级由顶部收藏排 +「全部」抽屉驱动 adminTab，二级由各组收藏排 + 同一抽屉驱动 subTabs；
   原页签条多行堆叠与二级下划线错位问题随页签条退役一并消解 */
.admin-root :deep(.admin-l1-tabs > .n-tabs-nav),
.admin-root :deep(.admin-l2-tabs > .n-tabs-nav) {
    display: none;
}
</style>
