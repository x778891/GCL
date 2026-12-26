package com.tungsten.fcl.gclui

import android.content.Context
import android.os.Build
import android.os.StatFs
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.tungsten.fcl.setting.ConfigHolder
import com.tungsten.fclauncher.utils.FCLPath
import java.io.File

/**
 * GV1.0 开屏自检（v1.9-ios27「iOS 27 · Terminal」概念稿 01）：
 * 黑底等宽日志按真实检查项逐行刷出（[OK] 绿 / [WARN] 黄 / [FAIL] 红），
 * 全部刷完或任一处点按即跳过，淡出后交还主界面。未过项（[FAIL]）可点按进入处理。
 * 条数不固定，由当前机器的真实目录与配置决定；不需要任何 Android 权限。
 */
class GclSelfCheckView(context: Context) : FrameLayout(context) {

    interface Listener {
        fun onDone()
        fun onFix(item: GclCheckItem)
    }

    var listener: Listener? = null

    private val handler = Handler(Looper.getMainLooper())
    private val column = LinearLayout(context)
    private val scroll = ScrollView(context)
    private var pending: List<GclCheckItem> = emptyList()
    private var cursor = 0
    private var lastSection: String? = null
    private var finished = false
    private var released = false

    private val tick = object : Runnable {
        override fun run() {
            if (released || finished) return
            if (cursor >= pending.size) {
                finish()
                return
            }
            val item = pending[cursor++]
            addItemRow(item)
            scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
            handler.postDelayed(this, if (item.level == GclCheckLevel.FAIL) 240L else 70L)
        }
    }

    init {
        setBackgroundColor(GclTerminal.BG)
        isClickable = true
        setOnClickListener { skip() }
        scroll.isVerticalScrollBarEnabled = false
        column.orientation = LinearLayout.VERTICAL
        val pad = GclTheme.dp(context, 20)
        column.setPadding(pad, GclTheme.dp(context, 40), pad, GclTheme.dp(context, 28))
        scroll.addView(column, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        addView(scroll, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        val logo = TextView(context).apply {
            text = "GCL"
            setTextColor(GclTerminal.OK)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 30f)
            typeface = GclTerminal.mono()
            letterSpacing = 0.18f
            includeFontPadding = false
        }
        column.addView(logo)
        val hint = TextView(context).apply {
            text = "GV1.0 · Terminal self-check · 点按跳过"
            setTextColor(GclTerminal.TEXT3)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = GclTerminal.mono()
            setPadding(0, GclTheme.dp(context, 6), 0, GclTheme.dp(context, 12))
        }
        column.addView(hint)
    }

    /** 开始逐行刷出自检日志 */
    fun start(items: List<GclCheckItem>) {
        pending = items
        cursor = 0
        lastSection = null
        finished = false
        val head = TextView(context).apply {
            text = GclSelfCheckModel.header("${Build.MANUFACTURER} ${Build.MODEL}")
            setTextColor(GclTerminal.TEXT2)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = GclTerminal.mono()
            setPadding(0, 0, 0, GclTheme.dp(context, 4))
        }
        column.addView(head)
        if (GclMotion.reduceMotion(context)) {
            while (cursor < pending.size) addItemRow(pending[cursor++])
            scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
            finished = true
            addSummaryRow()
            handler.postDelayed({ if (!released) listener?.onDone() }, 900L)
            return
        }
        handler.postDelayed(tick, 180L)
    }

    /** 点按任意处：立刻刷完剩余行并收尾 */
    fun skip() {
        if (finished) return
        handler.removeCallbacks(tick)
        while (cursor < pending.size) addItemRow(pending[cursor++])
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
        finish()
    }

    private fun addItemRow(item: GclCheckItem) {
        if (item.section.isNotEmpty() && item.section != lastSection) {
            lastSection = item.section
            val sec = TextView(context).apply {
                text = GclSelfCheckModel.sectionLine(item.section)
                setTextColor(GclTerminal.TEXT3)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                typeface = GclTerminal.mono()
                setPadding(0, GclTheme.dp(context, 12), 0, GclTheme.dp(context, 2))
            }
            column.addView(sec)
        }
        val tv = TextView(context).apply {
            text = GclSelfCheckModel.line(item)
            setTextColor(GclTerminal.levelColor(item.level))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = GclTerminal.mono()
            setLineSpacing(0f, 1.2f)
            if (item.level == GclCheckLevel.FAIL) {
                setPadding(0, GclTheme.dp(context, 4), 0, GclTheme.dp(context, 4))
                setOnClickListener {
                    performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK)
                    listener?.onFix(item)
                    skip()
                }
            }
        }
        column.addView(tv)
    }

