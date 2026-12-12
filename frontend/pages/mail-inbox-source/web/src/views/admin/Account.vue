<script setup>
import { ref, h, onMounted, watch, computed } from 'vue';
import { NBadge, useMessage } from 'naive-ui'
import { useScopedI18n } from '@/i18n/app'

import { useGlobalState } from '../../store'
import { api } from '../../api'
import { hashPassword, utcToLocalDate } from '../../utils'
import { useIsMobile } from '../../utils/composables'
import { NButton, NMenu } from 'naive-ui';
import { MenuFilled } from '@vicons/material'
import AddressCredentialModal from '../../components/AddressCredentialModal.vue'

const {
    loading, adminTab, openSettings,
    adminMailTabAddress, adminSendBoxTabAddress,
    useUTCDate
} = useGlobalState()
const message = useMessage()
const isMobile = useIsMobile()

const { t } = useScopedI18n('views.admin.Account')

const showEmailCredential = ref(false)
const curEmailCredential = ref("")
const curEmailAddress = ref("")
const curDeleteAddressId = ref(0);
const curClearInboxAddressId = ref(0);
const curClearSentItemsAddressId = ref(0);
const showResetPassword = ref(false);
const curResetPasswordAddressId = ref(0);
const newPassword = ref('');

// Multi-action mode state
const checkedRowKeys = ref([]);
const showMultiActionModal = ref(false);
const multiActionProgress = ref({ percentage: 0, tip: '0/0' });
const multiActionTitle = ref('');

const selectedCount = computed(() => checkedRowKeys.value.length);
const showMultiActionBar = computed(() => checkedRowKeys.value.length > 0);

const addressQuery = ref("")
const sortBy = ref("")
const sortOrder = ref("")

const data = ref([])
const count = ref(0)
const page = ref(1)
const pageSize = ref(20)
const showDeleteAccount = ref(false)
const showClearInbox = ref(false)
const showClearSentItems = ref(false)

const showCredential = async (row) => {
    try {
        curEmailAddress.value = row.name
        curEmailCredential.value = await api.adminShowAddressCredential(row.id)
        showEmailCredential.value = true
    } catch (error) {
        message.error(error.message || "error");
        showEmailCredential.value = false
        curEmailCredential.value = ""
        curEmailAddress.value = ""
    }
}

const deleteEmail = async () => {
    try {
        await api.adminDeleteAddress(curDeleteAddressId.value)
        message.success(t("success"));
        await fetchData()
    } catch (error) {
        message.error(error.message || "error");
    } finally {
        showDeleteAccount.value = false
    }
}

const clearInbox = async () => {
    try {
        await api.fetch(`/admin/clear_inbox/${curClearInboxAddressId.value}`, {
            method: 'DELETE'
        });
        message.success(t("success"));
        await fetchData()
    } catch (error) {
        message.error(error.message || "error");
    } finally {
        showClearInbox.value = false
    }
}

const clearSentItems = async () => {
    try {
        await api.fetch(`/admin/clear_sent_items/${curClearSentItemsAddressId.value}`, {
            method: 'DELETE'
        });
        message.success(t("success"));
        await fetchData()
    } catch (error) {
        message.error(error.message || "error");
    } finally {
        showClearSentItems.value = false
    }
}

const resetPassword = async () => {
    const normalizedPassword = newPassword.value.trim()
    if (!normalizedPassword) {
        message.error(t("newPassword"));
        return;
    }
    try {
        await api.fetch(`/admin/address/${curResetPasswordAddressId.value}/reset_password`, {
            method: 'POST',
            body: JSON.stringify({
                password: await hashPassword(normalizedPassword)
            })
        });
        message.success(t("passwordResetSuccess"));
        newPassword.value = '';
        showResetPassword.value = false;
    } catch (error) {
        message.error(error.message || "error");
    }
}

// Multi-action mode functions
const multiActionSelectAll = () => {
    checkedRowKeys.value = data.value.map(item => item.id);
}

const multiActionUnselectAll = () => {
    checkedRowKeys.value = [];
}

