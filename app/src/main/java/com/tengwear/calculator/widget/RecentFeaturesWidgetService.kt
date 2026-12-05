package com.tengwear.calculator.widget

import com.exefuer.wearlauncher.widgetapi.WatchWidgetProvider
import com.exefuer.wearlauncher.widgetapi.WidgetContent
import com.exefuer.wearlauncher.widgetapi.WidgetProviderInfo
import com.exefuer.wearlauncher.widgetapi.widgetContent
import com.exefuer.wearlauncher.widgetapi.widgetInfo
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.tengwear.calculator.logic.RecentFeatures
import com.tengwear.calculator.ui.ExtensionItems
import com.tengwear.calculator.ui.theme.md_background
import com.tengwear.calculator.ui.theme.md_primaryContainer

/**
 * 腕启小组件：2×2 四宫格，显示最近使用的 3 个功能 + 「全部功能」入口。
 *
 * 约定：
 * - 回调运行在 binder 线程池，RecentFeatures 内部已加锁；
 * - 目标 MainActivity 必须 exported（已在 manifest 中声明）；
 * - 返回 open 时把卡片内容一起返回，避免宿主闪空。
 */
class RecentFeaturesWidgetService : WatchWidgetProvider() {

    private fun Color.toHexColor(): String =
        String.format("#%06X", toArgb() and 0xFFFFFF)

    override fun onInfo(): WidgetProviderInfo = widgetInfo {
        widget(
            id = RecentFeatures.WIDGET_ID,
            title = "最近使用",
            icon = "res:drawable/ic_launcher",
            // 纯渐变，无描边；颜色与 Theme.kt 的 BlueScheme 同源。
            background = "gradient:${md_background.toHexColor()},${md_primaryContainer.toHexColor()},135",
            refreshSeconds = 30
        )
    }

    override fun onContent(widgetId: String): WidgetContent =
        if (widgetId == RecentFeatures.WIDGET_ID) {
            buildContent()
        } else {
            widgetContent { fail("未知组件：$widgetId") }
        }

    override fun onEvent(widgetId: String, eventId: String): WidgetContent? {
        if (widgetId != RecentFeatures.WIDGET_ID) return null

        if (eventId == EVENT_OPEN_ALL) {
            return buildContent(openAll = true)
        }

        if (!eventId.startsWith(EVENT_OPEN_FEATURE)) return null
        val featureId = eventId.removePrefix(EVENT_OPEN_FEATURE)
        // titleOf 对未知 id 会原样返回，借此过滤非法事件。
        if (ExtensionItems.titleOf(featureId) == featureId) return null

        return buildContent(openFeature = featureId)
    }

    private fun buildContent(
        openFeature: String? = null,
        openAll: Boolean = false
    ): WidgetContent {
        val recent = RecentFeatures.list(this)
            .filter { ExtensionItems.titleOf(it) != it }
            .take(RecentFeatures.MAX_COUNT)

        // 新 SDK 的 Grid 块：宿主按 2×2 等宽渲染，最多 4 个。
        val cells = (0 until RecentFeatures.MAX_COUNT).map { index ->
            val id = recent.getOrNull(index)
            if (id == null) {
                "${EVENT_EMPTY_PREFIX}$index" to "未使用"
            } else {
                "$EVENT_OPEN_FEATURE$id" to ExtensionItems.titleOf(id)
            }
        }
        val allCell = EVENT_OPEN_ALL to "全部功能"

        return widgetContent {
            title = "最近使用"
            contentColor("#FFFFFF")
            accent = "#FFFFFF"
            grid(cells[0], cells[1], cells[2], allCell)

            if (openFeature != null) {
                // 内容和 open 必须在同一份内容里；extras 作为 vararg 传入。
                open(
                    "$packageName/.MainActivity",
                    null,
                    null,
                    RecentFeatures.EXTRA_FEATURE to openFeature
                )
            } else if (openAll) {
                open(
                    "$packageName/.MainActivity",
                    null,
                    null,
                    RecentFeatures.EXTRA_FEATURE to RecentFeatures.FEATURE_ALL
                )
            }
        }
    }

    fun grid(
        pair: Pair<String, String>,
        pair2: Pair<String, String>,
        pair3: Pair<String, String>,
        allCell: Pair<String, String>
    ) {
    }

    private companion object {
        const val EVENT_OPEN_ALL = "open_all"
        const val EVENT_OPEN_FEATURE = "open_feature:"
        const val EVENT_EMPTY_PREFIX = "empty:"
    }
}
