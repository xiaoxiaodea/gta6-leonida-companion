package com.psp.gta6companion.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.CheckBoxDefaults
import com.pico.spatial.ui.design.Checkbox
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.LinearProgressDefaults
import com.pico.spatial.ui.design.LinearProgressIndicator
import com.pico.spatial.ui.design.NumberBadge
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SearchField
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentControlDefaults
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Switch
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.ToggleableChip
import com.pico.spatial.ui.design.containerCornerRadius
import com.pico.spatial.ui.design.itemContentPadding
import com.pico.spatial.ui.design.textStyle
import com.pico.spatial.ui.design.windows.TabBar
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.pico.spatial.ui.graphics.SpatialHoverStyle
import com.psp.gta6companion.R
import com.psp.gta6companion.engine.GuideFilterEngine
import com.psp.gta6companion.model.AvailabilityStatus
import com.psp.gta6companion.model.ChapterStage
import com.psp.gta6companion.model.CompanionTab
import com.psp.gta6companion.model.EvaluatedGuideEntry
import com.psp.gta6companion.model.FunMood
import com.psp.gta6companion.model.GoldenSaveSlot
import com.psp.gta6companion.model.GuideEntry
import com.psp.gta6companion.model.LeonidaRegion
import com.psp.gta6companion.model.RegionProgressSummary
import com.psp.gta6companion.model.StoryChapter
import com.psp.gta6companion.state.CompanionStore
import com.psp.gta6companion.state.CompanionUiState

/**
 * 原生 PICO OS 6 亮色毛玻璃伴游侧边栏主界面。
 * 导航采用原生空间外挂 TabBar，主窗体使用清透白磨砂卡片与高对比黑字层次。
 */
