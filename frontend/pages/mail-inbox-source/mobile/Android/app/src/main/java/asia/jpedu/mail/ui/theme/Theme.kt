package asia.jpedu.mail.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val GmailBlue = Color(0xFF0B6B53)
val GmailBlueContainer = Color(0xFFC2ECE1)
val GmailOnBlueContainer = Color(0xFF002019)
val GmailRed = Color(0xFFC5221F)

private val LightColorScheme = lightColorScheme(
    primary = GmailBlue,
    onPrimary = Color.White,
    primaryContainer = GmailBlueContainer,
    onPrimaryContainer = GmailOnBlueContainer,
    secondary = Color(0xFF3E6359),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6EDE6),
    onSecondaryContainer = Color(0xFF07211B),
    tertiary = GmailRed,
    background = Color(0xFFEEF3F1),
    onBackground = Color(0xFF191C1B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191C1B),
    surfaceVariant = Color(0xFFE3ECE9),
    onSurfaceVariant = Color(0xFF424946),
    outline = Color(0xFF727976),
    outlineVariant = Color(0xFFD5DFDC),
    error = Color(0xFFB3261E),
    inverseSurface = Color(0xFF0B0F0E),
    inverseOnSurface = Color(0xFFF1F4F2),
    inversePrimary = Color(0xFFAAC7BF)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8CD5BF),
    onPrimary = Color(0xFF00382B),
    primaryContainer = Color(0xFF1A5243),
    onPrimaryContainer = Color(0xFFC2ECE1),
    secondary = Color(0xFFB0CCC3),
    onSecondary = Color(0xFF1C352E),
    secondaryContainer = Color(0xFF1F3831),
    onSecondaryContainer = Color(0xFFCCE8DF),
    tertiary = Color(0xFFF28B82),
    background = Color(0xFF111514),
    onBackground = Color(0xFFE1E3E1),
    surface = Color(0xFF1A201E),
    onSurface = Color(0xFFE1E3E1),
    surfaceVariant = Color(0xFF242D2A),
    onSurfaceVariant = Color(0xFFBFC9C5),
    outline = Color(0xFF89938F),
    outlineVariant = Color(0xFF333D3A),
    error = Color(0xFFF2B8B5),
    inverseSurface = Color(0xFFE2E3E1),
    inverseOnSurface = Color(0xFF191C1B),
    inversePrimary = GmailBlue
)

val AvatarPalette = listOf(
    Color(0xFF1A73E8),
    Color(0xFFD93025),
    Color(0xFF188038),
    Color(0xFFE37400),
    Color(0xFF9334E6),
    Color(0xFF007B83),
    Color(0xFFC2185B),
    Color(0xFF3949AB)
)

// shareStyle corner tokens (single source; values align shareStyle/readme rd scale).
val rd0 = 0.dp; val rd6 = 6.dp; val rd10 = 10.dp; val rd16 = 16.dp
val rd18 = 18.dp; val rd24 = 24.dp; val rd28 = 28.dp; val rd30 = 30.dp
val rdFull = 999.dp
val rdBtn = rdFull; val rdChip = rdFull
val ht44 = 44.dp; val spBar = 8.dp
val JmailShapes = Shapes(
    extraSmall = RoundedCornerShape(rd6), small = RoundedCornerShape(rd10),
    medium = RoundedCornerShape(rd16), large = RoundedCornerShape(rd24),
    extraLarge = RoundedCornerShape(rd28)
)

// Device screen corner radius (dp), captured once at app startup; null = unavailable.
// Single source for large containers: dialog / push card / overlay / sheet (rdSheet=rdDlg=device).
object DeviceCorner { var radiusDp: Float? by mutableStateOf(null) }

@Composable
fun deviceCornerDp() = DeviceCorner.radiusDp?.coerceIn(16f, 36f)?.dp ?: rd28

@Composable
fun jmailDialogShape(): Shape = RoundedCornerShape(deviceCornerDp())

@Composable
fun JmailTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = JmailShapes,
        content = content
    )
}
