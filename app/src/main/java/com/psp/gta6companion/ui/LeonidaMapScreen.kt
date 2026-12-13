package com.psp.gta6companion.ui

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Switch
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.ToggleableChip
import com.psp.gta6companion.engine.GuideFilterEngine
import com.psp.gta6companion.model.ActivityCategory
import com.psp.gta6companion.model.AvailabilityStatus
import com.psp.gta6companion.model.EvaluatedGuideEntry
import com.psp.gta6companion.model.LeonidaRegion
import com.psp.gta6companion.state.CompanionStore
import com.psp.gta6companion.state.MapVisualStyle
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 全出血真实高清无文字雷奥尼达地图（日/夜双底图热切）。
 * 所有悬浮控制栏、图层抽屉、缩放胶囊与点位详情卡均使用与 PicoTheme 完美匹配的
 * 亮色珍珠磨砂玻璃（#F4F7FC），彻底消除深底黑字与低对比问题。
 */
@Composable
fun LeonidaMapScreen(
    store: CompanionStore,
    onCloseWindow: () -> Unit,
) {
    val context = LocalContext.current
    val state by store.state.collectAsState()

    var mapBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var zoom by remember { mutableFloatStateOf(1.45f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var showFilters by remember { mutableStateOf(false) }
    var didInitialFocus by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        store.markMapWindowOpen(true)
        onDispose { store.markMapWindowOpen(false) }
    }

    LaunchedEffect(state.mapVisualStyle) {
        val decoded = withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open(state.mapVisualStyle.assetPath).use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
        if (decoded != null) {
            mapBitmap = decoded
        }
    }

    val bmpW = (mapBitmap?.width ?: 2840).toFloat()
    val bmpH = (mapBitmap?.height ?: 3530).toFloat()

    LaunchedEffect(canvasSize, mapBitmap) {
        if (!didInitialFocus && canvasSize.width > 0 && canvasSize.height > 0 && mapBitmap != null) {
            didInitialFocus = true
            val focusRegion = state.progress.chapter.primaryRegions.firstOrNull() ?: LeonidaRegion.LEONIDA_KEYS
            val targetZoom = 1.65f
            zoom = targetZoom
            panOffset = computePanForNormTarget(
                normX = focusRegion.mapCenterX,
                normY = focusRegion.mapCenterY,
                canvasW = canvasSize.width.toFloat(),
                canvasH = canvasSize.height.toFloat(),
                imgW = bmpW,
                imgH = bmpH,
                zoom = targetZoom,
            )
        }
    }

    LaunchedEffect(state.mapViewportFocus.requestNonce, canvasSize) {
        if (canvasSize.width > 0 && canvasSize.height > 0 && state.mapViewportFocus.requestNonce > 0) {
            val f = state.mapViewportFocus
            val targetZoom = f.zoom.coerceIn(0.95f, 4.2f)
            zoom = targetZoom
            panOffset = if (targetZoom <= 1.05f) {
                Offset.Zero
            } else {
                computePanForNormTarget(
                    normX = f.targetX,
                    normY = f.targetY,
                    canvasW = canvasSize.width.toFloat(),
                    canvasH = canvasSize.height.toFloat(),
                    imgW = bmpW,
                    imgH = bmpH,
                    zoom = targetZoom,
                )
            }
        }
    }

    val visibleEntries = state.visibleMapEntries
    val selectedEval = state.selectedEntry
    val oceanBg = if (state.mapVisualStyle == MapVisualStyle.NIGHT) AppColors.oceanNight else AppColors.oceanDay

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(oceanBg)
            .onSizeChanged { canvasSize = it }
            .pointerInput(bmpW, bmpH) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    val nextZoom = (zoom * gestureZoom).coerceIn(0.95f, 4.2f)
                    zoom = nextZoom
                    panOffset = clampMapPan(
                        raw = panOffset + pan,
                        zoom = nextZoom,
                        canvasW = size.width.toFloat(),
                        canvasH = size.height.toFloat(),
                        imgW = bmpW,
                        imgH = bmpH,
                    )
                }
            }
            .pointerInput(visibleEntries, zoom, panOffset, canvasSize, bmpW, bmpH) {
                detectTapGestures { tapPos ->
                    val w = canvasSize.width.toFloat()
                    val h = canvasSize.height.toFloat()
                    if (w <= 0f || h <= 0f) return@detectTapGestures
                    var nearest: EvaluatedGuideEntry? = null
                    var bestDist = 44f
                    for (item in visibleEntries) {
                        val pinPos = mapNormToScreen(
                            normX = item.entry.mapX,
                            normY = item.entry.mapY,
                            canvasW = w,
                            canvasH = h,
                            imgW = bmpW,
                            imgH = bmpH,
                            zoom = zoom,
                            pan = panOffset,
                        )
                        val dist = hypot(tapPos.x - pinPos.x, tapPos.y - pinPos.y)
                        if (dist < bestDist) {
                            bestDist = dist
                            nearest = item
                        }
                    }
                    store.selectEntry(nearest?.entry?.id)
                }
            },
    ) {
        // 1. 全出血真实高清雷奥尼达地图 + 坐标针
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics {
                    contentDescription = "真实高清无文字雷奥尼达互动地图，支持拖拽、双指缩放与点击点位查看攻略"
                },
        ) {
            val w = size.width
            val h = size.height
            val bmp = mapBitmap
            if (bmp != null) {
                val rect = computeTransformedImageRect(w, h, bmpW, bmpH, zoom, panOffset)
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(rect.left.roundToInt(), rect.top.roundToInt()),
                    dstSize = IntSize(rect.width.roundToInt().coerceAtLeast(1), rect.height.roundToInt().coerceAtLeast(1)),
                )
            }

            var selectedItem: EvaluatedGuideEntry? = null
            visibleEntries.forEach { evaluated ->
                if (evaluated.entry.id == state.selectedEntryId) {
                    selectedItem = evaluated
                } else {
                    drawRealMapPin(
                        evaluated = evaluated,
                        isSelected = false,
                        w = w,
                        h = h,
                        imgW = bmpW,
                        imgH = bmpH,
                        zoom = zoom,
                        pan = panOffset,
                    )
                }
            }
            selectedItem?.let {
                drawRealMapPin(
                    evaluated = it,
                    isSelected = true,
                    w = w,
                    h = h,
                    imgW = bmpW,
                    imgH = bmpH,
                    zoom = zoom,
                    pan = panOffset,
                )
            }
        }

        // 2. 顶部悬浮亮色珍珠毛玻璃 HUD（所有黑字、ToggleableChip 与深色按钮均保持极高清晰度）
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            val barShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(barShape)
                    .background(AppColors.mapHudGlass)
                    .border(1.dp, AppColors.mapHudBorder, barShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = state.progress.displayLabel(),
                    style = PicoTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = PicoTheme.colorScheme.labelPrimary,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .size(width = 1.dp, height = 18.dp)
                        .background(PicoTheme.colorScheme.dividerLine),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        ToggleableChip(
                            label = { Text("全图") },
                            isToggleOn = zoom <= 1.08f,
                            onClick = {
                                zoom = 1.0f
                                panOffset = Offset.Zero
                                store.resetMapViewport()
                            },
                        )
                    }
                    items(LeonidaRegion.entries) { region ->
                        val unlocked = !state.spoilerShieldEnabled ||
                            GuideFilterEngine.isRegionUnlocked(region, state.progress)
                        ToggleableChip(
                            label = { Text(if (unlocked) region.nameZh else "${region.nameZh}·锁") },
                            isToggleOn = false,
                            onClick = { store.focusRegionOnMap(region) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .clip(barShape)
                    .background(AppColors.mapHudGlass)
                    .border(1.dp, AppColors.mapHudBorder, barShape)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = {
                        val next = if (state.mapVisualStyle == MapVisualStyle.NIGHT) {
                            MapVisualStyle.DAY
                        } else {
                            MapVisualStyle.NIGHT
                        }
                        store.selectMapStyle(next)
                    },
                    size = ButtonDefaults.Small,
                    modifier = Modifier.semantics { contentDescription = "切换日间或夜间官方地图底图" },
                ) {
                    Text(if (state.mapVisualStyle == MapVisualStyle.NIGHT) "切日间" else "切夜间")
                }
                Button(
                    onClick = { showFilters = !showFilters },
                    size = ButtonDefaults.Small,
                    colors = if (showFilters) {
                        ButtonDefaults.buttonColors(
                            containerColor = AppColors.sunsetRose,
                            contentColor = Color.White,
                        )
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                ) {
                    Text("图层 (${visibleEntries.size})")
                }
                Button(
                    onClick = onCloseWindow,
                    size = ButtonDefaults.Small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.mapHudSubtleButton,
                        contentColor = PicoTheme.colorScheme.labelPrimary,
                    ),
                ) {
                    Text("关闭")
                }
            }
        }

        // 3. 亮色珍珠玻璃图层筛选面板
        AnimatedVisibility(
            visible = showFilters,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 78.dp, end = 16.dp),
        ) {
            val shape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .widthIn(min = 248.dp, max = 300.dp)
                    .clip(shape)
                    .background(AppColors.mapHudGlass)
                    .border(1.dp, AppColors.mapHudBorder, shape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "显示图层",
                    style = PicoTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PicoTheme.colorScheme.labelPrimary,
                )
                ActivityCategory.entries.forEach { cat ->
                    val enabled = cat in state.mapEnabledCategories
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.categoryDotColor(cat)),
                            )
                            Text(
                                text = cat.labelZh,
                                style = PicoTheme.typography.bodySmall,
                                color = PicoTheme.colorScheme.labelPrimary,
                            )
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { store.toggleMapCategory(cat) },
                            modifier = Modifier.semantics { contentDescription = "图层${cat.labelZh}" },
                        )
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "隐藏已完成",
                        style = PicoTheme.typography.bodySmall,
                        color = PicoTheme.colorScheme.labelSecondary,
                    )
                    Switch(
                        checked = state.hideCompleted,
                        onCheckedChange = store::toggleHideCompleted,
                    )
                }
            }
        }

        // 4. 右下角亮色珍珠玻璃缩放胶囊
        val zoomShape = RoundedCornerShape(16.dp)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .clip(zoomShape)
                .background(AppColors.mapHudGlass)
                .border(1.dp, AppColors.mapHudBorder, zoomShape)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(
                onClick = {
                    val next = (zoom * 1.3f).coerceAtMost(4.2f)
                    zoom = next
                    panOffset = clampMapPan(panOffset, next, canvasSize.width.toFloat(), canvasSize.height.toFloat(), bmpW, bmpH)
                },
                size = ButtonDefaults.Small,
                modifier = Modifier.semantics { contentDescription = "放大地图" },
            ) { Text("＋") }
            Button(
                onClick = {
                    val next = (zoom / 1.3f).coerceAtLeast(0.95f)
                    zoom = next
                    panOffset = clampMapPan(panOffset, next, canvasSize.width.toFloat(), canvasSize.height.toFloat(), bmpW, bmpH)
                },
                size = ButtonDefaults.Small,
                modifier = Modifier.semantics { contentDescription = "缩小地图" },
            ) { Text("－") }
        }

        // 5. 左下角亮色珍珠玻璃点位详情卡
        AnimatedVisibility(
            visible = selectedEval != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .widthIn(min = 340.dp, max = 460.dp),
        ) {
            selectedEval?.let { eval ->
                MapPinInspectorCard(
                    evaluated = eval,
                    spoilerShieldEnabled = state.spoilerShieldEnabled,
                    progress = state.progress,
                    onToggleCompleted = { store.toggleCompleted(eval.entry.id) },
                    onTogglePinned = { store.togglePinned(eval.entry.id) },
                    onDismiss = { store.selectEntry(null) },
                )
            }
        }
    }
}