@Composable
fun SidekickScreen(
    store: CompanionStore,
    onToggleMapWindow: (Boolean) -> Unit,
    onLocateEntryOnMap: (GuideEntry) -> Unit,
    onFocusRegionOnMap: (LeonidaRegion) -> Unit,
) {
    val state by store.state.collectAsState()
    var progressDrawerOpen by remember { mutableStateOf(false) }
    var collectSubMode by remember { mutableIntStateOf(0) }

    TabBar {
        val destinations = listOf(
            Triple(CompanionTab.NOW, R.drawable.ic_nav_now, 0),
            Triple(CompanionTab.FUN, R.drawable.ic_nav_fun, 0),
            Triple(CompanionTab.COLLECTIBLES, R.drawable.ic_nav_collect, state.urgentMissablesRemaining),
            Triple(CompanionTab.REGIONS, R.drawable.ic_nav_region, 0),
        )
        destinations.forEach { (tab, iconRes, badgeCount) ->
            item(
                selected = state.activeTab == tab,
                onClick = { store.selectTab(tab) },
                modifier = Modifier.widthIn(min = 84.dp),
                mainContent = {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = tab.labelZh,
                        modifier = Modifier.size(22.dp),
                    )
                },
                badge = if (badgeCount > 0) {
                    { NumberBadge(number = badgeCount) }
                } else {
                    null
                },
                supportContent = { Text(tab.labelZh) },
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CompanionTopBar(
            state = state,
            progressDrawerOpen = progressDrawerOpen,
            onToggleProgressDrawer = { progressDrawerOpen = !progressDrawerOpen },
            onToggleMapWindow = { onToggleMapWindow(!state.isMapWindowOpen) },
        )

        LinearProgressIndicator(
            progress = { state.unlockedCompletionRatio },
            modifier = Modifier.fillMaxWidth(),
            colors = LinearProgressDefaults.linearProgressColors(
                backgroundColor = AppColors.progressTrack,
                indicatorColor = AppColors.coastalTeal,
            ),
        )

        AnimatedVisibility(
            visible = progressDrawerOpen,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(180)) + fadeOut(tween(140)),
        ) {
            ProgressSettingsDrawer(
                state = state,
                onStepChapter = store::stepChapter,
                onSelectChapter = store::selectChapter,
                onSelectStage = store::selectStage,
                onToggleSpoiler = store::toggleSpoilerShield,
                onToggleHideCompleted = store::toggleHideCompleted,
                onClose = { progressDrawerOpen = false },
            )
        }

        if (!progressDrawerOpen && state.urgentMissablesRemaining > 0 && state.activeTab != CompanionTab.COLLECTIBLES) {
            val slotNum = GuideFilterEngine.recommendedSaveSlotFor(state.progress.chapter)
            val stripShape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(stripShape)
                    .background(AppColors.amberTintBg)
                    .border(0.75.dp, AppColors.amberAccent.copy(alpha = 0.45f), stripShape)
                    .spatialHoverEffect(style = SpatialHoverStyle.Default)
                    .clickable { store.selectTab(CompanionTab.COLLECTIBLES) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(AppColors.amberAccent),
                )
                Text(
                    text = "跨章前有 ${state.urgentMissablesRemaining} 项防漏提醒 · 建议备份 Slot #$slotNum",
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "查看",
                    style = PicoTheme.typography.labelMedium,
                    color = AppColors.amberInk,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        AnimatedContent(
            targetState = state.activeTab,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            label = "companionTabContent",
        ) { tab ->
            when (tab) {
                CompanionTab.NOW -> NowTabPage(
                    state = state,
                    store = store,
                    onLocateOnMap = onLocateEntryOnMap,
                )

                CompanionTab.FUN -> FunTabPage(
                    state = state,
                    store = store,
                    onLocateOnMap = onLocateEntryOnMap,
                )

                CompanionTab.COLLECTIBLES -> CollectiblesTabPage(
                    state = state,
                    subMode = collectSubMode,
                    onSelectSubMode = { collectSubMode = it },
                    store = store,
                    onLocateOnMap = onLocateEntryOnMap,
                )

                CompanionTab.REGIONS -> RegionsTabPage(
                    summaries = state.regionSummaries,
                    onExploreRegion = { region ->
                        store.selectRegion(region)
                        store.selectTab(CompanionTab.NOW)
                    },
                    onFocusRegionOnMap = onFocusRegionOnMap,
                )
            }
        }
    }
}

@Composable
private fun CompanionTopBar(
    state: CompanionUiState,
    progressDrawerOpen: Boolean,
    onToggleProgressDrawer: () -> Unit,
    onToggleMapWindow: () -> Unit,
) {
    val pct = (state.unlockedCompletionRatio * 100).toInt()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val pillShape = RoundedCornerShape(14.dp)
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(pillShape)
                .background(if (progressDrawerOpen) AppColors.sidekickCardExpanded else AppColors.sidekickPill)
                .border(0.75.dp, AppColors.sidekickHairline, pillShape)
                .spatialHoverEffect(style = SpatialHoverStyle.Default)
                .clickable(onClick = onToggleProgressDrawer)
                .semantics { contentDescription = "当前进度${state.progress.displayLabel()}，点击切换章节与筛选偏好" }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        if (state.urgentMissablesRemaining > 0) AppColors.amberAccent else AppColors.coastalTeal,
                    ),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.progress.chapter.titleZh,
                    style = PicoTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PicoTheme.colorScheme.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${state.progress.displayLabel()} · 已完成 $pct% · ${if (state.spoilerShieldEnabled) "防剧透" else "全章节"}",
                    style = PicoTheme.typography.bodyTiny,
                    color = PicoTheme.colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = if (progressDrawerOpen) "收起" else "切换",
                style = PicoTheme.typography.labelMedium,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        }

        Spacer(Modifier.width(12.dp))

        Button(
            onClick = onToggleMapWindow,
            size = ButtonDefaults.Regular,
            colors = if (state.isMapWindowOpen) {
                ButtonDefaults.buttonColors()
            } else {
                ButtonDefaults.buttonColors(
                    containerColor = AppColors.sunsetRose,
                    contentColor = Color.White,
                )
            },
            modifier = Modifier.semantics {
                contentDescription = if (state.isMapWindowOpen) "关闭雷奥尼达互动地图窗口" else "弹出独立雷奥尼达互动地图窗口"
            },
        ) {
            Text(
                text = if (state.isMapWindowOpen) "收起地图" else "雷奥尼达地图",
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ProgressSettingsDrawer(
    state: CompanionUiState,
    onStepChapter: (Int) -> Unit,
    onSelectChapter: (StoryChapter) -> Unit,
    onSelectStage: (ChapterStage) -> Unit,
    onToggleSpoiler: (Boolean) -> Unit,
    onToggleHideCompleted: (Boolean) -> Unit,
    onClose: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val chapter = state.progress.chapter
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppColors.sidekickCardExpanded)
            .border(0.75.dp, AppColors.sidekickHairline, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "当前主线进度",
                    style = PicoTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = PicoTheme.colorScheme.labelPrimary,
                )
                Text(
                    text = "${chapter.protagonistNote} · ${chapter.missionCountHint}",
                    style = PicoTheme.typography.bodyTiny,
                    color = PicoTheme.colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { onStepChapter(-1) },
                    enabled = chapter.ordinal > 0,
                    size = ButtonDefaults.Small,
                ) { Text("上章") }
                Button(
                    onClick = { onStepChapter(1) },
                    enabled = chapter.ordinal < StoryChapter.entries.lastIndex,
                    size = ButtonDefaults.Small,
                ) { Text("下章") }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(StoryChapter.entries) { ch ->
                ToggleableChip(
                    label = { Text(ch.shortTitle) },
                    isToggleOn = ch == chapter,
                    onClick = { onSelectChapter(ch) },
                )
            }
        }

        if (chapter != StoryChapter.PROLOGUE && chapter != StoryChapter.POST_GAME) {
            val segSize = SegmentControlDefaults.Small
            SegmentControl(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(segSize.height),
                cornerRadius = segSize.containerCornerRadius(),
            ) {
                ChapterStage.entries.forEach { st ->
                    SegmentItem(
                        selected = state.progress.stage == st,
                        onClick = { onSelectStage(st) },
                        title = { Text(st.labelZh) },
                        contentPadding = segSize.itemContentPadding(),
                        textStyle = segSize.textStyle(),
                    )
                }
            }
        }

        chapter.pointOfNoReturnWarning?.let { warning ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppColors.amberTintBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(AppColors.amberAccent),
                )
                Text(
                    text = warning,
                    style = PicoTheme.typography.bodyTiny,
                    color = PicoTheme.colorScheme.labelPrimary,
                )
            }
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Switch(
                    checked = state.spoilerShieldEnabled,
                    onCheckedChange = onToggleSpoiler,
                    modifier = Modifier.semantics { contentDescription = "防剧透锁" },
                )
                Text("防剧透锁", style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelPrimary)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Switch(
                    checked = state.hideCompleted,
                    onCheckedChange = onToggleHideCompleted,
                    modifier = Modifier.semantics { contentDescription = "隐藏已完成" },
                )
                Text("隐藏已完成", style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelPrimary)
            }
            Button(onClick = onClose, size = ButtonDefaults.Small) {
                Text("完成")
            }
        }
    }
}

