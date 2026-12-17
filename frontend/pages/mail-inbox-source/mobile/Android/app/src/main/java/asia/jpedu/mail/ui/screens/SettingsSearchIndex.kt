package asia.jpedu.mail.ui.screens

internal enum class SettingsDestination {
    APPEARANCE,
    BACKUP_SYNC,
    CACHE,
    SERVER_INFO,
    SWIPE_LINE,
    DRAWER_MODE,
    ACCOUNT_SETTINGS,
    MANAGE_ACCOUNTS,
    ADMIN_USER_SETTINGS,
    ADMIN_ACCOUNT_SETTINGS,
    ADMIN_IP_BLACKLIST
}

internal data class SettingsIndexItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val keywords: List<String>,
    val destination: SettingsDestination,
    val adminOnly: Boolean = false
)

// 单点数据驱动设置索引：新增/调整设置项只需维护此表，搜索与直跳自动同步。
internal object SettingsSearchIndex {
    val items: List<SettingsIndexItem> = listOf(
        SettingsIndexItem(
            id = "theme_mode",
            title = "主题模式",
            subtitle = "跟随系统、浅色、深色、纯黑",
            category = "外观与阅读",
            keywords = listOf("主题", "浅色", "深色", "纯黑", "暗黑", "外观", "跟随系统", "theme", "dark", "light", "oled", "black"),
            destination = SettingsDestination.APPEARANCE
        ),
        SettingsIndexItem(
            id = "default_mail_view",
            title = "邮件详情默认视图",
            subtitle = "网页视图 (HTML) 或纯文本",
            category = "外观与阅读",
            keywords = listOf("视图", "网页", "html", "纯文本", "阅读", "详情", "默认视图"),
            destination = SettingsDestination.APPEARANCE
        ),
        SettingsIndexItem(
            id = "page_size",
            title = "单页拉取条数",
            subtitle = "每页加载 10 / 20 / 30 / 50 条邮件",
            category = "外观与阅读",
            keywords = listOf("分页", "条数", "单页", "拉取", "数量", "pagesize"),
            destination = SettingsDestination.APPEARANCE
        ),
        SettingsIndexItem("local_export", "本地导出", "导出设置 JSON 文件", "导入导出与备份", listOf("导出", "本地导出", "json", "export"), SettingsDestination.BACKUP_SYNC),
        SettingsIndexItem("local_import", "本地导入", "选文件预览恢复设置", "导入导出与备份", listOf("导入", "本地导入", "恢复", "import"), SettingsDestination.BACKUP_SYNC),
        SettingsIndexItem("cloud_backup", "云端备份", "上传设置至新加坡机", "导入导出与备份", listOf("云端", "云端备份", "备份", "新加坡", "backup"), SettingsDestination.BACKUP_SYNC),
        SettingsIndexItem("cloud_import", "云端导入", "从云端选择版本恢复", "导入导出与备份", listOf("云端", "云端导入", "同步", "restore"), SettingsDestination.BACKUP_SYNC),
        SettingsIndexItem(
            id = "clear_attachment_cache",
            title = "清理附件缓存",
            subtitle = "清理打开或分享附件时写入本机的临时文件",
            category = "存储与缓存",
            keywords = listOf("缓存", "附件", "清理", "临时文件", "存储", "cache"),
            destination = SettingsDestination.CACHE
        ),
        SettingsIndexItem(
            id = "server_info",
            title = "服务器与站点信息",
            subtitle = "应用版本、接口地址、可用域名、站点公告",
            category = "关于",
            keywords = listOf("版本", "服务器", "接口", "域名", "公告", "联系", "关于", "version"),
            destination = SettingsDestination.SERVER_INFO
        ),
        SettingsIndexItem(
            id = "swipe_line",
            title = "滑动分界线与手感",
            subtitle = "全局触控热区、灵敏度、弹簧 ζ 阻尼比 / ω 弹力、单页分界线",
            category = "交互与手势",
            keywords = listOf("分界线", "滑动", "热区", "灵敏度", "弹簧", "阻尼", "弹力", "zeta", "omega", "手势"),
            destination = SettingsDestination.SWIPE_LINE
        ),
        SettingsIndexItem(
            id = "drawer_mode",
            title = "侧边栏模式",
            subtitle = "整页切换、左层覆盖、右层推动及侧栏宽度比例",
            category = "交互与手势",
            keywords = listOf("侧边栏", "抽屉", "整页", "左层覆盖", "右层推动", "覆盖", "推动", "浅层", "深层", "下沉", "遮罩", "宽度", "比例", "drawer", "push", "overlay"),
            destination = SettingsDestination.DRAWER_MODE
        ),
        SettingsIndexItem(
            id = "account_settings",
            title = "账号与通知设置",
            subtitle = "新邮件通知、FCM 推送同步、预返回手势开关",
            category = "账号",
            keywords = listOf("通知", "推送", "fcm", "提醒", "预返回", "预测返回", "账号设置"),
            destination = SettingsDestination.ACCOUNT_SETTINGS
        ),
        SettingsIndexItem(
            id = "manage_accounts",
            title = "管理本机账号",
            subtitle = "多账号切换、添加或移除已保存账号",
            category = "账号",
            keywords = listOf("账号", "多账号", "切换", "登录", "移除", "管理账号"),
            destination = SettingsDestination.MANAGE_ACCOUNTS
        ),
        SettingsIndexItem(
            id = "admin_user_settings",
            title = "管理设置 · 注册设置",
            subtitle = "用户注册开关、单用户最大邮箱数、注册验证、白名单与正则校验",
            category = "管理员设置",
            keywords = listOf("管理设置", "注册", "配额", "最大邮箱数", "验证邮件", "白名单", "正则"),
            destination = SettingsDestination.ADMIN_USER_SETTINGS,
            adminOnly = true
        ),
        SettingsIndexItem(
            id = "admin_account_settings",
            title = "管理设置 · 账号设置",
            subtitle = "子域名匹配、收发拦截名单、发件人黑名单、白名单与免限额",
            category = "管理员设置",
            keywords = listOf("管理设置", "子域名", "拦截", "黑名单", "发信白名单", "免限额", "blocklist"),
            destination = SettingsDestination.ADMIN_ACCOUNT_SETTINGS,
            adminOnly = true
        ),
        SettingsIndexItem(
            id = "admin_ip_blacklist",
            title = "管理设置 · IP 黑名单",
            subtitle = "IP/ASN/指纹黑名单、白名单优先放行、单日请求上限",
            category = "管理员设置",
            keywords = listOf("管理设置", "ip", "黑名单", "限流", "asn", "指纹", "白名单", "每日请求"),
            destination = SettingsDestination.ADMIN_IP_BLACKLIST,
            adminOnly = true
        )
    )

    private val WHITESPACE_REGEX = Regex("\\s+")

    fun search(query: String, isAdmin: Boolean): List<SettingsIndexItem> {
        val tokens = query.trim().lowercase().split(WHITESPACE_REGEX).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()
        return items.filter { item ->
            if (item.adminOnly && !isAdmin) return@filter false
            val haystack = buildString {
                append(item.title).append(' ')
                append(item.subtitle).append(' ')
                append(item.category).append(' ')
                item.keywords.forEach { append(it).append(' ') }
            }.lowercase()
            tokens.all { it in haystack }
        }
    }
}
