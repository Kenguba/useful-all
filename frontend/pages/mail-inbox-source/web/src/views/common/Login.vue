<script setup>
import { ref, onMounted, computed, watch, nextTick } from 'vue'
import { useScopedI18n } from '@/i18n/app'
import { useRouter } from 'vue-router'
import { NewLabelOutlined, EmailOutlined, RedeemOutlined } from '@vicons/material'

import Turnstile from '../../components/Turnstile.vue'

import { useGlobalState } from '../../store'
import { api } from '../../api'
import { showNotice } from '../../utils/notify'
import { getRouterPathWithLang, hashPassword, generateRandomAddressName } from '../../utils'

const props = defineProps({
    bindUserAddress: {
        type: Function,
        default: async () => { await api.bindUserAddress(); },
        required: true
    },
    newAddressPath: {
        type: Function,
        default: async (address_name, domain, cf_token, enableRandomSubdomain) => {
            return await api.fetch("/api/new_address", {
                method: "POST",
                body: JSON.stringify({
                    name: address_name,
                    domain: domain,
                    cf_token: cf_token,
                    enableRandomSubdomain: enableRandomSubdomain,
                }),
            });
        },
        required: true
    },
})

const message = useMessage()
const notification = useNotification()
const router = useRouter()

const {
    jwt, openSettings,
    showAddressCredential, userSettings, addressPassword
} = useGlobalState()

const loginLoading = ref(false)
const createLoading = ref(false)

const tabValue = ref('signin')
const credential = ref('')
const emailName = ref("")
const emailDomain = ref("")
const cfToken = ref("")
const subdomainMode = ref("normal")
const customSubdomain = ref("")
const loginCfToken = ref("")
const loginTurnstileRef = ref(null)
const loginMethod = ref('credential') // 'credential' or 'password'
const loginAddress = ref('')
const loginPassword = ref('')

// 根据 openSettings 初始化登录方式
const initLoginMethod = () => {
    if (openSettings.value?.enableAddressPassword) {
        loginMethod.value = 'password';
    } else {
        loginMethod.value = 'credential';
    }
}

const login = async () => {
    if (loginMethod.value === 'password') {
        // Password login
        if (!loginAddress.value || !loginPassword.value) {
            message.error(t('emailPasswordRequired'));
            return;
        }
        loginLoading.value = true;
        try {
            const res = await api.fetch('/api/address_login', {
                method: 'POST',
                body: JSON.stringify({
                    email: loginAddress.value,
                    password: await hashPassword(loginPassword.value),
                    cf_token: loginCfToken.value
                })
            });
            jwt.value = res.jwt;
            await api.getSettings();
            try {
                await props.bindUserAddress();
            } catch (error) {
                message.error(`${t('bindUserAddressError')}: ${error.message}`);
            }
            await router.push(getRouterPathWithLang("/", locale.value));
        } catch (error) {
            message.error(error.message || "error");
            loginTurnstileRef.value?.refresh?.();
            loginLoading.value = false;
        }
        return;
    }
    if (!credential.value) {
        message.error(t('credentialInput'));
        return;
    }
    loginLoading.value = true;
    try {
        await api.fetch('/open_api/credential_login', {
            method: 'POST',
            body: JSON.stringify({
                credential: credential.value,
                cf_token: loginCfToken.value
            })
        });
        jwt.value = credential.value;
        await api.getSettings();
        try {
            await props.bindUserAddress();
        } catch (error) {
            message.error(`${t('bindUserAddressError')}: ${error.message}`);
        }
        await router.push(getRouterPathWithLang("/", locale.value));
    } catch (error) {
        message.error(error.message || "error");
        loginTurnstileRef.value?.refresh?.();
        loginLoading.value = false;
    }
}

const { locale, t } = useScopedI18n('views.common.Login')

const loginAndBindTag = computed(() => {
    if (userSettings.value.user_email) {
        return t('loginAndBind')
    }
    return t('login')
})
const loginTabTag = computed(() => {
    if (userSettings.value.user_email) {
        return t('loginAndBind')
    }
    return t('loginTab')
})

const addressRegex = computed(() => {
    try {
        if (openSettings.value.addressRegex) {
            return new RegExp(openSettings.value.addressRegex, 'g');
        }
    } catch (error) {
        console.error(error);
        message.error(`Invalid addressRegex: ${openSettings.value.addressRegex}`);
    }
    return /[^a-z0-9]/g;
});

