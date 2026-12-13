package com.psp.gta6companion.engine

import com.psp.gta6companion.model.ActivityCategory
import com.psp.gta6companion.model.AvailabilityStatus
import com.psp.gta6companion.model.CategoryProgressSummary
import com.psp.gta6companion.model.EvaluatedGuideEntry
import com.psp.gta6companion.model.FunMood
import com.psp.gta6companion.model.GuideEntry
import com.psp.gta6companion.model.LeonidaRegion
import com.psp.gta6companion.model.RegionProgressSummary
import com.psp.gta6companion.model.StoryChapter
import com.psp.gta6companion.model.StoryProgress

data class GuideFilterQuery(
    val progress: StoryProgress = StoryProgress(),
    val spoilerShieldEnabled: Boolean = true,
    val hideCompleted: Boolean = false,
    val onlyPinned: Boolean = false,
    val selectedRegion: LeonidaRegion? = null,
    val selectedCategories: Set<ActivityCategory> = emptySet(),
    val selectedMood: FunMood? = null,
    val searchText: String = "",
)

/**
 * 纯 Kotlin 离线进度门控、防漏预警与好玩推荐筛选引擎。
 */
object GuideFilterEngine {

    fun evaluateAvailability(
        entry: GuideEntry,
        progress: StoryProgress,
    ): AvailabilityStatus {
        if (progress < entry.unlockProgress) {
            return AvailabilityStatus.LOCKED_FUTURE
        }
        val expireAt = entry.expireAfterProgress
        if (expireAt != null) {
            if (progress > expireAt) {
                return AvailabilityStatus.EXPIRED_RISK
            }
            // 当前所在章节就是它的最后截止章节，或距离截止仅剩 <= 2 个阶段，标红置顶提醒
            val sameDeadlineChapter = progress.chapter == expireAt.chapter
            val withinWindow = (expireAt.order - progress.order) <= 2
            if (sameDeadlineChapter || withinWindow) {
                return AvailabilityStatus.URGENT_MISSABLE
            }
        }
        return AvailabilityStatus.AVAILABLE_NOW
    }

    fun buildUrgencyNote(entry: GuideEntry, status: AvailabilityStatus): String? =
        when (status) {
            AvailabilityStatus.URGENT_MISSABLE -> {
                val deadline = entry.expireAfterProgress?.displayLabel() ?: "本阶段结束"
                "建议在「$deadline」推进前完成，过章后可能无法补救"
            }
            AvailabilityStatus.EXPIRED_RISK -> {
                val deadline = entry.expireAfterProgress?.displayLabel() ?: "早期章节"
                "该项窗口截至「$deadline」，如需补做请读取对应章节手动存档"
            }
            AvailabilityStatus.LOCKED_FUTURE -> {
                "主线推进至「${entry.unlockProgress.displayLabel()}」后解锁"
            }
            AvailabilityStatus.AVAILABLE_NOW -> null
        }

    fun isRegionUnlocked(region: LeonidaRegion, progress: StoryProgress): Boolean =
        progress.chapter.ordinal >= region.unlockChapter.ordinal

    fun evaluateAll(
        entries: List<GuideEntry>,
        progress: StoryProgress,
        completedIds: Set<String>,
        pinnedIds: Set<String>,
    ): List<EvaluatedGuideEntry> =
        entries.map { entry ->
            val status = evaluateAvailability(entry, progress)
            EvaluatedGuideEntry(
                entry = entry,
                status = status,
                isCompleted = entry.id in completedIds,
                isPinned = entry.id in pinnedIds,
                urgencyNote = buildUrgencyNote(entry, status),
            )
        }

    fun filterAndRank(
        entries: List<GuideEntry>,
        query: GuideFilterQuery,
        completedIds: Set<String>,
        pinnedIds: Set<String>,
    ): List<EvaluatedGuideEntry> {
        val trimmedSearch = query.searchText.trim()
        val evaluated = evaluateAll(entries, query.progress, completedIds, pinnedIds)

        return evaluated
            .asSequence()
            .filter { item ->
                if (query.spoilerShieldEnabled && item.status == AvailabilityStatus.LOCKED_FUTURE) {
                    return@filter false
                }
                if (query.hideCompleted && item.isCompleted) {
                    return@filter false
                }
                if (query.onlyPinned && !item.isPinned) {
                    return@filter false
                }
                if (query.selectedRegion != null && item.entry.region != query.selectedRegion) {
                    return@filter false
                }
                if (query.selectedCategories.isNotEmpty() && item.entry.category !in query.selectedCategories) {
                    return@filter false
                }
                if (query.selectedMood != null && item.entry.funMood != query.selectedMood) {
                    return@filter false
                }
                if (trimmedSearch.isNotEmpty()) {
                    val e = item.entry
                    val haystacks = listOfNotNull(
                        e.title,
                        e.englishName,
                        e.region.nameZh,
                        e.landmark,
                        e.summary,
                        e.reward,
                        e.trophyName,
                        e.funMood?.labelZh,
                    )
                    if (haystacks.none { it.contains(trimmedSearch, ignoreCase = true) }) {
                        return@filter false
                    }
                }
                true
            }
            .sortedWith(companionComparator(query.progress))
            .toList()
    }