@Composable
private fun MapPinInspectorCard(
    evaluated: EvaluatedGuideEntry,
    spoilerShieldEnabled: Boolean,
    progress: com.psp.gta6companion.model.StoryProgress,
    onToggleCompleted: () -> Unit,
    onTogglePinned: () -> Unit,
    onDismiss: () -> Unit,
) {
    val entry = evaluated.entry
    val dotColor = AppColors.categoryDotColor(entry.category)
    val isUrgent = !evaluated.isCompleted && evaluated.status == AvailabilityStatus.URGENT_MISSABLE
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppColors.mapHudGlass)
            .border(1.dp, AppColors.mapHudBorder, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
                Text(
                    text = "${entry.category.labelZh} · ${entry.region.nameZh}",
                    style = PicoTheme.typography.bodyTiny,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
                if (isUrgent) {
                    Text(
                        text = "· 跨章前必做",
                        style = PicoTheme.typography.bodyTiny,
                        color = AppColors.amberInk,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Button(
                onClick = onDismiss,
                size = ButtonDefaults.Small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.mapHudSubtleButton,
                    contentColor = PicoTheme.colorScheme.labelPrimary,
                ),
            ) {
                Text("收起")
            }
        }

        Text(
            text = entry.title,
            style = PicoTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PicoTheme.colorScheme.labelPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = "${entry.landmark} · ${entry.timeHint.labelZh} · ${entry.character.labelZh}",
            style = PicoTheme.typography.bodyTiny,
            color = PicoTheme.colorScheme.labelTertiary,
        )

        Text(
            text = GuideFilterEngine.displaySummary(entry, spoilerShieldEnabled, progress),
            style = PicoTheme.typography.bodySmall,
            color = PicoTheme.colorScheme.labelPrimary,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )

        entry.tips.firstOrNull()?.let { tip ->
            Text(
                text = "提示：$tip",
                style = PicoTheme.typography.bodyTiny,
                color = PicoTheme.colorScheme.labelSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onToggleCompleted,
                size = ButtonDefaults.Small,
                colors = if (evaluated.isCompleted) {
                    ButtonDefaults.buttonColors(
                        containerColor = AppColors.mapHudSubtleButton,
                        contentColor = PicoTheme.colorScheme.labelPrimary,
                    )
                } else {
                    ButtonDefaults.buttonColors(
                        containerColor = AppColors.coastalTeal,
                        contentColor = Color.White,
                    )
                },
            ) {
                Text(if (evaluated.isCompleted) "已完成（撤销）" else "标记完成", fontWeight = FontWeight.SemiBold)
            }
            Button(onClick = onTogglePinned, size = ButtonDefaults.Small) {
                Text(if (evaluated.isPinned) "取消钉选" else "钉选目标")
            }
        }
    }
}

