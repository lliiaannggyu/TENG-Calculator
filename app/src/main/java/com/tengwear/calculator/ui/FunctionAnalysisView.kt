package com.tengwear.calculator.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text
import com.tengwear.calculator.logic.FunctionAnalysis
import com.tengwear.calculator.logic.FunctionAnalyzer
import com.tengwear.calculator.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 函数绘图「分析」页：奇偶性、定义域、增减性、单调区间、最高点 / 最低点。
 * 计算放在后台线程，避免阻塞界面。
 */
@Composable
fun PlotAnalysisView(
    expression: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var analysis by remember(expression) { mutableStateOf<FunctionAnalysis?>(null) }

    LaunchedEffect(expression) {
        analysis = withContext(Dispatchers.Default) {
            runCatching { FunctionAnalyzer.analyze(expression) }.getOrNull()
        }
    }

    BackHandler(enabled = true) { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "函数分析",
            color = md_primary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = "y = ${prettyExpression(expression)}",
            color = md_onSurfaceVariant,
            fontSize = 10.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))

        val a = analysis
        if (a == null) {
            Text(
                text = "分析中…",
                color = md_onSurfaceVariant,
                fontSize = 11.sp,
                modifier = Modifier.padding(vertical = 10.dp)
            )
        } else {
            AnalysisCard("奇偶性", a.parity)
            AnalysisCard("定义域", a.domain)
            AnalysisCard("增减性", a.monotonicity)
            AnalysisCard("最高点", a.maxPoint)
            AnalysisCard("最低点", a.minPoint)
            AnalysisCard(value = "单调区间") {
                if (a.increasing.isEmpty() && a.decreasing.isEmpty()) {
                    Text("—", color = md_onSurfaceVariant, fontSize = 11.sp)
                } else {
                    a.increasing.take(8).forEach { iv ->
                        Text(
                            text = "\u2197 $iv 递增",
                            color = md_tertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (a.increasing.size > 8) {
                        Text(
                            text = "… 共 ${a.increasing.size} 个递增区间",
                            color = md_onSurfaceVariant,
                            fontSize = 9.sp
                        )
                    }
                    a.decreasing.take(8).forEach { iv ->
                        Text(
                            text = "\u2198 $iv 递减",
                            color = md_secondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (a.decreasing.size > 8) {
                        Text(
                            text = "… 共 ${a.decreasing.size} 个递减区间",
                            color = md_onSurfaceVariant,
                            fontSize = 9.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "数值分析结果，仅供参考",
                color = md_onSurfaceVariant.copy(alpha = 0.6f),
                fontSize = 8.sp
            )
        }

        Spacer(Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(calcFunctionBg)
                .clickable { onBack() }
                .padding(horizontal = 16.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "返回绘图",
                color = calcFunctionText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun AnalysisCard(title: String, value: String) {
    AnalysisCard(value = title) {
        Text(
            text = value,
            color = md_onSurface,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AnalysisCard(value: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(calcFunctionBg)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = value,
            color = md_onSurfaceVariant,
            fontSize = 10.sp
        )
        Spacer(Modifier.height(2.dp))
        content()
    }
}
