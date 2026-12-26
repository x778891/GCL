package com.tungsten.fcl.gclui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * GV1.0 开屏 Terminal 自检「真检查项」的格式化回归（纯 JVM，不依赖 Android）。
 */
class GclSelfCheckModelTest {

    private fun item(id: String, level: GclCheckLevel, detail: String = "") =
        GclCheckItem(id, "存储", "项目-$id", level, detail)

    @Test
    fun lineCarriesLevelTagAndName() {
        assertEquals("[OK] 数据目录 | files", GclSelfCheckModel.line(GclCheckItem("data", "存储", "数据目录", GclCheckLevel.OK, "files")))
        assertEquals("[FAIL] 日志目录 | 缺失：/x/log", GclSelfCheckModel.line(GclCheckItem("log", "存储", "日志目录", GclCheckLevel.FAIL, "缺失：/x/log")))
        assertEquals("[WARN] 可用空间 | 100.0 MB", GclSelfCheckModel.line(GclCheckItem("space", "存储", "可用空间", GclCheckLevel.WARN, "100.0 MB")))
        assertEquals("[INFO] 设备", GclSelfCheckModel.line(GclCheckItem("env", "环境", "设备", GclCheckLevel.INFO)))
        assertEquals("[OK] NV", GclSelfCheckModel.line(GclCheckItem("nv", "硬件", "NV", GclCheckLevel.OK)))
        assertTrue(GclSelfCheckModel.sectionLine("运行库").contains("运行库"))
    }

    @Test
    fun summaryCountsPassWarnAndFail() {
        val allOk = listOf(item("a", GclCheckLevel.OK), item("b", GclCheckLevel.OK), item("c", GclCheckLevel.OK))
        assertEquals("self-check passed · 3 / 3", GclSelfCheckModel.summary(allOk))

        val withWarn = allOk + item("d", GclCheckLevel.WARN)
        assertEquals("self-check passed with 1 warning(s) · 4 / 4", GclSelfCheckModel.summary(withWarn))

        val withFail = withWarn + item("e", GclCheckLevel.FAIL) + item("f", GclCheckLevel.FAIL)
        val s = GclSelfCheckModel.summary(withFail)
        assertEquals("self-check failed · 4 / 6 · 点 [FAIL] 项可处理", s)
        assertEquals(2, GclSelfCheckModel.failed(withFail).size)
        assertEquals(listOf("e", "f"), GclSelfCheckModel.failed(withFail).map { it.id })
    }

    @Test
    fun countIsNotFixed() {
        // 条数不固定：真实检查项列表随机器而变，这里只要求模型对任意条数都稳定
        val two = listOf(item("a", GclCheckLevel.OK), item("b", GclCheckLevel.OK))
        val five = two + listOf(item("c", GclCheckLevel.OK), item("d", GclCheckLevel.WARN), item("e", GclCheckLevel.FAIL))
        assertEquals("self-check passed · 2 / 2", GclSelfCheckModel.summary(two))
        assertTrue(GclSelfCheckModel.summary(five).startsWith("self-check failed · 4 / 5"))
    }

    @Test
    fun humanBytesReadsNaturally() {
        assertEquals("512 B", GclSelfCheckModel.humanBytes(512))
        assertEquals("1.0 KB", GclSelfCheckModel.humanBytes(1024))
        assertEquals("1.5 MB", GclSelfCheckModel.humanBytes(1024L * 1024L * 3L / 2L))
        assertEquals("2.0 GB", GclSelfCheckModel.humanBytes(2L * 1024L * 1024L * 1024L))
    }

    @Test
    fun levelColorsFollowTerminalPalette() {
        assertEquals(GclTerminal.OK, GclTerminal.levelColor(GclCheckLevel.OK))
        assertEquals(GclTerminal.WARN, GclTerminal.levelColor(GclCheckLevel.WARN))
        assertEquals(GclTerminal.FAIL, GclTerminal.levelColor(GclCheckLevel.FAIL))
        assertEquals(GclTerminal.INFO, GclTerminal.levelColor(GclCheckLevel.INFO))
    }
}