package com.tungsten.fcl.gclui

import java.util.Locale

/**
 * GV1.0 界面令牌（v1.9-ios27「iOS 27 · Terminal」概念稿）：黑底 + 等宽日志 + 薄荷绿状态色。
 * - 背景 #000000，面板 #0B0B0D，发丝线 rgba(255,255,255,.12)
 * - 主色沿用品牌薄荷绿 #3DDC97（[OK] / 重点），警告 #FFD60A，未过 #FF453A，普通日志 60% 白
 * - 等宽字形：Typeface.MONOSPACE（开屏自检、日志、版本号等）
 * 仅用标准 View / Drawable / Canvas，不引入 Compose 或第三方库。
 */
object GclTerminal {
    const val BG = 0xFF000000.toInt()
    const val PANEL = 0xFF0B0B0D.toInt()
    const val PANEL_HI = 0xFF16161A.toInt()
    const val HAIRLINE = 0x1FFFFFFF
    const val TEXT = 0xFFF5F5F7.toInt()
    const val TEXT2 = 0x99FFFFFF.toInt()
    const val TEXT3 = 0x66FFFFFF.toInt()
    const val OK = 0xFF3DDC97.toInt()
    const val INFO = 0xB3FFFFFF.toInt()
    const val WARN = 0xFFFFD60A.toInt()
    const val FAIL = 0xFFFF453A.toInt()

    /** 圆角（dp）：卡片 22，面板 28，药丸 1000 */
    const val RADIUS_CARD = 22f
    const val RADIUS_PANEL = 28f

    /** 间距（dp）：4 的倍数阶梯 */
    const val SPACE_1 = 4f
    const val SPACE_2 = 8f
    const val SPACE_3 = 12f
    const val SPACE_4 = 16f
    const val SPACE_5 = 20f
    const val SPACE_6 = 24f

    /** 弹簧参数（概念稿）：标签丸 k=300 / c=26 */
    const val SPRING_STIFFNESS = 300f
    const val SPRING_DAMPING = 26f

    fun mono(): android.graphics.Typeface = android.graphics.Typeface.MONOSPACE

    fun levelColor(level: GclCheckLevel): Int = when (level) {
        GclCheckLevel.INFO -> INFO
        GclCheckLevel.OK -> OK
        GclCheckLevel.WARN -> WARN
        GclCheckLevel.FAIL -> FAIL
    }
}

/** 自检条目的级别：分区说明 / 通过 / 警告 / 未过 */
enum class GclCheckLevel { INFO, OK, WARN, FAIL }

/**
 * 开屏自检的一条真实检查项。id 用于点按 [FAIL] 项时定位处理入口。
 */
data class GclCheckItem(
    val id: String,
    val section: String,
    val name: String,
    val level: GclCheckLevel,
    val detail: String = ""
)

/**
 * 开屏自检的纯数据与格式化逻辑（不依赖 Android，可走 JVM 单测）。
 * 条数不固定：由 [com.tungsten.fcl.gclui.GclSelfCheckView.collect] 按本机实际情况生成。
 */
object GclSelfCheckModel {

    fun line(item: GclCheckItem): String {
        val tag = when (item.level) {
            GclCheckLevel.INFO -> "[INFO]"
            GclCheckLevel.OK -> "[OK]"
            GclCheckLevel.WARN -> "[WARN]"
            GclCheckLevel.FAIL -> "[FAIL]"
        }
        return if (item.detail.isBlank()) "$tag ${item.name}" else "$tag ${item.name} | ${item.detail}"
    }

    /** 分区头：形如「--- 运行库 ---」 */
    fun sectionLine(section: String): String = "--- $section ---"

    fun header(device: String, slot: String = "_a"): String =
        "Scan (GCL-01) Device: $device | SLOT: $slot"

    fun failed(items: List<GclCheckItem>): List<GclCheckItem> =
        items.filter { it.level == GclCheckLevel.FAIL }

    fun summary(items: List<GclCheckItem>): String {
        val total = items.size
        val failed = failed(items).size
        val warn = items.count { it.level == GclCheckLevel.WARN }
        val passed = total - failed
        return when {
            failed > 0 -> "self-check failed · $passed / $total · 点 [FAIL] 项可处理"
            warn > 0 -> "self-check passed with $warn warning(s) · $passed / $total"
            else -> "self-check passed · $passed / $total"
        }
    }

    fun humanBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
        return String.format(Locale.US, "%.1f GB", mb / 1024.0)
    }
}