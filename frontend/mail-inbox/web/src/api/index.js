import { useGlobalState } from '../store'
import { h } from 'vue'
import axios from 'axios'

import i18n from '../i18n'
import { getFingerprint } from '../utils/fingerprint'
import { safeBearerHeader, safeHeaderValue } from '../utils/headers'
import { sanitizeHtml } from '../utils/sanitize-html'
import { APP_CONFIG } from '../config'
import { createUserAccessTokenInterceptor } from './user-access-token-interceptor'
import { ErrorCode } from './error-codes'

const API_BASE = APP_CONFIG.API_BASE || "";
const {
    loading, auth, jwt, settings, openSettings,
    userOpenSettings, userSettings, announcement,
    showAuth, adminAuth, showAdminAuth, userJwt, showUserSystem
} = useGlobalState();

/* 设置快照缓存：设置类数据基本不变，刷新时先用本地快照立即渲染、后台拉新覆盖，
   不再每次刷新空白等接口。快照只存渲染所需字段，不含任何令牌。 */
const readSettingsCache = (key) => {
    try { return JSON.parse(localStorage.getItem(key)) || null; } catch { return null; }
};
const writeSettingsCache = (key, value) => {
    try { localStorage.setItem(key, JSON.stringify(value)); } catch { /* 缓存失败不影响功能 */ }
};
let announcementChecked = false;

const instance = axios.create({
    baseURL: API_BASE,
    timeout: 30000,
    validateStatus: (status) => status >= 200 && status <= 500
});

const responseInterceptors = [createUserAccessTokenInterceptor(instance)];

const interceptResponse = async (path, response) => {
    for (const { matches, handle } of responseInterceptors) {
        if (matches(path, response)) return await handle(response);
    }
    return response;
};

const apiFetch = async (path, options = {}) => {
    const showLoading = options.showLoading !== false;
    if (showLoading) loading.value = true;
    try {
        // Get browser fingerprint for request tracking
        const fingerprint = await getFingerprint();

        // Skip auth headers whose value is empty / "undefined" / contains
        // control chars (otherwise axios throws "Invalid character in header
        // content" before the request is sent — see issue #1000).
        const headers = {
            'x-lang': i18n.global.locale.value,
            'x-fingerprint': fingerprint,
            'Content-Type': 'application/json',
        };
        const userTokenHeader = safeHeaderValue(options.userJwt || userJwt.value);
        if (userTokenHeader) headers['x-user-token'] = userTokenHeader;
        const userAccessHeader = safeHeaderValue(userSettings.value.access_token);
        if (userAccessHeader) headers['x-user-access-token'] = userAccessHeader;
        const customAuthHeader = safeHeaderValue(auth.value);
        if (customAuthHeader) headers['x-custom-auth'] = customAuthHeader;
        const adminAuthHeader = safeHeaderValue(adminAuth.value);
        if (adminAuthHeader) headers['x-admin-auth'] = adminAuthHeader;
        const authorizationHeader = safeBearerHeader(jwt.value);
        if (authorizationHeader) headers['Authorization'] = authorizationHeader;

        const initialResponse = await instance.request(path, {
            method: options.method || 'GET',
            data: options.body || null,
            headers,
        });
        const response = await interceptResponse(path, initialResponse);
        if (ErrorCode.isAdminAuthError(response)) {
            showAdminAuth.value = true;
        }
        if (ErrorCode.isSiteAuthError(response)) {
            showAuth.value = true;
        }
        if (response.status >= 300) {
            throw Object.assign(new Error(response.data?.message || response.data), { status: response.status });
        }
        const data = response.data;
        return data;
    } catch (error) {
        if (error.response) {
            throw new Error(error.response.data?.message || error.response.data || error.message);
        }
        throw error;
    } finally {
        if (showLoading) loading.value = false;
    }
}

const getOpenSettings = async (message, notification) => {
    try {
        const cachedOpenSettings = readSettingsCache('openSettingsCache');
        if (cachedOpenSettings && !openSettings.value.fetched) {
            Object.assign(openSettings.value, cachedOpenSettings);
            openSettings.value.fetched = true;
        }
        const res = await api.fetch("/open_api/settings");
        const domains = Array.isArray(res["domains"]) ? res["domains"] : [];
        const domainLabels = res["domainLabels"] || [];
        if (domains.length < 1) {
            message.error("No domains found, please check your worker settings");
        }
        Object.assign(openSettings.value, {
            ...res,
            title: res["title"] || "",
            prefix: res["prefix"] || "",
            minAddressLen: res["minAddressLen"] || 1,
            maxAddressLen: res["maxAddressLen"] || 30,
            needAuth: res["needAuth"] || false,
            defaultDomains: res["defaultDomains"] || [],
            randomSubdomainDomains: res["randomSubdomainDomains"] || [],
            domains: domains.map((domain, index) => {
                return {
                    label: domainLabels.length > index ? domainLabels[index] : domain,
                    value: domain
                }
            }),
            adminContact: res["adminContact"] || "",
            disableUserSystem: res["disableUserSystem"] === true,
            enableUserCreateEmail: res["enableUserCreateEmail"] || false,
            disableAnonymousUserCreateEmail: res["disableAnonymousUserCreateEmail"] || false,
            disableCustomAddressName: res["disableCustomAddressName"] || false,
            enableUserDeleteEmail: res["enableUserDeleteEmail"] || false,
            enableMailReadStatus: res["enableMailReadStatus"] === true,
            enableAutoReply: res["enableAutoReply"] || false,
            enableIndexAbout: res["enableIndexAbout"] || false,
            copyright: res["copyright"] || openSettings.value.copyright,
            cfTurnstileSiteKey: res["cfTurnstileSiteKey"] || "",
            enableWebhook: res["enableWebhook"] || false,
            isS3Enabled: res["isS3Enabled"] || false,
            showGithubForUser: res["showGithubForUser"] ?? openSettings.value.showGithubForUser,
            enableAddressPassword: res["enableAddressPassword"] || false,
            addressPasswordLoginOnly: res["addressPasswordLoginOnly"] === true,
            enableAgentEmailInfo: res["enableAgentEmailInfo"] || false,
            enableRedeemCode: res["enableRedeemCode"] || false,
            redeemCodeUrl: res["redeemCodeUrl"] || "",
            smtpImapProxyConfig: res["smtpImapProxyConfig"] || openSettings.value.smtpImapProxyConfig,
            statusUrl: res["statusUrl"] || "",
            enableGlobalTurnstileCheck: res["enableGlobalTurnstileCheck"] || false,
        });
        writeSettingsCache('openSettingsCache', openSettings.value);
        if (openSettings.value.needAuth) {
            showAuth.value = true;
        }
        if (openSettings.value.announcement
            && !announcementChecked
            && (openSettings.value.announcement != announcement.value
                || openSettings.value.alwaysShowAnnouncement)
        ) {
            announcementChecked = true;
            announcement.value = openSettings.value.announcement;
            notification.info({
                content: () => {
                    return h("div", {
                        innerHTML: sanitizeHtml(announcement.value)
                    });
                }
            });
        }
    } catch (error) {
        message.error(error.message || "error");
    } finally {
        openSettings.value.fetched = true;
    }
}

