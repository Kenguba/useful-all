# diff_差异化风格（本仓差异）

所属：Kenguba/useful-all

本文件是本仓规范/统一风格style 目录里的「diff_差异化风格.md」：只记本仓与通用规范不同的取值、偏差收编清单与具名特殊登记。通用规矩以同目录 README.md 为准，本文件不复述。

## 现行值登记

| 令牌 | 本仓登记值 | 备注 |
|---|---|---|
| 风格包载体 | CSS 自定义属性 + `data-tidx="0..11"`（`THEMES12`）+ `data-theme` / `data-mode`，跨站由 Cookie `A` 与 `SiteCommon` 同步 | `media-notes/motion` 等 jpedu.asia 网页端策略模式实现载体 |
| `clBg`（浅色） | 随 `THEMES12` 各主题 `--th-page-bg`（默认 11 号 `#F3F8FA`）；无主题兜底 `#F3F1EC` | 按通用规范浅色底各项目登记 |
| `clBg` / `clTx`（柔化深色 `data-theme="dark"`） | 底 `#111318` / 卡面 `#1C1C1E` / 次面 `#2C2C2E` / 三面 `#3A3A3C`；主字 `#EBEBF5`、次字 `#8D8D93` | 柔化深色档（Cookie `A` 第 2 位 `0`），避免纯黑纯白刺眼 |
| `clBg` / `clTx`（纯黑档 `data-mode="black"`） | `#000000` / `#1C1C1E` / `#2C2C2E` / `#3A3A3C` / `#FFFFFF` / `#38383A` | OLED 纯黑档（Cookie `A` 第 2 位 `2`），与通用深色表一致 |
| `clCard2`（浅色 `--surface-2`） | `rgba(15, 23, 42, .045)`（悬停 `--surface-3` `rgba(15, 23, 42, .08)`） | 复制行、分段槽底、未选小类芯片、次按钮无边框分层底色 |
| `clPriSoft`（`--accent-soft`） | 浅色取主题 `--th-tag-bg`；深色取 `color-mix(in srgb, var(--accent) 18%, var(--surface))` | 选中芯片、暂停胶囊按钮、选中态柔和实底 |
| `ht` 顶栏与筛选条紧凑高 | `motion` 桌面顶栏 `56px` / 手机 `48px`，工具区维持紧凑行高 | 守住「顶部占高不动、主体尽快露头」已定版红线 |
| `JmailStylePack` 底部提示条外边距（Android） | `mg8 = 8.dp` / `mg16 = 16.dp`；语义别名 `mgSnackTop = mg16`（16dp）、`mgSnackBottom = mg8`（8dp）、`mgSnackH = mg16`（16dp） | 遵循通用规范 `1px = 1dp` 换算（非物理像素），`JmailSnackbarHost` 单点引用，不写死数值 |

## 偏差与收编清单

- `htTag` 本仓取值：字体 8px、内边距上下 2px 左右 2px（通用 README 登记为 10px/4px/4px，本仓差异以此为准）。

- `frontend/pages/media-notes/motion/assets/{site,theme,found}.css`（2026-12-11 收编完成）：
  - 去除三层硬灰边框（`1px solid var(--line-strong)`），统一为「白面 + `0.5px` 发丝线 + `sh1` 柔影、内层无边框面色阶梯」；
  - 圆角收口至 `--rd-sm (6)` / `--rd-md (10)` / `--rd-lg (16)` / `--rd-pill (999)`，阴影收口至 `--sh-1` / `--sh-2` / `--sh-ctl`，动效收口至 `--du-f (150ms)` / `--du-n (300ms)` / `--ez` / `--ez-s`；
  - 清除 23 处半像素字号，删除 5 组零引用/被覆盖死样式（`--th-refresh` 12 处、旧两态图标规则、8 处重复滚动条声明、旧芯片选中态、重复纯黑底规则）。

## 具名特殊登记

| 具名特殊 | 适用页面 | 理由与约束 |
|---|---|---|
| `motion-light-wash`（浅色顶部主题弥散） | `media-notes/motion`（`index.html`、`found.html`） | 仅浅色态于 `body` 与 `.hero` / `.f-hero` 叠加极淡双色径向弥散（引用主题 `--orb-color-1/2`），深色与纯黑档一律关闭（`background-image: none`） |
| `motion-holo-primary`（11 号全息主钮） | `media-notes/motion`（`:root[data-holo="true"] .btn-main`） | 对应 `THEMES12` 第 11 号全息主题的唯一主操作按钮装饰，不修改基础令牌 |
