package asia.jpedu.mail.patterns.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.*
import androidx.compose.ui.input.nestedscroll.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PullToRefreshContainer(isRefreshing: Boolean, onRefresh: () -> Unit, modifier: Modifier = Modifier, indicatorTopPadding: Dp = 0.dp, content: @Composable BoxScope.() -> Unit) {
  val st = rememberPullToRefreshState()
  var ok by remember { mutableStateOf(false) }
  val gate = remember { object : NestedScrollConnection {
    override fun onPostScroll(c: Offset, a: Offset, s: NestedScrollSource) = if (s == NestedScrollSource.UserInput && a.y > 0f && !ok) Offset(0f, a.y) else Offset.Zero
  } }
  var show by remember { mutableStateOf(isRefreshing) }; var t0 by remember { mutableLongStateOf(0L) }
  LaunchedEffect(isRefreshing) {
    if (isRefreshing) { if (!show) { t0 = System.nanoTime(); show = true } }
    else if (show) { val rem = 350L - (System.nanoTime() - t0) / 1000000L; if (rem > 0) delay(rem); show = false }
  }
  val a = animateFloatAsState(if (show) 1f else 0f, tween(if (show) 100 else 180), label = "p")
  val vis by remember { derivedStateOf { show || a.value > 0.01f } }
  PullToRefreshBox(isRefreshing, onRefresh, modifier, st, indicator = {
    val bar = Modifier.fillMaxWidth().padding(top = indicatorTopPadding).align(Alignment.TopCenter).zIndex(2f)
    when {
      vis -> LinearProgressIndicator(bar.graphicsLayer { alpha = a.value }, gapSize = 0.dp)
      ok && st.distanceFraction > 0.05f -> LinearProgressIndicator({ st.distanceFraction.coerceIn(0f, 1f) }, bar, gapSize = 0.dp, drawStopIndicator = {})
    }
  }) {
    Box(Modifier.fillMaxSize().padding(top = if (indicatorTopPadding > 0.dp) 0.dp else 4.dp).nestedScroll(gate).pointerInput(Unit) {
      awaitPointerEventScope {
        val s2 = viewConfiguration.touchSlop.let { it * it }; val p = PointerEventPass.Initial
        while (true) {
          val id = awaitPointerEvent(p).changes.firstOrNull { it.changedToDown() }?.id ?: continue
          var dx = 0f; var dy = 0f; var ax = 0; ok = false
          while (true) {
            val ev = awaitPointerEvent(p)
            if (ev.changes.none { it.pressed }) { ok = false; break }
            if (ax != 0) continue
            val ch = ev.changes.firstOrNull { it.id == id } ?: continue
            if (ch.pressed) {
              val d = ch.positionChange(); dx += d.x; dy += d.y
              if (dx * dx + dy * dy >= s2) { ax = if (dy > 0f && abs(dy) > abs(dx)) 1 else -1; ok = ax == 1; if (ax == -1) break }
            }
          }
        }
      }
    }, content = content)
  }
}
