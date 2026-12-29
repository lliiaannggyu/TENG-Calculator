package com.tengwear.calculator.logic

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.tengwear.calculator.data.SettingsRepository
import com.tengwear.calculator.ui.ExtensionItems
import com.tengwear.calculator.ui.ScreenStyle
import com.tengwear.calculator.ui.theme.CalcColorState
import com.tengwear.calculator.ui.theme.calcPaletteById

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SettingsRepository(application)

    init {
        // 把持久化的配色应用到全局调色板（各颜色的 getter 会驱动界面重组）
        CalcColorState.palette = calcPaletteById(repo.colorTheme)
    }

    // ============ 显示缩放 ============

    var scaleFactor by mutableFloatStateOf(repo.scaleFactor)
        private set

    fun increaseScale() = updateScale(scaleFactor + SettingsRepository.SCALE_STEP)
    fun decreaseScale() {
        val next = scaleFactor - SettingsRepository.SCALE_STEP
        updateScale(next.coerceAtLeast(SettingsRepository.MIN_SCALE))
    }
    fun resetScale() = updateScale(SettingsRepository.DEFAULT_SCALE)

    private fun updateScale(value: Float) {
        scaleFactor = value
        repo.scaleFactor = value
    }

    // ============ 键盘震动 ============

    var hapticEnabled by mutableStateOf(repo.hapticEnabled)
        private set

    fun toggleHaptic() {
        hapticEnabled = !hapticEnabled
        repo.hapticEnabled = hapticEnabled
    }

    // ============ 右滑禁止返回 ============

    var blockSwipeExit by mutableStateOf(repo.blockSwipeExit)
        private set

    fun toggleBlockSwipeExit() {
        blockSwipeExit = !blockSwipeExit
        repo.blockSwipeExit = blockSwipeExit
    }

    // ============ 首次启动引导 ============

    fun isFirstLaunchShown(): Boolean = repo.firstLaunchShown

    fun markFirstLaunchShown() {
        repo.firstLaunchShown = true
    }

    // ============ 屏幕样式 ============

    var screenStyle by mutableStateOf(ScreenStyle.fromName(repo.screenStyle))
        private set

    fun updateScreenStyle(style: ScreenStyle) {
        screenStyle = style
        repo.screenStyle = style.name
    }

    // ============ 配色主题 ============

    var colorTheme by mutableStateOf(calcPaletteById(repo.colorTheme).id)
        private set

    fun updateColorTheme(id: String) {
        val palette = calcPaletteById(id)
        colorTheme = palette.id
        repo.colorTheme = palette.id
        CalcColorState.palette = palette
    }

    // ============ 功能拓展排序 ============

    var extensionOrder by mutableStateOf(parseOrder(repo.extensionOrder))
        private set

    fun moveExtensionUp(index: Int) {
        if (index <= 0) return
        moveExtension(index, index - 1)
    }

    fun moveExtensionDown(index: Int) {
        if (index < 0) return
        if (index >= currentEffectiveOrder().size - 1) return
        moveExtension(index, index + 1)
    }

    private fun moveExtension(fromIndex: Int, toIndex: Int) {
        val effective = currentEffectiveOrder().toMutableList()
        if (fromIndex !in effective.indices) return
        if (toIndex !in effective.indices) return
        val item = effective.removeAt(fromIndex)
        effective.add(toIndex, item)
        extensionOrder = effective
        repo.extensionOrder = effective.joinToString(",")
    }

    fun resetExtensionOrder() {
        extensionOrder = emptyList()
        repo.extensionOrder = ""
    }

    fun currentEffectiveOrder(): List<String> {
        // 默认顺序唯一来源是 ExtensionItems.defaultOrder，避免两处列表不同步漏掉新功能。
        val defaultOrder = ExtensionItems.defaultOrder
        val custom = extensionOrder
        val result = mutableListOf<String>()
        for (id in custom) {
            if (id in defaultOrder && id !in result) result.add(id)
        }
        for (id in defaultOrder) {
            if (id !in result) result.add(id)
        }
        return result
    }

    private fun parseOrder(s: String): List<String> {
        if (s.isBlank()) return emptyList()
        return s.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
}