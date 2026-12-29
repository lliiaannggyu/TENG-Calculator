package com.tengwear.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import com.tengwear.calculator.ui.theme.calcFunctionBg
import com.tengwear.calculator.ui.theme.calcFunctionText
import com.tengwear.calculator.ui.theme.md_onPrimaryContainer
import com.tengwear.calculator.ui.theme.md_onSurfaceVariant
import com.tengwear.calculator.ui.theme.md_primary
import com.tengwear.calculator.ui.theme.md_primaryContainer

/**
 * 屏幕样式设置：自动适配 / 圆屏 / 方屏。
 * 选中立即生效并持久化；自动适配跟随系统报告的屏幕形状。
 */
@Composable
fun ScreenStyleScreen(
    screenStyle: ScreenStyle,
    isScreenRound: Boolean,
    onSelect: (ScreenStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val detected = if (isScreenRound) "圆屏" else "方屏"

    AppScaffold {
        ScreenScaffold(timeText = { ScreenTimeText() }) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "屏幕样式",
                    color = md_primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(4.dp))

                ScreenStyle.entries.forEach { style ->
                    val selected = style == screenStyle
                    val subtitle = when (style) {
                        ScreenStyle.Auto -> "跟随系统（当前检测：$detected）"
                        ScreenStyle.Round -> "固定使用圆屏布局"
                        ScreenStyle.Square -> "固定使用方屏布局"
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) md_primaryContainer else calcFunctionBg)
                            .clickable { onSelect(style) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (selected) "✓ ${style.displayName}" else style.displayName,
                            color = if (selected) md_onPrimaryContainer else calcFunctionText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = subtitle,
                            color = if (selected) md_onPrimaryContainer.copy(alpha = 0.8f) else md_onSurfaceVariant,
                            fontSize = 8.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(calcFunctionBg)
                        .clickable { onDismiss() }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "返回",
                        color = calcFunctionText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