/* 规则提示：默认规则用大白话（原写法把正则源码直接拼在「只允许」后面，含义正好反了）；
   管理员自定义了 addressRegex 时仍展示其源码 */
const nameRuleTip = computed(() => {
    if (addressRegex.value.source === '[^a-z0-9]') {
        return t('getNewEmailTipPlain');
    }
    return t('getNewEmailTip1') + addressRegex.value.source;
});

const generateNameLoading = ref(false);
const generateName = async () => {
    try {
        generateNameLoading.value = true;
        emailName.value = generateRandomAddressName()
            .toLowerCase()
            .replace(/\s+/g, '.')
            .replace(/\.{2,}/g, '.')
            .replace(addressRegex.value, '');
        // support maxAddressLen
        if (emailName.value.length > openSettings.value.maxAddressLen) {
            emailName.value = emailName.value.slice(0, openSettings.value.maxAddressLen);
        }
    } catch (error) {
        message.error(error.message || "error");
    } finally {
        generateNameLoading.value = false;
    }
};

/* 建箱名前端校验：与后端规则同口径（默认只允许小写字母和数字 + 长度下限），
   不合法就行内提示真实原因，不发请求；留空合法（后端随机生成） */
const nameError = ref('')
const validateName = () => {
    if (openSettings.value.disableCustomAddressName) {
        nameError.value = '';
        return true;
    }
    const name = emailName.value;
    if (!name) {
        nameError.value = '';
        return true;
    }
    if (new RegExp(addressRegex.value.source).test(name)) {
        nameError.value = t('nameInvalidChars');
        return false;
    }
    const minLen = openSettings.value.minAddressLen || 1;
    if (name.length < minLen) {
        nameError.value = t('nameTooShort', { min: minLen });
        return false;
    }
    nameError.value = '';
    return true;
};

watch(emailName, () => {
    if (nameError.value) validateName();
});

const newEmail = async () => {
    if (!validateName()) return;
    createLoading.value = true;
    try {
        // If custom names are disabled, send empty name to trigger backend auto-generation
        const nameToSend = openSettings.value.disableCustomAddressName ? "" : emailName.value;
        const domainToSend = subdomainMode.value === "custom"
            ? `${customSubdomain.value.trim()}.${emailDomain.value}`
            : emailDomain.value;
        const res = await props.newAddressPath(
            nameToSend,
            domainToSend,
            cfToken.value,
            subdomainMode.value === "random"
        );
        jwt.value = res["jwt"];
        addressPassword.value = res["password"] || '';
        await api.getSettings();
        await router.push(getRouterPathWithLang("/", locale.value));
        showAddressCredential.value = true;
        try {
            await props.bindUserAddress();
        } catch (error) {
            message.error(`${t('bindUserAddressError')}: ${error.message}`);
        }
    } catch (error) {
        message.error(error.message || "error");
        createLoading.value = false;
    }
};

const openRedeemPage = async () => {
    await router.push(getRouterPathWithLang('/redeem', locale.value));
};

const addressPrefix = computed(() => {
    // if user has role, return role prefix
    if (userSettings.value?.user_role) {
        return userSettings.value.user_role.prefix || "";
    }
    // if user has no role, return default prefix
    return openSettings.value.prefix;
});

const canUseRandomSubdomain = computed(() => {
    if (!emailDomain.value) {
        return false;
    }
    return (openSettings.value.randomSubdomainDomains || []).includes(emailDomain.value);
});

watch(canUseRandomSubdomain, (enabled) => {
    if (!enabled) {
        subdomainMode.value = "normal";
    }
});

const domainsOptions = computed(() => {
    // if user has role, return role domains
    if (userSettings.value.user_role) {
        const allDomains = userSettings.value.user_role.domains;
        if (!allDomains) return openSettings.value.domains;
        return openSettings.value.domains.filter((domain) => {
            return allDomains.includes(domain.value);
        });
    }
    // if user has no role, return default domains
    if (!openSettings.value.defaultDomains) {
        return openSettings.value.domains;
    }
    // if user has no role and no default domains, return all domains
    return openSettings.value.domains.filter((domain) => {
        return openSettings.value.defaultDomains.includes(domain.value);
    });
});

