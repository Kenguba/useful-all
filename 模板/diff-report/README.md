# 通用 Diff 对比模板

ken 2026-12-04 定：一切变动对比一律做成 git 式 diff，一眼看出改在哪；模板做成通用的，不止笔记陈述句 — 代码、配置、清单、名单、表格文本、任意文件前后对比都套它。

位置：~/workspace/templates/diff-report/
- template.html — 卡面（代码块式：等宽字体、双列行号、行号栏宽按最大行号位数动态生成、删红增绿、行内变动字符强高亮、未变长段折叠）
- render.py — 生成器，两种用法：
  1. spec 模式：python3 render.py spec.json out.html
     spec = {title, meta, summary, foot, split?, entries:[{label, before, after, split?}]}
  2. 文件模式：python3 render.py --before 旧文件 --after 新文件 --out out.html [--title 标题] [--label 名字] [--split lines|br|auto]
- split：lines 只按换行切行（代码/配置/普通文本）；br 按 <br>+换行切行（HTML 长文本）；auto 有 <br> 就按 br（spec 默认 auto，文件模式默认 lines）
- 成品用 widget.create_html_file_widget 发出
- spec-*.json / out-*.html 是已用过的例子（欧路笔记样本 10 条、树形样本 3 条）
