package com.psp.gta6companion.state

import android.content.Context
import com.psp.gta6companion.data.GuideDataSource
import com.psp.gta6companion.data.OfflineLeonidaGuideDataSource
import com.psp.gta6companion.engine.GuideFilterEngine
import com.psp.gta6companion.engine.GuideFilterQuery
import com.psp.gta6companion.model.ActivityCategory
import com.psp.gta6companion.model.ChapterStage
import com.psp.gta6companion.model.CompanionTab
import com.psp.gta6companion.model.EvaluatedGuideEntry
import com.psp.gta6companion.model.FunMood
import com.psp.gta6companion.model.GoldenSaveSlot
import com.psp.gta6companion.model.GuideEntry
import com.psp.gta6companion.model.LeonidaRegion
import com.psp.gta6companion.model.RegionProgressSummary
import com.psp.gta6companion.model.StoryChapter
import com.psp.gta6companion.model.StoryProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class MapVisualStyle(val labelZh: String, val assetPath: String) {
    NIGHT("夜间地图", "maps/leonida_night.jpg"),
    DAY("日间地图", "maps/leonida_day.jpg"),
}

data class MapViewportFocus(
    val targetX: Float = 0.50f,
    val targetY: Float = 0.50f,
    val zoom: Float = 1.0f,
    val requestNonce: Int = 0,
)

data class CompanionUiState(
    val progress: StoryProgress = StoryProgress(StoryChapter.CHAPTER_1, ChapterStage.MID),
    val activeTab: CompanionTab = CompanionTab.NOW,
    val spoilerShieldEnabled: Boolean = true,
    val hideCompleted: Boolean = false,
    val onlyPinned: Boolean = false,
    val selectedRegion: LeonidaRegion? = null,
    val selectedCategory: ActivityCategory? = null,
    val selectedMood: FunMood? = null,
    val searchQuery: String = "",
    val completedIds: Set<String> = emptySet(),
    val pinnedIds: Set<String> = emptySet(),
    val backedUpSaveSlots: Set<Int> = emptySet(),
    val selectedEntryId: String? = null,
    val isMapWindowOpen: Boolean = false,
    val mapVisualStyle: MapVisualStyle = MapVisualStyle.NIGHT,
    val mapEnabledCategories: Set<ActivityCategory> = ActivityCategory.entries.toSet(),
    val mapViewportFocus: MapViewportFocus = MapViewportFocus(),
    val allEntries: List<GuideEntry> = emptyList(),
    val goldenSaveSlots: List<GoldenSaveSlot> = emptyList(),
) {
    val selectedEntry: EvaluatedGuideEntry?
        get() {
            val id = selectedEntryId ?: return null
            val entry = allEntries.firstOrNull { it.id == id } ?: return null
            val status = GuideFilterEngine.evaluateAvailability(entry, progress)
            return EvaluatedGuideEntry(
                entry = entry,
                status = status,
                isCompleted = id in completedIds,
                isPinned = id in pinnedIds,
                urgencyNote = GuideFilterEngine.buildUrgencyNote(entry, status),
            )
        }

    val filteredNowEntries: List<EvaluatedGuideEntry>
        get() = GuideFilterEngine.filterAndRank(
            entries = allEntries,
            query = GuideFilterQuery(
                progress = progress,
                spoilerShieldEnabled = spoilerShieldEnabled,
                hideCompleted = hideCompleted,
                onlyPinned = onlyPinned,
                selectedRegion = selectedRegion,
                selectedCategories = selectedCategory?.let { setOf(it) } ?: emptySet(),
                searchText = searchQuery,
            ),
            completedIds = completedIds,
            pinnedIds = pinnedIds,
        )

    val filteredFunEntries: List<EvaluatedGuideEntry>
        get() = GuideFilterEngine.recommendFunNow(
            entries = allEntries,
            progress = progress,
            completedIds = completedIds,
            pinnedIds = pinnedIds,
            selectedRegion = selectedRegion,
            selectedMood = selectedMood,
            hideCompleted = hideCompleted,
            spoilerShieldEnabled = spoilerShieldEnabled,
            searchText = searchQuery,
        )

    val filteredCollectibleAndMissableEntries: List<EvaluatedGuideEntry>
        get() = GuideFilterEngine.filterAndRank(
            entries = allEntries,
            query = GuideFilterQuery(
                progress = progress,
                spoilerShieldEnabled = spoilerShieldEnabled,
                hideCompleted = hideCompleted,
                selectedRegion = selectedRegion,
                selectedCategories = setOf(ActivityCategory.MISSABLE, ActivityCategory.COLLECTIBLE),
                searchText = searchQuery,
            ),
            completedIds = completedIds,
            pinnedIds = pinnedIds,
        )

    val visibleMapEntries: List<EvaluatedGuideEntry>
        get() = GuideFilterEngine.filterAndRank(
            entries = allEntries,
            query = GuideFilterQuery(
                progress = progress,
                spoilerShieldEnabled = spoilerShieldEnabled,
                hideCompleted = hideCompleted,
                selectedCategories = mapEnabledCategories,
            ),
            completedIds = completedIds,
            pinnedIds = pinnedIds,
        )

    val regionSummaries: List<RegionProgressSummary>
        get() = GuideFilterEngine.summarizeRegions(allEntries, progress, completedIds)

    val unlockedCompletionRatio: Float
        get() = GuideFilterEngine.computeUnlockedCompletionRatio(allEntries, progress, completedIds)

    val urgentMissablesRemaining: Int
        get() = GuideFilterEngine.countUrgentMissablesRemaining(allEntries, progress, completedIds)
}

