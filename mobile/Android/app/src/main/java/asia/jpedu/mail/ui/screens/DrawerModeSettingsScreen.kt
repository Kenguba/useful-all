package asia.jpedu.mail.ui.screens

// 侧边栏模式页:三轮 1:1 全修落地(森林原版位图/Noise 池面/正本手势物理与弹簧/固定色板/雨幕与缩略图细节)

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.os.Build
import android.provider.Settings
import android.view.RoundedCorner
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.focusable
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import asia.jpedu.mail.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.roundToInt

// 侧边栏模式设置子页:表现层按 jpdict 正本 DrawerStyleSettingsActivity / DrawerPreviewView /
// DrawerWaterfallPreview / DrawerMotionController / AppTheme 1:1 复刻,三轮全修:标题栏 48dp 自绘
// (返回热区 44dp 内 22dp 箭头、标题 17sp 粗体、与页底同色无分隔),页底与文字改回正本固定色板
// (浅 PAGE #F2F2F2·INK #171819·MUTED #73777A,深 #171E2B·#EDF2FA·#ACB9CD,不随 13 套主题槽位),
// 预览森林层改用正本位图 drawer_preview_forest 居中裁切、池面逐像素 Noise 渲染、萤火虫精灵位图,
// 预览手势物理对正本(橡皮筋越界、95ms 指速采样三段落点、ω=26/ζ=0.87 弹簧、130ms smoothstep 合上、
// 点已选卡重播、手势层铺满舞台、滑块 SeekBar 语义与键盘步进);预览几何保持 Jmail 现行 FollowDrawer 口径
// (缩放 1-0.14×r、圆角设备圆角×r(Push 28dp×r)、mask 0.4×progress)。
// 合入轮:复刻修正版(选中正本蓝 + CTA 正本坐标)与预览圆角同源一并落地;构建序号顺延一格。
// 比例与交互逻辑严守红线:三档统一 0..100 由比例驱动(整页档默认 100、不锁定),默认 overlay/push 90;
// 轨道拖动擦洗预览开合,拇指长按 700ms 后拖动改宽度比例、松手保存;模式与比例即时保存、重启后有效。

// 正本浅色强调蓝(供滑动分界线页 SwipeLineSettingsScreen 复用，签名与值保持不变)。
internal val DrawerAccentBlue = Color(0xFF006BFF)

private data class DrawerSettingsPalette(
    val dark: Boolean,
    val page: Color,
    val ink: Color,
    val muted: Color,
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
    page = Color(0xFFF2F2F2),
    ink = Color(0xFF171819),
    muted = Color(0xFF73777A),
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
    page = Color(0xFF171E2B),
    ink = Color(0xFFEDF2FA),
    muted = Color(0xFFACB9CD),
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

// 文案逐字对位 jpdict 正本 DrawerModeSettings.Mode。
private val drawerModeInfos = listOf(
    DrawerModeInfo("full_page", "整页切换", "Full-page", "菜单整页滑入，主页同步右移，如同翻页", "整页横滑", "原版宽度"),
    DrawerModeInfo("overlay", "覆盖展开", "Overlay", "菜单覆盖主页，背景渐暗，轻触空白关闭", "覆盖菜单", "主页静止"),
    DrawerModeInfo("push", "推动页面", "Push", "菜单推动主页右移，右侧在前且无遮罩", "推动主页", "右侧在前")
)

// 正本合上曲线:130ms smoothstep(t²(3−2t)),对 DrawerMotionController.closeThen。
private val SmoothStepEasing = Easing { fraction -> fraction * fraction * (3f - 2f * fraction) }

// 正本预览弹簧:ω=26、ζ=0.87(stiffness = ω² = 676),收敛阈值同正本 Spring.step。
private fun previewSpringSpec() = spring<Float>(
    dampingRatio = 0.87f,
    stiffness = 676f,
    visibilityThreshold = 0.0015f
)

// 正本 animationsEnabled:系统动画时长缩放为 0 时全部动画瞬时到位。
private fun drawerAnimationsEnabled(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f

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
    val context = LocalContext.current
    val compactWidth = config.screenWidthDp <= 365
    val selected = drawerModeInfos.firstOrNull { it.key == modeKey } ?: drawerModeInfos[1]
    var previewModeKey by remember { mutableStateOf(modeKey) }
    var previewOpen by remember { mutableStateOf(false) }
    var motionRunning by remember { mutableStateOf(false) }
    val travel = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var travelJob by remember { mutableStateOf<Job?>(null) }
    var seqJob by remember { mutableStateOf<Job?>(null) }
    var seqClosing by remember { mutableStateOf(false) }
    var seqTarget by remember { mutableStateOf(modeKey) }

    fun animateTravel(target: Float, initialVelocity: Float? = null) {
        seqJob?.cancel(); seqJob = null; seqClosing = false
        travelJob?.cancel()
        if (!drawerAnimationsEnabled(context)) {
            travelJob = scope.launch { travel.snapTo(target) }
            return
        }
        travelJob = scope.launch {
            motionRunning = true
            try {
                travel.animateTo(
                    targetValue = target,
                    animationSpec = previewSpringSpec(),
                    initialVelocity = initialVelocity ?: travel.velocity
                )
            } finally {
                motionRunning = false
            }
        }
    }

    // 切模式对正本 closeThen:130ms smoothstep 合上 → 换模式 → 按原开合状态弹簧展开;
    // 点已选中的卡同样重播(正本 select 无条件走 animate 路径)。
    fun startModeSequence(targetKey: String) {
        seqTarget = targetKey
        travelJob?.cancel()
        seqJob?.cancel()
        if (!drawerAnimationsEnabled(context)) {
            seqJob = scope.launch {
                travel.snapTo(0f)
                previewModeKey = targetKey
                if (previewOpen) travel.snapTo(1f)
            }
            return
        }
        seqJob = scope.launch {
            seqClosing = true
            motionRunning = true
            try {
                travel.animateTo(0f, tween(130, easing = SmoothStepEasing))
                previewModeKey = targetKey
                seqClosing = false
                if (previewOpen) {
                    travel.animateTo(1f, previewSpringSpec())
                }
            } finally {
                seqClosing = false
                motionRunning = false
            }
        }
    }

    // 手势按下时若正处合上阶段,先把待执行的换模式立即落实(对正本 modeChange 在 ACTION_DOWN 执行)。
    fun flushModeSequence() {
        if (seqClosing) {
            seqJob?.cancel()
            seqClosing = false
            motionRunning = false
            scope.launch { travel.snapTo(0f) }
            previewModeKey = seqTarget
            if (previewOpen) animateTravel(1f)
        }
    }

    fun stopTravel() {
        travelJob?.cancel()
        scope.launch { travel.stop() }
        motionRunning = false
    }

    // 外部 modeKey 变化(非本页点击)时同步预览模式,不播动画。
    LaunchedEffect(modeKey) {
        if (modeKey != seqTarget && modeKey != previewModeKey) {
            previewModeKey = modeKey
            seqTarget = modeKey
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.page)
    ) {
        // 标题栏对正本 createPage:高 48dp、与页底同色无分隔线;返回热区 44×44dp、内 22dp 自绘箭头;
        // 标题 17sp 粗体、左距 6dp。
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(start = 6.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val arrow = Path().apply {
                        moveTo(size.width * 0.66f, size.height * 0.16f)
                        lineTo(size.width * 0.32f, size.height * 0.50f)
                        lineTo(size.width * 0.66f, size.height * 0.84f)
                    }
                    drawPath(
                        path = arrow,
                        color = palette.ink,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
            Text(
                text = "侧边栏模式",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.ink,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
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
                color = palette.ink
            )
            Spacer(modifier = Modifier.height(12.dp))
            DrawerPreviewStage(
                palette = palette,
                previewModeKey = previewModeKey,
                currentModeKey = modeKey,
                ratios = ratios,
                travel = travel,
                motionRunning = motionRunning,
                onSliderRatioSave = { key, value -> onRatioChange(key, value) },
                onSliderScrubRelease = { previewOpen = travel.value > 0.5f },
                onGestureDown = { ratioNow ->
                    flushModeSequence()
                    if (ratioNow > 0) stopTravel()
                },
                onScrubStart = {
                    seqJob?.cancel(); seqJob = null; seqClosing = false
                    stopTravel()
                },
                onScrubTo = { target -> scope.launch { travel.snapTo(target) } },
                onScrubRelease = { openTarget, velocity ->
                    previewOpen = openTarget
                    animateTravel(if (openTarget) 1f else 0f, velocity)
                },
                onScrubCancel = { startValue ->
                    previewOpen = startValue > 0.5f
                    animateTravel(startValue)
                },
                onTapToggle = { ratioNow ->
                    previewOpen = !previewOpen && ratioNow > 0
                    val target = if (previewOpen) 1f else 0f
                    val velocity = if (travel.velocity != 0f) travel.velocity
                    else if (previewOpen) 0.8f else -0.8f
                    animateTravel(target, velocity)
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFFF9B748), fontSize = 19.sp)) { append("↔") }
                    withStyle(SpanStyle(color = palette.muted, fontSize = 12.sp)) {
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
                    color = palette.ink,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "点击卡片即时切换",
                    fontSize = 12.sp,
                    color = palette.muted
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
                                onClick = {
                                    startModeSequence(info.key)
                                    onModeChange(info.key)
                                },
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
                                onClick = {
                                    startModeSequence(info.key)
                                    onModeChange(info.key)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        // 正本 CTA 上边距 10dp(滚动区底缘与按钮之间的固定间隔)。
        Spacer(modifier = Modifier.height(10.dp))
        // 体验按钮对正本:斜向渐变(浅色 #408FFF→#006BFF / 深色 #FFCE4B→#FFA500)、圆角 20dp、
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
                    ambientColor = palette.selectionBlue.copy(alpha = 0.35f),
                    spotColor = palette.selectionBlue.copy(alpha = 0.35f)
                )
                .clip(ctaShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(palette.ctaStart, palette.ctaEnd),
                        start = Offset.Zero,
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = Color.Black.copy(alpha = 0x26 / 255f)),
                    onClick = onExperience
                ),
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
        // 底部说明对正本:整行居中文字,首字「●」绿色 + 两个空格 + 正文(正本 Spannable 同构)。
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = Color(0xFF22C3A1))) { append("●") }
                withStyle(SpanStyle(color = palette.muted)) {
                    append("  展开方式与侧栏宽度自动保存 · 重启后仍然有效")
                }
            },
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 12.dp)
        )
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
// 动态交互预览舞台卡:Box 叠层布局(对正本 DrawerModeSettingsActivity + DrawerPreviewView)
// 背景双同心圆环(内环辉光由开合进度推导) + 触摸光晕双层 + 左上角 LIVE PREVIEW + 居中手机框 +
// 铺满舞台的手势层 + 底部浮动滑块。
// ---------------------------------------------------------------------------

