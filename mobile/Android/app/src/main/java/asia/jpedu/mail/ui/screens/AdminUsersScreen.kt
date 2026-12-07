package asia.jpedu.mail.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.model.AdminUserItemDto
import asia.jpedu.mail.ui.components.JmailSnackbarHost
import asia.jpedu.mail.ui.viewmodel.JmailUiState
import asia.jpedu.mail.ui.viewmodel.JmailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminUsersScreen(
  state: JmailUiState,
  snackbarHostState: SnackbarHostState,
  viewModel: JmailViewModel
) {
  var queryDraft by remember { mutableStateOf(state.adminUsersQuery) }
  var showCreateDialog by remember { mutableStateOf(false) }
  var showResetPwdFor by remember { mutableStateOf<AdminUserItemDto?>(null) }
  var showBindAddrFor by remember { mutableStateOf<AdminUserItemDto?>(null) }
  var confirmDeleteUser by remember { mutableStateOf<AdminUserItemDto?>(null) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { JmailSnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        title = { Text("用户管理") },
        navigationIcon = { IconButton({ viewModel.closeAdminUsers() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回") } },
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
      val clearIcon: (@Composable () -> Unit)? = if (queryDraft.isNotEmpty()) {
        { IconButton({ queryDraft = ""; viewModel.refreshAdminUsers(true, "") }) { Icon(Icons.Default.Clear, "清空搜索") } }
      } else null
      OutlinedTextField(
        value = queryDraft,
        onValueChange = { queryDraft = it },
        placeholder = { Text("按用户邮箱搜索") },
        leadingIcon = { Icon(Icons.Default.Search, null) },
        trailingIcon = clearIcon,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { viewModel.refreshAdminUsers(true, queryDraft) }),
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
                shape = RoundedCornerShape(14.dp),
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
    AlertDialog(
      onDismissRequest = { if (!state.adminUsersSubmitting) viewModel.closeAdminUserActions() },
      title = { Text(u.user_email ?: "用户 #${u.id}", maxLines = 1, overflow = TextOverflow.Ellipsis) },
      text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("用户 ID：${u.id}  |  角色：${u.role_text?.takeIf { it.isNotBlank() } ?: "普通用户"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          val cntText = if (state.selectedUserAddressesLoading) u.address_count else state.selectedUserAddresses.size
          Text("已绑定邮箱（$cntText）：", style = MaterialTheme.typography.labelLarge)
          when {
            state.selectedUserAddressesLoading -> LinearProgressIndicator(Modifier.fillMaxWidth())
            !state.selectedUserAddressesError.isNullOrBlank() -> Text(state.selectedUserAddressesError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            state.selectedUserAddresses.isEmpty() -> Text("暂无绑定邮箱", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              state.selectedUserAddresses.take(12).forEach { a ->
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                  Text("${a.name}（收 ${a.mail_count} / 发 ${a.send_count}）", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall)
                }
              }
              if (state.selectedUserAddresses.size > 12) Text("仅显示前 12 条，共 ${state.selectedUserAddresses.size} 条", style = MaterialTheme.typography.labelSmall)
            }
          }
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton({ showBindAddrFor = u }, Modifier.weight(1f), enabled = !state.adminUsersSubmitting) {
              Icon(Icons.Default.Add, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("绑定邮箱")
            }
            OutlinedButton({ showResetPwdFor = u }, Modifier.weight(1f), enabled = !state.adminUsersSubmitting) {
              Icon(Icons.Default.Lock, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("重置密码")
            }
          }
          TextButton(
            onClick = { confirmDeleteUser = u },
            enabled = !state.adminUsersSubmitting,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.align(Alignment.End)
          ) {
            Icon(Icons.Default.Delete, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("删除用户")
          }
        }
      },
      confirmButton = { TextButton(enabled = !state.adminUsersSubmitting, onClick = { viewModel.closeAdminUserActions() }) { Text("关闭") } }
    )
  }

  if (showCreateDialog) {
    var em by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    AlertDialog(
      onDismissRequest = { if (!state.adminUsersSubmitting) showCreateDialog = false },
      title = { Text("新建用户") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(em, { em = it; err = null }, label = { Text("用户邮箱") }, singleLine = true, enabled = !state.adminUsersSubmitting, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
          OutlinedTextField(pw, { pw = it; err = null }, label = { Text("初始密码") }, singleLine = true, enabled = !state.adminUsersSubmitting, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth())
          err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(enabled = !state.adminUsersSubmitting, onClick = { err = null; viewModel.createAdminUser(em, pw, { err = it }) { showCreateDialog = false } }) { Text("创建") }
      },
      dismissButton = { TextButton(enabled = !state.adminUsersSubmitting, onClick = { showCreateDialog = false }) { Text("取消") } }
    )
  }

  showResetPwdFor?.let { u ->
    var pw by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    AlertDialog(
      onDismissRequest = { if (!state.adminUsersSubmitting) showResetPwdFor = null },
      title = { Text("重置密码") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("目标用户：${u.user_email ?: "#${u.id}"}", style = MaterialTheme.typography.bodySmall)
          OutlinedTextField(pw, { pw = it; err = null }, label = { Text("新密码") }, singleLine = true, enabled = !state.adminUsersSubmitting, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth())
          err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(enabled = !state.adminUsersSubmitting, onClick = { err = null; viewModel.resetAdminUserPassword(u.id, pw, { err = it }) { showResetPwdFor = null } }) { Text("确认重置") }
      },
      dismissButton = { TextButton(enabled = !state.adminUsersSubmitting, onClick = { showResetPwdFor = null }) { Text("取消") } }
    )
  }

  showBindAddrFor?.let { u ->
    var addr by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }
    AlertDialog(
      onDismissRequest = { if (!state.adminUsersSubmitting) showBindAddrFor = null },
      title = { Text("给用户绑定邮箱") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("目标用户：${u.user_email ?: "#${u.id}"}", style = MaterialTheme.typography.bodySmall)
          OutlinedTextField(addr, { addr = it; err = null }, label = { Text("邮箱地址") }, placeholder = { Text("例如 ai@jpedu.asia") }, singleLine = true, enabled = !state.adminUsersSubmitting, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
          err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
      },
      confirmButton = {
        Button(enabled = !state.adminUsersSubmitting, onClick = { err = null; viewModel.bindAdminUserAddress(u.id, addr, { err = it }) { showBindAddrFor = null } }) { Text("确认绑定") }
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
