package asia.jpedu.mail.data.persistence

/**
 * 自适应增量备忘录（Adaptive Delta Memento）：
 * 修改前判定模式（Pre-Mutation Decision）：
 * - 单字段或变更占比 < 30%：仅记录最小原子单位 DeltaEntry(changes: path -> oldValue)
 * - 变更占比 >= 30%、主题/预设切换、外部导入或重置默认：记录 FullSnapshot
 * 栈深环形上限 maxDepth=20，防止内存与磁盘膨胀。
 */
sealed class MementoEntry {
    data class DeltaEntry(val oldValues: Map<String, Any?>) : MementoEntry()
    data class FullSnapshot(val snapshotJson: String) : MementoEntry()
}

class AdaptiveDeltaMemento(
    private val maxDepth: Int = 20,
    private val fullSnapshotThreshold: Float = 0.30f
) {
    init { require(maxDepth > 0) { "maxDepth must be > 0" } }
    private val stack = ArrayDeque<MementoEntry>()

    @Synchronized
    fun recordBeforeSingleChange(
        path: String,
        oldValue: Any?,
        totalLeafCount: Int,
        forceFullSnapshot: Boolean = false,
        fullSnapshotProvider: () -> String
    ) {
        recordBeforeBatchChange(
            oldValues = mapOf(path to oldValue),
            totalLeafCount = totalLeafCount,
            forceFullSnapshot = forceFullSnapshot,
            fullSnapshotProvider = fullSnapshotProvider
        )
    }

    @Synchronized
    fun recordBeforeBatchChange(
        oldValues: Map<String, Any?>,
        totalLeafCount: Int,
        forceFullSnapshot: Boolean = false,
        fullSnapshotProvider: () -> String
    ) {
        if (oldValues.isEmpty() && !forceFullSnapshot) return
        val denom = totalLeafCount.coerceAtLeast(10).toFloat()
        val ratio = oldValues.size / denom
        val entry = if (forceFullSnapshot || ratio >= fullSnapshotThreshold) {
            MementoEntry.FullSnapshot(fullSnapshotProvider())
        } else {
            MementoEntry.DeltaEntry(LinkedHashMap(oldValues))
        }
        push(entry)
    }

    private fun push(entry: MementoEntry) {
        while (stack.size >= maxDepth) stack.removeFirst()
        stack.addLast(entry)
    }

    @Synchronized fun canUndo(): Boolean = stack.isNotEmpty()
    @Synchronized fun popUndo(): MementoEntry? = if (stack.isEmpty()) null else stack.removeLast()
    @Synchronized fun clear() = stack.clear()
    @Synchronized fun size(): Int = stack.size
}