const showNewAddressTab = computed(() => {
    if (openSettings.value.disableAnonymousUserCreateEmail
        && !userSettings.value.user_email
    ) {
        return false;
    }
    return openSettings.value.enableUserCreateEmail;
});

onMounted(async () => {
    if (!openSettings.value.domains || openSettings.value.domains.length === 0) {
        await api.getOpenSettings(message, notification);
    }
    emailDomain.value = domainsOptions.value ? domainsOptions.value[0]?.value : "";
    initLoginMethod();
});

/* 已登录用户提示改走右上角通用通知（原卡内横幅已删）：用户态落地时弹一次 */
let bindNoticeShown = false;
watch(() => userSettings.value.user_email, (email) => {
    if (email && !bindNoticeShown) {
        bindNoticeShown = true;
        showNotice(notification, { content: t('bindUserInfo') });
    }
});

/* 域名选择器的无障碍名：NSelect 透传的 aria-label 只落在外层 .n-select 上，
   真正决定 accessible name 的是内部可聚焦的 .n-base-selection-label，
   它按内容拼名时会被后缀 NBaseLoading 写死的 aria-label="loading" 污染成「域名 loading」。
   Naive 没有提供把标签送达该元素的 prop，只能在挂载后直接写到那个元素上。 */
const domainSelectRef = ref(null);
const applyDomainSelectLabel = () => {
    const target = domainSelectRef.value?.$el?.querySelector('.n-base-selection-label');
    if (target) target.setAttribute('aria-label', t('domainSelectLabel'));
};
watch(tabValue, async (v) => {
    if (v === 'register') {
        await nextTick();
        applyDomainSelectLabel();
    }
});
</script>