// 通用批量操作函数
const executeBatchOperation = async ({
    shouldSkip = () => false,
    apiCall,
    title,
    operationName = 'operation'
}) => {
    try {
        loading.value = true;
        const selectedAddresses = data.value.filter((item) =>
            checkedRowKeys.value.includes(item.id)
        );

        if (selectedAddresses.length === 0) {
            message.error(t('pleaseSelectAddress'));
            return;
        }

        const failedIds = [];
        const totalCount = selectedAddresses.length;

        multiActionProgress.value = {
            percentage: 0,
            tip: `0/${totalCount}`
        };
        multiActionTitle.value = title;
        showMultiActionModal.value = true;

        for (const [index, address] of selectedAddresses.entries()) {
            try {
                if (!shouldSkip(address)) {
                    await apiCall(address.id);
                }
            } catch (error) {
                console.error(`${operationName} failed for address ${address.id}:`, error);
                failedIds.push(address.id);
            }
            multiActionProgress.value = {
                percentage: Math.floor((index + 1) / totalCount * 100),
                tip: `${index + 1}/${totalCount}`
            };
        }

        await fetchData();
        checkedRowKeys.value = failedIds;
        message.success(t("success"));
    } catch (error) {
        message.error(error.message || "error");
    } finally {
        loading.value = false;
    }
}

const multiActionDeleteAccounts = async () => {
    await executeBatchOperation({
        apiCall: (id) => api.adminDeleteAddress(id),
        title: t('multiDelete') + ' ' + t('success'),
        operationName: 'Delete'
    });
}

const multiActionClearInbox = async () => {
    await executeBatchOperation({
        shouldSkip: (address) => address.mail_count <= 0,
        apiCall: (id) => api.fetch(`/admin/clear_inbox/${id}`, {
            method: 'DELETE'
        }),
        title: t('multiClearInbox') + ' ' + t('success'),
        operationName: 'ClearInbox'
    });
}

const multiActionClearSentItems = async () => {
    await executeBatchOperation({
        shouldSkip: (address) => address.send_count <= 0,
        apiCall: (id) => api.fetch(`/admin/clear_sent_items/${id}`, {
            method: 'DELETE'
        }),
        title: t('multiClearSentItems') + ' ' + t('success'),
        operationName: 'ClearSentItems'
    });
}

const fetchData = async () => {
    try {
        addressQuery.value = addressQuery.value.trim()
        const { results, count: addressCount } = await api.fetch(
            `/admin/address`
            + `?limit=${pageSize.value}`
            + `&offset=${(page.value - 1) * pageSize.value}`
            + (addressQuery.value ? `&query=${addressQuery.value}` : "")
            + (sortBy.value ? `&sort_by=${sortBy.value}` : "")
            + (sortOrder.value ? `&sort_order=${sortOrder.value}` : "")
        );
        data.value = results;
        if (page.value === 1 || addressCount > 0) {
            count.value = addressCount ?? 0;
        }
    } catch (error) {
        console.error(error);
        message.error(error.message || "error");
    }
}

const searchData = () => {
    if (page.value === 1) {
        fetchData();
    } else {
        page.value = 1;
    }
}

const handleSorterChange = (sorter) => {
    sortBy.value = sorter.columnKey || "";
    sortOrder.value = sorter.order || "";
    if (page.value === 1) {
        fetchData();
    } else {
        page.value = 1;
    }
}

// Shared by the desktop table and the mobile card list
const viewMailsOf = (row) => {
    if (row.mail_count > 0) {
        adminMailTabAddress.value = row.name;
        adminTab.value = "mails";
    }
}

const viewSendBoxOf = (row) => {
    if (row.send_count > 0) {
        adminSendBoxTabAddress.value = row.name;
        adminTab.value = "sendBox";
    }
}

const sourceMetaIsIp = (val) => {
    if (!val) return false;
    const ipv4Regex = /^\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}$/;
    const ipv6Regex = /^[0-9a-fA-F:]+$/;
    return ipv4Regex.test(val) || (val.includes(':') && ipv6Regex.test(val) && !val.startsWith('tg:'));
}

// Single source of truth for per-row actions: the desktop table menu and the
// mobile card dropdown are both built from this list so they cannot drift.
const rowActions = (row) => [
    {
        key: 'credential',
        label: t('showCredential'),
        show: true,
        run: () => showCredential(row)
    },
    {
        key: 'viewMails',
        label: t('viewMails'),
        show: row.mail_count > 0,
        run: () => viewMailsOf(row)
    },
    {
        key: 'viewSendBox',
        label: t('viewSendBox'),
        show: row.send_count > 0,
        run: () => viewSendBoxOf(row)
    },
    {
        key: 'clearInbox',
        label: t('clearInbox'),
        show: row.mail_count > 0,
        run: () => {
            curClearInboxAddressId.value = row.id;
            showClearInbox.value = true;
        }
    },
    {
        key: 'clearSentItems',
        label: t('clearSentItems'),
        show: row.send_count > 0,
        run: () => {
            curClearSentItemsAddressId.value = row.id;
            showClearSentItems.value = true;
        }
    },
    {
        key: 'resetPassword',
        label: t('resetPassword'),
        show: openSettings.value?.enableAddressPassword,
        run: () => {
            curResetPasswordAddressId.value = row.id;
            showResetPassword.value = true;
        }
    },
    {
        key: 'delete',
        label: t('delete'),
        show: true,
        run: () => {
            curDeleteAddressId.value = row.id;
            showDeleteAccount.value = true;
        }
    }
]