/**
 * 主窗与独立地图副窗共享的单例响应式状态中心。
 * 任意窗口更改章节、打勾完成或点选坐标，另一空间窗口立即同步刷新。
 */
class CompanionStore(
    private val dataSource: GuideDataSource,
    private val persistence: CompanionPersistence,
) {
    private val _state: MutableStateFlow<CompanionUiState>

    val state: StateFlow<CompanionUiState>
        get() = _state.asStateFlow()

    init {
        val persisted = persistence.load()
        val entries = dataSource.loadAllEntries()
        val slots = dataSource.loadGoldenSaveSlots()
        _state = MutableStateFlow(
            CompanionUiState(
                progress = persisted.progress,
                spoilerShieldEnabled = persisted.spoilerShieldEnabled,
                hideCompleted = persisted.hideCompleted,
                completedIds = persisted.completedIds,
                pinnedIds = persisted.pinnedIds,
                backedUpSaveSlots = persisted.backedUpSaveSlots,
                allEntries = entries,
                goldenSaveSlots = slots,
            ),
        )
    }

    fun selectChapter(chapter: StoryChapter) {
        val nextStage = when (chapter) {
            StoryChapter.PROLOGUE, StoryChapter.POST_GAME -> ChapterStage.EARLY
            else -> _state.value.progress.stage
        }
        updateProgress(StoryProgress(chapter, nextStage))
    }

    fun selectStage(stage: ChapterStage) {
        val current = _state.value.progress
        updateProgress(current.copy(stage = stage))
    }

    fun stepChapter(delta: Int) {
        val chapters = StoryChapter.entries
        val nextIndex = (_state.value.progress.chapter.ordinal + delta)
            .coerceIn(0, chapters.lastIndex)
        selectChapter(chapters[nextIndex])
    }

    private fun updateProgress(progress: StoryProgress) {
        _state.update { s ->
            // 如果当前筛选区域在防剧透开启下尚未解锁，自动清空区域筛选避免空白列表
            val keepRegion = s.selectedRegion?.takeIf { region ->
                !s.spoilerShieldEnabled || GuideFilterEngine.isRegionUnlocked(region, progress)
            }
            s.copy(progress = progress, selectedRegion = keepRegion)
        }
        persistCurrent()
    }

    fun selectTab(tab: CompanionTab) {
        _state.update { it.copy(activeTab = tab) }
    }

    fun toggleSpoilerShield(enabled: Boolean) {
        _state.update { it.copy(spoilerShieldEnabled = enabled) }
        persistCurrent()
    }

    fun toggleHideCompleted(enabled: Boolean) {
        _state.update { it.copy(hideCompleted = enabled) }
        persistCurrent()
    }

    fun toggleOnlyPinned(enabled: Boolean) {
        _state.update { it.copy(onlyPinned = enabled) }
    }

    fun selectRegion(region: LeonidaRegion?) {
        _state.update { current ->
            val next = if (current.selectedRegion == region) null else region
            current.copy(selectedRegion = next)
        }
    }

    fun selectCategory(category: ActivityCategory?) {
        _state.update { current ->
            val next = if (current.selectedCategory == category) null else category
            current.copy(selectedCategory = next)
        }
    }

    fun selectMood(mood: FunMood?) {
        _state.update { current ->
            val next = if (current.selectedMood == mood) null else mood
            current.copy(selectedMood = next)
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun toggleCompleted(entryId: String) {
        _state.update { s ->
            val next = if (entryId in s.completedIds) s.completedIds - entryId else s.completedIds + entryId
            s.copy(completedIds = next)
        }
        persistCurrent()
    }

    fun togglePinned(entryId: String) {
        _state.update { s ->
            val next = if (entryId in s.pinnedIds) s.pinnedIds - entryId else s.pinnedIds + entryId
            s.copy(pinnedIds = next)
        }
        persistCurrent()
    }

    fun toggleSaveSlotBackedUp(slotNumber: Int) {
        _state.update { s ->
            val next = if (slotNumber in s.backedUpSaveSlots) {
                s.backedUpSaveSlots - slotNumber
            } else {
                s.backedUpSaveSlots + slotNumber
            }
            s.copy(backedUpSaveSlots = next)
        }
        persistCurrent()
    }

    fun selectEntry(entryId: String?) {
        _state.update { it.copy(selectedEntryId = entryId) }
    }

    fun focusEntryOnMap(entry: GuideEntry) {
        _state.update { s ->
            // 确保该条目对应地图图层打开
            val nextCats = s.mapEnabledCategories + entry.category
            s.copy(
                selectedEntryId = entry.id,
                mapEnabledCategories = nextCats,
                mapViewportFocus = MapViewportFocus(
                    targetX = entry.mapX,
                    targetY = entry.mapY,
                    zoom = 2.25f,
                    requestNonce = s.mapViewportFocus.requestNonce + 1,
                ),
            )
        }
    }

    fun focusRegionOnMap(region: LeonidaRegion) {
        _state.update { s ->
            s.copy(
                mapViewportFocus = MapViewportFocus(
                    targetX = region.mapCenterX,
                    targetY = region.mapCenterY,
                    zoom = region.defaultZoom,
                    requestNonce = s.mapViewportFocus.requestNonce + 1,
                ),
            )
        }
    }

    fun resetMapViewport() {
        _state.update { s ->
            s.copy(
                mapViewportFocus = MapViewportFocus(
                    targetX = 0.52f,
                    targetY = 0.52f,
                    zoom = 1.0f,
                    requestNonce = s.mapViewportFocus.requestNonce + 1,
                ),
            )
        }
    }

    fun toggleMapCategory(category: ActivityCategory) {
        _state.update { s ->
            val next = if (category in s.mapEnabledCategories) {
                if (s.mapEnabledCategories.size > 1) s.mapEnabledCategories - category else s.mapEnabledCategories
            } else {
                s.mapEnabledCategories + category
            }
            s.copy(mapEnabledCategories = next)
        }
    }

    fun markMapWindowOpen(open: Boolean) {
        _state.update { it.copy(isMapWindowOpen = open) }
    }

    fun selectMapStyle(style: MapVisualStyle) {
        _state.update { it.copy(mapVisualStyle = style) }
    }

    private fun persistCurrent() {
        val s = _state.value
        persistence.save(
            PersistedCompanionData(
                progress = s.progress,
                completedIds = s.completedIds,
                pinnedIds = s.pinnedIds,
                backedUpSaveSlots = s.backedUpSaveSlots,
                spoilerShieldEnabled = s.spoilerShieldEnabled,
                hideCompleted = s.hideCompleted,
            ),
        )
    }
}

object CompanionStoreRegistry {
    @Volatile
    private var instance: CompanionStore? = null

    fun obtain(context: Context): CompanionStore {
        return instance ?: synchronized(this) {
            instance ?: CompanionStore(
                dataSource = OfflineLeonidaGuideDataSource(),
                persistence = SharedPreferencesCompanionPersistence(context),
            ).also { instance = it }
        }
    }
}
