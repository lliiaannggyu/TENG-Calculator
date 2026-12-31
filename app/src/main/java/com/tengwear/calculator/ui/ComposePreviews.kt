package com.tengwear.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.wear.compose.material3.Text
import com.tengwear.calculator.data.FormulaTemplate
import com.tengwear.calculator.logic.HistoryEntry
import com.tengwear.calculator.logic.HistoryGroup
import com.tengwear.calculator.ui.theme.JiSuanQiTheme
import com.tengwear.calculator.ui.theme.md_background
import com.tengwear.calculator.ui.theme.md_onSurface
import com.tengwear.calculator.ui.theme.md_onSurfaceVariant

/**
 * Android Studio @Preview 预览集合。
 *
 * 这里覆盖所有不依赖 AndroidViewModel 的屏幕与常用组件。
 * 依赖需要 Application 的 ViewModel 的页面（CalculatorScreen / NotesScreen /
 * TemplatesScreen / TemplateSort*Screen），在各自文件末尾预览其无状态子组件。
 */
private const val PREVIEW_BG = 0xFF111318L

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "AboutScreen")
@Composable
private fun AboutScreenPreview() {
    JiSuanQiTheme { AboutScreen(columnState = rememberWearListState(), onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "ChemistryBalanceScreen")
@Composable
private fun ChemistryBalanceScreenPreview() {
    JiSuanQiTheme { ChemistryBalanceScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "ChemistryCalcScreen")
@Composable
private fun ChemistryCalcScreenPreview() {
    JiSuanQiTheme { ChemistryCalcScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "ColorThemeScreen")
@Composable
private fun ColorThemeScreenPreview() {
    JiSuanQiTheme {
        ColorThemeScreen(paletteId = "miku_green", onSelect = {}, onDismiss = {})
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "DerivativeScreen")
@Composable
private fun DerivativeScreenPreview() {
    JiSuanQiTheme { DerivativeScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "EggScreen")
@Composable
private fun EggScreenPreview() {
    JiSuanQiTheme { EggScreen(variant = 0, onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "EquationSolverScreen")
@Composable
private fun EquationSolverScreenPreview() {
    JiSuanQiTheme { EquationSolverScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "EquationSystemScreen")
@Composable
private fun EquationSystemScreenPreview() {
    JiSuanQiTheme { EquationSystemScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "ExtensionScreen")
@Composable
private fun ExtensionScreenPreview() {
    JiSuanQiTheme {
        ExtensionScreen(
            order = ExtensionItems.defaultOrder,
            columnState = rememberWearListState(),
            onOpenHistory = {},
            onOpenNotes = {},
            onOpenTemplates = {},
            onOpenPlot = {},
            onOpenEquation = {},
            onOpenSystem = {},
            onOpenInequality = {},
            onOpenInequalitySystem = {},
            onOpenMonotonicity = {},
            onOpenDerivative = {},
            onOpenIntegral = {},
            onOpenRegression = {},
            onOpenScientific = {},
            onOpenScientificCalc = {},
            onOpenNumberChinese = {},
            onOpenNumberBase = {},
            onOpenUnitConverter = {},
            onOpenChemistry = {},
            onOpenChemCalc = {},
            onOpenPeriodicTable = {},
            onOpenValence = {},
            onOpenKinship = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "PlotAnalysisView")
@Composable
private fun PlotAnalysisViewPreview() {
    JiSuanQiTheme { PlotAnalysisView(expression = "sin(x)", onBack = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "FunctionPlotScreen")
@Composable
private fun FunctionPlotScreenPreview() {
    JiSuanQiTheme {
        FunctionPlotScreen(
            expression = "sin(x)",
            onExpressionChange = {},
            xRange = 10f,
            onXRangeChange = {},
            scaleFactor = 1.3f,
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "CalcKeyboardView · 基础")
@Composable
private fun CalcKeyboardPreview() {
    JiSuanQiTheme {
        Box(modifier = Modifier.background(md_background)) {
            CalcKeyboardView(
                rows = StandardKeyboard,
                rowWidths = CalcRowWidths,
                keypadWidth = 200.dp,
                onKeyClick = {}
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "CalcGridKeyboardView · 传统宫格")
@Composable
private fun CalcGridKeyboardPreview() {
    JiSuanQiTheme {
        Box(modifier = Modifier.background(md_background)) {
            CalcGridKeyboardView(rows = GridKeyboard, onKeyClick = {})
        }
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "CalcButton")
@Composable
private fun CalcButtonPreview() {
    JiSuanQiTheme {
        CalcButton(
            label = "7",
            key = "7",
            baseWidth = 40.dp,
            height = 26.dp,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(percent = 50),
            fontSize = 14.sp,
            onClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "HistoryScreen")
@Composable
private fun HistoryScreenPreview() {
    JiSuanQiTheme {
        HistoryScreen(
            historyGroups = listOf(
                HistoryGroup(
                    1L,
                    listOf(HistoryEntry("1+2", "3"), HistoryEntry("sin(pi/6)", "0.5"))
                )
            ),
            onInsertResult = {},
            onInsertExpression = {},
            onInsertGroup = {},
            onClearHistory = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "InequalityScreen")
@Composable
private fun InequalityScreenPreview() {
    JiSuanQiTheme { InequalityScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "InequalitySystemScreen")
@Composable
private fun InequalitySystemScreenPreview() {
    JiSuanQiTheme { InequalitySystemScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "IntegralScreen")
@Composable
private fun IntegralScreenPreview() {
    JiSuanQiTheme { IntegralScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "MonotonicityScreen")
@Composable
private fun MonotonicityScreenPreview() {
    JiSuanQiTheme { MonotonicityScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "NumberBaseScreen")
@Composable
private fun NumberBaseScreenPreview() {
    JiSuanQiTheme { NumberBaseScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "NumberChineseScreen")
@Composable
private fun NumberChineseScreenPreview() {
    JiSuanQiTheme { NumberChineseScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "PeriodicTableScreen")
@Composable
private fun PeriodicTableScreenPreview() {
    JiSuanQiTheme { PeriodicTableScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "RegressionScreen")
@Composable
private fun RegressionScreenPreview() {
    JiSuanQiTheme { RegressionScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "ScientificCalcScreen")
@Composable
private fun ScientificCalcScreenPreview() {
    // ScientificCalcViewModel 是普通 ViewModel（无 Application 依赖），
    // 提供一个预览用的 ViewModelStoreOwner 让 viewModel() 可用。
    val owner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
        JiSuanQiTheme { ScientificCalcScreen(scaleFactor = 1.3f, onDismiss = {}) }
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "ScientificNotationScreen")
@Composable
private fun ScientificNotationScreenPreview() {
    JiSuanQiTheme { ScientificNotationScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "ScreenStyleScreen")
@Composable
private fun ScreenStyleScreenPreview() {
    JiSuanQiTheme {
        ScreenStyleScreen(
            screenStyle = ScreenStyle.Auto,
            isScreenRound = true,
            onSelect = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "ScreenTimeText")
@Composable
private fun ScreenTimeTextPreview() {
    JiSuanQiTheme { ScreenTimeText() }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "SettingsOrderScreen")
@Composable
private fun SettingsOrderScreenPreview() {
    JiSuanQiTheme {
        SettingsOrderScreen(
            order = ExtensionItems.defaultOrder,
            onMoveUp = {},
            onMoveDown = {},
            onReset = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "SettingsScreen")
@Composable
private fun SettingsScreenPreview() {
    JiSuanQiTheme {
        SettingsScreen(
            columnState = rememberWearListState(),
            scaleFactor = 1.3f,
            hapticEnabled = true,
            blockSwipeExit = false,
            onIncrease = {},
            onDecrease = {},
            onReset = {},
            onToggleHaptic = {},
            onToggleBlockSwipeExit = {},
            onOpenOrder = {},
            onOpenAbout = {},
            screenStyleName = "自动适配",
            onOpenScreenStyle = {},
            colorThemeName = "默认蓝",
            onOpenColorTheme = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "TemplateEditScreen")
@Composable
private fun TemplateEditScreenPreview() {
    JiSuanQiTheme {
        TemplateEditScreen(template = null, onSave = { _, _ -> }, onCancel = {})
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "TemplateCalcScreen")
@Composable
private fun TemplateCalcScreenPreview() {
    JiSuanQiTheme {
        TemplateCalcScreen(
            template = FormulaTemplate(1L, "圆面积", "pi*r^2", 0L),
            onEdit = {},
            onBack = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "UnitConverterScreen")
@Composable
private fun UnitConverterScreenPreview() {
    JiSuanQiTheme { UnitConverterScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "ValenceScreen")
@Composable
private fun ValenceScreenPreview() {
    JiSuanQiTheme { ValenceScreen(onDismiss = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "WearListColumn / WearScreenScaffold")
@Composable
private fun WearListPreview() {
    JiSuanQiTheme {
        val state = rememberWearListState()
        WearScreenScaffold(scrollState = state) { padding ->
            WearListColumn(state = state, contentPadding = padding) {
                item { Text("历史记录", color = md_onSurface, fontSize = 13.sp) }
                item { Text("1 + 2 = 3", color = md_onSurfaceVariant, fontSize = 11.sp) }
                item { Text("sin(pi/6) = 0.5", color = md_onSurfaceVariant, fontSize = 11.sp) }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "SquareBackFooter")
@Composable
private fun SquareBackFooterPreview() {
    JiSuanQiTheme { SquareBackFooter(label = "返回", onClick = {}) }
}

@Preview(showBackground = true, backgroundColor = PREVIEW_BG, name = "KinshipScreen")
@Composable
private fun KinshipScreenPreview() {
    JiSuanQiTheme { KinshipScreen(onDismiss = {}) }
}
