/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["taobao-seven-generations"]={
  "id": "taobao-seven-generations",
  "title": "淘宝技术这十年：从单机到微服务的七代架构",
  "shortTitle": "淘宝七代架构：单机到微服务",
  "category": "系统架构",
  "status": "已完成",
  "date": "2026-12-22",
  "tags": [
    "淘宝",
    "微服务",
    "架构演进",
    "单机",
    "缓存",
    "应用集群",
    "数据库扩容",
    "负载均衡",
    "应用拆分",
    "老方聊架构"
  ],
  "desc": "2003 年整个网站跑在一台服务器上，今天一秒扛几十万笔请求：单机、分机加缓存、应用集群、数据库扩容、入口机房、应用拆分、微服务，七代每一代解决什么问题、比上一代多了什么",
  "cover": {
    "bg": "linear-gradient(150deg,#7c2d12 0%,#2a0e02 70%)",
    "ink": "#FFE9C4"
  },
  "chips": [
    "七代架构",
    "微服务",
    "老方聊架构"
  ],
  "sections": [
    {
      "title": "开场：没有一代是设计出来的",
      "blocks": [
        {
          "t": "p",
          "html": "2003 年淘宝刚上线时，整个网站只跑在<b>一台服务器</b>上；今天它一秒要扛<b>几十万笔请求</b>。中间这七代架构，没有一代是提前设计好的，全是被流量打到扛不住、一步步逼出来的"
        },
        {
          "t": "p",
          "html": "这一篇跟着淘宝从<b>几个并发</b>走到<b>亿级流量</b>，把单机到微服务的每一代捋一遍：每一代<b>解决什么问题</b>、<b>比上一代多了什么</b>、<b>为什么非得这么加</b>。脉络参考《淘宝技术这十年》；开场先抛一个问题：Nacos、OpenFeign、Sentinel、Seata、Gateway、SkyWalking 这些组件都会用了，可到底什么是微服务、它又是怎么来的"
        },
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"七代架构时间线总览\"><svg viewBox=\"0 0 800 276\" xmlns=\"http://www.w3.org/2000/svg\"><text x=\"400\" y=\"36\" font-size=\"22\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">从几个并发到亿级流量，架构一代一代往上长</text><circle cx=\"64\" cy=\"96\" r=\"26\" fill=\"#409CFF\" fill-opacity=\"0.22\" stroke=\"#409CFF\" stroke-width=\"1.8\"/><text x=\"64\" y=\"104\" font-size=\"20\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">1</text><text x=\"64\" y=\"150\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">单机</text><line x1=\"92\" y1=\"96\" x2=\"124\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"124\" y1=\"96\" x2=\"114\" y2=\"101\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"124\" y1=\"96\" x2=\"114\" y2=\"91\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><circle cx=\"176\" cy=\"96\" r=\"26\" fill=\"#409CFF\" fill-opacity=\"0.22\" stroke=\"#409CFF\" stroke-width=\"1.8\"/><text x=\"176\" y=\"104\" font-size=\"20\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">2</text><text x=\"176\" y=\"150\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">分机+缓存</text><line x1=\"204\" y1=\"96\" x2=\"236\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"236\" y1=\"96\" x2=\"226\" y2=\"101\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"236\" y1=\"96\" x2=\"226\" y2=\"91\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><circle cx=\"288\" cy=\"96\" r=\"26\" fill=\"#409CFF\" fill-opacity=\"0.22\" stroke=\"#409CFF\" stroke-width=\"1.8\"/><text x=\"288\" y=\"104\" font-size=\"20\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">3</text><text x=\"288\" y=\"150\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">应用集群</text><line x1=\"316\" y1=\"96\" x2=\"348\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"348\" y1=\"96\" x2=\"338\" y2=\"101\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"348\" y1=\"96\" x2=\"338\" y2=\"91\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><circle cx=\"400\" cy=\"96\" r=\"26\" fill=\"#409CFF\" fill-opacity=\"0.22\" stroke=\"#409CFF\" stroke-width=\"1.8\"/><text x=\"400\" y=\"104\" font-size=\"20\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">4</text><text x=\"400\" y=\"150\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">数据库扩容</text><line x1=\"428\" y1=\"96\" x2=\"460\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"460\" y1=\"96\" x2=\"450\" y2=\"101\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"460\" y1=\"96\" x2=\"450\" y2=\"91\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><circle cx=\"512\" cy=\"96\" r=\"26\" fill=\"#409CFF\" fill-opacity=\"0.22\" stroke=\"#409CFF\" stroke-width=\"1.8\"/><text x=\"512\" y=\"104\" font-size=\"20\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">5</text><text x=\"512\" y=\"150\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">入口机房</text><line x1=\"540\" y1=\"96\" x2=\"572\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"572\" y1=\"96\" x2=\"562\" y2=\"101\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"572\" y1=\"96\" x2=\"562\" y2=\"91\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><circle cx=\"624\" cy=\"96\" r=\"26\" fill=\"#409CFF\" fill-opacity=\"0.22\" stroke=\"#409CFF\" stroke-width=\"1.8\"/><text x=\"624\" y=\"104\" font-size=\"20\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">6</text><text x=\"624\" y=\"150\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">应用拆分</text><line x1=\"652\" y1=\"96\" x2=\"684\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"684\" y1=\"96\" x2=\"674\" y2=\"101\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"684\" y1=\"96\" x2=\"674\" y2=\"91\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><circle cx=\"736\" cy=\"96\" r=\"26\" fill=\"#409CFF\" fill-opacity=\"0.22\" stroke=\"#409CFF\" stroke-width=\"1.8\"/><text x=\"736\" y=\"104\" font-size=\"20\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">7</text><text x=\"736\" y=\"150\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">微服务</text><rect x=\"150\" y=\"186\" width=\"220\" height=\"36\" rx=\"18\" fill=\"#FF9F0A\" fill-opacity=\"0.18\" stroke=\"#FF9F0A\" stroke-width=\"1.4\"/><text x=\"260.0\" y=\"210\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">每代解决什么问题</text><rect x=\"430\" y=\"186\" width=\"220\" height=\"36\" rx=\"18\" fill=\"#30D158\" fill-opacity=\"0.18\" stroke=\"#30D158\" stroke-width=\"1.4\"/><text x=\"540.0\" y=\"210\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">比上一代多了什么</text><text x=\"400\" y=\"258\" font-size=\"14\" fill=\"#BF8FFF\" text-anchor=\"middle\">脉络参考《淘宝技术这十年》</text></svg></span>"
        },
        {
          "t": "table",
          "head": [
            "代",
            "架构",
            "被什么逼的",
            "比上一代多了什么"
          ],
          "rows": [
            [
              "<b>1</b>",
              "<b>单机</b>",
              "起点：用户少，一台够用",
              "浏览器经 DNS 解析后访问同一台机器，Tomcat 与数据库同机"
            ],
            [
              "<b>2</b>",
              "<b>分机 + 缓存</b>",
              "Tomcat 与数据库同机抢 CPU 和内存",
              "应用与数据库各占一台；本地缓存加分布式缓存挡在库前"
            ],
            [
              "<b>3</b>",
              "<b>应用集群</b>",
              "压力转到单台 Tomcat 身上",
              "多台 Tomcat 加 Nginx 反向代理，应用层横向扩展"
            ],
            [
              "<b>4</b>",
              "<b>数据库扩容</b>",
              "大量查询穿透到单机数据库",
              "读写分离、按业务分库、大表拆小表"
            ],
            [
              "<b>5</b>",
              "<b>入口机房</b>",
              "单点 Nginx 成了入口瓶颈",
              "LVS/F5 四层负载、DNS 多机房、专用存储分工"
            ],
            [
              "<b>6</b>",
              "<b>应用拆分</b>",
              "大应用改一处动全身、上线互相牵连",
              "按产品线拆成独立应用，各自迭代"
            ],
            [
              "<b>7</b>",
              "<b>微服务</b>",
              "公共模块每个应用抄一份，升级全跟着改",
              "公共功能抽成独立小服务，HTTP/RPC 轻量通信"
            ]
          ]
        }
      ]
    },
    {
      "title": "第一代 · 单机：全挤在一台机器",
      "blocks": [
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"七代架构时间线\"><svg viewBox=\"0 0 800 56\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"14\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"#409CFF\" fill-opacity=\"0.28\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"64\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">1 单机</text><text x=\"120\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"126\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"176\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">2 分机+缓存</text><text x=\"232\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"238\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"288\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">3 应用集群</text><text x=\"344\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"350\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"400\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">4 数据库扩容</text><text x=\"456\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"462\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"512\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">5 入口机房</text><text x=\"568\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"574\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"624\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">6 应用拆分</text><text x=\"680\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"686\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"736\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">7 微服务</text></svg></span>"
        },
        {
          "t": "p",
          "html": "最早就是一台单机：浏览器先找 <b>DNS</b> 把域名解析成 IP，再访问这一台服务器。<b>Tomcat 和数据库装在同一台机器上</b>，页面、请求、数据全挤在一起，这是整个演进的起点"
        },
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"第一代单机架构图\"><svg viewBox=\"0 0 800 384\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"310\" y=\"8\" width=\"180\" height=\"52\" rx=\"12\" fill=\"#64D2FF\" fill-opacity=\"0.16\" stroke=\"#64D2FF\" stroke-width=\"1.6\"/><text x=\"400.0\" y=\"40.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">浏览器</text><line x1=\"400\" y1=\"60\" x2=\"400\" y2=\"92\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"92\" x2=\"395\" y2=\"82\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"92\" x2=\"405\" y2=\"82\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"310\" y=\"94\" width=\"180\" height=\"52\" rx=\"12\" fill=\"#64D2FF\" fill-opacity=\"0.16\" stroke=\"#64D2FF\" stroke-width=\"1.6\"/><text x=\"400.0\" y=\"116.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">DNS</text><text x=\"400.0\" y=\"140.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">域名解析成 IP</text><line x1=\"400\" y1=\"146\" x2=\"400\" y2=\"178\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"178\" x2=\"395\" y2=\"168\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"178\" x2=\"405\" y2=\"168\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"150\" y=\"180\" width=\"500\" height=\"128\" rx=\"16\" fill=\"rgba(255,255,255,.03)\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"1.6\" stroke-dasharray=\"7 6\"/><text x=\"400\" y=\"208\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">一台服务器</text><rect x=\"190\" y=\"224\" width=\"180\" height=\"64\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"280.0\" y=\"252.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Tomcat</text><text x=\"280.0\" y=\"276.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">页面与请求</text><rect x=\"430\" y=\"224\" width=\"180\" height=\"64\" rx=\"12\" fill=\"#FF6B6B\" fill-opacity=\"0.16\" stroke=\"#FF6B6B\" stroke-width=\"1.6\"/><text x=\"520.0\" y=\"252.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">数据库</text><text x=\"520.0\" y=\"276.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">数据存储</text><line x1=\"370\" y1=\"256\" x2=\"430\" y2=\"256\" stroke=\"#FF6B6B\" stroke-width=\"2.4\"/><rect x=\"190\" y=\"330\" width=\"420\" height=\"36\" rx=\"18\" fill=\"#FF6B6B\" fill-opacity=\"0.18\" stroke=\"#FF6B6B\" stroke-width=\"1.4\"/><text x=\"400.0\" y=\"354\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">同机抢 CPU 和内存，用户一多就扛不住</text></svg></span>"
        },
        {
          "t": "p",
          "html": "痛点也明显：Tomcat 和数据库在同一台机器上<b>抢 CPU 和内存</b>，用户一多就扛不住。下一代要解决的，就是先把这两者分开"
        }
      ]
    },
    {
      "title": "第二代 · 分机加缓存：缓存挡在库前",
      "blocks": [
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"七代架构时间线\"><svg viewBox=\"0 0 800 56\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"14\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"64\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">1 单机</text><text x=\"120\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"126\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"#409CFF\" fill-opacity=\"0.28\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"176\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">2 分机+缓存</text><text x=\"232\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"238\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"288\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">3 应用集群</text><text x=\"344\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"350\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"400\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">4 数据库扩容</text><text x=\"456\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"462\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"512\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">5 入口机房</text><text x=\"568\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"574\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"624\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">6 应用拆分</text><text x=\"680\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"686\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"736\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">7 微服务</text></svg></span>"
        },
        {
          "t": "p",
          "html": "先把应用和数据库分开：<b>Tomcat 独占一台服务器，数据库独占另一台</b>，资源不再互相争抢。接着又在前面加缓存：Tomcat 里挂一层<b>本地缓存</b>，外面再加一层<b>分布式缓存</b>"
        },
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"第二代分机加缓存架构图\"><svg viewBox=\"0 0 800 376\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"40\" y=\"90\" width=\"170\" height=\"60\" rx=\"12\" fill=\"#64D2FF\" fill-opacity=\"0.16\" stroke=\"#64D2FF\" stroke-width=\"1.6\"/><text x=\"125.0\" y=\"126.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">浏览器</text><line x1=\"210\" y1=\"120\" x2=\"258\" y2=\"120\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"258\" y1=\"120\" x2=\"248\" y2=\"125\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"258\" y1=\"120\" x2=\"248\" y2=\"115\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"260\" y=\"84\" width=\"190\" height=\"72\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"355.0\" y=\"116.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Tomcat</text><text x=\"355.0\" y=\"140.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">独占一台服务器</text><rect x=\"275\" y=\"176\" width=\"160\" height=\"52\" rx=\"12\" fill=\"#30D158\" fill-opacity=\"0.16\" stroke=\"#30D158\" stroke-width=\"1.6\"/><text x=\"355.0\" y=\"198.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">本地缓存</text><text x=\"355.0\" y=\"222.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">挂在 Tomcat 里</text><line x1=\"355\" y1=\"156\" x2=\"355\" y2=\"174\" stroke=\"#30D158\" stroke-width=\"2\"/><line x1=\"355\" y1=\"174\" x2=\"350\" y2=\"164\" stroke=\"#30D158\" stroke-width=\"2\"/><line x1=\"355\" y1=\"174\" x2=\"360\" y2=\"164\" stroke=\"#30D158\" stroke-width=\"2\"/><line x1=\"450\" y1=\"120\" x2=\"498\" y2=\"120\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"498\" y1=\"120\" x2=\"488\" y2=\"125\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"498\" y1=\"120\" x2=\"488\" y2=\"115\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"500\" y=\"84\" width=\"190\" height=\"72\" rx=\"12\" fill=\"#30D158\" fill-opacity=\"0.16\" stroke=\"#30D158\" stroke-width=\"1.6\"/><text x=\"595.0\" y=\"116.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">分布式缓存</text><text x=\"595.0\" y=\"140.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">挡在数据库前</text><line x1=\"595\" y1=\"156\" x2=\"595\" y2=\"196\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"595\" y1=\"196\" x2=\"590\" y2=\"186\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"595\" y1=\"196\" x2=\"600\" y2=\"186\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"500\" y=\"198\" width=\"190\" height=\"64\" rx=\"12\" fill=\"#FF6B6B\" fill-opacity=\"0.16\" stroke=\"#FF6B6B\" stroke-width=\"1.6\"/><text x=\"595.0\" y=\"226.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">数据库</text><text x=\"595.0\" y=\"250.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">独占另一台服务器</text><rect x=\"215\" y=\"292\" width=\"370\" height=\"36\" rx=\"18\" fill=\"#30D158\" fill-opacity=\"0.18\" stroke=\"#30D158\" stroke-width=\"1.4\"/><text x=\"400.0\" y=\"316\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">缓存挡路，先拦截热门请求</text><text x=\"400\" y=\"356\" font-size=\"14\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">绝大多数请求在打到数据库前就被拦住，读写压力骤降</text></svg></span>"
        },
        {
          "t": "p",
          "html": "热门数据先留在缓存里，<b>绝大多数请求在打到数据库前就被拦住</b>，数据库的读写压力骤降。这一代比单机多出来的，就是缓存这道挡板；但压力随之转到了单台 Tomcat 身上"
        }
      ]
    },
    {
      "title": "第三代 · 应用集群：加机器就能线性扩",
      "blocks": [
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"七代架构时间线\"><svg viewBox=\"0 0 800 56\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"14\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"64\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">1 单机</text><text x=\"120\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"126\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"176\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">2 分机+缓存</text><text x=\"232\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"238\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"#409CFF\" fill-opacity=\"0.28\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"288\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">3 应用集群</text><text x=\"344\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"350\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"400\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">4 数据库扩容</text><text x=\"456\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"462\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"512\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">5 入口机房</text><text x=\"568\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"574\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"624\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">6 应用拆分</text><text x=\"680\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"686\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"736\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">7 微服务</text></svg></span>"
        },
        {
          "t": "p",
          "html": "再往后应用做集群：好几台服务器部署<b>同样的 Tomcat</b>，前面放一台 <b>Nginx 反向代理</b>，把请求均匀分发到每一台。一台 Tomcat 撑约一百并发，加机器就能往上堆，应用层从此<b>横向扩展</b>"
        },
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"第三代应用集群架构图\"><svg viewBox=\"0 0 800 400\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"290\" y=\"8\" width=\"220\" height=\"60\" rx=\"12\" fill=\"#FF9F0A\" fill-opacity=\"0.16\" stroke=\"#FF9F0A\" stroke-width=\"1.6\"/><text x=\"400.0\" y=\"34.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Nginx 反向代理</text><text x=\"400.0\" y=\"58.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">请求均匀分发</text><line x1=\"400\" y1=\"68\" x2=\"135\" y2=\"128\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"135\" y1=\"128\" x2=\"143\" y2=\"121\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"135\" y1=\"128\" x2=\"146\" y2=\"131\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"60\" y=\"130\" width=\"150\" height=\"62\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"135.0\" y=\"157.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Tomcat</text><text x=\"135.0\" y=\"181.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">同样的应用</text><line x1=\"400\" y1=\"68\" x2=\"315\" y2=\"128\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"315\" y1=\"128\" x2=\"320\" y2=\"118\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"315\" y1=\"128\" x2=\"326\" y2=\"127\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"240\" y=\"130\" width=\"150\" height=\"62\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"315.0\" y=\"157.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Tomcat</text><text x=\"315.0\" y=\"181.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">同样的应用</text><line x1=\"400\" y1=\"68\" x2=\"495\" y2=\"128\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"495\" y1=\"128\" x2=\"484\" y2=\"127\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"495\" y1=\"128\" x2=\"490\" y2=\"118\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"420\" y=\"130\" width=\"150\" height=\"62\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"495.0\" y=\"157.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Tomcat</text><text x=\"495.0\" y=\"181.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">同样的应用</text><line x1=\"400\" y1=\"68\" x2=\"675\" y2=\"128\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"675\" y1=\"128\" x2=\"664\" y2=\"131\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"675\" y1=\"128\" x2=\"667\" y2=\"121\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"600\" y=\"130\" width=\"150\" height=\"62\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"675.0\" y=\"157.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Tomcat</text><text x=\"675.0\" y=\"181.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">同样的应用</text><rect x=\"60\" y=\"232\" width=\"320\" height=\"56\" rx=\"12\" fill=\"#30D158\" fill-opacity=\"0.16\" stroke=\"#30D158\" stroke-width=\"1.6\"/><text x=\"220.0\" y=\"266.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">分布式缓存</text><rect x=\"420\" y=\"232\" width=\"320\" height=\"56\" rx=\"12\" fill=\"#FF6B6B\" fill-opacity=\"0.16\" stroke=\"#FF6B6B\" stroke-width=\"1.6\"/><text x=\"580.0\" y=\"256.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">数据库</text><text x=\"580.0\" y=\"280.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">查询穿透到这里</text><line x1=\"135\" y1=\"192\" x2=\"400\" y2=\"230\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"230\" x2=\"390\" y2=\"234\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"230\" x2=\"391\" y2=\"223\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"315\" y1=\"192\" x2=\"400\" y2=\"230\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"230\" x2=\"389\" y2=\"231\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"230\" x2=\"393\" y2=\"221\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"495\" y1=\"192\" x2=\"400\" y2=\"230\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"230\" x2=\"407\" y2=\"222\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"230\" x2=\"411\" y2=\"231\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"675\" y1=\"192\" x2=\"400\" y2=\"230\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"230\" x2=\"409\" y2=\"224\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"230\" x2=\"410\" y2=\"234\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"2\"/><rect x=\"190\" y=\"316\" width=\"420\" height=\"36\" rx=\"18\" fill=\"#409CFF\" fill-opacity=\"0.18\" stroke=\"#409CFF\" stroke-width=\"1.4\"/><text x=\"400.0\" y=\"340\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">应用层横向扩展，加机器就能线性扩</text><text x=\"400\" y=\"380\" font-size=\"14\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">一台撑约一百并发，并发跟着机器数量走；单机数据库成了新瓶颈</text></svg></span>"
        },
        {
          "t": "p",
          "html": "这一代的升级点是应用从一台变成一组，<b>并发跟着机器数量走</b>。可请求多了，大量查询穿透缓存打到数据库，<b>单机数据库最终成了瓶颈</b>"
        }
      ]
    },
    {
      "title": "第四代 · 数据库扩容：一个库变成一组库",
      "blocks": [
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"七代架构时间线\"><svg viewBox=\"0 0 800 56\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"14\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"64\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">1 单机</text><text x=\"120\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"126\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"176\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">2 分机+缓存</text><text x=\"232\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"238\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"288\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">3 应用集群</text><text x=\"344\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"350\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"#409CFF\" fill-opacity=\"0.28\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"400\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">4 数据库扩容</text><text x=\"456\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"462\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"512\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">5 入口机房</text><text x=\"568\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"574\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"624\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">6 应用拆分</text><text x=\"680\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"686\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"736\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">7 微服务</text></svg></span>"
        },
        {
          "t": "p",
          "html": "数据库自己开始扩容，分三步走：先<b>读写分离</b>，一台写库同步到多台读库，查询走读库；再<b>按业务分库</b>，商品、支付各一套库，互不抢资源；单表太大，就按标识或时间<b>拆成小表</b>"
        },
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"第四代数据库扩容架构图\"><svg viewBox=\"0 0 800 302\" xmlns=\"http://www.w3.org/2000/svg\"><text x=\"140\" y=\"30\" font-size=\"16\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">读写分离</text><rect x=\"50\" y=\"44\" width=\"180\" height=\"56\" rx=\"12\" fill=\"#FF6B6B\" fill-opacity=\"0.16\" stroke=\"#FF6B6B\" stroke-width=\"1.6\"/><text x=\"140.0\" y=\"68.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">写库</text><text x=\"140.0\" y=\"92.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">写入</text><line x1=\"140\" y1=\"100\" x2=\"58\" y2=\"132\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"58\" y1=\"132\" x2=\"65\" y2=\"124\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"58\" y1=\"132\" x2=\"69\" y2=\"133\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"20\" y=\"134\" width=\"76\" height=\"50\" rx=\"12\" fill=\"#30D158\" fill-opacity=\"0.16\" stroke=\"#30D158\" stroke-width=\"1.6\"/><text x=\"58.0\" y=\"165.0\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">读库</text><line x1=\"140\" y1=\"100\" x2=\"144\" y2=\"132\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"144\" y1=\"132\" x2=\"138\" y2=\"123\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"144\" y1=\"132\" x2=\"148\" y2=\"122\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"106\" y=\"134\" width=\"76\" height=\"50\" rx=\"12\" fill=\"#30D158\" fill-opacity=\"0.16\" stroke=\"#30D158\" stroke-width=\"1.6\"/><text x=\"144.0\" y=\"165.0\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">读库</text><line x1=\"140\" y1=\"100\" x2=\"230\" y2=\"132\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"230\" y1=\"132\" x2=\"219\" y2=\"134\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"230\" y1=\"132\" x2=\"223\" y2=\"124\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"192\" y=\"134\" width=\"76\" height=\"50\" rx=\"12\" fill=\"#30D158\" fill-opacity=\"0.16\" stroke=\"#30D158\" stroke-width=\"1.6\"/><text x=\"230.0\" y=\"165.0\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">读库</text><text x=\"140\" y=\"216\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">写库同步到多台读库，查询走读库</text><text x=\"410\" y=\"30\" font-size=\"16\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">按业务分库</text><rect x=\"315\" y=\"44\" width=\"190\" height=\"56\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"410.0\" y=\"68.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">商品库</text><text x=\"410.0\" y=\"92.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">各一套，互不抢资源</text><rect x=\"315\" y=\"118\" width=\"190\" height=\"56\" rx=\"12\" fill=\"#BF8FFF\" fill-opacity=\"0.16\" stroke=\"#BF8FFF\" stroke-width=\"1.6\"/><text x=\"410.0\" y=\"142.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">支付库</text><text x=\"410.0\" y=\"166.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">各一套，互不抢资源</text><text x=\"410\" y=\"216\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">商品、支付各管各的库</text><text x=\"660\" y=\"30\" font-size=\"16\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">大表拆小表</text><rect x=\"585\" y=\"44\" width=\"150\" height=\"56\" rx=\"12\" fill=\"#FF9F0A\" fill-opacity=\"0.16\" stroke=\"#FF9F0A\" stroke-width=\"1.6\"/><text x=\"660.0\" y=\"68.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">大表</text><text x=\"660.0\" y=\"92.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">单表数据量过大</text><line x1=\"660\" y1=\"100\" x2=\"592\" y2=\"132\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"592\" y1=\"132\" x2=\"599\" y2=\"123\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"592\" y1=\"132\" x2=\"603\" y2=\"133\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"560\" y=\"134\" width=\"64\" height=\"50\" rx=\"12\" fill=\"#64D2FF\" fill-opacity=\"0.16\" stroke=\"#64D2FF\" stroke-width=\"1.6\"/><text x=\"592.0\" y=\"165.0\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">小表</text><line x1=\"660\" y1=\"100\" x2=\"664\" y2=\"132\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"664\" y1=\"132\" x2=\"658\" y2=\"123\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"664\" y1=\"132\" x2=\"668\" y2=\"122\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"632\" y=\"134\" width=\"64\" height=\"50\" rx=\"12\" fill=\"#64D2FF\" fill-opacity=\"0.16\" stroke=\"#64D2FF\" stroke-width=\"1.6\"/><text x=\"664.0\" y=\"165.0\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">小表</text><line x1=\"660\" y1=\"100\" x2=\"736\" y2=\"132\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"736\" y1=\"132\" x2=\"725\" y2=\"133\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"736\" y1=\"132\" x2=\"729\" y2=\"123\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"704\" y=\"134\" width=\"64\" height=\"50\" rx=\"12\" fill=\"#64D2FF\" fill-opacity=\"0.16\" stroke=\"#64D2FF\" stroke-width=\"1.6\"/><text x=\"736.0\" y=\"165.0\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">小表</text><text x=\"660\" y=\"216\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">按标识或时间拆分小表</text><rect x=\"180\" y=\"248\" width=\"440\" height=\"36\" rx=\"18\" fill=\"#409CFF\" fill-opacity=\"0.18\" stroke=\"#409CFF\" stroke-width=\"1.4\"/><text x=\"400.0\" y=\"272\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">一个库变成一组库、一组表</text></svg></span>"
        },
        {
          "t": "p",
          "html": "到这一步，数据库从一个库变成<b>一组库、一组表</b>，既扛得住并发读写，也扛得住单表数据量"
        }
      ]
    },
    {
      "title": "第五代 · 入口机房：入口也要水平扩展",
      "blocks": [
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"七代架构时间线\"><svg viewBox=\"0 0 800 56\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"14\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"64\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">1 单机</text><text x=\"120\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"126\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"176\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">2 分机+缓存</text><text x=\"232\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"238\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"288\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">3 应用集群</text><text x=\"344\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"350\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"400\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">4 数据库扩容</text><text x=\"456\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"462\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"#409CFF\" fill-opacity=\"0.28\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"512\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">5 入口机房</text><text x=\"568\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"574\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"624\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">6 应用拆分</text><text x=\"680\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"686\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"736\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">7 微服务</text></svg></span>"
        },
        {
          "t": "p",
          "html": "压力又回到入口：数据库和应用都能水平扩展，<b>单点 Nginx 扛不住</b>。于是 Nginx 前面再挂 <b>LVS 或 F5</b> 做四层负载均衡、主从备份，Nginx 自己也变成一组；再往上，<b>DNS 把域名对应到多个机房的虚拟 IP</b>，把用户导到就近机房，做到机房级扩展"
        },
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"第五代入口机房架构图\"><svg viewBox=\"0 0 800 408\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"310\" y=\"6\" width=\"180\" height=\"50\" rx=\"12\" fill=\"#64D2FF\" fill-opacity=\"0.16\" stroke=\"#64D2FF\" stroke-width=\"1.6\"/><text x=\"400.0\" y=\"27.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">DNS</text><text x=\"400.0\" y=\"51.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">域名对应多个机房</text><line x1=\"400\" y1=\"56\" x2=\"160\" y2=\"92\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"160\" y1=\"92\" x2=\"169\" y2=\"85\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"160\" y1=\"92\" x2=\"170\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"60\" y=\"94\" width=\"200\" height=\"150\" rx=\"14\" fill=\"rgba(255,255,255,.03)\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"1.4\" stroke-dasharray=\"7 6\"/><text x=\"160\" y=\"120\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">机房 A（虚拟 IP）</text><rect x=\"85\" y=\"132\" width=\"150\" height=\"44\" rx=\"12\" fill=\"#FF9F0A\" fill-opacity=\"0.16\" stroke=\"#FF9F0A\" stroke-width=\"1.6\"/><text x=\"160.0\" y=\"160.0\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">LVS / F5</text><rect x=\"85\" y=\"188\" width=\"150\" height=\"44\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"160.0\" y=\"216.0\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Nginx 一组</text><line x1=\"400\" y1=\"56\" x2=\"400\" y2=\"92\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"92\" x2=\"395\" y2=\"82\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"400\" y1=\"92\" x2=\"405\" y2=\"82\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"300\" y=\"94\" width=\"200\" height=\"150\" rx=\"14\" fill=\"rgba(255,255,255,.03)\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"1.4\" stroke-dasharray=\"7 6\"/><text x=\"400\" y=\"120\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">机房 B（虚拟 IP）</text><rect x=\"325\" y=\"132\" width=\"150\" height=\"44\" rx=\"12\" fill=\"#FF9F0A\" fill-opacity=\"0.16\" stroke=\"#FF9F0A\" stroke-width=\"1.6\"/><text x=\"400.0\" y=\"160.0\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">LVS / F5</text><rect x=\"325\" y=\"188\" width=\"150\" height=\"44\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"400.0\" y=\"216.0\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Nginx 一组</text><line x1=\"400\" y1=\"56\" x2=\"640\" y2=\"92\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"640\" y1=\"92\" x2=\"630\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"640\" y1=\"92\" x2=\"631\" y2=\"85\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"540\" y=\"94\" width=\"200\" height=\"150\" rx=\"14\" fill=\"rgba(255,255,255,.03)\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"1.4\" stroke-dasharray=\"7 6\"/><text x=\"640\" y=\"120\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">机房 C（虚拟 IP）</text><rect x=\"565\" y=\"132\" width=\"150\" height=\"44\" rx=\"12\" fill=\"#FF9F0A\" fill-opacity=\"0.16\" stroke=\"#FF9F0A\" stroke-width=\"1.6\"/><text x=\"640.0\" y=\"160.0\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">LVS / F5</text><rect x=\"565\" y=\"188\" width=\"150\" height=\"44\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"640.0\" y=\"216.0\" font-size=\"16\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Nginx 一组</text><text x=\"400\" y=\"274\" font-size=\"14\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">用户导到就近机房，入口做到机房级扩展；LVS/F5 做四层负载、主从备份</text><text x=\"400\" y=\"312\" font-size=\"16\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">数据层长出专用存储，什么场景用什么</text><rect x=\"40\" y=\"328\" width=\"172\" height=\"60\" rx=\"12\" fill=\"#FF6B6B\" fill-opacity=\"0.16\" stroke=\"#FF6B6B\" stroke-width=\"1.6\"/><text x=\"126.0\" y=\"354.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Redis</text><text x=\"126.0\" y=\"378.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">缓存</text><rect x=\"228\" y=\"328\" width=\"172\" height=\"60\" rx=\"12\" fill=\"#FF9F0A\" fill-opacity=\"0.16\" stroke=\"#FF9F0A\" stroke-width=\"1.6\"/><text x=\"314.0\" y=\"354.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">HDFS</text><text x=\"314.0\" y=\"378.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">文件</text><rect x=\"416\" y=\"328\" width=\"172\" height=\"60\" rx=\"12\" fill=\"#30D158\" fill-opacity=\"0.16\" stroke=\"#30D158\" stroke-width=\"1.6\"/><text x=\"502.0\" y=\"354.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">MongoDB</text><text x=\"502.0\" y=\"378.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">文档</text><rect x=\"604\" y=\"328\" width=\"172\" height=\"60\" rx=\"12\" fill=\"#64D2FF\" fill-opacity=\"0.16\" stroke=\"#64D2FF\" stroke-width=\"1.6\"/><text x=\"690.0\" y=\"354.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Elasticsearch</text><text x=\"690.0\" y=\"378.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">检索</text></svg></span>"
        },
        {
          "t": "p",
          "html": "数据层同时长出专用组件：<b>Redis</b> 管缓存、<b>HDFS</b> 管文件、<b>MongoDB</b> 管文档、<b>Elasticsearch</b> 管检索，什么场景用什么存储，不再一个数据库包打天下"
        }
      ]
    },
    {
      "title": "第六代 · 应用拆分：按产品线各管各的",
      "blocks": [
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"七代架构时间线\"><svg viewBox=\"0 0 800 56\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"14\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"64\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">1 单机</text><text x=\"120\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"126\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"176\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">2 分机+缓存</text><text x=\"232\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"238\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"288\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">3 应用集群</text><text x=\"344\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"350\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"400\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">4 数据库扩容</text><text x=\"456\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"462\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"512\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">5 入口机房</text><text x=\"568\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"574\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"#409CFF\" fill-opacity=\"0.28\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"624\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">6 应用拆分</text><text x=\"680\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"686\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"736\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">7 微服务</text></svg></span>"
        },
        {
          "t": "p",
          "html": "然后是应用拆分。业务越堆越多，所有代码塞在一个大应用里，<b>改一处动全身，上线互相牵连</b>。于是按产品线拆开：淘宝、天猫、超市、书店、户外，各管各的代码，独立升级迭代"
        },
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"第六代应用拆分架构图\"><svg viewBox=\"0 0 800 338\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"250\" y=\"6\" width=\"300\" height=\"56\" rx=\"12\" fill=\"#FF6B6B\" fill-opacity=\"0.16\" stroke=\"#FF6B6B\" stroke-width=\"1.6\"/><text x=\"400.0\" y=\"30.0\" font-size=\"17\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">一个大应用</text><text x=\"400.0\" y=\"54.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">所有代码塞在一起，改一处动全身</text><line x1=\"400\" y1=\"62\" x2=\"94\" y2=\"104\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"94\" y1=\"104\" x2=\"103\" y2=\"98\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"94\" y1=\"104\" x2=\"104\" y2=\"108\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"24\" y=\"106\" width=\"140\" height=\"150\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.12\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"94\" y=\"136\" font-size=\"17\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">淘宝</text><rect x=\"42\" y=\"150\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"94.0\" y=\"170.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">用户</text><rect x=\"42\" y=\"184\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"94.0\" y=\"204.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">订单</text><rect x=\"42\" y=\"218\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"94.0\" y=\"238.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">支付</text><line x1=\"400\" y1=\"62\" x2=\"248\" y2=\"104\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"248\" y1=\"104\" x2=\"256\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"248\" y1=\"104\" x2=\"259\" y2=\"106\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"178\" y=\"106\" width=\"140\" height=\"150\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.12\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"248\" y=\"136\" font-size=\"17\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">天猫</text><rect x=\"196\" y=\"150\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"248.0\" y=\"170.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">用户</text><rect x=\"196\" y=\"184\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"248.0\" y=\"204.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">订单</text><rect x=\"196\" y=\"218\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"248.0\" y=\"238.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">支付</text><line x1=\"400\" y1=\"62\" x2=\"402\" y2=\"104\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"402\" y1=\"104\" x2=\"396\" y2=\"95\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"402\" y1=\"104\" x2=\"407\" y2=\"94\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"332\" y=\"106\" width=\"140\" height=\"150\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.12\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"402\" y=\"136\" font-size=\"17\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">超市</text><rect x=\"350\" y=\"150\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"402.0\" y=\"170.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">用户</text><rect x=\"350\" y=\"184\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"402.0\" y=\"204.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">订单</text><rect x=\"350\" y=\"218\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"402.0\" y=\"238.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">支付</text><line x1=\"400\" y1=\"62\" x2=\"556\" y2=\"104\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"556\" y1=\"104\" x2=\"545\" y2=\"106\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"556\" y1=\"104\" x2=\"548\" y2=\"96\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"486\" y=\"106\" width=\"140\" height=\"150\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.12\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"556\" y=\"136\" font-size=\"17\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">书店</text><rect x=\"504\" y=\"150\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"556.0\" y=\"170.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">用户</text><rect x=\"504\" y=\"184\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"556.0\" y=\"204.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">订单</text><rect x=\"504\" y=\"218\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"556.0\" y=\"238.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">支付</text><line x1=\"400\" y1=\"62\" x2=\"710\" y2=\"104\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"710\" y1=\"104\" x2=\"700\" y2=\"108\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><line x1=\"710\" y1=\"104\" x2=\"701\" y2=\"98\" stroke=\"rgba(235,235,245,.62)\" stroke-width=\"2\"/><rect x=\"640\" y=\"106\" width=\"140\" height=\"150\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.12\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"710\" y=\"136\" font-size=\"17\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">户外</text><rect x=\"658\" y=\"150\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"710.0\" y=\"170.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">用户</text><rect x=\"658\" y=\"184\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"710.0\" y=\"204.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">订单</text><rect x=\"658\" y=\"218\" width=\"104\" height=\"28\" rx=\"12\" fill=\"#FF8FAB\" fill-opacity=\"0.16\" stroke=\"#FF8FAB\" stroke-width=\"1.6\"/><text x=\"710.0\" y=\"238.0\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">支付</text><rect x=\"150\" y=\"284\" width=\"500\" height=\"36\" rx=\"18\" fill=\"#FF9F0A\" fill-opacity=\"0.18\" stroke=\"#FF9F0A\" stroke-width=\"1.4\"/><text x=\"400.0\" y=\"308\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">公共模块每个应用抄一份，升级要全跟着改</text></svg></span>"
        },
        {
          "t": "p",
          "html": "新问题随之出现：用户、订单、支付这些<b>公共模块，每个应用里都抄了一份</b>；公共功能一升级，所有应用都得跟着改。重复，就是下一代要消掉的东西"
        }
      ]
    },
    {
      "title": "第七代 · 微服务：公共功能抽成小服务",
      "blocks": [
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"七代架构时间线\"><svg viewBox=\"0 0 800 56\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"14\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"64\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">1 单机</text><text x=\"120\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"126\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"176\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">2 分机+缓存</text><text x=\"232\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"238\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"288\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">3 应用集群</text><text x=\"344\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"350\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"400\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">4 数据库扩容</text><text x=\"456\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"462\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"512\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">5 入口机房</text><text x=\"568\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"574\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"rgba(255,255,255,.04)\" stroke=\"rgba(235,235,245,.35)\" stroke-width=\"1.6\"/><text x=\"624\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">6 应用拆分</text><text x=\"680\" y=\"34\" font-size=\"15\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">›</text><rect x=\"686\" y=\"8\" width=\"100\" height=\"40\" rx=\"20\" fill=\"#409CFF\" fill-opacity=\"0.28\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"736\" y=\"34\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">7 微服务</text></svg></span>"
        },
        {
          "t": "p",
          "html": "最后走到微服务：把重复的公共功能抽出来，做成一个个<b>独立小服务</b>——用户管理、订单、商品、支付，每个服务围绕一个业务构建，<b>自己开发、部署、扩容</b>，服务之间通过 <b>HTTP 或者 RPC</b> 轻量通信"
        },
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"第七代微服务架构图\"><svg viewBox=\"0 0 800 268\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"40\" y=\"60\" width=\"172\" height=\"84\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"126.0\" y=\"98.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">用户管理</text><text x=\"126.0\" y=\"122.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">独立开发·部署·扩容</text><line x1=\"212\" y1=\"102\" x2=\"228\" y2=\"102\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"228\" y1=\"102\" x2=\"218\" y2=\"107\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"228\" y1=\"102\" x2=\"218\" y2=\"97\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"228\" y1=\"118\" x2=\"212\" y2=\"118\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"212\" y1=\"118\" x2=\"222\" y2=\"113\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"212\" y1=\"118\" x2=\"222\" y2=\"123\" stroke=\"#64D2FF\" stroke-width=\"2\"/><rect x=\"228\" y=\"60\" width=\"172\" height=\"84\" rx=\"12\" fill=\"#30D158\" fill-opacity=\"0.16\" stroke=\"#30D158\" stroke-width=\"1.6\"/><text x=\"314.0\" y=\"98.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">订单</text><text x=\"314.0\" y=\"122.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">独立开发·部署·扩容</text><line x1=\"400\" y1=\"102\" x2=\"416\" y2=\"102\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"416\" y1=\"102\" x2=\"406\" y2=\"107\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"416\" y1=\"102\" x2=\"406\" y2=\"97\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"416\" y1=\"118\" x2=\"400\" y2=\"118\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"400\" y1=\"118\" x2=\"410\" y2=\"113\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"400\" y1=\"118\" x2=\"410\" y2=\"123\" stroke=\"#64D2FF\" stroke-width=\"2\"/><rect x=\"416\" y=\"60\" width=\"172\" height=\"84\" rx=\"12\" fill=\"#FF9F0A\" fill-opacity=\"0.16\" stroke=\"#FF9F0A\" stroke-width=\"1.6\"/><text x=\"502.0\" y=\"98.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">商品</text><text x=\"502.0\" y=\"122.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">独立开发·部署·扩容</text><line x1=\"588\" y1=\"102\" x2=\"604\" y2=\"102\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"604\" y1=\"102\" x2=\"594\" y2=\"107\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"604\" y1=\"102\" x2=\"594\" y2=\"97\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"604\" y1=\"118\" x2=\"588\" y2=\"118\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"588\" y1=\"118\" x2=\"598\" y2=\"113\" stroke=\"#64D2FF\" stroke-width=\"2\"/><line x1=\"588\" y1=\"118\" x2=\"598\" y2=\"123\" stroke=\"#64D2FF\" stroke-width=\"2\"/><rect x=\"604\" y=\"60\" width=\"172\" height=\"84\" rx=\"12\" fill=\"#BF8FFF\" fill-opacity=\"0.16\" stroke=\"#BF8FFF\" stroke-width=\"1.6\"/><text x=\"690.0\" y=\"98.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">支付</text><text x=\"690.0\" y=\"122.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">独立开发·部署·扩容</text><text x=\"400\" y=\"36\" font-size=\"16\" font-weight=\"800\" fill=\"#EBEBF5\" text-anchor=\"middle\">重复的公共功能抽成独立小服务</text><rect x=\"230\" y=\"178\" width=\"340\" height=\"36\" rx=\"18\" fill=\"#64D2FF\" fill-opacity=\"0.18\" stroke=\"#64D2FF\" stroke-width=\"1.4\"/><text x=\"400.0\" y=\"202\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">服务之间 HTTP / RPC 轻量通信</text><text x=\"400\" y=\"248\" font-size=\"14\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">每个服务围绕一个业务构建，甚至可用不同语言、不同存储</text></svg></span>"
        },
        {
          "t": "callout",
          "html": "<b>Martin Fowler 的定义口径</b>：单体拆成多个小型服务，各自独立运行、独立开发部署，靠轻量机制互相协调，甚至可以用不同语言和不同存储",
          "blue": true
        }
      ]
    },
    {
      "title": "回扣：六个组件把小服务治理成整体",
      "blocks": [
        {
          "t": "p",
          "html": "回看前几期讲过的组件，整条链就串起来了。它们干的是同一件事：<b>把拆出去的小服务重新治理成一个整体</b>"
        },
        {
          "t": "p",
          "html": "<span class=\"svgcard\" style=\"display:block\" role=\"img\" aria-label=\"六个微服务治理组件图\"><svg viewBox=\"0 0 800 262\" xmlns=\"http://www.w3.org/2000/svg\"><rect x=\"24\" y=\"10\" width=\"240\" height=\"76\" rx=\"12\" fill=\"#FF9F0A\" fill-opacity=\"0.16\" stroke=\"#FF9F0A\" stroke-width=\"1.6\"/><text x=\"144.0\" y=\"44.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Gateway</text><text x=\"144.0\" y=\"68.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">守在入口</text><rect x=\"280\" y=\"10\" width=\"240\" height=\"76\" rx=\"12\" fill=\"#409CFF\" fill-opacity=\"0.16\" stroke=\"#409CFF\" stroke-width=\"1.6\"/><text x=\"400.0\" y=\"44.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Nacos</text><text x=\"400.0\" y=\"68.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">服务互相找到</text><rect x=\"536\" y=\"10\" width=\"240\" height=\"76\" rx=\"12\" fill=\"#64D2FF\" fill-opacity=\"0.16\" stroke=\"#64D2FF\" stroke-width=\"1.6\"/><text x=\"656.0\" y=\"44.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">OpenFeign</text><text x=\"656.0\" y=\"68.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">发起调用</text><rect x=\"24\" y=\"102\" width=\"240\" height=\"76\" rx=\"12\" fill=\"#FF6B6B\" fill-opacity=\"0.16\" stroke=\"#FF6B6B\" stroke-width=\"1.6\"/><text x=\"144.0\" y=\"136.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Sentinel</text><text x=\"144.0\" y=\"160.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">下游变慢先降级</text><rect x=\"280\" y=\"102\" width=\"240\" height=\"76\" rx=\"12\" fill=\"#BF8FFF\" fill-opacity=\"0.16\" stroke=\"#BF8FFF\" stroke-width=\"1.6\"/><text x=\"400.0\" y=\"136.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">Seata</text><text x=\"400.0\" y=\"160.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">跨服务事务兜底</text><rect x=\"536\" y=\"102\" width=\"240\" height=\"76\" rx=\"12\" fill=\"#30D158\" fill-opacity=\"0.16\" stroke=\"#30D158\" stroke-width=\"1.6\"/><text x=\"656.0\" y=\"136.0\" font-size=\"19\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">SkyWalking</text><text x=\"656.0\" y=\"160.0\" font-size=\"13\" fill=\"rgba(235,235,245,.62)\" text-anchor=\"middle\">整条链路画出来</text><rect x=\"170\" y=\"208\" width=\"460\" height=\"36\" rx=\"18\" fill=\"#409CFF\" fill-opacity=\"0.18\" stroke=\"#409CFF\" stroke-width=\"1.4\"/><text x=\"400.0\" y=\"232\" font-size=\"15\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">把拆出去的小服务重新治理成一个整体</text></svg></span>"
        },
        {
          "t": "table",
          "head": [
            "组件",
            "在这套架构里干什么"
          ],
          "rows": [
            [
              "<b>Nacos</b>",
              "让服务互相找到（注册与发现）"
            ],
            [
              "<b>OpenFeign</b>",
              "发起服务之间的调用"
            ],
            [
              "<b>Sentinel</b>",
              "下游变慢时先降级，把流量扛住"
            ],
            [
              "<b>Seata</b>",
              "保证跨服务事务要么全成、要么全回滚"
            ],
            [
              "<b>Gateway</b>",
              "守在入口"
            ],
            [
              "<b>SkyWalking</b>",
              "把整条调用链路画出来"
            ]
          ]
        }
      ]
    },
    {
      "title": "代价：小团队别急着上微服务",
      "blocks": [
        {
          "t": "p",
          "html": "微服务也不是没有代价，拆得越细，要付的账越多："
        },
        {
          "t": "ul",
          "items": [
            "服务一多，<b>调用链路就变长</b>",
            "<b>网络调用</b>比同进程里的方法调用慢",
            "跨服务一致性要靠<b>分布式事务</b>兜底",
            "出问题要顺着链路<b>逐个排查</b>",
            "落地还要搭一整套治理组件，<b>复杂度高一个量级</b>"
          ]
        },
        {
          "t": "callout",
          "html": "<b>取舍结论</b>：微服务不是万能答案。业务量不大、团队就几个人，<b>单体反而是最划算的选择</b>，没必要为了微服务而上微服务——七代架构每一代都是被流量逼出来的，不是先设计好再套上去的"
        },
        {
          "t": "cards",
          "items": [
            {
              "name": "一句话记住七代",
              "en": "单机 → 分机+缓存 → 集群 → 数据库扩容 → 入口机房 → 拆分 → 微服务",
              "desc": "每一代只多加一样东西，解决上一代暴露的那个瓶颈；瓶颈在应用加应用，瓶颈在库扩库，瓶颈在入口扩入口，最后瓶颈在代码组织才拆服务"
            },
            {
              "name": "判断该不该拆",
              "en": "先看流量与团队，再看架构名词",
              "desc": "重复公共模块、独立迭代诉求、流量规模都到了，拆分才划算；否则单体的开发、部署、排查成本都低得多"
            }
          ]
        }
      ]
    },
    {
      "title": "允许放图标的技术：图标加介绍",
      "blocks": [
        {
          "t": "p",
          "html": "介绍技术时配它自己的商标图标认得快，但图标能不能放要看各家官方规矩：只放明确允许介绍性使用的，不允许或查不清的只写名称文字、不放标志图，也不暗示官方背书。这一篇核完能放的是下面 4 个"
        },
        {
          "t": "p",
          "html": "<span style=\"display:flex;flex-wrap:wrap;gap:18px;align-items:center\"><span style=\"text-align:center\"><img src=\"https://skillicons.dev/icons?i=tomcat\" alt=\"Apache Tomcat 图标\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px\"><b>Tomcat</b></span><span style=\"text-align:center\"><img src=\"https://skillicons.dev/icons?i=hadoop\" alt=\"Apache Hadoop 图标\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px\"><b>Hadoop</b></span><span style=\"text-align:center\"><img src=\"https://skillicons.dev/icons?i=redis\" alt=\"Redis 图标\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px\"><b>Redis</b></span><span style=\"text-align:center\"><img src=\"https://skillicons.dev/icons?i=mongodb\" alt=\"MongoDB 图标\" width=\"56\" height=\"56\" loading=\"lazy\" style=\"display:block;margin:0 auto 6px\"><b>MongoDB</b></span></span>"
        },
        {
          "t": "table",
          "head": [
            "技术",
            "在七代架构里干什么",
            "为什么可以放图标"
          ],
          "rows": [
            [
              "<b>Apache Tomcat</b>",
              "第一到三代的应用服务器：单机时与数据库同机，分机后独占一台，集群时多台同部署",
              "Apache 项目，官方政策允许指名性使用，项目图形标志按 Apache 许可证授权"
            ],
            [
              "<b>Apache Hadoop（HDFS）</b>",
              "第五代专用存储里管文件的部分",
              "同属 Apache 项目，口径同 Tomcat"
            ],
            [
              "<b>Redis</b>",
              "第五代专用存储里管缓存的部分，第二代分布式缓存的典型实现",
              "官方允许在文章网站里信息性引用，须加归属声明，见文末"
            ],
            [
              "<b>MongoDB</b>",
              "第五代专用存储里管文档的部分",
              "官方允许用商标标识其产品，图标不改色不改形"
            ]
          ]
        },
        {
          "t": "p",
          "html": "另外两个 Apache 系组件 <b>SkyWalking</b> 与 <b>Seata</b> 政策上同样允许指名性使用，但常用图标库里没有现成图标文件，这次先只写名称、不硬凑图标；其余 <b>NGINX、F5、Elasticsearch、Spring 系的 OpenFeign 与 Gateway、Nacos、Sentinel</b> 没查到明确允许用标志图的官方规矩，或官方明确不授予、只许用文字商标，所以只写名称文字。举个反例：介绍 <b>MySQL</b> 时名称可以写，但海豚标志图须 Oracle 专门授权，不能随便放"
        }
      ]
    },
    {
      "title": "来源",
      "blocks": [
        {
          "t": "p",
          "html": "整理自老方聊架构《淘宝技术这十年，从单机到微服务的七代架构捋一遍》（2026-12-15 发布，时长 04:19，作者声明：个人观点，仅供参考）；文中架构图为按原视频画面结构自绘复现；技术商标图标只作介绍标识、归各自权利人所有，Redis is a registered trademark of Redis Ltd. Any rights therein are reserved to Redis Ltd.<br><a href=\"https://www.douyin.com/video/7719029150996008233\">https://www.douyin.com/video/7719029150996008233</a>"
        }
      ]
    }
  ]
};
