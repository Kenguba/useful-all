package asia.jpedu.mail.patterns.style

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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val GmailBlue = Color(0xFF006BFF)
val GmailBlueContainer = Color(0xFFD8E5FF)
val GmailOnBlueContainer = GmailBlue
val GmailRed = Color(0xFFC5221F)
private val LightInk = Color(0xFF191C1F)
private val DarkInk = Color(0xFFE6EAF0)
private val DarkRed = Color(0xFFF28B82)

private val LightColorScheme = lightColorScheme(
    primary = GmailBlue,
    onPrimary = Color.White,
    primaryContainer = GmailBlueContainer,
    onPrimaryContainer = GmailBlue,
    secondary = Color(0xFF535D6B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8E7EF),
    onSecondaryContainer = LightInk,
    tertiary = GmailRed,
    background = Color(0xFFEEEDF3),
    onBackground = LightInk,
    surface = Color(0xFFF9F8FE),
    onSurface = LightInk,
    surfaceVariant = Color(0xFFE8E7EF),
    onSurfaceVariant = Color(0xFF4B525C),
    outline = Color(0xFF747B86),
    outlineVariant = Color(0xFFDDDCE5),
    error = GmailRed,
    errorContainer = Color(0xFFFDECEC),
    onErrorContainer = GmailRed,
    inverseSurface = LightInk,
    inverseOnSurface = Color(0xFFF2F4F7),
    inversePrimary = Color(0xFF8AB9FF)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF246BC8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF18304F),
    onPrimaryContainer = Color(0xFF8AB9FF),
    secondary = Color(0xFFAAB4C2),
    onSecondary = Color(0xFF1B1F26),
    secondaryContainer = Color(0xFF262C36),
    onSecondaryContainer = DarkInk,
    tertiary = DarkRed,
    background = Color(0xFF111418),
    onBackground = DarkInk,
    surface = Color(0xFF1B1F26),
    onSurface = DarkInk,
    surfaceVariant = Color(0xFF262C36),
    onSurfaceVariant = Color(0xFFAAB4C2),
    outline = Color(0xFF858F9E),
    outlineVariant = Color(0xFF333B47),
    error = DarkRed,
    errorContainer = Color(0xFF3E1C1C),
    onErrorContainer = DarkRed,
    inverseSurface = DarkInk,
    inverseOnSurface = LightInk,
    inversePrimary = GmailBlue
)

private val PureBlackColorScheme = DarkColorScheme.copy(
    secondaryContainer = Color(0xFF2C2C2E),
    background = Color.Black,
    surface = Color(0xFF1C1C1E),
    surfaceVariant = Color(0xFF2C2C2E),
    outlineVariant = Color(0xFF38383A)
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
    val fs8: TextUnit = 8.sp,
    val pd2: Dp = 2.dp,
    val bsHint: Float = 0.08f,
    val pd16: Dp = 16.dp,
    val pd24: Dp = 24.dp,
    val mg8: Dp = 8.dp,
    val mg16: Dp = 16.dp,
    val sp6: Dp = 6.dp,
    val spBar: Dp = 8.dp,
    val sp12: Dp = 12.dp,
    val spGrp: Dp = 24.dp,
    val ht44: Dp = 44.dp,
    val slTrack: Dp = 12.dp,
    val slThumb: Dp = 28.dp,
    val bd2: Dp = 2.dp,
    val lightColors: ColorScheme = LightColorScheme,
    val darkColors: ColorScheme = DarkColorScheme,
    val pureBlackColors: ColorScheme = PureBlackColorScheme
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
    pureBlack: Boolean = false,
    style: JmailStylePack = DefaultJmailStyle,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalJmailStyle provides style) {
        MaterialTheme(
            colorScheme = when { pureBlack -> style.pureBlackColors; darkTheme -> style.darkColors; else -> style.lightColors },
            shapes = style.toM3Shapes(),
            content = content
        )
    }
}
