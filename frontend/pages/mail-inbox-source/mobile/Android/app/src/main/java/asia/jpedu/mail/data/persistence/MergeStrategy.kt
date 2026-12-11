package asia.jpedu.mail.data.persistence

import asia.jpedu.mail.data.model.AdminUserItemDto
import asia.jpedu.mail.data.model.ParsedMail

data class MergeContext(
    val limit: Int = 20,
    val total: Int = 0,
    val isDefaultQuery: Boolean = true
)

/**
 * 页面数据合并策略（策略模式 + LSP 契约）：
 * 入参 cached == null 时安全返回 fresh，不抛 NPE、不篡改入参集合。
 */
fun interface MergeStrategy<T> {
    fun merge(cached: T?, fresh: T, ctx: MergeContext): T
}

/** 邮件列表头部增量合并：保留已翻页历史、按 id 去重保序。 */
object MailHeadMerge : MergeStrategy<List<ParsedMail>> {
    override fun merge(cached: List<ParsedMail>?, fresh: List<ParsedMail>, ctx: MergeContext): List<ParsedMail> {
        val cap = (ctx.total - fresh.size).coerceAtLeast(0)
        if (cached.isNullOrEmpty() || fresh.size < ctx.limit || cap == 0) return fresh
        val seen = fresh.mapTo(HashSet(fresh.size * 2)) { it.id }
        val minFreshId = fresh.minOfOrNull { it.id } ?: Long.MIN_VALUE
        return fresh + cached.filter { it.id !in seen && it.id < minFreshId }.take(cap)
    }
}

/** 管理员用户列表尾部保页合并：刷新首页保留已翻页尾段，按 total 缩水截断防僵尸复活。 */
object AdminUsersTailMerge : MergeStrategy<List<AdminUserItemDto>> {
    override fun merge(cached: List<AdminUserItemDto>?, fresh: List<AdminUserItemDto>, ctx: MergeContext): List<AdminUserItemDto> {
        if (cached.isNullOrEmpty() || !ctx.isDefaultQuery) return fresh
        val byId = fresh.associateBy { it.id }
        val seen = cached.mapTo(HashSet(cached.size * 2)) { it.id }
        var extra = if (fresh.size >= ctx.limit) (ctx.total - fresh.size).coerceAtLeast(0) else 0
        val kept = cached.mapNotNull { byId[it.id] ?: if (extra > 0) { extra--; it } else null }
        return kept + fresh.filter { it.id !in seen }
    }
}

/** 整体原子替换合并（适用于用户已绑定邮箱、邮箱地址簿、发信余额）。 */
class ReplaceMerge<T> : MergeStrategy<T> {
    override fun merge(cached: T?, fresh: T, ctx: MergeContext): T = fresh
}
