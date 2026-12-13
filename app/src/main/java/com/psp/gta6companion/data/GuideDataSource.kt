package com.psp.gta6companion.data

import com.psp.gta6companion.model.GoldenSaveSlot
import com.psp.gta6companion.model.GuideEntry

/**
 * 地区中立的攻略数据源接口。
 * 默认使用纯离线内置数据集 [OfflineLeonidaGuideDataSource]；
 * 后续如需扩展外部导入或同步能力，可通过实现该接口注入。
 */
interface GuideDataSource {
    val datasetVersion: String
    fun loadAllEntries(): List<GuideEntry>
    fun loadGoldenSaveSlots(): List<GoldenSaveSlot>
}
