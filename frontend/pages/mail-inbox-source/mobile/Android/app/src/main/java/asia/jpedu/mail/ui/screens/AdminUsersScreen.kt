package asia.jpedu.mail.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import asia.jpedu.mail.data.model.AdminUserItemDto
import asia.jpedu.mail.ui.components.JmailSearchPillField
import asia.jpedu.mail.ui.components.JmailThemeTextField
import asia.jpedu.mail.ui.components.JmailDialog
import asia.jpedu.mail.ui.components.JmailSnackbarHost
import asia.jpedu.mail.ui.components.SenderAvatar
import asia.jpedu.mail.ui.components.MyTopAppBar
import asia.jpedu.mail.ui.viewmodel.JmailUiState
import asia.jpedu.mail.ui.viewmodel.JmailViewModel
import asia.jpedu.mail.ui.theme.JmailTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminUsersScreen(
  state: JmailUiState,
  snackbarHostState: SnackbarHostState,
  viewModel: JmailViewModel,
  onBack: () -> Unit
) {
  var queryDraft by remember { mutableStateOf(state.adminUsersQuery) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var showResetPwdFor by remember { mutableStateOf<AdminUserItemDto?>(null) }
  var showBindAddrFor by remember { mutableStateOf<AdminUserItemDto?>(null) }
  var confirmDeleteUser by remember { mutableStateOf<AdminUserItemDto?>(null) }
  val keyboard = LocalSoftwareKeyboardController.current

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { JmailSnackbarHost(snackbarHostState) },
    topBar = {
      MyTopAppBar(
        title = "用户管理",
        onBack = onBack,
        actions = {
          IconButton(enabled = !state.adminUsersLoading && !state.adminUsersRefreshing, onClick = { viewModel.refreshAdminUsers(true, queryDraft) }) {
            Icon(Icons.Default.Refresh, "刷新用户")
          }
          IconButton(enabled = !state.adminUsersSubmitting, onClick = { showCreateDialog = true }) {
            Icon(Icons.Default.Add, "新建用户")
          }
        }
      )
    }
  ) { pad ->
    Column(Modifier.fillMaxSize().padding(pad)) {
      JmailSearchPillField(
        value = queryDraft,
        placeholder = "按用户邮箱搜索",
        onValueChange = { queryDraft = it },
        onSearch = { viewModel.refreshAdminUsers(true, queryDraft) },
        onClear = { queryDraft = ""; viewModel.refreshAdminUsers(true, "") },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
      )
      Text(
        "共 ${state.adminUsersTotal} 位用户",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
      )
      PullToRefreshBox(state.adminUsersRefreshing, { viewModel.refreshAdminUsers(true, queryDraft) }, Modifier.fillMaxSize()) {
        when {
          state.adminUsersLoading && state.adminUsers.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
          !state.adminUsersError.isNullOrBlank() && state.adminUsers.isEmpty() -> Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Alignment.Center) {
            ErrorEmptyState(state.adminUsersError) { viewModel.refreshAdminUsers(false, queryDraft) }
          }
          state.adminUsers.isEmpty() -> Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Alignment.Center) {
            Text("暂无匹配用户", color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          else -> LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(state.adminUsers, key = { it.id }) { user ->
              Surface(
                shape = JmailTokens.current.sRd16,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().clickable { viewModel.openAdminUserActions(user) }
              ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                  Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary)
                  Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(user.user_email ?: "用户 #${user.id}", fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val meta = buildString {
                      append("ID ${user.id} · 已绑 ${user.address_count} 个邮箱")
                      if (!user.role_text.isNullOrBlank()) append(" · ${user.role_text}")
                    }
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                }
              }
            }
            if (state.adminUsersHasMore) {
              item(key = "load_more_users") {
                Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), Alignment.Center) {
                  if (state.adminUsersLoadingMore) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                  else OutlinedButton({ viewModel.loadMoreAdminUsers() }) { Text("加载更多") }
                }
              }
            }
          }
        }
      }
    }
  }

  state.selectedAdminUser?.let { u ->
    JmailDialog(onDismiss = { if (!state.adminUsersSubmitting) viewModel.closeAdminUserActions() }) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        SenderAvatar(u.user_email ?: "用户 #${u.id}", 56.dp, showRing = true)
        Column(Modifier.weight(1f)) {
          Text(u.user_email ?: "用户 #${u.id}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text("用户 ID ${u.id}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
          u.role_text?.takeIf { it.isNotBlank() } ?: "普通用户",
          style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, JmailTokens.current.rdFull).padding(horizontal = 12.dp, vertical = 4.dp)
        )
      }
      val cntText = if (state.selectedUserAddressesLoading) u.address_count else state.selectedUserAddresses.size
      Text("已绑定邮箱 · $cntText", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 24.dp, bottom = 8.dp))
      Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when {
          state.selectedUserAddressesLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())
          !state.selectedUserAddressesError.isNullOrBlank() -> Text(state.selectedUserAddressesError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
          state.selectedUserAddresses.isEmpty() -> Text("暂无绑定邮箱", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          else -> state.selectedUserAddresses.forEach { a ->
            Surface(shape = JmailTokens.current.sRd16, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
              Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(a.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("收 ${a.mail_count} · 发 ${a.send_count}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }
      Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          { confirmDeleteUser = u }, Modifier.weight(1f), enabled = !state.adminUsersSubmitting,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
          contentPadding = PaddingValues(vertical = 13.dp)
        ) { Text("删除用户", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
        Button(
          { showBindAddrFor = u }, Modifier.weight(1f), enabled = !state.adminUsersSubmitting,
          contentPadding = PaddingValues(vertical = 13.dp)
        ) { Text("+ 绑定邮箱", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(
          { showResetPwdFor = u }, Modifier.weight(1f), enabled = !state.adminUsersSubmitting,
          contentPadding = PaddingValues(vertical = 13.dp)
        ) { Text("重置密码", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
      }
    }
  }

  if (showCreateDialog) {
    var em by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    fun create() { if (!state.adminUsersSubmitting) { keyboard?.hide(); err = null; viewModel.createAdminUser(em, pw, { err = it }) { showCreateDialog = false } } }
    AlertDialog(
      onDismissRequest = { if (!state.adminUsersSubmitting) showCreateDialog = false },
      title = { Text("新建用户") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          JmailThemeTextField(em, { em = it; err = null }, Modifier.fillMaxWidth(), label = "用户邮箱", enabled = !state.adminUsersSubmitting, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next), containerColor = MaterialTheme.colorScheme.surfaceVariant)
          JmailThemeTextField(pw, { pw = it; err = null }, Modifier.fillMaxWidth(), label = "初始密码", enabled = !state.adminUsersSubmitting, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go), keyboardActions = KeyboardActions(onGo = { create() }), containerColor = MaterialTheme.colorScheme.surfaceVariant)
          err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(enabled = !state.adminUsersSubmitting, onClick = { create() }) { Text("创建") }
      },
      dismissButton = { TextButton(enabled = !state.adminUsersSubmitting, onClick = { showCreateDialog = false }) { Text("取消") } }
    )
  }

  showResetPwdFor?.let { u ->
    var pw by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    fun reset() { if (!state.adminUsersSubmitting) { keyboard?.hide(); err = null; viewModel.resetAdminUserPassword(u.id, pw, { err = it }) { showResetPwdFor = null } } }
    AlertDialog(
      onDismissRequest = { if (!state.adminUsersSubmitting) showResetPwdFor = null },
      title = { Text("重置密码") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("目标用户：${u.user_email ?: "#${u.id}"}", style = MaterialTheme.typography.bodySmall)
          JmailThemeTextField(pw, { pw = it; err = null }, Modifier.fillMaxWidth(), label = "新密码", enabled = !state.adminUsersSubmitting, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go), keyboardActions = KeyboardActions(onGo = { reset() }), containerColor = MaterialTheme.colorScheme.surfaceVariant)
          err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(enabled = !state.adminUsersSubmitting, onClick = { reset() }) { Text("确认重置") }
      },
      dismissButton = { TextButton(enabled = !state.adminUsersSubmitting, onClick = { showResetPwdFor = null }) { Text("取消") } }
    )
  }

  showBindAddrFor?.let { u ->
    var addr by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    fun bind() { if (!state.adminUsersSubmitting) { keyboard?.hide(); err = null; viewModel.bindAdminUserAddress(u.id, addr, { err = it }) { showBindAddrFor = null } } }
    AlertDialog(
      onDismissRequest = { if (!state.adminUsersSubmitting) showBindAddrFor = null },
      title = { Text("给用户绑定邮箱") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("目标用户：${u.user_email ?: "#${u.id}"}", style = MaterialTheme.typography.bodySmall)
          JmailThemeTextField(addr, { addr = it; err = null }, Modifier.fillMaxWidth(), label = "邮箱地址", placeholder = "例如 ai@jpedu.asia", enabled = !state.adminUsersSubmitting, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Go), keyboardActions = KeyboardActions(onGo = { bind() }), containerColor = MaterialTheme.colorScheme.surfaceVariant)
          err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(enabled = !state.adminUsersSubmitting, onClick = { bind() }) { Text("确认绑定") }
      },
      dismissButton = { TextButton(enabled = !state.adminUsersSubmitting, onClick = { showBindAddrFor = null }) { Text("取消") } }
    )
  }

  confirmDeleteUser?.let { u ->
    AlertDialog(
      onDismissRequest = { if (!state.adminUsersSubmitting) confirmDeleteUser = null },
      title = { Text("删除用户") },
      text = { Text("删除该用户并解除其全部地址绑定，邮箱本身不会被删除。\n\n确认删除 ${u.user_email ?: "#${u.id}"}？") },
      confirmButton = {
        Button(
          enabled = !state.adminUsersSubmitting,
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          onClick = { val id = u.id; confirmDeleteUser = null; viewModel.deleteAdminUser(id) }
        ) { Text("确认删除") }
      },
      dismissButton = { TextButton(enabled = !state.adminUsersSubmitting, onClick = { confirmDeleteUser = null }) { Text("取消") } }
    )
  }
}
