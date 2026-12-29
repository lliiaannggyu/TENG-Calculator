package com.tengwear.calculator.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** 一套配色方案（深色主题）。 */
data class CalcPalette(
    val id: String,
    val displayName: String,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val background: Color,
    val onBackground: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val numberBg: Color,
    val functionBg: Color,
    val functionText: Color,
)

val CalcPaletteList: List<CalcPalette> = listOf(
    // ============ 默认蓝（原 Material 3 官方蓝色主题 Dark） ============
    CalcPalette(
        id = "blue", displayName = "默认蓝",
        primary = Color(0xFFA8C7FA), onPrimary = Color(0xFF0A305F),
        primaryContainer = Color(0xFF284777), onPrimaryContainer = Color(0xFFD6E3FF),
        secondary = Color(0xFFBFC6DC), onSecondary = Color(0xFF293041),
        secondaryContainer = Color(0xFF3F4759), onSecondaryContainer = Color(0xFFDBE2F9),
        tertiary = Color(0xFFDEC0DA), onTertiary = Color(0xFF3F2840),
        background = Color(0xFF111318), onBackground = Color(0xFFE2E2E9),
        surfaceVariant = Color(0xFF44474E), onSurfaceVariant = Color(0xFFC4C6CF),
        numberBg = Color(0xFF1D2024), functionBg = Color(0xFF2A2E35), functionText = Color(0xFFC4C6CF),
    ),
    // ============ 网易红 ============
    CalcPalette(
        id = "netease_red", displayName = "网易红",
        primary = Color(0xFFFF8A80), onPrimary = Color(0xFF4A0B05),
        primaryContainer = Color(0xFF8B1D14), onPrimaryContainer = Color(0xFFFFDAD4),
        secondary = Color(0xFFFFB4A8), onSecondary = Color(0xFF3B0905),
        secondaryContainer = Color(0xFF5D2A24), onSecondaryContainer = Color(0xFFFFDAD4),
        tertiary = Color(0xFFFFD49C), onTertiary = Color(0xFF442C00),
        background = Color(0xFF141111), onBackground = Color(0xFFF4DFDC),
        surfaceVariant = Color(0xFF524442), onSurfaceVariant = Color(0xFFD8C2BF),
        numberBg = Color(0xFF221C1C), functionBg = Color(0xFF302928), functionText = Color(0xFFD8C2BF),
    ),
    // ============ 初音绿 ============
    CalcPalette(
        id = "miku_green", displayName = "初音绿",
        primary = Color(0xFF5FDCCE), onPrimary = Color(0xFF003731),
        primaryContainer = Color(0xFF00504A), onPrimaryContainer = Color(0xFF9CF2E8),
        secondary = Color(0xFFB2CCC8), onSecondary = Color(0xFF1E3532),
        secondaryContainer = Color(0xFF344B48), onSecondaryContainer = Color(0xFFCDE8E3),
        tertiary = Color(0xFFB9D18D), onTertiary = Color(0xFF263500),
        background = Color(0xFF0E1514), onBackground = Color(0xFFDDE5E2),
        surfaceVariant = Color(0xFF3B4A48), onSurfaceVariant = Color(0xFFBACAC7),
        numberBg = Color(0xFF19201F), functionBg = Color(0xFF23302E), functionText = Color(0xFFBACAC7),
    ),
    // ============ 天依蓝 ============
    CalcPalette(
        id = "tianyi_blue", displayName = "天依蓝",
        primary = Color(0xFF8FD3FF), onPrimary = Color(0xFF003551),
        primaryContainer = Color(0xFF1D4D69), onPrimaryContainer = Color(0xFFC9E7FF),
        secondary = Color(0xFFB7CAD9), onSecondary = Color(0xFF22323F),
        secondaryContainer = Color(0xFF33454F), onSecondaryContainer = Color(0xFFD3E5F1),
        tertiary = Color(0xFFD6BEEF), onTertiary = Color(0xFF3B294D),
        background = Color(0xFF0E1519), onBackground = Color(0xFFDEE3E8),
        surfaceVariant = Color(0xFF3F484E), onSurfaceVariant = Color(0xFFBFC8D0),
        numberBg = Color(0xFF1A2025), functionBg = Color(0xFF262E33), functionText = Color(0xFFBFC8D0),
    ),
    // ============ 哔哩粉 ============
    CalcPalette(
        id = "bilibili_pink", displayName = "哔哩粉",
        primary = Color(0xFFFFB1C8), onPrimary = Color(0xFF50102B),
        primaryContainer = Color(0xFF7A2148), onPrimaryContainer = Color(0xFFFFD9E2),
        secondary = Color(0xFFF0B8C4), onSecondary = Color(0xFF4A0E20),
        secondaryContainer = Color(0xFF5E2A3A), onSecondaryContainer = Color(0xFFFFD9E2),
        tertiary = Color(0xFFE7C6FF), onTertiary = Color(0xFF3B294D),
        background = Color(0xFF151013), onBackground = Color(0xFFF3DFE4),
        surfaceVariant = Color(0xFF52444A), onSurfaceVariant = Color(0xFFD8C2C8),
        numberBg = Color(0xFF221D20), functionBg = Color(0xFF312B2E), functionText = Color(0xFFD8C2C8),
    ),
)

