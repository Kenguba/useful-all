# 删除归档：frontend/pages/ai-shop

本文件是源目录 `frontend/pages/ai-shop` 的删除归档：该目录下源文件被移除的代码集中存放在此，不直接删除。归档不参与运行、不计入生产代码量；恢复时按每条的原位置锚点原位放回。
「删除字节」口径：所存原文自身字节数（UTF-8，不含行尾换行）。

## index.html

### [D1] 重复的 ai.boot.js 脚本标签 ×2

- 原位置锚点：frontend/pages/ai-shop/index.html 第 166–167 行（[data-mod] 根 `</div>` 之后、standalone shell adapter `<script>` 之前；2026-12-06 瘦身基线）
- 删除原因：与 `<head>` 第 12 行的 ai.boot.js 脚本标签逐字重复，共多出两份。ai.boot.js 是纯幂等偏好应用（读 localStorage／Cookie A 后给 `<html>` 写 data 属性与 CSS 变量、设 meta theme-color），head 一份已在首绘前执行，尾部两份重复执行不改变任何状态；hub 模式下模块管线另行 fetch+eval boot.js，亦不经这两行。属 ai 站进站成本瘦身（2026-12-06）一并清理
- 删除字节：164 B（82 B × 2 行）
- 原文：

```html
<script src="https://jpedu.asia/frontend/shared/ai.boot.js?v=20261206m2"></script>
<script src="https://jpedu.asia/frontend/shared/ai.boot.js?v=20261206m2"></script>
```

## 文档搬家

### [D2] Protocol Buffers 选用说明.md 移出至仓根 文档/

- 原位置锚点：frontend/pages/ai-shop/docs/Protocol Buffers 选用说明.md（全文，4,078 B）
- 删除原因：文档归位——移至仓根目录 `文档/` 下统一存放，ai-shop/docs 不再留此文档；属纯搬家、非内容废弃，原文不在此重复存放
- 现位置：文档/Protocol Buffers 选用说明.md（完整副本，另加前置「说明」一节，其余八节逐字一致）
