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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text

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
    // 圆屏底部是弧形的：满宽矩形宫格的四角会超出圆形显示区被裁掉，
    // 因此圆屏下按可用高度缩窄并居中，方屏 / 长方形屏则铺满可用区域。
    val isRoundStyle = LocalScreenStyle.current == ScreenStyle.Round
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val gap = 4.dp
        val rowCount = rows.size
        val gridWidth = if (isRoundStyle) {
            minOf(maxWidth * 0.92f, maxHeight * 0.94f)
        } else {
            maxWidth * 0.92f
        }
        val gridHeight = if (isRoundStyle) maxHeight * 0.97f else maxHeight
        val rowHeight = (gridHeight - gap * (rowCount - 1)) / rowCount
        val numberFontSize: TextUnit = (rowHeight.value * 0.46f).sp
        val smallFontSize: TextUnit = (rowHeight.value * 0.34f).sp

        Column(
            modifier = Modifier
                .width(gridWidth)
                .height(gridHeight),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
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