private data class TransformedRect(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
)

private fun computeTransformedImageRect(
    canvasW: Float,
    canvasH: Float,
    imgW: Float,
    imgH: Float,
    zoom: Float,
    pan: Offset,
): TransformedRect {
    val fitScale = minOf(canvasW / imgW, canvasH / imgH)
    val scaledW = imgW * fitScale * zoom
    val scaledH = imgH * fitScale * zoom
    val left = (canvasW - scaledW) * 0.5f + pan.x
    val top = (canvasH - scaledH) * 0.5f + pan.y
    return TransformedRect(left, top, scaledW, scaledH)
}

private fun mapNormToScreen(
    normX: Float,
    normY: Float,
    canvasW: Float,
    canvasH: Float,
    imgW: Float,
    imgH: Float,
    zoom: Float,
    pan: Offset,
): Offset {
    val rect = computeTransformedImageRect(canvasW, canvasH, imgW, imgH, zoom, pan)
    return Offset(
        x = rect.left + normX * rect.width,
        y = rect.top + normY * rect.height,
    )
}

private fun computePanForNormTarget(
    normX: Float,
    normY: Float,
    canvasW: Float,
    canvasH: Float,
    imgW: Float,
    imgH: Float,
    zoom: Float,
): Offset {
    val fitScale = minOf(canvasW / imgW, canvasH / imgH)
    val scaledW = imgW * fitScale * zoom
    val scaledH = imgH * fitScale * zoom
    val desiredPanX = (0.5f - normX) * scaledW
    val desiredPanY = (0.5f - normY) * scaledH
    return clampMapPan(Offset(desiredPanX, desiredPanY), zoom, canvasW, canvasH, imgW, imgH)
}

