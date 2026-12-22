/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["douyin-download-transcribe"]={
  id: "douyin-download-transcribe",
  title: "抖音视频本机下载与转写：成功链与失败链",
  shortTitle: "抖音下载与转写",
  category: "网络调试",
  status: "已完成",
  date: "2026-12-23",
  tags: ["抖音", "下载", "嗅探", "play_addr", "yt-dlp", "403", "转写", "faster-whisper", "ffmpeg"],
  desc: "给一条抖音链接在本机下载、转写、核对字幕：真正能下的是分享页嗅探播放地址直下，和手机 1DM+ 一个原理；yt-dlp 与云浏览器两条路都撞墙，失败链一并记下别重试",
  cover: { bg: "linear-gradient(150deg,#1d3a5f 0%,#0d1b2e 70%)", ink: "#EBEBF5" },
  chips: ["嗅探直下", "转写核对"],
  sections: [
    { title: "成功链：分享页嗅探直下", blocks: [
      { t: "p", html: "核心就一句：<b>和手机 1DM+ 一个原理，嗅探到播放地址再直下</b>；区别是 1DM+ 在手机应用里嗅探，这里从移动分享页的页面数据里读播放地址，不登录、不去第三方下载站" },
      { t: "code", lang: "text", code: "抖音链接\n├─ 短链解析出视频编号 aweme_id\n├─ 分享页嗅探\n│  ├─ 手机浏览器标识 + Cookie 会话请求 iesdouyin.com/share/video/<编号>/\n│  ├─ 读页面数据 play_addr.url_list 播放地址\n│  └─ 核对 aweme_id 和 duration 对上，防下错\n├─ 带 Referer 直下 mp4\n├─ ffprobe 核对时长 / 分辨率 / 音视频轨\n├─ ffmpeg 抽 16kHz 单声道音频\n├─ faster-whisper small 中文转写带时间戳\n└─ ffmpeg 每秒抽帧看烧录字幕，修正同音错字定版" },
      { t: "ul", items: [
        "播放地址是 aweme.snssdk.com/aweme/v1/playwm/ 开头的带水印版，转写核对够用",
        "下之前先核对页面里的 aweme_id 与 duration，和目标视频对不上就停，别下错",
        "转写同音错字多，术语靠逐秒画面烧录字幕核对定版，不猜"
      ]}
    ]},
    { title: "失败链：撞过的墙别重试", blocks: [
      { t: "code", lang: "text", code: "失败链\n├─ 云浏览器桌面页\n│  ├─ 登录弹窗盖字幕，叉号点不动\n│  ├─ 分享页跳回桌面页，不暴露媒体地址\n│  └─ 浏览器下载存不下文件\n├─ yt-dlp 直下\n│  └─ 撞抖音签名墙 403 Fresh cookies needed，短链和分享页都一样\n├─ 手机 1DM+\n│  └─ 应用在手机里，助手点不了、看不到下载列表\n└─ 转写环节的坑\n   ├─ 模型下载 xet 通道超时，加 HF_HUB_DISABLE_XET=1 再下\n   ├─ av 库不兼容，wav 读成 numpy 数组喂模型绕开\n   └─ 同音错字多，靠画面字幕核对" },
      { t: "callout", html: "<b>403 不是链接错</b>：抖音桌面接口上了签名墙，没带浏览器新鲜 Cookie 的请求一律 403；反复重试只会撞限制，换分享页嗅探即可" }
    ]},
    { title: "工具与规矩", blocks: [
      { t: "table", head: ["工具", "干什么", "状态"], rows: [
        ["分享页嗅探", "读 play_addr 播放地址直下", "真正能下的"],
        ["yt-dlp 2026.12.12", "放链接直下", "抖音回 403，只作其他站点备用"],
        ["ffmpeg / ffprobe", "抽音频、抽帧、核对文件", "本机已有"],
        ["faster-whisper small", "中文转写带时间戳", "本机已装"]
      ]},
      { t: "ul", items: [
        "只下用户给的公开链接，串行一次一条，撞限流立即停",
        "不登录抖音，不点赞关注评论，不去第三方下载站",
        "交付按时间段用自己的话还原，口播与画面文字分开，没核对到的标不确定"
      ]}
    ]}
  ]
};
