package com.psp.gta6companion.model

/**
 * 《GTA 6》主线章节推进枚举（与雷奥尼达地理开放顺序对齐）。
 */
enum class StoryChapter(
    val shortTitle: String,
    val titleZh: String,
    val titleEn: String,
    val missionCountHint: String,
    val primaryRegions: List<LeonidaRegion>,
    val protagonistNote: String,
    val pointOfNoReturnWarning: String?,
) {
    PROLOGUE(
        shortTitle = "序幕",
        titleZh = "序幕 · 启程",
        titleEn = "Prologue",
        missionCountHint = "1 个主线任务",
        primaryRegions = listOf(LeonidaRegion.LEONIDA_KEYS),
        protagonistNote = "露西娅视角（线性开篇）",
        pointOfNoReturnWarning = null,
    ),
    CHAPTER_1(
        shortTitle = "第一章",
        titleZh = "第一章 · 宛如天堂",
        titleEn = "Just Like Paradise",
        missionCountHint = "约 22–24 个主线 · 终局《Discharge Time》",
        primaryRegions = listOf(LeonidaRegion.LEONIDA_KEYS),
        protagonistNote = "前期以杰森为主，后段露西娅重逢",
        pointOfNoReturnWarning = "高危防漏：完成《Discharge Time》前请务必保留 Slot #2 手动存档，将零散现金花费或存入家庭储蓄，并拿取 Donnie 的 H&L .38 左轮！",
    ),
    CHAPTER_2(
        shortTitle = "第二章",
        titleZh = "第二章 · 失乐园",
        titleEn = "Paradise Lost",
        missionCountHint = "约 11–18 个主线 · 终局《Checking Out》",
        primaryRegions = listOf(LeonidaRegion.PORT_GELLHORN, LeonidaRegion.LEONIDA_KEYS),
        protagonistNote = "露西娅开篇，《Coffee Break》后解锁双人实时切换",
        pointOfNoReturnWarning = "跨章提醒：离开盖尔霍恩港进入罪恶城前，建议清完 Yago 限时竞速线并保留 Slot #4 存档。",
    ),
    CHAPTER_3(
        shortTitle = "第三章",
        titleZh = "第三章 · 罪城风云",
        titleEn = "Tits, Ass, Drug Money",
        missionCountHint = "约 26–28 个主线（全作最长）· 终局《The Cartel Heist》",
        primaryRegions = listOf(LeonidaRegion.VICE_CITY, LeonidaRegion.GRASSRIVERS, LeonidaRegion.AMBROSIA),
        protagonistNote = "杰森与露西娅双线全面展开",
        pointOfNoReturnWarning = "大劫案提醒：《The Cartel Heist》前请备足护甲、消音武器并保留 Slot #6 手动存档。",
    ),
    CHAPTER_4(
        shortTitle = "第四章",
        titleZh = "第四章 · 罪恶城，宝贝",
        titleEn = "Vice City, Baby",
        missionCountHint = "约 25–27 个主线 · 终局《Starting From Zero》",
        primaryRegions = listOf(LeonidaRegion.VICE_CITY, LeonidaRegion.MOUNT_KALAGA, LeonidaRegion.AMBROSIA),
        protagonistNote = "双主角高烈度黑帮与政商线",
        pointOfNoReturnWarning = "收束提醒：进入最终章前建议体验卡拉加山与罪恶城全套支线，并保留 Slot #8 存档。",
    ),
    CHAPTER_5(
        shortTitle = "第五章",
        titleZh = "第五章 · 世界之巅",
        titleEn = "Top of the World, Ma",
        missionCountHint = "约 7–9 个主线 · 终局《The End of the Road》",
        primaryRegions = listOf(LeonidaRegion.VICE_CITY, LeonidaRegion.MOUNT_KALAGA),
        protagonistNote = "终局收网阶段",
        pointOfNoReturnWarning = "终局不可逆节点：触发《Protective Custody》（Meet Abe）后将连续推进结局，务必先存 Slot #9 / #10！",
    ),
    POST_GAME(
        shortTitle = "通关后",
        titleZh = "通关自由漫游 · 100% 冲刺",
        titleEn = "Post-Game Free Roam",
        missionCountHint = "全图自由探索 · 55 单机奖杯",
        primaryRegions = LeonidaRegion.entries,
        protagonistNote = "全区域开放 · 查漏补缺冲刺白金",
        pointOfNoReturnWarning = null,
    ),
}