<template>
    <div>
        <n-tabs v-if="openSettings.fetched" v-model:value="tabValue" size="large" justify-content="space-evenly">
            <n-tab-pane name="signin" :tab="loginTabTag">
                <n-form @submit.prevent>
                    <div v-if="loginMethod === 'password'">
                        <n-form-item-row :label="t('email')" required>
                            <n-input v-kb="'email/next/username'" v-model:value="loginAddress" />
                        </n-form-item-row>
                        <n-form-item-row :label="t('password')" required>
                            <n-input v-kb="'pw/go/current-password'" v-model:value="loginPassword" type="password" show-password-on="click"
                                @keydown.enter="!$event.isComposing && login()" />
                        </n-form-item-row>
                    </div>

                    <div v-else>
                        <n-form-item-row :label="t('credential')" required>
                            <n-input v-kb="'enter'" v-model:value="credential" type="textarea"
                                :placeholder="t('credentialInput')" :autosize="{ minRows: 4 }" />
                        </n-form-item-row>
                    </div>

                    <Turnstile ref="loginTurnstileRef" v-if="openSettings.enableGlobalTurnstileCheck"
                        v-model:value="loginCfToken" />

                    <div class="switch-login-button">
                        <n-button v-if="openSettings?.enableAddressPassword && !openSettings.addressPasswordLoginOnly"
                            @click="loginMethod === 'password' ? loginMethod = 'credential' : loginMethod = 'password'"
                            type="info" quaternary size="tiny">
                            {{ loginMethod === 'password' ? t('credentialLogin') : t('passwordLogin') }}
                        </n-button>
                    </div>

                    <n-button @click="login" :loading="loginLoading" type="primary" block secondary strong>
                        <template #icon>
                            <n-icon :component="EmailOutlined" />
                        </template>
                        {{ loginAndBindTag }}
                    </n-button>
                    <n-button v-if="showNewAddressTab" @click="tabValue = 'register'" block secondary strong>
                        <template #icon>
                            <n-icon :component="NewLabelOutlined" />
                        </template>
                        {{ t('getNewEmail') }}
                    </n-button>
                    <div v-if="openSettings.enableRedeemCode" class="redeem-entry-section">
                        <n-divider />
                        <n-text type="info" class="redeem-entry-tip">{{ t('redeemEntryTip') }}</n-text>
                        <n-button data-testid="redeem-entry" block secondary strong @click="openRedeemPage">
                            <template #icon>
                                <n-icon :component="RedeemOutlined" />
                            </template>
                            {{ t('useRedeemCode') }}
                        </n-button>
                    </div>
                </n-form>
            </n-tab-pane>
            <n-tab-pane v-if="showNewAddressTab" name="register" :tab="t('getNewEmailTab')">
                <n-spin :show="generateNameLoading">
                    <n-form @submit.prevent>
                        <span>
                            <p v-if="!openSettings.disableCustomAddressName">{{ nameRuleTip }}</p>
                            <p v-if="!openSettings.disableCustomAddressName">{{ t("getNewEmailTip2") }}</p>
                            <p>{{ t("getNewEmailTip3") }}</p>
                        </span>
                        <n-button v-if="!openSettings.disableCustomAddressName" @click="generateName"
                            style="margin-bottom: 10px;">
                            {{ t('generateName') }}
                        </n-button>
                        <n-input-group>
                            <n-input-group-label v-if="addressPrefix">
                                {{ addressPrefix }}
                            </n-input-group-label>
                            <n-input v-kb="subdomainMode === 'custom' ? 'next/username' : 'go/username'" @keydown.enter="subdomainMode !== 'custom' && newEmail()" v-if="!openSettings.disableCustomAddressName" v-model:value="emailName" show-count
                                :minlength="openSettings.minAddressLen" :maxlength="openSettings.maxAddressLen"
                                @blur="validateName" />
                            <n-input v-else :value="t('autoGeneratedName')" disabled />
                            <n-input-group-label>@</n-input-group-label>
                            <n-select ref="domainSelectRef" v-model:value="emailDomain" :consistent-menu-width="false"
                                :options="domainsOptions" :aria-label="t('domainSelectLabel')" />
                        </n-input-group>
                        <div v-if="nameError" class="name-error">{{ nameError }}</div>
                        <n-form-item-row v-if="canUseRandomSubdomain">
                            <div style="width: 100%;">
                                <n-radio-group v-model:value="subdomainMode">
                                    <n-space vertical>
                                        <n-radio value="normal">{{ t('normalSubdomain') }}</n-radio>
                                        <n-radio value="random">{{ t('enableRandomSubdomain') }}</n-radio>
                                        <n-radio value="custom">{{ t('enableCustomSubdomain') }}</n-radio>
                                    </n-space>
                                </n-radio-group>
                                <p v-if="subdomainMode === 'random'" style="margin: 8px 0 0; opacity: 0.75;">
                                    {{ t('randomSubdomainTip') }}
                                </p>
                                <n-input-group v-if="subdomainMode === 'custom'" style="margin-top: 8px;">
                                    <n-input v-kb="'go'" @keydown.enter="customSubdomain.trim() && newEmail()" v-model:value="customSubdomain" />
                                    <n-input-group-label>.{{ emailDomain }}</n-input-group-label>
                                </n-input-group>
                            </div>
                        </n-form-item-row>
                        <Turnstile v-model:value="cfToken" />
                        <n-button type="primary" block secondary strong @click="newEmail" :loading="createLoading"
                            :disabled="subdomainMode === 'custom' && !customSubdomain.trim()">
                            <template #icon>
                                <n-icon :component="NewLabelOutlined" />
                            </template>
                            {{ t('getNewEmail') }}
                        </n-button>
                        <div v-if="openSettings.enableRedeemCode" class="redeem-entry-section">
                            <n-divider />
                            <n-text type="info" class="redeem-entry-tip">{{ t('redeemEntryTip') }}</n-text>
                            <n-button data-testid="redeem-entry-register" block secondary strong
                                @click="openRedeemPage">
                                <template #icon>
                                    <n-icon :component="RedeemOutlined" />
                                </template>
                                {{ t('useRedeemCode') }}
                            </n-button>
                        </div>
                    </n-form>
                </n-spin>
            </n-tab-pane>
        </n-tabs>
    </div>
</template>


<style scoped>
.n-form .n-button {
    margin-top: 10px;
}

.redeem-entry-section {
    margin-top: 18px;
}

.redeem-entry-section :deep(.n-divider) {
    margin: 0 0 14px;
}

.redeem-entry-tip {
    display: block;
    font-size: 13px;
    line-height: 1.6;
    text-align: center;
}

.switch-login-button {
    display: flex;
    justify-content: center;
    margin: 10px 0;
}

.name-error {
    color: var(--color-error);
    font-size: var(--fs-xs);
    line-height: 1.5;
    margin-top: 6px;
    text-align: left;
}

.n-form {
    text-align: left;
}
</style>