const getSettings = async () => {
    try {
        if (typeof jwt.value != 'string' || jwt.value.trim() === '' || jwt.value === 'undefined') {
            return "";
        }
        const requestJwt = jwt.value;
        const res = await apiFetch("/api/settings");;
        if (res.new_address_token && jwt.value === requestJwt) {
            jwt.value = res.new_address_token;
        }
        settings.value = {
            address: res["address"],
            auto_reply: res["auto_reply"],
            send_balance: res["send_balance"],
        };
    } finally {
        settings.value.fetched = true;
    }
}


const getUserOpenSettings = async (message) => {
    try {
        if (!userOpenSettings.value.fetched) {
            const cachedUserOpenSettings = readSettingsCache('userOpenSettingsCache');
            if (cachedUserOpenSettings) {
                Object.assign(userOpenSettings.value, cachedUserOpenSettings);
                userOpenSettings.value.fetched = true;
            }
        }
        const res = await api.fetch(`/user_api/open_settings`);
        Object.assign(userOpenSettings.value, res);
        writeSettingsCache('userOpenSettingsCache', {
            enable: userOpenSettings.value.enable,
            enableMailVerify: userOpenSettings.value.enableMailVerify,
            oauth2ClientIDs: userOpenSettings.value.oauth2ClientIDs,
        });
    } catch (error) {
        message.error(error.message || "fetch settings failed");
    } finally {
        userOpenSettings.value.fetched = true;
    }
}

const getUserSettings = async (message) => {
    try {
        if (userJwt.value && !userSettings.value.user_id) {
            const cachedUserSettings = readSettingsCache('userSettingsCache');
            if (cachedUserSettings) {
                Object.assign(userSettings.value, cachedUserSettings);
                userSettings.value.fetched = true;
            }
        }
        if (!showUserSystem.value || !userJwt.value) return;
        const res = await api.fetch("/user_api/settings")
        Object.assign(userSettings.value, res)
        userSettings.value.fetchFailed = false;
        writeSettingsCache('userSettingsCache', {
            user_email: userSettings.value.user_email,
            user_id: userSettings.value.user_id,
            is_admin: userSettings.value.is_admin,
            user_role: userSettings.value.user_role,
        });
        // auto refresh user jwt
        if (userSettings.value.new_user_token) {
            try {
                await api.fetch("/user_api/settings", {
                    userJwt: userSettings.value.new_user_token,
                })
                userJwt.value = userSettings.value.new_user_token;
                console.log("User JWT updated successfully");
            }
            catch (error) {
                console.error("Failed to update user JWT", error);
            }
        }
    } catch (error) {
        if (error.status === 401) {
            userJwt.value = "";
            try { localStorage.removeItem('userSettingsCache'); } catch { /* 缓存清理失败不影响功能 */ }
            Object.assign(userSettings.value, { user_email: '', user_id: 0, is_admin: false, user_role: null, access_token: null, new_user_token: null, fetchFailed: false });
        } else {
            userSettings.value.fetchFailed = true;
            message?.error(error.message || "error");
        }
    } finally {
        userSettings.value.fetched = true;
    }
}

const adminShowAddressCredential = async (id) => {
    try {
        const { jwt: addressCredential } = await apiFetch(`/admin/show_password/${id}`);
        return addressCredential;
    } catch (error) {
        throw error;
    }
}

const adminDeleteAddress = async (id) => {
    try {
        await apiFetch(`/admin/delete_address/${id}`, {
            method: 'DELETE'
        });
    } catch (error) {
        throw error;
    }
}

const bindUserAddress = async () => {
    if (!userJwt.value) return;
    try {
        await apiFetch(`/user_api/bind_address`, {
            method: 'POST',
        });
    } catch (error) {
        throw error;
    }
}

export const api = {
    fetch: apiFetch,
    getSettings,
    getOpenSettings,
    getUserOpenSettings,
    getUserSettings,
    adminShowAddressCredential,
    adminDeleteAddress,
    bindUserAddress,
}