@Composable
private fun DrawerPreviewStage(
    palette: DrawerSettingsPalette,
    previewModeKey: String,
    currentModeKey: String,
    ratios: Map<String, Int>,
    travel: Animatable<Float, *>,
    motionRunning: Boolean,
    onSliderRatioSave: (String, Int) -> Unit,
    onSliderScrubRelease: () -> Unit,
    onGestureDown: (Int) -> Unit,
    onScrubStart: () -> Unit,
    onScrubTo: (Float) -> Unit,
    onScrubRelease: (Boolean, Float) -> Unit,
    onScrubCancel: (Float) -> Unit,
    onTapToggle: (Int) -> Unit
) {
    // 滑块比例状态收窄在舞台内(原在页面层):拖拇指改比例时只重组舞台子树,
    // 页面标题/模式卡/CTA 不再随每次移动重组。初值与重置键同原口径(按当前模式键)。
    var sliderRatio by remember(currentModeKey) {
        mutableIntStateOf(ratios[currentModeKey] ?: if (currentModeKey == "full_page") 100 else 90)
    }
    val previewRatio = ratios[previewModeKey] ?: if (previewModeKey == "full_page") 100 else 90
    // 预览几何比例:当前模式跟随滑块实时值(正本 slider update 即时 show),其余模式用已存比例。
    val geometryRatio = if (previewModeKey == currentModeKey) sliderRatio else previewRatio
    val sliderEnabled = previewModeKey == currentModeKey
    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val stageHeight = when {
        config.screenHeightDp <= 740 -> 242.dp
        config.screenWidthDp <= 365 -> 250.dp
        else -> 258.dp
    }
    // 机身外形对正本 onSizeChanged:宽高三档(屏高≤740→153×154、屏宽≤365→162×164、其余 174×173),
    // rim 外缘顶距舞台顶 34/36dp(缘线再外扩 1dp,故容器顶距 33/35dp)。
    val outerWDp = when {
        config.screenHeightDp <= 740 -> 153.dp
        config.screenWidthDp <= 365 -> 162.dp
        else -> 174.dp
    }
    val outerHDp = when {
        config.screenHeightDp <= 740 -> 154.dp
        config.screenWidthDp <= 365 -> 164.dp
        else -> 173.dp
    }
    val phoneTop = if (config.screenHeightDp <= 740) 33.dp else 35.dp
    var touching by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var auraPos by remember { mutableStateOf<Offset?>(null) }
    var aura by remember { mutableFloatStateOf(0f) }
    // 触摸光晕量对正本 aura:拖动中以 160ms 全程速率升至 1,离手以同速率回落(线性趋近)。
    LaunchedEffect(dragging) {
        val target = if (dragging) 1f else 0f
        val duration = (abs(target - aura) * 160f).roundToInt()
        if (duration <= 0) {
            aura = target
        } else {
            Animatable(aura).animateTo(target, tween(duration, easing = LinearEasing)) { aura = value }
        }
    }
    val panelWpx = with(density) { (outerWDp - 12.dp).toPx() } * geometryRatio / 100f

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
            // (深色 0x13/0x16),线宽 0.65dp;内环辉光对正本公式:拖动中由开合进度推导
            // glow = clamp((progress − 0.5) × 12.5, 0, 1),过半才渐起,环色转暖金 #FFD187、alpha 至 0x48、
            // 半径外扩 1.5%,并带 12dp×glow 暖金辉光层(0x44FFB947,多层圆近似模糊)。
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glow = if (dragging) ((travel.value - 0.5f) * 12.5f).coerceIn(0f, 1f) else 0f
                val ringCenter = Offset(size.width / 2f, size.height / 2f)
                val ringBase = Color(0xFFC8D2E4)
                val outerAlpha = if (palette.dark) 0x13 else 0x22
                val innerBase = if (palette.dark) 0x16 else 0x2E
                val innerAlpha = innerBase + ((0x48 - innerBase) * glow).roundToInt()
                val innerColor = if (glow > 0f) Color(0xFFFFD187) else ringBase
                val innerRadius = 112.dp.toPx() * (1f + 0.015f * glow)
                drawCircle(
                    color = ringBase.copy(alpha = outerAlpha / 255f),
                    radius = 157.5.dp.toPx(),
                    center = ringCenter,
                    style = Stroke(width = 0.65.dp.toPx())
                )
                if (glow > 0f) {
                    drawCircle(
                        color = Color(0x44FFB947).copy(alpha = (0x44 / 255f) * glow),
                        radius = innerRadius + 6.dp.toPx() * glow,
                        center = ringCenter
                    )
                }
                drawCircle(
                    color = innerColor.copy(alpha = innerAlpha / 255f),
                    radius = innerRadius,
                    center = ringCenter,
                    style = Stroke(width = 0.65.dp.toPx())
                )
            }

            // 触摸光晕后层(对正本 cardAura:触点为心、75.6dp 径向渐变 0x2AF5B446→透明,画圆 105dp),
            // 位于手机框之后。
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pos = auraPos
                if (aura > 0f && pos != null) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0f to Color(0x2AF5B446),
                                0.72f to Color.Transparent,
                                1f to Color.Transparent
                            ),
                            center = pos,
                            radius = 105.dp.toPx()
                        ),
                        radius = 105.dp.toPx(),
                        center = pos,
                        alpha = aura
                    )
                }
            }

            // 左上角 LIVE PREVIEW 标志(对正本 drawText:圆心 (20dp,20dp)、晕 r11dp、芯 r4.5dp;
            // 文案为字面量带空格串、基线锚 24dp、x=36dp)。
            Box(modifier = Modifier.align(Alignment.TopStart)) {
                Box(
                    modifier = Modifier
                        .offset(x = 9.dp, y = 9.dp)
                        .size(22.dp),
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
                Text(
                    text = "L I V E  P R E V I E W",
                    // 正本画布文字字号按 density(11dp)非 sp,不随字体缩放变。
                    fontSize = with(density) { 11.dp.toSp() },
                    color = palette.muted,
                    modifier = Modifier
                        .offset(x = 36.dp)
                        .paddingFromBaseline(top = 24.dp)
                )
            }

            // 迷你手机预览场景:水平居中,rim 外缘顶距舞台顶 34/36dp。
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = phoneTop)
            ) {
                DrawerPreviewScene(
                    palette = palette,
                    modeKey = previewModeKey,
                    ratio = geometryRatio,
                    travel = travel,
                    outerWDp = outerWDp,
                    outerHDp = outerHDp,
                    paused = touching || motionRunning
                )
            }

            // 触摸光晕前层(对正本 createTouchAura 位图分层:122dp 域内淡金填充、描边环 + 暖金辉光、
            // 径向渐变面与核心点;整体 alpha = aura × 0.85),位于手机框之前、手势层之后绘制不挡触摸。
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pos = auraPos
                if (aura > 0f && pos != null) {
                    val a = aura * 0.85f
                    drawCircle(color = Color(0x0BFFC261), radius = 35.5.dp.toPx(), center = pos, alpha = a)
                    drawCircle(
                        color = Color(0x4CFFC261),
                        radius = 25.dp.toPx() + 10.dp.toPx(),
                        center = pos,
                        alpha = a * 0.35f
                    )
                    drawCircle(
                        color = Color(0x7CF9C06A),
                        radius = 25.dp.toPx(),
                        center = pos,
                        style = Stroke(width = 1.dp.toPx()),
                        alpha = a
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0f to Color(0x2BFFD77D),
                                0.7f to Color.Transparent,
                                1f to Color.Transparent
                            ),
                            center = pos,
                            radius = 25.5.dp.toPx()
                        ),
                        radius = 25.5.dp.toPx(),
                        center = pos,
                        alpha = a
                    )
                    drawCircle(
                        color = Color(0xFFFFC86C),
                        radius = 6.5.dp.toPx() + 5.dp.toPx(),
                        center = pos,
                        alpha = a * 0.4f
                    )
                    drawCircle(color = Color(0xFFFFF2CF), radius = 6.5.dp.toPx(), center = pos, alpha = a)
                }
            }

            // 手势层铺满整个舞台(对正本 DrawerPreviewView 铺满舞台):舞台内任意位置拖动擦洗、
            // 点按切换;起始方向门槛、橡皮筋越界、95ms 指速采样三段落点全对正本 DrawerMotionController。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics { contentDescription = "动态抽屉预览，左右拖动，轻触展开或收起" }
                    .pointerInput(previewModeKey, panelWpx, geometryRatio) {
                        val ratioF = geometryRatio / 100f
                        val stretch = if (geometryRatio == 0) 0f else min(0.065f, 1f - ratioF) / ratioF
                        val coefficient = if (stretch > 0f) 0.35f / stretch else 0.35f
                        fun rubber(raw: Float): Float {
                            val edge = if (raw < 0f) 0f else 1f
                            if (raw >= 0f && raw <= 1f) return raw
                            val s = stretch * (1f - 1f / (1f + abs(raw - edge) * coefficient))
                            return edge + if (raw < edge) -s else s
                        }
                        fun unRubber(shown: Float): Float {
                            if (stretch <= 0f) return shown.coerceIn(0f, 1f)
                            val edge = if (shown < 0f) 0f else 1f
                            if (shown >= 0f && shown <= 1f) return shown
                            val distance = min(stretch * 0.998f, abs(shown - edge))
                            val back = (1f / (1f - distance / stretch) - 1f) / coefficient
                            return edge + if (shown < edge) -back else back
                        }
                        awaitPointerEventScope {
                            var lastDragEndMs = -320L
                            while (true) {
                                val downEvent = awaitPointerEvent()
                                val down = downEvent.changes.firstOrNull { it.changedToDown() } ?: continue
                                onGestureDown(geometryRatio)
                                touching = true
                                auraPos = down.position
                                val startValue = travel.value
                                val rawStart = unRubber(startValue)
                                var draggingNow = false
                                var verticalCancel = false
                                var cancelled = false
                                val samples = mutableListOf<Pair<Long, Float>>()
                                samples += down.uptimeMillis to down.position.x
                                var upSeen = false
                                while (!upSeen) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null) {
                                        cancelled = true
                                        upSeen = true
                                        break
                                    }
                                    auraPos = change.position
                                    when {
                                        change.changedToUp() -> {
                                            upSeen = true
                                            if (draggingNow) {
                                                // 指速:近 95ms 采样窗内位移/时间(对正本 velocity(fingers))。
                                                var firstIdx = samples.lastIndex
                                                while (firstIdx > 0 &&
                                                    samples[samples.lastIndex].first - samples[firstIdx - 1].first <= 95L
                                                ) firstIdx--
                                                val first = samples[firstIdx]
                                                val last = samples[samples.lastIndex]
                                                val elapsed = last.first - first.first
                                                val fingerVel = if (samples.size > 1 && elapsed > 0L) {
                                                    (last.second - first.second) * 1000f / elapsed
                                                } else 0f
                                                val dxTotal = change.position.x - down.position.x
                                                val openTarget = when {
                                                    abs(fingerVel) > 320.dp.toPx() &&
                                                        abs(dxTotal) > 7.dp.toPx() -> fingerVel > 0f
                                                    abs(dxTotal) > 24.dp.toPx() -> dxTotal > 0f
                                                    else -> travel.value > 0.5f
                                                }
                                                lastDragEndMs = change.uptimeMillis
                                                onScrubRelease(
                                                    openTarget,
                                                    if (panelWpx > 0f) fingerVel / panelWpx else 0f
                                                )
                                            } else if (!verticalCancel) {
                                                // 拖动结束后 320ms 内的点按被吞(对正本 suppressClickUntil)。
                                                if (change.uptimeMillis - lastDragEndMs >= 320L) onTapToggle(geometryRatio)
                                            }
                                        }
                                        change.pressed -> {
                                            if (samples.last().first == change.uptimeMillis) {
                                                samples.removeAt(samples.lastIndex)
                                            }
                                            samples += change.uptimeMillis to change.position.x
                                            if (samples.size > 18) samples.removeAt(0)
                                            val dxT = change.position.x - down.position.x
                                            val dyT = change.position.y - down.position.y
                                            if (!draggingNow && !verticalCancel) {
                                                if (abs(dyT) > 10.dp.toPx() && abs(dyT) > abs(dxT) * 1.13f) {
                                                    verticalCancel = true
                                                } else if (abs(dxT) > 5.dp.toPx() && abs(dxT) > abs(dyT) * 1.1f) {
                                                    draggingNow = true
                                                    dragging = true
                                                    onScrubStart()
                                                }
                                            }
                                            if (draggingNow) {
                                                change.consume()
                                                if (panelWpx > 0f) {
                                                    onScrubTo(rubber(rawStart + dxT / panelWpx))
                                                }
                                            }
                                        }
                                        else -> {
                                            cancelled = true
                                            upSeen = true
                                        }
                                    }
                                }
                                if (cancelled && draggingNow) onScrubCancel(startValue)
                                dragging = false
                                touching = false
                            }
                        }
                    }
            )

            // 底部浮动比例滑块(与舞台叠层融合,不压缩舞台视觉高度;在手势层之上,触摸优先)。
            DrawerRatioSlider(
                palette = palette,
                travel = travel,
                sliderRatio = sliderRatio,
                enabled = sliderEnabled,
                onRatioLive = { sliderRatio = it },
                onRatioSave = { onSliderRatioSave(currentModeKey, it) },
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
    textMeasurer: TextMeasurer,
    labelWeight: FontWeight = FontWeight.Bold,
    thumbShadow: Boolean = false
) {
    drawCircle(color = primary.copy(alpha = 0x18 / 255f), radius = 20.dp.toPx(), center = center)
    if (thumbShadow) {
        // 拇指外环阴影对正本 RatioSlider:shadowLayer(模糊 3dp、偏移 (0,2dp)、0x48000000),多层圆近似。
        val shadowCenter = center + Offset(0f, 2.dp.toPx())
        drawCircle(color = Color.Black.copy(alpha = 0x16 / 255f), radius = 18.dp.toPx(), center = shadowCenter)
        drawCircle(color = Color.Black.copy(alpha = 0x26 / 255f), radius = 17.dp.toPx(), center = shadowCenter)
        drawCircle(color = Color.Black.copy(alpha = 0x38 / 255f), radius = 16.4.dp.toPx(), center = shadowCenter)
    }
    drawCircle(color = ringColor, radius = 16.dp.toPx(), center = center)
    drawCircle(color = primary, radius = 14.5.dp.toPx(), center = center)
    val style = TextStyle(color = onPrimary, fontSize = 10.sp, fontWeight = labelWeight, textAlign = TextAlign.Center)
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
    // 轨道/拇指/百分比用色对正本 RatioSlider:AppTheme.color(BLUE)(浅 #006BFF / 深 #246BC8)。
    val primary = palette.selectionBlue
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
            // 无障碍/键盘对正本 RatioSlider:SeekBar 语义、范围信息、SET_PROGRESS,
            // 方向键 ±1、PageUp/Down ±10、Home/End 直达,每种方式都立即保存。
            .semantics {
                contentDescription = "$sliderRatio%，长按调整"
                progressBarRangeInfo = ProgressBarRangeInfo(sliderRatio.toFloat(), 0f..100f)
                setProgress { target ->
                    if (!enabled) {
                        false
                    } else {
                        val v = target.roundToInt().coerceIn(0, 100)
                        onRatioLive(v)
                        onRatioSave(v)
                        true
                    }
                }
            }
            .focusable()
            .onKeyEvent { event ->
                if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val step = when (event.key) {
                    Key.DirectionLeft, Key.DirectionDown -> -1
                    Key.DirectionRight, Key.DirectionUp -> 1
                    Key.PageDown -> -10
                    Key.PageUp -> 10
                    else -> 0
                }
                val target = when (event.key) {
                    Key.MoveHome -> 0
                    Key.MoveEnd -> 100
                    else -> if (step != 0) sliderRatio + step else -1
                }
                if (target < 0) return@onKeyEvent false
                val v = target.coerceIn(0, 100)
                onRatioLive(v)
                onRatioSave(v)
                true
            }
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
                textMeasurer = textMeasurer,
                labelWeight = FontWeight.Normal,
                thumbShadow = true
            )
        }
        // 右侧百分比对正本 RatioSlider 画布自绘(16dp 粗体、宽 70dp 居中):travel 改在绘制期读,
        // 动画/拖动逐帧只重绘本画布,不再触发滑块子树逐帧重组与重排(原 Text 在组合期读 travel)。
        Canvas(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(70.dp)
                .height(48.dp)
        ) {
            val pctMeasured = textMeasurer.measure(
                "${(travel.value * sliderRatio).roundToInt()}%",
                TextStyle(
                    color = primary,
                    fontSize = 16.dp.toSp(),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            )
            drawText(
                pctMeasured,
                topLeft = Offset(
                    (size.width - pctMeasured.size.width) / 2f,
                    (size.height - pctMeasured.size.height) / 2f
                )
            )
        }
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
// 主页缩放 1-0.14×r(FullPage 恒 1)、圆角设备圆角×r(Push 28dp×r)、mask 0.4×travel、面板/主页影 16dp×r。
// 手势层与触摸光晕已提升到舞台层(对正本 DrawerPreviewView 铺满舞台),本场景只负责内容渲染;
// 机身对正本 onSizeChanged:外形三档由舞台传入,rim 外扩 6dp 后 phone 内缩,实际内容区 = 外形 −12dp,
// rim 本体带阴影(模糊 6dp、偏移 (0,4dp))、外加 1dp 深色缘(半径 30dp)。
// ---------------------------------------------------------------------------

@Composable
private fun DrawerPreviewScene(
    palette: DrawerSettingsPalette,
    modeKey: String,
    ratio: Int,
    travel: Animatable<Float, *>,
    outerWDp: Dp,
    outerHDp: Dp,
    paused: Boolean
) {
    val density = LocalDensity.current
    val sceneConfig = LocalConfiguration.current
    val screenWDp = sceneConfig.screenWidthDp.coerceAtLeast(1)
    // 内容区 = 机身外形 − rim 两侧各 6dp(对正本 phone.inset(6dp))。
    val innerWDp = outerWDp - 12.dp
    val innerHDp = outerHDp - 12.dp
    val mini = innerWDp.value / screenWDp
    val screenCornerDp = rememberScreenCornerDp()
    val cornerBaseF = if (modeKey == "push") 28f else screenCornerDp.value
    val rimShadowColor = if (palette.dark) Color(0x44030B15) else Color(0x20426388)
    val rimEdgeColor = if (palette.dark) Color(0x38435E7C) else Color(0x28405F8F)
    Box(
        modifier = Modifier.size(outerWDp + 2.dp, outerHDp + 2.dp),
        contentAlignment = Alignment.Center
    ) {
        // rim 外 1dp 深色缘(对正本先画的外扩缘,半径 30dp)。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(30.dp))
                .background(rimEdgeColor)
        )
        Box(
            modifier = Modifier
                .size(outerWDp, outerHDp)
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(29.dp),
                    ambientColor = rimShadowColor,
                    spotColor = rimShadowColor
                )
                .clip(RoundedCornerShape(29.dp))
                .background(palette.rim),
            contentAlignment = Alignment.Center
        ) {
        BoxWithConstraints(
            modifier = Modifier
                .size(innerWDp, innerHDp)
                .clip(RoundedCornerShape(23.dp))
                .background(palette.stage)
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
                // 露出区打底(面板右缘以外),与真实口径同值 0.4×travel。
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
                PreviewWaterfallScene(paused = paused)
            }

            if (modeKey != "push") {
                // scrim:内容之上、面板之下,单层 0.4×travel。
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

        }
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
            alpha = 0.4f * travel.value,
            topLeft = Offset(openPx, 0f),
            size = Size(sceneWpx - openPx, sceneHpx)
        )
    }
    drawContent()
}

