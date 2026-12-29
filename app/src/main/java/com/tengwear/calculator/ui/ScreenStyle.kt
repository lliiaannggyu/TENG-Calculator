package com.tengwear.calculator.ui

import androidx.compose.runtime.compositionLocalOf

/**
 * 屏幕形状样式（参照 WearPomodoro 的屏幕样式机制）。
 *
 * - [Auto] 跟随系统报告的屏幕形状（LocalConfiguration.isScreenRound）；
 * - [Round] / [Square] 手动固定使用圆屏 / 方屏布局。
 */
enum class ScreenStyle {
    Auto,
    Round,
    Square;

    fun resolve(isScreenRound: Boolean): ScreenStyle = when (this) {
        Auto -> if (isScreenRound) Round else Square
        Round, Square -> this
    }

    val displayName: String
        get() = when (this) {
            Auto -> "自动适配"
            Round -> "圆屏"
            Square -> "方屏"
        }

    companion object {
        fun fromName(name: String?): ScreenStyle =
            entries.firstOrNull { it.name == name } ?: Auto
    }
}

/**
 * 当前生效的屏幕样式（已由 [ScreenStyle.resolve] 解析为 Round 或 Square）。
 * 由 MainActivity 在根部提供，列表/Scaffold 等组件据此选择圆屏或方屏实现。
 */
val LocalScreenStyle = compositionLocalOf { ScreenStyle.Round }