    private fun addSummaryRow() {
        val failed = GclSelfCheckModel.failed(pending).isNotEmpty()
        val tv = TextView(context).apply {
            text = "> " + GclSelfCheckModel.summary(pending)
            setTextColor(if (failed) GclTerminal.FAIL else GclTerminal.OK)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = GclTerminal.mono()
            setPadding(0, GclTheme.dp(context, 14), 0, 0)
        }
        column.addView(tv)
    }

    private fun finish() {
        if (finished) return
        finished = true
        handler.removeCallbacks(tick)
        addSummaryRow()
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
        if (GclMotion.reduceMotion(context)) {
            listener?.onDone()
            return
        }
        handler.postDelayed({
            if (released) return@postDelayed
            animate().alpha(0f).setDuration(240L).withEndAction { listener?.onDone() }.start()
        }, 520L)
    }

    override fun onDetachedFromWindow() {
        released = true
        handler.removeCallbacks(tick)
        super.onDetachedFromWindow()
    }

    companion object {
        /** 按本机实际情况生成真实检查项（存储 / 运行库 / 插件与补丁 / 配置与空间），条数不固定 */
        fun collect(@Suppress("UNUSED_PARAMETER") ctx: Context): List<GclCheckItem> {
            val out = ArrayList<GclCheckItem>()
            out.add(
                GclCheckItem(
                    "env", "环境", "设备", GclCheckLevel.INFO,
                    "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})"
                )
            )

            fun pathCheck(id: String, section: String, name: String, path: String?, wantDir: Boolean) {
                if (path.isNullOrBlank()) {
                    out.add(GclCheckItem(id, section, name, GclCheckLevel.FAIL, "路径未初始化"))
                    return
                }
                val f = File(path)
                val ok = if (wantDir) f.isDirectory else f.isFile
                out.add(
                    GclCheckItem(
                        id, section, name,
                        if (ok) GclCheckLevel.OK else GclCheckLevel.FAIL,
                        if (ok) f.name else "缺失：${f.absolutePath}"
                    )
                )
            }

            // 存储与目录
            pathCheck("data", "存储", "数据目录", FCLPath.FILES_DIR, true)
            val dataDir = FCLPath.FILES_DIR
            if (!dataDir.isNullOrBlank()) {
                val writable = runCatching { File(dataDir).canWrite() }.getOrDefault(false)
                out.add(
                    GclCheckItem(
                        "data_write", "存储", "数据目录可写",
                        if (writable) GclCheckLevel.OK else GclCheckLevel.FAIL, File(dataDir).name
                    )
                )
            }
            pathCheck("log", "存储", "日志目录", FCLPath.LOG_DIR, true)

            // 运行库（内置运行库齐备才允许进入启动器，与 SplashActivity 口径一致）
            pathCheck("lwjgl", "运行库", "LWJGL", FCLPath.LWJGL_DIR, true)
            pathCheck("cacio", "运行库", "Caciocavallo", FCLPath.CACIOCAVALLO_17_DIR, true)
            pathCheck("jre21", "运行库", "Java 运行时 21", FCLPath.JAVA_21_PATH, true)
            pathCheck("jna", "运行库", "JNA", FCLPath.JNA_PATH, true)

            // 插件与补丁
            pathCheck("patcher", "插件与补丁", "MioLibPatcher", FCLPath.LIB_PATCHER_PATH, false)
            pathCheck("wrapper", "插件与补丁", "MioLaunchWrapper", FCLPath.MIO_LAUNCH_WRAPPER, false)
            pathCheck("plugins", "插件与补丁", "插件目录", FCLPath.PLUGIN_DIR, true)

            // 配置与空间
            val configOk = runCatching { ConfigHolder.isInit() }.getOrDefault(false)
            out.add(
                GclCheckItem(
                    "config", "配置与空间", "配置",
                    if (configOk) GclCheckLevel.OK else GclCheckLevel.WARN,
                    if (configOk) "已加载" else "未加载（首次启动会初始化）"
                )
            )
            if (!dataDir.isNullOrBlank()) {
                val free = runCatching { StatFs(dataDir).availableBytes }.getOrDefault(0L)
                val enough = free >= 512L * 1024L * 1024L
                out.add(
                    GclCheckItem(
                        "space", "配置与空间", "可用空间",
                        if (enough) GclCheckLevel.OK else GclCheckLevel.WARN,
                        GclSelfCheckModel.humanBytes(free)
                    )
                )
            }
            return out
        }
    }
}