private fun Modifier.drawPushMask(travel: Animatable<Float, *>): Modifier =
    drawWithContent {
        drawContent()
        drawRect(color = Color.Black, alpha = 0.4f * travel.value)
    }

private fun Modifier.drawScrim(travel: Animatable<Float, *>): Modifier =
    drawWithContent {
        drawRect(color = Color.Black, alpha = 0.4f * travel.value)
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
    val ink = palette.ink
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
                // 正本 drawText 字号按 density(12dp)非 sp。
                fontSize = with(density) { 12.dp.toSp() },
                fontWeight = FontWeight.Bold,
                color = ink,
                modifier = Modifier
                    .offset(x = 12.dp)
                    .paddingFromBaseline(top = 25.dp)
            )
            val fractions = listOf(0.60f, 0.60f, 0.77f, 0.60f, 0.66f)
            fractions.forEachIndexed { i, frac ->
                // 入场偏移在布局期(offset lambda)读 travel:拖动/动画逐帧只重排本行位置,
                // 不再重组整个面板内容(原在组合期读 travel.value)。
                val shiftDp = { -(1f - travel.value) * (3f + i * 2.4f) * mini }
                val rowTop = ph * (0.23f + i * 0.135f)
                val rowH = ph * 0.105f
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (10.dp + shiftDp().dp).toPx().roundToInt(),
                                rowTop.toPx().roundToInt()
                            )
                        }
                        .width(pw - 20.dp)
                        .height(rowH)
                        .clip(RoundedCornerShape(6.dp))
                        .background(rowBg)
                )
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (17.dp + shiftDp().dp).toPx().roundToInt(),
                                (rowTop + (rowH - 7.dp) / 2).toPx().roundToInt()
                            )
                        }
                        .size(7.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(chipColor)
                )
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (31.dp + shiftDp().dp).toPx().roundToInt(),
                                (rowTop + (rowH - 4.dp) / 2).toPx().roundToInt()
                            )
                        }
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
// 森林瀑布场景:正本 DrawerWaterfallPreview 的逐参移植(三轮全修)。
// 森林层改用正本位图 drawer_preview_forest 居中裁切 backdrop;池面为正本逐像素 Noise 波纹场
// (透视网格缓存 + 折射/花边/闪光,渲染到位图后贴入),岸线反射、波纹峰线 28 条(Rng 90421)、
// 萤火虫 28 只(Rng 88217,精灵位图逐像素生成,含水面倒影)、时刻色调表乘算、30fps 量化时钟、
// 池时 t×0.68。天气雨幕按正本 Weather 移植(96 滴、随机周期、风斜/涟漪、起雨压暗)。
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

