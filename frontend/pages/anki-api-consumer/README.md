# AnkiDroid API 消费端

调用 AnkiDroid API 的消费端（客户端），自己不提供 API、不开服务器。

- `index.html` — 网页版（浏览器里用本地存储模拟数据，连不到手机 Anki 真数据）
- `anki-web-adapter.js` — 网页版适配层源码（已内嵌进 index.html）
- `android/` — 安卓应用源码：原生 Java 外壳 + WebView，HTML 按钮经桥接调 AnkiDroid API
- `anki-api-consumer-v8.0.apk` — 最新一个 APK；放新版时同批删除上一个，只留一个
