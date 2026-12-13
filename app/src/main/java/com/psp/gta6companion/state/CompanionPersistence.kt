package com.psp.gta6companion.state

import android.content.Context
import android.content.SharedPreferences
import com.psp.gta6companion.model.ChapterStage
import com.psp.gta6companion.model.StoryChapter
import com.psp.gta6companion.model.StoryProgress

data class PersistedCompanionData(
    val progress: StoryProgress = StoryProgress(StoryChapter.CHAPTER_1, ChapterStage.MID),
    val completedIds: Set<String> = emptySet(),
    val pinnedIds: Set<String> = emptySet(),
    val backedUpSaveSlots: Set<Int> = emptySet(),
    val spoilerShieldEnabled: Boolean = true,
    val hideCompleted: Boolean = false,
)

interface CompanionPersistence {
    fun load(): PersistedCompanionData
    fun save(data: PersistedCompanionData)
}

class InMemoryCompanionPersistence(
    initial: PersistedCompanionData = PersistedCompanionData(),
) : CompanionPersistence {
    private var snapshot: PersistedCompanionData = initial
    override fun load(): PersistedCompanionData = snapshot
    override fun save(data: PersistedCompanionData) {
        snapshot = data
    }
}

class SharedPreferencesCompanionPersistence(
    context: Context,
) : CompanionPersistence {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): PersistedCompanionData {
        val chapterOrdinal = prefs.getInt(KEY_CHAPTER, StoryChapter.CHAPTER_1.ordinal)
            .coerceIn(0, StoryChapter.entries.lastIndex)
        val stageOrdinal = prefs.getInt(KEY_STAGE, ChapterStage.MID.ordinal)
            .coerceIn(0, ChapterStage.entries.lastIndex)
        val completed = prefs.getStringSet(KEY_COMPLETED, emptySet())?.toSet().orEmpty()
        val pinned = prefs.getStringSet(KEY_PINNED, emptySet())?.toSet().orEmpty()
        val slots = prefs.getStringSet(KEY_SLOTS, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            .orEmpty()
        val spoiler = prefs.getBoolean(KEY_SPOILER_SHIELD, true)
        val hideDone = prefs.getBoolean(KEY_HIDE_COMPLETED, false)
        return PersistedCompanionData(
            progress = StoryProgress(
                chapter = StoryChapter.entries[chapterOrdinal],
                stage = ChapterStage.entries[stageOrdinal],
            ),
            completedIds = completed,
            pinnedIds = pinned,
            backedUpSaveSlots = slots,
            spoilerShieldEnabled = spoiler,
            hideCompleted = hideDone,
        )
    }

    override fun save(data: PersistedCompanionData) {
        prefs.edit()
            .putInt(KEY_CHAPTER, data.progress.chapter.ordinal)
            .putInt(KEY_STAGE, data.progress.stage.ordinal)
            .putStringSet(KEY_COMPLETED, data.completedIds.toSet())
            .putStringSet(KEY_PINNED, data.pinnedIds.toSet())
            .putStringSet(KEY_SLOTS, data.backedUpSaveSlots.map { it.toString() }.toSet())
            .putBoolean(KEY_SPOILER_SHIELD, data.spoilerShieldEnabled)
            .putBoolean(KEY_HIDE_COMPLETED, data.hideCompleted)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "gta6_leonida_companion_v1"
        const val KEY_CHAPTER = "chapter_ordinal"
        const val KEY_STAGE = "stage_ordinal"
        const val KEY_COMPLETED = "completed_ids"
        const val KEY_PINNED = "pinned_ids"
        const val KEY_SLOTS = "backed_up_save_slots"
        const val KEY_SPOILER_SHIELD = "spoiler_shield"
        const val KEY_HIDE_COMPLETED = "hide_completed"
    }
}
