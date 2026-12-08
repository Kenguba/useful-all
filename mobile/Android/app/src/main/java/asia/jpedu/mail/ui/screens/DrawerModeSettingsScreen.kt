package asia.jpedu.mail.ui.screens

import android.os.Build
import android.view.RoundedCorner
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.roundToInt

// 侧边栏展开方式设置子页:表现层按 jpdict 正本 DrawerStyleSettingsActivity / DrawerPreviewView /
// AppTheme 1:1 复刻(浅色蓝系 + 深色海军蓝/金系、舞台同心环与拖动手势暖光晕、叠层浮动滑块、
// 卡片纵向渐变与选中柔光、缩略图多层渐变、空心圆角三角 CTA 按钮)，二轮真 1:1:预览主页内容
// 换回正本森林瀑布场景(代码自绘:森林+水面波纹峰线+萤火虫+时刻色调+「光落林间」文案)，并无缝接入 Jmail 的
// Material 3 13 套主题背景/表面/文字槽位;预览几何保持 Jmail 现行 FollowDrawer 口径
// (缩放 1-0.14×r、圆角设备圆角×r(Push 28dp×r)、mask 0.46×progress)。
// 合入轮:复刻修正版(选中正本蓝 + CTA 正本坐标)与预览圆角同源一并落地;构建序号顺延一格。
// 比例与交互逻辑严守红线:三档统一 0..100 由比例驱动(整页档默认 100、不锁定),默认 overlay/push 90;
// 轨道拖动擦洗预览开合,拇指长按 700ms 后拖动改宽度比例、松手保存;模式与比例即时保存、重启后有效。

// 正本浅色强调蓝(供滑动分界线页 SwipeLineSettingsScreen 复用，签名与值保持不变)。
internal val DrawerAccentBlue = Color(0xFF006BFF)

private data class DrawerSettingsPalette(
    val dark: Boolean,
    val accent: Color,
    val accentInk: Color,
    val selectionBlue: Color,
    val selectionInk: Color,
    val stage: Color,
    val rim: Color,
    val accentPale: Color,
    val line: Color,
    val ctaStart: Color,
    val ctaEnd: Color,
    val cardSelTop: Color,
    val cardSelBottom: Color,
    val cardNormTop: Color,
    val cardNormBottom: Color,
    val thumbRing: Color,
    val menuTop: Color,
    val menuBottom: Color,
    val thumbFrameStart: Color,
    val thumbFrameEnd: Color,
    val thumbFrameStroke: Color,
    val thumbMenu: List<Color>,
    val thumbHome: List<Color>,
    val thumbLines: List<Color>
)

private val LightDrawerPalette = DrawerSettingsPalette(
    dark = false,
    accent = Color(0xFF006BFE),
    accentInk = Color(0xFFFEFEFF),
    selectionBlue = Color(0xFF006BFF),
    selectionInk = Color(0xFF006BFF),
    stage = Color(0xFFF0F5FC),
    rim = Color(0xFFD9E4F3),
    accentPale = Color(0xFFF3F7FF),
    line = Color(0xFFE1E5EB),
    ctaStart = Color(0xFF408FFF),
    ctaEnd = Color(0xFF006BFF),
    cardSelTop = Color(0xFFEAF3FF),
    cardSelBottom = Color(0xFFF5F9FF),
    cardNormTop = Color(0xFFFFFFFF),
    cardNormBottom = Color(0xFFF3F7FC),
    thumbRing = Color(0xFFF9FCFF),
    menuTop = Color(0xFFE9F0FA),
    menuBottom = Color(0xFFDCE7F7),
    thumbFrameStart = Color(0xFFD9E4F3),
    thumbFrameEnd = Color(0xFFCBD9EC),
    thumbFrameStroke = Color(0x408AA3C4),
    thumbMenu = listOf(Color(0xFFE9F0FA), Color(0xFFE2EBF8), Color(0xFFDCE7F7)),
    thumbHome = listOf(Color(0xFFFCFCFC), Color(0xFFEDF1F6), Color(0xFFDCE3ED)),
    thumbLines = listOf(Color(0xFFA4BCDA), Color(0xFF8FAACB))
)

private val DarkDrawerPalette = DrawerSettingsPalette(
    dark = true,
    accent = Color(0xFFFFB51C),
    accentInk = Color(0xFF241500),
    selectionBlue = Color(0xFF246BC8),
    selectionInk = Color(0xFF8AB9FF),
    stage = Color(0xFF253349),
    rim = Color(0xFF091724),
    accentPale = Color(0xFF39404A),
    line = Color(0xFF45536A),
    ctaStart = Color(0xFFFFCE4B),
    ctaEnd = Color(0xFFFFA500),
    cardSelTop = Color(0xFF35455B),
    cardSelBottom = Color(0xFF273449),
    cardNormTop = Color(0xFF2C3B52),
    cardNormBottom = Color(0xFF253148),
    thumbRing = Color(0xFFFFEAB5),
    menuTop = Color(0xFF40516B),
    menuBottom = Color(0xFF293950),
    thumbFrameStart = Color(0xFF0E1B2E),
    thumbFrameEnd = Color(0xFF111F31),
    thumbFrameStroke = Color(0x18BDD3EF),
    thumbMenu = listOf(Color(0xFF536E90), Color(0xFF496080), Color(0xFF435874)),
    thumbHome = listOf(Color(0xFF8B95A2), Color(0xFF6D7785), Color(0xFF5F6975)),
    thumbLines = listOf(Color(0xFFACBFD9), Color(0xFF95ACCB))
)

@Composable
private fun rememberDrawerPalette(): DrawerSettingsPalette {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (dark) DarkDrawerPalette else LightDrawerPalette
}

private data class DrawerModeInfo(
    val key: String,
    val title: String,
    val english: String,
    val description: String,
    val firstTag: String,
    val secondTag: String
)