/** 当前生效的调色板（全局状态；读取下面的颜色 getter 的 Composable 会自动重组）。 */
object CalcColorState {
    var palette by mutableStateOf(CalcPaletteList[0])
}

fun calcPaletteById(id: String?): CalcPalette =
    CalcPaletteList.firstOrNull { it.id == id } ?: CalcPaletteList[0]

// ============ 语义颜色（读取当前调色板） ============

val md_primary: Color get() = CalcColorState.palette.primary
val md_onPrimary: Color get() = CalcColorState.palette.onPrimary
val md_primaryContainer: Color get() = CalcColorState.palette.primaryContainer
val md_onPrimaryContainer: Color get() = CalcColorState.palette.onPrimaryContainer

val md_secondary: Color get() = CalcColorState.palette.secondary
val md_onSecondary: Color get() = CalcColorState.palette.onSecondary
val md_secondaryContainer: Color get() = CalcColorState.palette.secondaryContainer
val md_onSecondaryContainer: Color get() = CalcColorState.palette.onSecondaryContainer

val md_tertiary: Color get() = CalcColorState.palette.tertiary
val md_onTertiary: Color get() = CalcColorState.palette.onTertiary

val md_background: Color get() = CalcColorState.palette.background
val md_onBackground: Color get() = CalcColorState.palette.onBackground
val md_surface: Color get() = CalcColorState.palette.background
val md_onSurface: Color get() = CalcColorState.palette.onBackground
val md_surfaceVariant: Color get() = CalcColorState.palette.surfaceVariant
val md_onSurfaceVariant: Color get() = CalcColorState.palette.onSurfaceVariant

// Error 各主题一致
val md_error: Color = Color(0xFFFFB4AB)
val md_onError: Color = Color(0xFF690005)

// ============ 计算器专用颜色 ============

/** 运算符按钮背景 */
val calcOperatorBg: Color get() = CalcColorState.palette.primaryContainer
/** 运算符按钮文字 */
val calcOperatorText: Color get() = CalcColorState.palette.onPrimaryContainer

/** 数字按钮背景 */
val calcNumberBg: Color get() = CalcColorState.palette.numberBg
/** 数字按钮文字 */
val calcNumberText: Color get() = CalcColorState.palette.onBackground

/** 功能按钮背景 */
val calcFunctionBg: Color get() = CalcColorState.palette.functionBg
/** 功能按钮文字 */
val calcFunctionText: Color get() = CalcColorState.palette.functionText

/** 等号按钮背景 */
val calcEqualsBg: Color get() = CalcColorState.palette.primary
/** 等号按钮文字 */
val calcEqualsText: Color get() = CalcColorState.palette.onPrimary

/** 显示区文字 */
val calcDisplayText: Color get() = CalcColorState.palette.onBackground
/** 表达式文字 */
val calcExpressionText: Color get() = CalcColorState.palette.onSurfaceVariant