@Composable
private fun NowTabPage(
    state: CompanionUiState,
    store: CompanionStore,
    onLocateOnMap: (GuideEntry) -> Unit,
) {
    val unlockedRegions = LeonidaRegion.entries.filter {
        !state.spoilerShieldEnabled || GuideFilterEngine.isRegionUnlocked(it, state.progress)
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SearchField(
            value = state.searchQuery,
            onValueChange = store::updateSearchQuery,
            onSearch = store::updateSearchQuery,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "搜索当前可做的任务、地点、奖杯或武器...",
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            },
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ToggleableChip(
                    label = { Text("全部区域") },
                    isToggleOn = state.selectedRegion == null && !state.onlyPinned,
                    onClick = {
                        store.selectRegion(null)
                        if (state.onlyPinned) store.toggleOnlyPinned(false)
                    },
                )
            }
            if (state.pinnedIds.isNotEmpty()) {
                item {
                    ToggleableChip(
                        label = { Text("已钉选 (${state.pinnedIds.size})") },
                        isToggleOn = state.onlyPinned,
                        onClick = { store.toggleOnlyPinned(!state.onlyPinned) },
                    )
                }
            }
            items(unlockedRegions) { region ->
                ToggleableChip(
                    label = { Text(region.nameZh) },
                    isToggleOn = state.selectedRegion == region,
                    onClick = { store.selectRegion(region) },
                )
            }
        }

        GuideCardList(
            items = state.filteredNowEntries,
            state = state,
            emptyHint = "当前进度和筛选条件下没有更多待办项。可点击顶部进度胶囊切换章节，或关闭「隐藏已完成」。",
            store = store,
            onLocateOnMap = onLocateOnMap,
        )
    }
}