/**
 * 章节内推进细分阶段，用于区分“初入本章 / 中段展开 / 不可逆终局任务前夕”。
 */
enum class ChapterStage(val labelZh: String, val shortLabel: String) {
    EARLY("初入本章", "前期"),
    MID("中段推进", "中段"),
    POINT_OF_NO_RETURN("终局任务前夕", "跨章前"),
}

/**
 * 玩家当前精细主线进度，支持全序比较。
 */
data class StoryProgress(
    val chapter: StoryChapter = StoryChapter.CHAPTER_1,
    val stage: ChapterStage = ChapterStage.MID,
) : Comparable<StoryProgress> {
    val order: Int
        get() = chapter.ordinal * ChapterStage.entries.size + stage.ordinal

    override fun compareTo(other: StoryProgress): Int = order.compareTo(other.order)

    fun displayLabel(): String =
        if (chapter == StoryChapter.PROLOGUE || chapter == StoryChapter.POST_GAME) {
            chapter.shortTitle
        } else {
            "${chapter.shortTitle} · ${stage.shortLabel}"
        }
}

/**
 * 雷奥尼达六大地理区域（与矢量互动地图板块一一对应）。
 */
enum class LeonidaRegion(
    val nameZh: String,
    val nameEn: String,
    val tagline: String,
    val mapCenterX: Float,
    val mapCenterY: Float,
    val defaultZoom: Float,
) {
    LEONIDA_KEYS(
        nameZh = "雷奥尼达礁岛群",
        nameEn = "Leonida Keys",
        tagline = "热带群岛、沉船潜水、水上摩托与走私据点",
        mapCenterX = 0.45f,
        mapCenterY = 0.84f,
        defaultZoom = 2.4f,
    ),
    PORT_GELLHORN(
        nameZh = "盖尔霍恩港",
        nameEn = "Port Gellhorn",
        tagline = "西岸工业港区、计时赛道、地下格斗与货运抢劫",
        mapCenterX = 0.28f,
        mapCenterY = 0.42f,
        defaultZoom = 2.4f,
    ),
    GRASSRIVERS(
        nameZh = "草地河流湿地",
        nameEn = "Grassrivers",
        tagline = "广袤沼泽气垫船航道、鳄鱼狩猎与隐蔽乡野彩蛋",
        mapCenterX = 0.43f,
        mapCenterY = 0.66f,
        defaultZoom = 2.3f,
    ),
    AMBROSIA(
        nameZh = "安布罗西亚",
        nameEn = "Ambrosia",
        tagline = "内陆农田公路、泥地越野俱乐部与地下掩体秘密",
        mapCenterX = 0.50f,
        mapCenterY = 0.35f,
        defaultZoom = 2.3f,
    ),
    VICE_CITY(
        nameZh = "罪恶城",
        nameEn = "Vice City",
        tagline = "霓虹海滩、DJ 夜店、街头飙车、游乐场与高价值劫案",
        mapCenterX = 0.68f,
        mapCenterY = 0.53f,
        defaultZoom = 2.5f,
    ),
    MOUNT_KALAGA(
        nameZh = "卡拉加山国家公园",
        nameEn = "Mount Kalaga",
        tagline = "北部森林山脊、传奇动物狩猎、定点跳伞与静心冥想",
        mapCenterX = 0.48f,
        mapCenterY = 0.21f,
        defaultZoom = 2.3f,
    );

    val unlockChapter: StoryChapter
        get() = when (this) {
            LEONIDA_KEYS -> StoryChapter.CHAPTER_1
            PORT_GELLHORN -> StoryChapter.CHAPTER_2
            GRASSRIVERS -> StoryChapter.CHAPTER_2
            AMBROSIA -> StoryChapter.CHAPTER_3
            VICE_CITY -> StoryChapter.CHAPTER_3
            MOUNT_KALAGA -> StoryChapter.CHAPTER_4
        }
}

