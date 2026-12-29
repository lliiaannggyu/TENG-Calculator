package com.tengwear.calculator.ui

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import com.tengwear.calculator.logic.ChemistryCalcResult
import com.tengwear.calculator.logic.ChemistryCalcSolver
import com.tengwear.calculator.ui.theme.*
import kotlin.math.abs

private enum class ChemCalcMode(val label: String) {
    MOLAR_MASS("摩尔质量"),
    CONCENTRATION("浓度"),
    VOLUME("体积")
}

private enum class ChemCalcStage { MAIN, EDIT_FORMULA, EDIT_MASS, EDIT_VOLUME, EDIT_CONC, RESULT }

/* ---------------- 键盘常量 ---------------- */

private fun chemKeyDef(key: String): KeyDef = when (key) {
    "APPLY" -> KeyDef("APPLY", "\u2713")
    "\u232B" -> KeyDef("\u232B", "\u232B")
    else -> KeyDef(key, key)
}

private fun chemKeyboard(rows: List<List<String>>): List<List<KeyDef>> =
    rows.map { row -> row.map(::chemKeyDef) }

/** 第 1 页：常用元素快捷输入 + 数字，默认页。 */
private val ChemFormulaQuickKeyboard: List<List<KeyDef>> = chemKeyboard(
    listOf(
        listOf("H", "C", "N", "O", "\u232B"),
        listOf("Na", "K", "Ca", "Mg", "Cl"),
        listOf("Fe", "Cu", "Zn", "S", "P"),
        listOf("Al", "Ag", "(", ")", "APPLY"),
        listOf("1", "2", "3", "4", "5"),
        listOf("6", "7", "8", "9", "0")
    )
)
private val ChemFormulaQuickRowWidths: List<Float> = List(6) { 1f }

/** 第 2 页：完整大写字母，用于输入任意元素符号首字母。 */
private val ChemFormulaUpperKeyboard: List<List<KeyDef>> = chemKeyboard(
    listOf(
        listOf("A", "B", "C", "D", "E", "F"),
        listOf("G", "H", "I", "J", "K", "L"),
        listOf("M", "N", "O", "P", "Q", "R"),
        listOf("S", "T", "U", "V", "W", "X"),
        listOf("Y", "Z", "\u232B", "APPLY")
    )
)
private val ChemFormulaUpperRowWidths: List<Float> = List(5) { 1f }

/** 第 3 页：完整小写字母，用于输入元素符号第二位（如 Br、Hg）。 */
private val ChemFormulaLowerKeyboard: List<List<KeyDef>> = chemKeyboard(
    listOf(
        listOf("a", "b", "c", "d", "e", "f"),
        listOf("g", "h", "i", "j", "k", "l"),
        listOf("m", "n", "o", "p", "q", "r"),
        listOf("s", "t", "u", "v", "w", "x"),
        listOf("y", "z", "\u232B", "APPLY")
    )
)
private val ChemFormulaLowerRowWidths: List<Float> = List(5) { 1f }

private val ChemNumberKeyboard: List<List<KeyDef>> = chemKeyboard(
    listOf(
        listOf("1", "2", "3", "\u232B"),
        listOf("4", "5", "6", "."),
        listOf("7", "8", "9", "0"),
        listOf("APPLY")
    )
)
private val ChemNumberRowWidths: List<Float> = List(4) { 1f }

/* ---------------- 入口 ---------------- */

