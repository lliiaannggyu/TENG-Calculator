package com.tengwear.calculator.logic

import android.content.Context

/**
 * 最近使用的功能（最多 3 个），供主界面记录、腕启小组件读取。
 *
 * 存储的是 MainActivity 的 screen id（与 ExtensionItems 的 id 一致），
 * 例如 "plot" / "chemistry" / "chem_calc"。
 */
object RecentFeatures {

    /** 腕启通过 open.extras 传给 MainActivity 的功能 id。 */
    const val EXTRA_FEATURE = "com.tengwear.calculator.extra.FEATURE"

    /** 小组件「全部功能」使用的目标 id，对应 MainActivity 的 SCREEN_EXTENSION。 */
    const val FEATURE_ALL = "extension"

    /** 小组件在腕启里的稳定 id，发布后不要修改。 */
    const val WIDGET_ID = "recent_features"

    const val MAX_COUNT = 3

    private const val PREFS_NAME = "recent_features"
    private const val KEY_IDS = "recent_feature_ids"
    private val lock = Any()

    fun record(context: Context, featureId: String) {
        if (featureId.isBlank()) return
        synchronized(lock) {
            val current = read(context)
            val updated = (listOf(featureId) + current.filter { it != featureId })
                .take(MAX_COUNT)
            prefs(context).edit().putString(KEY_IDS, updated.joinToString(",")).apply()
        }
    }

    fun list(context: Context): List<String> = synchronized(lock) {
        read(context)
    }

    private fun read(context: Context): List<String> {
        val raw = prefs(context).getString(KEY_IDS, null) ?: return emptyList()
        return raw.split(',')
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(MAX_COUNT)
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