enum class ActivityCategory(val labelZh: String, val shortLabel: String) {
    MISSABLE("限时防漏", "防漏"),
    FUN_ACTIVITY("好玩活动", "好玩"),
    SIDE_MISSION("支线遭遇", "支线"),
    HEIST_GEAR("劫案与装备", "劫案/装备"),
    COLLECTIBLE("收集与彩蛋", "收集"),
}

enum class FunMood(val labelZh: String) {
    WATER_COAST("水上冲浪与潜水"),
    RACING_STUNT("竞速与特技"),
    SPORTS_FIGHT("运动与格斗"),
    NIGHTLIFE_CITY("夜生活与都市"),
    WILD_NATURE("野外狩猎与冥想"),
    THRILL_HEIST("抢劫与帮派清剿"),
}

enum class PlayableCharacter(val labelZh: String) {
    JASON("杰森"),
    LUCIA("露西娅"),
    EITHER("任意主角"),
    DUO("双人同行"),
}

enum class TimeOfDayHint(val labelZh: String) {
    ANYTIME("全时段"),
    DAYTIME("白天推荐"),
    SUNSET("黄昏最佳"),
    NIGHT("夜晚霓虹"),
}

enum class AvailabilityStatus(val labelZh: String) {
    URGENT_MISSABLE("跨章前必做"),
    AVAILABLE_NOW("当前可做"),
    EXPIRED_RISK("可能已错过"),
    LOCKED_FUTURE("后续解锁"),
}

/**
 * 单条结构化离线攻略与地图坐标条目。
 */
data class GuideEntry(
    val id: String,
    val title: String,
    val englishName: String,
    val region: LeonidaRegion,
    val category: ActivityCategory,
    val funMood: FunMood?,
    val unlockProgress: StoryProgress,
    val expireAfterProgress: StoryProgress? = null,
    val character: PlayableCharacter = PlayableCharacter.EITHER,
    val timeHint: TimeOfDayHint = TimeOfDayHint.ANYTIME,
    val funRating: Int = 4,
    val estimatedMinutes: Int = 10,
    val landmark: String,
    val mapX: Float,
    val mapY: Float,
    val summary: String,
    val spoilerSafeSummary: String = summary,
    val tips: List<String>,
    val reward: String,
    val trophyName: String? = null,
    val is100PercentRequired: Boolean = false,
)

/**
 * 黄金 10 槽手动存档法建议项（解决 GTA 6 无任务重玩/章节选择的痛点）。
 */
data class GoldenSaveSlot(
    val slotNumber: Int,
    val chapter: StoryChapter,
    val timingTitle: String,
    val reason: String,
)

enum class CompanionTab(val labelZh: String) {
    NOW("现在能做"),
    FUN("哪里好玩"),
    COLLECTIBLES("收集防漏"),
    REGIONS("区域导览"),
}

data class EvaluatedGuideEntry(
    val entry: GuideEntry,
    val status: AvailabilityStatus,
    val isCompleted: Boolean,
    val isPinned: Boolean,
    val urgencyNote: String?,
)

data class RegionProgressSummary(
    val region: LeonidaRegion,
    val isUnlocked: Boolean,
    val totalInRegion: Int,
    val availableNowCount: Int,
    val funSpotsCount: Int,
    val completedCount: Int,
    val urgentMissableCount: Int,
)

data class CategoryProgressSummary(
    val category: ActivityCategory,
    val completedCount: Int,
    val totalCount: Int,
    val unlockedCount: Int,
)