// 文案逐字对位 jpdict 正本 DrawerStyleSettings.Mode。
private val drawerModeInfos = listOf(
    DrawerModeInfo("full_page", "整页切换", "Full-page", "菜单整页滑入，主页同步右移，如同翻页", "整页横滑", "原版宽度"),
    DrawerModeInfo("overlay", "覆盖展开", "Overlay", "菜单覆盖主页，背景渐暗，轻触空白关闭", "覆盖菜单", "主页静止"),
    DrawerModeInfo("push", "推动页面", "Push", "菜单推动主页右移，右侧在前且无遮罩", "推动主页", "右侧在前")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawerModeSettingsScreen(
    modeKey: String,
    ratios: Map<String, Int>,
    onModeChange: (String) -> Unit,
    onRatioChange: (String, Int) -> Unit,
    onExperience: () -> Unit,
    onBack: () -> Unit
) {
    val palette = rememberDrawerPalette()
    val config = LocalConfiguration.current
    val compactWidth = config.screenWidthDp <= 365
    val selected = drawerModeInfos.firstOrNull { it.key == modeKey } ?: drawerModeInfos[1]
    val ratio = ratios[selected.key] ?: if (selected.key == "full_page") 100 else 90
    var sliderRatio by remember(modeKey) { mutableIntStateOf(ratio) }
    var previewModeKey by remember { mutableStateOf(modeKey) }
    var previewOpen by remember { mutableStateOf(false) }
    val travel = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    // 切模式对正本:先合上预览、换模式、再按原开合状态展开。
    LaunchedEffect(modeKey) {
        if (previewModeKey != modeKey) {
            travel.animateTo(0f, tween(140, easing = FastOutSlowInEasing))
            previewModeKey = modeKey
            if (previewOpen) {
                travel.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                title = { Text("侧边栏展开方式") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp)
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = "动态交互预览",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                DrawerPreviewStage(
                    palette = palette,
                    previewModeKey = previewModeKey,
                    geometryRatio = if (previewModeKey == modeKey) sliderRatio
                    else (ratios[previewModeKey] ?: if (previewModeKey == "full_page") 100 else 90),
                    travel = travel,
                    sliderRatio = sliderRatio,
                    sliderEnabled = previewModeKey == modeKey,
                    onSliderRatioLive = { sliderRatio = it },
                    onSliderRatioSave = { onRatioChange(modeKey, it) },
                    onScrubStart = { scope.launch { travel.stop() } },
                    onScrubTo = { target -> scope.launch { travel.snapTo(target) } },
                    onSliderScrubRelease = { previewOpen = travel.value > 0.5f },
                    onScrubEnd = {
                        val target = if (travel.value > 0.5f) 1f else 0f
                        previewOpen = target == 1f
                        scope.launch {
                            travel.animateTo(target, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
                        }
                    },
                    onTap = {
                        previewOpen = !previewOpen
                        val target = if (previewOpen) 1f else 0f
                        scope.launch {
                            travel.animateTo(target, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
                        }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color(0xFFF9B748), fontSize = 19.sp)) { append("↔") }
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)) {
                            append(" 左右滑动预览 · 长按滑块保存比例")
                        }
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "选择展开方式",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "点击卡片即时切换",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (config.screenWidthDp / config.fontScale.coerceAtLeast(0.5f) < 330f) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            drawerModeInfos.forEach { info ->
                                DrawerModeCard(
                                    palette = palette,
                                    info = info,
                                    checked = info.key == selected.key,
                                    fillHeight = false,
                                    compactThumbnail = compactWidth,
                                    onClick = { onModeChange(info.key) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max)
                        ) {
                            drawerModeInfos.forEach { info ->
                                DrawerModeCard(
                                    palette = palette,
                                    info = info,
                                    checked = info.key == selected.key,
                                    fillHeight = true,
                                    compactThumbnail = compactWidth,
                                    onClick = { onModeChange(info.key) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            // 体验按钮对正本:横向渐变(浅色 #408FFF→#006BFF / 深色 #FFCE4B→#FFA500)、圆角 20dp、
            // 高 52dp、6dp 柔和阴影、空心圆角三角 ActionGlyph(1.5dp) + 12dp 间距 + 居中粗体文案。
            val ctaShape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(52.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = ctaShape,
                        ambientColor = palette.accent.copy(alpha = 0.35f),
                        spotColor = palette.accent.copy(alpha = 0.35f)
                    )
                    .clip(ctaShape)
                    .background(Brush.horizontalGradient(listOf(palette.ctaStart, palette.ctaEnd)))
                    .clickable(onClick = onExperience),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ActionPlayGlyph(tint = palette.accentInk, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "立即体验当前方式",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accentInk
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF22C3A1))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "展开方式与侧栏宽度自动保存 · 重启后仍然有效",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// 正本 ActionGlyph:20dp 内绘 1.5dp 描边空心圆角播放三角。
@Composable
private fun ActionPlayGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.25f, h * 0.15f)
            lineTo(w * 0.85f, h * 0.50f)
            lineTo(w * 0.25f, h * 0.85f)
            close()
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

// ---------------------------------------------------------------------------
// 动态交互预览舞台卡:Box 叠层布局(对正本 DrawerStyleSettingsActivity + DrawerPreviewView)
// 背景双同心圆环(拖动时内环暖金呼吸扩张) + 左上角 LIVE PREVIEW + 居中手机框 + 底部浮动滑块。
// ---------------------------------------------------------------------------

@Composable
private fun DrawerPreviewStage(
    palette: DrawerSettingsPalette,
    previewModeKey: String,
    geometryRatio: Int,
    travel: Animatable<Float, *>,
    sliderRatio: Int,
    sliderEnabled: Boolean,
    onSliderRatioLive: (Int) -> Unit,
    onSliderRatioSave: (Int) -> Unit,
    onScrubStart: () -> Unit,
    onScrubTo: (Float) -> Unit,
    onSliderScrubRelease: () -> Unit,
    onScrubEnd: () -> Unit,
    onTap: () -> Unit
) {
    val config = LocalConfiguration.current
    val stageHeight = when {
        config.screenHeightDp <= 740 -> 242.dp
        config.screenWidthDp <= 365 -> 250.dp
        else -> 258.dp
    }
    val dragGlow = remember { Animatable(0f) }
    var touchAuraPos by remember { mutableStateOf<Offset?>(null) }
    val scope = rememberCoroutineScope()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.stage,
        border = BorderStroke(1.dp, palette.line),
        modifier = Modifier
            .fillMaxWidth()
            .height(stageHeight)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 双同心装饰圆环:圆心=舞台正中(对正本 onDraw),环色 0xC8D2E4、外环 alpha 0x22/内环 0x2E
            // (深色 0x13/0x16),线宽 0.65dp;拖动时内环泛暖金 #FFD187、alpha 渐至 0x48 并外扩 1.5%。
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glow = dragGlow.value
                val ringCenter = Offset(size.width / 2f, size.height / 2f)
                val ringBase = Color(0xFFC8D2E4)
                val outerAlpha = if (palette.dark) 0x13 else 0x22
                val innerBase = if (palette.dark) 0x16 else 0x2E
                val innerAlpha = innerBase + ((0x48 - innerBase) * glow).roundToInt()
                val innerColor = if (glow > 0.01f) Color(0xFFFFD187) else ringBase
                drawCircle(
                    color = ringBase.copy(alpha = outerAlpha / 255f),
                    radius = 157.5.dp.toPx(),
                    center = ringCenter,
                    style = Stroke(width = 0.65.dp.toPx())
                )
                drawCircle(
                    color = innerColor.copy(alpha = innerAlpha / 255f),
                    radius = 112.dp.toPx() * (1f + 0.015f * glow),
                    center = ringCenter,
                    style = Stroke(width = 0.65.dp.toPx())
                )
            }

            // 左上角 LIVE PREVIEW 标志(20dp, 20dp):r=11dp 光晕 + r=4.5dp 实心点 + 宽字距文案。
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 9.dp, top = 9.dp)
            ) {
                Box(
                    modifier = Modifier.size(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(palette.accent.copy(alpha = 0x18 / 255f))
                    )
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(palette.accent)
                    )
                }
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "LIVE PREVIEW",
                    fontSize = 11.sp,
                    letterSpacing = 3.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 迷你手机预览场景:水平居中、顶距舞台顶 36dp(紧凑高 34dp),对正本 onSizeChanged 机身定位。
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = if (config.screenHeightDp <= 740) 28.dp else 30.dp)
            ) {
                DrawerPreviewScene(
                    palette = palette,
                    modeKey = previewModeKey,
                    ratio = geometryRatio,
                    travel = travel,
                    dragGlow = dragGlow,
                    touchAuraPos = touchAuraPos,
                    onTouchAuraChange = { pos -> touchAuraPos = pos },
                    onDragActiveChange = { active ->
                        scope.launch {
                            dragGlow.animateTo(
                                targetValue = if (active) 1f else 0f,
                                animationSpec = tween(if (active) 120 else 200, easing = FastOutSlowInEasing)
                            )
                        }
                    },
                    onScrubStart = onScrubStart,
                    onScrubTo = onScrubTo,
                    onScrubEnd = onScrubEnd,
                    onTap = onTap
                )
            }

            // 底部浮动比例滑块(与舞台叠层融合，不压缩舞台视觉高度)。
            DrawerRatioSlider(
                palette = palette,
                travel = travel,
                sliderRatio = sliderRatio,
                enabled = sliderEnabled,
                onRatioLive = onSliderRatioLive,
                onRatioSave = onSliderRatioSave,
                onScrubStart = onScrubStart,
                onScrubTo = onScrubTo,
                onScrubRelease = onSliderScrubRelease,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

// 预览滑块拇指的统一画法(光晕 + 外环 + 主题色实心圆 + 圆内数值);
// 保留原 5 参签名供滑动分界线页 SwipeLineSettingsScreen 零改动复用。
internal fun DrawScope.drawDrawerSliderThumb(
    center: Offset,
    label: String,
    primary: Color,
    onPrimary: Color,
    textMeasurer: TextMeasurer
) {
    drawDrawerSliderThumbInternal(
        center = center,
        label = label,
        primary = primary,
        onPrimary = onPrimary,
        ringColor = Color.White,
        textMeasurer = textMeasurer
    )
}

private fun DrawScope.drawDrawerSliderThumbInternal(
    center: Offset,
    label: String,
    primary: Color,
    onPrimary: Color,
    ringColor: Color,
    textMeasurer: TextMeasurer
) {
    drawCircle(color = primary.copy(alpha = 0x18 / 255f), radius = 20.dp.toPx(), center = center)
    drawCircle(color = ringColor, radius = 16.dp.toPx(), center = center)
    drawCircle(color = primary, radius = 14.5.dp.toPx(), center = center)
    val style = TextStyle(color = onPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    val measured = textMeasurer.measure(label, style)
    drawText(
        measured,
        topLeft = Offset(center.x - measured.size.width / 2f, center.y - measured.size.height / 2f)
    )
}

// 滑块:轨道填充与右侧百分比 = 预览进度(travel×比例,占舞台宽 %);
// 轨道点按/拖动擦洗进度;拇指长按 700ms 后拖动改比例,松手保存(对正本 RatioSlider 语义，严守红线)。
@Composable
private fun DrawerRatioSlider(
    palette: DrawerSettingsPalette,
    travel: Animatable<Float, *>,
    sliderRatio: Int,
    enabled: Boolean,
    onRatioLive: (Int) -> Unit,
    onRatioSave: (Int) -> Unit,
    onScrubStart: () -> Unit,
    onScrubTo: (Float) -> Unit,
    onScrubRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val primary = palette.accent
    val onPrimary = palette.accentInk
    val ringColor = palette.thumbRing
    val lineColor = palette.line
    val ratioState = rememberUpdatedState(sliderRatio)
    val enabledState = rememberUpdatedState(enabled)
    val textMeasurer = rememberTextMeasurer()
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val leftPx = with(density) { 28.dp.toPx() }
        val rightPx = (widthPx - with(density) { 76.dp.toPx() }).coerceAtLeast(leftPx + 1f)
        val thumbX = leftPx + (rightPx - leftPx) * sliderRatio / 100f
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(leftPx, rightPx) {
                    awaitPointerEventScope {
                        while (true) {
                            val downEvent = awaitPointerEvent()
                            val down = downEvent.changes.firstOrNull { it.changedToDown() } ?: continue
                            if (!enabledState.value) continue
                            val startRatio = ratioState.value
                            val thumbXNow = leftPx + (rightPx - leftPx) * startRatio / 100f
                            val isThumb = abs(down.position.x - thumbXNow) <= with(density) { 20.dp.toPx() }
                            var ratioActive = false
                            var cancelled = false
                            var scrubbing = false
                            if (!isThumb) {
                                scrubbing = true
                                onScrubStart()
                                val p = ((down.position.x - leftPx) / (rightPx - leftPx) * 100f)
                                    .roundToInt().coerceIn(0, 100)
                                if (startRatio > 0) onScrubTo((minOf(p, startRatio).toFloat() / startRatio).coerceIn(0f, 1f))
                            }
                            var lastChange = down
                            var done = false
                            while (!done) {
                                // 拇指长按静止唤醒:未激活时等待包剩余时长超时,满 700ms 无事件也到点激活。
                                val waitMs = if (isThumb && !ratioActive && !cancelled) (700L - (lastChange.uptimeMillis - down.uptimeMillis)).coerceAtLeast(0L) else -1L
                                val event = if (waitMs < 0L) awaitPointerEvent() else withTimeoutOrNull(waitMs) { awaitPointerEvent() }
                                if (event == null) {
                                    if (lastChange.pressed) {
                                        ratioActive = true
                                        onScrubStart()
                                        onScrubTo(1f)
                                    } else done = true
                                    continue
                                }
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                lastChange = change
                                when {
                                    change.changedToUp() -> {
                                        done = true
                                        val heldMs = change.uptimeMillis - down.uptimeMillis
                                        if (ratioActive) {
                                            onRatioSave(ratioState.value)
                                        } else if (isThumb && !cancelled && heldMs >= 700) {
                                            onRatioSave(ratioState.value)
                                        } else if (scrubbing) {
                                            onScrubRelease()
                                        }
                                    }
                                    change.pressed -> {
                                        val moved = abs(change.position.x - down.position.x) > viewConfiguration.touchSlop ||
                                            abs(change.position.y - down.position.y) > viewConfiguration.touchSlop
                                        val heldMs = change.uptimeMillis - down.uptimeMillis
                                        if (isThumb && !ratioActive && !cancelled) {
                                            if (heldMs >= 700) {
                                                ratioActive = true
                                                onScrubStart()
                                                onScrubTo(1f)
                                            } else if (moved) {
                                                cancelled = true
                                            }
                                        }
                                        if (ratioActive) {
                                            change.consume()
                                            val v = ((change.position.x - leftPx) / (rightPx - leftPx) * 100f)
                                                .roundToInt().coerceIn(0, 100)
                                            onRatioLive(v)
                                        } else if (scrubbing) {
                                            change.consume()
                                            val p = ((change.position.x - leftPx) / (rightPx - leftPx) * 100f)
                                                .roundToInt().coerceIn(0, 100)
                                            if (startRatio > 0) {
                                                onScrubTo((minOf(p, startRatio).toFloat() / startRatio).coerceIn(0f, 1f))
                                            }
                                        }
                                    }
                                    else -> done = true
                                }
                            }
                            if (lastChange.pressed.not() && ratioActive.not() && isThumb && cancelled) {
                                onRatioLive(startRatio)
                            }
                        }
                    }
                }
        ) {
            val cy = size.height / 2f
            val progress = travel.value * sliderRatio
            drawLine(
                color = lineColor,
                start = Offset(leftPx, cy),
                end = Offset(rightPx, cy),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = primary,
                start = Offset(leftPx, cy),
                end = Offset(leftPx + (rightPx - leftPx) * progress / 100f, cy),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawDrawerSliderThumbInternal(
                center = Offset(thumbX, cy),
                label = "$sliderRatio",
                primary = primary,
                onPrimary = onPrimary,
                ringColor = ringColor,
                textMeasurer = textMeasurer
            )
        }
        Text(
            text = "${(travel.value * sliderRatio).roundToInt()}%",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = primary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(76.dp)
        )
    }
}

// 与 FollowDrawer.screenCornerDp 同口径:API 31+ 读设备四角物理圆角取最大、夹 0–40dp,
// 读不到(null/0/低版本)回退 25dp;供迷你预览主页卡圆角与真实抽屉同源取值。
@Composable
private fun rememberScreenCornerDp(): Dp {
    val view = LocalView.current
    val density = LocalDensity.current
    return remember(view, density) {
        val radiusPx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val insets = view.rootWindowInsets
            listOf(
                RoundedCorner.POSITION_TOP_LEFT,
                RoundedCorner.POSITION_TOP_RIGHT,
                RoundedCorner.POSITION_BOTTOM_RIGHT,
                RoundedCorner.POSITION_BOTTOM_LEFT
            ).maxOfOrNull { insets?.getRoundedCorner(it)?.radius ?: 0 } ?: 0
        } else {
            0
        }
        if (radiusPx > 0) with(density) { radiusPx.toDp() }.coerceIn(0.dp, 40.dp) else 25.dp
    }
}

// ---------------------------------------------------------------------------
// 迷你场景:迷你面板 + 迷你主页,几何与真实 FollowDrawer 同公式(按迷你尺度缩放):
// 面板宽 = 比例% × 场景宽;openPx = travel × 面板宽;r = openPx / 场景宽;
// 主页缩放 1-0.14×r(FullPage 恒 1)、圆角设备圆角×r(Push 28dp×r)、mask 0.46×travel、面板/主页影 16dp×r。
// 舞台左右拖动擦洗开合(并浮现正本暖金触摸光晕 #FFF2CF/#FFC261)、点按切换开合。
// ---------------------------------------------------------------------------

@Composable
private fun DrawerPreviewScene(
    palette: DrawerSettingsPalette,
    modeKey: String,
    ratio: Int,
    travel: Animatable<Float, *>,
    dragGlow: Animatable<Float, *>,
    touchAuraPos: Offset?,
    onTouchAuraChange: (Offset?) -> Unit,
    onDragActiveChange: (Boolean) -> Unit,
    onScrubStart: () -> Unit,
    onScrubTo: (Float) -> Unit,
    onScrubEnd: () -> Unit,
    onTap: () -> Unit
) {
    val density = LocalDensity.current
    val sceneConfig = LocalConfiguration.current
    val screenWDp = sceneConfig.screenWidthDp.coerceAtLeast(1)
    // 机身尺寸对正本 onSizeChanged:屏高≤740→153×154、屏宽≤365→162×164、其余 174×173;rim 外扩 6dp。
    val innerWDp = when {
        sceneConfig.screenHeightDp <= 740 -> 153.dp
        sceneConfig.screenWidthDp <= 365 -> 162.dp
        else -> 174.dp
    }
    val innerHDp = when {
        sceneConfig.screenHeightDp <= 740 -> 154.dp
        sceneConfig.screenWidthDp <= 365 -> 164.dp
        else -> 173.dp
    }
    val mini = innerWDp.value / screenWDp
    var scrubbing by remember { mutableStateOf(false) }
    val screenCornerDp = rememberScreenCornerDp()
    val cornerBaseF = if (modeKey == "push") 28f else screenCornerDp.value
    val pageBg = MaterialTheme.colorScheme.background
    Box(
        modifier = Modifier
            .size(innerWDp + 12.dp, innerHDp + 12.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(palette.rim),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .size(innerWDp, innerHDp)
                .clip(RoundedCornerShape(23.dp))
                .background(pageBg)
        ) {
            val sceneWpx = constraints.maxWidth.toFloat()
            val sceneHpx = constraints.maxHeight.toFloat()
            val panelWpx = sceneWpx * ratio / 100f
            val panelWdp = with(density) { panelWpx.toDp() }
            val panelShape = RoundedCornerShape(topEnd = (18f * mini).dp, bottomEnd = (18f * mini).dp)

            if (modeKey == "push") {
                // 推动档:面板在下层,沉降几何同正本(-12dp/+10dp/0.958 起步,随 travel 归位)。
                Box(
                    modifier = Modifier
                        .width(panelWdp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val rest = 1f - travel.value
                            translationX = -12.dp.toPx() * mini * rest
                            translationY = 10.dp.toPx() * mini * rest
                            val sc = 1f - 0.042f * rest
                            scaleX = sc
                            scaleY = sc
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                ) {
                    PreviewPanelContent(
                        palette = palette,
                        panelWpx = panelWpx,
                        sceneWpx = sceneWpx,
                        travel = travel,
                        mini = mini
                    )
                }
                // 露出区打底(面板右缘以外),与真实口径同值 0.46×travel。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawPushUnderlay(travel, panelWpx, sceneWpx, sceneHpx)
                )
            }

            // 主页层:位移/缩放/圆角/阴影与真实口径一致。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset {
                        val tx = if (modeKey == "overlay") 0f else travel.value * panelWpx
                        IntOffset(tx.roundToInt(), 0)
                    }
                    .graphicsLayer {
                        val r = if (sceneWpx > 0f) (travel.value * panelWpx / sceneWpx).coerceIn(0f, 1f) else 0f
                        val s = if (modeKey == "overlay") 1f - 0.14f * r else 1f
                        scaleX = s
                        scaleY = s
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        if (modeKey == "push") shadowElevation = 16.dp.toPx() * mini * r
                        shape = RoundedCornerShape((cornerBaseF * mini * r).dp)
                        clip = travel.value > 0f
                    }
                    .then(
                        if (modeKey == "push") {
                            Modifier.drawPushMask(travel)
                        } else {
                            Modifier
                        }
                    )
            ) {
                PreviewWaterfallScene(paused = scrubbing)
            }

            if (modeKey != "push") {
                // scrim:内容之上、面板之下,单层 0.46×travel。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawScrim(travel)
                )
                // 面板:滑入覆盖 + 柔影(16dp×r,影贴在面板本体层上,与真实口径一致)。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset {
                            IntOffset((travel.value * panelWpx - panelWpx).roundToInt(), 0)
                        }
                ) {
                    PreviewPanelContent(
                        palette = palette,
                        panelWpx = panelWpx,
                        sceneWpx = sceneWpx,
                        travel = travel,
                        mini = mini,
                        shadowed = true,
                        panelShape = panelShape
                    )
                }
            }

            // 拖动暖金触摸光晕层(对正本 DrawerPreviewView 拖动反馈 #FFF2CF → #FFC261 → 透明)。
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glow = dragGlow.value
                val pos = touchAuraPos
                if (glow > 0.01f && pos != null) {
                    val auraRadius = 34.dp.toPx() * (0.85f + 0.15f * glow)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFF2CF).copy(alpha = 0.55f * glow),
                                Color(0xFFFFC261).copy(alpha = 0.30f * glow),
                                Color.Transparent
                            ),
                            center = pos,
                            radius = auraRadius
                        ),
                        radius = auraRadius,
                        center = pos
                    )
                }
            }

            // 手势层:左右拖动擦洗、点按切换(事件只在本层处理,不漏给下层)。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(modeKey, panelWpx) {
                        awaitPointerEventScope {
                            while (true) {
                                val downEvent = awaitPointerEvent()
                                val down = downEvent.changes.firstOrNull { it.changedToDown() } ?: continue
                                var dragging = false
                                var upSeen = false
                                while (!upSeen) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    when {
                                        change.changedToUp() -> {
                                            upSeen = true
                                            if (dragging) {
                                                scrubbing = false
                                                onDragActiveChange(false)
                                                onScrubEnd()
                                            } else {
                                                onTap()
                                            }
                                        }
                                        change.pressed -> {
                                            val dxTotal = change.position.x - down.position.x
                                            if (!dragging && abs(dxTotal) > viewConfiguration.touchSlop) {
                                                dragging = true
                                                scrubbing = true
                                                onTouchAuraChange(change.position)
                                                onDragActiveChange(true)
                                                onScrubStart()
                                            }
                                            if (dragging) {
                                                change.consume()
                                                onTouchAuraChange(change.position)
                                                val dx = change.positionChange().x
                                                if (panelWpx > 0f) {
                                                    onScrubTo(
                                                        (travel.value + dx / panelWpx).coerceIn(0f, 1f)
                                                    )
                                                }
                                            }
                                        }
                                        else -> {
                                            upSeen = true
                                            if (dragging) {
                                                scrubbing = false
                                                onDragActiveChange(false)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
            )
        }
    }
}

private fun Modifier.drawPushUnderlay(
    travel: Animatable<Float, *>,
    panelWpx: Float,
    sceneWpx: Float,
    sceneHpx: Float
): Modifier = drawWithContent {
    val openPx = travel.value * panelWpx
    if (openPx < sceneWpx) {
        drawRect(
            color = Color.Black,
            alpha = 0.46f * travel.value,
            topLeft = Offset(openPx, 0f),
            size = Size(sceneWpx - openPx, sceneHpx)
        )
    }
    drawContent()
}

private fun Modifier.drawPushMask(travel: Animatable<Float, *>): Modifier =
    drawWithContent {
        drawContent()
        drawRect(color = Color.Black, alpha = 0.46f * travel.value)
    }

private fun Modifier.drawScrim(travel: Animatable<Float, *>): Modifier =
    drawWithContent {
        drawRect(color = Color.Black, alpha = 0.46f * travel.value)
    }

// 菜单面板内容对正本 drawMenu:渐变底(浅 #E9F0FA→#DCE7F7 / 深 #40516B→#293950,自左上向右下)、
// 标题 12sp 粗于 (12dp, 基线 25dp);5 行:行带 y=高×(0.23+i×0.135)、行高 高×0.105、行底圆角 6dp
// (浅 白 0x70 / 深 0x143F5678)、图标线 7×7dp 于 x=17dp、文字线 x=31dp 高 4dp、
// 宽=面板宽×(0.60/0.60/0.77/0.60/0.66),逐行入场偏移 -(1-travel)×(3+i×2.4)dp×mini。
// 标题名 Jmail 为本 App 同位对应(正本为其应用名 JPDict)。
@Composable
private fun PreviewPanelContent(
    palette: DrawerSettingsPalette,
    panelWpx: Float,
    sceneWpx: Float,
    travel: Animatable<Float, *>,
    mini: Float,
    shadowed: Boolean = false,
    panelShape: RoundedCornerShape? = null
) {
    val density = LocalDensity.current
    val panelWdp = with(density) { panelWpx.toDp() }
    val ink = MaterialTheme.colorScheme.onSurface
    val rowBg = if (palette.dark) Color(0x143F5678) else Color(0x70FFFFFF)
    val chipColor = if (palette.dark) Color(0xFFA4BAD5) else Color(0xFF8FAACB)
    val lineColor = if (palette.dark) Color(0xFF91A9C6) else Color(0xFF95B0D2)
    Box(
        modifier = Modifier
            .width(panelWdp)
            .fillMaxHeight()
            .then(
                if (shadowed && panelShape != null) {
                    Modifier.graphicsLayer {
                        val r = if (sceneWpx > 0f) (travel.value * panelWpx / sceneWpx).coerceIn(0f, 1f) else 0f
                        shadowElevation = 16.dp.toPx() * mini * r
                        shape = panelShape
                        clip = false
                    }
                } else {
                    Modifier
                }
            )
            .background(Brush.linearGradient(listOf(palette.menuTop, palette.menuBottom)))
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val pw = maxWidth
            val ph = maxHeight
            Text(
                text = "Jmail",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ink,
                modifier = Modifier.offset(x = 12.dp, y = 11.dp)
            )
            val fractions = listOf(0.60f, 0.60f, 0.77f, 0.60f, 0.66f)
            fractions.forEachIndexed { i, frac ->
                val shift = -(1f - travel.value) * (3f + i * 2.4f) * mini
                val rowTop = ph * (0.23f + i * 0.135f)
                val rowH = ph * 0.105f
                Box(
                    modifier = Modifier
                        .offset(x = 10.dp + shift.dp, y = rowTop)
                        .width(pw - 20.dp)
                        .height(rowH)
                        .clip(RoundedCornerShape(6.dp))
                        .background(rowBg)
                )
                Box(
                    modifier = Modifier
                        .offset(x = 17.dp + shift.dp, y = rowTop + (rowH - 7.dp) / 2)
                        .size(7.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(chipColor)
                )
                Box(
                    modifier = Modifier
                        .offset(x = 31.dp + shift.dp, y = rowTop + (rowH - 4.dp) / 2)
                        .width((pw * frac - 31.dp).coerceAtLeast(0.dp))
                        .height(4.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(lineColor)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 森林瀑布场景:正本 DrawerWaterfallPreview 的 Compose 代码自绘翻译(无位图素材)。
// 森林层为程序化绘制(纵向渐变 + 林间光束 + 树干剪影 + 林冠层 + 光斑),水面与萤火虫逐参
// 复刻正本:池面波纹峰线 28 条(Rng 90421)、萤火虫 28 只(Rng 88217,含水面倒影)、
// 时刻色调表乘算、30fps 量化时钟、池时 t×0.68;正本逐像素 Noise 池面在 Canvas 无等价物,
// 以基底渐变 + 峰线 + 微光条纹近似(见 DIFF.md A1 标注)。天气雨幕为正本随机项,不复刻。
// ---------------------------------------------------------------------------

private class WfRng(seed: Int) {
    private var seed: Int = seed
    fun next(): Float {
        seed += 0x6D2B79F5
        var t = (seed xor (seed ushr 15)) * (1 or seed)
        t = (t + ((t xor (t ushr 7)) * (61 or t))) xor t
        return ((t xor (t ushr 14)).toLong() and 0xFFFFFFFFL).toFloat() / 4294967296f
    }
}

private fun wfBuildFlies(): List<FloatArray> {
    val random = WfRng(88217)
    val tau = (Math.PI * 2).toFloat()
    return List(28) { i ->
        val f = FloatArray(9)
        if (i < 14) {
            f[0] = (i % 4 - 1.5f) * 112 + (random.next() - 0.5f) * 84
            f[1] = -355 + (i / 4) * 72 + (random.next() - 0.5f) * 48
            f[8] = 1.15f + random.next() * 0.72f
        } else if (i < 22) {
            val band = (i - 14) / 2
            f[0] = (if (i % 2 == 0) -1 else 1) * (86 + band * 28 + (random.next() - 0.5f) * 36)
            f[1] = -122 + band * 40 + (random.next() - 0.5f) * 30
            f[8] = 1.32f + random.next() * 0.76f
        } else {
            f[0] = (if (i % 2 == 0) -1 else 1) * (80 + random.next() * 142)
            f[1] = 42 + random.next() * 64
            f[8] = 1.45f + random.next() * 0.78f
        }
        f[2] = 11 + random.next() * 19
        f[3] = 7 + random.next() * 13
        f[4] = 0.36f + random.next() * 0.44f
        f[5] = 0.30f + random.next() * 0.40f
        f[6] = random.next() * tau
        f[7] = 1.3f + random.next() * 1.4f
        f
    }
}

private fun wfBuildCrests(): List<FloatArray> {
    val random = WfRng(90421)
    return List(28) { i ->
        val lane = i % 5
        val c = FloatArray(6)
        c[0] = when (lane) {
            0 -> -135 + random.next() * 90
            1 -> -55 + (random.next() - 0.5f) * 65
            2 -> -10 + (random.next() - 0.5f) * 85
            3 -> 65 + (random.next() - 0.5f) * 90
            else -> -95 + random.next() * 210
        }
        c[1] = (c[0] + 12) * 0.36f + (random.next() - 0.5f) * 42
        c[2] = random.next()
        c[3] = 0.12f + random.next() * 0.1f
        c[4] = 20 + random.next() * 38
        c[5] = 0.35f + random.next() * 0.6f
        c
    }
}

private fun wfSmooth(a: Float, b: Float, v: Float): Float {
    val t = ((v - a) / (b - a)).coerceIn(0f, 1f)
    return t * t * (3 - 2 * t)
}

// 正本 Weather 时刻色调表(乘算滤色,保森林原色)。
private fun wfTintNow(): Color {
    val hours = intArrayOf(0, 3, 5, 7, 10, 12, 15, 18, 20, 24)
    val filters = arrayOf(
        Color(0xFF515B73), Color(0xFF454D63), Color(0xFF8A95A4), Color(0xFFFFF9F0), Color(0xFFF7F7F7),
        Color(0xFFFFFFFF), Color(0xFFFFFCF8), Color(0xFFD5CDC9), Color(0xFF66718B), Color(0xFF515B73)
    )
    val cal = Calendar.getInstance()
    val hour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60f + cal.get(Calendar.SECOND) / 3600f
    var i = 0
    while (i < hours.size - 2 && hour >= hours[i + 1]) i++
    val t = wfSmooth(hours[i].toFloat(), hours[i + 1].toFloat(), hour)
    return lerp(filters[i], filters[i + 1], t)
}

@Composable
private fun PreviewWaterfallScene(paused: Boolean) {
    val measurer = rememberTextMeasurer()
    val flies = remember { wfBuildFlies() }
    val crests = remember { wfBuildCrests() }
    val tint = remember { wfTintNow() }
    var timeSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(paused) {
        if (!paused) {
            var last = 0L
            while (true) {
                withFrameNanos { now ->
                    if (last != 0L) timeSec += (now - last) / 1_000_000_000f
                    last = now
                }
            }
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val t = floor(timeSec * 30f) / 30f
        val tau = (Math.PI * 2).toFloat()

        // 森林层(设备像素空间):纵向渐变打底 + 光束 + 树干 + 林冠 + 光斑。
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF1C3023), Color(0xFF2F4E36), Color(0xFF49683F), Color(0xFF5D7A46)),
                startY = 0f, endY = h * 0.70f
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, Color(0xFF0E1D13)),
                startY = h * 0.52f, endY = h * 0.70f
            )
        )
        val beamColor = Color(0xFFFFF3C4).copy(alpha = 0.10f)
        listOf(0.18f, 0.38f, 0.58f, 0.80f).forEachIndexed { i, fx ->
            val topX = w * fx
            val beam = Path().apply {
                moveTo(topX, 0f)
                lineTo(topX + w * 0.05f, 0f)
                lineTo(topX + w * (0.16f + i * 0.012f), h * 0.62f)
                lineTo(topX + w * 0.02f, h * 0.62f)
                close()
            }
            drawPath(beam, beamColor)
        }
        val trunkColor = Color(0xFF101F14).copy(alpha = 0.88f)
        listOf(0.06f to 0.045f, 0.26f to 0.030f, 0.47f to 0.055f, 0.68f to 0.034f, 0.86f to 0.048f, 0.97f to 0.026f)
            .forEach { (fx, fw) ->
                drawRect(
                    color = trunkColor,
                    topLeft = Offset(w * fx, 0f),
                    size = Size(w * fw, h * 0.66f)
                )
            }
        val canopy = listOf(
            Color(0xFF24402A), Color(0xFF33582F), Color(0xFF47703A), Color(0xFF5F8542)
        )
        val canopyRng = WfRng(4157)
        for (i in 0 until 46) {
            val cx = canopyRng.next() * w
            val cy = h * (0.36f + canopyRng.next() * 0.28f)
            val r = w * (0.05f + canopyRng.next() * 0.075f)
            drawCircle(
                color = canopy[i % canopy.size].copy(alpha = 0.75f),
                radius = r,
                center = Offset(cx, cy)
            )
        }
        val speckRng = WfRng(90210)
        for (i in 0 until 60) {
            drawCircle(
                color = Color(0xFFD9EC9A).copy(alpha = 0.10f + speckRng.next() * 0.12f),
                radius = 1.1.dp.toPx() * (0.6f + speckRng.next() * 0.9f),
                center = Offset(speckRng.next() * w, h * (0.30f + speckRng.next() * 0.34f))
            )
        }

        // 世界空间:原版 translate(中心)+scale(w/540),池面与萤火虫在此绘制。
        val scale = w / 540f
        val cx = w / 2f
        val cy = h / 2f
        fun dx(x: Float) = cx + x * scale
        fun dy(y: Float) = cy + y * scale
        val bank = 94f
        // 水面基底(原版池色域 rgb(37,79,73) 一带)+ 微光条纹。
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF2E5A50), Color(0xFF254F47), Color(0xFF17332E)),
                startY = dy(bank), endY = h
            ),
            topLeft = Offset(0f, dy(bank)),
            size = Size(w, h - dy(bank))
        )
        val poolT = t * 0.68f
        for (i in 0 until 14) {
            val wy = bank + 12f + i * 13f
            val drift = sin(wy * 0.28f - poolT * 1.8f) * 2.4f
            drawLine(
                color = Color.White.copy(alpha = 0.045f),
                start = Offset(dx(-268f + drift), dy(wy)),
                end = Offset(dx(268f + drift), dy(wy)),
                strokeWidth = 1.4f * scale + 0.5f
            )
        }
        // 波纹峰线 28 条(正本公式)。
        crests.forEachIndexed { i, c ->
            val age = (poolT * c[3] + c[2]) % 1f
            val z = age.toDouble().pow(1.32).toFloat()
            val y = 98f + z * 175f
            val x = c[0] + c[1] * z + sin(age * tau + i) * 9f * z
            val half = c[4] * (0.36f + z * 0.92f)
            val bow = 1f + z * 2.5f
            val alpha = (sin(age * Math.PI.toFloat()) * (0.1f + c[5] * 0.14f) * (1f - z * 0.25f)).coerceIn(0f, 1f)
            val crestColor = if (c[5] > 0.68f) Color(206, 236, 228) else Color(116, 178, 168)
            val path = Path().apply {
                moveTo(dx(x - half), dy(y - bow * 0.35f))
                cubicTo(
                    dx(x - half * 0.3f), dy(y + bow),
                    dx(x + half * 0.3f), dy(y + bow),
                    dx(x + half), dy(y - bow * 0.35f)
                )
            }
            drawPath(
                path = path,
                color = crestColor.copy(alpha = alpha),
                style = Stroke(width = (0.6f + z * 1.1f) * scale + 0.4f, cap = StrokeCap.Round)
            )
        }

        // 时刻色调乘算(原版在池面之后、萤火虫之前)。
        drawRect(color = tint, blendMode = BlendMode.Multiply)

        // 萤火虫 28 只(正本公式 + 双色精灵径向渐变 + 水面倒影)。
        val spriteOuter = listOf(Color(132, 228, 42), Color(218, 172, 38))
        val spriteMid = listOf(Color(188, 244, 88), Color(242, 212, 88))
        val spriteCore = listOf(Color(222, 250, 138), Color(250, 232, 142))
        flies.forEachIndexed { i, f ->
            val x = f[0] + sin(t * f[4] + f[6]) * f[2] + cos(t * 0.28f + f[6] * 1.7f) * f[2] * 0.4f
            val y = f[1] + cos(t * f[5] + f[6]) * f[3] + sin(t * 0.22f + f[6] * 2.1f) * f[3] * 0.4f
            val glow = 0.24f + 0.54f * (0.5f + 0.5f * sin(t * f[7] + f[6])).toDouble().pow(1.45).toFloat()
            val r = f[8] * (4.2f + glow * 2f)
            val si = i % 2
            val haloAlpha = minOf(0.64f, glow * 0.78f)
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to spriteCore[si].copy(alpha = haloAlpha),
                        0.45f to spriteMid[si].copy(alpha = haloAlpha * 0.55f),
                        1f to spriteOuter[si].copy(alpha = 0f)
                    ),
                    center = Offset(dx(x), dy(y)),
                    radius = r * scale
                ),
                radius = r * scale,
                center = Offset(dx(x), dy(y)),
                blendMode = BlendMode.Plus
            )
            drawCircle(
                color = (if (si == 0) Color(0xFFD2F67A) else Color(0xFFF6DE7E))
                    .copy(alpha = minOf(0.36f, glow * 0.42f) * 0.82f),
                radius = f[8] * (0.38f + glow * 0.14f) * scale,
                center = Offset(dx(x), dy(y)),
                blendMode = BlendMode.Plus
            )
            if (y > 36f && y < 124f) {
                val ry = if (y < 94f) 95f + (94f - y) * 0.5f else y + 6f
                val shift = sin(t * 3.1f + i * 1.9f) * 2.2f
                val rx = f[8] * (3.2f + glow * 1.5f)
                val rh = f[8] * (0.95f + glow * 0.42f)
                drawOval(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0f to spriteCore[si].copy(alpha = minOf(0.2f, glow * 0.22f)),
                            1f to spriteOuter[si].copy(alpha = 0f)
                        ),
                        center = Offset(dx(x + shift), dy(ry)),
                        radius = rx * scale
                    ),
                    topLeft = Offset(dx(x + shift) - rx * scale, dy(ry) - rh * scale),
                    size = Size(rx * scale * 2f, rh * scale * 2f),
                    blendMode = BlendMode.Plus
                )
            }
        }

        // 文案(正本 drawPage:9sp 粗白字 + 阴影,基线 高×0.42+字号,第二行 +1.3 倍字号,x=10dp)。
        val textStyle = TextStyle(
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            shadow = Shadow(color = Color(0x990B2125), offset = Offset(0f, 1.dp.toPx()), blurRadius = 4.dp.toPx())
        )
        val line1 = measurer.measure("光落林间", textStyle)
        val line2 = measurer.measure("开启今日学习", textStyle)
        val textX = 10.dp.toPx()
        val baseY = h * 0.42f
        drawText(line1, topLeft = Offset(textX, baseY))
        drawText(line2, topLeft = Offset(textX, baseY + line1.size.height * 1.3f))
    }
}

