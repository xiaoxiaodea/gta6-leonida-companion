package com.psp.gta6companion.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import com.psp.gta6companion.model.ActivityCategory
import com.psp.gta6companion.model.LeonidaRegion

/**
 * 严格适配 PICO OS 6 原生亮色空间毛玻璃（PicoTheme: labelPrimary=#000000）的高对比配色体系。
 *
 * - 侧边栏与地图浮层统一采用清透白/珍珠磨砂玻璃，保证原生黑字（labelPrimary/Secondary）、
 *   ToggleableChip、Switch 与深灰 Button 均有极高对比度，彻底杜绝黑底黑字。
 * - 强调色选用在亮色毛玻璃上清晰可读的深宝石色调（珊瑚红、琥珀棕、海岸青）。
 */
object AppColors {
    // ── 主品牌高光（罪恶城珊瑚红，配纯白按钮文字 >5.1:1 对比度）──
    val sunsetRose = Color( // design-style: fixed-figma-color design-doc.md sunsetRose=#DF3B60
        red = 223 / 255f,
        green = 59 / 255f,
        blue = 96 / 255f,
        alpha = 255 / 255f,
        colorSpace = ColorSpaces.DisplayP3,
    )

    // ── 语义预警（琥珀文字深棕，亮色玻璃上清晰锐利；指示条用亮琥珀）──
    val amberInk = Color( // design-style: fixed-figma-color design-doc.md amberInk=#AD5F00
        red = 173 / 255f,
        green = 95 / 255f,
        blue = 0 / 255f,
        alpha = 255 / 255f,
        colorSpace = ColorSpaces.DisplayP3,
    )
    val amberAccent = Color( // design-style: fixed-figma-color design-doc.md amberAccent=#E5941F
        red = 229 / 255f,
        green = 148 / 255f,
        blue = 31 / 255f,
        alpha = 255 / 255f,
        colorSpace = ColorSpaces.DisplayP3,
    )
    val amberTintBg = Color( // design-style: fixed-figma-color design-doc.md amberTintBg=#FFE8BE99
        red = 255 / 255f,
        green = 232 / 255f,
        blue = 190 / 255f,
        alpha = 158 / 255f,
        colorSpace = ColorSpaces.DisplayP3,
    )

    // ── 语义完成（海岸青碧，配纯白文字清晰醒目）──
    val coastalTeal = Color( // design-style: fixed-figma-color design-doc.md coastalTeal=#0D8F78
        red = 13 / 255f,
        green = 143 / 255f,
        blue = 120 / 255f,
        alpha = 255 / 255f,
        colorSpace = ColorSpaces.DisplayP3,
    )

    // ── 地图坐标针与 6dp 极简分类圆点高饱和色 ──
    val pinSky = Color( // design-style: fixed-figma-color design-doc.md pinSky=#2589E8
        red = 37 / 255f,
        green = 137 / 255f,
        blue = 232 / 255f,
        alpha = 255 / 255f,
        colorSpace = ColorSpaces.DisplayP3,
    )
    val pinViolet = Color( // design-style: fixed-figma-color design-doc.md pinViolet=#7C5CE6
        red = 124 / 255f,
        green = 92 / 255f,
        blue = 230 / 255f,
        alpha = 255 / 255f,
        colorSpace = ColorSpaces.DisplayP3,
    )
    val pinMint = Color( // design-style: fixed-figma-color design-doc.md pinMint=#14B89A
        red = 20 / 255f,
        green = 184 / 255f,
        blue = 154 / 255f,
        alpha = 255 / 255f,
        colorSpace = ColorSpaces.DisplayP3,
    )

    // ── 侧边栏原生亮色玻璃卡片层级（对齐 tokens.json fillLight / fillSecondary / dividerLine）──
    val sidekickCard = Color(0x58FFFFFF)          // 35% 柔和白磨砂卡片
    val sidekickCardExpanded = Color(0xA6FFFFFF)  // 65% 提亮珍珠白展开卡与进度抽屉
    val sidekickPill = Color(0x6EFFFFFF)          // 43% 顶部进度胶囊底面
    val sidekickHairline = Color(0x1F000000)      // 12% 细灰描边
    val progressTrack = Color(0x1C000000)         // 11% 进度条底轨
    val checkboxBorder = Color(0x52000000)        // 32% 清晰复选框边框

    // ── 地图浮层亮色珍珠磨砂玻璃（匹配 PicoTheme 黑色文字与标准按钮，在日/夜地图上均极高对比）──
    val mapHudGlass = Color(0xF0F4F7FC)
    val mapHudBorder = Color(0x26000000)
    val mapHudSubtleButton = Color(0xFFE3E9F2)

    // ── 真实地图海域延展底色（与 PMTiles 无缝衔接）──
    val oceanNight = Color(0xFF272962)
    val oceanDay = Color(0xFF549CB4)

    fun categoryDotColor(category: ActivityCategory): Color = when (category) {
        ActivityCategory.MISSABLE -> amberAccent
        ActivityCategory.FUN_ACTIVITY -> pinMint
        ActivityCategory.SIDE_MISSION -> pinSky
        ActivityCategory.HEIST_GEAR -> sunsetRose
        ActivityCategory.COLLECTIBLE -> pinViolet
    }

    fun regionDotColor(region: LeonidaRegion): Color = when (region) {
        LeonidaRegion.LEONIDA_KEYS -> pinMint
        LeonidaRegion.PORT_GELLHORN -> pinSky
        LeonidaRegion.GRASSRIVERS -> Color(0xFF27A876)
        LeonidaRegion.AMBROSIA -> amberAccent
        LeonidaRegion.VICE_CITY -> sunsetRose
        LeonidaRegion.MOUNT_KALAGA -> Color(0xFF3E9C5C)
    }
}
