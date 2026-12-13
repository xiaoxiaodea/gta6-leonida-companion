<p align="center">
  <img src="design/assets/app-icon/icon_preview.png" width="160" alt="GTA6 Leonida Companion Icon" />
</p>

# GTA6 雷奥尼达伴游（GTA6 Leonida Companion）

面向 **PICO Space Pro（PICO OS 6 / Spatial SDK 6.3.4）** 的《GTA 6》纯离线空间伴游攻略应用。专为 **Shared Space 多任务场景**设计：在头显里串流大屏玩游戏时，将本应用贴放在屏幕一侧，按当前主线进度防剧透筛选当下可做事项、限时防漏提醒、好玩去处推荐，并可一键拆出全出血**高清无文字官方雷奥尼达互动地图（日间 / 夜间双底图）**第二空间窗口。

## 开箱即用（直接安装 APK）

仓库内已附带真机验证通过的可安装 APK，无需搭建编译环境即可体验：

- **仓库内直接获取**：[`releases/gta6-leonida-companion-v1.0.0.apk`](releases/gta6-leonida-companion-v1.0.0.apk)（SHA-256 见 [`releases/SHA256SUMS.txt`](releases/SHA256SUMS.txt)）
- **GitHub Releases 下载**：前往本仓库 **Releases → `v1.0.0`**

### 安装到 PICO Space Pro（USB 调试 / 开发者模式）

```bash
adb install -r releases/gta6-leonida-companion-v1.0.0.apk
adb shell am start -n com.psp.gta6companion/.platform.LaunchActivity
```

或在头显内直接通过文件管理器点击 APK 安装。

## 核心特性

1. **双空间窗口协同（Shared Space 与串流大屏并排共存）**
   - **主伴游侧边栏（`Gta6SidekickWindow`，默认 `560×820 dp`）**：采用 PICO OS 6 原生亮色空间毛玻璃与外挂 `TabBar` 导航，顶部单行进度胶囊可随时展开切换主线章节与阶段。
   - **独立互动地图窗（`LeonidaMapWindow`，默认 `960×780 dp`）**：一键弹出于主窗右侧，可自由拖放、缩放与收起，与主窗通过共享 `StateFlow` 毫秒级同步进度筛选、点位聚焦与打卡状态。
2. **高清无文字真实雷奥尼达互动地图（纯离线日/夜双模式）**
   - 离线内置 `2840 × 3530` 纯净无标注官方地形底图（`leonida_night.jpg` 与 `leonida_day.jpg`），支持一键热切、双指/按钮 `0.95x–4.2x` 缩放、拖拽平移、六大区域一键聚焦与按分类图层过滤。
   - 全部 6 大区域中心与 51 处点位均已按真实地形像素级校准（含 VCIA 机场、罪恶海滩、Gellhorn 赛道、草地河流、Key Lento、Maroon Key、Mile Zero 航空站等）。
3. **进度门控、防剧透锁与防漏守护**
   - 完整覆盖序幕 → 第一章至第五章 → 通关自由漫游，支持「前期 / 中段 / 跨章前」三段细分进度。
   - 默认开启**防剧透锁**，自动隐藏未到达的后期章节内容；针对《GTA 6》无主线重玩与章节选择机制，置顶跨章高危防漏项（Donnie 左轮、第一章现金储蓄继承、Yago 限时竞速、第五章 *Protective Custody* 不可逆节点），并内置**黄金 10 槽手动存档法**检查清单。
4. **「哪里好玩」即时玩法推荐**
   - 按心情与玩法（水上冲浪与潜水、竞速与特技、运动与格斗、夜生活与都市、野外狩猎与冥想、抢劫与帮派清剿）筛选当前已解锁的高乐趣地点，标明推荐时段、角色、具体地标与关联奖杯。
5. **PICO OS 6 三层 Display P3 空间视差图标**
   - 4× 超采样 Display P3 三层图标（深邃暗夜基盘 + 完整三折磨砂青碧玻璃地图 + 独立悬浮珊瑚粉亚克力定位针），已配齐三层独立 SDF 资源。

## 从源码编译与单元测试

要求：JDK 17+、Android SDK（API 35）、已配置 PICO Spatial SDK 6.3.4 Maven 仓库属性（`pico.sdk.maven.url`）与本机 `local.properties`。

```bash
# 编译 Debug APK
./gradlew assembleDebug

# 运行纯 Kotlin 进度引擎与状态持久化单元测试（11 项用例）
./gradlew testDebugUnitTest
```

## 目录结构

```text
.
├── releases/                                   # 真机验证通过的可安装 APK 与校验和
├── design/
│   ├── design-doc.md                           # 空间容器、亮色毛玻璃配色与图标设计记录
│   └── assets/app-icon/                        # 三层 Display P3 启动图标原件与预览
├── app/src/main/
│   ├── assets/maps/                            # 离线 2840x3530 无文字日/夜雷奥尼达地图
│   ├── java/com/psp/gta6companion/
│   │   ├── Main.kt                             # 双 WindowContainer 与空间窗口导航
│   │   ├── model/GuideModels.kt                # 章节、阶段、区域、玩法与存档槽模型
│   │   ├── data/OfflineLeonidaGuideDataSource.kt # 离线雷奥尼达结构化攻略数据集
│   │   ├── engine/GuideFilterEngine.kt         # 进度门控、防漏预警与好玩推荐引擎
│   │   ├── state/CompanionStore.kt             # 双窗共享 StateFlow 状态与本地持久化
│   │   └── ui/                                 # AppColors / SidekickScreen / LeonidaMapScreen
│   └── res/                                    # 三层空间图标、独立 SDF 与 TabBar 矢量图标
└── app/src/test/java/com/psp/gta6companion/    # 引擎与持久化 JUnit 单元测试
```
