package asia.jpedu.mail.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.model.AdminAccountSettingsForm
import asia.jpedu.mail.data.model.AdminIpBlacklistForm
import asia.jpedu.mail.data.model.AdminSettingsSlot
import asia.jpedu.mail.data.model.AdminUserSettingsForm
import asia.jpedu.mail.ui.components.GmailCompactFilterChip
import asia.jpedu.mail.ui.components.JmailSnackbarHost
import asia.jpedu.mail.ui.viewmodel.JmailUiState
import asia.jpedu.mail.ui.viewmodel.validateVerifyMailSender

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminSystemSettingsScreen(
  state: JmailUiState,
  snackbarHostState: SnackbarHostState,
  onBack: () -> Unit,
  onRefreshUser: (Boolean) -> Unit,
  onSaveUser: (AdminUserSettingsForm) -> Unit,
  onRefreshAccount: (Boolean) -> Unit,
  onSaveAccount: (AdminAccountSettingsForm) -> Unit,
  onRefreshIp: (Boolean) -> Unit,
  onSaveIp: (AdminIpBlacklistForm) -> Unit
) {
  var tab by rememberSaveable { mutableIntStateOf(0) }
  val uSlot = state.userSettings
  val aSlot = state.accountSettings
  val ipSlot = state.ipBlacklistSettings
  var uDraft by remember { mutableStateOf(uSlot.form ?: AdminUserSettingsForm()) }
  var uMax by remember { mutableStateOf((uSlot.form ?: AdminUserSettingsForm()).maxAddressCount.toString()) }
  LaunchedEffect(uSlot.revision, uSlot.rawJson) { uSlot.form?.let { uDraft = it; uMax = it.maxAddressCount.toString() } }
  var aDraft by remember { mutableStateOf(aSlot.form ?: AdminAccountSettingsForm()) }
  LaunchedEffect(aSlot.revision, aSlot.rawJson) { aSlot.form?.let { aDraft = it } }
  var ipDraft by remember { mutableStateOf(ipSlot.form ?: AdminIpBlacklistForm()) }
  var ipLimit by remember { mutableStateOf((ipSlot.form ?: AdminIpBlacklistForm()).dailyRequestLimit.toString()) }
  LaunchedEffect(ipSlot.revision, ipSlot.rawJson) { ipSlot.form?.let { ipDraft = it; ipLimit = it.dailyRequestLimit.toString() } }
  val curBusy = when (tab) { 0 -> uSlot.busy; 1 -> aSlot.busy; else -> ipSlot.busy }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { JmailSnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        title = { Text("管理员设置") },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回") } },
        actions = {
          IconButton(
            enabled = !curBusy,
            onClick = { when (tab) { 0 -> onRefreshUser(uSlot.loaded); 1 -> onRefreshAccount(aSlot.loaded); else -> onRefreshIp(ipSlot.loaded) } }
          ) { Icon(Icons.Default.Refresh, "刷新设置") }
        }
      )
    }
  ) { pad ->
    Column(Modifier.fillMaxSize().padding(pad)) {
      Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GmailCompactFilterChip("注册设置", tab == 0) { tab = 0 }
        GmailCompactFilterChip("账号设置", tab == 1) { tab = 1 }
        GmailCompactFilterChip("IP 黑名单", tab == 2) { tab = 2 }
      }
      when (tab) {
        0 -> UserSettingsTab(uSlot, if (state.openSettings != null) state.availableDomains else emptyList(), uDraft, uMax, { uDraft = it }, { uMax = it }, onRefreshUser, onSaveUser)
        1 -> AccountSettingsTab(aSlot, aDraft, { aDraft = it }, onRefreshAccount, onSaveAccount)
        else -> IpBlacklistSettingsTab(ipSlot, ipDraft, ipLimit, { ipDraft = it }, { ipLimit = it }, onRefreshIp, onSaveIp)
      }
    }
  }
}

