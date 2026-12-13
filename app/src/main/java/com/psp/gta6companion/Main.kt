package com.psp.gta6companion

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Placement
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.psp.gta6companion.state.CompanionStoreRegistry
import com.psp.gta6companion.ui.LeonidaMapScreen
import com.psp.gta6companion.ui.SidekickScreen

const val SIDEKICK_WINDOW_ID = "Gta6SidekickWindow"
const val LEONIDA_MAP_WINDOW_ID = "LeonidaMapWindow"
private const val LEONIDA_MAP_TAG = "leonida-interactive-map"

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        // 1. 主伴游侧边栏（原生 PICO OS 6 毛玻璃 + 外挂空间 TabBar，贴放于游戏串流大屏旁）
        DefaultWindowContainer {
            PicoTheme {
                val context = LocalContext.current
                val navigator = LocalSpatialNavigator.current
                val store = remember { CompanionStoreRegistry.obtain(context) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowConstraints(
                            minWidth = 440.dp,
                            minHeight = 620.dp,
                            maxWidth = 820.dp,
                            maxHeight = 1080.dp,
                        ),
                ) {
                    SidekickScreen(
                        store = store,
                        onToggleMapWindow = { open ->
                            if (open) {
                                store.markMapWindowOpen(true)
                                navigator.openWindowContainer(
                                    id = LEONIDA_MAP_WINDOW_ID,
                                    tag = LEONIDA_MAP_TAG,
                                )
                            } else {
                                store.markMapWindowOpen(false)
                                navigator.closeWindowContainer(
                                    id = LEONIDA_MAP_WINDOW_ID,
                                    tag = LEONIDA_MAP_TAG,
                                )
                            }
                        },
                        onLocateEntryOnMap = { entry ->
                            store.focusEntryOnMap(entry)
                            store.markMapWindowOpen(true)
                            navigator.openWindowContainer(
                                id = LEONIDA_MAP_WINDOW_ID,
                                tag = LEONIDA_MAP_TAG,
                            )
                        },
                        onFocusRegionOnMap = { region ->
                            store.focusRegionOnMap(region)
                            store.markMapWindowOpen(true)
                            navigator.openWindowContainer(
                                id = LEONIDA_MAP_WINDOW_ID,
                                tag = LEONIDA_MAP_TAG,
                            )
                        },
                    )
                }
            }
        }

        // 2. 独立全出血「雷奥尼达真实互动地图」第二空间窗口（日间/夜间双底图热切）
        WindowContainer(
            id = LEONIDA_MAP_WINDOW_ID,
            defaultSize = WindowContainerSize(width = 960.dp, height = 780.dp),
            placement = {
                val main = containers.firstOrNull { it.id == SIDEKICK_WINDOW_ID }
                    ?: containers.firstOrNull()
                if (main != null) Placement.right(main, offset = 28.dp) else Placement.none()
            },
        ) {
            PicoTheme {
                val context = LocalContext.current
                val navigator = LocalSpatialNavigator.current
                val store = remember { CompanionStoreRegistry.obtain(context) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowConstraints(
                            minWidth = 680.dp,
                            minHeight = 540.dp,
                            maxWidth = 1520.dp,
                            maxHeight = 1120.dp,
                        ),
                ) {
                    LeonidaMapScreen(
                        store = store,
                        onCloseWindow = {
                            store.markMapWindowOpen(false)
                            navigator.closeWindowContainer()
                        },
                    )
                }
            }
        }
    }
