package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import com.example.ui.screens.tools.OmrAnswerEntry

enum class OmrStatus(val label: String) {
    CORRECT("صحيحة"),
    WRONG("خاطئة"),
    BLANK("فارغة"),
    DOUBLE("تظليل مزدوج — مراجعة")
}

data class OmrItemResult(
    val number: Int,
    val prompt: String,
    val isTf: Boolean,
    val correctIndex: Int,
    val detectedIndex: Int?, // null if blank or double
    val fillRatios: List<Float>,
    val status: OmrStatus
)

data class OmrGradingReport(
    val model: String,
    val cornerMarksDetected: Int,
    val results: List<OmrItemResult>,
    val score: Int,
    val total: Int,
    val needsReviewCount: Int
) {
    val percentage: Int
        get() = if (total == 0) 0 else ((score * 100) / total)
}

object OmrImageProcessor {

    /**
     * Real local bitmap luminance analyzer:
     * 1. Checks 4 corner fiducial registration marks darkness.
     * 2. Computes adaptive global luminance threshold from center paper region.
     * 3. Measures dark-pixel fill ratio inside each bubble slot matching the generated OMR PDF layout.
     * 4. Flags BLANK (all < 0.22) and DOUBLE (>= 2 options > 0.34) for manual review.
     */
    fun gradeBitmap(
        source: Bitmap,
        key: List<OmrAnswerEntry>,
        model: String
    ): OmrGradingReport {
        val scaled = Bitmap.createScaledBitmap(source, 595, 842, true)

        // Adaptive threshold based on average brightness of paper body
        var lumSum = 0L
        var lumCount = 0
        for (y in 160 until 720 step 8) {
            for (x in 70 until 525 step 8) {
                val p = scaled.getPixel(x, y)
                val lum = (Color.red(p) * 299 + Color.green(p) * 587 + Color.blue(p) * 114) / 1000
                lumSum += lum
                lumCount++
            }
        }
        val avgLum = if (lumCount > 0) (lumSum / lumCount).toInt() else 200
        val darkThreshold = (avgLum * 0.68f).toInt().coerceIn(70, 175)

        fun regionDarkRatio(left: Int, top: Int, right: Int, bottom: Int): Float {
            var dark = 0
            var total = 0
            val lx = left.coerceIn(0, scaled.width - 1)
            val rx = right.coerceIn(lx + 1, scaled.width)
            val ty = top.coerceIn(0, scaled.height - 1)
            val by = bottom.coerceIn(ty + 1, scaled.height)
            for (y in ty until by) {
                for (x in lx until rx) {
                    val p = scaled.getPixel(x, y)
                    val lum = (Color.red(p) * 299 + Color.green(p) * 587 + Color.blue(p) * 114) / 1000
                    if (lum < darkThreshold) dark++
                    total++
                }
            }
            return if (total > 0) dark.toFloat() / total else 0f
        }

        // Check 4 corner fiducial marks matching ExamStudioPdfRenderer positions
        val corners = listOf(
            regionDarkRatio(18, 18, 40, 40),
            regionDarkRatio(555, 18, 577, 40),
            regionDarkRatio(18, 802, 40, 824),
            regionDarkRatio(555, 802, 577, 824)
        )
        val detectedCorners = corners.count { it > 0.35f }

        val results = key.mapIndexed { idx, entry ->
            val col = idx / 20
            val row = idx % 20
            val baseX = if (col == 0) 595 - 60 else (595 / 2) - 24
            val cy = 160 + row * 26
            val optionCount = if (entry.isTf) 2 else 4
            val ratios = List(optionCount) { oIdx ->
                val cx = baseX - 50 - oIdx * 36
                regionDarkRatio(cx - 7, cy - 7, cx + 7, cy + 7)
            }
            val shaded = ratios.mapIndexedNotNull { i, r -> if (r > 0.32f) i else null }
            val (detected, status) = when {
                shaded.isEmpty() -> null to OmrStatus.BLANK
                shaded.size > 1 -> null to OmrStatus.DOUBLE
                shaded.first() == entry.correctIndex -> shaded.first() to OmrStatus.CORRECT
                else -> shaded.first() to OmrStatus.WRONG
            }
            OmrItemResult(
                number = entry.number,
                prompt = entry.prompt,
                isTf = entry.isTf,
                correctIndex = entry.correctIndex,
                detectedIndex = detected,
                fillRatios = ratios,
                status = status
            )
        }

        if (scaled !== source) scaled.recycle()

        val score = results.count { it.status == OmrStatus.CORRECT }
        val needsReview = results.count { it.status == OmrStatus.BLANK || it.status == OmrStatus.DOUBLE }
        return OmrGradingReport(
            model = model,
            cornerMarksDetected = detectedCorners,
            results = results,
            score = score,
            total = results.size,
            needsReviewCount = needsReview
        )
    }

    fun reportToCsv(report: OmrGradingReport, studentSeat: String): String {
        val sb = StringBuilder()
        sb.appendLine("\uFEFFرقم الجلوس,النموذج,رقم السؤال,الإجابة الصحيحة,إجابة الطالب,الحالة")
        report.results.forEach { r ->
            val opts = if (r.isTf) listOf("ص", "خ") else listOf("أ", "ب", "ج", "د")
            val correctLbl = opts.getOrElse(r.correctIndex) { "-" }
            val detectedLbl = r.detectedIndex?.let { opts.getOrElse(it) { "-" } } ?: "-"
            sb.appendLine("$studentSeat,${report.model},${r.number},$correctLbl,$detectedLbl,${r.status.label}")
        }
        sb.appendLine("النتيجة,${report.score} / ${report.total},${report.percentage}%,,,")
        return sb.toString()
    }
}