@Composable
private fun UserSettingsTab(
  slot: AdminSettingsSlot<AdminUserSettingsForm>,
  domains: List<String>,
  d: AdminUserSettingsForm,
  maxText: String,
  onDraft: (AdminUserSettingsForm) -> Unit,
  onMax: (String) -> Unit,
  onRefresh: (Boolean) -> Unit,
  onSave: (AdminUserSettingsForm) -> Unit
) {
  var rSeq by remember { mutableIntStateOf(0) }
  val srv = slot.form ?: AdminUserSettingsForm()
  val al = remember(domains) { domains.map { it.trim().lowercase() }.filter { it.isNotEmpty() } }
  val sErr = validateVerifyMailSender(d.enableMailVerify, d.verifyMailSender, al)
  val pMax = maxText.toIntOrNull()
  val mErr = if (maxText.isEmpty() || pMax == null || pMax < 0) "请输入非负整数（默认 5）" else null
  val norm = d.copy(verifyMailSender = d.verifyMailSender.trim(), maxAddressCount = pMax ?: srv.maxAddressCount, emailCheckRegex = d.emailCheckRegex.trim())
  val ed = slot.loaded && !slot.busy
  val rk = slot.revision to rSeq

  AdminSettingsTabHost(
    slot, slot.loaded && (d != srv || maxText != srv.maxAddressCount.toString()),
    sErr == null && mErr == null, "保存注册设置", onRefresh,
    { onDraft(srv); onMax(srv.maxAddressCount.toString()); rSeq++ }, { onSave(norm) }
  ) {
    AdminSettingsCard("注册开关与配额") {
      AdminSwitchRow("启用用户注册", "关闭后禁止新用户自助注册", d.enable, ed) { onDraft(d.copy(enable = it)) }
      AdminDivider(0)
      AdminTextField(maxText, { r -> onMax(r.filter { it in '0'..'9' }.take(6)) }, "单用户最大邮箱数", null, ed, mErr, "后端缺省默认 5 个地址", KeyboardType.Number)
    }
    AdminSettingsCard("注册邮箱验证") {
      AdminSwitchRow("启用注册邮箱验证", "开启时须指定本域发件人", d.enableMailVerify, ed) { onDraft(d.copy(enableMailVerify = it)) }
      val hint = if (al.isEmpty()) "填写有效发件人地址" else "可用域名：${al.joinToString("、")}"
      AdminTextField(d.verifyMailSender, { onDraft(d.copy(verifyMailSender = it)) }, "验证邮件发件人", "noreply@${al.firstOrNull() ?: "jpedu.asia"}", ed, sErr, hint, KeyboardType.Email)
    }
    AdminSettingsCard("注册邮箱白名单") {
      AdminSwitchRow("启用邮箱白名单", "仅允许匹配条目完成注册", d.enableMailAllowList, ed) { onDraft(d.copy(enableMailAllowList = it)) }
      AdminStringListEditor("白名单条目", "@example.com 或完整邮箱", d.mailAllowList, ed, { onDraft(d.copy(mailAllowList = it)) }, resetKey = rk)
    }
    AdminSettingsCard("邮箱正则校验") {
      AdminSwitchRow("启用邮箱正则校验", "按自定义正则校验注册邮箱", d.enableEmailCheckRegex, ed) { onDraft(d.copy(enableEmailCheckRegex = it)) }
      AdminTextField(d.emailCheckRegex, { onDraft(d.copy(emailCheckRegex = it)) }, "校验正则表达式", "^[a-z0-9._%+-]+@example\\.com$", ed, null, null, KeyboardType.Text)
    }
  }
}

