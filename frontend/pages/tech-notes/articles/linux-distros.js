/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["linux-distros"]={
  id: "linux-distros",
  title: "常见的 Linux 发行版",
  shortTitle: "常见的 Linux 发行版",
  category: "系统",
  status: "已完成",
  date: "2026-12-06",
  tags: ["Linux", "发行版", "Debian", "Ubuntu", "RHEL", "CentOS", "Arch", "openSUSE"],
  desc: "电脑上的发行版有几百个，大多归得进 Debian 系与红帽系两大家族；这一篇一口气认全 11 个最常见的发行版与各自的位置",
  cover: { bg: "linear-gradient(150deg,#b45309 0%,#2a1503 70%)", ink: "#EBEBF5" },
  chips: ["Linux 发行版", "Debian 系", "红帽系", "大白讲技术"],
  backup: "https://drive.google.com/file/d/1cUWfxUwgiuMidlRkCDA9MeLFlBuhWh4i/view?usp=drivesdk",
  sections: [
    { title: "开场：发行版是什么", blocks: [
      { t: "p", html: "一口气认全最常见的 Linux 发行版；先分清一件事：<b>Linux 本身只是一个内核</b>，管 CPU、内存、硬盘这些底层的事儿；配上安装程序、软件商店、桌面和常用软件，打包成一套能用的系统，才叫<b>发行版</b>" },
      { t: "p", html: "安卓手机底层也是 Linux 内核：小米、OPPO、vivo，还有早期的华为，各加一层自己的系统，用起来就不一样；电脑上的发行版有几百个，大多能归进两大家族——<b>Debian 系和红帽系</b>，剩下 Arch 与 openSUSE 两家自成一派" },
      { t: "table", head: ["家族", "代表成员", "装软件的方式"], rows: [
        ["<b>Debian 系</b>", "Debian、Ubuntu、Mint、Pop!_OS、Kali", "APT，deb 包"],
        ["<b>红帽系</b>", "RHEL、Fedora、CentOS、Rocky、Alma", "DNF，RPM 包"],
        ["<b>独立</b>", "Arch、openSUSE", "各有各的玩法，见后两节"]
      ]}
    ]},
    { title: "Debian 系：从祖先到桌面与安全", blocks: [
      { t: "p", html: "这一系的源头是 Debian：后代 Ubuntu 又分出 Mint 与 Pop!_OS，Kali 则直接长在 Debian 上；这一系的日常长这样——画面里用 APT 装 nginx，终端里滚过的正是 .deb 包的解包过程" },
      { t: "code", lang: "shell", code: "$ sudo apt install nginx\nUnpacking nginx (.deb) ..." },
      { t: "cards", items: [
        { name: "Debian", en: "The Ancestor", desc: "很多发行版的祖先，全靠社区志愿者维护、没有公司说了算，坚持自由软件；最大的特点是稳：软件仓库有 6 万多个软件包（画面数字 59,977），分 stable（最稳）、testing（较新）、unstable（最新）三个分支；追求稳定的服务器很多用的就是它" },
        { name: "Ubuntu", en: "Based on Debian", desc: "基于 Debian，由 Canonical 公司开发，是用户最多的发行版之一，主打好上手；每半年出一版，每两年出一个长期支持版 LTS、维护五年（画面时间线：20.04、22.04、24.04、26.04）；社区大、教程多、硬件兼容好，新手入门、开发、云服务器最常见的都是它" },
        { name: "Linux Mint", en: "Based on Ubuntu", desc: "基于 Ubuntu，开始菜单、任务栏都很像 Windows，自带视频解码器（画面里 MP4、MP3、H.264 都打了勾），老电脑也跑得动；从 Windows 换过来最好上手" },
        { name: "Pop!_OS", en: "By System76", desc: "也基于 Ubuntu，是电脑厂商 System76 做的；有自带 NVIDIA 驱动的安装包，装完就能打游戏、跑 CUDA；窗口还能自动平铺、全程键盘操作（画面键帽：Super 加方向键），适合 N 卡用户和开发者" },
        { name: "Kali Linux", en: "Security Toolkit", desc: "基于 Debian，专门做网络安全，预装了 600 多个渗透测试工具（工具墙上有 nmap、Wireshark、Metasploit、Burp Suite、Hashcat 等）；扫端口、破密码、抓包都有，插上 U 盘就能直接启动，学网络安全、打 CTF 基本都用它" }
      ]},
      { t: "callout", html: "<b>Kali 的红线</b>：拿它测没授权的系统是违法的；工具再顺手，也只能用在自己的或已授权的系统上" }
    ]},
    { title: "红帽系：企业主力与 CentOS 的退场", blocks: [
      { t: "p", html: "另一大家族是红帽系：红帽的主力产品打头，社区版在前面探路，老牌免费版 CentOS 退场之后，接班的已经排好队" },
      { t: "cards", items: [
        { name: "RHEL", en: "Red Hat Enterprise Linux", desc: "红帽的主力产品、红帽企业版 Linux；银行、运营商的服务器上很常见，要买订阅才有官方支持，一个大版本维护 10 年；这一系用 DNF 装软件，安装包是 RPM 格式" },
        { name: "Fedora", en: "Upstream Lab", desc: "红帽赞助的社区版，大约半年出一版，内核和软件总是最新的；新技术先在这里试，成熟了再进 RHEL，适合想尝鲜的开发者" },
        { name: "CentOS", en: "The Retired Default", desc: "拿 RHEL 公开的源代码、去掉红帽商标重新编译、免费发布，用起来跟 RHEL 几乎一样；在国内当过好多年服务器的头号系统，那些年租云服务器照着教程敲命令装软件，用的基本都是 CentOS 7" },
        { name: "Rocky · Alma", en: "The Successors", desc: "Rocky Linux 和 AlmaLinux 都免费兼容 RHEL、同样维护 10 年，是 CentOS 退场后的接班人" }
      ]},
      { t: "p", html: "CentOS 的退场时间线：2020 年底，红帽宣布 CentOS 8 提前停更，以后只做 <b>CentOS Stream</b>；Stream 从跟在 RHEL 后面挪到了 RHEL 前面（画面位置图：Fedora → CentOS Stream → RHEL），成了预览版，不适合上生产；2024 年 CentOS 7 也停了（画面长条 2014–2024），一大批服务器只能搬家" },
      { t: "ul", items: [
        "国内很多服务器换到了国产发行版：华为的 <b>openEuler</b>、阿里的<b>龙蜥</b>、腾讯的 <b>OpenCloudOS</b>"
      ]}
    ]},
    { title: "Arch Linux：控制权全交给你", blocks: [
      { t: "p", html: "Arch Linux 不属于这两家，它把系统的控制权全交给你：装完只有一个黑框框（画面里是 tty 登录界面），装什么桌面、什么软件、每一项怎么配，全由你自己决定——系统里没有一样东西是你没选过的" },
      { t: "ul", items: [
        "<b>滚动更新</b>：装一次就一直是最新的，没有大版本这回事",
        "<b>AUR 仓库</b>：用户仓库里几乎什么软件都有",
        "<b>ArchWiki</b>：文档写得特别细，安装指南是公认的范本",
        "<b>嫌难装</b>：可以用 Manjaro 这类衍生版"
      ]}
    ]},
    { title: "openSUSE：带着快照的企业血统", blocks: [
      { t: "p", html: "openSUSE 来自德国的 SUSE 公司，带着企业血统，分两个版本" },
      { t: "cards", items: [
        { name: "Leap", en: "Stable", desc: "稳定版，和 SUSE 企业版用同一套代码" },
        { name: "Tumbleweed", en: "Rolling", desc: "滚动更新版；它每次更新前会自动给系统拍快照" }
      ]},
      { t: "p", html: "快照是它最有辨识度的一招：更新坏了，开机在启动菜单里选回旧快照就能恢复（画面里就是选「快照 #3 · 更新前」回滚到正常状态）" }
    ]},
    { title: "怎么选：按场景对号入座", blocks: [
      { t: "ul", items: [
        "<b>服务器求稳</b>：Debian、RHEL 与 Rocky / Alma 这类十年维护的",
        "<b>新手与日常桌面</b>：Ubuntu、Mint 好上手；N 卡打游戏与跑 CUDA 看 Pop!_OS",
        "<b>尝鲜与新技术</b>：Fedora 先行，成熟了才进 RHEL",
        "<b>安全学习</b>：Kali 工具最全，但只测已授权的系统",
        "<b>全权自己定</b>：Arch；想要滚动更新又怕更新坏，openSUSE 的快照能兜底"
      ]},
      { t: "p", html: "来源：本文整理自抖音「大白讲技术」第 15 集《常见的 Linux 发行版》（2026-11-07 发布，时长 3 分 46 秒）；原视频：<a href=\"https://www.douyin.com/video/7705091225380031798\">douyin.com/video/7705091225380031798</a>" }
    ]}
  ]
};