@Composable
fun ChemistryCalcScreen(onDismiss: () -> Unit) {
    var mode by remember { mutableStateOf(ChemCalcMode.MOLAR_MASS) }
    var formula by remember { mutableStateOf("") }
    var massStr by remember { mutableStateOf("") }
    var volumeStr by remember { mutableStateOf("") }
    var concStr by remember { mutableStateOf("") }
    var stage by remember { mutableStateOf(ChemCalcStage.MAIN) }
    var result by remember { mutableStateOf<ChemistryCalcResult?>(null) }

    val columnState = rememberWearListState()

    BackHandler(enabled = stage != ChemCalcStage.MAIN) { stage = ChemCalcStage.MAIN }

    AppScaffold {
        WearScreenScaffold(
            scrollState = columnState,
            timeText = { ScreenTimeText() }
        ) { contentPadding ->
            when (stage) {
                ChemCalcStage.MAIN -> ChemMain(
                    mode = mode, formula = formula, massStr = massStr,
                    volumeStr = volumeStr, concStr = concStr,
                    columnState = columnState, contentPadding = contentPadding,
                    onModeChange = { mode = it; result = null },
                    onEditFormula = { stage = ChemCalcStage.EDIT_FORMULA },
                    onEditMass = { stage = ChemCalcStage.EDIT_MASS },
                    onEditVolume = { stage = ChemCalcStage.EDIT_VOLUME },
                    onEditConc = { stage = ChemCalcStage.EDIT_CONC },
                    onCalculate = {
                        result = when (mode) {
                            ChemCalcMode.MOLAR_MASS -> ChemistryCalcSolver.solveMolarMass(formula)
                            ChemCalcMode.CONCENTRATION -> ChemistryCalcSolver.solveConcentration(formula, massStr, volumeStr)
                            ChemCalcMode.VOLUME -> ChemistryCalcSolver.solveVolume(formula, massStr, concStr)
                        }
                        stage = ChemCalcStage.RESULT
                    },
                    onDismiss = onDismiss
                )

                ChemCalcStage.EDIT_FORMULA -> EditorBox(contentPadding) {
                    ChemFormulaEditor(
                        initial = formula,
                        onConfirm = { formula = it; stage = ChemCalcStage.MAIN },
                        onCancel = { stage = ChemCalcStage.MAIN }
                    )
                }
                ChemCalcStage.EDIT_MASS -> EditorBox(contentPadding) {
                    ChemistryCalcEditor(
                        initial = massStr, title = "质量 m (g)", hint = "输入质量",
                        rows = ChemNumberKeyboard, rowWidths = ChemNumberRowWidths,
                        onConfirm = { massStr = it; stage = ChemCalcStage.MAIN },
                        onCancel = { stage = ChemCalcStage.MAIN }
                    )
                }
                ChemCalcStage.EDIT_VOLUME -> EditorBox(contentPadding) {
                    ChemistryCalcEditor(
                        initial = volumeStr, title = "体积 V (L)", hint = "输入体积",
                        rows = ChemNumberKeyboard, rowWidths = ChemNumberRowWidths,
                        onConfirm = { volumeStr = it; stage = ChemCalcStage.MAIN },
                        onCancel = { stage = ChemCalcStage.MAIN }
                    )
                }
                ChemCalcStage.EDIT_CONC -> EditorBox(contentPadding) {
                    ChemistryCalcEditor(
                        initial = concStr, title = "浓度 c (mol/L)", hint = "输入浓度",
                        rows = ChemNumberKeyboard, rowWidths = ChemNumberRowWidths,
                        onConfirm = { concStr = it; stage = ChemCalcStage.MAIN },
                        onCancel = { stage = ChemCalcStage.MAIN }
                    )
                }
                ChemCalcStage.RESULT -> ChemResultPage(
                    mode = mode, formula = formula, result = result,
                    columnState = columnState, contentPadding = contentPadding,
                    onEdit = { stage = ChemCalcStage.MAIN; result = null },
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Composable
private fun EditorBox(contentPadding: PaddingValues, content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().padding(contentPadding)) { content() }
}

/* ---------------- 主界面 ---------------- */

@Composable
private fun ChemMain(
    mode: ChemCalcMode, formula: String, massStr: String,
    volumeStr: String, concStr: String,
    columnState: WearListState, contentPadding: PaddingValues,
    onModeChange: (ChemCalcMode) -> Unit,
    onEditFormula: () -> Unit, onEditMass: () -> Unit,
    onEditVolume: () -> Unit, onEditConc: () -> Unit,
    onCalculate: () -> Unit, onDismiss: () -> Unit
) {
    val spec = rememberTransformationSpec()
    val canCalc = when (mode) {
        ChemCalcMode.MOLAR_MASS -> formula.isNotBlank()
        ChemCalcMode.CONCENTRATION -> formula.isNotBlank() && massStr.isNotBlank() && volumeStr.isNotBlank()
        ChemCalcMode.VOLUME -> formula.isNotBlank() && massStr.isNotBlank() && concStr.isNotBlank()
    }

    WearListColumn(
        state = columnState, contentPadding = contentPadding,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            Text(
                text = "化学计算",
                color = md_primary, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
                    .transformedHeight(this, spec)
                    .padding(vertical = 4.dp)
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().transformedHeight(this, spec),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ChemCalcMode.values().forEach { m ->
                    ModeChip(
                        label = m.label, selected = mode == m,
                        onClick = { onModeChange(m) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        item { ChemInputRow(label = "化学式", value = formula, onClick = onEditFormula) }
        if (mode != ChemCalcMode.MOLAR_MASS) {
            item { ChemInputRow(label = "质量 m (g)", value = massStr, onClick = onEditMass) }
        }
        if (mode == ChemCalcMode.CONCENTRATION) {
            item { ChemInputRow(label = "体积 V (L)", value = volumeStr, onClick = onEditVolume) }
        }
        if (mode == ChemCalcMode.VOLUME) {
            item { ChemInputRow(label = "浓度 c", value = concStr, onClick = onEditConc) }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .transformedHeight(this, spec)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val calcBg = if (canCalc) calcEqualsBg else calcFunctionBg.copy(alpha = 0.5f)
                val calcFg = if (canCalc) calcEqualsText else calcFunctionText.copy(alpha = 0.4f)
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                        .background(calcBg).clickable(enabled = canCalc) { onCalculate() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("计算", color = calcFg, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                        .background(calcFunctionBg).clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("返回", color = calcFunctionText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun ModeChip(
    label: String, selected: Boolean, onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(50))
            .background(if (selected) calcEqualsBg else calcNumberBg)
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) calcEqualsText else md_onSurfaceVariant,
            fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1
        )
    }
}

@Composable
private fun ChemInputRow(label: String, value: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(calcNumberBg).clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, color = md_onSurfaceVariant, fontSize = 11.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.width(64.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (value.isEmpty()) "点击输入" else value,
                color = if (value.isEmpty()) md_onSurfaceVariant.copy(alpha = 0.5f) else calcNumberText,
                fontSize = 13.sp, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/* ---------------- 编辑器 ---------------- */

/**
 * 化学式编辑器：沿用化学配平页的多页键盘逻辑。
 * 左右滑动切换「常用元素 / 大写字母 / 小写字母」三页，顶部圆点指示当前页。
 */
@Composable
private fun ChemFormulaEditor(
    initial: String,
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    var keyboardIndex by remember { mutableIntStateOf(0) }

    val keyboards = remember {
        listOf(ChemFormulaQuickKeyboard, ChemFormulaUpperKeyboard, ChemFormulaLowerKeyboard)
    }
    val rowWidthsList = remember {
        listOf(ChemFormulaQuickRowWidths, ChemFormulaUpperRowWidths, ChemFormulaLowerRowWidths)
    }
    val maxRows = remember { keyboards.maxOf { it.size } }

    BackHandler(enabled = true) { onCancel() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val keypadTopOffset = maxHeight * 0.01f

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "化学式",
                    color = md_primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                ChemCalcKeyboardDots(total = keyboards.size, current = keyboardIndex)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (text.isEmpty()) "如 H2O、NaCl、C6H12O6" else text,
                color = if (text.isEmpty()) md_onSurfaceVariant else md_primary,
                fontSize = 15.sp, fontWeight = FontWeight.Medium,
                maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = keypadTopOffset)
                    .pointerInput(Unit) {
                        var totalDx = 0f
                        var totalDy = 0f
                        detectDragGestures(
                            onDragStart = {
                                totalDx = 0f
                                totalDy = 0f
                            },
                            onDragEnd = {
                                val absDx = abs(totalDx)
                                val absDy = abs(totalDy)
                                if (absDx > absDy && absDx > 60f) {
                                    keyboardIndex = if (totalDx < 0) {
                                        (keyboardIndex + 1) % keyboards.size
                                    } else {
                                        (keyboardIndex - 1 + keyboards.size) % keyboards.size
                                    }
                                }
                                totalDx = 0f
                                totalDy = 0f
                            },
                            onDragCancel = {
                                totalDx = 0f
                                totalDy = 0f
                            },
                            onDrag = { _: PointerInputChange, dragAmount: Offset ->
                                totalDx += dragAmount.x
                                totalDy += dragAmount.y
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // 以行数最多的常用页为基准固定键区宽度，切页时按键大小保持一致。
                    val heightFactor = 0.1054f * (1.15f * maxRows - 0.15f)
                    val keypadWidth = minOf(maxWidth * 0.96f, maxHeight * 0.97f / heightFactor)
                    CalcKeyboardView(
                        rows = keyboards[keyboardIndex],
                        rowWidths = rowWidthsList[keyboardIndex],
                        keypadWidth = keypadWidth,
                        onKeyClick = { key ->
                            when (key) {
                                "APPLY" -> if (text.isNotEmpty()) onConfirm(text)
                                "\u232B" -> if (text.isNotEmpty()) text = text.dropLast(1)
                                "CLEAR" -> text = ""
                                else -> text += key
                            }
                        },
                        firstRowScale = if (keyboardIndex == 0) 0.88f else 1f
                    )
                }
            }
        }
    }
}

@Composable
private fun ChemCalcKeyboardDots(total: Int, current: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until total) {
            Box(
                modifier = Modifier
                    .size(if (i == current) 6.dp else 4.dp)
                    .clip(CircleShape)
                    .background(
                        if (i == current) md_primary
                        else md_onSurfaceVariant.copy(alpha = 0.4f)
                    )
            )
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun ChemistryCalcEditor(
    initial: String, title: String, hint: String,
    rows: List<List<KeyDef>>, rowWidths: List<Float>,
    onConfirm: (String) -> Unit, onCancel: () -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    BackHandler(enabled = true) { onCancel() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val keypadTopOffset = maxHeight * 0.02f
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, color = md_primary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (text.isEmpty()) hint else text,
                color = if (text.isEmpty()) md_onSurfaceVariant else md_primary,
                fontSize = 15.sp, fontWeight = FontWeight.Medium,
                maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = keypadTopOffset),
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // CalcKeyboardView 的总高度 ≈ 宽度 × 0.1054 × (1.15 × 行数 − 0.15)。
                    // 化学式键盘有 6 行，若只按宽度取值会在圆形表盘上裁掉最后一行数字，
                    // 因此同时按可用高度反推最大宽度。
                    val rowCount = rows.size
                    val heightFactor = 0.1054f * (1.15f * rowCount - 0.15f)
                    val keypadWidth = minOf(maxWidth * 0.95f, maxHeight * 0.97f / heightFactor)
                    CalcKeyboardView(
                        rows = rows, rowWidths = rowWidths, keypadWidth = keypadWidth,
                        onKeyClick = { key ->
                            when (key) {
                                "APPLY" -> if (text.isNotEmpty()) onConfirm(text)
                                "\u232B" -> if (text.isNotEmpty()) text = text.dropLast(1)
                                else -> text += key
                            }
                        },
                        firstRowScale = 0.88f
                    )
                }
            }
        }
    }
}

/* ---------------- 结果页 ---------------- */

@Composable
private fun ChemResultPage(
    mode: ChemCalcMode, formula: String, result: ChemistryCalcResult?,
    columnState: WearListState, contentPadding: PaddingValues,
    onEdit: () -> Unit, onDismiss: () -> Unit
) {
    val spec = rememberTransformationSpec()

    // 标题行/主结果已经展示过「化学式」和「M」，这里过滤掉逻辑层返回的重复步骤。
    val visibleSteps = result?.steps.orEmpty().filterNot { step ->
        step == "化学式：$formula" ||
                (mode == ChemCalcMode.MOLAR_MASS && step.startsWith("M = "))
    }

    WearListColumn(
        state = columnState, contentPadding = contentPadding,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        item {
            Text(
                text = "化学计算 · ${mode.label}",
                color = md_primary, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
                    .transformedHeight(this, spec)
                    .padding(vertical = 4.dp)
            )
        }
        item {
            Text(
                text = "化学式：$formula", color = md_onSurfaceVariant,
                fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().transformedHeight(this, spec)
            )
        }
        if (result?.error != null) {
            item {
                Text(
                    text = result.error, color = md_tertiary,
                    fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                        .transformedHeight(this, spec)
                        .padding(vertical = 8.dp)
                )
            }
        }
        val primary: String? = if (result?.error == null && result != null) {
            when (mode) {
                ChemCalcMode.MOLAR_MASS -> result.molarMass?.let { "M = ${ChemistryCalcSolver.formatNum(it)} g/mol" }
                ChemCalcMode.CONCENTRATION -> result.concentration?.let { "c = ${ChemistryCalcSolver.formatNum(it)} mol/L" }
                ChemCalcMode.VOLUME -> result.volume?.let { "V = ${ChemistryCalcSolver.formatNum(it)} L" }
            }
        } else null
        if (primary != null) {
            item {
                Text(
                    text = primary, color = md_tertiary,
                    fontSize = 17.sp, fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                        .transformedHeight(this, spec)
                        .padding(top = 4.dp)
                )
            }
        }
        if (visibleSteps.isNotEmpty()) {
            items(visibleSteps.size) { idx ->
                Text(
                    text = visibleSteps[idx], color = md_onSurfaceVariant,
                    fontSize = 10.sp, lineHeight = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, spec)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .transformedHeight(this, spec)
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChemCircleBtn(label = "编辑", bg = calcFunctionBg, fg = calcFunctionText) { onEdit() }
                ChemCircleBtn(label = "返回", bg = calcEqualsBg, fg = calcEqualsText) { onDismiss() }
            }
        }
    }
}

@Composable
private fun ChemCircleBtn(
    label: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val fontSize = if (label.length > 1) 11.sp else 16.sp
    Box(
        modifier = Modifier.size(42.dp).clip(CircleShape).background(bg).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label, color = fg, fontSize = fontSize,
            fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 1
        )
    }
}