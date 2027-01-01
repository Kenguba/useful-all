/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["media-download"]={
  id: "media-download",
  title: "媒体资源下载：成功链与失败链",
  shortTitle: "媒体资源下载",
  category: "网络调试",
  status: "已完成",
  date: "2026-12-23",
  tags: ["媒体资源", "feed接口", "下载", "嗅探", "play_addr", "yt-dlp", "403", "转写", "faster-whisper", "ffmpeg"],
  desc: "给一条媒体链接在本机下载、转写、核对字幕：真正能下的是分享页嗅探播放地址直下，和手机 1DM+ 一个原理；yt-dlp 与云浏览器两条路都撞墙，失败链一并记下别重试",
  cover: { bg: "linear-gradient(150deg,#1d3a5f 0%,#0d1b2e 70%)", ink: "#EBEBF5" },
  chips: ["嗅探直下", "feed接口", "转写核对"],
  sections: [
    { title: "先说清：能下的不是下载器，是嗅探", blocks: [
      { t: "p", html: "给一条媒体链接，想在本机拿到视频文件再转写，核心就一句：<b>和手机 1DM+ 一个原理，嗅探到播放地址再直下</b>；区别是 1DM+ 在手机应用里嗅探，这里从移动分享页的页面数据里读播放地址，不登录、不去第三方下载站" },
      { t: "cards", items: [
        { name: "分享页嗅探", en: "Share Page Sniffing", desc: "移动分享页的页面数据里带着播放地址 play_addr，读出来就是能直下的媒体地址，不用过桌面接口的签名墙" },
        { name: "签名墙", en: "Signature Wall", desc: "媒体平台桌面接口要求请求带签名与新鲜 Cookie，没带的一律回 403；这不是链接错，是入口选错" },
        { name: "烧录字幕", en: "Burned-in Subtitles", desc: "字幕直接烧在画面里，抽帧逐秒看就能核对转写的同音错字，术语以画面为准不猜" },
        { name: "转写核对", en: "Transcribe & Verify", desc: "语音转文字只出初稿，定版靠时间戳对回画面字幕；口播与画面文字分开，没核对到的标不确定" }
      ]},
      { t: "callout", html: "<b>先记住判断标准</b>：下之前先核对页面里的 aweme_id 与 duration，和目标视频对不上就停；对得上再下，防下错还不自知" }
    ]},
    { title: "成功链：分享页嗅探直下", blocks: [
      { t: "code", lang: "text", code: "媒体链接\n├─ 短链解析出视频编号 aweme_id\n├─ 分享页嗅探\n│  ├─ 手机浏览器标识 + Cookie 会话请求 iesdouyin.com/share/video/<编号>/\n│  ├─ 读页面数据 play_addr.url_list 播放地址\n│  └─ 核对 aweme_id 和 duration 对上，防下错\n├─ 带 Referer 直下 mp4\n├─ ffprobe 核对时长 / 分辨率 / 音视频轨\n├─ ffmpeg 抽 16kHz 单声道音频\n├─ faster-whisper small 中文转写带时间戳\n└─ ffmpeg 每秒抽帧看烧录字幕，修正同音错字定版" },
      { t: "ul", items: [
        "播放地址是 aweme.snssdk.com/aweme/v1/playwm/ 开头的带水印版，转写核对够用",
        "实测一条 80.73 秒视频下得 33,820,729B、1280×720，含 AAC 音频与 H.264 视频轨",
        "转写同音错字多，术语靠逐秒画面烧录字幕核对定版，不猜"
      ]}
    ]},
    { title: "成功链二：feed接口直下", blocks: [
      { t: "p", html: "feed接口是App刷视频时在后台向服务器要视频数据的通道，服务器回的数据里直接带着直链；假装安卓应用问一次，就能拿到标题、作者、时长和直链，不登录" },
      { t: "code", lang: "text", code: "媒体链接\n├─ 短链解析出视频编号 aweme_id\n├─ 安卓应用标识请求 aweme.snssdk.com/aweme/v1/feed/?aweme_id=<编号>&device_platform=android&aid=1128&version_name=37.9.0\n├─ 返回 aweme_list 多条，按 aweme_id 挑对一条，防下错\n├─ 取 download_addr.url_list 和 play_addr.url_list 直链\n└─ 带安卓应用标识直下 mp4，不用 Cookie 不用 Referer" },
      { t: "ul", items: [
        "一次会回多条，实测回7条，必须按编号核对挑一条，对不上就停",
        "后段和嗅探法共用，ffprobe核对、ffmpeg抽音频抽帧、faster-whisper转写"
      ]}
    ]},
    { title: "失败链：撞过的墙别重试", blocks: [
      { t: "code", lang: "text", code: "失败链\n├─ 云浏览器桌面页\n│  ├─ 登录弹窗盖字幕，叉号点不动\n│  ├─ 分享页跳回桌面页，不暴露媒体地址\n│  └─ 浏览器下载存不下文件\n├─ yt-dlp 直下\n│  └─ 撞媒体平台签名墙 403 Fresh cookies needed，短链和分享页都一样\n├─ 手机 1DM+\n│  └─ 应用在手机里，助手点不了、看不到下载列表\n└─ 转写环节的坑\n   ├─ 模型下载 xet 通道超时，加 HF_HUB_DISABLE_XET=1 再下\n   ├─ av 库不兼容，wav 读成 numpy 数组喂模型绕开\n   └─ 同音错字多，靠画面字幕核对" },
      { t: "callout", html: "<b>403 不是链接错</b>：媒体平台桌面接口上了签名墙，没带浏览器新鲜 Cookie 的请求一律 403；反复重试只会撞限制，换分享页嗅探即可" }
    ]},
    { title: "工具对照：哪个能下，哪个撞墙", blocks: [
      { t: "table", head: ["工具", "干什么", "状态"], rows: [
        ["<b>分享页嗅探</b>", "读 play_addr 播放地址直下", "真正能下的"],
        ["<b>yt-dlp 2026.12.12</b>", "放链接直下", "媒体平台回 403，只作其他站点备用"],
        ["<b>ffmpeg / ffprobe</b>", "抽音频、抽帧、核对文件", "本机已有"],
        ["<b>faster-whisper small</b>", "中文转写带时间戳", "本机已装，int8 CPU 可跑"]
      ]},
      { t: "ul", items: [
        "只下用户给的公开链接，串行一次一条，撞限流立即停",
        "不登录，不点赞关注评论，不去第三方下载站",
        "交付按时间段用自己的话还原，口播与画面文字分开，没核对到的标不确定"
      ]}
    ]},
    { title: "来源与工具链接", blocks: [
      { t: "p", html: "来源：本文为本机实测记录，实测视频为媒体平台「ai熊番茄」《AI提示词进阶：3D水体真实效果怎么做？》（2026-12-21 发布，时长约 1 分 21 秒）；文中工具名称只作介绍标识、不放标志图，商标归各自权利人所有；原视频与工具官方地址：<br><a href=\"https://www.douyin.com/video/7721704553729856506\">https://www.douyin.com/video/7721704553729856506</a><br><a href=\"https://github.com/yt-dlp/yt-dlp\">https://github.com/yt-dlp/yt-dlp</a><br><a href=\"https://github.com/SYSTRAN/faster-whisper\">https://github.com/SYSTRAN/faster-whisper</a><br><a href=\"https://github.com/openai/whisper\">https://github.com/openai/whisper</a><br><a href=\"https://github.com/FFmpeg/FFmpeg\">https://github.com/FFmpeg/FFmpeg</a>" }
    ]}
  ]
};
