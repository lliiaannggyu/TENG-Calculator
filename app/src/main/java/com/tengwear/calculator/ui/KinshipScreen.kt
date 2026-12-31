package com.tengwear.calculator.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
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
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.tengwear.calculator.logic.KinshipSolver
import com.tengwear.calculator.ui.theme.*

/**
 * 亲戚计算器：从「我」开始，依次按关系键（父/母/夫/妻/兄/弟/姐/妹/子/女）拼出关系链，
 * 实时显示对应的称谓，如 妈妈的爸爸 → 外公。
 */
@Composable
fun KinshipScreen(onDismiss: () -> Unit) {
    var chain by remember { mutableStateOf(emptyList<String>()) }
    val result = remember(chain) { KinshipSolver.solve(chain) }
    val hasResult = chain.isNotEmpty() && result != null

    AppScaffold {
        ScreenScaffold(timeText = { ScreenTimeText() }) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "亲戚计算器",
                    color = md_primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (chain.isEmpty()) "从「我」开始" else KinshipSolver.expression(chain),
                    color = md_onSurfaceVariant,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = when {
                        chain.isEmpty() -> "点下面按钮，逐级选择关系"
                        result != null -> result
                        else -> "暂无该称谓，试试别的组合"
                    },
                    color = if (hasResult) md_primary else md_onSurfaceVariant,
                    fontSize = if (hasResult) 20.sp else 10.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))

                val rows = listOf(
                    KinshipSolver.KEYS.subList(0, 4),
                    KinshipSolver.KEYS.subList(4, 8),
                    KinshipSolver.KEYS.subList(8, 10) +
                        listOf("\u232B" to "\u232B", "CLEAR" to "清空")
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            row.forEach { (code, label) ->
                                val isControl = code == "\u232B" || code == "CLEAR"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(27.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isControl) calcFunctionBg else calcOperatorBg)
                                        .clickable {
                                            when (code) {
                                                "\u232B" -> if (chain.isNotEmpty()) chain = chain.dropLast(1)
                                                "CLEAR" -> chain = emptyList()
                                                else -> chain = chain + code
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isControl) calcFunctionText else calcOperatorText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(calcFunctionBg)
                        .clickable { onDismiss() }
                        .padding(horizontal = 16.dp, vertical = 5.dp)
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
