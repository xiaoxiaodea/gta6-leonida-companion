package com.psp.gta6companion

import com.psp.gta6companion.data.OfflineLeonidaGuideDataSource
import com.psp.gta6companion.model.ActivityCategory
import com.psp.gta6companion.model.ChapterStage
import com.psp.gta6companion.model.LeonidaRegion
import com.psp.gta6companion.model.StoryChapter
import com.psp.gta6companion.state.CompanionStore
import com.psp.gta6companion.state.InMemoryCompanionPersistence
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CompanionStoreTest {
    @Test
    fun statePersistence_roundTripsProgressCompletedAndSaveSlots() {
        val persistence = InMemoryCompanionPersistence()
        val dataSource = OfflineLeonidaGuideDataSource()
        val store = CompanionStore(dataSource, persistence)

        store.selectChapter(StoryChapter.CHAPTER_3)
        store.selectStage(ChapterStage.MID)
        store.toggleCompleted("vc_fun_nightclub_dj")
        store.togglePinned("vc_side_cellerica")
        store.toggleSaveSlotBackedUp(2)
        store.toggleSpoilerShield(false)

        val restored = CompanionStore(dataSource, persistence)
        val s = restored.state.value
        assertEquals(StoryChapter.CHAPTER_3, s.progress.chapter)
        assertEquals(ChapterStage.MID, s.progress.stage)
        assertTrue("vc_fun_nightclub_dj" in s.completedIds)
        assertTrue("vc_side_cellerica" in s.pinnedIds)
        assertTrue(2 in s.backedUpSaveSlots)
        assertFalse(s.spoilerShieldEnabled)
    }

    @Test
    fun steppingBackChapter_clearsLockedRegionFilterUnderSpoilerShield() {
        val store = CompanionStore(OfflineLeonidaGuideDataSource(), InMemoryCompanionPersistence())
        store.selectChapter(StoryChapter.CHAPTER_3)
        store.selectRegion(LeonidaRegion.VICE_CITY)
        assertEquals(LeonidaRegion.VICE_CITY, store.state.value.selectedRegion)

        store.selectChapter(StoryChapter.CHAPTER_1)
        assertNull(store.state.value.selectedRegion)
    }

    @Test
    fun focusEntryOnMap_enablesCategoryLayerAndIncrementsViewportNonce() {
        val store = CompanionStore(OfflineLeonidaGuideDataSource(), InMemoryCompanionPersistence())
        store.selectChapter(StoryChapter.CHAPTER_3)
        // 先关闭 COLLECTIBLE 图层
        store.toggleMapCategory(ActivityCategory.COLLECTIBLE)
        assertFalse(ActivityCategory.COLLECTIBLE in store.state.value.mapEnabledCategories)

        val entry = store.state.value.allEntries.first { it.id == "vc_collect_digital_cards" }
        val prevNonce = store.state.value.mapViewportFocus.requestNonce
        store.focusEntryOnMap(entry)

        val after = store.state.value
        assertEquals(entry.id, after.selectedEntryId)
        assertTrue(ActivityCategory.COLLECTIBLE in after.mapEnabledCategories)
        assertEquals(prevNonce + 1, after.mapViewportFocus.requestNonce)
        assertEquals(entry.mapX, after.mapViewportFocus.targetX)
        assertEquals(entry.mapY, after.mapViewportFocus.targetY)
    }
}