// 正本 Noise:512×512 值噪声表(Rng 271828),双线性 + smoothstep 插值(池面/岸线/反射共用)。
private class WfNoise(seed: Int) {
    private val table = FloatArray(512 * 512)

    init {
        val r = WfRng(seed)
        for (i in table.indices) table[i] = r.next()
    }

    fun fast(x: Float, y: Float): Float {
        val ix = floor(x).toInt()
        val iy = floor(y).toInt()
        var u = x - ix
        var v = y - iy
        u = u * u * (3f - 2f * u)
        v = v * v * (3f - 2f * v)
        val a = (iy and 511) * 512
        val b = ((iy + 1) and 511) * 512
        val x0 = ix and 511
        val x1 = (ix + 1) and 511
        val top = table[a + x0] + (table[a + x1] - table[a + x0]) * u
        val bottom = table[b + x0] + (table[b + x1] - table[b + x0]) * u
        return top + (bottom - top) * v
    }
}

// 正本 rgba():各通道按 0..255 浮点钳制取整。
private fun wfRgba(r: Float, g: Float, b: Float, a: Float): Int {
    fun c(v: Float) = v.coerceIn(0f, 255f).roundToInt()
    return android.graphics.Color.argb(c(a), c(r), c(g), c(b))
}

// 正本萤火虫精灵:64×64 逐像素生成(核心/冕/晕三层高斯衰减,双色)。
private fun wfSprite(
    ro: Int, go: Int, bo: Int,
    rm: Int, gm: Int, bm: Int,
    rc: Int, gc: Int, bc: Int
): Bitmap {
    val pixels = IntArray(64 * 64)
    for (y in 0 until 64) {
        for (x in 0 until 64) {
            val dist = hypot(x + 0.5f - 32f, y + 0.5f - 32f) / 32f
            if (dist >= 1f) continue
            val core = exp(-dist * dist * 24f) * 0.74f
            val corona = exp(-dist * dist * 7.8f) * 0.56f
            val halo = (1f - dist).toDouble().pow(2.2).toFloat() * 0.38f
            val tc = (core * 1.25f).coerceIn(0f, 1f)
            val tm = (corona * 1.3f).coerceIn(0f, 1f)
            fun mix(a: Int, b: Int, t: Float) = a + (b - a) * t
            val mr = mix(ro, rm, tm)
            val mg = mix(go, gm, tm)
            val mb = mix(bo, bm, tm)
            pixels[y * 64 + x] = wfRgba(
                mr + (rc - mr) * tc,
                mg + (gc - mg) * tc,
                mb + (bc - mb) * tc,
                min(0.92f, core + corona + halo) * 255f
            )
        }
    }
    return Bitmap.createBitmap(pixels, 64, 64, Bitmap.Config.ARGB_8888)
}

