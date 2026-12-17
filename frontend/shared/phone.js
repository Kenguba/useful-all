/* shared source: phone application logic. Loaded by BOTH the standalone
 * page (frontend/pages/phone-cloud/index.html) and the hub module
 * (frontend/hub/modules/phone) — one copy; hub integration hooks live in the
 * module plumbing, not here. */

    // ================= 1. 12套弥散光晕渐变与全链路配色方案 =================
    const themes = {
      quote: window.SiteCommon.THEMES.slice(0, 6),
      shop: window.SiteCommon.THEMES.slice(6)
    };

    const allThemes = [...themes.quote, ...themes.shop];

    // ================= 2. 顶部 6 大场景速览卡片（字数精炼，确保手机端单行不换行、左右100%对齐） =================
    const scenarioCards = [
      {
        id: "scene-cheap",
        name: "游戏挂机 · 最便宜",
        nameEn: "Cheapest Game AFK",
        tag: "短租验证 · 章鱼/甘甘",
        tagEn: "Short Trial · Top 3",
        price: "¥0.56",
        unit: "/天起",
        shop: "章鱼 / 甘甘 / 小滴",
        targetGroup: "B倾向"
      },
      {
        id: "scene-anti-detect",
        name: "养号防检测 · 最稳档",
        nameEn: "Anti-Detection Farming",
        tag: "鲲鹏ARM · 板卡独立环境",
        tagEn: "Kunpeng ARM · Board",
        price: "¥18.0",
        unit: "/月起",
        shop: "VMOS / 多多 / 傲晨",
        targetGroup: "B·ARM虚拟化"
      },
      {
        id: "scene-overseas",
        name: "跨境海外 · 多国节点",
        nameEn: "Cross-Border & TikTok",
        tag: "80国住宅IP · 日封顶$1",
        tagEn: "80 Countries · $1 Cap",
        price: "$4.99",
        unit: "/月起",
        shop: "VMOS / 雷电海外",
        targetGroup: "B·ARM虚拟化"
      },
      {
        id: "scene-monthly",
        name: "性价比月卡 · 第一梯队",
        nameEn: "Best Value Monthly",
        tag: "官网实测 verified live",
        tagEn: "Verified Live Price",
        price: "¥20.0",
        unit: "/月起",
        shop: "多多 / VMOS / 甘甘",
        targetGroup: "B·ARM虚拟化"
      },
      {
        id: "scene-gangan",
        name: "甘甘云专章 · 第30家",
        nameEn: "#30 Special: Gangan",
        tag: "四档现行价 · 欢畅版无",
        tagEn: "4 Live Tiers · Verified",
        price: "¥7.50",
        unit: "/7天",
        shop: "ggyphone.com",
        targetGroup: "guide"
      },
      {
        id: "scene-selftest",
        name: "真机自测 · 8步核验",
        nameEn: "8-Step Hardware Check",
        tag: "0家真机托管 · 下单必测",
        tagEn: "0 Real Hosting · Test",
        price: "8 步",
        unit: "验真伪",
        shop: "点击进入自测",
        targetGroup: "guide"
      }
    ];

    // ================= 3. 完整 30 家云手机横评数据集 =================
    const all30Brands = [
      {
        id: 1,
        name: "红手指",
        nameEn: "Redfinger",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "湖南微算互联",
        siteText: "gc.com.cn",
        siteUrl: "https://gc.com.cn/faq/product/",
        shortPrice: "¥38/月起",
        pricingDetail: "VIP ¥38/月、GVIP ¥58/月、KVIP ¥77/月，年卡 ¥248 起",
        archDetail: "B: 官网称 ARM 云",
        modDetail: "GVIP 以上提供一键新机（可改机型/IMEI/MAC/序列号）",
        riskNote: "有公开退款投诉经市监调解退款记录，游戏挂机主力之一",
        evidence: "index",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 2,
        name: "雷电云",
        nameEn: "LDCloud",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "长沙雷电云网络",
        siteText: "ldcloud.net",
        siteUrl: "https://ldcloud.net/ch/features/packages",
        shortPrice: "¥26/月起",
        pricingDetail: "新用户月卡 ¥26 起；海外分 MVIP/XVIP 等（台/新/美/泰/韩/荷节点）",
        archDetail: "B: ARM（华为云商店标准型配置口径）",
        modDetail: "高阶套餐有一键新机",
        riskNote: "Google Play 有掉线/退款难差评",
        evidence: "index",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 3,
        name: "游峰 / 游游峰",
        nameEn: "Youfeng Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "未查到稳定官网",
        siteText: "",
        siteUrl: "",
        shortPrice: "官网无价",
        pricingDetail: "官网无稳定价；横评称低价、安卓 9",
        archDetail: "无法确认（横评称无独立 IP）",
        modDetail: "未查到",
        riskNote: "横评称晚高峰排队、次月涨价、长挂黑屏",
        evidence: "未查到",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 4,
        name: "Ace 云手机",
        nameEn: "Ace Cloud Phone",
        cat: "B倾向",
        catBadgeColor: "tag-teal",
        operator: "应用宝在架",
        siteText: "",
        siteUrl: "",
        shortPrice: "¥19.5/月",
        pricingDetail: "安卓 10 VIP ¥19.5/月（3.2G/35G）",
        archDetail: "B倾向: 自称 ARM 真实架构",
        modDetail: "自称支持一键新机/换机、ROOT、虚拟定位",
        riskNote: "横评称共享资源、增值包多",
        evidence: "index",
        hasOfficialDoc: false,
        hasModFeature: true
      },
      {
        id: 5,
        name: "双子星云手机",
        nameEn: "Gemini Cloud Phone",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "深圳市臂云科技",
        siteText: "com.gemini.cloud",
        siteUrl: "",
        shortPrice: "¥22/月起",
        pricingDetail: "月卡 ¥22 起；星动约 ¥28/月（3.2G/32G）",
        archDetail: "B: ARM 原生",
        modDetail: "有一键换机",
        riskNote: "同价位配置偏小；与嗒即云同主体",
        evidence: "index",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 6,
        name: "沐桦云",
        nameEn: "Muhua Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "上海沐桦科技",
        siteText: "muhuaphone.com",
        siteUrl: "http://muhuaphone.com",
        shortPrice: "官网无公开价",
        pricingDetail: "官网无公开价",
        archDetail: "无法确认（官网称弹性公有云资源）",
        modDetail: "未查到",
        riskNote: "公开信息极少",
        evidence: "index",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 7,
        name: "达龙云",
        nameEn: "Dalong Cloud (PC)",
        cat: "不适用",
        catBadgeColor: "tag-purple",
        operator: "上海/深圳达龙",
        siteText: "dalongyun.com",
        siteUrl: "http://dalongyun.com",
        shortPrice: "云电脑品类",
        pricingDetail: "无安卓云手机标准套餐价（主业云电脑/云游戏）",
        archDetail: "不适用（x86 云电脑逻辑）",
        modDetail: "不适用",
        riskNote: "勿与云手机混淆采购",
        evidence: "verified live",
        hasOfficialDoc: true,
        hasModFeature: false
      },
      {
        id: 8,
        name: "川川云手机",
        nameEn: "Chuanchuan Cloud",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "川川云官方",
        siteText: "ccynice.com",
        siteUrl: "https://ccynice.com/huodong.html",
        shortPrice: "¥15.8~25/月",
        pricingDetail: "双十一活动：首购 30 天 ¥25 起、365 天 ¥208 起（千川 30 天 ¥15.8）",
        archDetail: "B: 横评称 ARM 原生",
        modDetail: "横评称群控/Root 全含",
        riskNote: "活动价波动大，注意首购限定",
        evidence: "verified live",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 9,
        name: "小七云手机",
        nameEn: "Xiaoqi Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "未查到官网",
        siteText: "",
        siteUrl: "",
        shortPrice: "未查到",
        pricingDetail: "未查到官网价",
        archDetail: "无法确认",
        modDetail: "未查到",
        riskNote: "仅榜单提及“轻量”",
        evidence: "未查到",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 10,
        name: "傲晨云",
        nameEn: "Aochen Cloud",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "傲晨云官方",
        siteText: "aochenyun.com",
        siteUrl: "http://aochenyun.com",
        shortPrice: "¥18/月起",
        pricingDetail: "基础约 ¥18 起、标准 ¥28/月（8核/4G/44G）",
        archDetail: "B: 鲲鹏 ARM",
        modDetail: "支持一键新机",
        riskNote: "触控偏慢反馈；养号防检测相对推荐之一",
        evidence: "index",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 11,
        name: "嗒即云",
        nameEn: "Daji Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "深圳市臂云科技",
        siteText: "",
        siteUrl: "",
        shortPrice: "未查到",
        pricingDetail: "未查到官网价",
        archDetail: "无法确认",
        modDetail: "未查到",
        riskNote: "品牌与双子星关系需以主体为准",
        evidence: "未查到",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 12,
        name: "小滴云",
        nameEn: "Xiaodi Cloud",
        cat: "B倾向",
        catBadgeColor: "tag-teal",
        operator: "雷电云旗下",
        siteText: "",
        siteUrl: "",
        shortPrice: "¥13.9起(批量)",
        pricingDetail: "¥13.9 起（多为 10 台批量口径，单台有 ¥38 冲突）",
        archDetail: "B倾向（雷电系 ARM）",
        modDetail: "支持一键新机",
        riskNote: "低价口径含批量前提，个人价以 App 为准",
        evidence: "index",
        hasOfficialDoc: false,
        hasModFeature: true
      },
      {
        id: 13,
        name: "VMOS 云手机",
        nameEn: "VMOS Cloud",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "VMOS 官方",
        siteText: "vmoscloud.com",
        siteUrl: "https://vmoscloud.com/zh/price",
        shortPrice: "¥23.8/月起",
        pricingDetail: "国内 A 版 ¥23.8/月起；海外标准机 $4.99/月起、高端云真机 $13.99/月",
        archDetail: "B(板卡型): 国内公示 3588S/骁龙 865；海外有真实机型测试档",
        modDetail: "国内可 ROOT、一键新机；海外一键随机机型/IMEI",
        riskNote: "海外版常与 Multilogin 比较，虚拟机背景深厚",
        evidence: "verified live",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 14,
        name: "多多云手机",
        nameEn: "Duoduo Cloud",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "福建多多云科技",
        siteText: "ddyun.com",
        siteUrl: "https://ddyun.com",
        shortPrice: "¥20/月起",
        pricingDetail: "基础 ¥20/月、旗舰 ¥25/月（按天 ¥1.8、按时 ¥0.08）",
        archDetail: "B: 华为鲲鹏 ARM、GPU 加速",
        modDetail: "设备大师一键新机另付 ¥13/30天",
        riskNote: "官网营销文价格版本多，下单以 App 为准",
        evidence: "verified live",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 15,
        name: "精灵云",
        nameEn: "Jingling Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "官网未稳定查到",
        siteText: "",
        siteUrl: "",
        shortPrice: "约¥28/月",
        pricingDetail: "横评：惠享 V4 约 ¥28/月（8核/4G，安卓 10）",
        archDetail: "无法确认",
        modDetail: "主打海量真实机型库（本质改机型库）",
        riskNote: "跨境/团队功能弱",
        evidence: "index",
        hasOfficialDoc: false,
        hasModFeature: true
      },
      {
        id: 16,
        name: "八通云",
        nameEn: "Batong Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "未查到官网",
        siteText: "",
        siteUrl: "",
        shortPrice: "按时计费(传)",
        pricingDetail: "未查到官网价（榜单称按小时计费）",
        archDetail: "无法确认",
        modDetail: "未查到",
        riskNote: "稳定性一般",
        evidence: "未查到",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 17,
        name: "章鱼云手机",
        nameEn: "Zhangyu Cloud (NetEase)",
        cat: "疑似C",
        catBadgeColor: "tag-orange",
        operator: "网易系",
        siteText: "zy.16163.com",
        siteUrl: "https://zy.16163.com",
        shortPrice: "¥0.56/天起",
        pricingDetail: "低至 ¥0.56/天 (verified live 官网实测)",
        archDetail: "存疑: 横评单源称大量 x86 转译",
        modDetail: "官网明示支持 ADB 调试；一键新机未查到",
        riskNote: "低价档性能/离线挂机弱",
        evidence: "verified live",
        hasOfficialDoc: true,
        hasModFeature: false
      },
      {
        id: 18,
        name: "集智云",
        nameEn: "Jizhi Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "未查到云手机官网",
        siteText: "",
        siteUrl: "",
        shortPrice: "未查到",
        pricingDetail: "未查到官网价",
        archDetail: "无法确认",
        modDetail: "未查到",
        riskNote: "疑为小众/已转型，谨慎预付",
        evidence: "未查到",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 19,
        name: "掌派云手机",
        nameEn: "Palmpai Cloud",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "长沙九维时空",
        siteText: "palmpai.com",
        siteUrl: "https://palmpai.com",
        shortPrice: "横评¥23.9起",
        pricingDetail: "官网无公开价；横评 ¥23.9 起",
        archDetail: "B: 官网自研蚁坞 ARM 服务器+屯云 ARM 平台",
        modDetail: "官网称批量定制/一键同步；改机未查到",
        riskNote: "定位含跨境电商/云办公/云营销",
        evidence: "verified live",
        hasOfficialDoc: true,
        hasModFeature: false
      },
      {
        id: 20,
        name: "易舜云",
        nameEn: "Yishun Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "长沙易舜信息",
        siteText: "ysyos.com",
        siteUrl: "http://ysyos.com",
        shortPrice: "未查到官网价",
        pricingDetail: "未查到官网价",
        archDetail: "无法确认",
        modDetail: "横评称一键换机",
        riskNote: "配置透明度低",
        evidence: "index",
        hasOfficialDoc: false,
        hasModFeature: true
      },
      {
        id: 21,
        name: "泡泡云",
        nameEn: "Paopao Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "未查到官网",
        siteText: "",
        siteUrl: "",
        shortPrice: "未查到",
        pricingDetail: "未查到官网价",
        archDetail: "无法确认",
        modDetail: "未查到",
        riskNote: "仅榜单提及“年轻化界面”",
        evidence: "未查到",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 22,
        name: "桃心云",
        nameEn: "Taoxin Cloud",
        cat: "B倾向",
        catBadgeColor: "tag-teal",
        operator: "桃心云官方",
        siteText: "taoxyun.com",
        siteUrl: "http://taoxyun.com",
        shortPrice: "¥13.9~35/月",
        pricingDetail: "入门 ¥13.9 起、主档约 ¥30–35/月",
        archDetail: "B倾向: 横评称独立 ARM 硬件切片",
        modDetail: "横评称可改品牌型号/序列号、一键新机",
        riskNote: "AI 托管为卖点；群控规模上限小",
        evidence: "index",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 23,
        name: "云帅云手机",
        nameEn: "Yunshuai Cloud",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "云帅官方",
        siteText: "yuncap.com",
        siteUrl: "http://yuncap.com",
        shortPrice: "¥28~36/月",
        pricingDetail: "标准 ¥28/专业 ¥36（2022与2026价格口径冲突，以App为准）",
        archDetail: "B: 自称真实 ARM 硬件",
        modDetail: "一键新机/换机、ROOT、虚拟定位、Xposed、克隆云机",
        riskNote: "稳定性/掉线率约 1% 反馈",
        evidence: "index",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 24,
        name: "WA 云机",
        nameEn: "WA Cloud Phone",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "瓦雷科技",
        siteText: "com.walei.vephone",
        siteUrl: "",
        shortPrice: "未查到",
        pricingDetail: "未查到官网价",
        archDetail: "无法确认",
        modDetail: "未查到",
        riskNote: "公开信息极少，下载量小",
        evidence: "未查到",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 25,
        name: "鸟人云手机",
        nameEn: "Niaoren Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "长沙乐玩助手",
        siteText: "",
        siteUrl: "",
        shortPrice: "无官网具体价",
        pricingDetail: "应用宝称“全网超低价”，无具体官网价",
        archDetail: "无法确认",
        modDetail: "支持虚拟定位、批量装卸、一键恢复",
        riskNote: "体量小",
        evidence: "index",
        hasOfficialDoc: false,
        hasModFeature: true
      },
      {
        id: 26,
        name: "蘑菇云手机",
        nameEn: "Mogu Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "蘑菇云应用",
        siteText: "com.mushroomcloud.app",
        siteUrl: "",
        shortPrice: "横评¥27/月",
        pricingDetail: "横评：¥27/月（8核/4G/128G）",
        archDetail: "无法确认",
        modDetail: "横评称一键换参数、虚拟定位",
        riskNote: "高峰延迟大",
        evidence: "index",
        hasOfficialDoc: false,
        hasModFeature: true
      },
      {
        id: 27,
        name: "小六云手机",
        nameEn: "Xiaoliu Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "小六云应用",
        siteText: "com.mykj.six.cloud.phone",
        siteUrl: "",
        shortPrice: "未查到",
        pricingDetail: "未查到官网价",
        archDetail: "无法确认",
        modDetail: "未查到",
        riskNote: "公开信息极少",
        evidence: "未查到",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 28,
        name: "掌中宝云手机",
        nameEn: "Zhangzhongbao Cloud",
        cat: "无法确认",
        catBadgeColor: "tag-gray",
        operator: "未查到复核官网",
        siteText: "",
        siteUrl: "",
        shortPrice: "未查到",
        pricingDetail: "未查到官网价",
        archDetail: "无法确认",
        modDetail: "未查到",
        riskNote: "公开信息极少",
        evidence: "未查到",
        hasOfficialDoc: false,
        hasModFeature: false
      },
      {
        id: 29,
        name: "爱云兔",
        nameEn: "Aiyuntu (Haima Cloud)",
        cat: "B·ARM虚拟化",
        catBadgeColor: "tag-green",
        operator: "海马云系",
        siteText: "aytpc.haimawan.com",
        siteUrl: "https://aytpc.haimawan.com",
        shortPrice: "¥25~28/月",
        pricingDetail: "基础约 ¥25–28/月",
        archDetail: "B: ARM 阵列服务器+容器化安卓虚拟化",
        modDetail: "一键换机另付 ¥25/30天",
        riskNote: "大厂（海马云）技术背景",
        evidence: "index",
        hasOfficialDoc: true,
        hasModFeature: true
      },
      {
        id: 30,
        name: "甘甘云手机",
        nameEn: "Gangan Cloud (#30 Special)",
        cat: "B倾向",
        catBadgeColor: "tag-teal",
        operator: "湖南威红科技",
        siteText: "ggyphone.com",
        siteUrl: "https://ggyphone.com",
        shortPrice: "¥7.5/7天起",
        pricingDetail: "VIP ¥23.90/30天、GVIP ¥48、KVIP ¥65、XVIP ¥139（7天档 ¥7.50 起）",
        archDetail: "B倾向: 标称 12/16/24 核远超手机 SoC，逻辑上为服务器端 vCPU 切片",
        modDetail: "未查到改机/一键新机官方说明",
        riskNote: "品牌小且年轻（2023），“欢畅版”官网无，建议先买 7 天档试用",
        evidence: "verified live",
        hasOfficialDoc: true,
        hasModFeature: false
      }
    ];

    const categoryGroupsMeta = [
      {
        id: "group-b-arm",
        cat: "B·ARM虚拟化",
        icon: "✦",
        title: "B · ARM 虚拟化（服务器/板卡阵列）",
        titleEn: "B · ARM Virtualization (Server/Board Array)",
        subtitle: "含鲲鹏ARM、RK3588S/骁龙865板卡、自研ARM阵列",
        subtitleEn: "Kunpeng ARM, RK3588S/SD865 Boards, ARM Server",
        minLabel: "¥15.8/月起"
      },
      {
        id: "group-b-lean",
        cat: "B倾向",
        icon: "✳",
        title: "B 倾向 · 疑似 ARM 虚拟化（证据较弱）",
        titleEn: "B-Leaning · Likely ARM Slicing",
        subtitle: "含甘甘云手机（#30专章）、小滴云、桃心云、Ace云",
        subtitleEn: "Includes Gangan Cloud (#30), Xiaodi, Taoxin, Ace",
        minLabel: "¥7.5/7天起"
      },
      {
        id: "group-c-x86",
        cat: "疑似C",
        icon: "⚠️",
        title: "疑似 C · x86 指令集转译",
        titleEn: "Suspected C · x86 Translation",
        subtitle: "章鱼云手机（网易系，单源称大量 x86 转译，支持 ADB）",
        subtitleEn: "Zhangyu Cloud (NetEase, ADB supported)",
        minLabel: "¥0.56/天起"
      },
      {
        id: "group-unknown",
        cat: "无法确认",
        icon: "◈",
        title: "无法确认 · 无官网架构/芯片公示",
        titleEn: "Unverified · No Official Architecture Info",
        subtitle: "无官网架构说明、无芯片命名或未查到稳定官网",
        subtitleEn: "Missing official specs or stable website",
        minLabel: "谨慎预付"
      },
      {
        id: "group-na",
        cat: "不适用",
        icon: "💻",
        title: "不适用 · x86 云电脑品类",
        titleEn: "N/A · x86 Cloud PC Category",
        subtitle: "达龙云（主业为云电脑/云游戏，勿与安卓云手机混淆）",
        subtitleEn: "Dalong Cloud (Cloud PC, do not confuse with Android)",
        minLabel: "云电脑"
      }
    ];

    const selfTestSteps = [
      {
        step: 1,
        title: "装 Device Info HW 查 SoC 与传感器",
        titleEn: "1. Install Device Info HW (SoC/GPU & Sensors)",
        desc: "看 SoC 型号／GPU（Mali／Adreno 为真机图形线；出现 <code>SwiftShader</code>／<code>VirGL</code>／<code>ANGLE</code> 则可疑）、传感器数值是否随摇晃变化"
      },
      {
        step: 2,
        title: "AIDA64／CPU-Z 核验指令集 ABI",
        titleEn: "2. AIDA64 / CPU-Z Check CPU ABI",
        desc: "看 CPU ABI 须为 <code>arm64-v8a</code>；出现 <code>x86_64</code>、<code>houdini</code>、<code>ndk_translation</code> 字样即为 x86 转译（C类）"
      },
      {
        step: 3,
        title: "查系统属性（ADB 或终端命令）",
        titleEn: "3. Check System Properties via ADB/Terminal",
        desc: "执行 <code>getprop ro.hardware</code>（goldfish/ranchu/vbox = 模拟器）、<code>ro.kernel.qemu</code>（=1 即模拟器）、<code>/proc/cpuinfo</code>"
      },
      {
        step: 4,
        title: "安兔兔／鲁大师验机跑分核对",
        titleEn: "4. AnTuTu / Ludashi Benchmark Verification",
        desc: "跑分量级与核数／内存是否匹配（如甘甘云标称“24核”不可能是单颗手机 SoC，必为服务器 vCPU 切片）"
      },
      {
        step: 5,
        title: "Momo／环境检测 App 查一键新机联动",
        titleEn: "5. Momo / Environment Detector & One-Click Mod",
        desc: "查 IMEI／MAC／Android ID 是否全零或重复；一键新机前后对比基带与指纹是否联动变化（仅改型号=软改）"
      },
      {
        step: 6,
        title: "Sensor Test 传感器活体微噪声测试",
        titleEn: "6. Sensor Test Live Micro-Noise Check",
        desc: "云端静止时陀螺仪／加速度应有微噪声而非死板的恒定直线或全 0；核对 GPS 与节点 IP 归属地"
      },
      {
        step: 7,
        title: "同批 ≥3 台交叉比对模板镜像",
        titleEn: "7. Cross-Compare ≥3 Instances for Template Cloning",
        desc: "同批开 ≥3 台，比对 IMEI 前缀、MAC、序列号、Build 时间（批量雷同即为机房同源镜像，养号易连坐）"
      },
      {
        step: 8,
        title: "断网保活与晚高峰（20–23点）实测",
        titleEn: "8. Offline Keep-Alive & Peak Hour (20:00–23:00) Test",
        desc: "先买 7 天短租档（如甘甘云 VIP ¥7.50），验证本地关机后云端是否保活，并在 20–23 点晚高峰测试掉线率"
      }
    ];

    // ================= 4. 状态管理 =================
    let currentTab = 'matrix';
    let quoteIndex = 0;
    let shopIndex = 5;
    let currentGlobalThemeIndex = 11;
    let currentLang = 'zh';
    let isDarkMode = false;
    let isBlackMode = false;

    // ================= 4b. 跨子域名共享偏好 Cookie A（与 ai-shop / ip-check / 2fa-auth / skill-board 同口径） =================
    function readSharedA(){ return window.SiteCommon.readA(); }
    function writeSharedA(){ window.SiteCommon.writeA({lang: currentLang, mode: isBlackMode ? 'black' : (isDarkMode ? 'dark' : 'light'), themeIdx: currentGlobalThemeIndex}); }
    function savePhonePrefs(){try{localStorage.setItem('phone-theme-idx',String(currentGlobalThemeIndex));localStorage.setItem('phone-dark',isDarkMode?'1':'0');localStorage.setItem('phone-black',isBlackMode?'1':'0');localStorage.setItem('phone-lang',currentLang);}catch(e){}}
    (function(){var hasLocal=false;try{var tk=localStorage.getItem('phone-theme-idx'),dk=localStorage.getItem('phone-dark'),lk=localStorage.getItem('phone-lang');if(tk!==null){var ti=parseInt(tk,10);if(ti>=0&&ti<12)currentGlobalThemeIndex=ti;hasLocal=true;}if(dk!==null){isDarkMode=dk==='1';hasLocal=true;}var bk=localStorage.getItem('phone-black');if(bk!==null){isBlackMode=bk==='1';hasLocal=true;}if(lk==='en'||lk==='zh'){currentLang=lk;hasLocal=true;}}catch(e){}var a=readSharedA();if(a){currentGlobalThemeIndex=a.t-1;isDarkMode=a.m==='0'||a.m==='2';isBlackMode=a.m==='2';currentLang=a.l==='1'?'en':'zh';savePhonePrefs();}else if(hasLocal){writeSharedA();}if(currentGlobalThemeIndex<6)quoteIndex=currentGlobalThemeIndex;else shopIndex=currentGlobalThemeIndex-6;})();
    let currentCategory = 'all';
    let filterOfficialOnly = false;
    let filterModOnly = false;
    const completedSteps = new Set([1, 3]);

    const openSiteGroups = new Set([
      'group-b-arm',
      'group-b-lean',
      'group-c-x86',
      'group-unknown',
      'group-na'
    ]);

    function siteEscape(text) {
      return String(text).replace(/[&<>"']/g, ch => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
      }[ch]));
    }

    // ================= 5. 核心主题渲染函数 =================
    function applyThemeByGlobalIndex(index) {
      currentGlobalThemeIndex = index;
      const themeObj = allThemes[index];
      if (!themeObj) return;

      if (index < 6) {
        quoteIndex = index;
      } else {
        shopIndex = index - 6;
      }

      const root = document.documentElement;
      root.style.setProperty('--orb-color-1', themeObj.orb1);
      root.style.setProperty('--orb-color-2', themeObj.orb2);
      root.style.setProperty('--refresh-btn-bg', themeObj.refreshBg);
      root.style.setProperty('--send-circle-bg', themeObj.sendCircleBg);
      root.style.setProperty('--theme-accent', themeObj.accent);
      root.style.setProperty('--theme-tag-bg', themeObj.tagBg);
      root.style.setProperty('--theme-tag-text', themeObj.tagText);
      root.style.setProperty('--search-glow', themeObj.glow);

      if (themeObj.isHolo) {
        root.setAttribute('data-holo', 'true');
      } else {
        root.removeAttribute('data-holo');
      }

      if (!isDarkMode) {
        root.style.setProperty('--page-bg', themeObj.pageBg);
      }

      var mtc = document.getElementById('themeColorMeta');
      if (mtc) mtc.setAttribute('content', isBlackMode ? '#000000' : (isDarkMode ? '#090D16' : themeObj.pageBg));

      updateSwatchActiveState();
    }

    function renderThemeSwatches() {
      const grid = document.getElementById('themeSwatchGrid');
      grid.innerHTML = allThemes.map((t, idx) => {
        const label = currentLang === 'zh' ? t.name : t.nameEn;
        const isActive = idx === currentGlobalThemeIndex ? 'active' : '';
        const holoClass = t.isHolo ? 'holo-animated' : '';
        return `
          <div class="theme-swatch-item ${isActive}" data-theme-idx="${idx}" onclick="selectThemeFromPanel(${idx})">
            <span class="swatch-orb-preview ${holoClass}" style="background: linear-gradient(135deg, ${t.orb1} 0%, ${t.orb2} 65%, ${t.refreshBg} 100%);"></span>
            <span class="swatch-label">${label}</span>
          </div>
        `;
      }).join('');
    }

    function updateSwatchActiveState() {
      document.querySelectorAll('.theme-swatch-item').forEach(el => {
        const idx = Number(el.getAttribute('data-theme-idx'));
        el.classList.toggle('active', idx === currentGlobalThemeIndex);
      });
    }

    function openThemePanel() {
      document.getElementById('themePopover').classList.add('open');
      document.getElementById('themeBackdrop').classList.add('open');
      if (navigator.vibrate) navigator.vibrate(18);
    }

    function closeThemePanel() {
      document.getElementById('themePopover').classList.remove('open');
      document.getElementById('themeBackdrop').classList.remove('open');
      document.querySelectorAll('.theme-swatch-item').forEach(el => el.classList.remove('sliding-hover'));
    }

    function selectThemeFromPanel(idx) {
      applyThemeByGlobalIndex(idx);
      savePhonePrefs();
      writeSharedA();
      closeThemePanel();
    }

    (function initThemeButtonGestures(){
  const btn=document.getElementById('darkModeBtn');
  window.SiteCommon.pressDrag({el:btn,itemSelector:".theme-swatch-item",
    onTap:()=>{const popover=document.getElementById("themePopover"); if(popover.classList.contains("open")) closeThemePanel(); else toggleDarkMode();},
    onOpen:()=>{openThemePanel()},
    onSlide:item=>{if(item){applyThemeByGlobalIndex(Number(item.getAttribute('data-theme-idx'))); if(navigator.vibrate)try{navigator.vibrate(8)}catch(e){}}},
    onSelect:()=>{savePhonePrefs(); writeSharedA(); closeThemePanel()}
  });
})();

    // ================= 6. Tab 切换 =================
    function switchTab(tabName) {
      if (currentTab === tabName) return;
      currentTab = tabName;

      const tabsContainer = document.getElementById('geminiTabs');
      tabsContainer.setAttribute('data-active', tabName);
      document.getElementById('tabMatrix').classList.toggle('active', tabName === 'matrix');
      document.getElementById('tabGuide').classList.toggle('active', tabName === 'guide');

      const targetGlobalIdx = tabName === 'matrix' ? quoteIndex : (6 + shopIndex);
      applyThemeByGlobalIndex(targetGlobalIdx);

      const grid = document.getElementById('contentGrid');
      grid.classList.add('switching');
      setTimeout(() => {
        renderAll();
        grid.classList.remove('switching');
      }, 180);
    }

    function toggleLanguage() {
      currentLang = currentLang === 'zh' ? 'en' : 'zh';
      const zh = currentLang === 'zh';
      document.getElementById('langText').textContent = zh ? '中文' : 'EN';
      document.getElementById('brandNameText').textContent = zh ? '云手机' : 'Cloud Phones';
      document.getElementById('tabMatrix').textContent = zh ? '横评总表 (30家)' : '30 Brands Matrix';
      document.getElementById('tabGuide').textContent = zh ? '甘甘云 · 8步验机' : 'Gangan · 8-Step Test';
      document.getElementById('searchInput').placeholder = zh
        ? '搜索品牌名，如：川川、VMOS、章鱼、甘甘...'
        : 'Search brand, e.g. VMOS, Redfinger, Gangan...';
      document.getElementById('panelTitle').textContent = zh ? '12色弥散主题' : '12 Diffuse Themes';
      document.getElementById('panelHint').textContent = zh ? '长按滑动或点击选择' : 'Long-press, slide or tap to pick';
      document.getElementById('chkOfficialText').textContent = zh ? '只看有官网价/官方文档' : 'Official Price/Docs Only';
      document.getElementById('chkModText').textContent = zh ? '只看含一键新机/改机说明' : 'One-Click Modding Only';

      savePhonePrefs();
      writeSharedA();
      renderThemeSwatches();
      renderAll();
    }

    /* 三态 mode：light / dark / black（对应 Cookie A 日夜位 1 / 0 / 2），图标按 mode 三值切换：light 太阳、dark 半实心圆、black 全实心月亮；界面不显示状态名 */
    const SUN_PATHS = '<circle cx="12" cy="12" r="4"></circle><line x1="12" y1="2" x2="12" y2="4.5"></line><line x1="12" y1="19.5" x2="12" y2="22"></line><line x1="4.93" y1="4.93" x2="6.7" y2="6.7"></line><line x1="17.3" y1="17.3" x2="19.07" y2="19.07"></line><line x1="2" y1="12" x2="4.5" y2="12"></line><line x1="19.5" y1="12" x2="22" y2="12"></line><line x1="4.93" y1="19.07" x2="6.7" y2="17.3"></line><line x1="17.3" y1="6.7" x2="19.07" y2="4.93"></line>';
    const HALF_PATHS = '<circle cx="12" cy="12" r="9"></circle><path d="M12 3a9 9 0 0 1 0 18z" fill="currentColor" stroke="none"></path>';
    const MOON_PATHS = '<path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" fill="currentColor" stroke="none"></path>';
    const ICON_PATHS = { light: SUN_PATHS, dark: HALF_PATHS, black: MOON_PATHS };
    function modeOf() { return isBlackMode ? 'black' : (isDarkMode ? 'dark' : 'light'); }
    let iconMode = null, iconTimer = null;
    function swapModeIcon(mode) {
      const icon = document.getElementById('sunMoonIcon'); if (!icon) return;
      if (iconMode === null) { icon.innerHTML = ICON_PATHS[mode]; iconMode = mode; return; }
      if (iconMode === mode) return; iconMode = mode;
      icon.classList.add('icon-out');
      clearTimeout(iconTimer);
      iconTimer = setTimeout(() => { icon.innerHTML = ICON_PATHS[mode]; icon.classList.remove('icon-out'); }, 210);
    }
    function toggleDarkMode() {
      if (!isDarkMode) { isDarkMode = true; isBlackMode = false; }
      else if (!isBlackMode) { isBlackMode = true; }
      else { isDarkMode = false; isBlackMode = false; }
      const root = document.documentElement;
      const btn = document.getElementById('darkModeBtn');
      btn.classList.add('rotating');
      setTimeout(() => btn.classList.remove('rotating'), 450);
      if (isDarkMode) {
        root.setAttribute('data-dark', 'true');
        if (isBlackMode) root.style.removeProperty('--page-bg'); else root.style.setProperty('--page-bg', '#090D16');
        document.getElementById('themeColorMeta').setAttribute('content', isBlackMode ? '#000000' : '#090D16');
      } else {
        root.removeAttribute('data-dark');
        document.getElementById('themeColorMeta').setAttribute('content', allThemes[currentGlobalThemeIndex].pageBg);
        root.style.setProperty('--page-bg', allThemes[currentGlobalThemeIndex].pageBg);
      }
      root.setAttribute('data-mode', modeOf());
      swapModeIcon(modeOf());
      savePhonePrefs();
      writeSharedA();
    }

    // ================= 7. 筛选与搜索逻辑 =================
    function selectCategory(cat, btnEl) {
      currentCategory = cat;
      document.querySelectorAll('.cat-chip').forEach(el => el.classList.remove('active'));
      if (btnEl) btnEl.classList.add('active');
      if (currentTab !== 'matrix') {
        switchTab('matrix');
        return;
      }
      renderAll();
    }

    function toggleOfficialFilter() {
      filterOfficialOnly = !filterOfficialOnly;
      const btn = document.getElementById('chkOfficialBtn');
      btn.classList.toggle('checked', filterOfficialOnly);
      renderAll();
    }

    function toggleModFilter() {
      filterModOnly = !filterModOnly;
      const btn = document.getElementById('chkModBtn');
      btn.classList.toggle('checked', filterModOnly);
      renderAll();
    }

    function resetCategoryFilter() {
      currentCategory = 'all';
      filterOfficialOnly = false;
      filterModOnly = false;
      document.querySelectorAll('.cat-chip').forEach(el => {
        el.classList.toggle('active', el.getAttribute('data-cat') === 'all');
      });
      document.getElementById('chkOfficialBtn').classList.remove('checked');
      document.getElementById('chkModBtn').classList.remove('checked');
      clearSearch();
    }

    let __searchDebounceTimer = 0;
    function handleSearchInput() {
      const val = document.getElementById('searchInput').value.trim();
      document.getElementById('clearBtn').classList.toggle('visible', val.length > 0);
      clearTimeout(__searchDebounceTimer);
      __searchDebounceTimer = setTimeout(renderAll, 120);
    }

    function clearSearch() {
      clearTimeout(__searchDebounceTimer);
      const input = document.getElementById('searchInput');
      input.value = '';
      document.getElementById('clearBtn').classList.remove('visible');
      renderAll();
    }

    function triggerSearchFocus() {
      const input = document.getElementById('searchInput');
      if (!input.value.trim()) {
        input.focus();
      } else {
        clearTimeout(__searchDebounceTimer);
        renderAll();
      }
    }

    function handleScenarioCardClick(targetGroup) {
      if (targetGroup === 'guide') {
        switchTab('guide');
        document.getElementById('siteListSection').scrollIntoView({ behavior: 'smooth' });
        return;
      }
      const chip = document.querySelector(`.cat-chip[data-cat="${targetGroup}"]`);
      selectCategory(targetGroup, chip);
      document.getElementById('siteListSection').scrollIntoView({ behavior: 'smooth' });
    }

    function toggleSiteGroup(groupId) {
      if (openSiteGroups.has(groupId)) openSiteGroups.delete(groupId);
      else openSiteGroups.add(groupId);
      const group = document.getElementById('site-group-' + groupId);
      if (group) {
        const opened = openSiteGroups.has(groupId);
        group.classList.toggle('open', opened);
        group.querySelector('.site-list-trigger').setAttribute('aria-expanded', String(opened));
      }
    }

    function toggleCheckStep(stepNum) {
      let done = false;
      if (completedSteps.has(stepNum)) {
        completedSteps.delete(stepNum);
      } else {
        completedSteps.add(stepNum);
        done = true;
      }
      const card = document.getElementById('selfTestSpecialCard');
      const item = card && card.querySelector(`.checklist-item[data-step="${stepNum}"]`);
      if (item) {
        item.classList.toggle('done', done);
        const badge = item.querySelector('.step-num-badge');
        if (badge) badge.textContent = done ? '✓' : String(stepNum);
        const cnt = card.querySelector('.site-list-count');
        if (cnt) cnt.textContent = `已完成 ${completedSteps.size} / 8 步`;
        return;
      }
      renderAll();
    }

    function openBrandModal(brandId) {
      const b = all30Brands.find(x => x.id === brandId);
      if (!b) return;
      const zh = currentLang === 'zh';
      const titleEl = document.getElementById('modalBrandTitle');
      const subEl = document.getElementById('modalBrandSub');
      const contentEl = document.getElementById('modalBrandContent');

      titleEl.textContent = `#${b.id} ${zh ? b.name : b.nameEn} · ${b.cat}`;
      subEl.textContent = `运营主体：${b.operator} · 证据分级：${b.evidence}`;

      const linkBtn = b.siteUrl
        ? `<a class="site-offer-link" href="${siteEscape(b.siteUrl)}" target="_blank" rel="noopener noreferrer" style="margin-top:6px;">访问官网 (${siteEscape(b.siteText || b.siteUrl)}) ↗</a>`
        : `<span class="domain-inline-pill">${siteEscape(b.siteText || '未查到稳定官网')}</span>`;

      contentEl.innerHTML = `
        <div class="modal-kv-row">
          <div class="modal-kv-label">${zh ? '最新资费（实测/横评口径）' : 'Pricing & Plans'}</div>
          <div class="modal-kv-val" style="color:var(--theme-accent);font-weight:800;">${siteEscape(b.pricingDetail)}</div>
        </div>
        <div class="modal-kv-row">
          <div class="modal-kv-label">${zh ? '技术底层架构判定' : 'Architecture Judgment'}</div>
          <div class="modal-kv-val">${siteEscape(b.archDetail)}</div>
        </div>
        <div class="modal-kv-row">
          <div class="modal-kv-label">${zh ? '改机 / 一键新机能力' : 'One-Click New Device / Modding'}</div>
          <div class="modal-kv-val">${siteEscape(b.modDetail)}</div>
        </div>
        <div class="modal-kv-row">
          <div class="modal-kv-label">${zh ? '口碑与风险提示' : 'Reputation & Risk Notes'}</div>
          <div class="modal-kv-val">${siteEscape(b.riskNote)}</div>
        </div>
        <div class="modal-kv-row">
          <div class="modal-kv-label">${zh ? '官网与核验来源' : 'Official Source'}</div>
          <div class="modal-kv-val">${linkBtn}</div>
        </div>
      `;

      document.getElementById('brandModalBackdrop').classList.add('open');
    }

    function closeBrandModal(e) {
      if (e && e.target && e.target.id !== 'brandModalBackdrop') return;
      document.getElementById('brandModalBackdrop').classList.remove('open');
    }

    function buildSpecialSectionsHtml() {
      const zh = currentLang === 'zh';
      const stepsHtml = selfTestSteps.map(s => {
        const isDone = completedSteps.has(s.step);
        return `
          <div class="checklist-item ${isDone ? 'done' : ''}" data-step="${s.step}" onclick="toggleCheckStep(${s.step})">
            <span class="step-num-badge">${isDone ? '✓' : s.step}</span>
            <div class="checklist-body">
              <div class="checklist-title">${zh ? s.title : s.titleEn}</div>
              <div class="checklist-desc">${s.desc}</div>
            </div>
          </div>
        `;
      }).join('');

      return `
        <div class="special-card" id="ganganSpecialCard">
          <div class="special-card-head">
            <div class="special-card-title">
              <span><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" style="width:16px;height:16px;vertical-align:-3px;margin-right:5px"><circle cx="11" cy="11" r="7"/><path d="M20.5 20.5L16.6 16.6"/></svg>甘甘云手机（第 30 家 · “欢畅版”专章）</span>
            </div>
            <a class="site-offer-link" href="https://ggyphone.com" target="_blank" rel="noopener noreferrer">ggyphone.com ↗</a>
          </div>
          <p class="site-list-subhead" style="margin-bottom:8px;">
            <strong>主体与备案：</strong>湖南威红科技有限公司 · 湘ICP备2023039366号-5 · 包名 <code>com.ganganyun.android</code><br>
            <strong>“欢畅版”核查结论：</strong><span style="color:#DC2626;font-weight:800;">未查到公开信息／官网无</span>；实地核对官网仅 VIP、GVIP、KVIP、XVIP 四档：
          </p>
          <div class="tier-table-wrap">
            <table class="tier-table">
              <thead>
                <tr>
                  <th>套餐档位</th>
                  <th>标称配置（vCPU切片）</th>
                  <th>安卓版本</th>
                  <th>7 天价</th>
                  <th>30 天价</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td><strong>VIP</strong></td>
                  <td>8 核 / 4G / 64G</td>
                  <td>安卓 10 / 11 / 12</td>
                  <td class="tier-price-highlight">¥7.50</td>
                  <td class="tier-price-highlight">¥23.90</td>
                </tr>
                <tr>
                  <td><strong>GVIP</strong></td>
                  <td>12 核 / 8G / 128G</td>
                  <td>安卓 10 / 11 / 12</td>
                  <td class="tier-price-highlight">¥16.50</td>
                  <td class="tier-price-highlight">¥48.00</td>
                </tr>
                <tr>
                  <td><strong>KVIP</strong></td>
                  <td>16 核 / 12G / 256G</td>
                  <td>安卓 10 / 11 / 12</td>
                  <td class="tier-price-highlight">¥23.00</td>
                  <td class="tier-price-highlight">¥65.00</td>
                </tr>
                <tr>
                  <td><strong>XVIP</strong></td>
                  <td>24 核 / 16G / 512G</td>
                  <td>安卓 10 / 11 / 12 / 13</td>
                  <td class="tier-price-highlight">¥38.00</td>
                  <td class="tier-price-highlight">¥139.00</td>
                </tr>
              </tbody>
            </table>
          </div>
          <p class="site-list-subhead" style="margin-bottom:0;">
            <strong>底层判定：</strong>B 倾向（标称 12/16/24 核远超单颗手机 SoC，逻辑上只能是服务器端 vCPU 切片）；官网未查到一键新机说明，建议先买 <strong>¥7.50 / 7天档</strong> 实测
          </p>
        </div>

        <div class="special-card" id="selfTestSpecialCard">
          <div class="special-card-head">
            <div class="special-card-title">
              <span><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:16px;height:16px;vertical-align:-3px;margin-right:5px"><path d="M10 3h4"/><path d="M10.8 3v5.2L5 17.6A2.2 2.2 0 0 0 6.9 21h10.2A2.2 2.2 0 0 0 19 17.6L13.2 8.2V3"/><path d="M7.6 14.5h8.8"/></svg>用户自测真机方法清单（8 步交互核验）</span>
            </div>
            <span class="site-list-count">已完成 ${completedSteps.size} / 8 步</span>
          </div>
          <p class="site-list-subhead" style="margin-bottom:8px;">
            点击任意步骤即可标记“已核验”；主流套餐 0 家可免自测确认为真机托管，短租到手后请按以下 8 步排查：
          </p>
          <div class="checklist-grid">
            ${stepsHtml}
          </div>
        </div>

        <div class="special-card">
          <div class="special-card-head" style="margin-bottom:4px;">
            <div class="special-card-title"><span><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="width:16px;height:16px;vertical-align:-3px;margin-right:5px"><path d="M10.2 13.8a5 5 0 0 0 7.1 0l2.9-2.9a5 5 0 0 0-7.1-7.1l-1.6 1.6"/><path d="M13.8 10.2a5 5 0 0 0-7.1 0l-2.9 2.9a5 5 0 0 0 7.1 7.1l1.6-1.6"/></svg>官网实测与索引来源直达（可横向滑动）</span></div>
          </div>
          <div class="source-links-wrap">
            <a class="site-offer-link" href="https://ggyphone.com" target="_blank" rel="noopener noreferrer">甘甘云 ggyphone.com ↗</a>
            <a class="site-offer-link" href="https://ccynice.com/huodong.html" target="_blank" rel="noopener noreferrer">川川云活动页 ↗</a>
            <a class="site-offer-link" href="https://vmoscloud.com/zh/price" target="_blank" rel="noopener noreferrer">VMOS Cloud 价格页 ↗</a>
            <a class="site-offer-link" href="https://zy.16163.com" target="_blank" rel="noopener noreferrer">章鱼云官网 ↗</a>
            <a class="site-offer-link" href="https://palmpai.com" target="_blank" rel="noopener noreferrer">掌派云官网 ↗</a>
            <a class="site-offer-link" href="https://ddyun.com" target="_blank" rel="noopener noreferrer">多多云 ddyun.com ↗</a>
            <a class="site-offer-link" href="https://gc.com.cn/faq/product/" target="_blank" rel="noopener noreferrer">红手指官网 FAQ ↗</a>
            <a class="site-offer-link" href="https://ldcloud.net/ch/features/packages" target="_blank" rel="noopener noreferrer">雷电海外套餐页 ↗</a>
          </div>
        </div>
      `;
    }

    // ================= 8. 主渲染函数 =================
    function renderAll() {
      const zh = currentLang === 'zh';
      const keyword = document.getElementById('searchInput').value.trim().toLowerCase();

      // 1. 顶部速览卡片：严格单行锁高，左右卡片100%对齐
      const grid = document.getElementById('contentGrid');
      grid.innerHTML = scenarioCards.map(card => {
        const title = zh ? card.name : card.nameEn;
        const tag = zh ? card.tag : card.tagEn;
        return `
          <div class="product-card" onclick="handleScenarioCardClick('${card.targetGroup}')">
            <div class="card-top">
              <div class="product-name">${siteEscape(title)}</div>
              <span class="product-tag">${siteEscape(tag)}</span>
            </div>
            <div class="card-bottom">
              <span class="product-price">${siteEscape(card.price)}<span class="currency">${siteEscape(card.unit)}</span></span>
              
            </div>
          </div>
        `;
      }).join('');

      // 2. 过滤 30 家品牌
      const filteredBrands = all30Brands.filter(b => {
        if (currentCategory !== 'all' && b.cat !== currentCategory) return false;
        if (filterOfficialOnly && !b.hasOfficialDoc) return false;
        if (filterModOnly && !b.hasModFeature) return false;
        if (!keyword) return true;
        const hay = [
          b.name, b.nameEn, b.cat, b.operator, b.siteText,
          b.pricingDetail, b.archDetail, b.modDetail, b.riskNote
        ].join(' ').toLowerCase();
        return hay.includes(keyword);
      });

      document.getElementById('filterStatusCount').textContent = zh
        ? `${filteredBrands.length} / 30 家`
        : `${filteredBrands.length} / 30`;

      const listContainer = document.getElementById('siteListGroups');
      const extraContainer = document.getElementById('extraSpecialSections');
      const titleEl = document.getElementById('siteListTitle');
      const subEl = document.getElementById('siteListSubtitle');
      const countEl = document.getElementById('siteListCount');

      if (currentTab === 'guide') {
        titleEl.textContent = zh ? '甘甘云手机专章 & 8 步真机自测清单' : 'Gangan Cloud Special & 8-Step Self-Test';
        subEl.textContent = zh
          ? '2026-11-05 自动抓取甘甘云官网四档现行价格 · 附 8 步硬件/指令集/传感器验真伪清单'
          : 'Live scraped Gangan Cloud 4 pricing tiers & 8-step hardware verification checklist';
        countEl.textContent = zh ? `已完成 ${completedSteps.size}/8 步` : `${completedSteps.size}/8 Done`;
        listContainer.innerHTML = buildSpecialSectionsHtml();
        extraContainer.innerHTML = '';
        return;
      }

      titleEl.textContent = zh ? '30 家云手机横向对比总表' : '30 Cloud Phones Comparison Matrix';
      subEl.textContent = zh
        ? '全宽视觉对齐排版 · 标签超出可横向滑动 · 点击任意卡片查看完整档案'
        : 'Full-width aligned cards · Single-line scrollable tags · Tap any card for dossier';

      const nonEmptyGroups = categoryGroupsMeta.map(gMeta => {
        const records = filteredBrands.filter(b => b.cat === gMeta.cat);
        return { ...gMeta, records };
      }).filter(g => g.records.length > 0);

      countEl.textContent = zh
        ? `${nonEmptyGroups.length} 组 · ${filteredBrands.length} 家`
        : `${nonEmptyGroups.length} groups · ${filteredBrands.length}`;

      if (nonEmptyGroups.length === 0) {
        listContainer.innerHTML = `<div class="empty-state">${zh ? '没有匹配的云手机品牌，点击搜索框左侧 + 号重置筛选' : 'No matching brands found. Tap + to reset filters.'}</div>`;
      } else {
        listContainer.innerHTML = nonEmptyGroups.map(group => {
          const opened = openSiteGroups.has(group.id);
          const gTitle = siteEscape(zh ? group.title : group.titleEn);
          const gSub = siteEscape(zh ? group.subtitle : group.subtitleEn);

          const rowsHtml = group.records.map(b => {
            const evBadgeClass = b.evidence === 'verified live'
              ? 'tag-teal'
              : (b.evidence === 'index' ? 'tag-amber' : 'tag-gray');
            const evLabel = b.evidence === 'verified live'
              ? '官网实测 verified live'
              : (b.evidence === 'index' ? '索引 index' : '官网未查到');

            const modTagClass = b.hasModFeature ? 'tag-blue' : 'tag-gray';
            const modShort = b.hasModFeature
              ? '支持一键新机'
              : (b.cat === '不适用' ? '云电脑不适用' : '未查到改机说明');

            const domainLabel = b.siteText ? b.siteText : (zh ? '未查到稳定官网' : 'No official site');
            const domainPill = `<span class="domain-inline-pill">🌐 ${siteEscape(domainLabel)}</span>`;

            const actionBtn = b.siteUrl
              ? `<a class="site-offer-link" href="${siteEscape(b.siteUrl)}" target="_blank" rel="noopener noreferrer" onclick="event.stopPropagation()">官网 ↗</a>`
              : `<button type="button" class="site-offer-link" onclick="event.stopPropagation(); openBrandModal(${b.id})">详情 &gt;</button>`;

            return `
              <div class="brand-item-card" onclick="openBrandModal(${b.id})">
                <!-- 第1行：#序号+品牌名+主体（左） | 起步价紧贴最右侧（右） -->
                <div class="brand-row-header">
                  <div class="brand-title-wrap">
                    <span class="brand-seq-num">#${b.id}</span>
                    <span class="brand-main-name">${siteEscape(zh ? b.name : b.nameEn)}</span>
                    <span class="brand-sub-operator">${siteEscape(b.operator)}</span>
                  </div>
                  <div class="brand-price-wrap">
                    <span class="brand-main-price">${siteEscape(b.shortPrice)}</span>
                  </div>
                </div>

                <!-- 第2行：三大核心属性胶囊（分类 + 证据口径 + 改机能力），单行不折行 -->
                <div class="brand-tags-bar">
                  <span class="attr-pill-tag ${b.catBadgeColor}">${siteEscape(b.cat)}</span>
                  <span class="attr-pill-tag ${evBadgeClass}">${siteEscape(evLabel)}</span>
                  <span class="attr-pill-tag ${modTagClass}">${siteEscape(modShort)}</span>
                </div>

                <!-- 第3块：无边框柔和参数盒，四维标签严格对齐 -->
                <div class="brand-specs-box">
                  <div class="spec-kv-item">
                    <span class="spec-kv-label">资费</span>
                    <span class="spec-kv-value">${siteEscape(b.pricingDetail)}</span>
                  </div>
                  <div class="spec-kv-item">
                    <span class="spec-kv-label">底层</span>
                    <span class="spec-kv-value">${siteEscape(b.archDetail)}</span>
                  </div>
                  <div class="spec-kv-item">
                    <span class="spec-kv-label">改机</span>
                    <span class="spec-kv-value">${siteEscape(b.modDetail)}</span>
                  </div>
                  <div class="spec-kv-item">
                    <span class="spec-kv-label risk-label">提示</span>
                    <span class="spec-kv-value risk-value">${siteEscape(b.riskNote)}</span>
                  </div>
                </div>

                <!-- 第4行（底部栏）：左侧展示官网域名/包名，右侧展示官网直达/详情按钮 -->
                <div class="brand-footer-bar">
                  <div class="brand-footer-domain">
                    ${domainPill}
                  </div>
                  ${actionBtn}
                </div>
              </div>
            `;
          }).join('');

          return `
            <article class="site-list-group ${opened ? 'open' : ''}" id="site-group-${group.id}">
              <button class="site-list-trigger" type="button" onclick="toggleSiteGroup('${group.id}')" aria-expanded="${opened}" aria-controls="offers-${group.id}">
                <span class="site-list-brand-icon" aria-hidden="true">${group.icon}</span>
                <span class="site-list-main">
                  <span class="site-list-name" style="display:block">${gTitle}</span>
                  <span class="site-list-detail" style="display:block">${gSub}</span>
                </span>
                <span class="site-list-minimum"><small>${zh ? '共 ' + group.records.length + ' 家' : group.records.length + ' Brands'}</small><strong>${siteEscape(group.minLabel)}</strong></span>
                <span class="site-list-arrow" aria-hidden="true">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="m6 9 6 6 6-6"/></svg>
                </span>
              </button>
              <div class="site-list-collapsible" id="offers-${group.id}">
                <div class="site-list-inner">
                  <div class="site-list-offers">${rowsHtml}</div>
                </div>
              </div>
            </article>
          `;
        }).join('');
      }

      extraContainer.innerHTML = buildSpecialSectionsHtml();
    }

    renderThemeSwatches();
    applyThemeByGlobalIndex(currentGlobalThemeIndex);
    if (isDarkMode) { const _wasBlack = isBlackMode; isDarkMode = false; isBlackMode = false; toggleDarkMode(); if (_wasBlack) toggleDarkMode(); }
    document.documentElement.setAttribute('data-mode', modeOf());
    if (currentLang === 'en') { currentLang = 'zh'; toggleLanguage(); } else { renderAll(); }
  
;

/* 长按禁原生菜单（ken 定版）：控件 contextmenu 全局委托拦截，输入区放行 */
document.addEventListener("contextmenu",function(e){if(e.target.closest("input,textarea,[contenteditable]"))return;if(e.target.closest("button,a,[role='button']"))e.preventDefault()});