const rowActionOptions = (row) => rowActions(row).map(a => ({
    key: a.key,
    label: a.label,
    show: a.show
}))

const runRowAction = (key, row) => {
    rowActions(row).find(a => a.key === key)?.run()
}

const toggleRowChecked = (id, checked) => {
    checkedRowKeys.value = checked
        ? [...checkedRowKeys.value, id]
        : checkedRowKeys.value.filter(k => k !== id)
}

// Mobile sort select: feeds the same remote-sort state as the desktop table
const sortValue = computed(() => sortBy.value ? `${sortBy.value}:${sortOrder.value}` : '')
const sortOptions = computed(() => [
    { label: t('sortDefault'), value: '' },
    { label: `${t('updated_at')} ↓`, value: 'updated_at:descend' },
    { label: `${t('updated_at')} ↑`, value: 'updated_at:ascend' },
    { label: `${t('created_at')} ↓`, value: 'created_at:descend' },
    { label: `${t('created_at')} ↑`, value: 'created_at:ascend' },
    { label: `${t('mail_count')} ↓`, value: 'mail_count:descend' },
    { label: `${t('mail_count')} ↑`, value: 'mail_count:ascend' },
    { label: `${t('send_count')} ↓`, value: 'send_count:descend' },
    { label: `${t('send_count')} ↑`, value: 'send_count:ascend' },
    { label: 'ID ↓', value: 'id:descend' },
    { label: 'ID ↑', value: 'id:ascend' },
    { label: `${t('emailAddress')} A-Z`, value: 'name:ascend' },
    { label: `${t('emailAddress')} Z-A`, value: 'name:descend' }
])
const handleMobileSort = (value) => {
    const [by, order] = value ? value.split(':') : ['', '']
    handleSorterChange({ columnKey: by, order: order || false })
}

const columns = computed(() => [
    {
        type: 'selection'
    },
    {
        title: "ID",
        key: "id",
        sorter: true,
        sortOrder: sortBy.value === 'id' ? sortOrder.value : false
    },
    {
        title: t('emailAddress'),
        key: "name",
        sorter: true,
        sortOrder: sortBy.value === 'name' ? sortOrder.value : false
    },
    {
        title: t('created_at'),
        key: "created_at",
        sorter: true,
        sortOrder: sortBy.value === 'created_at' ? sortOrder.value : false,
        render(row) {
            return utcToLocalDate(row.created_at, useUTCDate.value);
        }
    },
    {
        title: t('updated_at'),
        key: "updated_at",
        sorter: true,
        sortOrder: sortBy.value === 'updated_at' ? sortOrder.value : false,
        render(row) {
            return utcToLocalDate(row.updated_at, useUTCDate.value);
        }
    },
    {
        title: t('source_meta'),
        key: "source_meta",
        sorter: true,
        sortOrder: sortBy.value === 'source_meta' ? sortOrder.value : false,
        render(row) {
            const val = row.source_meta;
            if (!val) return '';
            if (sourceMetaIsIp(val)) {
                return h('a', {
                    href: `https://ip.im/${val}`,
                    target: '_blank',
                    rel: 'noopener noreferrer'
                }, val);
            }
            return val;
        }
    },
    {
        title: t('mail_count'),
        key: "mail_count",
        sorter: true,
        sortOrder: sortBy.value === 'mail_count' ? sortOrder.value : false,
        render(row) {
            return h(NButton,
                {
                    text: true,
                    onClick: () => viewMailsOf(row)
                },
                {
                    icon: () => h(NBadge, {
                        value: row.mail_count,
                        'show-zero': true,
                        max: 99,
                        type: "success"
                    }),
                    default: () => row.mail_count > 0 ? t('viewMails') : ""
                }
            )
        }
    },
    {
        title: t('send_count'),
        key: "send_count",
        sorter: true,
        sortOrder: sortBy.value === 'send_count' ? sortOrder.value : false,
        render(row) {
            return h(NButton,
                {
                    text: true,
                    onClick: () => viewSendBoxOf(row)
                },
                {
                    icon: () => h(NBadge, {
                        value: row.send_count,
                        'show-zero': true,
                        max: 99,
                        type: "success"
                    }),
                    default: () => row.send_count > 0 ? t('viewSendBox') : ""
                }
            )
        }
    },
    {
        title: t('actions'),
        key: 'actions',
        render(row) {
            return h('div', [
                h(NMenu, {
                    mode: "horizontal",
                    options: [
                        {
                            label: t('actions'),
                            icon: () => h(MenuFilled),
                            key: "action",
                            children: rowActions(row).map(a => ({
                                label: () => h(NButton,
                                    {
                                        text: true,
                                        onClick: a.run
                                    },
                                    { default: () => a.label }
                                ),
                                show: a.show
                            }))
                        }
                    ]
                })
            ])
        }
    }
])

