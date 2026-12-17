# 分析报告卡模板

ken 2026-11-24 定：测试复测、审查结论、数据分析这类汇报，一律用表格 + 图文卡片呈现；模板与生成都放在本目录（对话外），调用时只给一小份数据，不在对话里整段写 HTML，省 token。

- 生成器：render.py，吃一份小 JSON（title / meta / verdict_class / verdict_text / rows / foot），套 template.html 输出成品 HTML；行状态只写 pass / fail / skip，图标由脚本配
- 用法：python3 render.py spec.json out.html，再用 widget.create_html_file_widget 发 out.html
- 模板文件：template.html，占位符见文件头注释；手动套时才需要读它
- 状态图标（行内 SVG，16px，勿用 emoji）：
  - 过：`<svg width="16" height="16" viewBox="0 0 16 16"><circle cx="8" cy="8" r="7" fill="#2da44e"/><path d="M5 8.2 7.2 10.4 11 6" stroke="#fff" stroke-width="1.8" fill="none" stroke-linecap="round"/></svg>`
  - 挂：`<svg width="16" height="16" viewBox="0 0 16 16"><circle cx="8" cy="8" r="7" fill="#cf222e"/><path d="M5.5 5.5 10.5 10.5M10.5 5.5 5.5 10.5" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg>`
  - 跳过/受阻：`<svg width="16" height="16" viewBox="0 0 16 16"><circle cx="8" cy="8" r="7" fill="#bf8700"/><path d="M5 8h6" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg>`
  - 注意（结论条 warn 时）：`<svg width="16" height="16" viewBox="0 0 16 16"><path d="M8 2 15 13.5H1Z" fill="#bf8700"/><path d="M8 6v3.4" stroke="#fff" stroke-width="1.7" stroke-linecap="round"/><circle cx="8" cy="11.4" r="1" fill="#fff"/></svg>`
- 表格列固定四列：模块 | 结果 | 过/挂 | 备注；数字列加 class="n"
- 表格必须套 .tw 滚动层（overflow-x:auto、隐藏滚动条、min-width:540px），手机上可左右滑看全列，不许被卡片宽度截断（2026-11-24 ken 指出首版不能横滑后补）
- 结论条三档：ok（不用动/全过）/ warn（有挂项但不挡事）/ bad（要处理）
