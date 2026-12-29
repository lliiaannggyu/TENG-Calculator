package com.tengwear.calculator.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.ScrollInfoProvider
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import androidx.wear.compose.foundation.rotary.RotaryScrollableDefaults
import androidx.wear.compose.foundation.rotary.rotaryScrollable
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScrollIndicatorDefaults
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.SurfaceTransformation as wearSurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.TimeText
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight as wearTransformedHeight
import com.tengwear.calculator.ui.theme.calcFunctionBg
import com.tengwear.calculator.ui.theme.calcFunctionText

/**
 * 圆屏 / 方屏两套列表状态。圆屏使用 Wear 的 TransformingLazyColumn（带缩放形变），
 * 方屏使用普通 LazyColumn —— 与 WearPomodoro 的方屏适配方式一致。
 */
@Stable
class WearListState internal constructor(
    internal val round: TransformingLazyColumnState,
    internal val square: LazyListState,
)

@Composable
fun rememberWearListState(): WearListState {
    val round = rememberTransformingLazyColumnState()
    val square = rememberLazyListState()
    return remember(round, square) { WearListState(round, square) }
}

/**
 * 列表项作用域：圆屏时携带 TransformingLazyColumn 的 ItemScope 以应用形变，
 * 方屏时为 null（不做任何形变）。
 */
class WearListItemScope internal constructor(
    internal val roundScope: TransformingLazyColumnItemScope?,
)

/** 圆屏走 Wear 的 transformedHeight，方屏原样返回（不缩放高度）。 */
fun Modifier.transformedHeight(scope: WearListItemScope, spec: TransformationSpec): Modifier {
    val round = scope.roundScope ?: return this
    return this.wearTransformedHeight(round, spec)
}

/** 圆屏委托给 Wear 的 SurfaceTransformation（材质表面的形变），方屏返回 null（无形变）。 */
fun WearListItemScope.SurfaceTransformation(spec: TransformationSpec): SurfaceTransformation? {
    val round = roundScope ?: return null
    return round.wearSurfaceTransformation(spec)
}

/** 自适应列表 DSL：与 TransformingLazyColumn 的 item / items 用法保持一致。 */
class WearListScope internal constructor(
    private val addItem: (key: Any?, content: @Composable WearListItemScope.() -> Unit) -> Unit,
    private val addItems: (
        count: Int,
        key: ((index: Int) -> Any)?,
        content: @Composable WearListItemScope.(index: Int) -> Unit,
    ) -> Unit,
) {
    fun item(key: Any? = null, content: @Composable WearListItemScope.() -> Unit) {
        addItem(key, content)
    }

    fun items(
        count: Int,
        key: ((index: Int) -> Any)? = null,
        content: @Composable WearListItemScope.(index: Int) -> Unit,
    ) {
        addItems(count, key, content)
    }
}

/**
 * 圆屏 → TransformingLazyColumn（Wear 的缩放形变列表）；
 * 方屏 → 普通 LazyColumn + 表冠滚动（rotaryScrollable），不做任何缩放形变。
 */
@Composable
fun WearListColumn(
    state: WearListState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: WearListScope.() -> Unit,
) {
    if (LocalScreenStyle.current != ScreenStyle.Square) {
        val spec = rememberTransformationSpec()
        TransformingLazyColumn(
            state = state.round,
            contentPadding = contentPadding,
            modifier = modifier,
            verticalArrangement = verticalArrangement
        ) {
            val column = this
            val scope = WearListScope(
                addItem = { key, itemContent ->
                    column.item(key = key) {
                        WearListItemScope(roundScope = this).itemContent()
                    }
                },
                addItems = { count, key, itemContent ->
                    column.items(count = count, key = key) { index ->
                        WearListItemScope(roundScope = this).itemContent(index)
                    }
                },
            )
            scope.content()
        }
    } else {
        val focusRequester = remember { FocusRequester() }
        val overscrollEffect = rememberOverscrollEffect()
        LazyColumn(
            state = state.square,
            contentPadding = contentPadding,
            modifier = modifier
                .requestFocusOnHierarchyActive()
                .rotaryScrollable(
                    behavior = RotaryScrollableDefaults.behavior(state.square),
                    focusRequester = focusRequester,
                    overscrollEffect = overscrollEffect,
                ),
            verticalArrangement = verticalArrangement,
            overscrollEffect = overscrollEffect,
        ) {
            val column = this
            val scope = WearListScope(
                addItem = { key, itemContent ->
                    column.item(key = key) {
                        WearListItemScope(roundScope = null).itemContent()
                    }
                },
                addItems = { count, key, itemContent ->
                    column.items(count = count, key = key) { index ->
                        WearListItemScope(roundScope = null).itemContent(index)
                    }
                },
            )
            scope.content()
        }
    }
}

