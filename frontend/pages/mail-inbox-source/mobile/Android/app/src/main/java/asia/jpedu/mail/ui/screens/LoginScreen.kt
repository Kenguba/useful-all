package asia.jpedu.mail.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import asia.jpedu.mail.ui.components.JmailFilterChip
import asia.jpedu.mail.ui.components.JmailLinkButton
import asia.jpedu.mail.ui.components.JmailThemeTextField
import asia.jpedu.mail.ui.components.MyTopAppBar
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.model.AdminUserBoundAddressDto
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.OpenSettingsResponse
import kotlinx.coroutines.launch
import asia.jpedu.mail.ui.theme.JmailTokens

@Composable
fun LoginScreen(
    initialSession: SessionData,
    openSettings: OpenSettingsResponse?,
    availableDomains: List<String>,
    loading: Boolean,
    error: String?,
    onLoginAdmin: (baseUrl: String, password: String, customAuth: String) -> Unit,
    onLoginJwt: (baseUrl: String, jwt: String, customAuth: String) -> Unit,
    onCreatePublicAddress: (baseUrl: String, name: String, domain: String, customAuth: String) -> Unit,
    userRegisterEnabled: Boolean = false,
    onLoadUserOpenSettings: (baseUrl: String, customAuth: String) -> Unit = { _, _ -> },
    onRegisterUser: suspend (baseUrl: String, email: String, password: String, customAuth: String) -> Result<Unit> = { _, _, _, _ -> Result.failure(IllegalStateException("未配置注册")) },
    onLoginUser: suspend (baseUrl: String, email: String, password: String, customAuth: String) -> Result<Pair<String, List<AdminUserBoundAddressDto>>> = { _, _, _, _ -> Result.failure(IllegalStateException("未配置登录")) },
    onSelectBoundAddress: (baseUrl: String, userJwt: String, addressId: Long, customAuth: String) -> Unit = { _, _, _, _ -> },
    onBack: (() -> Unit)? = null
) {
    var mode by remember { mutableStateOf(initialSession.authMode) }
    var baseUrl by remember { mutableStateOf(initialSession.baseUrl.ifBlank { SessionData.DEFAULT_BASE_URL }) }
    var adminPassword by remember { mutableStateOf(initialSession.adminPassword) }
    var addressJwt by remember { mutableStateOf(initialSession.addressJwt) }
    var customAuth by remember { mutableStateOf(initialSession.customAuth) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showAdvanced by remember { mutableStateOf(false) }
    var showQuickCreate by remember { mutableStateOf(false) }
    var newAddressName by remember { mutableStateOf("") }
    var selectedDomain by remember(availableDomains) {
        mutableStateOf(availableDomains.firstOrNull() ?: "jpedu.asia")
    }

    val scope = rememberCoroutineScope()
    var userRegisterMode by remember { mutableStateOf(false) }
    var userEmail by remember { mutableStateOf("") }
    var userPassword by remember { mutableStateOf("") }
    var userConfirmPassword by remember { mutableStateOf("") }
    var userBusy by remember { mutableStateOf(false) }
    var userError by remember { mutableStateOf<String?>(null) }
    var userNotice by remember { mutableStateOf<String?>(null) }
    var userJwt by remember { mutableStateOf<String?>(null) }
    var boundAddresses by remember { mutableStateOf<List<AdminUserBoundAddressDto>>(emptyList()) }

    LaunchedEffect(Unit) { onLoadUserOpenSettings(baseUrl, customAuth) }
    LaunchedEffect(userRegisterEnabled) { if (!userRegisterEnabled && userRegisterMode) userRegisterMode = false }

    val allowPublicCreate = openSettings?.enableUserCreateEmail ?: true
    val effectiveBusy = loading || userBusy
    val displayError = if (mode == AuthMode.USER) userError ?: error else error

    val keyboard = LocalSoftwareKeyboardController.current
    fun submit() {
        if (effectiveBusy) return
        keyboard?.hide()
        when (mode) {
            AuthMode.ADMIN -> onLoginAdmin(baseUrl, adminPassword, customAuth)
            AuthMode.ADDRESS_JWT -> onLoginJwt(baseUrl, addressJwt, customAuth)
            AuthMode.USER -> {
                val emailTrim = userEmail.trim()
                userError = null
                userNotice = null
                when {
                    emailTrim.isBlank() -> userError = "请输入用户邮箱"
                    userPassword.isEmpty() || userPassword.length > 100 -> userError = "密码长度需为 1 至 100 个字符"
                    userRegisterMode && userRegisterEnabled && userPassword != userConfirmPassword -> userError = "两次输入的密码不一致"
                    userRegisterMode && userRegisterEnabled -> scope.launch {
                        userBusy = true
                        onRegisterUser(baseUrl, emailTrim, userPassword, customAuth)
                            .onSuccess {
                                userRegisterMode = false
                                userEmail = emailTrim
                                userPassword = ""
                                userConfirmPassword = ""
                                userNotice = "注册成功，请登录"
                            }
                            .onFailure { userError = it.message ?: "注册失败" }
                        userBusy = false
                    }
                    else -> scope.launch {
                        userBusy = true
                        onLoginUser(baseUrl, emailTrim, userPassword, customAuth)
                            .onSuccess { (jwt, addrs) -> userJwt = jwt; boundAddresses = addrs }
                            .onFailure { userError = it.message ?: "用户登录失败" }
                        userBusy = false
                    }
                }
            }
        }
    }
    val goSubmit = KeyboardActions(onGo = { submit() })

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            if (onBack != null) {
                MyTopAppBar(title = "添加账号", onBack = onBack)
            } else {
                Spacer(modifier = Modifier.statusBarsPadding())
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Surface(
                shape = JmailTokens.current.sRd24,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(68.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mail,
                    contentDescription = "Jmail",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Jmail",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "jpedu.asia 专属原生邮箱客户端",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JmailFilterChip(
                    selected = mode == AuthMode.ADMIN,
                    onClick = { mode = AuthMode.ADMIN; userError = null },
                    label = { Text("管理员") },
                    leadingIcon = { Icon(Icons.Default.AdminPanelSettings, null, Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f)
                )
                JmailFilterChip(
                    selected = mode == AuthMode.ADDRESS_JWT,
                    onClick = { mode = AuthMode.ADDRESS_JWT; userError = null },
                    label = { Text("单邮箱") },
                    leadingIcon = { Icon(Icons.Default.Key, null, Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f)
                )
                JmailFilterChip(
                    selected = mode == AuthMode.USER,
                    onClick = { mode = AuthMode.USER; userError = null },
                    label = { Text("用户") },
                    leadingIcon = { Icon(Icons.Default.Person, null, Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (mode == AuthMode.ADMIN) {
                JmailThemeTextField(
                    value = adminPassword,
                    onValueChange = { adminPassword = it },
                    label = "管理员密码 (x-admin-auth)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go),
                    keyboardActions = goSubmit,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "显示或隐藏密码",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (mode == AuthMode.ADDRESS_JWT) {
                JmailThemeTextField(
                    value = addressJwt,
                    onValueChange = { addressJwt = it.replace("\n", "").replace("\r", "") },
                    label = "邮箱地址凭据 (JWT)",
                    placeholder = "粘贴单个邮箱的 JWT 凭据",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Go),
                    keyboardActions = goSubmit,
                    singleLine = false,
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                if (allowPublicCreate) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showQuickCreate = !showQuickCreate },
                        enabled = !loading,
                        shape = JmailTokens.current.sRdBtn,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showQuickCreate) "收起自助新建邮箱" else "快速新建 @$selectedDomain 邮箱")
                    }

                    AnimatedVisibility(visible = showQuickCreate) {
                        Surface(
                            shape = JmailTokens.current.sRd16,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "自助创建新邮箱并自动登录",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium
                                )
                                JmailThemeTextField(
                                    value = newAddressName,
                                    onValueChange = { newAddressName = it },
                                    label = "邮箱前缀（字母/数字）",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, imeAction = ImeAction.Go),
                                    keyboardActions = KeyboardActions(onGo = {
                                        if (!loading && newAddressName.isNotBlank()) { keyboard?.hide(); onCreatePublicAddress(baseUrl, newAddressName, selectedDomain, customAuth) }
                                    }),
                                    suffix = "@$selectedDomain",
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (availableDomains.size > 1) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        availableDomains.forEach { domain ->
                                            JmailFilterChip(
                                                selected = selectedDomain == domain,
                                                onClick = { selectedDomain = domain },
                                                label = { Text(domain) }
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        onCreatePublicAddress(baseUrl, newAddressName, selectedDomain, customAuth)
                                    },
                                    enabled = !loading && newAddressName.isNotBlank(),
                                    shape = JmailTokens.current.sRdBtn,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("创建并登录")
                                }
                            }
                        }
                    }
                }
            } else {
                val activeJwt = userJwt
                if (activeJwt != null) {
                    Surface(shape = JmailTokens.current.sRd16, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                                Text("选择绑定邮箱", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                                JmailLinkButton(enabled = !effectiveBusy, onClick = { userJwt = null; boundAddresses = emptyList(); userError = null; userNotice = null }) { Text("切换账号") }
                            }
                            if (boundAddresses.isEmpty()) {
                                Text("该用户账号暂无绑定邮箱，请前往网页版绑定后再登录，或改用其他登录模式。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                boundAddresses.forEachIndexed { idx, item ->
                                    if (idx > 0) HorizontalDivider()
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable(enabled = !effectiveBusy) {
                                            userError = null
                                            onSelectBoundAddress(baseUrl, activeJwt, item.id, customAuth)
                                        }.padding(vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name.ifBlank { "地址 #${item.id}" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                            Text("收件 ${item.mail_count} · 发件 ${item.send_count}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text("进入", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (userRegisterEnabled) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            JmailFilterChip(selected = !userRegisterMode, onClick = { userRegisterMode = false; userError = null }, label = { Text("用户登录") }, modifier = Modifier.weight(1f))
                            JmailFilterChip(selected = userRegisterMode, onClick = { userRegisterMode = true; userError = null; userNotice = null }, label = { Text("注册账号") }, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    if (!userNotice.isNullOrBlank()) {
                        Surface(shape = JmailTokens.current.sRd10, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                            Text(userNotice!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(12.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    JmailThemeTextField(value = userEmail, onValueChange = { userEmail = it }, label = "用户邮箱", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(12.dp))
                    JmailThemeTextField(
                        value = userPassword,
                        onValueChange = { userPassword = it },
                        label = "密码",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = if (userRegisterMode && userRegisterEnabled) ImeAction.Next else ImeAction.Go),
                        keyboardActions = goSubmit,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }, modifier = Modifier.size(32.dp)) {
                                Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, "显示或隐藏密码", modifier = Modifier.size(20.dp))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (userRegisterMode && userRegisterEnabled) {
                        Spacer(modifier = Modifier.height(12.dp))
                        JmailThemeTextField(
                            value = userConfirmPassword,
                            onValueChange = { userConfirmPassword = it },
                            label = "确认密码",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go),
                            keyboardActions = goSubmit,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                JmailLinkButton(onClick = { showAdvanced = !showAdvanced }) {
                    Text("接口与高级配置")
                    Icon(
                        imageVector = if (showAdvanced) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                }
            }

            AnimatedVisibility(visible = showAdvanced) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    JmailThemeTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it },
                        label = "后端接口地址",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    JmailThemeTextField(
                        value = customAuth,
                        onValueChange = { customAuth = it },
                        label = "站点访问密码（可选，x-custom-auth）",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go),
                        keyboardActions = goSubmit,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!displayError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = JmailTokens.current.sRd10,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (!(mode == AuthMode.USER && userJwt != null)) {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { submit() },
                    enabled = !effectiveBusy,
                    shape = JmailTokens.current.sRd24,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (effectiveBusy) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(
                            text = when {
                                mode == AuthMode.ADMIN -> "以管理员身份登录"
                                mode == AuthMode.ADDRESS_JWT -> "使用凭据登录"
                                userRegisterMode && userRegisterEnabled -> "注册账号"
                                else -> "用户登录"
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
            }
        }
    }
}