@Composable
private fun FunTabPage(
    state: CompanionUiState,
    store: CompanionStore,
    onLocateOnMap: (GuideEntry) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "按心情挑一个现在就能去玩的地方",
            style = PicoTheme.typography.bodySmall,
            color = PicoTheme.colorScheme.labelSecondary,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ToggleableChip(
                    label = { Text("全部好玩") },
                    isToggleOn = state.selectedMood == null,
                    onClick = { store.selectMood(null) },
                )
            }
            items(FunMood.entries) { mood ->
                ToggleableChip(
                    label = { Text(mood.labelZh) },
                    isToggleOn = state.selectedMood == mood,
                    onClick = { store.selectMood(mood) },
                )
            }
        }
        GuideCardList(
            items = state.filteredFunEntries,
            state = state,
            emptyHint = "当前章节进度下暂无该玩法点位，推进主线解锁罪恶城或卡拉加山后将自动开放。",
            store = store,
            onLocateOnMap = onLocateOnMap,
        )
    }
}

@Composable
private fun CollectiblesTabPage(
    state: CompanionUiState,
    subMode: Int,
    onSelectSubMode: (Int) -> Unit,
    store: CompanionStore,
    onLocateOnMap: (GuideEntry) -> Unit,
) {
    val segSize = SegmentControlDefaults.Regular
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SegmentControl(
            modifier = Modifier
                .fillMaxWidth()
                .height(segSize.height),
            cornerRadius = segSize.containerCornerRadius(),
        ) {
            listOf(
                "防漏与收集 (${state.filteredCollectibleAndMissableEntries.size})",
                "黄金 10 槽存档 (${state.backedUpSaveSlots.size}/10)",
            ).forEachIndexed { idx, label ->
                SegmentItem(
                    selected = subMode == idx,
                    onClick = { onSelectSubMode(idx) },
                    title = { Text(label) },
                    contentPadding = segSize.itemContentPadding(),
                    textStyle = segSize.textStyle(),
                )
            }
        }

        if (subMode == 0) {
            GuideCardList(
                items = state.filteredCollectibleAndMissableEntries,
                state = state,
                emptyHint = "当前进度范围内没有剩余未处理的防漏或收集项。",
                store = store,
                onLocateOnMap = onLocateOnMap,
            )
        } else {
            GoldenSaveSlotsList(
                slots = state.goldenSaveSlots,
                backedUpSlots = state.backedUpSaveSlots,
                currentChapter = state.progress.chapter,
                onToggleSlot = store::toggleSaveSlotBackedUp,
            )
        }
    }
}

