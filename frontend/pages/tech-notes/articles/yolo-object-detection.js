/* tech 文章数据：一篇一文件，字段格式见 frontend/规范/视觉与排版.md「tech 文章拆分结构」 */
window.__TECH_ARTICLES=window.__TECH_ARTICLES||{};
window.__TECH_ARTICLES["yolo-object-detection"]={
  "id": "yolo-object-detection",
  "title": "YOLO 目标检测：一顾而知全貌，从超速罚单讲到工业流水线",
  "shortTitle": "YOLO：一顾而知全貌",
  "category": "算法",
  "status": "已完成",
  "date": "2026-12-21",
  "tags": [
    "YOLO",
    "目标检测",
    "深度学习",
    "卷积",
    "交并比",
    "反向传播",
    "YOLO26",
    "边缘部署"
  ],
  "desc": "路上那么多车，系统怎么偏偏找到超速的你？从目标检测是什么、卷积怎么找特征、交并比怎么量框准不准，到反向传播怎么调几百万个参数，再到工业流水线为什么离不开轻量化 YOLO",
  "cover": {
    "bg": "linear-gradient(150deg,#854d0e 0%,#1a1202 70%)",
    "ink": "#FFE9A8"
  },
  "chips": [
    "目标检测",
    "You Only Look Once",
    "卷积",
    "交并比 IoU",
    "反向传播",
    "YOLO26n",
    "法猫learning"
  ],
  "backup": "https://drive.google.com/file/d/1Y3RXOQmpY71G8IyhLIQ-0mdsXPSA43bb/view?usp=drivesdk",
  "sections": [
    {
      "title": "一张罚单引出的问题：系统怎么找到你",
      "blocks": [
        {
          "t": "p",
          "html": "你开车超速，几天后收到一条违法通知。路上那么多车，系统是怎么找到你的？从<b>发现车辆、定位车牌，到识别车牌</b>，背后可能需要好几个环节；这一篇认识其中一个重要技术——<b>目标检测</b>，而 <b>YOLO</b> 就是目标检测领域最出圈的模型之一"
        },
        {
          "t": "p",
          "html": "<svg viewBox=\"0 0 800 170\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"一张超速罚单背后的链条\"><defs><marker id=\"ah\" markerWidth=\"8\" markerHeight=\"8\" refX=\"7\" refY=\"4\" orient=\"auto\"><path d=\"M0 0 L8 4 L0 8 z\" fill=\"#FF9F0A\"/></marker></defs><rect x=\"2\" y=\"2\" width=\"796\" height=\"166\" rx=\"14\" fill=\"#141005\" stroke=\"rgba(255,159,10,.35)\"/><text x=\"400\" y=\"32\" font-size=\"14\" font-weight=\"700\" fill=\"#ffcf7a\" text-anchor=\"middle\">一张超速罚单背后的链条</text><rect x=\"18\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#FF9F0A\" stroke-width=\"1.5\"/><text x=\"100\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">发现车辆</text><text x=\"100\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">满街车里框出你</text><line x1=\"188\" y1=\"84\" x2=\"212\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"217\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"299\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">定位车牌</text><text x=\"299\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">框住车牌位置</text><line x1=\"387\" y1=\"84\" x2=\"411\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"416\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#30D158\" stroke-width=\"1.5\"/><text x=\"498\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">识别车牌</text><text x=\"498\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">读出号码</text><line x1=\"586\" y1=\"84\" x2=\"610\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"615\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#ff6b9d\" stroke-width=\"1.5\"/><text x=\"697\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">发送罚单</text><text x=\"697\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">精准找到车主</text><text x=\"400\" y=\"146\" font-size=\"12\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">目标检测负责的是第一步，也是后面几步的地基：是什么，在哪里</text></svg>"
        },
        {
          "t": "p",
          "html": "图：一张罚单背后的链条，目标检测先把目标从画面里框出来，后面的定位与识别才有落点"
        },
        {
          "t": "callout",
          "html": "<b>目标检测一句话</b>：找出画面里的目标，回答两个问题——<b>是什么，在哪里</b>；只回答是什么叫分类，只框位置不认类别也不够，两件要同时交"
        },
        {
          "t": "ul",
          "items": [
            "<b>交通</b>：识别车辆、车牌，超速抓拍的第一步",
            "<b>家庭摄像头</b>：检测是否有陌生人闯入，半夜两点半推送到手机上",
            "<b>工业流水线</b>：检测产品缺陷，比如金属件上的划痕和缺口",
            "<b>FPS 游戏</b>：有些自瞄外挂也会用到类似的目标检测技术，框住人再自动瞄准"
          ]
        }
      ]
    },
    {
      "title": "YOLO 的思路：整张图只看一次",
      "blocks": [
        {
          "t": "p",
          "html": "YOLO 全称为 <b>You Only Look Once</b>，意译为<b>一顾而知全貌</b>。在它之前，目标检测的主流做法是两步走：先从图片里找出可能存在目标的区域，再逐个判断每个区域里是什么；YOLO 换了个思路，把整张图片送进神经网络，<b>一次性预测目标是什么、在哪里</b>"
        },
        {
          "t": "p",
          "html": "<svg viewBox=\"0 0 800 170\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"YOLO 的思路：只看一次\"><defs><marker id=\"ah\" markerWidth=\"8\" markerHeight=\"8\" refX=\"7\" refY=\"4\" orient=\"auto\"><path d=\"M0 0 L8 4 L0 8 z\" fill=\"#FF9F0A\"/></marker></defs><rect x=\"2\" y=\"2\" width=\"796\" height=\"166\" rx=\"14\" fill=\"#141005\" stroke=\"rgba(255,159,10,.35)\"/><text x=\"400\" y=\"32\" font-size=\"14\" font-weight=\"700\" fill=\"#ffcf7a\" text-anchor=\"middle\">YOLO 的思路：只看一次</text><rect x=\"18\" y=\"56\" width=\"232\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#FF9F0A\" stroke-width=\"1.5\"/><text x=\"134\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">整张图片</text><text x=\"134\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">一次送入</text><line x1=\"255\" y1=\"84\" x2=\"279\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"284\" y=\"56\" width=\"232\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"400\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">神经网络</text><text x=\"400\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">一遍算完</text><line x1=\"521\" y1=\"84\" x2=\"545\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"550\" y=\"56\" width=\"232\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#30D158\" stroke-width=\"1.5\"/><text x=\"666\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">是什么 + 在哪里</text><text x=\"666\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">类别与框同时出</text><text x=\"400\" y=\"146\" font-size=\"12\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">不先找候选区域再逐个判断，而是整图进、结果出</text></svg>"
        },
        {
          "t": "p",
          "html": "图：YOLO 的单阶段思路，整张图片进神经网络，类别和位置一次出齐"
        },
        {
          "t": "table",
          "head": [
            "",
            "两阶段做法（YOLO 之前）",
            "YOLO 单阶段"
          ],
          "rows": [
            [
              "<b>流程</b>",
              "先找候选区域，再逐个判断",
              "整图送入，一次预测"
            ],
            [
              "<b>速度</b>",
              "区域越多算得越久，实时吃力",
              "一遍算完，为实时而生"
            ],
            [
              "<b>代表数字</b>",
              "论文表里 Faster R-CNN 一类只有个位数帧率",
              "2015 年初代论文标准版约 45 帧/秒"
            ]
          ]
        },
        {
          "t": "p",
          "html": "2015 年初代 YOLO 论文发布，在论文的测试条件下（Titan X GPU、VOC 2007 数据集），标准版每秒能处理约 <b>45 帧</b>、mAP 63.4，Fast YOLO 甚至到 155 帧/秒；这让大家看到了<b>实时目标检测</b>的潜力"
        },
        {
          "t": "callout",
          "html": "<b>初代的短板</b>：快是快，对密集小目标的识别和位置预测却存在明显短板；初代把图片切成 7×7 网格、每格最多出 2 个框，视频里一群小鸟的演示框出 42 只、漏掉 37 只——格子太粗、小目标太密时就顾不过来"
        }
      ]
    },
    {
      "title": "图片在计算机眼里只是一堆数字",
      "blocks": [
        {
          "t": "p",
          "html": "YOLO 是怎么认出图片里的汽车的？对计算机来说，万物最终的归宿都是 0 和 1。比如一张 <b>640×640</b> 的彩色图片，可以表示成 <b>640×640×3</b> 个数值，这里的 3 代表红、绿、蓝三个颜色通道；YOLO 要做的，就是从这一百多万个数值里找出有用的<b>特征</b>"
        },
        {
          "t": "code",
          "lang": "text",
          "code": "一张 640×640 彩色图 = 640 × 640 × 3 = 1,228,800 个数值\n每个数值是一个像素在一个颜色通道上的亮度（0~255）\n模型的工作：从这堆数字里算出「哪里有车」"
        },
        {
          "t": "cards",
          "items": [
            {
              "name": "像素",
              "en": "Pixel",
              "desc": "图片的最小格子，一张 640×640 的图就是 409,600 个格子，每个格子存红绿蓝三个数"
            },
            {
              "name": "颜色通道",
              "en": "Channel",
              "desc": "红、绿、蓝三张同尺寸的数值表叠在一起，就是彩色图在计算机里的真身"
            },
            {
              "name": "特征",
              "en": "Feature",
              "desc": "从原始数值里提炼出的有用信息：边缘、纹理、车灯、车身轮廓，一层比一层抽象"
            }
          ]
        }
      ]
    },
    {
      "title": "卷积：小窗口滑过图片找特征",
      "blocks": [
        {
          "t": "p",
          "html": "找特征的一个重要工具叫<b>卷积</b>。可以把它想象成一个小窗口在图片上滑动，每到一个位置，窗口就根据里面的数值做一次计算；有的小窗口对<b>边缘</b>更敏感，有的能捕捉<b>纹理</b>，经过多层计算，这些信息被逐步组合起来，模型就能够认出车灯、车身轮廓，最后判断：这是一辆车"
        },
        {
          "t": "p",
          "html": "<svg viewBox=\"0 0 800 170\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"卷积：小窗口滑过整张图\"><defs><marker id=\"ah\" markerWidth=\"8\" markerHeight=\"8\" refX=\"7\" refY=\"4\" orient=\"auto\"><path d=\"M0 0 L8 4 L0 8 z\" fill=\"#FF9F0A\"/></marker></defs><rect x=\"2\" y=\"2\" width=\"796\" height=\"166\" rx=\"14\" fill=\"#141005\" stroke=\"rgba(255,159,10,.35)\"/><text x=\"400\" y=\"32\" font-size=\"14\" font-weight=\"700\" fill=\"#ffcf7a\" text-anchor=\"middle\">卷积：小窗口滑过整张图</text><rect x=\"18\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#FF9F0A\" stroke-width=\"1.5\"/><text x=\"100\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">小窗口</text><text x=\"100\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">3×3 数值</text><line x1=\"188\" y1=\"84\" x2=\"212\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"217\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"299\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">逐位置计算</text><text x=\"299\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">数值 × 权重求和</text><line x1=\"387\" y1=\"84\" x2=\"411\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"416\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#5ac8fa\" stroke-width=\"1.5\"/><text x=\"498\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">特征图</text><text x=\"498\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">边缘 · 纹理</text><line x1=\"586\" y1=\"84\" x2=\"610\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"615\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#30D158\" stroke-width=\"1.5\"/><text x=\"697\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">多层组合</text><text x=\"697\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">车灯 · 轮廓</text><text x=\"400\" y=\"146\" font-size=\"12\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">视频里的演示：窗口 9 个数乘权重矩阵再加偏置，得到 501 写进特征图对应格</text></svg>"
        },
        {
          "t": "p",
          "html": "图：卷积小窗口逐位置计算，算出的数写进特征图；多层叠起来，边缘纹理慢慢组合成部件与轮廓"
        },
        {
          "t": "ul",
          "items": [
            "<b>浅层看细节</b>：视频里展示的 YOLO26n 真实特征图，第 0 层多是边缘与纹理",
            "<b>中层看形状</b>：第 2 层开始出现局部形状",
            "<b>深层看部件</b>：第 6 层已经能看出部件与轮廓的影子"
          ]
        },
        {
          "t": "callout",
          "html": "<b>权重从哪来</b>：这些计算中的权重是模型通过大量数据训练出来的，不是人手写的规则；模型学到的一些特征也很难直接用人类语言解释——特征图摆在眼前，有些格子连作者都要打个问号"
        }
      ]
    },
    {
      "title": "车在哪里：网格、框与置信度",
      "blocks": [
        {
          "t": "p",
          "html": "知道画面里有车还不够，模型还得知道车在哪里。在初代 YOLO 的设计里，图片会被划分成<b>网格</b>，由不同位置负责预测目标；假如图片里有一辆车，模型就要预测车框的<b>中心在哪里、框有多宽多高</b>，以及这个目标有多大概率是一辆车"
        },
        {
          "t": "table",
          "head": [
            "预测项",
            "含义",
            "视频里的例子"
          ],
          "rows": [
            [
              "<b>x、y</b>",
              "框的中心坐标",
              "534、742"
            ],
            [
              "<b>w、h</b>",
              "框的宽和高",
              "400、403"
            ],
            [
              "<b>置信度</b>",
              "这个目标是一辆车的概率",
              "0.86"
            ],
            [
              "<b>类别</b>",
              "它到底是什么",
              "车"
            ]
          ]
        },
        {
          "t": "p",
          "html": "所以一次预测交出的不是一句话，而是一组数：<b>预测 =（x，y，w，h，置信度，类别）</b>；画面上那个黄框，就是这组数画出来的样子"
        }
      ]
    },
    {
      "title": "画错了怎么知道：交并比 IoU",
      "blocks": [
        {
          "t": "p",
          "html": "可模型刚开始预测的时候，画出来的框可能偏得很远，它怎么知道自己画错了？训练阶段，模型可以把自己的<b>预测框</b>和数据集中事先由<b>人标注好的框</b>拿来比较：两个框重合得越多，通常说明位置越准确"
        },
        {
          "t": "code",
          "lang": "text",
          "code": "交并比 IoU = 两个框的重叠面积 ÷ 它们合起来覆盖的总面积\n0 = 完全不重叠，1 = 完全重合\n视频演示：预测框与人工标注框的重合程度是 0.49"
        },
        {
          "t": "callout",
          "html": "<b>交并比（IoU）</b>就是把「框得准不准」变成一个 0 到 1 的数；有了这个数，位置对错才能量化、才能进训练的误差计算，而不是靠人眼说差不多"
        }
      ]
    },
    {
      "title": "训练：算误差、反向传播、调参数",
      "blocks": [
        {
          "t": "p",
          "html": "训练时，模型会根据预测结果和标注答案计算<b>误差</b>，训练的目标就是不断调整参数，让位置和类别的预测更接近正确答案。那几百万个参数该怎么调整？这就要用到深度学习的核心方法——<b>反向传播</b>：它从预测误差出发，算出每个参数对误差的影响，再由优化算法根据这些信息调整参数"
        },
        {
          "t": "p",
          "html": "<svg viewBox=\"0 0 800 170\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"训练一遍又一遍\"><defs><marker id=\"ah\" markerWidth=\"8\" markerHeight=\"8\" refX=\"7\" refY=\"4\" orient=\"auto\"><path d=\"M0 0 L8 4 L0 8 z\" fill=\"#FF9F0A\"/></marker></defs><rect x=\"2\" y=\"2\" width=\"796\" height=\"166\" rx=\"14\" fill=\"#141005\" stroke=\"rgba(255,159,10,.35)\"/><text x=\"400\" y=\"32\" font-size=\"14\" font-weight=\"700\" fill=\"#ffcf7a\" text-anchor=\"middle\">训练一遍又一遍</text><rect x=\"18\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#FF9F0A\" stroke-width=\"1.5\"/><text x=\"100\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">标注数据训练</text><text x=\"100\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">人先框好答案</text><line x1=\"188\" y1=\"84\" x2=\"212\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"217\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#409CFF\" stroke-width=\"1.5\"/><text x=\"299\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">对比答案</text><text x=\"299\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">预测框 vs 标注框</text><line x1=\"387\" y1=\"84\" x2=\"411\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"416\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#ff6b9d\" stroke-width=\"1.5\"/><text x=\"498\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">计算误差</text><text x=\"498\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">差多少算成数</text><line x1=\"586\" y1=\"84\" x2=\"610\" y2=\"84\" stroke=\"#FF9F0A\" stroke-width=\"2\" marker-end=\"url(#ah)\"/><rect x=\"615\" y=\"56\" width=\"165\" height=\"56\" rx=\"10\" fill=\"rgba(255,159,10,.10)\" stroke=\"#30D158\" stroke-width=\"1.5\"/><text x=\"697\" y=\"81\" font-size=\"14\" font-weight=\"700\" fill=\"#EBEBF5\" text-anchor=\"middle\">调整参数</text><text x=\"697\" y=\"100\" font-size=\"11\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">反向传播更新</text><text x=\"400\" y=\"146\" font-size=\"12\" fill=\"rgba(235,235,245,.65)\" text-anchor=\"middle\">循环往复，模型逐渐学会在像素中寻找目标；训练完拿到新图直接预测</text></svg>"
        },
        {
          "t": "p",
          "html": "图：训练循环四步，标注数据训练、对比答案、计算误差、调整参数，一遍又一遍"
        },
        {
          "t": "code",
          "lang": "text",
          "code": "θ新 = θ旧 − η × ∇θL\nθ 是参数，η 是学习率（每步迈多大），L 是损失（误差）\n以 YOLO26n 为例，要调的参数有 2,400,000 多个"
        },
        {
          "t": "p",
          "html": "从 YOLO 到今天的大语言模型，虽然训练的任务不同，但都离不开反向传播。反复用标注数据训练、对比答案、计算误差、调整参数，模型就逐渐学会了在像素中寻找目标；等训练完成，模型拿到新的图片时就可以直接做预测，<b>不需要每次都由人提供正确答案</b>——这一步叫推理，人工标注到此退场"
        }
      ]
    },
    {
      "title": "多模态大模型也能看图，为什么还需要 YOLO",
      "blocks": [
        {
          "t": "p",
          "html": "自从 YOLO 横空出世，十年间已经衍生出了多个分支。现在多模态大模型也能看图，为什么还需要 YOLO？因为工业流水线需要<b>持续处理大量画面</b>，对工厂来说，除了能不能识别，还要综合考虑速度、精度，以及设备和运行成本"
        },
        {
          "t": "table",
          "head": [
            "工厂的账",
            "问的是什么"
          ],
          "rows": [
            [
              "<b>01 速度</b>",
              "跟得上产线节拍吗，画面一张接一张不能堵"
            ],
            [
              "<b>02 精度</b>",
              "漏检、误检都要低，放过一个缺陷或误停一次线都是钱"
            ],
            [
              "<b>03 设备成本</b>",
              "用什么硬件来跑，要不要上昂贵的服务器"
            ],
            [
              "<b>04 运行成本</b>",
              "全天不停的开销，电费和维护按年算"
            ]
          ]
        },
        {
          "t": "p",
          "html": "能不能识别只是第一步。针对固定任务训练的<b>轻量化 YOLO 模型</b>可以部署在本地<b>边缘设备</b>上，在满足任务精度要求的前提下，争取更低的延迟和部署成本——不联网、不排队、不用为每张图付大模型的推理费"
        }
      ]
    },
    {
      "title": "YOLO26 与 YOLO26n：一个具体例子",
      "blocks": [
        {
          "t": "p",
          "html": "比如 Ultralytics 团队在 2026 年发布了 <b>YOLO26</b>，提供不同大小的版本，可以根据设备性能和检测需求选择；其中较小的 <b>YOLO26n</b> 检测模型约有 <b>240 万个参数</b>，在官网的特定测试条件下，处理一张图片的推理时间大约是 <b>1.7 毫秒</b>"
        },
        {
          "t": "table",
          "head": [
            "项目",
            "YOLO26 / YOLO26n"
          ],
          "rows": [
            [
              "<b>版本梯队</b>",
              "不同大小多个版本，按设备性能和检测需求选，n 是最小的那个（nano）"
            ],
            [
              "<b>参数量</b>",
              "YOLO26n 约 240 万个参数"
            ],
            [
              "<b>推理时间</b>",
              "官网特定测试条件下约 1.7 毫秒一张图"
            ],
            [
              "<b>任务家族</b>",
              "不只检测：还能分割物体、识别人体姿态、估计画面深度"
            ]
          ]
        },
        {
          "t": "callout",
          "html": "<b>读数字要带条件</b>：1.7 毫秒是官网特定测试条件下的数，换设备、换图片尺寸、换精度设置都会变；拿它当量级参考可以，当承诺不行"
        }
      ]
    },
    {
      "title": "买的不只是模型：工业落地的真实账",
      "blocks": [
        {
          "t": "p",
          "html": "不过工业场景中买的通常不只是模型。<b>打光、镜头选择、拍摄频率、缺陷处理逻辑</b>，都会影响最终效果；模型只是整条产线里的一环，灯打不好、镜头选错，模型再强也看不清"
        },
        {
          "t": "ul",
          "items": [
            "<b>传统 YOLO 是闭集的</b>：通常只能识别训练时定义过的类别，你用划痕和缺口训练它，它就只认识划痕和缺口，训练时定义的类别就这两个",
            "<b>认新目标要重来一轮</b>：想让它识别新的目标，往往需要重新收集样本、标注、训练，再拿到现场验证",
            "<b>新方法在补这个洞</b>：现在也有开放词汇检测、异常检测等新方法，尝试让模型应对更多未知目标"
          ]
        },
        {
          "t": "cards",
          "items": [
            {
              "name": "开放词汇检测",
              "en": "Open-Vocabulary Detection",
              "desc": "不用为每个新类别重新标注训练，用文字描述就能让模型去找没见过的目标"
            },
            {
              "name": "异常检测",
              "en": "Anomaly Detection",
              "desc": "先学会正常长什么样，凡是偏离正常的都报异常，适合缺陷种类说不全的场景"
            }
          ]
        },
        {
          "t": "callout",
          "html": "<b>找到一次和长期可靠是两码事</b>：对工业生产来说，在演示里找到一次缺陷，和在产线上长期可靠地工作——视频里标的是 7,831 小时、全年不停线——完全是两个难度"
        }
      ]
    },
    {
      "title": "回到开头：罚单与下期预告",
      "blocks": [
        {
          "t": "p",
          "html": "所以回到开头的问题：你的超速行为很可能就是被 YOLO 找到的，再搭配上其他技术，就能够精准地为你发送罚单了。作者的下期预告是从准备图片、标注目标开始，带大家手把手训练一个自己的 YOLO 模型，让它试着认出我们指定的东西，画面里框住的「我的车 0.97」就是预告的例子"
        },
        {
          "t": "p",
          "html": "来源：本文整理自抖音「法猫learning」《YOLO，You Only Look Once，一顾而知全貌》（2026-11-16 发布，时长 5 分 32 秒）；原视频：<a href=\"https://www.douyin.com/video/7708455861739343131\">douyin.com/video/7708455861739343131</a>"
        }
      ]
    }
  ]
};