@Composable
private fun AccountSettingsTab(
  slot: AdminSettingsSlot<AdminAccountSettingsForm>,
  d: AdminAccountSettingsForm,
  onDraft: (AdminAccountSettingsForm) -> Unit,
  onRefresh: (Boolean) -> Unit,
  onSave: (AdminAccountSettingsForm) -> Unit
) {
  var rSeq by remember { mutableIntStateOf(0) }
  val srv = slot.form ?: AdminAccountSettingsForm()
  val cur = d.copy(passthroughKeys = srv.passthroughKeys)
  val ed = slot.loaded && !slot.busy
  val rk = slot.revision to rSeq

  AdminSettingsTabHost(slot, slot.loaded && cur != srv, true, "保存账号设置", onRefresh, { onDraft(srv); rSeq++ }, { onSave(cur) }) {
    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
      Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp).padding(top = 1.dp))
        val kept = if (srv.passthroughKeys.isEmpty()) "保存按整对象提交，未展示字段将原样透传。"
        else "保存按整对象提交，以下未展示字段将原样保留：${srv.passthroughKeys.joinToString("、")}。"
        Text(kept, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
      }
    }
    AdminSettingsCard("地址创建策略") {
      AdminSwitchRow("允许子域名匹配", "addressCreationSettings.enableSubdomainMatch", d.enableSubdomainMatch, ed) { onDraft(d.copy(enableSubdomainMatch = it)) }
    }
    AdminSettingsCard("收发拦截名单") {
      AdminStringListEditor("收信拦截地址（blockList）", "spam@example.com", d.blockList, ed, { onDraft(d.copy(blockList = it)) }, "必填数组，清空提交 []", resetKey = rk)
      AdminDivider(6)
      AdminStringListEditor("发信拦截地址（sendBlockList）", "abuse@example.com", d.sendBlockList, ed, { onDraft(d.copy(sendBlockList = it)) }, "必填数组，清空提交 []", resetKey = rk)
      AdminDivider(6)
      AdminStringListEditor("发件人黑名单（fromBlockList，KV）", "IP 或发件人地址", d.fromBlockList, ed, { onDraft(d.copy(fromBlockList = it)) }, resetKey = rk)
    }
    AdminSettingsCard("发信白名单与免限额") {
      AdminStringListEditor("已验证发信地址（verifiedAddressList）", "ai@jpedu.asia", d.verifiedAddressList, ed, { onDraft(d.copy(verifiedAddressList = it)) }, "必填数组，清空提交 []", resetKey = rk)
      AdminDivider(6)
      AdminStringListEditor("不限量发信地址（noLimitSendAddressList）", "vip@jpedu.asia", d.noLimitSendAddressList, ed, { onDraft(d.copy(noLimitSendAddressList = it)) }, resetKey = rk)
    }
  }
}

