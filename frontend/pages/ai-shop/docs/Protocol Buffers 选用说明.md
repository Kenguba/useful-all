# Protocol Buffers 选用说明：board.json 为什么不用 Protocol Buffers

## 一、缘起与例子

- 对象：ai 站的看板数据文件 `data/board.json`
- 数据特点：结构长期稳定、字符串占比高（标题、店名、链接为主）、经 Cloudflare 以 gzip / Brotli 压缩下发、前端每次进站都要拉取
- 曾评估：把 board.json 的传输格式由 JSON 改为 Protocol Buffers
- 结论：实测后决定不用，board.json 保持 JSON；本文档记录测试方法、实测数据与理由，并给出 Protocol Buffers 的适用与不适用场景备查

## 二、Protocol Buffers 是什么

- 一份 `.proto` 配置表由前端与后端共用，字段在表里登记名字、类型与编号
- 传输时只发字段编号与值，不发字段名字符串；服务端按表编码，前端按表解码
- 前端 decode 出来的对象与 JSON.parse 的结果一致，原 key 名不变，后面的渲染代码不用改
- 三条铁规矩：
  - 字段编号永不改、永不复用
  - 加新字段只用新编号往后加，不要的字段把编号封存
  - 改表后两边都要按新表重新生成代码

## 三、测试方法

- 取同一份现行 board.json 为样本（原始 301,395 B）
- 本地编码出三种格式：
  - JSON 原样
  - Protocol Buffers，价格字段用 double 型
  - Protocol Buffers，价格字段用放大整数 varint 型（价格乘 1000 取整存整数）
- 三种格式各再以 gzip-9 与 Brotli-11 压缩，量下发字节
- 线上另以 identity、gzip、br 三种 Accept-Encoding 实测同一文件（原始 300,259 B，与本地样本为不同轮次生成，略有差异）

## 四、实测数据

本地测试（同一样本，单位 B）：

- JSON
  - 原始：301,395
  - gzip：56,939
  - Brotli：44,542
- Protocol Buffers（double 版）
  - 原始：255,340
  - gzip：63,415
  - Brotli：52,432
- Protocol Buffers（varint 版）
  - 原始：191,554
  - gzip：62,367
  - Brotli：53,028

线上实测（同一文件，原始 300,259 B，单位 B）：

- gzip：59,235
- Brotli：55,799
- 说明：Cloudflare 边缘的 Brotli 档位低于本地 Brotli-11（偏速度），故线上 Brotli 值高于本地值属正常

## 五、为什么不用

- Protocol Buffers 省的与压缩器省的是同一份冗余：重复出现的字段名
  - 它只在完全不压缩时赢：原始列 191,554 对 301,395，小约 36%
  - 一旦叠加 gzip 或 Brotli 就全线翻盘：冗余先被它拿掉，压缩器无从下手；而 JSON 把冗余留给压缩器，反而压得更小
- 本例数据字符串占比高：标题、店名、链接在两种格式里都是原样字节传输，Protocol Buffers 的优势区（字段名与数值编码）占比太小，发挥不出来
- 价格字段还要专门避开 double、改放大整数 varint 才不至于更大，属于额外的 schema 讲究
- 另计引入成本：前端要多一份解码器、仓库要维护 `.proto` 表、管线要多一步编码；收益为负时不值得引入

## 六、适用场景

- 服务之间的内部调用（如 gRPC），且链路不做内容压缩，或压缩收益已另行算过
- 数值型数据占比高、单批数据量大、调用频繁
- 多个团队共用一份严格的结构契约，需要防止字段漂移
- 二进制流式管道、大规模结构化数据落盘

## 七、不适用场景

- 经 CDN 或浏览器下发、且已启用 gzip / Brotli 的网页数据（本例即是）
- 字符串占比高的数据
- 需要人直接打开阅读、排障的数据
- 给第三方或开放接口的数据
- 小文件：解码器本身体积可能超过省下的字节
- 结构还在频繁变动的阶段

## 八、本例最终做法

- board.json 保持 JSON 格式，不改传输协议
- 优化走压缩一侧：2026-12-07 已在 Cloudflare 建 Compression Rule「Prefer Brotli over Gzip」并全域生效
- 效果：board.json 线上下发由 gzip 的 59,235 B 降至 Brotli 的 55,799 B（同一文件实测）
- 管线每一轮生成时，board.json 原件在服务端留一份备份，可回溯每一轮的数据