// 正本 backdrop:森林位图按 max(w/图宽, h/图高) 等比居中裁切铺满页面区;无图回退深绿。
private fun wfBuildBackdrop(forest: Bitmap?, w: Int, h: Int): Bitmap {
    val backdrop = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(backdrop)
    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG or AndroidPaint.FILTER_BITMAP_FLAG)
    paint.color = android.graphics.Color.WHITE
    if (forest != null) {
        val crop = max(w.toFloat() / forest.width, h.toFloat() / forest.height)
        val cw = w / crop
        val ch = h / crop
        val src = android.graphics.Rect(
            ((forest.width - cw) / 2).roundToInt(),
            ((forest.height - ch) / 2).roundToInt(),
            ((forest.width + cw) / 2).roundToInt(),
            ((forest.height + ch) / 2).roundToInt()
        )
        canvas.drawBitmap(forest, src, android.graphics.Rect(0, 0, w, h), paint)
    } else {
        canvas.drawColor(0xFF173833.toInt())
    }
    return backdrop
}

// 正本 Pool:缓存透视网格 + 逐像素 Noise 波纹场(折射/花边/闪光)+ 28 条波纹峰线 + 岸线反射。
private class WfPool(private val noise: WfNoise) {
    var image: Bitmap? = null
        private set
    var span: Float = 0f
        private set
    private var width = 0
    private var height = 0
    private var pixels = IntArray(0)
    private var u = FloatArray(0)
    private var depth = FloatArray(0)
    private var radial = FloatArray(0)
    private var mask = FloatArray(0)
    private var plume = FloatArray(0)
    private var y3d = FloatArray(0)
    private var lastTime = -1f
    private val crests = wfBuildCrests()

    fun bank(x: Float): Float =
        92f + wfSmooth(-180f, 180f, x) * 4f + (noise.fast(x * 0.014f + 4.2f, 2.7f) - 0.5f) * 6f