@Composable
private fun IpBlacklistSettingsTab(
  slot: AdminSettingsSlot<AdminIpBlacklistForm>,
  d: AdminIpBlacklistForm,
  limitText: String,
  onDraft: (AdminIpBlacklistForm) -> Unit,
  onLimit: (String) -> Unit,
  onRefresh: (Boolean) -> Unit,
  onSave: (AdminIpBlacklistForm) -> Unit
) {
  var rSeq by remember { mutableIntStateOf(0) }
  val srv = slot.form ?: AdminIpBlacklistForm()
  val pLim = limitText.toIntOrNull()
  val limErr = if (limitText.isEmpty() || pLim == null || pLim !in 1..1_000_000) "请输入 1 至 1,000,000 的整数" else null
  val norm = d.copy(dailyRequestLimit = pLim ?: srv.dailyRequestLimit)
  val ed = slot.loaded && !slot.busy
  val rk = slot.revision to rSeq

  AdminSettingsTabHost(
    slot, slot.loaded && (d != srv || limitText != srv.dailyRequestLimit.toString()),
    limErr == null, "保存 IP 黑名单", onRefresh,
    { onDraft(srv); onLimit(srv.dailyRequestLimit.toString()); rSeq++ }, { onSave(norm) }
  ) {
    AdminSettingsCard("开关与每日限流") {
      AdminSwitchRow("启用 IP 黑名单", "拦截命中黑名单、ASN 或指纹的请求", d.enabled, ed) { onDraft(d.copy(enabled = it)) }
      AdminDivider(0)
      AdminSwitchRow("启用白名单优先放行", "命中白名单时跳过黑名单与限流", d.enableWhitelist, ed) { onDraft(d.copy(enableWhitelist = it)) }
      AdminDivider(0)
      AdminSwitchRow("启用单日请求上限", "限制单 IP 每日最大请求次数", d.enableDailyLimit, ed) { onDraft(d.copy(enableDailyLimit = it)) }
      AdminTextField(limitText, { r -> onLimit(r.filter { it in '0'..'9' }.take(7)) }, "每日请求上限", "1000", ed, limErr, "取值范围 1–1,000,000（默认 1000）", KeyboardType.Number)
    }
    AdminSettingsCard("黑名单规则（每项最多 1000 条）") {
      AdminStringListEditor("IP 黑名单（blacklist）", "IP 或正则（如 ^192\\.168\\.）", d.blacklist, ed, { onDraft(d.copy(blacklist = it)) }, "支持普通字符串或正则", maxItems = 1000, caseInsensitiveDedup = false, resetKey = rk)
      AdminDivider(6)
      AdminStringListEditor("ASN 黑名单（asnBlacklist）", "AS 编号或正则", d.asnBlacklist, ed, { onDraft(d.copy(asnBlacklist = it)) }, maxItems = 1000, caseInsensitiveDedup = false, resetKey = rk)
      AdminDivider(6)
      AdminStringListEditor("指纹黑名单（fingerprintBlacklist）", "浏览器或设备指纹", d.fingerprintBlacklist, ed, { onDraft(d.copy(fingerprintBlacklist = it)) }, maxItems = 1000, caseInsensitiveDedup = false, resetKey = rk)
    }
    AdminSettingsCard("白名单规则（最多 1000 条）") {
      AdminStringListEditor("IP 白名单（whitelist）", "放行 IP 或正则", d.whitelist, ed, { onDraft(d.copy(whitelist = it)) }, maxItems = 1000, caseInsensitiveDedup = false, resetKey = rk)
    }
  }
}

@Composable
private fun AdminDivider(vPad: Int) = HorizontalDivider(
  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
  modifier = if (vPad > 0) Modifier.padding(vertical = vPad.dp) else Modifier
)

@Composable
private fun AdminTextField(
  value: String, onValue: (String) -> Unit, label: String, placeholder: String?,
  enabled: Boolean, err: String?, hint: String?, kb: KeyboardType
) {
  val ph: (@Composable () -> Unit)? = placeholder?.let { p -> { Text(p, maxLines = 1, overflow = TextOverflow.Ellipsis) } }
  val sup: (@Composable () -> Unit)? = (err ?: hint)?.let { m -> { Text(m) } }
  OutlinedTextField(
    value = value, onValueChange = onValue, label = { Text(label) }, placeholder = ph,
    singleLine = true, enabled = enabled, isError = err != null, supportingText = sup,
    keyboardOptions = KeyboardOptions(keyboardType = kb, imeAction = ImeAction.Done),
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun <T> AdminSettingsTabHost(
  slot: AdminSettingsSlot<T>, dirty: Boolean, canSave: Boolean, saveLabel: String,
  onRefresh: (Boolean) -> Unit, onReset: () -> Unit, onSave: () -> Unit,
  content: @Composable ColumnScope.() -> Unit
) {
  val ed = slot.loaded && !slot.busy
  PullToRefreshBox(slot.refreshing, { onRefresh(slot.loaded) }, Modifier.fillMaxSize()) {
    when {
      !slot.loaded && !slot.error.isNullOrBlank() && !slot.loading && !slot.refreshing -> Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Alignment.Center) {
        ErrorEmptyState(slot.error) { onRefresh(false) }
      }
      !slot.loaded -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
      else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp), Arrangement.spacedBy(12.dp)) {
        content()
        Row(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 24.dp), Arrangement.spacedBy(10.dp)) {
          OutlinedButton(onReset, Modifier.weight(1f), ed && dirty) { Text("还原修改") }
          Button(onSave, Modifier.weight(1.4f), ed && canSave) {
            if (slot.saving) {
              CircularProgressIndicator(Modifier.size(16.dp), LocalContentColor.current, 2.dp)
              Spacer(Modifier.width(8.dp))
            }
            Text(if (slot.saving) "保存中…" else saveLabel)
          }
        }
      }
    }
  }
}