@Composable
private fun GoldenSaveSlotsList(
    slots: List<GoldenSaveSlot>,
    backedUpSlots: Set<Int>,
    currentChapter: StoryChapter,
    onToggleSlot: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            Text(
                text = "《GTA 6》无主线重玩与章节选择，建议按章保留以下 10 个固定手动存档槽。",
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        }
        items(slots, key = { it.slotNumber }) { slot ->
            val saved = slot.slotNumber in backedUpSlots
            val isCurrent = slot.chapter == currentChapter
            val shape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(if (isCurrent) AppColors.sidekickCardExpanded else AppColors.sidekickCard)
                    .border(
                        width = if (isCurrent) 1.dp else 0.75.dp,
                        color = if (isCurrent) AppColors.amberAccent.copy(alpha = 0.7f) else AppColors.sidekickHairline,
                        shape = shape,
                    )
                    .spatialHoverEffect(style = SpatialHoverStyle.Default)
                    .clickable(role = Role.Checkbox) { onToggleSlot(slot.slotNumber) }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = saved,
                    onCheckedChange = { onToggleSlot(slot.slotNumber) },
                    colors = CheckBoxDefaults.checkboxColors(
                        backgroundColor = AppColors.coastalTeal,
                        contentColor = Color.White,
                        borderColor = AppColors.checkboxBorder,
                    ),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = slot.timingTitle,
                        style = PicoTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = PicoTheme.colorScheme.labelPrimary,
                    )
                    Text(
                        text = slot.reason,
                        style = PicoTheme.typography.bodySmall,
                        color = PicoTheme.colorScheme.labelSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun RegionsTabPage(
    summaries: List<RegionProgressSummary>,
    onExploreRegion: (LeonidaRegion) -> Unit,
    onFocusRegionOnMap: (LeonidaRegion) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        items(summaries, key = { it.region.name }) { summary ->
            val shape = RoundedCornerShape(16.dp)
            val dotColor = AppColors.regionDotColor(summary.region)
            val ratio = if (summary.totalInRegion == 0) 0f else {
                summary.completedCount.toFloat() / summary.totalInRegion.toFloat()
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(AppColors.sidekickCard)
                    .border(0.75.dp, AppColors.sidekickHairline, shape)
                    .graphicsLayer(alpha = if (summary.isUnlocked) 1f else 0.65f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                        Text(
                            text = summary.region.nameZh,
                            style = PicoTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = PicoTheme.colorScheme.labelPrimary,
                        )
                        Text(
                            text = summary.region.nameEn,
                            style = PicoTheme.typography.bodyTiny,
                            color = PicoTheme.colorScheme.labelTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = if (summary.isUnlocked) "${summary.completedCount}/${summary.totalInRegion}" else "${summary.region.unlockChapter.shortTitle}解锁",
                        style = PicoTheme.typography.labelMedium,
                        color = PicoTheme.colorScheme.labelSecondary,
                    )
                }

                Text(
                    text = summary.region.tagline,
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                )

                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier.fillMaxWidth(),
                    colors = LinearProgressDefaults.linearProgressColors(
                        backgroundColor = AppColors.progressTrack,
                        indicatorColor = dotColor,
                    ),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buildString {
                            append("可做 ${summary.availableNowCount} · 好玩 ${summary.funSpotsCount}")
                            if (summary.urgentMissableCount > 0) {
                                append(" · 防漏 ${summary.urgentMissableCount}")
                            }
                        },
                        style = PicoTheme.typography.bodyTiny,
                        color = if (summary.urgentMissableCount > 0) AppColors.amberInk else PicoTheme.colorScheme.labelTertiary,
                        fontWeight = if (summary.urgentMissableCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onExploreRegion(summary.region) },
                            enabled = summary.isUnlocked,
                            size = ButtonDefaults.Small,
                        ) { Text("看攻略") }
                        Button(
                            onClick = { onFocusRegionOnMap(summary.region) },
                            size = ButtonDefaults.Small,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.sunsetRose,
                                contentColor = Color.White,
                            ),
                        ) { Text("地图定位") }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideCardList(
    items: List<EvaluatedGuideEntry>,
    state: CompanionUiState,
    emptyHint: String,
    store: CompanionStore,
    onLocateOnMap: (GuideEntry) -> Unit,
) {
    if (items.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AppColors.sidekickCard)
                .padding(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = emptyHint,
                style = PicoTheme.typography.bodyMediumMultiline,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        items(items, key = { it.entry.id }) { evaluated ->
            EditorialGuideCard(
                evaluated = evaluated,
                expanded = state.selectedEntryId == evaluated.entry.id,
                spoilerShieldEnabled = state.spoilerShieldEnabled,
                progress = state.progress,
                onClick = {
                    store.selectEntry(
                        if (state.selectedEntryId == evaluated.entry.id) null else evaluated.entry.id,
                    )
                },
                onToggleCompleted = { store.toggleCompleted(evaluated.entry.id) },
                onTogglePinned = { store.togglePinned(evaluated.entry.id) },
                onLocateOnMap = { onLocateOnMap(evaluated.entry) },
            )
        }
    }
}

@Composable
private fun EditorialGuideCard(
    evaluated: EvaluatedGuideEntry,
    expanded: Boolean,
    spoilerShieldEnabled: Boolean,
    progress: com.psp.gta6companion.model.StoryProgress,
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit,
    onTogglePinned: () -> Unit,
    onLocateOnMap: () -> Unit,
) {
    val entry = evaluated.entry
    val dotColor = AppColors.categoryDotColor(entry.category)
    val isUrgent = !evaluated.isCompleted && evaluated.status == AvailabilityStatus.URGENT_MISSABLE
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (expanded) AppColors.sidekickCardExpanded else AppColors.sidekickCard)
            .drawBehind {
                if (isUrgent) {
                    drawRect(
                        color = AppColors.amberAccent,
                        size = Size(width = 3.5.dp.toPx(), height = size.height),
                    )
                }
            }
            .border(
                width = 0.75.dp,
                color = when {
                    expanded -> Color(0x38000000)
                    isUrgent -> AppColors.amberAccent.copy(alpha = 0.50f)
                    else -> AppColors.sidekickHairline
                },
                shape = shape,
            )
            .graphicsLayer(alpha = if (evaluated.isCompleted) 0.56f else 1f)
            .spatialHoverEffect(style = SpatialHoverStyle.Default)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Checkbox(
                checked = evaluated.isCompleted,
                onCheckedChange = { onToggleCompleted() },
                modifier = Modifier.semantics {
                    contentDescription = "标记${entry.title}为${if (evaluated.isCompleted) "未完成" else "已完成"}"
                },
                colors = CheckBoxDefaults.checkboxColors(
                    backgroundColor = AppColors.coastalTeal,
                    contentColor = Color.White,
                    borderColor = AppColors.checkboxBorder,
                ),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                        )
                        Text(
                            text = "${entry.category.shortLabel} · ${entry.region.nameZh} · ${entry.timeHint.labelZh}",
                            style = PicoTheme.typography.bodyTiny,
                            color = PicoTheme.colorScheme.labelSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val rightMeta = when {
                        isUrgent -> "跨章前必做"
                        evaluated.isPinned -> "已钉选"
                        evaluated.status == AvailabilityStatus.EXPIRED_RISK -> "可能错过"
                        else -> "约 ${entry.estimatedMinutes} 分钟"
                    }
                    Text(
                        text = rightMeta,
                        style = PicoTheme.typography.bodyTiny,
                        color = when {
                            isUrgent -> AppColors.amberInk
                            evaluated.isPinned -> AppColors.sunsetRose
                            else -> PicoTheme.colorScheme.labelTertiary
                        },
                        fontWeight = if (isUrgent || evaluated.isPinned) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }

                Text(
                    text = entry.title,
                    style = PicoTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PicoTheme.colorScheme.labelPrimary,
                    maxLines = if (expanded) 3 else 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = GuideFilterEngine.displaySummary(entry, spoilerShieldEnabled, progress),
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                    maxLines = if (expanded) 8 else 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(200)) + fadeIn(tween(160)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(120)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HorizontalDivider()

                evaluated.urgencyNote?.let { note ->
                    Text(
                        text = note,
                        style = PicoTheme.typography.bodySmall,
                        color = AppColors.amberInk,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Text(
                    text = "地标：${entry.landmark}  ·  推荐角色：${entry.character.labelZh}",
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelPrimary,
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    entry.tips.forEachIndexed { idx, tip ->
                        Text(
                            text = "${idx + 1}. $tip",
                            style = PicoTheme.typography.bodySmall,
                            color = PicoTheme.colorScheme.labelSecondary,
                        )
                    }
                }

                Text(
                    text = buildString {
                        append("奖励：")
                        append(entry.reward)
                        if (!entry.trophyName.isNullOrBlank()) {
                            append("  ·  奖杯《${entry.trophyName}》")
                        }
                    },
                    style = PicoTheme.typography.bodyTiny,
                    color = PicoTheme.colorScheme.labelTertiary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onLocateOnMap,
                        size = ButtonDefaults.Small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.sunsetRose,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text("在地图定位", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onTogglePinned,
                        size = ButtonDefaults.Small,
                    ) {
                        Text(if (evaluated.isPinned) "取消钉选" else "钉选本次游玩")
                    }
                }
            }
        }
    }
}
