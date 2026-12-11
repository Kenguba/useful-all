package asia.jpedu.mail.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val GmailBlue = Color(0xFF0B6B53)
val GmailBlueContainer = Color(0xFFC2ECE1)
val GmailOnBlueContainer = Color(0xFF002019)
val GmailRed = Color(0xFFC5221F)
// 语义色单点令牌：左滑/星标/存储告警只收令牌不改色值，深浅三态共用
val SwipeReadGreen = Color(0xFF316A35)
val SwipeDeleteRed = Color(0xFFD93025)
val SwipeDeleteRedDark = Color(0xFFB3261E)
val StarYellow = Color(0xFFF4B400)
val StorageWarnOrange = Color(0xFFE37400)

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

// shareStyle 策略模式风格包：字段全家一致，换主题只换令牌包，全 App 跟随
@Immutable
data class JmailStylePack(
    val rd6: Dp = 6.dp,
    val rd10: Dp = 10.dp,
    val rd12: Dp = 12.dp,
    val rd16: Dp = 16.dp,
    val rd18: Dp = 18.dp,
    val rd24: Dp = 24.dp,
    val rd28: Dp = 28.dp,
    val rd30: Dp = 30.dp,
    val rdFull: Shape = CircleShape,
    val pd16: Dp = 16.dp,
    val pd24: Dp = 24.dp,
    val mg8: Dp = 8.dp,
    val mg16: Dp = 16.dp,
    val sp6: Dp = 6.dp,
    val spBar: Dp = 8.dp,
    val sp12: Dp = 12.dp,
    val spGrp: Dp = 24.dp,
    val ht44: Dp = 44.dp,
    val lightColors: ColorScheme = LightColorScheme,
    val darkColors: ColorScheme = DarkColorScheme
) {
    val sRd6 = RoundedCornerShape(rd6)
    val sRd10 = RoundedCornerShape(rd10)
    val sRd12 = RoundedCornerShape(rd12)
    val sRd16 = RoundedCornerShape(rd16)
    val sRd18 = RoundedCornerShape(rd18)
    val sRd24 = RoundedCornerShape(rd24)
    val sRd28 = RoundedCornerShape(rd28)
    val sRd30 = RoundedCornerShape(rd30)
    val rdBtn get() = rd16
    val rdDlg get() = rd28
    val rdSheet get() = rd30
    val sRdBtn get() = sRd16
    val sRdChip get() = rdFull
    val sRdDlg get() = sRd28
    val sRdSheet get() = sRd30
    val mgSnackTop get() = mg16
    val mgSnackBottom get() = mg8
    val mgSnackH get() = mg16
    fun toM3Shapes() = Shapes(extraSmall = sRd6, small = sRd10, medium = sRd16, large = sRd24, extraLarge = sRd28)
}

val DefaultJmailStyle = JmailStylePack()
val LocalJmailStyle = staticCompositionLocalOf { DefaultJmailStyle }

object JmailTokens {
    val current: JmailStylePack @Composable @ReadOnlyComposable get() = LocalJmailStyle.current
}

// 设备屏幕圆角单点缓存（启动采一次，全 App 弹窗与大容器共用）
object DeviceCorner { var radiusDp: Float? by mutableStateOf(null) }

@Composable
fun deviceCornerDp(max: Dp = 40.dp): Dp =
    DeviceCorner.radiusDp?.dp?.coerceIn(4.dp, max) ?: LocalJmailStyle.current.rdDlg

@Composable
fun jmailDialogShape(): Shape = RoundedCornerShape(deviceCornerDp(36.dp))

@Composable
fun JmailTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    style: JmailStylePack = DefaultJmailStyle,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalJmailStyle provides style) {
        MaterialTheme(
            colorScheme = if (darkTheme) style.darkColors else style.lightColors,
            shapes = style.toM3Shapes(),
            content = content
        )
    }
}
