package asia.jpedu.mail

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import asia.jpedu.mail.ui.screens.LoginScreen
import asia.jpedu.mail.ui.screens.MainScreen
import asia.jpedu.mail.ui.theme.JmailTheme
import asia.jpedu.mail.ui.viewmodel.JmailViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JmailTheme {
                val vm: JmailViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()

                if (!state.session.isLoggedIn) {
                    LoginScreen(
                        initialSession = state.session,
                        loading = state.authLoading,
                        error = state.authError,
                        onLoginAdmin = { baseUrl, password, customAuth ->
                            vm.loginAdmin(baseUrl, password, customAuth)
                        },
                        onLoginJwt = { baseUrl, jwt, customAuth ->
                            vm.loginAddressJwt(baseUrl, jwt, customAuth)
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
