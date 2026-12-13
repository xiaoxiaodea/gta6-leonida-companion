package com.psp.gta6companion

import com.psp.gta6companion.data.OfflineLeonidaGuideDataSource
import com.psp.gta6companion.engine.GuideFilterEngine
import com.psp.gta6companion.engine.GuideFilterQuery
import com.psp.gta6companion.model.ActivityCategory
import com.psp.gta6companion.model.AvailabilityStatus
import com.psp.gta6companion.model.ChapterStage
import com.psp.gta6companion.model.FunMood
import com.psp.gta6companion.model.LeonidaRegion
import com.psp.gta6companion.model.StoryChapter
import com.psp.gta6companion.model.StoryProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuideFilterEngineTest {
    private val dataSource = OfflineLeonidaGuideDataSource()
    private val entries = dataSource.loadAllEntries()

    @Test
    fun datasetIntegrity_allRegionsCoveredAndCoordinatesNormalized() {
        assertTrue("Expected rich offline entries", entries.size >= 30)
        assertEquals(entries.size, entries.map { it.id }.toSet().size)
        for (region in LeonidaRegion.entries) {
            assertTrue(
                "Missing entries for ${region.nameZh}",
                entries.any { it.region == region },
            )
        }
        for (entry in entries) {
            assertTrue("mapX out of range for ${entry.id}", entry.mapX in 0.05f..0.95f)
            assertTrue("mapY out of range for ${entry.id}", entry.mapY in 0.05f..0.95f)
            assertTrue("funRating out of range for ${entry.id}", entry.funRating in 1..5)
            assertTrue("tips empty for ${entry.id}", entry.tips.isNotEmpty())
        }
        assertEquals(10, dataSource.loadGoldenSaveSlots().size)
    }

    @Test
    fun spoilerShield_blocksViceCityAndKalagaDuringChapter1() {
        val ch1Progress = StoryProgress(StoryChapter.CHAPTER_1, ChapterStage.MID)
        val filtered = GuideFilterEngine.filterAndRank(
            entries = entries,
            query = GuideFilterQuery(
                progress = ch1Progress,
                spoilerShieldEnabled = true,
            ),
            completedIds = emptySet(),
            pinnedIds = emptySet(),
        )
        assertTrue(filtered.isNotEmpty())
        assertTrue(filtered.none { it.status == AvailabilityStatus.LOCKED_FUTURE })
        assertTrue(filtered.none { it.entry.region == LeonidaRegion.VICE_CITY })
        assertTrue(filtered.none { it.entry.region == LeonidaRegion.MOUNT_KALAGA })
    }

    @Test
    fun urgentMissables_rankAtTopBeforeChapter1PointOfNoReturn() {
        val ch1Pnr = StoryProgress(StoryChapter.CHAPTER_1, ChapterStage.POINT_OF_NO_RETURN)
        val filtered = GuideFilterEngine.filterAndRank(
            entries = entries,
            query = GuideFilterQuery(progress = ch1Pnr, spoilerShieldEnabled = true),
            completedIds = emptySet(),
            pinnedIds = emptySet(),
        )
        val topStatuses = filtered.take(3).map { it.status }
        assertTrue(topStatuses.all { it == AvailabilityStatus.URGENT_MISSABLE })
        val topIds = filtered.take(3).map { it.entry.id }.toSet()
        assertTrue("ch1_missable_donnie_revolver" in topIds)
        assertTrue("ch1_missable_cash_savings" in topIds)
    }

    @Test
    fun expiredMissable_flaggedAsExpiredRiskAfterChapter1() {
        val donnie = entries.first { it.id == "ch1_missable_donnie_revolver" }
        val statusInCh2 = GuideFilterEngine.evaluateAvailability(
            entry = donnie,
            progress = StoryProgress(StoryChapter.CHAPTER_2, ChapterStage.EARLY),
        )
        assertEquals(AvailabilityStatus.EXPIRED_RISK, statusInCh2)
    }

    @Test
    fun recommendFunNow_filtersByMoodAndPrioritizesCurrentRegion() {
        val ch3Progress = StoryProgress(StoryChapter.CHAPTER_3, ChapterStage.EARLY)
        val nightlife = GuideFilterEngine.recommendFunNow(
            entries = entries,
            progress = ch3Progress,
            completedIds = emptySet(),
            pinnedIds = emptySet(),
            selectedMood = FunMood.NIGHTLIFE_CITY,
            spoilerShieldEnabled = true,
        )
        assertTrue(nightlife.isNotEmpty())
        assertTrue(nightlife.all { it.entry.funMood == FunMood.NIGHTLIFE_CITY })
        assertEquals(LeonidaRegion.VICE_CITY, nightlife.first().entry.region)
    }

    @Test
    fun completedItems_sinkToBottomAndRespectHideCompleted() {
        val ch1Progress = StoryProgress(StoryChapter.CHAPTER_1, ChapterStage.EARLY)
        val targetId = "keys_fun_jetski_slalom"
        val withDone = GuideFilterEngine.filterAndRank(
            entries = entries,
            query = GuideFilterQuery(
                progress = ch1Progress,
                spoilerShieldEnabled = true,
                hideCompleted = false,
            ),
            completedIds = setOf(targetId),
            pinnedIds = emptySet(),
        )
        assertEquals(targetId, withDone.last().entry.id)

        val hidden = GuideFilterEngine.filterAndRank(
            entries = entries,
            query = GuideFilterQuery(
                progress = ch1Progress,
                spoilerShieldEnabled = true,
                hideCompleted = true,
            ),
            completedIds = setOf(targetId),
            pinnedIds = emptySet(),
        )
        assertFalse(hidden.any { it.entry.id == targetId })
    }

    @Test
    fun regionUnlockProgression_matchesStoryChapters() {
        val ch1 = StoryProgress(StoryChapter.CHAPTER_1, ChapterStage.EARLY)
        val ch3 = StoryProgress(StoryChapter.CHAPTER_3, ChapterStage.EARLY)
        val post = StoryProgress(StoryChapter.POST_GAME, ChapterStage.EARLY)

        assertTrue(GuideFilterEngine.isRegionUnlocked(LeonidaRegion.LEONIDA_KEYS, ch1))
        assertFalse(GuideFilterEngine.isRegionUnlocked(LeonidaRegion.VICE_CITY, ch1))
        assertTrue(GuideFilterEngine.isRegionUnlocked(LeonidaRegion.VICE_CITY, ch3))
        assertFalse(GuideFilterEngine.isRegionUnlocked(LeonidaRegion.MOUNT_KALAGA, ch3))
        assertTrue(LeonidaRegion.entries.all { GuideFilterEngine.isRegionUnlocked(it, post) })
    }

    @Test
    fun searchQuery_matchesChineseAndEnglishAndTrophyNames() {
        val post = StoryProgress(StoryChapter.POST_GAME, ChapterStage.EARLY)
        val byTrophy = GuideFilterEngine.filterAndRank(
            entries = entries,
            query = GuideFilterQuery(
                progress = post,
                spoilerShieldEnabled = false,
                searchText = "Positive Mental Attitude",
            ),
            completedIds = emptySet(),
            pinnedIds = emptySet(),
        )
        assertTrue(byTrophy.size >= 4)
        assertTrue(byTrophy.all { it.entry.category == ActivityCategory.COLLECTIBLE })
    }
}
