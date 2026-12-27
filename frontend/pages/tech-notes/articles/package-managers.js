/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["package-managers"]={
  "id": "package-managers",
  "title": "一口气看懂 12 个包管理器：每家都在修上一家的坑",
  "shortTitle": "12 个包管理器",
  "category": "开发工具",
  "status": "已完成",
  "date": "2026-12-28",
  "tags": ["包管理器", "依赖管理", "锁文件", "npm", "Yarn", "pnpm", "Bun", "Maven", "Gradle", "Composer", "pip", "Conda", "uv", "Go Modules", "Cargo"],
  "desc": "npm、Yarn、pnpm、Bun、Maven、Gradle、Composer、pip、Conda、uv、Go Modules、Cargo 十二家一次看全：每家解决什么问题、留下什么坑、下一家怎么补",
  "cover": { "bg": "linear-gradient(150deg,#134e4a 0%,#04211e 70%)", "ink": "#CCFBF1" },
  "chips": ["包管理器", "依赖管理", "大白讲技术"],
  "backup": "https://drive.google.com/file/d/1O6vwQYAEx3msnv-shEAQiLtLjFQ6z8CZ/view?usp=drivesdk",
  "sections": [
    { "title": "先看全景：12 家一张表", "blocks": [
      { "t": "p", "html": "包管理器表面上是装库的工具，骨子里解决的是同一件事：<b>你的项目依赖别人的代码，版本怎么选、装到哪里、换台机器怎么保证装出一模一样的一套</b>。这 12 家按语言分成五组，每一组的演进都是同一条剧情——上一家留了个坑，下一家专门来补" },
      { "t": "p", "html": "<span style=\"display:flex;flex-wrap:wrap;gap:18px;align-items:flex-start\"><span style=\"text-align:center;width:72px\"><img src=\"https://skillicons.dev/icons?i=npm\" alt=\"npm logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>npm</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://skillicons.dev/icons?i=yarn\" alt=\"Yarn logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>Yarn</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://skillicons.dev/icons?i=pnpm\" alt=\"pnpm logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>pnpm</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://skillicons.dev/icons?i=bun\" alt=\"Bun logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>Bun</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://skillicons.dev/icons?i=maven\" alt=\"Maven logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>Maven</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://skillicons.dev/icons?i=gradle\" alt=\"Gradle logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>Gradle</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://cdn.simpleicons.org/composer\" alt=\"Composer logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>Composer</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://cdn.simpleicons.org/pypi\" alt=\"pip logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>pip</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://docs.conda.io/en/latest/_static/conda_logo_full.svg\" alt=\"Conda logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>Conda</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://cdn.simpleicons.org/uv\" alt=\"uv logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>uv</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://skillicons.dev/icons?i=go\" alt=\"Go Modules logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>Go Modules</b></span><span style=\"text-align:center;width:72px\"><img src=\"https://doc.rust-lang.org/cargo/images/Cargo-Logo-Small.png\" alt=\"Cargo logo\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px;object-fit:contain\"><b>Cargo</b></span></span>" },
      { "t": "table", "head": ["包管理器", "语言", "清单文件", "锁文件 / 仓库", "它修的坑"], "rows": [
        ["<b>npm</b>", "JavaScript", "package.json", "package-lock.json / npm 仓库", "生态起点；拍平依赖后留下幽灵依赖"],
        ["<b>Yarn</b>", "JavaScript", "package.json", "yarn.lock", "并发下载提速；锁死整棵依赖树版本"],
        ["<b>pnpm</b>", "JavaScript", "package.json", "pnpm-lock.yaml", "全局内容寻址仓库加硬链接，治空间、堵幽灵依赖"],
        ["<b>Bun</b>", "JavaScript", "package.json", "bun.lock", "运行时、打包、测试、装包一个程序，拼速度"],
        ["<b>Maven</b>", "Java", "pom.xml", "Maven Central", "约定大于配置，统一结构与构建流程"],
        ["<b>Gradle</b>", "Java / Android", "build.gradle", "Maven Central 等", "用代码写构建，增量重跑改动的部分"],
        ["<b>Composer</b>", "PHP", "composer.json", "composer.lock / Packagist", "一条命令拉依赖加自动加载，终结解压加 require"],
        ["<b>pip</b>", "Python", "requirements.txt / pyproject.toml", "PyPI", "装纯 Python 库很快；没有预编译包就现场编译"],
        ["<b>Conda</b>", "Python / 数据", "environment.yml", "conda 频道", "解释器与 C 库全给二进制，隔离环境免编译"],
        ["<b>uv</b>", "Python", "pyproject.toml", "uv.lock / PyPI", "pip、虚拟环境、版本管理合一，Rust 写拼速度"],
        ["<b>Go Modules</b>", "Go", "go.mod", "go.sum", "最小版本选择，挑满足所有人的最低版本"],
        ["<b>Cargo</b>", "Rust", "Cargo.toml", "Cargo.lock / crates.io", "新建、编译、测试、文档、发包全流程一个工具"]
      ]},
      { "t": "callout", "html": "<b>读法</b>：不用背 12 个名字，记住五组剧情就够——JavaScript 组拼空间与速度，Java 组拼构建流程，PHP 组补自动加载，Python 组拼装得上与装得快，Go 与 Rust 组拼版本选择的确定性" }
    ]},
    { "title": "JavaScript 四家：从宇宙黑洞到一个程序全包", "blocks": [
      { "t": "p", "html": "<b>npm</b> 是 JavaScript 圈最早的包管理器，生态大到判断一个数是不是奇数，都有人专门发个包给你用。早年它给每个依赖都完整复制一份，依赖一层套一层，node_modules 被调侃成宇宙黑洞，在 Windows 上路径长到删都删不掉。后来 npm 把依赖往顶层拍平，空间省了，却冒出<b>幽灵依赖</b>：你装了 A，A 依赖 B，B 被拍到顶层，你自己没声明 B 也能直接用，哪天 A 换掉了 B，线上原地爆错。再加上 left-pad 事件，一个 11 行的小包被作者撤掉，几千个项目跟着构建失败，大家对 npm 的信任彻底动摇" },
      { "t": "p", "html": "2016 年 Facebook 牵头做了 <b>Yarn</b>：并发下载提速，再用 yarn.lock 把整棵依赖树的版本锁死，治我电脑上能跑、换台机器就挂。npm 后来也跟进了自己的锁文件" },
      { "t": "p", "html": "真正把空间治住的是 <b>pnpm</b>：它在硬盘上建一个全局仓库，按文件内容存。同一个库的两个版本，100 个文件只改了 1 个，就只多存那 1 个，其余全靠硬链接指过去，项目一多能省出几十 G。顶层 node_modules 只放你声明过的包，幽灵依赖也顺手堵上了" },
      { "t": "p", "html": "<b>Bun</b> 更激进：把运行时、打包器、测试和包管理器塞进一个程序，装包快的时候能甩开 npm 一二十倍。早期用 Zig 写，2026 年 1.4.0 起整个换成了 Rust" }
    ]},
    { "title": "Java 两家与 PHP 一家：构建流程和自动加载", "blocks": [
      { "t": "p", "html": "到了 Java 绕不开 <b>Maven</b>：它用约定大于配置，统一了项目结构和构建流程，代价是动辄几百行的 pom.xml。更头疼的是 jar 包冲突：A 要日志库 1.0、B 要 2.0，Maven 的规矩是谁离你近听谁的，一样近就听先写的。要是留下了 1.0，而 B 偏偏调了 2.0 才有的方法，本地全绿，一上线 NoSuchMethodError" },
      { "t": "p", "html": "<b>Gradle</b> 扔掉 XML，直接用代码写构建，改了哪儿只重跑哪几步，还是安卓官方的构建工具。缺点是吃内存，第一次同步喝完一杯茶它还在转圈" },
      { "t": "p", "html": "PHP 以前引第三方库，不少人是下压缩包解压，再写一排 require。<b>Composer</b> 配上 Packagist 仓库和自动加载，一条命令拉起依赖，这才有了 Laravel 这一代现代 PHP 框架" }
    ]},
    { "title": "Python 三家：最怕的不是慢，是装不上", "blocks": [
      { "t": "p", "html": "Python 最怕的是装不上。<b>pip</b> 装纯 Python 库很快，可 NumPy、PyTorch 这类库底下是 C、C++ 甚至 Fortran，仓库里要是没有匹配你系统和 Python 版本的预编译包，pip 就得拉源码现场编译：少个编译器、CUDA 对不上，终端满屏红字" },
      { "t": "p", "html": "<b>Conda</b> 干脆不让你编：Python 解释器、C++ 库，连带 CUDA 工具包，全给现成的二进制，装进隔离环境。代价是体积大，老版求解器还常卡在 Solving environment，好在新版换了求解器快多了" },
      { "t": "p", "html": "这两年火起来的 <b>uv</b> 用 Rust 写，把 pip、虚拟环境、Python 版本管理全收进一个程序，有缓存时比 pip 快几十倍" }
    ]},
    { "title": "Go 与 Rust：版本选择反直觉，工具链先行", "blocks": [
      { "t": "p", "html": "Go 早期非要你把代码塞进固定的 GOPATH 目录，直到 1.11 版推出 <b>Go Modules</b> 才松绑。它解决版本冲突的思路很反直觉：别的语言都往最新兼容版上凑，Go 的<b>最小版本选择</b>偏偏挑能满足所有人的最低版本，再用 go.sum 存哈希防篡改，几年后再拉下来，大概率照样编得过" },
      { "t": "p", "html": "Rust 最省心：1.0 发布前就把 <b>Cargo</b> 和 crates.io 准备好了，新建、编译、测试、文档、发包全靠一个 cargo。写完 Rust 再回去写要在 CMake、vcpkg、Conan 之间折腾的 C++，落差感非常真实" }
    ]},
    { "title": "共同主线：所有包管理器都在解决三件事", "blocks": [
      { "t": "cards", "items": [
        { "name": "锁文件锁版本", "en": "Lockfile", "desc": "清单文件写的是版本范围，锁文件钉死整棵依赖树的确切版本。Yarn 先行、npm 跟进，yarn.lock、package-lock.json、pnpm-lock.yaml、composer.lock、uv.lock、Cargo.lock 都是同一件东西的不同名字，治换台机器就挂" },
        { "name": "堵幽灵依赖", "en": "Phantom Dependencies", "desc": "没在清单里声明、却因为拍平或全局安装能直接用的包，是定时炸弹。pnpm 顶层只放声明过的包，就是把这条规矩做进工具里：声明了才能用" },
        { "name": "版本求解选哪个", "en": "Version Solving", "desc": "A 要 1.0、B 要 2.0 时听谁的，各家答案不同：Maven 谁离得近听谁的，Go 挑满足所有人的最低版本，Conda 老版求解器慢到卡住。求解策略决定了冲突是当场报错还是上线爆错" }
      ]},
      { "t": "ul", "items": [
        "<b>JavaScript 新项目</b>：省空间、防幽灵依赖选 pnpm；拼一体化速度试 Bun；存量项目 npm、Yarn 有锁文件就能稳住",
        "<b>Java 与安卓</b>：安卓官方是 Gradle；老 Java 项目 Maven 仍是存量主流，改构建工具前先算迁移成本",
        "<b>PHP</b>：Composer 是唯一正解，手动解压加 require 的时代已经结束",
        "<b>Python</b>：日常开发 uv 一体化最省心；涉及 CUDA 与 C 库的科学计算环境，Conda 的二进制隔离更稳；pip 是兜底",
        "<b>Go 与 Rust</b>：官方工具链就是答案，Go Modules 与 Cargo 不用选型"
      ]}
    ]},
    { "title": "来源", "blocks": [
      { "t": "p", "html": "来源：本文整理自抖音「大白讲技术」《一口气看懂 12 个包管理器》（时长 3 分 25 秒，视频编号 7721784299028106522），正文用自己的话重组，未照抄原文、未截取原画面；文中各产品名称只作介绍性指名，商标归各自权利人所有，不暗示官方背书；原视频：<a href=\"https://v.douyin.com/HzR9iCv3bCw/\">v.douyin.com/HzR9iCv3bCw/</a>" }
    ]}
  ]
};
