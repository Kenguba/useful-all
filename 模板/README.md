# 模板

Muse 给 ken 汇报时用的三个图文卡模板，三仓 (jpcard / draft / useful-budget) 各存一份、内容保持一致。

- analysis-report/ — 分析报告卡：测试复测、审查结论、数据分析类汇报用，表格 + 结论条
- increment-report/ — 增量报账卡：代码/文件/用量增减报账用，含目录树排版 (CSS 实线树线、说明小字、数值右对齐)
- diff-report/ — 通用 diff 对比卡：一切变动对比用，git 式 diff (红删绿增、行内变动强高亮、行号栏动态宽)，条目与文件两种模式

源头在 Muse 本地 workspace/templates/，本目录是同步副本；改模板先改源头，再同步三仓。
每个子目录的 README.md 是该模板的用法说明，render.py 是生成器。
