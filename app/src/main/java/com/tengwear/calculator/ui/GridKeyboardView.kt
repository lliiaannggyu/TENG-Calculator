package com.tengwear.calculator.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * 传统宫格键盘渲染器：等高、等宽的方格按键（圆角矩形，而不是圆屏页的胶囊键）。
 * 自动铺满可用的键盘区域，圆屏 / 方屏都能用。
 */
@Composable
fun CalcGridKeyboardView(
    rows: List<List<KeyDef>>,
    onKeyClick: (String) -> Unit,
    onKeyLongClick: ((String) -> Unit)? = null,
    hapticEnabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (rows.isEmpty()) return
    val columns = rows.maxOf { it.size }.coerceAtLeast(1)
    // 圆屏底部是弧形的：满宽矩形宫格的四角会超出圆形显示区被裁掉。
    // 这里按每行所处的 y 位置，用圆的方程算出该行能用的最大宽度（圆屏上宽下窄），
    // 而不是把整个矩形宫格缩成一小块；方屏 / 长方形屏仍保持等宽宫格铺满。
    val isRoundStyle = LocalScreenStyle.current == ScreenStyle.Round
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp.toFloat()
    val screenHeightDp = configuration.screenHeightDp.toFloat()
    var boxTopDp by remember { mutableFloatStateOf(-1f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                if (isRoundStyle && density.density > 0f) {
                    val top = coordinates.positionInRoot().y / density.density
                    if (abs(top - boxTopDp) > 0.25f) boxTopDp = top
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val gap = 4.dp
        val rowCount = rows.size
        val gridHeight = maxHeight
        val rowHeight = (gridHeight - gap * (rowCount - 1)) / rowCount

        // 每行的宽度（dp）
        val rowWidths: List<Dp> = if (isRoundStyle) {
            val radius = minOf(screenWidthDp, screenHeightDp) / 2f
            val centerY = screenHeightDp / 2f
            val top = if (boxTopDp >= 0f) boxTopDp else centerY - maxHeight.value / 2f
            val rowH = rowHeight.value
            val step = rowH + gap.value
            List(rowCount) { i ->
                val rowTop = top + i * step
                val rowBottom = rowTop + rowH
                val distance = maxOf(abs(rowTop - centerY), abs(rowBottom - centerY))
                val half = sqrt((radius * radius - distance * distance).coerceAtLeast(0f))
                // 留一点安全边距，避免贴到屏幕边缘
                (half * 2f * 0.97f).coerceAtMost(maxWidth.value).dp
            }
        } else {
            List(rowCount) { maxWidth * 0.92f }
        }
        val gridWidth = rowWidths.maxOrNull() ?: (maxWidth * 0.92f)

        val numberFontSize: TextUnit = (rowHeight.value * 0.58f).sp
        val smallFontSize: TextUnit = (rowHeight.value * 0.42f).sp

        Column(
            modifier = Modifier
                .width(gridWidth)
                .height(gridHeight),
            verticalArrangement = Arrangement.spacedBy(gap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            rows.forEachIndexed { index, row ->
                Row(
                    modifier = Modifier
                        .width(rowWidths.getOrElse(index) { gridWidth })
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.forEach { keyDef ->
                        GridKeyButton(
                            keyDef = keyDef,
                            fontSize = if (keyDef.label.length > 1) smallFontSize else numberFontSize,
                            onClick = { onKeyClick(keyDef.key) },
                            onLongClick = onKeyLongClick?.let { cb -> { cb(keyDef.key) } },
                            hapticEnabled = hapticEnabled,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                    repeat(columns - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GridKeyButton(
    keyDef: KeyDef,
    fontSize: TextUnit,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    hapticEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val (containerColor, contentColor) = colorsForKey(keyDef.key)

    fun fireHaptic() {
        if (!hapticEnabled) return
        try {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } catch (_: Exception) {
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor)
            .combinedClickable(
                onClick = {
                    fireHaptic()
                    onClick()
                },
                onLongClick = onLongClick?.let { cb ->
                    {
                        fireHaptic()
                        cb()
                    }
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = keyDef.label,
            color = contentColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
