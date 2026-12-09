package asia.jpedu.mail.ui.components

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * 预返回插件(ken 定版,插件化:策略模式+依赖倒置)。
 *
 * 返回中枢只认本文件的挂载点与 jm_settings 开关 ui.predictiveBack,不认实现细节:
 * 软脱=关开关,行为立即回到无预返回的旧路;硬脱=删本文件+宿主注册一处,核心零改动。
 * 批次一仅接抽屉层:抽屉本就按偏移驱动,手势进度直喂位移;预览期只动画面、不动任何状态,
 * 闩锁收口在插件内(手势途中 isOpen 翻转或进度抵 1f 均不撤挂载),提交才执行 onCommit,
 * 取消按抽屉同一弹簧规格平滑弹回全开。
 */
@Composable
fun DrawerPredictiveBack(
    enabled: Boolean,
    drawerState: FollowDrawerState,
    onCommit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val currentOnCommit by rememberUpdatedState(onCommit)
    var inGesture by remember { mutableStateOf(false) }
    PredictiveBackHandler(enabled = enabled || inGesture) { progress: Flow<BackEventCompat> ->
        inGesture = true
        var sawProgress = false
        try {
            progress.collect { ev ->
                sawProgress = true
                val width = drawerState.openOffsetPx
                if (width > 0f) {
                    val p = ev.progress.coerceIn(0f, 1f)
                    val delta = width * (1f - p) - drawerState.offset
                    if (delta != 0f) drawerState.dispatchDrag(delta, fromGate = false)
                }
            }
            // 流程正常走完=手势已提交(或普通返回键直达):此刻才真正执行返回动作
            currentOnCommit()
        } catch (_: CancellationException) {
            // 取消=用户反悔:本协程正在被取消,另起协程按抽屉同一弹簧规格平滑弹回全开
            if (sawProgress) scope.launch { drawerState.open() }
        } finally {
            inGesture = false
        }
    }
}
