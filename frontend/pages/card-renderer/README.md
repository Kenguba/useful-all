# 数据驱动单词卡 HTML 渲染器

同一套模板、主题、动画配方和渲染代码，只换卡片 JSON 与主图，就能渲染不同的词。

## 直接预览

线上入口为 https://card.jpedu.asia/ 。页面可以直接切换 `wind down` 与 `duck`，也可以暂停或重播动画。

## 源码预览

在当前目录启动本地服务器后打开 `index.html`：

```bash
python3 -m http.server 8000
```

然后访问 `http://localhost:8000/`。源码版会读取 `data/` 下的 JSON 和 `assets/` 下的主图。

## 目录

```text
data/cards/          卡片规范数据
data/templates/      9:16 模板与文案预算
data/themes/         主题颜色与字体
data/animations/     动画时间轴配方
assets/media/        干净 4:3 主图
schemas/             卡片 JSON Schema
src/renderer.js      校验、渲染、动画采样与播放
src/app.js           预览页数据加载与切换
src/styles.css       卡片样式
tools/               单文件预览构建工具
tests/               渲染器测试
```

## 新增一个词

1. 在 `data/cards/` 新增一份 JSON
2. 在 `assets/media/<词>/` 放一张干净 4:3 主图
3. 在卡片 JSON 里选择已有模板、主题和动画配方
4. 运行测试，再构建单文件预览

```bash
node tests/renderer.test.js
python3 tools/build-standalone.py
```

新增词不需要改渲染器代码。来源、作者、集数和链接只放在 `provenance`，渲染器不会把它们显示到卡面。

公开部署数据不包含来源、作者、集数和链接等内部溯源字段。
