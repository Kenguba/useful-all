package asia.jpedu.mail.patterns.components

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DeferredDeleteController<T, K>(
    private val scope: CoroutineScope,
    private val keyOf: (T) -> K,
    private val undoWindowMs: Long = 4500L,
    private val onPendingChanged: (Set<K>) -> Unit,
    private val onCommit: suspend (List<T>) -> Result<Unit>,
    private val onShowUndo: (Int) -> Unit,
    private val onRestored: (String) -> Unit
) {
    private val pending = LinkedHashMap<K, T>()
    private val committing = mutableSetOf<K>()
    private var timerJob: Job? = null

    private fun emitPending() = onPendingChanged(pending.keys + committing)

    fun delete(item: T) {
        pending[keyOf(item)] = item
        emitPending()
        onShowUndo(pending.size)
        timerJob?.cancel()
        timerJob = scope.launch {
            delay(undoWindowMs)
            flushNow()
        }
    }

    fun undo(): Boolean {
        if (pending.isEmpty()) return false
        timerJob?.cancel()
        timerJob = null
        pending.clear()
        emitPending()
        onRestored("已撤销删除")
        return true
    }

    fun flushNow() {
        timerJob?.cancel()
        timerJob = null
        if (pending.isEmpty()) return
        val batch = pending.values.toList()
        val keys = batch.map(keyOf)
        pending.clear()
        committing.addAll(keys)
        emitPending()
        scope.launch {
            val res = onCommit(batch)
            committing.removeAll(keys.toSet())
            emitPending()
            res.onFailure { e -> onRestored("删除失败：${e.message ?: "网络异常"}，已恢复") }
        }
    }

    fun clear() {
        timerJob?.cancel()
        timerJob = null
        if (pending.isEmpty() && committing.isEmpty()) return
        pending.clear()
        committing.clear()
        onPendingChanged(emptySet())
    }
}
