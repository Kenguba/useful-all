package asia.jpedu.mail.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import asia.jpedu.mail.data.local.SessionData
import asia.jpedu.mail.data.model.AuthMode
import asia.jpedu.mail.data.model.OpenSettingsResponse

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
    onBack: (() -> Unit)? = null,
    hostManagedBack: Boolean = false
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

    val allowPublicCreate = openSettings?.enableUserCreateEmail ?: true

    if (onBack != null && !hostManagedBack) {
        BackHandler(onBack = onBack)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            if (onBack != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "添加账号",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = if (onBack != null) 12.dp else 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            Spacer(modifier = Modifier.height(if (onBack != null) 8.dp else 24.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChip(
                    selected = mode == AuthMode.ADMIN,
                    onClick = { mode = AuthMode.ADMIN },
                    label = { Text("管理员登录") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = mode == AuthMode.ADDRESS_JWT,
                    onClick = { mode = AuthMode.ADDRESS_JWT },
                    label = { Text("单邮箱凭据") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (mode == AuthMode.ADMIN) {
                OutlinedTextField(
                    value = adminPassword,
                    onValueChange = { adminPassword = it },
                    label = { Text("管理员密码 (x-admin-auth)") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "显示或隐藏密码"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = addressJwt,
                    onValueChange = { addressJwt = it },
                    label = { Text("邮箱地址凭据 (JWT)") },
                    placeholder = { Text("粘贴单个邮箱的 JWT 凭据") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                if (allowPublicCreate) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showQuickCreate = !showQuickCreate },
                        enabled = !loading,
                        shape = RoundedCornerShape(20.dp),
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
                            shape = RoundedCornerShape(16.dp),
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
                                OutlinedTextField(
                                    value = newAddressName,
                                    onValueChange = { newAddressName = it },
                                    label = { Text("邮箱前缀（字母/数字）") },
                                    suffix = { Text("@$selectedDomain") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (availableDomains.size > 1) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        availableDomains.forEach { domain ->
                                            FilterChip(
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
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("创建并登录")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                TextButton(onClick = { showAdvanced = !showAdvanced }) {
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
                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it },
                        label = { Text("后端接口地址") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customAuth,
                        onValueChange = { customAuth = it },
                        label = { Text("站点访问密码（可选，x-custom-auth）") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!error.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (mode == AuthMode.ADMIN) {
                        onLoginAdmin(baseUrl, adminPassword, customAuth)
                    } else {
                        onLoginJwt(baseUrl, addressJwt, customAuth)
                    }
                },
                enabled = !loading,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = if (mode == AuthMode.ADMIN) "以管理员身份登录" else "使用凭据登录",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            }
        }
    }
}
