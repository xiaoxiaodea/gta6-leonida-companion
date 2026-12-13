# apps/gta6-companion Agent Navigation

- **Package**: `com.psp.gta6companion`
- **Launch Activity**: `com.psp.gta6companion.platform.LaunchActivity` (`SpatialLaunchActivity`)
- **Spatial SDK**: BOM `6.3.4` (`gradle/libs.versions.toml`), Planar multi-window (`Gta6SidekickWindow` + `LeonidaMapWindow`)
- **Key Sources**:
  - `app/src/main/java/com/psp/gta6companion/Main.kt` — Dual `WindowContainer` setup and `LocalSpatialNavigator` orchestration
  - `app/src/main/java/com/psp/gta6companion/model/GuideModels.kt` — Chapters, stages, regions, categories, moods, entries, save slots
  - `app/src/main/java/com/psp/gta6companion/data/OfflineLeonidaGuideDataSource.kt` — Pure offline Leonida dataset + `GuideDataSource` interface
  - `app/src/main/java/com/psp/gta6companion/engine/GuideFilterEngine.kt` — Pure Kotlin progress-gating, missable detection, fun recommender, stats
  - `app/src/main/java/com/psp/gta6companion/state/CompanionStore.kt` — Shared `StateFlow` store + `SharedPreferences` persistence
  - `app/src/main/java/com/psp/gta6companion/ui/SidekickScreen.kt` — Side-by-side companion panel + bottom `Augment`
  - `app/src/main/java/com/psp/gta6companion/ui/LeonidaMapScreen.kt` — Pure offline `Canvas` vector Leonida interactive map window
- **Engineering Build & Test Commands**:
  - `./scripts/build-app.sh gta6-companion assembleDebug`
  - `./scripts/build-app.sh gta6-companion testDebugUnitTest`