watch([page, pageSize], async () => {
    await fetchData()
})

onMounted(async () => {
    await fetchData()
})
</script>

<template>
    <div style="margin-top: 10px;">
        <AddressCredentialModal v-model:show="showEmailCredential" :address="curEmailAddress"
            :jwt="curEmailCredential" />
        <n-modal v-model:show="showDeleteAccount" preset="dialog" :title="t('deleteMailbox')">
            <p>{{ t('deleteTip') }}</p>
            <template #action>
                <n-button :loading="loading" @click="deleteEmail" size="small" tertiary type="error">
                    {{ t('deleteMailbox') }}
                </n-button>
            </template>
        </n-modal>
        <n-modal v-model:show="showClearInbox" preset="dialog" :title="t('clearInbox')">
            <p>{{ t('clearInboxTip') }}</p>
            <template #action>
                <n-button :loading="loading" @click="clearInbox" size="small" tertiary type="error">
                    {{ t('clearInbox') }}
                </n-button>
            </template>
        </n-modal>
        <n-modal v-model:show="showClearSentItems" preset="dialog" :title="t('clearSentItems')">
            <p>{{ t('clearSentItemsTip') }}</p>
            <template #action>
                <n-button :loading="loading" @click="clearSentItems" size="small" tertiary type="error">
                    {{ t('clearSentItems') }}
                </n-button>
            </template>
        </n-modal>

        <n-modal v-model:show="showResetPassword" preset="dialog" :title="t('resetPassword')">
            <n-form-item :label="t('newPassword')">
                <n-input v-kb="'pw/go/new-password'" v-model:value="newPassword" type="password" placeholder="" show-password-on="click"
                    @keydown.enter="!$event.isComposing && resetPassword()" />
            </n-form-item>
            <template #action>
                <n-button :loading="loading" @click="resetPassword" size="small" tertiary type="info">
                    {{ t('resetPassword') }}
                </n-button>
            </template>
        </n-modal>
        <n-input-group style="margin-bottom: 10px;">
            <n-input v-kb="'search'" v-model:value="addressQuery" clearable :placeholder="t('addressQueryTip')"
                @keydown.enter="searchData" />
            <n-button @click="searchData" type="primary" tertiary>
                {{ t('query') }}
            </n-button>
        </n-input-group>

        <n-space v-if="showMultiActionBar" style="margin-bottom: 10px;">
            <n-button @click="multiActionSelectAll" tertiary>
                {{ t('selectAll') }}
            </n-button>
            <n-button @click="multiActionUnselectAll" tertiary>
                {{ t('unselectAll') }}
            </n-button>
            <n-popconfirm @positive-click="multiActionDeleteAccounts">
                <template #trigger>
                    <n-button tertiary type="error">{{ t('multiDelete') }}</n-button>
                </template>
                {{ t('multiDeleteTip') }}
            </n-popconfirm>
            <n-popconfirm @positive-click="multiActionClearInbox">
                <template #trigger>
                    <n-button tertiary type="warning">{{ t('multiClearInbox') }}</n-button>
                </template>
                {{ t('multiClearInboxTip') }}
            </n-popconfirm>
            <n-popconfirm @positive-click="multiActionClearSentItems">
                <template #trigger>
                    <n-button tertiary type="warning">{{ t('multiClearSentItems') }}</n-button>
                </template>
                {{ t('multiClearSentItemsTip') }}
            </n-popconfirm>
            <n-tag type="info">
                {{ t('selectedItems') }}: {{ selectedCount }}
            </n-tag>
        </n-space>
        <n-pagination v-model:page="page" v-model:page-size="pageSize" :item-count="count"
            :page-sizes="[20, 50, 100]" show-size-picker>
            <template #prefix="{ itemCount }">
                {{ t('itemCount') }}: {{ itemCount }}
            </template>
        </n-pagination>
        <div v-if="!isMobile" style="overflow: auto;">
            <n-data-table v-model:checked-row-keys="checkedRowKeys" :columns="columns" :data="data" :bordered="false"
                :row-key="row => row.id" remote @update:sorter="handleSorterChange" embedded />
        </div>
        <div v-else>
            <n-select :value="sortValue" :options="sortOptions" size="small" style="margin-bottom: 10px;"
                @update:value="handleMobileSort" />
            <div v-for="row in data" :key="row.id" class="account-card">
                <div class="account-card-head">
                    <n-checkbox :checked="checkedRowKeys.includes(row.id)"
                        @update:checked="(checked) => toggleRowChecked(row.id, checked)" />
                    <span class="account-card-name">{{ row.name }}</span>
                    <n-dropdown trigger="click" :options="rowActionOptions(row)"
                        @select="(key) => runRowAction(key, row)">
                        <n-button text>
                            <template #icon>
                                <n-icon>
                                    <MenuFilled />
                                </n-icon>
                            </template>
                            {{ t('actions') }}
                        </n-button>
                    </n-dropdown>
                </div>
                <div class="account-card-counts">
                    <span class="account-count-item">
                        <span class="account-count-label">{{ t('mail_count') }}</span>
                        <n-button text @click="viewMailsOf(row)">
                            <template #icon>
                                <n-badge :value="row.mail_count" show-zero :max="99" type="success" />
                            </template>
                            {{ row.mail_count > 0 ? t('viewMails') : '' }}
                        </n-button>
                    </span>
                    <span class="account-count-item">
                        <span class="account-count-label">{{ t('send_count') }}</span>
                        <n-button text @click="viewSendBoxOf(row)">
                            <template #icon>
                                <n-badge :value="row.send_count" show-zero :max="99" type="success" />
                            </template>
                            {{ row.send_count > 0 ? t('viewSendBox') : '' }}
                        </n-button>
                    </span>
                </div>
                <div class="account-card-meta">
                    <span>ID: {{ row.id }}</span>
                    <span>{{ t('created_at') }}: {{ utcToLocalDate(row.created_at, useUTCDate) }}</span>
                    <span>{{ t('updated_at') }}: {{ utcToLocalDate(row.updated_at, useUTCDate) }}</span>
                    <span v-if="row.source_meta">{{ t('source_meta') }}:
                        <a v-if="sourceMetaIsIp(row.source_meta)" :href="`https://ip.im/${row.source_meta}`"
                            target="_blank" rel="noopener noreferrer">{{ row.source_meta }}</a>
                        <template v-else>{{ row.source_meta }}</template>
                    </span>
                </div>
            </div>
            <n-empty v-if="data.length === 0" />
        </div>

        <!-- Multi-action progress modal -->
        <n-modal v-model:show="showMultiActionModal" preset="dialog" :title="multiActionTitle" negative-text="OK">
            <n-space justify="center">
                <n-progress type="circle" status="info" :percentage="multiActionProgress.percentage">
                    <span style="text-align: center">
                        {{ multiActionProgress.tip }}
                    </span>
                </n-progress>
            </n-space>
        </n-modal>

    </div>
</template>

<style scoped>
.n-pagination {
    margin-top: 10px;
    margin-bottom: 10px;
}

.n-data-table {
    min-width: 1000px;
}

.account-card {
    background: var(--card-bg);
    border: var(--bd);
    border-radius: 12px;
    box-shadow: var(--card-shadow);
    padding: 10px 12px;
    margin-bottom: 10px;
}

.account-card-head {
    display: flex;
    align-items: center;
    gap: 8px;
}

.account-card-name {
    flex: 1;
    min-width: 0;
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
    overflow-wrap: anywhere;
}

.account-card-counts {
    display: flex;
    flex-wrap: wrap;
    gap: 6px 20px;
    margin-top: 8px;
}

.account-count-item {
    display: inline-flex;
    align-items: center;
    gap: 6px;
}

.account-count-label {
    font-size: 13px;
    color: var(--text-secondary);
}

.account-card-meta {
    display: flex;
    flex-direction: column;
    gap: 2px;
    margin-top: 8px;
    font-size: 12.5px;
    color: var(--text-secondary);
    overflow-wrap: anywhere;
}
</style>