    fun resize(bottom: Float, resolution: Float) {
        span = max(180f, bottom - 86f + 8f)
        width = (556f * resolution).roundToInt().coerceIn(128, 320)
        height = (width * span / 556f * 0.85f).roundToInt().coerceIn(72, 380)
        image?.recycle()
        image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val size = width * height
        pixels = IntArray(size)
        u = FloatArray(size)
        depth = FloatArray(size)
        radial = FloatArray(size)
        mask = FloatArray(size)
        plume = FloatArray(size)
        y3d = FloatArray(size)
        for (py in 0 until height) {
            val wy = 86f + (py + 0.5f) / height * span
            val z = max(0.006f, (wy - 86f) / 260f)
            for (px in 0 until width) {
                val i = py * width + px
                val wx = -278f + (px + 0.5f) / width * 556f
                val bankY = bank(wx)
                mask[i] = wfSmooth(bankY - 3f, bankY + 6f, wy)
                y3d[i] = z.toDouble().pow(0.52).toFloat() * 26f
                depth[i] = ((wy - 92f) / 310f).coerceIn(0f, 1f)
                u[i] = (wx + 8f) / (165f * (0.52f + z * 0.58f))
                radial[i] = hypot((wx + 4f) * 0.15f, max(0f, wy - 92f) * 0.95f) * 0.14f
                val dxn = (wx - (-4f + z * 14f)) / (158f + z * 130f)
                plume[i] = min(1.1f, (exp(-dxn * dxn * 1.04f) * exp(-z * 1.6f)).toFloat())
            }
        }
        lastTime = -1f
    }

    fun render(t: Float) {
        val img = image ?: return
        if (lastTime == t) return
        val flow = t * 1.02f
        for (i in pixels.indices) {
            if (mask[i] < 0.004f) continue
            val a = u[i]
            val y = y3d[i]
            val p = plume[i]
            val d = depth[i]
            val warp = (noise.fast(a * 1.5f + 17f, y * 0.48f - t * 0.26f) - 0.5f) * 0.6f
            val w1 = 1f - abs(2f * noise.fast(a * 1.65f + warp * 0.55f + 11f, y * 1.85f - flow * 0.72f + radial[i] * 0.55f) - 1f)
            val w2 = 1f - abs(2f * noise.fast(a * 2.95f - warp * 0.45f + 47f, y * 2.9f - flow * 0.95f + radial[i] * 0.35f) - 1f)
            val w3 = noise.fast(a * 5.6f + 83f, y * 4.4f - flow * 1.18f + warp * 0.75f)
            val ridge = (w1 * 0.52f + w2 * 0.34f + w3 * 0.14f).coerceIn(0f, 1f).toDouble().pow(1.8).toFloat()
            val trough = wfSmooth(0.45f, 0.15f, w1 * 0.55f + w2 * 0.45f)
            val glint = wfSmooth(0.6f, 0.86f, ridge * 0.65f + w3 * 0.35f) * (0.32f + p * 0.48f + (1f - d) * 0.2f)
            val cell = 1f - abs(2f * noise.fast(a * 2.9f + warp * 0.6f + 29f, y * 2.15f - flow * 0.8f) - 1f)
            val fine = noise.fast(a * 5.8f - warp * 0.5f + 71f, y * 3.6f - flow * 1.05f)
            val lace = wfSmooth(0.47f - p * 0.24f, 0.77f - p * 0.15f, cell * 0.58f + fine * 0.42f) * p
            var r = 37f - trough * 15f + ridge * 39f
            var g = 79f - trough * 15f + ridge * 37f
            var b = 73f - trough * 13f + ridge * 41f
            val shallow = wfSmooth(0.32f, 0.92f, d)
            if (shallow > 0.01f) {
                val refract = (ridge - 0.35f) * 0.11f
                val pu = a + refract
                val py = y + refract * 0.75f
                val ca = 1f - abs(2f * noise.fast(pu * 5.2f + 13f, py * 1.75f + 7f) - 1f)
                val cb = 1f - abs(2f * noise.fast(pu * 11.2f - 29f, py * 3.6f + 19f) - 1f)
                val pebble = noise.fast(pu * 22f + 5f, py * 6.8f - 11f)
                val shape = wfSmooth(0.22f, 0.78f, ca * 0.54f + cb * 0.32f + pebble * 0.14f)
                val hue = noise.fast(pu * 3.4f + 41f, py * 1.1f - 17f)
                val visibility = shallow * (0.8f - ridge * 0.48f)
                r += (24f + shape * (42f + hue * 30f) - r) * visibility
                g += (52f + shape * (42f + (1f - hue) * 18f) - g) * visibility
                b += (26f + shape * (24f + (1f - hue) * 16f) - b) * visibility
            }
            pixels[i] = wfRgba(
                r + lace * 84f + glint * 58f,
                g + lace * 75f + glint * 52f,
                b + lace * 78f + glint * 56f,
                mask[i] * 0.96f * 255f
            )
        }
        img.setPixels(pixels, 0, width, 0, 0, width, height)
        lastTime = t
    }

    // 岸线反射:岸线曲线裁切内,backdrop 横条按水纹漂移逐条上翻贴入(对正本 Pool.reflect)。
    fun drawReflect(scope: DrawScope, backdrop: Bitmap, t: Float, scale: Float, worldBottom: Float) {
        val path = Path().apply {
            moveTo(-270f, worldBottom)
            var x = -270f
            while (x <= 282f) {
                lineTo(x, bank(x) + 1f)
                x += 12f
            }
            lineTo(270f, worldBottom)
            close()
        }
        scope.clipPath(path) {
            val step = max(1.8f, 1.6f / scale)
            val bdImg = backdrop.asImageBitmap()
            var y = 92f
            while (y < min(worldBottom, 270f)) {
                val dist = y - 94f
                val sy = (92f - dist * 1.25f + worldBottom) * scale
                if (sy >= 0f && sy < backdrop.height - 2) {
                    val drift = sin(y * 0.28f - t * 1.8f) * (1.5f + dist * 0.03f) +
                        (noise.fast(y * 0.14f - t * 0.25f, t * 0.18f) - 0.5f) * 7f
                    val fade = (1f - wfSmooth(124f, 264f, y)) * 0.18f
                    val srcY = sy.toInt()
                    val srcH = min(backdrop.height, srcY + 2) - srcY
                    if (srcH > 0) {
                        drawImage(
                            image = bdImg,
                            srcOffset = IntOffset(0, srcY),
                            srcSize = IntSize(backdrop.width, srcH),
                            dstOffset = IntOffset((-280f + drift).roundToInt(), y.roundToInt()),
                            dstSize = IntSize(560, (step + 0.25f).roundToInt().coerceAtLeast(1)),
                            alpha = fade
                        )
                    }
                }
                y += step
            }
        }
    }

    // 波纹峰线 28 条(正本公式,世界空间描边)。
    fun drawCrests(scope: DrawScope, t: Float) {
        with(scope) {
            crests.forEachIndexed { i, c ->
                val age = (t * c[3] + c[2]) % 1f
                val z = age.toDouble().pow(1.32).toFloat()
                val y = 98f + z * 175f
                val x = c[0] + c[1] * z + sin(age * WfTau + i) * 9f * z
                val half = c[4] * (0.36f + z * 0.92f)
                val bow = 1f + z * 2.5f
                val alpha = sin(age * Math.PI.toFloat()) * (0.1f + c[5] * 0.14f) * (1f - z * 0.25f)
                val path = Path().apply {
                    moveTo(x - half, y - bow * 0.35f)
                    cubicTo(
                        x - half * 0.3f, y + bow,
                        x + half * 0.3f, y + bow,
                        x + half, y - bow * 0.35f
                    )
                }
                drawPath(
                    path = path,
                    color = (if (c[5] > 0.68f) Color(206, 236, 228) else Color(116, 178, 168))
                        .copy(alpha = alpha.coerceIn(0f, 1f)),
                    style = Stroke(width = 0.6f + z * 1.1f, cap = StrokeCap.Round)
                )
            }
        }
    }
}

