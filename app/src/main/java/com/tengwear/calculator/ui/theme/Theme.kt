package com.tengwear.calculator.ui.theme

import androidx.compose.runtime.Composable
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme

/**
 * 根据当前调色板生成 ColorScheme（切换配色时重组生效）
 */
@Composable
private fun calcColorScheme(): ColorScheme = ColorScheme(
    primary = md_primary,
    onPrimary = md_onPrimary,
    primaryContainer = md_primaryContainer,
    onPrimaryContainer = md_onPrimaryContainer,
    secondary = md_secondary,
    onSecondary = md_onSecondary,
    secondaryContainer = md_secondaryContainer,
    onSecondaryContainer = md_onSecondaryContainer,
    tertiary = md_tertiary,
    onTertiary = md_onTertiary,
    background = md_background,
    onBackground = md_onBackground,
    onSurface = md_onSurface,
    onSurfaceVariant = md_onSurfaceVariant,
    error = md_error,
    onError = md_onError
)

/**
 * themeId 参数保留兼容（MainActivity 里仍在传），但不再使用
 */
@Composable
fun JiSuanQiTheme(
    themeId: String = "material_blue",
    content: @Composable () -> Unit
) {
    @Suppress("UNUSED_EXPRESSION")
    themeId

    MaterialTheme(
        colorScheme = calcColorScheme(),
        typography = Typography,
        content = content
    )
}
