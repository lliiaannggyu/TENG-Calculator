package com.tengwear.calculator.logic

/**
 * 亲戚称呼计算：从「我」出发的关系链 → 称谓。
 *
 * 关系码：f=父  m=母  h=夫  w=妻  s=子  d=女  ob=兄  lb=弟  os=姐  ls=妹
 * 先把显然的关系归约（如 爸爸的妻子 → 妈妈、哥哥的爸爸 → 爸爸），
 * 再查常见称谓表；查不到时返回 null（界面显示「暂无该称谓」）。
 */
object KinshipSolver {

    /** 十个关系键（关系码, 按钮文字） */
    val KEYS: List<Pair<String, String>> = listOf(
        "f" to "父", "m" to "母", "h" to "夫", "w" to "妻",
        "ob" to "兄", "lb" to "弟", "os" to "姐", "ls" to "妹",
        "s" to "子", "d" to "女"
    )

    private val LABELS: Map<String, String> = mapOf(
        "f" to "爸爸", "m" to "妈妈", "h" to "丈夫", "w" to "妻子",
        "ob" to "哥哥", "lb" to "弟弟", "os" to "姐姐", "ls" to "妹妹",
        "s" to "儿子", "d" to "女儿"
    )

    fun label(code: String): String = LABELS[code] ?: code

    /** 关系链的中文表达，如 "妈妈的爸爸的哥哥"；空链为「我」。 */
    fun expression(chain: List<String>): String =
        if (chain.isEmpty()) "我" else chain.joinToString("的") { label(it) }

    // ============ 归约规则（相邻两码 → 更短的关系链） ============

    private val REDUCTIONS: Map<String, List<String>> = mapOf(
        "h,w" to emptyList(), "w,h" to emptyList(),
        "f,w" to listOf("m"), "m,h" to listOf("f"),
        "ob,f" to listOf("f"), "lb,f" to listOf("f"),
        "os,f" to listOf("f"), "ls,f" to listOf("f"),
        "ob,m" to listOf("m"), "lb,m" to listOf("m"),
        "os,m" to listOf("m"), "ls,m" to listOf("m")
    )

    private fun reduce(chain: List<String>): List<String> {
        var c = chain.toMutableList()
        var changed = true
        while (changed) {
            changed = false
            var i = 0
            while (i < c.size - 1) {
                val rep = REDUCTIONS[c[i] + "," + c[i + 1]]
                if (rep != null) {
                    c = (c.subList(0, i) + rep + c.subList(i + 2, c.size)).toMutableList()
                    changed = true
                    break
                }
                i++
            }
        }
        return c
    }

    // ============ 称谓表 ============

    private val TERMS: Map<String, String> = mapOf(
        // 基本
        "f" to "爸爸", "m" to "妈妈", "h" to "丈夫", "w" to "妻子",
        "s" to "儿子", "d" to "女儿",
        "ob" to "哥哥", "lb" to "弟弟", "os" to "姐姐", "ls" to "妹妹",
        // 祖辈
        "f,f" to "爷爷", "f,m" to "奶奶", "m,f" to "外公", "m,m" to "外婆",
        "f,f,f" to "曾祖父", "f,f,m" to "曾祖母",
        // 父母的兄弟姐妹
        "f,ob" to "伯父", "f,lb" to "叔叔", "f,os" to "姑妈", "f,ls" to "姑妈",
        "m,ob" to "舅舅", "m,lb" to "舅舅", "m,os" to "姨妈", "m,ls" to "姨妈",
        // 他们的配偶
        "f,ob,w" to "伯母", "f,lb,w" to "婶婶", "f,os,h" to "姑父", "f,ls,h" to "姑父",
        "m,ob,w" to "舅妈", "m,lb,w" to "舅妈", "m,os,h" to "姨父", "m,ls,h" to "姨父",
        // 配偶的家人
        "h,f" to "公公", "h,m" to "婆婆", "w,f" to "岳父", "w,m" to "岳母",
        "h,ob" to "大伯子", "h,lb" to "小叔子", "h,os" to "大姑子", "h,ls" to "小姑子",
        "w,ob" to "大舅子", "w,lb" to "小舅子", "w,os" to "大姨子", "w,ls" to "小姨子",
        "s,w" to "儿媳", "d,h" to "女婿",
        "ob,w" to "嫂子", "lb,w" to "弟媳", "os,h" to "姐夫", "ls,h" to "妹夫",
        // 孙辈
        "s,s" to "孙子", "s,d" to "孙女", "d,s" to "外孙", "d,d" to "外孙女",
        // 兄弟姐妹的孩子
        "ob,s" to "侄子", "lb,s" to "侄子", "ob,d" to "侄女", "lb,d" to "侄女",
        "os,s" to "外甥", "ls,s" to "外甥", "os,d" to "外甥女", "ls,d" to "外甥女",
        // 堂 / 表兄弟姐妹（同辈，不区分长幼）
        "f,ob,s" to "堂兄弟", "f,ob,d" to "堂姐妹",
        "f,lb,s" to "堂兄弟", "f,lb,d" to "堂姐妹",
        "f,os,s" to "表兄弟", "f,os,d" to "表姐妹",
        "f,ls,s" to "表兄弟", "f,ls,d" to "表姐妹",
        "m,ob,s" to "表兄弟", "m,ob,d" to "表姐妹",
        "m,lb,s" to "表兄弟", "m,lb,d" to "表姐妹",
        "m,os,s" to "表兄弟", "m,os,d" to "表姐妹",
        "m,ls,s" to "表兄弟", "m,ls,d" to "表姐妹"
    )

    /** 返回称谓；空链返回「自己」，查不到返回 null。 */
    fun solve(chain: List<String>): String? {
        if (chain.isEmpty()) return "自己"
        val reduced = reduce(chain)
        if (reduced.isEmpty()) return "自己"
        return TERMS[reduced.joinToString(",")]
    }
}
