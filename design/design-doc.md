# GTA6 雷奥尼达伴游（Leonida Companion）空间设计文档

## 1. 产品定位与使用场景

专为 **PICO Space Pro（PICO OS 6 / Shared Space）** 玩家打造的《GTA 6》纯离线伴游攻略应用。
玩家在空间中串流大屏游玩《GTA 6》时，可将本应用作为**伴游悬浮副屏**贴放在游戏大屏一侧：

- **进度门控与防剧透**：根据当前主线章节与章内阶段实时过滤内容，默认锁定未推进到的后续章节，绝不提前剧透。
- **防漏守护（Missables Guard）**：针对《GTA 6》**无任务重玩 / 无章节选择**的核心痛点，在跨章前主动置顶限时防漏武器、现金继承提醒、限时陌生人支线与**黄金 10 槽手动存档法**检查器。
- **哪里有好玩的（Fun Finder）**：按当前已解锁区域与心情分类（水上冲浪、竞速特技、运动格斗、夜生活彩蛋、野外狩猎与冥想）快速推荐当下可玩的趣味活动与最佳前往时段。
- **双空间窗口实时联动**：主窗为紧凑侧边栏（`560x820 dp`），需要对照地形时可一键在右侧拆出独立可拖放的**「雷奥尼达矢量互动地图」第二空间窗口（`920x740 dp`）**，缩放/平移/点选坐标，与主窗共享实时进度与勾选状态。

## 2. 空间容器与窗口配置

| 窗口 | 容器类型 | 默认尺寸 | 约束范围 | 背景材质 | 空间关系 |
| --- | --- | --- | --- | --- | --- |
| `Gta6SidekickWindow` | `DefaultWindowContainer` (Planar) | `560x820 dp` | `440x620` ~ `840x1060 dp` | `materialbackground=1` (原生玻璃) | 主窗，贴放于游戏串流大屏旁，配底部 `Augment` 状态条 |
| `LeonidaMapWindow` | `WindowContainer` (Planar) | `920x740 dp` | `680x540` ~ `1480x1100 dp` | `materialbackground=1` (原生玻璃) | `Placement.right(main, offset = 24.dp)`，可独立移动/缩放/关闭 |

## 3. 视觉方向（PICO OS 6 原生亮色空间毛玻璃 · 克制落日高光）

严格对齐 PICO OS 6 `PicoTheme` 原生亮色毛玻璃规范（`labelPrimary=#000000`、`labelSecondary=#000000CC`、`fillPrimary=#282828`），彻底避免深底黑字与低对比问题：

- 侧边栏卡片：`sidekickCard`（35% 柔和白磨砂） / `sidekickCardExpanded`（65% 提亮珍珠白）+ 12% 细灰描边；导航挂载至原生外挂 `TabBar`。
- 地图浮层 HUD：`mapHudGlass`（94% 亮色珍珠磨砂玻璃 `#F4F7FC` + 15% 细描边），保证顶栏区域芯片、图层抽屉、缩放按钮与点位详情卡在日/夜真实地图底图上均有极高清晰度。
- 品牌宝石高光色（Display-P3，针对亮色玻璃优化可读性）：
  - `sunsetRose` (`#DF3B60`)：主按钮、选中指示与地图高亮针
  - `amberInk` (`#AD5F00`) / `amberAccent` (`#E5941F`)：跨章防漏提示与 3.5dp 左侧细条
  - `coastalTeal` (`#0D8F78`)：完成勾选与进度线
- 离线高清真实地图：`assets/maps/leonida_night.jpg` 与 `assets/maps/leonida_day.jpg`（`2840×3530` 无文字无边框双底图热切）。

## 4. 启动图标分层与 Display P3 规范记录

采用三层视差空间图标（4× 超采样 4096→1024，统一内嵌官方 Display P3 ICC，已通过 `validate_icon.py` 校验）：

- **参考对标**：背景对标 `R01` 深邃暗夜低彩度基盘（`θ = 155°`，`C < 0.03`）；中景折页地图对标 `R16 / F1` 磨砂透光玻璃与 `R15 / P2` 折面明暗层次；前景悬浮定位针对标 `R02 / R08 / A1` 高饱和平面亚克力与 `R14 / C2` 下沿微透叠色。
- **三层视差设计依据（由后到前）**：
  1. [icon_bg.png](assets/app-icon/icon_bg.png) — `Application launcher icon — background, layer 0 (backmost)`：深暗夜斜向渐变圆盘（`P3 rgb(23,25,33)` → `rgb(40,43,56)`），`d <= 511` 完全不透明、`511 < d < 513` 覆盖率抗锯齿边缘。
  2. [icon_fg2.png](assets/app-icon/icon_fg2.png) — `Application launcher icon — foreground, layer 1`：完整三折磨砂青碧玻璃雷奥尼达地图（建筑斜切区块、折痕高光、落日金圆角探索路线与完整航点环，悬浮针偏移时底层零缺口）。
  3. [icon_fg3.png](assets/app-icon/icon_fg3.png) — `Application launcher icon — foreground, layer 2 (frontmost)`：独立前平面悬浮的罪恶城珊瑚粉→落日琥珀金亚克力定位针（切线连续圆角针尖 `R=25px` + 真实透明圆孔镂空，在头显注视悬停时相对下方地图产生真 3D 视差）。
- **合成展示预览（非上传层）**：[icon_preview.png](assets/app-icon/icon_preview.png)
- **工程集成**：通过 `pico-cli project icon create` 生成三层独立 SDF（`icon_3d_sdf_0/1/2.png`）、`drawables_3d.xml`（前景至背景 `2 → 1 → 0` 倒序配对）与 `mipmap-xxxhdpi/ic_spatial_launcher.png`。