/**
 * 屏级 Scaffold：
 * - 圆屏：沿用原有的 ScreenScaffold(scrollState = TransformingLazyColumnState)，保留 EdgeButton；
 * - 方屏：用通用的 ScreenScaffold(scrollInfoProvider = LazyListState)，配直线滚动指示器，
 *   不显示 EdgeButton（方屏的返回按钮放在列表末尾，见 [SquareBackFooter]）。
 */
@Composable
fun WearScreenScaffold(
    scrollState: WearListState,
    modifier: Modifier = Modifier,
    timeText: (@Composable () -> Unit)? = { ScreenTimeText() },
    edgeButton: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable BoxScope.(PaddingValues) -> Unit,
) {
    if (LocalScreenStyle.current != ScreenStyle.Square) {
        if (edgeButton != null) {
            ScreenScaffold(
                scrollState = scrollState.round,
                edgeButton = edgeButton,
                modifier = modifier,
                timeText = timeText,
                content = content,
            )
        } else {
            ScreenScaffold(
                scrollState = scrollState.round,
                modifier = modifier,
                timeText = timeText,
                content = content,
            )
        }
    } else {
        val squareState = scrollState.square
        val scrollInfoProvider = remember(squareState) { ScrollInfoProvider(squareState) }
        ScreenScaffold(
            modifier = modifier,
            scrollInfoProvider = scrollInfoProvider,
            timeText = timeText,
            scrollIndicator = {
                SquareScrollIndicator(
                    state = squareState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 2.dp)
                )
            },
            content = content,
        )
    }
}

/**
 * 方屏直线滚动指示器（WearPomodoro 的方屏指示器思路）。
 * Wear Compose 1.5 没有 LazyListState.scrollIndicatorState，这里用 layoutInfo 估算位置与长度。
 */
@Composable
private fun SquareScrollIndicator(state: LazyListState, modifier: Modifier = Modifier) {
    val colors = ScrollIndicatorDefaults.colors()
    val strokeWidth = 4.dp
    val metrics by remember(state) {
        derivedStateOf {
            val info = state.layoutInfo
            val total = info.totalItemsCount
            val visible = info.visibleItemsInfo.size
            if (total <= 1 || visible <= 0) return@derivedStateOf null
            if (!state.canScrollBackward && !state.canScrollForward) return@derivedStateOf null
            val maxFirst = (total - 1).coerceAtLeast(1)
            val position = (state.firstVisibleItemIndex.toFloat() / maxFirst).coerceIn(0f, 1f)
            val fraction = (visible.toFloat() / total).coerceIn(0.25f, 0.7f)
            position to fraction
        }
    }
    val current = metrics ?: return
    val position by animateFloatAsState(current.first, label = "squareScrollPosition")
    val fraction by animateFloatAsState(current.second, label = "squareScrollSize")

    Canvas(modifier.size(width = strokeWidth, height = 44.dp + strokeWidth)) {
        val stroke = strokeWidth.toPx()
        val top = stroke / 2f
        val bottom = size.height - top
        val trackLength = bottom - top
        val thumbStart = top + position * (1f - fraction) * trackLength
        val thumbEnd = thumbStart + fraction * trackLength
        val gap = 2.dp.toPx() + stroke
        if (thumbStart - gap > top) {
            drawLine(
                colors.trackColor,
                Offset(center.x, top),
                Offset(center.x, thumbStart - gap),
                stroke,
                StrokeCap.Round
            )
        }
        if (thumbEnd + gap < bottom) {
            drawLine(
                colors.trackColor,
                Offset(center.x, thumbEnd + gap),
                Offset(center.x, bottom),
                stroke,
                StrokeCap.Round
            )
        }
        drawLine(
            colors.indicatorColor,
            Offset(center.x, thumbStart),
            Offset(center.x, thumbEnd),
            stroke,
            StrokeCap.Round
        )
    }
}

/**
 * 方屏的返回按钮：圆屏时 EdgeButton 贴在屏幕底部边缘，方屏则放在列表末尾居中。
 * 用法：在列表内容最后 `if (LocalScreenStyle.current == ScreenStyle.Square) item { SquareBackFooter(...) }`。
 */
@Composable
fun SquareBackFooter(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(calcFunctionBg)
                .clickable { onClick() }
                .padding(horizontal = 18.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = calcFunctionText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
