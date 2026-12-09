package asia.jpedu.mail.ui.components

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * 预返回插件(ken 定版,插件化:策略模式+依赖倒置)。
 *
 * 返回中枢只认本文件的挂载点与 jm_settings 开关 ui.predictiveBack,不认实现细节:
 * 软脱=关开关,行为立即回到无预返回的旧路;硬脱=删本文件+宿主注册一处,核心零改动。
 * 批次一仅接抽屉层:抽屉本就按偏移驱动,手势进度直喂位移;预览期只动画面、不动任何状态,
 * 手势提交才执行 onCommit,取消则交抽屉自身落位规则按当前位置回弹。
 */
@Composable
fun DrawerPredictiveBack(
    enabled: Boolean,
    drawerState: FollowDrawerState,
    onCommit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val currentOnCommit by rememberUpdatedState(onCommit)
    PredictiveBackHandler(enabled = enabled) { progress: Flow<BackEventCompat> ->
        try {
            progress.collect { ev ->
                val width = drawerState.openOffsetPx
                if (width > 0f) {
                    // 进度 0=全开、1=全关:目标偏移与当前偏移的差量直喂,和闸门拖拽同一入口
                    val delta = width * (1f - ev.progress) - drawerState.offset
                    if (delta != 0f) drawerState.dispatchDrag(delta, fromGate = false)
                }
            }
            // 流程正常走完=手势已提交(或普通返回键直达):此刻才真正执行返回动作
            currentOnCommit()
        } catch (e: CancellationException) {
            // 取消=用户反悔:不提交任何状态;本协程正在被取消,落位另起协程按抽屉自身规则回弹
            scope.launch { drawerState.settleDrag(0f) }
        }
    }
}