private fun clampMapPan(
    raw: Offset,
    zoom: Float,
    canvasW: Float,
    canvasH: Float,
    imgW: Float,
    imgH: Float,
): Offset {
    val fitScale = minOf(canvasW / imgW, canvasH / imgH)
    val scaledW = imgW * fitScale * zoom
    val scaledH = imgH * fitScale * zoom
    val maxX = ((scaledW - canvasW * 0.45f) * 0.5f).coerceAtLeast(canvasW * 0.18f)
    val maxY = ((scaledH - canvasH * 0.45f) * 0.5f).coerceAtLeast(canvasH * 0.18f)
    return Offset(
        x = raw.x.coerceIn(-maxX, maxX),
        y = raw.y.coerceIn(-maxY, maxY),
    )
}

private fun DrawScope.drawRealMapPin(
    evaluated: EvaluatedGuideEntry,
    isSelected: Boolean,
    w: Float,
    h: Float,
    imgW: Float,
    imgH: Float,
    zoom: Float,
    pan: Offset,
) {
    val center = mapNormToScreen(evaluated.entry.mapX, evaluated.entry.mapY, w, h, imgW, imgH, zoom, pan)
    if (center.x < -30f || center.x > w + 30f || center.y < -30f || center.y > h + 30f) return

    val baseColor = AppColors.categoryDotColor(evaluated.entry.category)
    val isUrgent = !evaluated.isCompleted && evaluated.status == AvailabilityStatus.URGENT_MISSABLE
    val radius = when {
        isSelected -> 13.5f
        isUrgent -> 10.5f
        evaluated.isPinned -> 10.0f
        evaluated.isCompleted -> 7.0f
        else -> 9.0f
    }

    drawCircle(
        color = Color.Black.copy(alpha = 0.48f),
        radius = radius + 3.0f,
        center = Offset(center.x, center.y + 2.0f),
    )

    if (isSelected) {
        drawCircle(
            color = AppColors.sunsetRose.copy(alpha = 0.28f),
            radius = radius + 12f,
            center = center,
        )
        drawCircle(
            color = AppColors.sunsetRose,
            radius = radius + 5f,
            center = center,
            style = Stroke(width = 2.6f),
        )
    } else if (isUrgent) {
        drawCircle(
            color = AppColors.amberAccent.copy(alpha = 0.28f),
            radius = radius + 7.5f,
            center = center,
        )
    }

    drawCircle(
        color = if (evaluated.isCompleted) baseColor.copy(alpha = 0.48f) else baseColor,
        radius = radius,
        center = center,
    )
    drawCircle(
        color = Color.White.copy(alpha = if (evaluated.isCompleted) 0.60f else 0.98f),
        radius = radius,
        center = center,
        style = Stroke(width = if (isSelected) 3.0f else 2.2f),
    )

    if (isSelected) {
        drawCircle(
            color = Color.White,
            radius = 4.0f,
            center = center,
        )
    }
}