// ---------------------------------------------------------------------------
// 模式卡:纵向渐变面板 + 选中外发光 + 缩略图(固定露出 20%,对正本 drawThumbnail) +
// 标题/对勾 + 英文名 + 三行说明 + 两枚标签;选中态描边与标签高亮(正本蓝 #006BFF / 深色 #246BC8)。
// ---------------------------------------------------------------------------

@Composable
private fun DrawerModeCard(
    palette: DrawerSettingsPalette,
    info: DrawerModeInfo,
    checked: Boolean,
    fillHeight: Boolean,
    compactThumbnail: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val descDensity = LocalDensity.current
    val descLineHeight = with(descDensity) { (12.sp.toPx() + 2.dp.toPx()).toSp() }
    val cardShape = RoundedCornerShape(22.dp)
    val cardGradient = if (checked) {
        Brush.verticalGradient(listOf(palette.cardSelTop, palette.cardSelBottom))
    } else {
        Brush.verticalGradient(listOf(palette.cardNormTop, palette.cardNormBottom))
    }
    Surface(
        shape = cardShape,
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (checked) palette.selectionBlue else palette.line
        ),
        modifier = modifier
            .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
            .then(
                if (checked) {
                    Modifier.shadow(
                        elevation = 3.dp,
                        shape = cardShape,
                        ambientColor = palette.selectionBlue.copy(alpha = 0x65 / 255f),
                        spotColor = palette.selectionBlue.copy(alpha = 0x65 / 255f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(cardShape)
            .background(cardGradient)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
                .padding(horizontal = 9.dp, vertical = 10.dp)
        ) {
            DrawerModeThumbnail(
                palette = palette,
                modeKey = info.key,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compactThumbnail) 59.dp else 64.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = info.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (checked) {
                    Surface(
                        shape = CircleShape,
                        color = palette.accentPale,
                        border = BorderStroke(1.dp, palette.selectionBlue),
                        modifier = Modifier.size(19.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = palette.selectionBlue,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(19.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = info.english,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = info.description,
                fontSize = 12.sp,
                lineHeight = descLineHeight,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 3,
                modifier = if (fillHeight) Modifier.weight(1f) else Modifier
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                DrawerModeTag(palette = palette, text = info.firstTag, checked = checked)
                DrawerModeTag(palette = palette, text = info.secondTag, checked = checked)
            }
        }
    }
}

@Composable
private fun DrawerModeTag(palette: DrawerSettingsPalette, text: String, checked: Boolean) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = if (checked) palette.accentPale else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (checked) palette.selectionBlue.copy(alpha = 0.5f) else palette.line
        )
    ) {
        Text(
            text = text,
            fontSize = 9.sp,
            maxLines = 1,
            color = if (checked) palette.selectionBlue else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
        )
    }
}

// 缩略图:外框圆角 11dp、内框 7dp;外框/菜单/主页/横线渐变逐色对位正本 drawThumbnail,固定露出 20%。
@Composable
private fun DrawerModeThumbnail(
    palette: DrawerSettingsPalette,
    modeKey: String,
    modifier: Modifier = Modifier
) {
    val frameBrush = Brush.verticalGradient(listOf(palette.thumbFrameStart, palette.thumbFrameEnd))
    val menuBrush = Brush.verticalGradient(palette.thumbMenu)
    val homeBrush = Brush.verticalGradient(palette.thumbHome)
    val lineBrush = Brush.horizontalGradient(palette.thumbLines)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(frameBrush)
            .border(BorderStroke(1.dp, palette.thumbFrameStroke), RoundedCornerShape(11.dp))
            .padding(6.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(7.dp))
                .background(homeBrush)
        ) {
            val w = maxWidth
            val reveal = w * 0.2f
            if (modeKey == "push") {
                // 菜单在下层全幅,主页卡被推到右侧只露 20%。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(menuBrush)
                ) {
                    ThumbnailMenuLines(lineBrush = lineBrush, startPad = 13.dp, modifier = Modifier.fillMaxSize())
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = w * 0.8f)
                        .graphicsLayer {
                            shadowElevation = 8.dp.toPx()
                            shape = RoundedCornerShape(6.dp)
                            clip = false
                        }
                        .background(homeBrush, RoundedCornerShape(6.dp))
                )
            } else {
                // 主页在下层全幅;菜单自左滑入,右侧露 20% 主页。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = -reveal)
                        .then(
                            if (modeKey == "overlay") {
                                Modifier.graphicsLayer {
                                    shadowElevation = 8.dp.toPx()
                                    shape = RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp)
                                    clip = false
                                }
                            } else {
                                Modifier
                            }
                        )
                        .background(
                            menuBrush,
                            if (modeKey == "full_page") RoundedCornerShape(0.dp) else RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp)
                        )
                ) {
                    ThumbnailMenuLines(lineBrush = lineBrush, startPad = 13.dp + reveal, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
private fun ThumbnailMenuLines(lineBrush: Brush, startPad: Dp, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(start = startPad, end = 8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        listOf(0.64f, 0.55f, 0.47f).forEach { frac ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(frac)
                    .height(5.dp)
                    .clip(RoundedCornerShape(2.5.dp))
                    .background(lineBrush)
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
