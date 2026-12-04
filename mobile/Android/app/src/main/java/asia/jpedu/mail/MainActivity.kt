package asia.jpedu.mail

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import asia.jpedu.mail.data.model.ThemeMode
import asia.jpedu.mail.ui.screens.LoginScreen
import asia.jpedu.mail.ui.screens.MainScreen
import asia.jpedu.mail.ui.theme.JmailTheme
import asia.jpedu.mail.ui.viewmodel.JmailViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: JmailViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (state.appPreferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            JmailTheme(darkTheme = darkTheme) {
                if (!state.session.isLoggedIn) {
                    LoginScreen(
                        initialSession = state.session,
                        openSettings = state.openSettings,
                        availableDomains = state.availableDomains,
                        loading = state.authLoading,
                        error = state.authError,
                        onLoginAdmin = { baseUrl, password, customAuth ->
                            vm.loginAdmin(baseUrl, password, customAuth)
                        },
                        onLoginJwt = { baseUrl, jwt, customAuth ->
                            vm.loginAddressJwt(baseUrl, jwt, customAuth)
                        },
                        onCreatePublicAddress = { baseUrl, name, domain, customAuth ->
                            vm.createPublicAddressAndLogin(baseUrl, name, domain, customAuth)
                        }
                    )
                } else {
                    MainScreen(
                        state = state,
                        viewModel = vm
                    )
                }
            }
        }
    }
}
