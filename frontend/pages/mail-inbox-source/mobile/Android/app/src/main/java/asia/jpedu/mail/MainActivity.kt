package asia.jpedu.mail

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.ReportDrawnWhen
import androidx.activity.compose.setContent
import asia.jpedu.mail.data.local.JmSettingsStore
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import asia.jpedu.mail.data.model.ThemeMode
import asia.jpedu.mail.notification.MailNotificationDispatcher
import asia.jpedu.mail.ui.screens.LoginScreen
import asia.jpedu.mail.ui.screens.MainScreen
import android.view.RoundedCorner
import android.view.ViewTreeObserver
import asia.jpedu.mail.patterns.style.DeviceCorner
import asia.jpedu.mail.patterns.style.JmailTheme
import asia.jpedu.mail.ui.viewmodel.JmailViewModel

class MainActivity : ComponentActivity() {
    private val vm: JmailViewModel by viewModels()
    private val notifPermLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.onNotificationPermissionGranted()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        JmSettingsStore.io.execute { MailNotificationDispatcher.ensureChannel(applicationContext) }
        if (savedInstanceState == null && ((intent?.flags ?: 0) and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) == 0) {
            MailNotificationDispatcher.extractTapPayload(intent)?.let { vm.handleNotificationTap(it) }
        }
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dv = window.decorView
            dv.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    val ins = dv.rootWindowInsets ?: return
                    dv.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    val px = arrayOf(RoundedCorner.POSITION_TOP_LEFT, RoundedCorner.POSITION_TOP_RIGHT, RoundedCorner.POSITION_BOTTOM_RIGHT, RoundedCorner.POSITION_BOTTOM_LEFT).mapNotNull { ins.getRoundedCorner(it)?.radius?.takeIf { r -> r > 0 } }.minOrNull() ?: 0
                    if (px > 0) DeviceCorner.radiusDp = px / resources.displayMetrics.density
                }
            })
        }
        setContent {
            val state by vm.uiState.collectAsStateWithLifecycle()
            ReportDrawnWhen { !state.session.isLoggedIn || state.mails.isNotEmpty() || !state.mailsLoading }
            val darkTheme = when (state.appPreferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK, ThemeMode.PURE_BLACK -> true
            }
            SideEffect { WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !darkTheme }
            LaunchedEffect(state.session.isLoggedIn, state.currentAccountNotifEnabled) {
                if (state.session.isLoggedIn && state.currentAccountNotifEnabled &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !MailNotificationDispatcher.hasRuntimePostPermission(this@MainActivity) &&
                    vm.consumeNotifPermPrompt()
                ) notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            JmailTheme(darkTheme = darkTheme, pureBlack = state.appPreferences.themeMode == ThemeMode.PURE_BLACK) {
                if (!state.session.isLoggedIn) {
                    LoginScreen(
                        initialSession = state.session,
                        openSettings = state.openSettings,
                        availableDomains = state.availableDomains,
                        loading = state.authLoading,
                        error = state.authError,
                        onLoginAdmin = { b, p, c -> vm.loginAdmin(b, p, c) },
                        onLoginJwt = { b, j, c -> vm.loginAddressJwt(b, j, c) },
                        onCreatePublicAddress = { b, n, d, c -> vm.createPublicAddressAndLogin(b, n, d, c) },
                        userRegisterEnabled = state.userRegisterEnabled,
                        onLoadUserOpenSettings = { b, c -> vm.loadUserOpenSettings(b, c) },
                        onRegisterUser = { b, e, p, c -> vm.registerUser(b, e, p, c) },
                        onLoginUser = { b, e, p, c -> vm.loginUser(b, e, p, c) },
                        onSelectBoundAddress = { b, u, id, c -> vm.loginUserBoundAddress(b, u, id, c) }
                    )
                } else {
                    MainScreen(state = state, viewModel = vm)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        MailNotificationDispatcher.extractTapPayload(intent)?.let { vm.handleNotificationTap(it) }
    }
}