    /**
     * 专供「哪里好玩」页签：仅返回当前已解锁、偏娱乐探索与高乐趣的活动，并按乐趣评分与当前章节主区域排序。
     */
    fun recommendFunNow(
        entries: List<GuideEntry>,
        progress: StoryProgress,
        completedIds: Set<String>,
        pinnedIds: Set<String>,
        selectedRegion: LeonidaRegion? = null,
        selectedMood: FunMood? = null,
        hideCompleted: Boolean = false,
        spoilerShieldEnabled: Boolean = true,
        searchText: String = "",
    ): List<EvaluatedGuideEntry> {
        val base = filterAndRank(
            entries = entries,
            query = GuideFilterQuery(
                progress = progress,
                spoilerShieldEnabled = spoilerShieldEnabled,
                hideCompleted = hideCompleted,
                selectedRegion = selectedRegion,
                selectedMood = selectedMood,
                searchText = searchText,
            ),
            completedIds = completedIds,
            pinnedIds = pinnedIds,
        ).filter { it.entry.funMood != null }

        val primaryRegions = progress.chapter.primaryRegions.toSet()
        return base.sortedWith(
            compareBy<EvaluatedGuideEntry>(
                { it.isCompleted },
                { it.status == AvailabilityStatus.LOCKED_FUTURE },
                { !it.isPinned },
                { it.entry.region !in primaryRegions },
                { -it.entry.funRating },
                { it.entry.estimatedMinutes },
            ),
        )
    }

    fun summarizeRegions(
        entries: List<GuideEntry>,
        progress: StoryProgress,
        completedIds: Set<String>,
    ): List<RegionProgressSummary> {
        val evaluated = evaluateAll(entries, progress, completedIds, emptySet())
        return LeonidaRegion.entries.map { region ->
            val regionItems = evaluated.filter { it.entry.region == region }
            RegionProgressSummary(
                region = region,
                isUnlocked = isRegionUnlocked(region, progress),
                totalInRegion = regionItems.size,
                availableNowCount = regionItems.count {
                    it.status == AvailabilityStatus.AVAILABLE_NOW || it.status == AvailabilityStatus.URGENT_MISSABLE
                },
                funSpotsCount = regionItems.count {
                    it.entry.funMood != null &&
                        (it.status == AvailabilityStatus.AVAILABLE_NOW || it.status == AvailabilityStatus.URGENT_MISSABLE)
                },
                completedCount = regionItems.count { it.isCompleted },
                urgentMissableCount = regionItems.count {
                    !it.isCompleted && it.status == AvailabilityStatus.URGENT_MISSABLE
                },
            )
        }
    }

    fun summarizeCategories(
        entries: List<GuideEntry>,
        progress: StoryProgress,
        completedIds: Set<String>,
    ): List<CategoryProgressSummary> {
        val evaluated = evaluateAll(entries, progress, completedIds, emptySet())
        return ActivityCategory.entries.map { cat ->
            val items = evaluated.filter { it.entry.category == cat }
            CategoryProgressSummary(
                category = cat,
                completedCount = items.count { it.isCompleted },
                totalCount = items.size,
                unlockedCount = items.count { it.status != AvailabilityStatus.LOCKED_FUTURE },
            )
        }
    }

    fun computeUnlockedCompletionRatio(
        entries: List<GuideEntry>,
        progress: StoryProgress,
        completedIds: Set<String>,
    ): Float {
        val unlocked = evaluateAll(entries, progress, completedIds, emptySet())
            .filter { it.status != AvailabilityStatus.LOCKED_FUTURE }
        if (unlocked.isEmpty()) return 0f
        return unlocked.count { it.isCompleted }.toFloat() / unlocked.size.toFloat()
    }

    fun countUrgentMissablesRemaining(
        entries: List<GuideEntry>,
        progress: StoryProgress,
        completedIds: Set<String>,
    ): Int =
        evaluateAll(entries, progress, completedIds, emptySet())
            .count { !it.isCompleted && it.status == AvailabilityStatus.URGENT_MISSABLE }

    fun displaySummary(entry: GuideEntry, spoilerShieldEnabled: Boolean, progress: StoryProgress): String =
        if (spoilerShieldEnabled && progress < entry.unlockProgress) {
            entry.spoilerSafeSummary
        } else {
            entry.summary
        }

    fun recommendedSaveSlotFor(chapter: StoryChapter): Int =
        when (chapter) {
            StoryChapter.PROLOGUE -> 1
            StoryChapter.CHAPTER_1 -> 2
            StoryChapter.CHAPTER_2 -> 4
            StoryChapter.CHAPTER_3 -> 6
            StoryChapter.CHAPTER_4 -> 8
            StoryChapter.CHAPTER_5 -> 10
            StoryChapter.POST_GAME -> 10
        }

    private fun companionComparator(progress: StoryProgress): Comparator<EvaluatedGuideEntry> {
        val primaryRegions = progress.chapter.primaryRegions.toSet()
        return compareBy<EvaluatedGuideEntry>(
            // 1. 未完成的紧急防漏永远置顶
            { !(!it.isCompleted && it.status == AvailabilityStatus.URGENT_MISSABLE) },
            // 2. 已完成项沉底
            { it.isCompleted },
            // 3. 手动钉选的本次游玩目标优先
            { !it.isPinned },
            // 4. 状态优先级：可做 > 可能过期 > 未来解锁
            {
                when (it.status) {
                    AvailabilityStatus.URGENT_MISSABLE -> 0
                    AvailabilityStatus.AVAILABLE_NOW -> 1
                    AvailabilityStatus.EXPIRED_RISK -> 2
                    AvailabilityStatus.LOCKED_FUTURE -> 3
                }
            },
            // 5. 当前章节主打区域优先
            { it.entry.region !in primaryRegions },
            // 6. 高乐趣评分优先
            { -it.entry.funRating },
            // 7. 稳定次序
            { it.entry.unlockProgress.order },
            { it.entry.id },
        )
    }
}
