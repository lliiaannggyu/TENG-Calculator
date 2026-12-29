package com.tengwear.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import androidx.wear.compose.material3.TimeTextDefaults

/**
 * 顶部时间显示（参照 WearPomodoro）：
 * - 圆屏：沿用 Wear 的弧形 [TimeText]；
 * - 方屏：直线、居中的时间文本，取 [TimeTextDefaults] 的时间格式、颜色、字号与背景。
 *
 * 形状跟随 [LocalScreenStyle]（Auto 时由系统报告的屏幕形状解析而来），
 * 因此手动切换「屏幕样式」时顶部时间也会随之切换。
 */
@Composable
fun ScreenTimeText() {
    if (LocalScreenStyle.current == ScreenStyle.Round) {
        TimeText()
        return
    }
    val timeSource = TimeTextDefaults.rememberTimeSource(TimeTextDefaults.timeFormat())
    val timeStyle = TimeTextDefaults.timeTextStyle()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(TimeTextDefaults.ContentPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        Text(
            text = timeSource.currentTime(),
            modifier = Modifier
                .background(TimeTextDefaults.backgroundColor(), CircleShape)
                .padding(horizontal = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = timeStyle.color,
            fontSize = timeStyle.fontSize,
            fontFamily = timeStyle.fontFamily,
            fontWeight = timeStyle.fontWeight,
            maxLines = 1,
        )
    }
}
