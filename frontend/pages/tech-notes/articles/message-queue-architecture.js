/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["message-queue-architecture"]={
  "id": "message-queue-architecture",
  "title": "消息队列三巨头：RabbitMQ、Kafka、RocketMQ 底层架构与选型核查",
  "shortTitle": "消息队列三巨头",
  "category": "中间件",
  "status": "已完成",
  "date": "2026-12-21",
  "tags": [
    "消息队列",
    "RabbitMQ",
    "Kafka",
    "RocketMQ",
    "中间件",
    "选型",
    "outbox",
    "大白讲技术"
  ],
  "desc": "三者干同一类活，底层却完全不同：RabbitMQ 重路由逐条确认、Kafka 砍路由换分区日志高吞吐、RocketMQ 单 CommitLog 加事务与定时消息；附主流 11 家对照、原理补充与 24 条说法逐条核查",
  "cover": {
    "bg": "linear-gradient(150deg,#7c2d12 0%,#1c0a02 70%)",
    "ink": "#FFE9A8"
  },
  "chips": [
    "RabbitMQ",
    "Kafka",
    "RocketMQ",
    "消息队列",
    "选型核查",
    "大白讲技术"
  ],
  "backup": "https://drive.google.com/file/d/184o1a92tOHS32TCx0Bz6RakPNWhzEMC4/view?usp=drivesdk",
  "popups": {
    "kafka": {
      "title": "Apache Kafka",
      "url": "https://kafka.apache.org/",
      "html": "<img src=\"images/mq-kafka-sendfile.jpg\" alt=\"图：sendfile零拷贝，数据从页缓存直达网卡不经用户态（视频03:10帧）\" loading=\"lazy\" style=\"display:block;width:100%;height:auto;border-radius:12px;margin:8px 0 4px\"><span style=\"display:block;font-size:12px;opacity:.75;margin-bottom:8px\">图：sendfile零拷贝，数据从页缓存直达网卡不经用户态（视频03:10帧）</span><img src=\"images/mq-kafka-offset.jpg\" alt=\"图：两个消费组各记offset，同一份日志各读各的、可回放（视频03:40帧）\" loading=\"lazy\" style=\"display:block;width:100%;height:auto;border-radius:12px;margin:8px 0 4px\"><span style=\"display:block;font-size:12px;opacity:.75;margin-bottom:8px\">图：两个消费组各记offset，同一份日志各读各的、可回放（视频03:40帧）</span><b>是什么：</b>分布式日志，不是传统队列。消息按主题加分区只往后追加写，消费者自己记 offset 读到哪。<br><b>原理：</b>顺序写磁盘加页缓存加 sendfile 零拷贝换高吞吐；多副本 Leader/Follower，ISR 内选新 Leader；4.0 起 KRaft 替代 ZooKeeper。<br><b>强：</b>海量事件、日志流、保留期内回放重算。<br><b>弱：</b>路由弱，主题和分区太多会拖慢，事务管不到业务数据库。<br><b>适合：</b>行为埋点、事件流、审计回放。"
    },
    "redpanda": {
      "title": "Redpanda",
      "url": "https://www.redpanda.com/",
      "html": "<b>是什么：</b>兼容 Kafka 协议的 C++ 本体实现，客户端还是 Kafka 那套。<br><b>原理：</b>每核一线程的架构减少锁竞争，不依赖 JVM 和 ZooKeeper，部署更轻。<br><b>强：</b>同 Kafka 路径下延迟和运维更省。<br><b>弱：</b>生态和资料比 Kafka 少，选它等于押兼容层。<br><b>适合：</b>想要 Kafka 模型又嫌 Kafka 重的场景。"
    },
    "pulsar": {
      "title": "Apache Pulsar",
      "url": "https://pulsar.apache.org/",
      "html": "<b>是什么：</b>队列加流二合一，存算分离。<br><b>原理：</b>Broker 只管收发，存储交给 BookKeeper 分布式日志，扩容和存储分开扩；多租户和分层存储是它的招牌。<br><b>强：</b>多租户、海量主题、跨地域复制。<br><b>弱：</b>组件多、运维复杂，小规模用是杀鸡用牛刀。<br><b>适合：</b>平台级消息服务、多业务线共用一套。"
    },
    "rabbitmq": {
      "title": "RabbitMQ",
      "url": "https://www.rabbitmq.com/",
      "html": "<img src=\"images/mq-rabbit-backlog.jpg\" alt=\"图：积压一千万条时消息在内存和磁盘间倒腾，吞吐掉下来（视频01:35帧）\" loading=\"lazy\" style=\"display:block;width:100%;height:auto;border-radius:12px;margin:8px 0 4px\"><span style=\"display:block;font-size:12px;opacity:.75;margin-bottom:8px\">图：积压一千万条时消息在内存和磁盘间倒腾，吞吐掉下来（视频01:35帧）</span><b>是什么：</b>交换机加队列的经典消息代理，像邮局分拣中心。<br><b>原理：</b>交换机按绑定规则精确、通配符、广播路由；一条 TCP 连接多 Channel 多路复用；发布确认与消费确认两段分开，未确认不删；quorum 队列做复制高可用。<br><b>强：</b>复杂路由、低延迟、优先级队列原生支持。<br><b>弱：</b>深积压是已知弱点，海量堆积不如日志型。<br><b>适合：</b>邮件发放、奖励结算、异步任务分发。"
    },
    "rocketmq": {
      "title": "Apache RocketMQ",
      "url": "https://rocketmq.apache.org/",
      "html": "<img src=\"images/mq-rocket-commitlog.jpg\" alt=\"图：所有主题混写同一个CommitLog，ConsumeQueue索引每条20字节（视频05:15帧）\" loading=\"lazy\" style=\"display:block;width:100%;height:auto;border-radius:12px;margin:8px 0 4px\"><span style=\"display:block;font-size:12px;opacity:.75;margin-bottom:8px\">图：所有主题混写同一个CommitLog，ConsumeQueue索引每条20字节（视频05:15帧）</span><b>是什么：</b>阿里巴巴开源的业务消息系统，主题加分片。<br><b>原理：</b>所有主题同写一个 CommitLog 纯顺序写，ConsumeQueue 索引每条 20 字节；NameServer 无状态互不通信、Broker 向全部发心跳；事务消息半消息加 Broker 回查，定时消息可指定时刻。<br><b>强：</b>交易、延时、顺序、事务消息齐全。<br><b>弱：</b>Java 生态最成熟，C++ 和 Node 相对弱。<br><b>适合：</b>充值、交易、活动到期、超时取消。"
    },
    "artemis": {
      "title": "ActiveMQ Artemis",
      "url": "https://activemq.apache.org/components/artemis/",
      "html": "<b>是什么：</b>多协议代理，Java 生态老牌。<br><b>原理：</b>一套内核同时支持 AMQP、MQTT、STOMP、OpenWire 等协议，地址模型做路由和队列。<br><b>强：</b>协议全、企业 Java 系统对接方便。<br><b>弱：</b>新项目热度不如三巨头，资料更新慢。<br><b>适合：</b>已有 Java 企业系统、要多协议接入。"
    },
    "nats": {
      "title": "NATS + JetStream",
      "url": "https://nats.io/",
      "html": "<b>是什么：</b>轻量发布订阅加 JetStream 持久层。<br><b>原理：</b>核心 NATS 只管快发快收不存，JetStream 在上面加持久化、回放和确认；单二进制部署极轻。<br><b>强：</b>服务间轻量通知、边缘和物联网。<br><b>弱：</b>复杂路由和事务不如三巨头，生态小。<br><b>适合：</b>微服务通知、任务分发、边缘消息。"
    },
    "redis": {
      "title": "Redis Streams",
      "url": "https://redis.io/docs/latest/develop/data-types/streams/",
      "html": "<b>是什么：</b>Redis 内置的流数据类型，消费组加确认。<br><b>原理：</b>消息追加进流，消费组记各自读到哪，未确认的留在待确认列表可重领；数据在内存加持久化兜底。<br><b>强：</b>已经有 Redis 就零新增组件，上手最快。<br><b>弱：</b>内存成本、积压和回放能力有限，不是专用队列。<br><b>适合：</b>轻量任务队列、已有 Redis 的中小场景。"
    },
    "sqs": {
      "title": "Amazon SQS",
      "url": "https://aws.amazon.com/sqs/",
      "html": "<b>是什么：</b>AWS 云托管队列，不用自己运维。<br><b>原理：</b>标准队列至少一次加尽力顺序，FIFO 队列严格顺序加去重；可见性超时防重复处理。<br><b>强：</b>免运维、弹性扩缩、和 AWS 服务打通。<br><b>弱：</b>绑定 AWS，延迟和功能受云厂商限制。<br><b>适合：</b>已经上 AWS 的业务消息。"
    },
    "azure": {
      "title": "Azure Service Bus",
      "url": "https://azure.microsoft.com/en-us/products/service-bus/",
      "html": "<b>是什么：</b>微软 Azure 云托管队列加主题订阅。<br><b>原理：</b>队列点对点、主题一对多，带会话顺序、死信和事务等企业功能。<br><b>强：</b>企业功能全、和 Azure 打通。<br><b>弱：</b>绑定 Azure，跨云迁移成本高。<br><b>适合：</b>已经上 Azure 的业务消息。"
    },
    "pubsub": {
      "title": "Google Pub/Sub",
      "url": "https://cloud.google.com/pubsub",
      "html": "<b>是什么：</b>Google Cloud 云托管发布订阅。<br><b>原理：</b>主题加订阅，至少一次投递，靠确认和重试保证不丢，全球多地域自动复制。<br><b>强：</b>免运维、全球分发、和 Google 数据服务打通。<br><b>弱：</b>绑定 Google Cloud，顺序要额外配置。<br><b>适合：</b>已经上 Google Cloud 的事件分发。"
    }
  },
  "sections": [
    {
      "title": "为什么需要消息队列",
      "blocks": [
        {
          "t": "p",
          "html": "下单成功之后，扣库存、发优惠券、通知物流、写报表，哪一步都不该堵住下单本身。消息队列干的就是把<b>非核心流程拆出去异步执行</b>、把瞬时洪峰挡在队列里<b>削峰填谷</b>、让上下游最终达成一致；生产者只管发，消费者按自己的节奏收"
        },
        {
          "t": "p",
          "html": "但三家主流产品的底层完全不是一回事：<b>RabbitMQ</b> 像邮局分拣中心，强在按规则把每封信分发给对的人；<b>Kafka</b> 像一条只往前写的流水账河，强在海量事件存下来反复回放；<b>RocketMQ</b> 像电商订单流水线，强在业务消息不丢、能延时、能事务。拿错模型，比拿错品牌更麻烦"
        },
        {
          "t": "callout",
          "html": "<b>本文口径</b>：机制讲解整理自文末原视频并逐条核查，24 条说法中正确 13 条、基本正确但简化 8 条、错误或过绝对 2 条、数字未核实 1 条；未核实的定数不采信，见第四节"
        }
      ]
    },
    {
      "title": "主流 11 家：哪一家、哪个国家谁生产",
      "blocks": [
        {
          "t": "p",
          "html": "先把市面主流消息系统摆全：产地、模型、C++ / Java / Node 三语言能不能对接、适合什么场景，一张表看完，点名字弹出具体分析"
        },
        {
          "t": "p",
          "html": "<img src=\"https://raw.githubusercontent.com/Kenguba/xyzt-fds-game-backend/main/%E6%96%87%E6%A1%A3/images/%E6%B6%88%E6%81%AF%E9%98%9F%E5%88%97%E9%80%89%E5%9E%8B%E8%AE%A8%E8%AE%BA.png\" alt=\"消息队列选型讨论：主流11家对照与三家底层机制卡\" loading=\"lazy\" style=\"display:block;width:100%;height:auto;border-radius:14px\">"
        },
        {
          "t": "table",
          "head": [
            "名称",
            "国家 / 生产方",
            "模型",
            "三语言对接"
          ],
          "rows": [
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"kafka\"><b>Apache Kafka</b></a>",
              "美国 · LinkedIn",
              "主题+分区，分布式日志",
              "C++·Node 社区成熟 / Java 官方"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"redpanda\"><b>Redpanda</b></a>",
              "美国 · Redpanda Data",
              "兼容 Kafka 协议，C++ 本体",
              "同 Kafka 路径"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"pulsar\"><b>Apache Pulsar</b></a>",
              "美国 · Yahoo",
              "队列+流二合一，存算分离",
              "三语言均官方"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"rabbitmq\"><b>RabbitMQ</b></a>",
              "英国 · Rabbit Technologies",
              "交换机+队列，复杂路由",
              "C++·Node 社区成熟 / Java 官方"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"rocketmq\"><b>Apache RocketMQ</b></a>",
              "中国 · 阿里巴巴",
              "主题+分片，延时/事务消息",
              "Java 最成熟，C++·Node 相对弱"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"artemis\"><b>ActiveMQ Artemis</b></a>",
              "美国 · Red Hat / JBoss",
              "多协议代理，Java 生态",
              "Java 官方，C++·Node 相对弱"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"nats\"><b>NATS + JetStream</b></a>",
              "美国 · Apcera / Synadia",
              "发布订阅 + JetStream 持久层",
              "官方 C / Java / Node"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"redis\"><b>Redis Streams</b></a>",
              "意大利 · Salvatore Sanfilippo",
              "流+消费组，复用已有 Redis",
              "三语言社区成熟"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"sqs\"><b>Amazon SQS</b></a>",
              "美国 · Amazon",
              "云托管队列",
              "三语言均官方 SDK"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"azure\"><b>Azure Service Bus</b></a>",
              "美国 · Microsoft",
              "云托管队列/主题",
              "三语言均官方 SDK"
            ],
            [
              "<a href=\"#/doc/message-queue-architecture\" data-pop=\"pubsub\"><b>Google Pub/Sub</b></a>",
              "美国 · Google",
              "云托管发布订阅",
              "三语言均官方 SDK"
            ]
          ]
        },
        {
          "t": "p",
          "html": "能不能跨语言对接，不看消息系统本体用什么语言写，而看有没有该语言的客户端库；生产者用 Node 发、消费者用 C++ 收成立，前提是各方约好消息内容格式，如 JSON 或 Protocol Buffers"
        }
      ]
    },
    {
      "title": "三家底层机制对照",
      "blocks": [
        {
          "t": "table",
          "head": [
            "机制",
            "RabbitMQ",
            "Kafka",
            "RocketMQ"
          ],
          "rows": [
            [
              "<b>路由</b>",
              "交换机按绑定规则路由，精确、通配符、广播三类，另有按消息头匹配",
              "砍复杂路由，生产者直接选主题与分区",
              "主题加标签过滤，路由能力居中"
            ],
            [
              "<b>连接</b>",
              "一条 TCP 连接多 Channel 多路复用，一线程一信道",
              "生产者与消费者直连分区 Leader",
              "客户端先问 NameServer 拿路由再直连 Broker"
            ],
            [
              "<b>存储</b>",
              "队列逐条存取，确认后删除，流模式可保留回放",
              "分区日志顺序追加写，Segment 分段加稀疏索引定位",
              "所有主题同写一个 CommitLog 纯顺序写，ConsumeQueue 索引每条 20 字节"
            ],
            [
              "<b>确认</b>",
              "发布确认与消费确认两段分开，未确认不删",
              "写入确认靠副本同步配置，消费进度记 offset",
              "发送与消费确认分开，失败重试有上限、超限进死信队列"
            ],
            [
              "<b>高可用</b>",
              "镜像与 quorum 队列复制",
              "多副本 Leader 与 Follower，ISR 内选新 Leader，4.0 起 KRaft 替代 ZooKeeper",
              "NameServer 无状态互不通信、Broker 向全部发心跳"
            ],
            [
              "<b>性能路子</b>",
              "低延迟、重路由，深积压是已知弱点",
              "页缓存加 sendfile 零拷贝（启用 TLS 时零拷贝不适用）、批量顺序写换高吞吐",
              "单日志顺序写加索引随机读靠页缓存扛"
            ],
            [
              "<b>事务与延迟</b>",
              "延迟靠插件或死信队列绕",
              "事务只管内部读处理写，管不到业务数据库",
              "半消息加本地事务后提交或作废、Broker 主动回查，定时消息可指定时刻但有最长范围限制"
            ],
            [
              "<b>回放</b>",
              "普通队列不可回放，流模式可",
              "保留期内按 offset 回拨重算",
              "保留期内可按时间回溯"
            ]
          ]
        },
        {
          "t": "p",
          "html": "顺序口径三家一致：<b>只保证分片内顺序</b>。RabbitMQ 单队列单消费者基本先来先出，多消费者会乱序；Kafka 与 RocketMQ 同分区或同分片内有序，跨分片不保证；要顺序就按业务键做分片键"
        }
      ]
    },
    {
      "title": "原理补充：投递、顺序、背压与清理",
      "blocks": [
            {
                  "t": "p",
                  "html": "视频讲了三家怎么存、怎么路由，没讲透消息到底保证到什么程度。先说投递语义：<b>至少一次</b>是三家实际落地的默认口径，生产者确认加消费确认都开时消息不丢，但确认丢失会重发，所以同一条可能到两次；<b>精确一次</b>只在很窄的边界内成立，Kafka 的事务加幂等生产者能保证它内部读、处理、写这一段不重复，管不到你的业务数据库。跨系统要不重复，靠的不是队列本身，而是消费端拿业务唯一键做<b>幂等</b>，重复到了直接跳过"
            },
            {
                  "t": "table",
                  "head": [
                        "原理",
                        "RabbitMQ",
                        "Kafka",
                        "RocketMQ"
                  ],
                  "rows": [
                        [
                              "<b>顺序与分区键</b>",
                              "单队列单消费者先来先出，多消费者并行就乱序",
                              "同分区内有序，分区键决定同一业务落同一分区，如按订单号或玩家编号取键",
                              "同分片内有序，顺序消息按分片键选同一队列"
                        ],
                        [
                              "<b>背压与积压</b>",
                              "队列深积压会拖慢节点，靠限流、告警和加消费者，生产者要能被拒绝或降速",
                              "积压就是日志变长，消费者落后多少看 offset 差，扩分区和加消费者追赶",
                              "积压看消费位点差，靠扩容队列和消费者，超限重试进死信队列"
                        ],
                        [
                              "<b>再平衡</b>",
                              "消费者上下线时未确认消息重新投递给别人",
                              "消费组扩缩容触发分区再分配，分配期间暂停消费，处理一半的可能被别人重做",
                              "消费者组内队列重新分配，未确认的同样会重投"
                        ],
                        [
                              "<b>旧消息清理</b>",
                              "确认后删除，流模式按保留策略清理",
                              "按保留期或大小删旧段，或日志压缩只留每个键最新一条，适合存状态快照",
                              "按保留期删旧 CommitLog，过期不可回溯"
                        ],
                        [
                              "<b>优先级</b>",
                              "原生支持优先级队列，高优先先投递",
                              "无原生优先级，靠拆高低两个主题分别消费模拟",
                              "经典版无原生优先级，同样靠拆主题或拆队列模拟"
                        ]
                  ]
            },
            {
                  "t": "p",
                  "html": "监控别只看队列里剩多少条，要看<b>积压增速和最老一条等了多久</b>：条数大但在快速下降是削峰正常工作，条数不大但最老一条越等越久才是消费者卡死。再加生产速率、消费速率、确认失败和死信新增这几个数，队列要爆之前先在这几处露头；告警阈值按业务能忍的延迟定，不按条数拍脑袋"
            }
      ]
},
    {
      "title": "24 条核查：哪些说法不能照单全收",
      "blocks": [
        {
          "t": "p",
          "html": "原视频主线与机制讲解质量高，三家定位、存储模型、事务边界都讲对了；问题集中在<b>把量级感说成定数</b>与两处过绝对表述"
        },
        {
          "t": "table",
          "head": [
            "说法",
            "判定",
            "修正口径"
          ],
          "rows": [
            [
              "延迟能压到毫秒以内，画面标 &lt; 1 ms",
              "<b>错误或过绝对</b>",
              "同机房轻载可达亚毫秒到数毫秒，但无此保证；确认、持久化、复制、积压都会抬高，只能写低延迟"
            ],
            [
              "消费失败不断重试直到发出去",
              "<b>错误或过绝对</b>",
              "重试有上限，超限进死信队列等人工排查，消费端还必须幂等"
            ],
            [
              "单机每秒 961,939 条",
              "<b>数字未核实</b>",
              "LinkedIn 2014 基准原文是 3 台机器约 202 万条/秒、单生产者约 82 万、单消费者约 94 万，该数字找不到对应项，不采信"
            ],
            [
              "单机吞吐停在万级、每天 300 亿条",
              "基本正确但简化",
              "量级感对、数字偏低或属假设量级，随消息大小、确认与持久化开关、硬件变化，不可当定版数字"
            ],
            [
              "NameServer 挂一半剩一台照常",
              "基本正确但简化",
              "前提是客户端能连上存活 NameServer 且路由未过期，极端下仍有短暂路由陈旧"
            ],
            [
              "写进页缓存算写完",
              "基本正确但简化",
              "前提是写入确认与最小同步副本配置到位；单机无副本时断电会丢未刷盘部分"
            ],
            [
              "积压千万条吞吐下滑",
              "基本正确但简化",
              "经典队列深积压确有此问题，quorum 队列与 Streams 已缓解，视频未提新队列类型"
            ],
            [
              "上千 Topic 顺序写退化随机 IO",
              "基本正确但简化",
              "真正变量是每 Broker 分区总数，机械盘明显，NVMe 缓和但分区过多仍有元数据与恢复成本"
            ]
          ]
        },
        {
          "t": "callout",
          "blue": true,
          "html": "<b>核查结论</b>：机制可以学，定数不能抄。&lt; 1 ms、万级、961,939、300 亿这四个数字一律不写进选型文档，只写相对量级并注明随硬件与配置变化"
        }
      ]
    },
    {
      "title": "落到 game 服务：场景映射与一致性口径",
      "blocks": [
        {
          "t": "ul",
          "items": [
            "<b>重路由、低延迟、中小规模</b>对应 RabbitMQ 类：邮件发放、奖励结算、异步任务",
            "<b>海量日志、流处理、高吞吐</b>对应 Kafka 类：行为埋点、世界事件流、审计回放",
            "<b>电商交易、延迟任务、分布式事务</b>对应 RocketMQ 类：充值、交易、活动到期、订单类超时取消",
            "以上是场景适配强弱，<b>不是能力禁区</b>；game 现阶段 C++23 单进程加已计划 Redis，Redis Streams 与 NATS 等轻量选项仍保留在对照里"
          ]
        },
        {
          "t": "p",
          "html": "最重要的一条：<b>任何一家的事务都管不到 PostgreSQL 业务库</b>。落库与发消息的一致性靠 outbox 模式加消费幂等——业务事务里同写一条 outbox 记录，中继再投递，消费端以唯一 op_id 去重；将来引入消息队列时，生产确认与消费确认分开、失败有限重试加退避超限进死信、延迟任务不靠轮询扫表、队列深度与消费滞后设积压告警、事件回放不替代现有动作账本的审计地位"
        },
        {
          "t": "p",
          "html": "<img src=\"images/mq-selection.jpg\" alt=\"图：三家选型一句话，中小规模重路由低延迟用RabbitMQ、海量日志流处理高吞吐用Kafka、电商交易用RocketMQ（视频06:30帧）\" loading=\"lazy\" style=\"display:block;width:100%;height:auto;border-radius:12px;margin:8px 0 4px\"><span style=\"display:block;font-size:12px;opacity:.75;margin-bottom:8px\">图：三家选型一句话，中小规模重路由低延迟用RabbitMQ、海量日志流处理高吞吐用Kafka、电商交易用RocketMQ（视频06:30帧）</span>"
        },
        {
          "t": "p",
          "html": "选型状态：<b>未选型，讨论中</b>。选定后在后端仓《消息队列选型讨论》标明已选哪一家并关闭讨论状态；未选定前不引入任何消息队列组件，玩家实时位置同步不进任何消息队列、走内存状态加长连接"
        }
      ]
    },
    {
      "title": "来源",
      "blocks": [
        {
          "t": "p",
          "html": "来源：本文整理自抖音「大白讲技术」第 35 集《RabbitMQ、Kafka、RocketMQ 底层架构到底有什么区别》（时长约 6 分 40 秒）并逐条核查；原视频：<a href=\"https://v.douyin.com/TAN1BJ5aWKA/\">v.douyin.com/TAN1BJ5aWKA/</a>，视频编号 7717333748903087398；11 家对照与机制口径为我方自述，选型讨论正本在后端仓文档《消息队列选型讨论》"
        }
      ]
    }
  ]
};
