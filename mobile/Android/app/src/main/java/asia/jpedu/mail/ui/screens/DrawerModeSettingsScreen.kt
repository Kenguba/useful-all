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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.roundToInt

// 侧边栏展开方式设置子页:表现层按 jpdict 正本 DrawerStyleSettingsActivity / DrawerPreviewView /
// AppTheme 1:1 复刻(浅色蓝系 + 深色海军蓝/金系、舞台同心环与拖动手势暖光晕、叠层浮动滑块、
// 卡片纵向渐变与选中柔光、缩略图多层渐变、空心圆角三角 CTA 按钮)，并无缝接入 Jmail 的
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
    val thumbFrameStart: Color,
    val thumbFrameEnd: Color,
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
    thumbFrameStart = Color(0xFFD9E4F3),
    thumbFrameEnd = Color(0xFFCBD9EC),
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
    thumbFrameStart = Color(0xFF0E1B2E),
    thumbFrameEnd = Color(0xFF111F31),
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
                    if (maxWidth < 330.dp) {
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
            // 双同心装饰圆环:居中于手机框中心(偏上以避让底部滑块),拖动时内环泛暖金 #FFD187 并轻微外扩。
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glow = dragGlow.value
                val ringCenter = Offset(size.width / 2f, (size.height - 24.dp.toPx()) / 2f)
                val baseRingColor = palette.line.copy(alpha = if (palette.dark) 0.42f else 0.62f)
                val warmRingColor = lerp(baseRingColor, Color(0xFFFFD187).copy(alpha = 0.72f), glow)
                drawCircle(
                    color = baseRingColor,
                    radius = 157.5.dp.toPx(),
                    center = ringCenter,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = warmRingColor,
                    radius = 112.dp.toPx() * (1f + 0.015f * glow),
                    center = ringCenter,
                    style = Stroke(width = (1f + 0.4f * glow).dp.toPx())
                )
            }

            // 左上角 LIVE PREVIEW 标志(20dp, 20dp):r=11dp 光晕 + r=4.5dp 实心点 + 宽字距文案。
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 20.dp, top = 20.dp)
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
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "LIVE PREVIEW",
                    fontSize = 11.sp,
                    letterSpacing = 3.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 居中迷你手机预览场景(为底部浮动滑块留出视觉呼吸间距)。
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 22.dp)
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
    val screenWDp = LocalConfiguration.current.screenWidthDp.coerceAtLeast(1)
    val mini = 160f / screenWDp
    val screenCornerDp = rememberScreenCornerDp()
    val cornerBaseF = if (modeKey == "push") 28f else screenCornerDp.value
    val pageBg = MaterialTheme.colorScheme.background
    Box(
        modifier = Modifier
            .size(172.dp, 162.dp)
            .clip(RoundedCornerShape(29.dp))
            .background(palette.rim),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .size(160.dp, 150.dp)
                .clip(RoundedCornerShape(24.dp))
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
                    PreviewPanelContent(panelWpx = panelWpx, sceneWpx = sceneWpx, travel = travel, mini = mini)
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
                PreviewPageContent()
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
                                            if (dragging) onDragActiveChange(false)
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

@Composable
private fun PreviewPanelContent(
    panelWpx: Float,
    sceneWpx: Float,
    travel: Animatable<Float, *>,
    mini: Float,
    shadowed: Boolean = false,
    panelShape: RoundedCornerShape? = null
) {
    val density = LocalDensity.current
    val panelWdp = with(density) { panelWpx.toDp() }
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
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = (10f * mini + 4f).dp, vertical = 10.dp)
        ) {
            Text(
                text = "Jmail",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            val fractions = listOf(0.82f, 0.68f, 0.76f, 0.58f, 0.66f)
            fractions.forEachIndexed { i, frac ->
                Box(
                    modifier = Modifier
                        .offset {
                            val shift = -(1f - travel.value) * (2f + i * 1.6f) * mini
                            IntOffset(shift.roundToInt(), 0)
                        }
                        .fillMaxWidth(frac)
                        .height(7.dp)
                        .clip(RoundedCornerShape(3.5.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                )
                Spacer(modifier = Modifier.height(7.dp))
            }
        }
    }
}

@Composable
private fun PreviewPageContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.background)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        repeat(5) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.5.dp)
                    .height(19.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(MaterialTheme.colorScheme.surface)
            )
        }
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
                                tint = palette.selectionInk,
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
                lineHeight = 17.sp,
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