@Composable
internal fun AdminSettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
  Surface(Modifier.fillMaxWidth(), RoundedCornerShape(18.dp), MaterialTheme.colorScheme.surface) {
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(6.dp)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
      content()
    }
  }
}

@Composable
internal fun AdminSwitchRow(title: String, subtitle: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
  Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
    Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
      Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(checked = checked, enabled = enabled, onCheckedChange = onChange)
  }
}

@Composable
internal fun AdminStringListEditor(
  title: String, placeholder: String, items: List<String>, enabled: Boolean,
  onItemsChange: (List<String>) -> Unit, subtitle: String? = null,
  maxItems: Int? = null, caseInsensitiveDedup: Boolean = true, emptyText: String = "暂无条目", resetKey: Any? = null
) {
  var draft by remember(resetKey) { mutableStateOf("") }
  var err by remember(resetKey) { mutableStateOf<String?>(null) }
  var visibleLimit by remember(resetKey) { mutableIntStateOf(30) }
  val full = maxItems != null && items.size >= maxItems

  fun tryAdd() {
    val v = draft.trim()
    err = when {
      v.isEmpty() -> "请输入内容后再添加"
      maxItems != null && items.size >= maxItems -> "最多添加 $maxItems 条"
      items.any { if (caseInsensitiveDedup) it.equals(v, true) else it == v } -> "该条目已存在"
      else -> null
    }
    if (err == null) { onItemsChange(items + v); draft = "" }
  }

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(
          if (maxItems != null) "${items.size}/$maxItems" else "${items.size} 项",
          style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
      }
    }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.Top) {
      val sup: (@Composable () -> Unit)? = err?.let { m -> { Text(m) } }
      OutlinedTextField(
        value = draft, onValueChange = { draft = it; if (err != null) err = null },
        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true, enabled = enabled && !full, isError = err != null, supportingText = sup,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (enabled && !full) tryAdd() }),
        modifier = Modifier.weight(1f)
      )
      FilledTonalButton({ tryAdd() }, Modifier.padding(top = 4.dp), enabled && !full && draft.trim().isNotEmpty()) {
        Icon(Icons.Default.Add, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("添加")
      }
    }
    if (items.isEmpty()) {
      Text(emptyText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 2.dp))
    } else {
      val shown = items.take(visibleLimit)
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        shown.forEachIndexed { idx, entry ->
          Surface(Modifier.fillMaxWidth(), RoundedCornerShape(10.dp), MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
            Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
              Text(entry, Modifier.weight(1f), MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
              IconButton({ err = null; onItemsChange(items.filterIndexed { i, _ -> i != idx }) }, Modifier.size(32.dp), enabled) {
                Icon(Icons.Default.Clear, "移除条目", Modifier.size(16.dp), MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
        if (items.size > visibleLimit || visibleLimit > 30) {
          Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (visibleLimit > 30) TextButton({ visibleLimit = 30 }) { Text("收起") }
            if (items.size > visibleLimit) TextButton({ visibleLimit += 50 }) { Text("再展开 ${(items.size - visibleLimit).coerceAtMost(50)} 条（共 ${items.size} 条）") }
          }
        }
      }
    }
  }
}
