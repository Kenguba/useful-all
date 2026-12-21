/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["docker-vs-podman"]={
  "id": "docker-vs-podman",
  "title": "Docker 与 Podman 对照全表",
  "shortTitle": "Docker 与 Podman 对照",
  "category": "部署发布",
  "status": "已完成",
  "date": "2026-12-17",
  "tags": [
    "Docker",
    "Podman",
    "容器",
    "云原生",
    "OCI",
    "rootless",
    "containerd",
    "选型"
  ],
  "desc": "一个旧、一个新，命令几乎逐字一样，镜像完全互通；真正的差别只有一个——中间有没有 root 常驻的 dockerd。架构、命令、特点逐项对照，再给六条选型",
  "cover": {
    "bg": "linear-gradient(150deg,#0b3a5c 0%,#0a1626 70%)",
    "ink": "#EBEBF5"
  },
  "chips": [
    "Docker",
    "Podman",
    "OCI"
  ],
  "backup": "https://drive.google.com/file/d/1xUo7LRbZrVFfAJn41Cu6B4YYZ3fjyI4c/view?usp=drivesdk",
  "sections": [
    {
      "title": "一句话先说清",
      "blocks": [
        {
          "t": "p",
          "html": "Docker 是<b>老一辈</b>（2013 年），统治容器十多年，几乎成了容器的代名词；Podman 是<b>新一辈</b>（2018 年红帽推出），现在是红帽系服务器的默认安装。两者跑的是同一种标准容器，镜像走 OCI 标准、双向互通，命令几乎逐字一样——把 <code>docker run nginx</code> 换成 <code>podman run nginx</code> 就能跑。那到底变了什么？"
        },
        {
          "t": "callout",
          "html": "<b>核心结论</b>：标准相同、真正建容器的运行时相同，唯一的区别是中间有没有一个 root 常驻的「总调度室」dockerd。Docker 是中央集权，Podman 是去中心化；选型不是谁淘汰谁，而是桌面开发选 Docker 系、Linux 服务器长跑且重安全选 Podman"
        },
        {
          "t": "p",
          "html": "打个比方：两家物流公司装的是同一种标准集装箱、用的是同一批装卸工，区别只在公司怎么组织——一家有 24 小时值班的总调度室统一派单，另一家没有调度室，司机自己装卸、留个看守就走。下面按新老定位、架构链路、核心差异、命令、特点、同层选手、选型六条逐项对照，每项都写清区别和影响"
        }
      ]
    },
    {
      "title": "新老定位：谁是谁",
      "blocks": [
        {
          "t": "p",
          "html": "先把两个选手的身份摆正，后面的对照才有参照：Docker 的强项是生态与体验，Podman 的强项是权限模型与集群亲和，这不是新版替代旧版的升级关系，而是两种组织方式的取舍"
        },
        {
          "t": "table",
          "head": [
            "",
            "Docker（旧）",
            "Podman（新）"
          ],
          "rows": [
            [
              "出生",
              "2013 年",
              "2018 年，红帽主导"
            ],
            [
              "地位",
              "统治容器十多年，几乎是容器的代名词",
              "红帽系服务器默认安装"
            ],
            [
              "组织方式",
              "中央集权：一个 root 常驻进程 dockerd 管全部",
              "去中心化：每条命令自己干活，无常驻进程"
            ],
            [
              "比喻",
              "有 24 小时总调度室的物流公司",
              "没有调度室，司机自己装卸、留个看守"
            ],
            [
              "护城河 / 卖点",
              "开发体验成熟、生态完整、团队零上手成本",
              "无单点、默认不用 root、与 K8s 同构"
            ]
          ]
        },
        {
          "t": "p",
          "html": "影响在于：团队已经熟 Docker、工具链围着 Docker 转时，迁移收益主要在安全模型，不在功能；新上 Linux 服务器、又在意最小权限时，Podman 的默认姿势直接更稳"
        }
      ]
    },
    {
      "title": "架构链路对照：一条 run 命令怎么走",
      "blocks": [
        {
          "t": "p",
          "html": "照视频的链路对照图重画如下。看图只看一件事：Docker 的链路中间多了一个橙色的 dockerd，Podman 的链路里没有这个环节"
        },
        {
          "t": "p",
          "html": "<svg viewBox=\"0 0 800 268\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"Docker 与 Podman 架构链路对照图\" style=\"width:100%;height:auto;display:block\"><defs><marker id=\"ah1\" markerWidth=\"8\" markerHeight=\"8\" refX=\"7\" refY=\"4\" orient=\"auto\"><path d=\"M0 0 L8 4 L0 8 z\" fill=\"#FF9F0A\"/></marker></defs><rect x=\"2\" y=\"2\" width=\"796\" height=\"264\" rx=\"14\" fill=\"#0b1e3a\" stroke=\"rgba(64,156,255,.35)\"/><text x=\"24\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\">Docker（旧 · C/S 架构）</text><text x=\"776\" y=\"34\" font-size=\"11.5\" fill=\"#FF9F0A\" text-anchor=\"end\">中间有 root 常驻调度室</text><rect x=\"18\" y=\"48\" width=\"96\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.14)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"66.0\" y=\"73.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">CLI</text><text x=\"66.0\" y=\"92.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">只是前台</text><line x1=\"116\" y1=\"75\" x2=\"128\" y2=\"75\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"130\" y=\"48\" width=\"104\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.14)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"182.0\" y=\"73.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">docker.sock</text><text x=\"182.0\" y=\"92.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">专线电话</text><line x1=\"236\" y1=\"75\" x2=\"248\" y2=\"75\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"250\" y=\"48\" width=\"104\" height=\"54\" rx=\"10\" fill=\"rgba(255,159,10,.16)\" stroke=\"#FF9F0A\" stroke-width=\"1.5\"/><text x=\"302.0\" y=\"73.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">dockerd</text><text x=\"302.0\" y=\"92.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">root 常驻</text><line x1=\"356\" y1=\"75\" x2=\"368\" y2=\"75\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"370\" y=\"48\" width=\"104\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.14)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"422.0\" y=\"73.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">containerd</text><text x=\"422.0\" y=\"92.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">转交调度</text><line x1=\"476\" y1=\"75\" x2=\"488\" y2=\"75\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"490\" y=\"48\" width=\"96\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.14)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"538.0\" y=\"73.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">shim</text><text x=\"538.0\" y=\"92.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">每容器看守</text><line x1=\"588\" y1=\"75\" x2=\"600\" y2=\"75\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"602\" y=\"48\" width=\"84\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.14)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"644.0\" y=\"73.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">runc</text><text x=\"644.0\" y=\"92.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">建容器</text><line x1=\"688\" y1=\"75\" x2=\"700\" y2=\"75\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"702\" y=\"48\" width=\"84\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.14)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"744.0\" y=\"73.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">容器</text><text x=\"744.0\" y=\"92.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">nginx 等</text><text x=\"24\" y=\"128\" font-size=\"12\" fill=\"rgba(235,235,245,.65)\">启动 / 停止 / 日志 / 网络全部归 dockerd 中央管；它挂了或升级，全部容器受影响</text><line x1=\"18\" y1=\"144\" x2=\"782\" y2=\"144\" stroke=\"rgba(235,235,245,.18)\"/><text x=\"24\" y=\"172\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\">Podman（新 · 无守护进程）</text><text x=\"776\" y=\"172\" font-size=\"11.5\" fill=\"#30D158\" text-anchor=\"end\">没有调度室，命令自己干活</text><rect x=\"18\" y=\"186\" width=\"110\" height=\"54\" rx=\"10\" fill=\"rgba(48,209,88,.12)\" stroke=\"#30D158\" stroke-width=\"1.5\"/><text x=\"73.0\" y=\"211.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">CLI</text><text x=\"73.0\" y=\"230.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">本人干活</text><line x1=\"130\" y1=\"213\" x2=\"150\" y2=\"213\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"152\" y=\"186\" width=\"130\" height=\"54\" rx=\"10\" fill=\"rgba(48,209,88,.12)\" stroke=\"#30D158\" stroke-width=\"1.5\"/><text x=\"217.0\" y=\"211.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">crun / runc</text><text x=\"217.0\" y=\"230.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">直接 fork</text><line x1=\"284\" y1=\"213\" x2=\"304\" y2=\"213\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"306\" y=\"186\" width=\"130\" height=\"54\" rx=\"10\" fill=\"rgba(48,209,88,.12)\" stroke=\"#30D158\" stroke-width=\"1.5\"/><text x=\"371.0\" y=\"211.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">容器</text><text x=\"371.0\" y=\"230.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">命令的子进程</text><line x1=\"438\" y1=\"213\" x2=\"458\" y2=\"213\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"460\" y=\"186\" width=\"110\" height=\"54\" rx=\"10\" fill=\"rgba(48,209,88,.12)\" stroke=\"#30D158\" stroke-width=\"1.5\"/><text x=\"515.0\" y=\"211.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">conmon</text><text x=\"515.0\" y=\"230.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">留守看管</text><line x1=\"572\" y1=\"213\" x2=\"592\" y2=\"213\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah1)\"/><rect x=\"594\" y=\"186\" width=\"120\" height=\"54\" rx=\"10\" fill=\"rgba(48,209,88,.12)\" stroke=\"#30D158\" stroke-width=\"1.5\"/><text x=\"654.0\" y=\"211.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">systemd</text><text x=\"654.0\" y=\"230.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">自启 / 重启</text><text x=\"24\" y=\"258\" font-size=\"12\" fill=\"rgba(235,235,245,.65)\">CLI 退出后只留 conmon 收输出、记退出码；开机自启与崩溃重启交给 systemd</text></svg>"
        },
        {
          "t": "table",
          "head": [
            "环节",
            "Docker",
            "Podman"
          ],
          "rows": [
            [
              "你敲的命令",
              "CLI 只是前台，本身不干活",
              "CLI 本人就是干活的"
            ],
            [
              "传令方式",
              "经 docker.sock 把单子递给 dockerd",
              "无中间人，直接执行"
            ],
            [
              "调度",
              "dockerd（root 常驻）→ containerd",
              "无守护进程，fork/exec"
            ],
            [
              "每容器看守",
              "shim",
              "conmon（收输出、记退出码）"
            ],
            [
              "真正建容器",
              "runc",
              "crun / runc"
            ],
            [
              "开机自启、崩溃重启",
              "dockerd 按 restart 策略管",
              "交给 systemd 管（Quadlet 单元）"
            ],
            [
              "网络配置",
              "dockerd 中央管",
              "Netavark（Podman 4+）；rootless 用用户态转发，Podman 5 默认 pasta"
            ]
          ]
        },
        {
          "t": "p",
          "html": "逐环节看影响："
        },
        {
          "t": "ul",
          "items": [
            "<b>CLI 角色不同</b>：Docker 的 CLI 断开不影响容器，因为干活的是 dockerd；Podman 的 CLI 就是容器进程的父进程来源，命令退出后靠 conmon 留守，所以它不需要任何常驻服务",
            "<b>dockerd 是单点也是权限入口</b>：它以 root 常驻、统一管启动停止日志网络，方便是真方便，但它挂了或升级，全部容器一起受影响；live-restore 能让容器在守护进程重启时继续跑，但要手动开启，不是默认",
            "<b>看守环节等价</b>：shim 和 conmon 干的是同一件事——盯着容器进程、收输出、记退出码，区别只是 shim 归 containerd 管、conmon 归 systemd 的服务关系管",
            "<b>生命周期托管不同</b>：Docker 用自己的 restart 策略，Podman 把开机自启和崩溃重启交给 Linux 已有的大管家 systemd，和系统其他服务一套管法，这是迁移时真正要改的地方",
            "<b>网络实现不同</b>：Podman 4 起自研 Netavark 配网络；rootless 时普通用户建不了宿主机网络设备，靠用户态协议栈转发，Podman 5 默认 pasta，性能和端口行为与 root 模式有差别，选型时要算进去"
          ]
        }
      ]
    },
    {
      "title": "核心差异四条：Podman 凭什么挑战",
      "blocks": [
        {
          "t": "p",
          "html": "视频把差异收成四条，照它的图重画成四张卡，再逐条讲清为什么重要"
        },
        {
          "t": "p",
          "html": "<svg viewBox=\"0 0 800 232\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"Podman 核心差异四条图\" style=\"width:100%;height:auto;display:block\"><defs><marker id=\"ah2\" markerWidth=\"8\" markerHeight=\"8\" refX=\"7\" refY=\"4\" orient=\"auto\"><path d=\"M0 0 L8 4 L0 8 z\" fill=\"#FF9F0A\"/></marker></defs><rect x=\"2\" y=\"2\" width=\"796\" height=\"228\" rx=\"14\" fill=\"#0b1e3a\" stroke=\"rgba(64,156,255,.35)\"/><text x=\"24\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\">Podman 凭什么挑战 Docker：四条核心差异</text><rect x=\"18\" y=\"52\" width=\"182\" height=\"118\" rx=\"12\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"109\" y=\"88\" font-size=\"15.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">1 无守护进程</text><text x=\"109\" y=\"118\" font-size=\"12.5\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"middle\">没有 dockerd</text><text x=\"109\" y=\"140\" font-size=\"12.5\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">无单点、无 root 热线</text><rect x=\"214\" y=\"52\" width=\"182\" height=\"118\" rx=\"12\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"305\" y=\"88\" font-size=\"15.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">2 Rootless</text><text x=\"305\" y=\"118\" font-size=\"12.5\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"middle\">容器 root 映射</text><text x=\"305\" y=\"140\" font-size=\"12.5\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">成宿主机普通用户</text><rect x=\"410\" y=\"52\" width=\"182\" height=\"118\" rx=\"12\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"501\" y=\"88\" font-size=\"15.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">3 Pod</text><text x=\"501\" y=\"118\" font-size=\"12.5\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"middle\">多容器共享网络</text><text x=\"501\" y=\"140\" font-size=\"12.5\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">与 K8s YAML 互转</text><rect x=\"606\" y=\"52\" width=\"182\" height=\"118\" rx=\"12\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"697\" y=\"88\" font-size=\"15.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">4 兼容</text><text x=\"697\" y=\"118\" font-size=\"12.5\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"middle\">命令几乎同 Docker</text><text x=\"697\" y=\"140\" font-size=\"12.5\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">OCI 镜像双向互跑</text><text x=\"24\" y=\"202\" font-size=\"12.5\" fill=\"rgba(235,235,245,.65)\">Docker 的护城河：开发体验成熟、生态完整、团队零上手成本；Podman 赢在攻击面小、离集群近</text></svg>"
        },
        {
          "t": "cards",
          "items": [
            {
              "name": "1 无守护进程",
              "en": "Daemonless",
              "desc": "没有 dockerd，就没有单点，也没有一条内部 root 热线；容器就是普通进程，命令退出只留 conmon 看管"
            },
            {
              "name": "2 Rootless",
              "en": "Rootless by Default",
              "desc": "天生为普通用户设计：用户命名空间把容器内 root 映射成宿主机普通用户，容器被攻破也只拿到该用户权限；Docker 后来也加了 rootless，但那是在 root 守护进程架构上打补丁，Podman 是默认如此"
            },
            {
              "name": "3 Pod",
              "en": "Pod & K8s YAML",
              "desc": "名字就来自 Pod：多个容器放一个 Pod 共享网络、用 localhost 互通；能把运行中的 Pod 导出成 K8s YAML，也能单机直接跑 K8s YAML，开发环境和集群近乎无缝"
            },
            {
              "name": "4 兼容",
              "en": "Docker Compatible",
              "desc": "CLI 与 Docker 几乎一致，很多人直接把 docker 别名成 podman；还能按需开 Docker API 兼容服务，依赖 Docker API 的工具照常连；OCI 镜像双向互跑"
            }
          ]
        },
        {
          "t": "p",
          "html": "四条合起来的影响：Podman 的挑战不是功能更多，而是<b>攻击面更小、离集群更近</b>；Docker 的护城河也不是技术独占，而是开发体验、生态完整和团队零上手成本。另有一条组织差异：红帽把 Docker 的活拆给专职工具——Podman 运行、Buildah 构建镜像、Skopeo 在仓库间搬运检查镜像，各管一摊按需组合；Docker 是一个工具包打天下"
        }
      ]
    },
    {
      "title": "常用命令对照：几乎逐字一样",
      "blocks": [
        {
          "t": "p",
          "html": "视频画面里的终端命令是 <code>docker run -d nginx</code>，nerdctl 那页画面是 <code>nerdctl run nginx</code>，写法同源。命令层面两者是同一套语言：日常命令把句首 <code>docker</code> 换成 <code>podman</code> 就能跑，参数同义——<code>-d</code> 后台、<code>--name</code> 命名、<code>-p</code> 端口映射、<code>-v</code> 卷挂载、<code>-e</code> 环境变量、<code>--restart</code> 重启策略写法一致。下表逐条标清哪些只换句首、哪些写法同但托管不同、哪些是独有"
        },
        {
          "t": "table",
          "head": [
            "用途",
            "Docker",
            "Podman",
            "相同？"
          ],
          "rows": [
            [
              "启动容器",
              "<code>docker run -d --name web -p 8080:80 -v /data:/data nginx</code>",
              "<code>podman run -d --name web -p 8080:80 -v /data:/data nginx</code>",
              "✅ 只换句首"
            ],
            [
              "看运行中",
              "<code>docker ps</code>",
              "<code>podman ps</code>",
              "✅"
            ],
            [
              "看全部",
              "<code>docker ps -a</code>",
              "<code>podman ps -a</code>",
              "✅"
            ],
            [
              "看日志",
              "<code>docker logs -f web</code>",
              "<code>podman logs -f web</code>",
              "✅"
            ],
            [
              "启停重启删",
              "<code>docker stop/start/restart/rm web</code>",
              "<code>podman stop/start/restart/rm web</code>",
              "✅"
            ],
            [
              "进容器",
              "<code>docker exec -it web sh</code>",
              "<code>podman exec -it web sh</code>",
              "✅"
            ],
            [
              "拉镜像",
              "<code>docker pull nginx</code>",
              "<code>podman pull nginx</code>",
              "✅"
            ],
            [
              "看镜像",
              "<code>docker images</code>",
              "<code>podman images</code>",
              "✅"
            ],
            [
              "构建镜像",
              "<code>docker build -t 名字 .</code>（底层 BuildKit）",
              "<code>podman build -t 名字 .</code>（底层可走 Buildah）",
              "✅ 命令同，引擎不同"
            ],
            [
              "网络 / 卷",
              "<code>docker network ls</code>、<code>docker volume ls</code>",
              "<code>podman network ls</code>、<code>podman volume ls</code>",
              "✅"
            ],
            [
              "看详情",
              "<code>docker inspect web</code>",
              "<code>podman inspect web</code>",
              "✅"
            ],
            [
              "多容器编排",
              "<code>docker compose up -d</code>（主场）",
              "<code>podman compose up -d</code>（能用，非主场；正统是 Quadlet/systemd）",
              "⚠️ 写法同，托管不同"
            ],
            [
              "建 Pod",
              "无",
              "<code>podman pod create</code>",
              "❌ Podman 独有"
            ],
            [
              "K8s YAML 互转",
              "无",
              "<code>podman kube generate web &gt; pod.yaml</code>、<code>podman kube play pod.yaml</code>",
              "❌ Podman 独有"
            ],
            [
              "多架构构建",
              "<code>docker buildx</code>",
              "无对应（靠 Buildah 分开做）",
              "❌ Docker 独有"
            ],
            [
              "切远程守护进程",
              "<code>docker context</code>",
              "无（没有守护进程可切）",
              "❌ Docker 独有"
            ],
            [
              "仓库间搬运检查镜像",
              "集成在 docker 命令里",
              "专职工具 Skopeo",
              "⚠️ 红帽拆分工具"
            ]
          ]
        },
        {
          "t": "p",
          "html": "不一样的几处都跟架构有关，逐条说影响："
        },
        {
          "t": "ul",
          "items": [
            "<b>编排托管不同</b>：Docker Compose 是一个文件管一堆容器、归 dockerd 调度；Podman 虽有 podman compose，但正统玩法是 Quadlet 单元交给 systemd，迁移时 compose 文件要改成单元文件，这是主要工作量",
            "<b>Pod 与 YAML 是 Podman 独有</b>：本地用 Pod 组织多容器、导出 YAML 上集群，或把集群 YAML 拿回单机跑，Docker 没有对应命令",
            "<b>buildx 与 context 是 Docker 独有</b>：多架构构建和切远程守护进程都依赖常驻 dockerd 与其生态，Podman 无守护进程所以没有",
            "<b>rootless 小差别</b>：普通用户绑不了 1024 以下端口，挂载目录有时要加 <code>:Z</code> 或 <code>:U</code> 处理权限标签；端口都用高位时这条没影响"
          ]
        }
      ]
    },
    {
      "title": "特点逐项对照：区别和影响",
      "blocks": [
        {
          "t": "p",
          "html": "把九个维度摆成一张表，再逐项讲影响；表格负责对齐，文字负责说清为什么在意"
        },
        {
          "t": "table",
          "head": [
            "维度",
            "Docker",
            "Podman"
          ],
          "rows": [
            [
              "守护进程",
              "有，dockerd 以 root 常驻",
              "无，命令退出只留 conmon"
            ],
            [
              "单点风险",
              "dockerd 挂了/升级，全部容器受影响；live-restore 可保容器继续跑，但要手动开",
              "没有守护进程可挂"
            ],
            [
              "权限",
              "能碰 docker.sock ≈ 拿到主机 root；rootless 是后加的补丁",
              "默认 rootless，用户命名空间把容器内 root 映射成宿主机普通用户"
            ],
            [
              "存储隔离",
              "全部容器镜像集中在 /var/lib/docker",
              "各用户分开存：root 在系统目录，普通用户在自己家目录，互不可见"
            ],
            [
              "安全加固",
              "apparmor/seccomp 等",
              "同左，红帽系另有 SELinux 自动给容器打标签，逃逸也碰不到宿主机其他文件"
            ],
            [
              "与 K8s 关系",
              "K8s 早已不用 Docker 做运行时",
              "原生 Pod 概念，YAML 与集群互转，开发环境和集群近乎无缝"
            ],
            [
              "工具组织",
              "一个 docker 包打天下（BuildKit、Desktop、Compose）",
              "拆给专职工具：Podman 运行、Buildah 构建、Skopeo 搬运，各管一摊"
            ],
            [
              "桌面体验",
              "Docker Desktop 最成熟（企业到规模要付费订阅）",
              "Podman Desktop / Rancher Desktop 开源替代"
            ],
            [
              "兼容性",
              "OCI 镜像标准制定者之一",
              "镜像与 Docker 双向互跑；能开 Docker API 兼容服务，旧工具照常连；可把 docker 别名成 podman"
            ]
          ]
        },
        {
          "t": "ul",
          "items": [
            "<b>守护进程与单点</b>：Docker 升级或故障时全部容器一起抖，要靠手动开 live-restore 兜底；Podman 没有守护进程可挂，容器是普通进程，重启策略归 systemd",
            "<b>权限</b>：docker.sock 等于主机 root 入口，谁能碰谁就能让 dockerd 以 root 干任何事，所以 docker 组要当 root 组看；Podman 默认 rootless，容器内 root 只是映射的普通用户，攻破容器拿不到宿主机 root",
            "<b>存储隔离</b>：Docker 全部集中在一个目录，清理和备份简单，但所有用户共享同一套；Podman 各用户分开存、互不可见，多用户机器上天然隔离，代价是镜像可能各存一份",
            "<b>安全加固</b>：两边都有 apparmor/seccomp；红帽系上 Podman 自动给容器打 SELinux 标签，容器逃逸也碰不到宿主机其他文件，多一层防线，非红帽系这条收益打折",
            "<b>K8s 关系</b>：K8s 运行时早已不用 Docker，集群里是 containerd 等；Podman 的 Pod 与 YAML 互转让本地和集群同构，适合要往 K8s 走的团队",
            "<b>工具组织</b>：Docker 一体化省心但绑生态；红帽拆分后每个工具只干一件事、可单独替换，构建用 Buildah、搬运检查用 Skopeo，组合自由但要多学几个名字",
            "<b>桌面与成本</b>：Docker Desktop 体验最成熟，但企业到一定规模要付费订阅，选型要算这笔钱；Podman Desktop、Rancher Desktop 是开源替代",
            "<b>兼容与迁移</b>：OCI 镜像双向互跑、命令近乎逐字等价，真要迁主要是改托管方式（compose 改 Quadlet/systemd）和 rootless 下的端口、卷权限细节，不是重写应用"
          ]
        }
      ]
    },
    {
      "title": "同层其他选手：不止这两个",
      "blocks": [
        {
          "t": "p",
          "html": "视频把同一层的其他技术也过了一遍，选型时它们各占一个位置："
        },
        {
          "t": "ul",
          "items": [
            "<b>nerdctl</b>：containerd 官方 CLI，命令几乎同 Docker，直驱 containerd 无调度室；机器已是 K8s 节点、底下是 containerd 时，用它直接排障最顺",
            "<b>Apple container</b>：苹果 2025 年开源，在 Mac 上跑 Linux 容器，每容器一个轻量虚拟机；要原生强隔离时看它",
            "<b>LXC / Incus</b>：系统容器，装的是整套操作系统，像轻量虚拟机；要完整 OS 环境、替代传统虚拟机或长驻开发环境时用，不是应用容器那条线",
            "<b>桌面端</b>：除 Docker Desktop 外，Podman Desktop、Rancher Desktop（内置 K3s）、OrbStack（Mac 轻量）、Colima（开源）；选桌面工具先看系统、付费与是否要内置 K8s",
            "<b>运行时层</b>：crun 用 C 写、启动快内存小；youki 用 Rust 保内存安全；跑不可信负载的特殊运行时有 gVisor（用户态实现内核、拦截系统调用）、Kata Containers（每容器套轻量虚拟机）、Firecracker（AWS 微虚拟机），都是拿一点性能换强得多的隔离",
            "<b>构建工具</b>：Docker 默认 BuildKit，红帽系用 Buildah，产出都是标准 OCI 镜像，所以构建工具可以换、镜像不用换"
          ]
        }
      ]
    },
    {
      "title": "选型六条：什么情况选哪一个、为什么",
      "blocks": [
        {
          "t": "p",
          "html": "照视频的选型指南图重画，再逐条写清情况、选择和理由"
        },
        {
          "t": "p",
          "html": "<svg viewBox=\"0 0 800 392\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"容器产品选型指南图\" style=\"width:100%;height:auto;display:block\"><defs><marker id=\"ah3\" markerWidth=\"8\" markerHeight=\"8\" refX=\"7\" refY=\"4\" orient=\"auto\"><path d=\"M0 0 L8 4 L0 8 z\" fill=\"#FF9F0A\"/></marker></defs><rect x=\"2\" y=\"2\" width=\"796\" height=\"388\" rx=\"14\" fill=\"#0b1e3a\" stroke=\"rgba(64,156,255,.35)\"/><text x=\"24\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\">选型指南：什么情况选哪一个</text><rect x=\"18\" y=\"52\" width=\"764\" height=\"46\" rx=\"10\" fill=\"rgba(64,156,255,.10)\" stroke=\"rgba(64,156,255,.4)\"/><text x=\"44\" y=\"81\" font-size=\"15\" font-weight=\"700\" fill=\"#FF9F0A\" text-anchor=\"middle\">01</text><text x=\"76\" y=\"81\" font-size=\"13.5\" font-weight=\"700\" fill=\"#EBEBF5\">开发协作 / 桌面工具</text><text x=\"764\" y=\"81\" font-size=\"13\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"end\">Docker Desktop；避付费选 Podman / Rancher Desktop</text><rect x=\"18\" y=\"106\" width=\"764\" height=\"46\" rx=\"10\" fill=\"rgba(64,156,255,.10)\" stroke=\"rgba(64,156,255,.4)\"/><text x=\"44\" y=\"135\" font-size=\"15\" font-weight=\"700\" fill=\"#FF9F0A\" text-anchor=\"middle\">02</text><text x=\"76\" y=\"135\" font-size=\"13.5\" font-weight=\"700\" fill=\"#EBEBF5\">服务器</text><text x=\"764\" y=\"135\" font-size=\"13\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"end\">Podman（默认 rootless，无守护进程）</text><rect x=\"18\" y=\"160\" width=\"764\" height=\"46\" rx=\"10\" fill=\"rgba(64,156,255,.10)\" stroke=\"rgba(64,156,255,.4)\"/><text x=\"44\" y=\"189\" font-size=\"15\" font-weight=\"700\" fill=\"#FF9F0A\" text-anchor=\"middle\">03</text><text x=\"76\" y=\"189\" font-size=\"13.5\" font-weight=\"700\" fill=\"#EBEBF5\">K8s 节点</text><text x=\"764\" y=\"189\" font-size=\"13\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"end\">nerdctl（直驱 containerd）</text><rect x=\"18\" y=\"214\" width=\"764\" height=\"46\" rx=\"10\" fill=\"rgba(64,156,255,.10)\" stroke=\"rgba(64,156,255,.4)\"/><text x=\"44\" y=\"243\" font-size=\"15\" font-weight=\"700\" fill=\"#FF9F0A\" text-anchor=\"middle\">04</text><text x=\"76\" y=\"243\" font-size=\"13.5\" font-weight=\"700\" fill=\"#EBEBF5\">系统环境</text><text x=\"764\" y=\"243\" font-size=\"13\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"end\">LXC / Incus（系统容器，像轻量虚拟机）</text><rect x=\"18\" y=\"268\" width=\"764\" height=\"46\" rx=\"10\" fill=\"rgba(64,156,255,.10)\" stroke=\"rgba(64,156,255,.4)\"/><text x=\"44\" y=\"297\" font-size=\"15\" font-weight=\"700\" fill=\"#FF9F0A\" text-anchor=\"middle\">05</text><text x=\"76\" y=\"297\" font-size=\"13.5\" font-weight=\"700\" fill=\"#EBEBF5\">多租户隔离 / 沙箱运行时</text><text x=\"764\" y=\"297\" font-size=\"13\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"end\">gVisor / Kata / Firecracker</text><rect x=\"18\" y=\"322\" width=\"764\" height=\"46\" rx=\"10\" fill=\"rgba(64,156,255,.10)\" stroke=\"rgba(64,156,255,.4)\"/><text x=\"44\" y=\"351\" font-size=\"15\" font-weight=\"700\" fill=\"#FF9F0A\" text-anchor=\"middle\">06</text><text x=\"76\" y=\"351\" font-size=\"13.5\" font-weight=\"700\" fill=\"#EBEBF5\">高密度部署</text><text x=\"764\" y=\"351\" font-size=\"13\" fill=\"rgba(235,235,245,.85)\" text-anchor=\"end\">运行时用 crun（C 写，快而省）</text><text x=\"24\" y=\"384\" font-size=\"12\" fill=\"rgba(235,235,245,.65)\">全部遵循 OCI 标准可自由组合，这是分层架构的好处</text></svg>"
        },
        {
          "t": "cards",
          "items": [
            {
              "name": "① 个人开发 / 团队协作",
              "en": "Desktop First",
              "desc": "情况：主要在 Windows/macOS 上开发、团队要统一环境。选 Docker Desktop，因为体验最成熟、生态完整、零上手成本；想避付费或要开源，选 Podman Desktop 或 Rancher Desktop（后者还内置 K3s）；Mac 上想要轻量选 OrbStack；要每容器强隔离看 Apple container"
            },
            {
              "name": "② Linux 服务器长跑",
              "en": "Podman on Servers",
              "desc": "情况：业务在 Linux 服务器长跑，尤其红帽系，安全与最小权限要求高。选 Podman，因为默认 rootless、无守护进程单点、systemd 托管生命周期，攻击面最小"
            },
            {
              "name": "③ 已是 K8s 节点",
              "en": "nerdctl for Nodes",
              "desc": "情况：机器已经是 K8s 节点，底下运行时是 containerd，需要直接看容器排障。选 nerdctl，因为它直驱 containerd、命令又几乎同 Docker，不用再装一套引擎"
            },
            {
              "name": "④ 要完整操作系统",
              "en": "LXC / Incus",
              "desc": "情况：需要整套 OS 环境，替代传统虚拟机或做长驻开发环境。选 LXC/Incus，因为它们是系统容器、像轻量虚拟机，应用容器给不了完整系统"
            },
            {
              "name": "⑤ 不可信负载",
              "en": "Strong Isolation",
              "desc": "情况：多租户平台、在线判题、跑用户上传代码，负载不可信。把运行时换成 gVisor、Kata Containers 或 Firecracker，因为普通容器共享宿主机内核，隔离不够；它们拿性能换强隔离"
            },
            {
              "name": "⑥ 高密度部署",
              "en": "crun Runtime",
              "desc": "情况：对启动速度和内存极敏感、高密度塞很多容器。运行时选 crun，因为它用 C 写、启动快、内存占用小"
            }
          ]
        },
        {
          "t": "p",
          "html": "<svg viewBox=\"0 0 800 252\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"容器分层组合图\" style=\"width:100%;height:auto;display:block\"><defs><marker id=\"ah4\" markerWidth=\"8\" markerHeight=\"8\" refX=\"7\" refY=\"4\" orient=\"auto\"><path d=\"M0 0 L8 4 L0 8 z\" fill=\"#FF9F0A\"/></marker></defs><rect x=\"2\" y=\"2\" width=\"796\" height=\"248\" rx=\"14\" fill=\"#0b1e3a\" stroke=\"rgba(64,156,255,.35)\"/><text x=\"24\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\">分层组合：每层可换，全部遵循 OCI</text><text x=\"24\" y=\"86\" font-size=\"14\" font-weight=\"700\" fill=\"#FF9F0A\">引擎</text><rect x=\"110\" y=\"52\" width=\"200\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"210.0\" y=\"77.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Podman</text><text x=\"210.0\" y=\"96.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\"></text><rect x=\"334\" y=\"52\" width=\"200\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"434.0\" y=\"77.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Docker</text><text x=\"434.0\" y=\"96.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\"></text><rect x=\"558\" y=\"52\" width=\"200\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"658.0\" y=\"77.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">nerdctl</text><text x=\"658.0\" y=\"96.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\"></text><text x=\"24\" y=\"152\" font-size=\"14\" font-weight=\"700\" fill=\"#FF9F0A\">构建</text><rect x=\"110\" y=\"118\" width=\"200\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"210.0\" y=\"143.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Buildah</text><text x=\"210.0\" y=\"162.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\"></text><rect x=\"334\" y=\"118\" width=\"200\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"434.0\" y=\"143.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">BuildKit</text><text x=\"434.0\" y=\"162.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\"></text><rect x=\"558\" y=\"118\" width=\"200\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"658.0\" y=\"143.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">OCI 镜像</text><text x=\"658.0\" y=\"162.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\"></text><text x=\"24\" y=\"218\" font-size=\"14\" font-weight=\"700\" fill=\"#FF9F0A\">运行时</text><rect x=\"110\" y=\"184\" width=\"200\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"210.0\" y=\"209.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">runc</text><text x=\"210.0\" y=\"228.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\"></text><rect x=\"334\" y=\"184\" width=\"200\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"434.0\" y=\"209.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">crun</text><text x=\"434.0\" y=\"228.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\"></text><rect x=\"558\" y=\"184\" width=\"200\" height=\"54\" rx=\"10\" fill=\"rgba(64,156,255,.12)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"658.0\" y=\"209.0\" font-size=\"14.5\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">youki</text><text x=\"658.0\" y=\"228.0\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\"></text><text x=\"24\" y=\"244\" font-size=\"12\" fill=\"rgba(235,235,245,.65)\">引擎、构建、运行时三层自由组合，镜像同为 OCI 标准，这是分层架构的好处</text></svg>"
        },
        {
          "t": "p",
          "html": "分散的选型点一并说清（复查确认：选型编号只有六条，没有第七条，下面几点在六条之外）：<b>Colima</b> 只在桌面工具盘点里出现，没进选型第一条；<b>youki</b> 是运行时选项，但没有对应编号规则；<b>构建工具</b>选 BuildKit 还是 Buildah 也没有编号规则，两者都产出 OCI 镜像；<b>Docker Desktop 企业付费</b>要算进选型成本，这正是第一条里开源替代的由来；<b>沙箱运行时</b>的取舍是拿一部分性能换比普通容器强得多的隔离。"
        },
        {
          "t": "p",
          "html": "分散的选型点一并说清：<b>桌面工具</b>先看系统与付费（Docker Desktop 成熟但企业收费，Podman/Rancher Desktop 开源，OrbStack 轻量，Apple container 强隔离）；<b>运行时</b>按隔离与性能选（默认 runc/crun，不可信负载上 gVisor/Kata/Firecracker，极致密度用 crun）；<b>构建工具</b>跟生态走（Docker 系 BuildKit、红帽系 Buildah，镜像同为 OCI 不互斥）；<b>系统容器</b>只在要完整 OS 时选 LXC/Incus，别拿它替代应用容器。全部遵循 OCI 标准可自由组合，这是分层架构的好处——选错一层，换那一层就行，不用推倒重来"
        }
      ]
    },
    {
      "title": "本机结论：新加坡机现在换不值",
      "blocks": [
        {
          "t": "p",
          "html": "拿自己的机器对一遍（2026-12-17 实查）：Ubuntu 24.04 + Docker 29.1.3，9 个容器运行中、8 个 Compose 项目；端口全绑 127.0.0.1、无特权容器、多数容器非 root 用户、docker 组为空只有 sudo 能碰 socket，安全姿势已经很好"
        },
        {
          "t": "ul",
          "items": [
            "<b>判断</b>：现在换 Podman 不值——rootless 与无单点两大卖点的收益，已被现有做法抵掉大半；成本在 8 个项目改 Quadlet、部署脚本改命令、rootless UID 映射对账，且 Ubuntu 源 Podman 4.9 偏旧、吃不到 Podman 5 的 pasta 网络",
            "<b>时机</b>：换机或整机大重建时一次性切新版 Podman + Quadlet；现在先开 live-restore、清构建缓存与旧镜像（约 10GB）",
            "<b>可迁性</b>：无特权容器、无特殊设备、标准 OCI 镜像、数据都在宿主机目录，本就是 Podman 迁移最顺的那种机器，缺的只是一个合适的窗口"
          ]
        },
        {
          "t": "p",
          "html": "来源：本文整理自抖音「海边的kafka」《抽丝剥茧搞定中间件与架构系列｜云原生容器｜podman凭什么挑战docker，它的架构和生态是什么》（时长约 8 分 02 秒）；原视频：<a href=\"https://www.douyin.com/video/7720111504918179571\">douyin.com/video/7720111504918179571</a>；命令对照表为按视频「CLI 几乎一致」结论补齐的常用命令，本机结论为 2026-12-17 服务器实查"
        }
      ]
    }
  ]
};
