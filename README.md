<p align="center">
  <img src="docs/images/01-hero-overview.png" width="100%" alt="GTA6 雷奥尼达伴游 · PICO Space Pro 双窗实机主视觉" />
</p>

# GTA6 雷奥尼达伴游（GTA6 Leonida Companion）

面向 **PICO Space Pro（PICO OS 6 / Spatial SDK 6.3.4）** 的《GTA 6》纯离线空间伴游攻略应用。专为 **Shared Space 多任务场景**设计：在头显里串流大屏玩游戏时，将本应用贴放在屏幕一侧，按当前主线进度防剧透筛选当下可做事项、限时防漏提醒、好玩去处推荐，并可一键拆出全出血**高清无文字官方雷奥尼达互动地图（日间 / 夜间双底图）**第二空间窗口。

---

## 开箱即用（直接安装 APK）

仓库内与 GitHub Releases 均已附带真机验证通过的可安装 APK，无需搭建编译环境即可体验：

- **GitHub Releases 一键下载**：[`v1.0.0 Release`](https://github.com/xiaoxiaodea/gta6-leonida-companion/releases/tag/v1.0.0)
- **仓库内直接获取**：[`releases/gta6-leonida-companion-v1.0.0.apk`](releases/gta6-leonida-companion-v1.0.0.apk)（SHA-256 见 [`releases/SHA256SUMS.txt`](releases/SHA256SUMS.txt)）

```bash
adb install -r releases/gta6-leonida-companion-v1.0.0.apk
adb shell am start -n com.psp.gta6companion/.platform.LaunchActivity
```

也可以直接将 APK 传至头显，在文件管理器中点击安装。

---

## 产品界面与核心特性

### 1. 按当前主线进度防剧透筛选 & 「哪里好玩」即时探索

![进度门控、哪里好玩与黄金 10 槽存档防漏](docs/images/02-progress-and-fun.png)

- **原生亮色空间毛玻璃 + 外挂 `TabBar`**：将四大模块（现在能做 / 哪里好玩 / 收集防漏 / 区域导览）置于 PICO OS 6 原生辅助工具 `TabBar`，主窗体留给高可读卡片与清爽留白，贴放串流大屏旁长时间扫读零疲劳。
- **精细进度门控与防剧透锁**：完整覆盖序幕 → 第一章至第五章（前期 / 中段 / 跨章前）→ 通关自由漫游；默认开启防剧透锁，自动隐藏未抵达的后期章节与地区。
- **「哪里好玩」心情推荐**：按 6 大玩法（水上冲浪与潜水、竞速与特技、运动与格斗、夜生活与都市、野外狩猎与冥想、抢劫与帮派清剿）快速筛选当前已解锁的高乐趣地点，标明最佳时段、角色与耗时。
- **防漏守护与黄金 10 槽存档法**：针对《GTA 6》无主线重玩与章节选择痛点，跨章前自动置顶高危防漏项（Donnie 左轮、第一章现金储蓄继承、Yago 限时竞速、第五章 *Protective Custody* 不可逆节点），并内置 10 槽手动留档检查清单。

### 2. 独立高清无文字雷奥尼达真实地图（日间 / 夜间双底图热切）

![双空间窗口与日间/夜间真实雷奥尼达互动地图](docs/images/03-leonida-dual-map.png)

- **双空间窗口毫秒级联动**：主窗点击「雷奥尼达地图」或任意条目内的「在地图定位」，即可在右侧弹出独立可拖放的 `960×780 dp` 地图窗口并自动缩放聚焦该点位；任一窗口切换章节或勾选完成，另一窗口即时同步。
- **纯净无文字 `2840 × 3530` 官方地形双底图**：完全离线内置夜间霓虹版（`leonida_night.jpg`，暗环境串流首选）与日间海岸版（`leonida_day.jpg`），一键切换，支持 `0.95x–4.2x` 双指/按钮缩放、6 大区域快捷跳转与 5 类图层独立开关。
- **像素级真实坐标校准**：全州 6 大区域中心与 51 处点位（VCIA 机场、罪恶海滩、Gellhorn 赛道、草地河流、Key Lento、Maroon Key、Mile Zero 航空站等）均按真实地形逐一校准，悬浮亮色珍珠毛玻璃 HUD 与点位详情卡清晰零遮挡。

### 3. PICO OS 6 原生三层 Display P3 空间视差图标

![三层 Display P3 空间视差启动图标工艺展示](docs/images/04-spatial-icon-craft.png)

- 严格遵循 PICO OS 6 空间启动图标规范，4× 超采样（`4096 → 1024`）输出统一内嵌 Display P3 ICC 的三层原件（暗夜基盘 + 完整磨砂青碧折页地图 + 独立悬浮珊瑚粉亚克力定位针），并配齐三层独立 SDF 资源（`icon_3d_sdf_0/1/2.png`），在空间桌面注视悬停时呈现真实 3D 视差。

---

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
├── releases/                                    # 真机验证通过的可安装 APK 与 SHA-256 校验和
├── docs/images/                                 # README 实机截图与产品介绍图（1920×1080）
├── design/
│   ├── design-doc.md                            # 空间容器、亮色毛玻璃配色与图标设计记录
│   └── assets/app-icon/                         # 三层 Display P3 启动图标原件与合成预览
├── app/src/main/
│   ├── assets/maps/                             # 离线 2840×3530 无文字日/夜雷奥尼达地图
│   ├── java/com/psp/gta6companion/
│   │   ├── Main.kt                              # 双 WindowContainer 与空间窗口导航
│   │   ├── model/GuideModels.kt                 # 章节、阶段、区域、玩法与存档槽模型
│   │   ├── data/OfflineLeonidaGuideDataSource.kt # 离线雷奥尼达结构化攻略数据集
│   │   ├── engine/GuideFilterEngine.kt          # 进度门控、防漏预警与好玩推荐引擎
│   │   ├── state/CompanionStore.kt              # 双窗共享 StateFlow 状态与本地持久化
│   │   └── ui/                                  # AppColors / SidekickScreen / LeonidaMapScreen
│   └── res/                                     # 三层空间图标、独立 SDF 与 TabBar 矢量图标
└── app/src/test/java/com/psp/gta6companion/     # 引擎与持久化 JUnit 单元测试
```
