package com.tengwear.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.tengwear.calculator.ui.theme.CalcPaletteList
import com.tengwear.calculator.ui.theme.calcFunctionBg
import com.tengwear.calculator.ui.theme.calcFunctionText
import com.tengwear.calculator.ui.theme.md_onPrimaryContainer
import com.tengwear.calculator.ui.theme.md_primary
import com.tengwear.calculator.ui.theme.md_primaryContainer

/**
 * 配色主题设置：默认蓝 / 网易红 / 初音绿 / 天依蓝 / 哔哩粉。
 * 选中立即生效并持久化。
 */
@Composable
fun ColorThemeScreen(
    paletteId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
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
                    text = "配色主题",
                    color = md_primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(4.dp))

                CalcPaletteList.forEach { palette ->
                    val selected = palette.id == paletteId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) md_primaryContainer else calcFunctionBg)
                            .clickable { onSelect(palette.id) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 色块预览：主色圆底 + 容器色内点
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(palette.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(palette.primaryContainer)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (selected) "\u2713 ${palette.displayName}" else palette.displayName,
                            color = if (selected) md_onPrimaryContainer else calcFunctionText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Text(
                                text = "使用中",
                                color = md_onPrimaryContainer.copy(alpha = 0.8f),
                                fontSize = 8.sp
                            )
                        }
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