private val WfTau = (Math.PI * 2).toFloat()


// 天气雨幕对正本 Weather:96 滴随机场,雨量随机周期(40% 概率起雨、20 秒 smooth 过渡、
// 下一变点 300,000+随机 600,000ms),风斜 -26+sin(t×0.11)×12,落地涟漪椭圆;起雨压暗在场景侧叠加。
private class WfWeather {
    private val random = java.util.Random()
    private val drops = Array(96) {
        floatArrayOf(random.nextFloat(), random.nextFloat() * 20f, random.nextFloat(), random.nextFloat())
    }
    private var next = 0L
    private var changed = 0L
    private var from = 0f
    private var to = 0f
    var rain = 0f
        private set

    fun update(now: Long) {
        if (next == 0L || now >= next || now < changed) {
            from = rain
            to = if (random.nextFloat() < 0.4f) 0.35f + random.nextFloat() * 0.65f else 0f
            changed = now
            next = now + 300_000L + random.nextInt(600_001)
        }
        rain = from + (to - from) * wfSmooth(0f, 20_000f, (now - changed).toFloat())
    }

    fun draw(scope: DrawScope, t: Float, bottom: Float) {
        if (rain <= 0.005f) return
        val wind = -26f + sin(t * 0.11f) * 12f
        with(scope) {
            drops.forEachIndexed { i, d ->
                if (i <= rain * drops.size) {
                    val speed = 200f + d[2] * 330f
                    val landing = 94f + d[3] * max(0f, bottom - 94f)
                    val flight = (landing + bottom + 20f) / speed
                    val age = (t + d[1]) % (flight + 0.55f)
                    val depth = 0.4f + d[2] * 0.6f
                    val width = 0.55f + d[2] * 0.8f
                    if (age < flight) {
                        val y = -bottom - 20f + age * speed
                        val length = min(8f + d[2] * 16f, landing - y)
                        val x = d[0] * 540f - 270f + wind * (age - flight)
                        drawLine(
                            color = Color(167, 212, 216).copy(alpha = (depth * rain * 150f / 255f).coerceIn(0f, 1f)),
                            start = Offset(x, y),
                            end = Offset(x + wind * length / speed, y + length),
                            strokeWidth = width
                        )
                    } else {
                        val hit = (age - flight) / 0.55f
                        val r = (2f + hit * 18f) * depth
                        val cx = d[0] * 540f - 270f
                        drawOval(
                            color = Color(187, 226, 218).copy(alpha = ((1f - hit) * rain * 110f / 255f).coerceIn(0f, 1f)),
                            topLeft = Offset(cx - r, landing - r * 0.16f),
                            size = Size(r * 2f, r * 0.32f),
                            style = Stroke(width = width)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewWaterfallScene(paused: Boolean) {
    val context = LocalContext.current
    val densityVal = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val flies = remember { wfBuildFlies() }
    val tint = remember { wfTintNow() }
    val noise = remember { WfNoise(271828) }
    val pool = remember { WfPool(noise) }
    val forest = remember {
        BitmapFactory.decodeResource(context.resources, R.drawable.drawer_preview_forest)
    }
    val sprites = remember {
        listOf(
            wfSprite(132, 228, 42, 188, 244, 88, 222, 250, 138),
            wfSprite(218, 172, 38, 242, 212, 88, 250, 232, 142)
        )
    }
    var backdrop by remember { mutableStateOf<Bitmap?>(null) }
    var timeSec by remember { mutableFloatStateOf(0f) }
    val weather = remember { WfWeather() }
    var rainAmt by remember { mutableFloatStateOf(0f) }
    DisposableEffect(Unit) {
        onDispose {
            pool.image?.recycle()
            backdrop?.recycle()
            sprites.forEach { it.recycle() }
            forest?.recycle()
        }
    }
    LaunchedEffect(paused) {
        if (!paused) {
            var last = 0L
            while (true) {
                withFrameNanos { now ->
                    if (last != 0L) timeSec += (now - last) / 1_000_000_000f
                    last = now
                    weather.update(now / 1_000_000L)
                    rainAmt = weather.rain
                }
            }
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        val t = floor(timeSec * 30f) / 30f
        val wi = w.roundToInt().coerceAtLeast(1)
        val hi = h.roundToInt().coerceAtLeast(1)
        var bd = backdrop
        if (bd == null || bd.width != wi || bd.height != hi) {
            bd?.recycle()
            bd = wfBuildBackdrop(forest, wi, hi)
            backdrop = bd
            val scale0 = w / 540f
            pool.resize(h / (2f * scale0), w / densityVal.density / 540f * 1.35f)
        }
        val scale = w / 540f
        val worldBottom = h / (2f * scale)
        drawImage(bd.asImageBitmap())

        // 世界空间:原版 translate(中心)+scale(w/540),池面与萤火虫在此绘制;池时 t×0.68。
        val poolT = t * 0.68f
        withTransform({
            translate(w / 2f, h / 2f)
            scale(scale, scale)
        }) {
            pool.drawReflect(this, bd, poolT, scale, worldBottom)
            pool.render(poolT)
            pool.image?.let { img ->
                drawImage(
                    image = img.asImageBitmap(),
                    dstOffset = IntOffset(-278, 86),
                    dstSize = IntSize(556, pool.span.roundToInt())
                )
            }
            pool.drawCrests(this, poolT)
        }

        // 时刻色调乘算(原版在池面之后、萤火虫之前,全幅)。
        drawRect(color = tint, blendMode = BlendMode.Multiply)

        // 起雨压暗(正本 weather:全幅 rgba(12,30,42, rain×38))。
        if (rainAmt > 0f) {
            drawRect(color = Color(12, 30, 42).copy(alpha = (rainAmt * 38f / 255f).coerceIn(0f, 1f)))
        }

        withTransform({
            translate(w / 2f, h / 2f)
            scale(scale, scale)
        }) {
            // 萤火虫 28 只(正本公式 + 精灵位图叠加 + 核心点 + 水面倒影)。
            flies.forEachIndexed { i, f ->
                val x = f[0] + sin(t * f[4] + f[6]) * f[2] + cos(t * 0.28f + f[6] * 1.7f) * f[2] * 0.4f
                val y = f[1] + cos(t * f[5] + f[6]) * f[3] + sin(t * 0.22f + f[6] * 2.1f) * f[3] * 0.4f
                val glow = 0.24f + 0.54f * (0.5f + 0.5f * sin(t * f[7] + f[6])).toDouble().pow(1.45).toFloat()
                val r = f[8] * (4.2f + glow * 2f)
                val img = sprites[i % 2].asImageBitmap()
                val d = (r * 2f).roundToInt().coerceAtLeast(1)
                drawImage(
                    image = img,
                    dstOffset = IntOffset((x - r).roundToInt(), (y - r).roundToInt()),
                    dstSize = IntSize(d, d),
                    alpha = min(0.64f, glow * 0.78f),
                    blendMode = BlendMode.Plus
                )
                drawCircle(
                    color = (if (i % 2 == 0) Color(0xFFD2F67A) else Color(0xFFF6DE7E))
                        .copy(alpha = min(0.36f, glow * 0.42f) * 0.82f),
                    radius = f[8] * (0.38f + glow * 0.14f),
                    center = Offset(x, y),
                    blendMode = BlendMode.Plus
                )
                if (y > 36f && y < 124f) {
                    val ry = if (y < 94f) 95f + (94f - y) * 0.5f else y + 6f
                    val shift = sin(t * 3.1f + i * 1.9f) * 2.2f
                    val rx = f[8] * (3.2f + glow * 1.5f)
                    val rh = f[8] * (0.95f + glow * 0.42f)
                    drawImage(
                        image = img,
                        dstOffset = IntOffset((x + shift - rx).roundToInt(), (ry - rh).roundToInt()),
                        dstSize = IntSize(
                            (rx * 2f).roundToInt().coerceAtLeast(1),
                            (rh * 2f).roundToInt().coerceAtLeast(1)
                        ),
                        alpha = min(0.2f, glow * 0.22f),
                        blendMode = BlendMode.Plus
                    )
                }
            }
        }

        // 雨幕(正本 weather.draw 在萤火虫之后、世界空间内)。
        withTransform({
            translate(w / 2f, h / 2f)
            scale(scale, scale)
        }) {
            weather.draw(this, t, worldBottom)
        }

        // 文案(正本 drawPage:9sp 粗字、固定色 #F4F6FD + 阴影,基线 高×0.42+字号,第二行 +1.3 倍字号,x=10dp)。
        val textStyle = TextStyle(
            color = Color(0xFFF4F6FD),
            // 正本 drawPage 字号按 density(9dp)非 sp。
            fontSize = 9.dp.toSp(),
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
            // 卡片无障碍对正本:RadioButton 角色 + 选中态,内容描述 = 标题，英文名，说明。
            .semantics { contentDescription = "${info.title}，${info.english}，${info.description}" }
            .selectable(
                selected = checked,
                role = Role.RadioButton,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color(0xFF006BFF).copy(alpha = 0x18 / 255f)),
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
                .padding(horizontal = 9.dp, vertical = 10.dp)
        ) {
            DrawerModeThumbnail(
                palette = palette,
                modeKey = info.key,
                compact = compactThumbnail,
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
                    color = palette.ink,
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
                            // 选中标记对正本:文字字形「✓」12sp 粗体直接绘制(非 Material 矢量图标)。
                            // 视觉对中:Compose 按行框居中、字形墨迹不在框心;真机量测(00036R 截图,
                            // 圈径 43.5px)墨迹包围盒中心偏下 5.5px、偏左 2px(正本同位量测为 0/+0.5px),
                            // 按字号比例折算 -0.20em/+0.06em 在字形本体位移对中,随字体缩放同步。
                            Text(
                                text = "✓",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.selectionInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.offset {
                                    IntOffset(
                                        (12.sp.toPx() * 0.06f).roundToInt(),
                                        -(12.sp.toPx() * 0.20f).roundToInt()
                                    )
                                }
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
                color = palette.muted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = info.description,
                fontSize = 12.sp,
                lineHeight = descLineHeight,
                color = palette.muted,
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
        color = if (checked) palette.accentPale else palette.stage,
        border = BorderStroke(
            1.dp,
            if (checked) palette.selectionBlue.copy(alpha = 0.5f) else palette.line
        )
    ) {
        Text(
            text = text,
            fontSize = 9.sp,
            maxLines = 1,
            color = if (checked) palette.selectionInk else palette.muted,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp)
        )
    }
}

// 缩略图渐变对正本 gradient(angle,…):方向 (sinθ, −cosθ)、extent = (|W·x|+|H·y|)/2、中心对称取点。
private fun angledGradientBrush(colors: List<Color>, stops: List<Float>?, angleDeg: Float, w: Float, h: Float): Brush {
    val rad = Math.toRadians(angleDeg.toDouble())
    val x = sin(rad).toFloat()
    val y = -cos(rad).toFloat()
    val extent = max(1f, abs(w * x) + abs(h * y)) / 2f
    val start = Offset(w / 2f - x * extent, h / 2f - y * extent)
    val end = Offset(w / 2f + x * extent, h / 2f + y * extent)
    return if (stops == null) {
        Brush.linearGradient(colors = colors, start = start, end = end)
    } else {
        Brush.linearGradient(colorStops = stops.zip(colors).toTypedArray(), start = start, end = end)
    }
}

// 缩略图方向阴影对正本 shadowLayer:色 0x4B061426、模糊 9dp 以多层外扩近似,偏移由调用方平移整层给出。
private fun DrawScope.drawThumbShadow() {
    val c = Color(0x4B061426)
    val baseR = 6.dp.toPx()
    for (i in 3 downTo 1) {
        val grow = i * 2.2f * 1.dp.toPx()
        drawRoundRect(
            color = c.copy(alpha = 0.09f),
            topLeft = Offset(-grow, -grow),
            size = Size(size.width + grow * 2f, size.height + grow * 2f),
            cornerRadius = CornerRadius(baseR + grow, baseR + grow)
        )
    }
    drawRoundRect(color = c.copy(alpha = 0.20f), cornerRadius = CornerRadius(baseR, baseR))
}

// 缩略图:外框圆角 11dp、内框 7dp;渐变角度 menu 156°/home 160°/frame 160°/lines 90°、
// 内缩 compact 6dp、否则 7dp(对正本 onSizeChanged inset),固定露出 20%。
@Composable
private fun DrawerModeThumbnail(
    palette: DrawerSettingsPalette,
    modeKey: String,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val lineBrush = Brush.horizontalGradient(palette.thumbLines)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .drawBehind {
                drawRect(brush = angledGradientBrush(listOf(palette.thumbFrameStart, palette.thumbFrameEnd), null, 160f, size.width, size.height))
            }
            .border(BorderStroke(1.dp, palette.thumbFrameStroke), RoundedCornerShape(11.dp))
            .padding(if (compact) 6.dp else 7.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(7.dp))
                .drawBehind {
                    drawRect(brush = angledGradientBrush(palette.thumbHome, listOf(0f, 0.6f, 1f), 160f, size.width, size.height))
                }
        ) {
            val w = maxWidth
            val reveal = w * 0.2f
            if (modeKey == "push") {
                // 菜单在下层全幅,主页卡被推到右侧只露 20%。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawRect(brush = angledGradientBrush(palette.thumbMenu, listOf(0f, 0.64f, 1f), 156f, size.width, size.height))
                        }
                ) {
                    ThumbnailMenuLines(lineBrush = lineBrush, startPad = 13.dp, modifier = Modifier.fillMaxSize())
                }
                // 主页卡方向阴影:偏移 (−4dp, 0)。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = w * 0.8f - 4.dp)
                        .drawBehind { drawThumbShadow() }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = w * 0.8f)
                        .clip(RoundedCornerShape(6.dp))
                        .drawBehind {
                            drawRect(brush = angledGradientBrush(palette.thumbHome, listOf(0f, 0.6f, 1f), 160f, size.width, size.height))
                        }
                )
            } else {
                // 主页在下层全幅;菜单自左滑入,右侧露 20% 主页。
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = -reveal)
                ) {
                    if (modeKey == "overlay") {
                        // 菜单方向阴影:偏移 (+4dp, 0)。
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(x = 4.dp)
                                .drawBehind { drawThumbShadow() }
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(
                                if (modeKey == "full_page") RoundedCornerShape(0.dp)
                                else RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp)
                            )
                            .drawBehind {
                                drawRect(brush = angledGradientBrush(palette.thumbMenu, listOf(0f, 0.64f, 1f), 156f, size.width, size.height))
                            }
                    ) {
                        ThumbnailMenuLines(lineBrush = lineBrush, startPad = 13.dp + reveal, modifier = Modifier.fillMaxSize())
                    }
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
