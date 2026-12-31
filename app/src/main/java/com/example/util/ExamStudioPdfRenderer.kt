package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.screens.tools.ExamStudioDefaults
import com.example.ui.screens.tools.ExamStudioPaper
import com.example.ui.screens.tools.ExamStudioTheme
import com.example.ui.screens.tools.StudioQuestionBlock
import com.example.ui.screens.tools.StudioQuestionKind
import com.example.ui.screens.tools.extractOmrKey
import java.io.File
import java.io.FileOutputStream

object ExamStudioPdfRenderer {

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN_X = 34f
    private const val CONTENT_W = PAGE_W - MARGIN_X * 2

    private fun exportDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun loadFont(context: Context, resId: Int, bold: Boolean = false): Typeface {
        return try {
            ResourcesCompat.getFont(context, resId) ?: if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        } catch (_: Exception) {
            if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
    }

    fun renderExamPdf(
        context: Context,
        paper: ExamStudioPaper,
        theme: ExamStudioTheme,
        model: String, // "A" or "B"
        useArabicDigits: Boolean,
        mainLogo: Bitmap? = null,
        watermarkLogo: Bitmap? = null,
        lowVision: Boolean = false,
        customTypeface: Typeface? = null
    ): File {
        val pdf = PdfDocument()
        val boldTf = customTypeface ?: loadFont(context, R.font.cairo, bold = true)
        val bodyTf = customTypeface ?: loadFont(context, R.font.ibm_plex_sans_arabic)

        val blocks = if (model == "B") paper.blocksB else paper.blocksA
        val page1Blocks = blocks.filter { it.page == 1 }
        val page2Blocks = blocks.filter { it.page != 1 }
        val totalPages = if (page2Blocks.isNotEmpty()) 2 else 1
        val modelLabel = if (model == "B") "ب" else "أ"

        val primary = if (lowVision) Color.BLACK else theme.primary.toArgb()
        val secondary = if (lowVision) Color.BLACK else theme.secondary.toArgb()
        val accent = if (lowVision) Color.BLACK else theme.accent.toArgb()
        val bgLight = if (lowVision) Color.parseColor("#F5F5F5") else theme.bgLight.toArgb()
        val pageBg = if (lowVision) Color.WHITE else theme.pageBg.toArgb()
        val qHeaderBg = if (lowVision) Color.BLACK else theme.qHeaderBg.toArgb()
        val qHeaderColor = if (lowVision) Color.WHITE else theme.qHeaderColor.toArgb()
        val qBorderColor = if (lowVision) Color.BLACK else theme.qBorderColor.toArgb()

        var globalIndex = 0

        for (pNum in 1..totalPages) {
            val info = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pNum).create()
            val page = pdf.startPage(info)
            val canvas = page.canvas

            canvas.drawColor(pageBg)

            // Outer frame lock matching JS PDF export
            val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
                color = primary
            }
            canvas.drawRect(6f, 6f, PAGE_W - 6f, PAGE_H - 6f, framePaint)

            // 4 L-shaped OMR corner registration brackets
            val brk = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A"); strokeWidth = 2f }
            val bp = 14f
            val bl = 22f
            canvas.drawLine(bp, bp, bp + bl, bp, brk)
            canvas.drawLine(bp, bp, bp, bp + bl, brk)
            canvas.drawLine(PAGE_W - bp, bp, PAGE_W - bp - bl, bp, brk)
            canvas.drawLine(PAGE_W - bp, bp, PAGE_W - bp, bp + bl, brk)
            canvas.drawLine(bp, PAGE_H - bp, bp + bl, PAGE_H - bp, brk)
            canvas.drawLine(bp, PAGE_H - bp, bp, PAGE_H - bp - bl, brk)
            canvas.drawLine(PAGE_W - bp, PAGE_H - bp, PAGE_W - bp - bl, PAGE_H - bp, brk)
            canvas.drawLine(PAGE_W - bp, PAGE_H - bp, PAGE_W - bp, PAGE_H - bp - bl, brk)

            // Rotated left edge signature
            drawEdgeSignature(canvas, paper.edgeSignature, boldTf)

            // Centered watermark logo
            if (watermarkLogo != null) {
                val wmSize = 230
                val left = (PAGE_W - wmSize) / 2
                val top = (PAGE_H - wmSize) / 2
                val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 30 }
                canvas.drawBitmap(watermarkLogo, null, Rect(left, top, left + wmSize, top + wmSize), wmPaint)
            }

            var y = 24f

            if (pNum == 1) {
                // Triple Official Yemeni Header
                y = drawTripleHeader(canvas, paper, modelLabel, primary, secondary, y, boldTf, mainLogo, useArabicDigits)

                // Gradient Exam Title Bar
                val titleRect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_W, y + 25f)
                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        titleRect.left, titleRect.top, titleRect.right, titleRect.bottom,
                        if (lowVision) Color.BLACK else theme.gradStart.toArgb(),
                        if (lowVision) Color.BLACK else theme.gradEnd.toArgb(),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(titleRect, theme.titleRadiusDp.coerceAtMost(14f), theme.titleRadiusDp.coerceAtMost(14f), titlePaint)
                canvas.drawRect(MARGIN_X + 2f, y + 23f, MARGIN_X + CONTENT_W - 2f, y + 25.5f, Paint().apply { color = accent })
                val titleText = if (model == "B") "${paper.examTitle} (النموذج ب)" else paper.examTitle
                canvas.drawText(
                    RaqimFormatters.formatDigits(titleText, useArabicDigits),
                    PAGE_W / 2f, y + 17f,
                    TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        typeface = boldTf
                        textSize = 11.5f
                        color = Color.WHITE
                        isFakeBoldText = true
                        textAlign = Paint.Align.CENTER
                    }
                )
                y += 31f

                // 4-Column Meta Grid
                y = drawMetaGrid(
                    canvas,
                    listOf("المادة: ${paper.subject}", "الصف: ${paper.grade}", "الزمن: ${paper.duration}", "الفترة: ${paper.period}"),
                    y, primary, bgLight, theme.qRadiusDp.coerceAtMost(8f), boldTf, useArabicDigits
                )

                // Student Info Slip (dashed)
                val slipRect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_W, y + 21f)
                canvas.drawRoundRect(slipRect, theme.qRadiusDp.coerceAtMost(6f), theme.qRadiusDp.coerceAtMost(6f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1f
                    color = secondary
                    pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
                })
                val slipPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = boldTf
                    textSize = 8.6f
                    color = Color.BLACK
                    textAlign = Paint.Align.RIGHT
                }
                canvas.drawText("اسم الطالب: ...............................................", MARGIN_X + CONTENT_W - 8f, y + 14f, slipPaint)
                canvas.drawText("رقم الجلوس: ...................", MARGIN_X + 195f, y + 14f, slipPaint)
                canvas.drawText("الشعبة: ............", MARGIN_X + 78f, y + 14f, slipPaint)
                y += 26f

                // Red Anti-Cheat Banner
                val warnRect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_W, y + 19f)
                canvas.drawRoundRect(warnRect, 3f, 3f, Paint().apply { color = Color.parseColor("#FEF2F2") })
                canvas.drawRoundRect(warnRect, 3f, 3f, Paint().apply { style = Paint.Style.STROKE; strokeWidth = 0.9f; color = Color.parseColor("#991B1B") })
                canvas.drawRect(MARGIN_X + CONTENT_W - 4f, y, MARGIN_X + CONTENT_W, y + 19f, Paint().apply { color = Color.parseColor("#991B1B") })
                canvas.drawText(
                    paper.antiCheatText,
                    PAGE_W / 2f, y + 12.5f,
                    TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        typeface = boldTf
                        textSize = 7.4f
                        color = Color.parseColor("#7F1D1D")
                        isFakeBoldText = true
                        textAlign = Paint.Align.CENTER
                    }
                )
                y += 24f

                // Bismillah Note
                canvas.drawText(
                    paper.bismillahNote,
                    PAGE_W / 2f, y + 10f,
                    TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        typeface = boldTf
                        textSize = 9.2f
                        color = primary
                        isFakeBoldText = true
                        isUnderlineText = true
                        textAlign = Paint.Align.CENTER
                    }
                )
                y += 17f
            } else {
                // Page 2 continuation bar
                y = drawMetaGrid(
                    canvas,
                    listOf("تابع الامتحان: ${paper.subject}", "الصف: ${paper.grade}", "المدرسة: ${paper.schoolName}", "النموذج $modelLabel (2 من 2)"),
                    y, primary, bgLight, theme.qRadiusDp.coerceAtMost(8f), boldTf, useArabicDigits
                )
                y += 8f
            }

            val pageBlocks = if (pNum == 1) page1Blocks else page2Blocks
            pageBlocks.forEach { block ->
                val ordinal = ExamStudioDefaults.questionOrdinals.getOrElse(globalIndex) { "السؤال (${globalIndex + 1})" }
                globalIndex++
                if (y < PAGE_H - 96f) {
                    y = drawQuestionBlock(
                        canvas, block, ordinal, y,
                        primary, secondary, accent, qHeaderBg, qHeaderColor, qBorderColor,
                        theme, boldTf, bodyTf, useArabicDigits, lowVision
                    )
                }
            }

            if (pNum == totalPages && paper.renaissanceBanner.isNotBlank() && y < PAGE_H - 135f) {
                y += 8f
                val bannerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = boldTf
                    textSize = 9f
                    color = primary
                    isFakeBoldText = true
                }
                val layout = StaticLayout.Builder
                    .obtain(paper.renaissanceBanner, 0, paper.renaissanceBanner.length, bannerPaint, (CONTENT_W - 22f).toInt())
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setTextDirection(TextDirectionHeuristics.RTL)
                    .setLineSpacing(3f, 1.25f)
                    .build()
                val rect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_W, y + layout.height + 16f)
                canvas.drawRoundRect(rect, 6f, 6f, Paint().apply { color = Color.argb(220, 255, 255, 255) })
                canvas.drawRoundRect(rect, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.6f
                    color = accent
                    pathEffect = DashPathEffect(floatArrayOf(6f, 4f), 0f)
                })
                canvas.save()
                canvas.translate(MARGIN_X + 11f, y + 8f)
                layout.draw(canvas)
                canvas.restore()
            }

            // Footer + 3 Signatures
            drawFooter(canvas, paper, modelLabel, pNum, totalPages, primary, secondary, bgLight, boldTf, useArabicDigits)
            pdf.finishPage(page)
        }

        val file = File(exportDir(context), "Raqeem_Exam_Model_${model}_Color.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    fun renderOmrBubbleSheetPdf(
        context: Context,
        paper: ExamStudioPaper,
        theme: ExamStudioTheme,
        model: String,
        useArabicDigits: Boolean
    ): File {
        val pdf = PdfDocument()
        val info = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, 1).create()
        val page = pdf.startPage(info)
        val canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        val boldTf = loadFont(context, R.font.cairo, bold = true)
        val primary = theme.primary.toArgb()
        val accent = theme.accent.toArgb()
        val modelLabel = if (model == "B") "ب" else "أ"
        val blocks = if (model == "B") paper.blocksB else paper.blocksA
        val entries = extractOmrKey(blocks)

        // 4 Fiducial Corner Registration Marks (for real OMR Perspective Warp!)
        val markPaint = Paint().apply { color = Color.BLACK; style = Paint.Style.FILL }
        val mk = 22f
        val pad = 18f
        canvas.drawRect(pad, pad, pad + mk, pad + mk, markPaint)
        canvas.drawRect(PAGE_W - pad - mk, pad, PAGE_W - pad, pad + mk, markPaint)
        canvas.drawRect(pad, PAGE_H - pad - mk, pad + mk, PAGE_H - pad, markPaint)
        canvas.drawRect(PAGE_W - pad - mk, PAGE_H - pad - mk, PAGE_W - pad, PAGE_H - pad, markPaint)

        // Header
        val hdrRect = RectF(52f, 44f, PAGE_W - 52f, 108f)
        canvas.drawRoundRect(hdrRect, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f; color = primary })
        canvas.drawText(
            "ورقة الإجابة الآلية (OMR Bubble Sheet) — نموذج ($modelLabel)",
            PAGE_W / 2f, 66f,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTf; textSize = 13f; color = primary; isFakeBoldText = true; textAlign = Paint.Align.CENTER }
        )
        canvas.drawText(
            "${paper.schoolName} • ${paper.subject} • ${paper.grade}",
            PAGE_W / 2f, 84f,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTf; textSize = 10f; color = Color.DKGRAY; textAlign = Paint.Align.CENTER }
        )
        canvas.drawText(
            "الاسم: ...........................................   رقم الجلوس: [              ]   النموذج: ($model)",
            PAGE_W / 2f, 100f,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTf; textSize = 9.2f; color = Color.BLACK; textAlign = Paint.Align.CENTER }
        )

        // Instructions strip
        val tipRect = RectF(52f, 118f, PAGE_W - 52f, 138f)
        canvas.drawRoundRect(tipRect, 4f, 4f, Paint().apply { color = Color.parseColor("#F1F5F9") })
        canvas.drawText(
            "تعليمات: ظلّل الدائرة بالكامل بقلم رصاص داكن أو حبر أسود/أزرق. تجنّب الشطب أو تظليل أكثر من خيار.",
            PAGE_W / 2f, 131f,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTf; textSize = 8.4f; color = primary; textAlign = Paint.Align.CENTER }
        )

        // Bubble grid in 2 clean columns
        val rowH = 26f
        val startY = 160f
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.4f; color = Color.BLACK }
        val lblPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTf; textSize = 9.5f; color = Color.BLACK; textAlign = Paint.Align.CENTER }

        entries.forEachIndexed { idx, entry ->
            val col = idx / 20
            val row = idx % 20
            val baseX = if (col == 0) PAGE_W - 60f else (PAGE_W / 2f) - 24f
            val cy = startY + row * rowH

            // Row background stripe
            if (row % 2 == 0) {
                canvas.drawRect(baseX - 210f, cy - 11f, baseX + 4f, cy + 12f, Paint().apply { color = Color.parseColor("#F8FAFC") })
            }
            canvas.drawText(
                RaqimFormatters.formatDigits("${entry.number}.", useArabicDigits),
                baseX - 10f, cy + 3.5f,
                TextPaint(lblPaint).apply { textAlign = Paint.Align.RIGHT; color = primary; isFakeBoldText = true }
            )
            val opts = if (entry.isTf) listOf("ص", "خ") else listOf("أ", "ب", "ج", "د")
            opts.forEachIndexed { oIdx, opt ->
                val cx = baseX - 50f - oIdx * 36f
                canvas.drawCircle(cx, cy, 8.5f, circlePaint)
                canvas.drawText(opt, cx, cy + 3.2f, TextPaint(lblPaint).apply { textSize = 8.5f })
            }
        }

        // Model Identifier Code Bar (binary markers at bottom for automated scanner)
        val barY = PAGE_H - 72f
        canvas.drawLine(52f, barY - 12f, PAGE_W - 52f, barY - 12f, Paint().apply { color = accent; strokeWidth = 1.5f })
        canvas.drawText(
            "CODE: RAQIM-OMR-$model • عدد الفقرات: ${entries.size} • لا تثني الورقة",
            PAGE_W / 2f, barY + 4f,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTf; textSize = 9f; color = primary; textAlign = Paint.Align.CENTER }
        )

        pdf.finishPage(page)
        val file = File(exportDir(context), "Raqeem_OMR_BubbleSheet_Model_$model.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    private fun drawTripleHeader(
        canvas: Canvas,
        paper: ExamStudioPaper,
        modelLabel: String,
        primary: Int,
        secondary: Int,
        startY: Float,
        boldTf: Typeface,
        mainLogo: Bitmap?,
        useArabic: Boolean
    ): Float {
        val rightLines = paper.rightHeader.lines().filter { it.isNotBlank() }
        val leftLines = listOf(
            paper.schoolName,
            paper.controlTitle,
            RaqimFormatters.formatDigits("العام الدراسي: ${paper.academicYear}", useArabic),
            "النموذج: ( $modelLabel )"
        )
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 8.6f
            color = primary
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
        }
        rightLines.take(4).forEachIndexed { i, line ->
            canvas.drawText(line, MARGIN_X + CONTENT_W, startY + 11f + i * 12f, textPaint)
        }
        val leftPaint = TextPaint(textPaint).apply { textAlign = Paint.Align.LEFT }
        leftLines.forEachIndexed { i, line ->
            canvas.drawText(line, MARGIN_X, startY + 11f + i * 12f, leftPaint)
        }
        // Center logo box
        val logoW = 68f
        val logoH = 52f
        val logoLeft = (PAGE_W - logoW) / 2f
        if (mainLogo != null) {
            canvas.drawBitmap(mainLogo, null, RectF(logoLeft, startY, logoLeft + logoW, startY + logoH), Paint(Paint.ANTI_ALIAS_FLAG))
        } else {
            canvas.drawRect(logoLeft, startY + 2f, logoLeft + logoW, startY + logoH - 2f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1f
                color = secondary
                pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
            })
            canvas.drawText("شعار المدرسة", PAGE_W / 2f, startY + 28f, TextPaint(textPaint).apply { textAlign = Paint.Align.CENTER; color = secondary; textSize = 7.8f })
        }

        val lineY = startY + 56f
        canvas.drawLine(MARGIN_X, lineY, MARGIN_X + CONTENT_W, lineY, Paint().apply { color = primary; strokeWidth = 1.8f })
        return lineY + 6f
    }

    private fun drawMetaGrid(
        canvas: Canvas,
        items: List<String>,
        y: Float,
        primary: Int,
        bgLight: Int,
        radius: Float,
        boldTf: Typeface,
        useArabic: Boolean
    ): Float {
        val rect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_W, y + 20f)
        canvas.drawRoundRect(rect, radius, radius, Paint().apply { color = bgLight })
        canvas.drawRoundRect(rect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1f; color = primary })
        val cellW = CONTENT_W / items.size
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 8.4f
            color = primary
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        items.forEachIndexed { idx, txt ->
            val rightX = MARGIN_X + CONTENT_W - idx * cellW
            canvas.drawText(RaqimFormatters.formatDigits(txt, useArabic).take(26), rightX - cellW / 2f, y + 13.5f, p)
        }
        return y + 25f
    }

    private fun drawQuestionBlock(
        canvas: Canvas,
        block: StudioQuestionBlock,
        ordinal: String,
        startY: Float,
        primary: Int,
        secondary: Int,
        accent: Int,
        qHeaderBg: Int,
        qHeaderColor: Int,
        qBorderColor: Int,
        theme: ExamStudioTheme,
        boldTf: Typeface,
        bodyTf: Typeface,
        useArabic: Boolean,
        lowVision: Boolean
    ): Float {
        val headerH = 19f
        val fontSize = if (lowVision) 10.5f else 8.8f
        val bodyLinesEst = when (block.kind) {
            StudioQuestionKind.TF -> block.tfItems.size * 18f + 10f
            StudioQuestionKind.MCQ -> block.mcqItems.size * 30f + 10f
            StudioQuestionKind.ESSAY -> {
                val base = if (block.centeredQuote.isNotBlank()) 20f else 0f
                base + (block.essayPrompt.lines().size * 15f) + (block.subQuestions.size * 17f) + (block.answerLines * 14f) + 12f
            }
            StudioQuestionKind.GEO -> {
                (block.essayPrompt.lines().size * 14f) + 92f + (block.answerLines * 13f) + 10f
            }
        }
        val boxBottom = (startY + headerH + bodyLinesEst).coerceAtMost(PAGE_H - 68f)
        val rect = RectF(MARGIN_X, startY, MARGIN_X + CONTENT_W, boxBottom)
        val r = theme.qRadiusDp.coerceAtMost(10f)

        // Block background & border
        canvas.drawRoundRect(rect, r, r, Paint().apply { color = Color.argb(180, 255, 255, 255) })
        canvas.drawRoundRect(rect, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (lowVision) 1.6f else theme.qBorderWidthDp.coerceAtMost(1.8f)
            color = qBorderColor
        })

        // Question Header
        val hdrRect = RectF(MARGIN_X, startY, MARGIN_X + CONTENT_W, startY + headerH)
        canvas.drawRect(hdrRect, Paint().apply { color = qHeaderBg })
        if (theme.qHeaderBorderRightDp > 0f) {
            canvas.drawRect(
                MARGIN_X + CONTENT_W - theme.qHeaderBorderRightDp.coerceAtMost(7f), startY,
                MARGIN_X + CONTENT_W, startY + headerH,
                Paint().apply { color = if (lowVision) Color.WHITE else theme.qHeaderBorderRightColor.toArgb() }
            )
        }
        if (theme.qHeaderBorderBottomDp > 0f) {
            canvas.drawLine(
                MARGIN_X, startY + headerH, MARGIN_X + CONTENT_W, startY + headerH,
                Paint().apply { color = if (lowVision) Color.BLACK else theme.qHeaderBorderBottomColor.toArgb(); strokeWidth = 1.6f }
            )
        }

        val headerTitle = if (block.title.isNotBlank()) "$ordinal: ${block.title}" else "$ordinal:"
        canvas.drawText(
            RaqimFormatters.formatDigits(headerTitle, useArabic).take(74),
            MARGIN_X + CONTENT_W - 10f, startY + 13f,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = boldTf
                textSize = if (lowVision) 9.6f else 8.5f
                color = qHeaderColor
                isFakeBoldText = true
                textAlign = Paint.Align.RIGHT
            }
        )
        if (block.marksLabel.isNotBlank()) {
            canvas.drawText(
                RaqimFormatters.formatDigits(block.marksLabel, useArabic),
                MARGIN_X + 8f, startY + 13f,
                TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = boldTf
                    textSize = 8f
                    color = qHeaderColor
                    isFakeBoldText = true
                    textAlign = Paint.Align.LEFT
                }
            )
        }

        var y = startY + headerH + 6f
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bodyTf
            textSize = fontSize
            color = Color.BLACK
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
        }
        val dotLinePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.8f
            pathEffect = DashPathEffect(floatArrayOf(2f, 2f), 0f)
        }
        val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            color = primary
        }
        val bubbleTxtPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTf
            textSize = 7.4f
            color = primary
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        when (block.kind) {
            StudioQuestionKind.TF -> {
                block.tfItems.forEachIndexed { idx, item ->
                    if (y + 16f > boxBottom) return@forEachIndexed
                    canvas.drawText(
                        RaqimFormatters.formatDigits("${idx + 1}. ${item.text}", useArabic).take(74),
                        MARGIN_X + CONTENT_W - 8f, y + 10f, bodyPaint
                    )
                    // ص & خ bubbles on left
                    drawBubble(canvas, MARGIN_X + 34f, y + 7f, 7f, "ص", theme.bubbleCornerPercent, bubblePaint, bubbleTxtPaint)
                    drawBubble(canvas, MARGIN_X + 14f, y + 7f, 7f, "خ", theme.bubbleCornerPercent, bubblePaint, bubbleTxtPaint)
                    y += 17f
                    if (idx < block.tfItems.lastIndex) {
                        canvas.drawLine(MARGIN_X + 6f, y - 3f, MARGIN_X + CONTENT_W - 6f, y - 3f, dotLinePaint)
                    }
                }
            }
            StudioQuestionKind.MCQ -> {
                val letters = listOf("أ", "ب", "ج", "د")
                block.mcqItems.forEachIndexed { idx, item ->
                    if (y + 27f > boxBottom) return@forEachIndexed
                    canvas.drawText(
                        RaqimFormatters.formatDigits("${idx + 1}- ${item.prompt}", useArabic).take(78),
                        MARGIN_X + CONTENT_W - 8f, y + 9.5f, bodyPaint
                    )
                    y += 13f
                    val colW = (CONTENT_W - 24f) / 4f
                    item.options.take(4).forEachIndexed { oIdx, opt ->
                        val rx = MARGIN_X + CONTENT_W - 12f - oIdx * colW
                        drawBubble(canvas, rx - 7f, y + 6f, 6.2f, letters[oIdx], theme.bubbleCornerPercent, bubblePaint, bubbleTxtPaint)
                        canvas.drawText(
                            opt.take(16), rx - 18f, y + 9f,
                            TextPaint(bodyPaint).apply { textSize = fontSize - 0.5f }
                        )
                    }
                    y += 16f
                    if (idx < block.mcqItems.lastIndex) {
                        canvas.drawLine(MARGIN_X + 6f, y - 3f, MARGIN_X + CONTENT_W - 6f, y - 3f, dotLinePaint)
                    }
                }
            }
            StudioQuestionKind.ESSAY -> {
                if (block.centeredQuote.isNotBlank()) {
                    canvas.drawText(
                        block.centeredQuote, PAGE_W / 2f, y + 10f,
                        TextPaint(bodyPaint).apply { textAlign = Paint.Align.CENTER; color = primary; typeface = boldTf }
                    )
                    y += 18f
                }
                if (block.essayPrompt.isNotBlank()) {
                    val promptLines = RaqimFormatters.formatDigits(block.essayPrompt, useArabic).lines()
                    promptLines.forEach { line ->
                        if (y + 12f < boxBottom) {
                            val p = if (block.isLtr) TextPaint(bodyPaint).apply { textAlign = Paint.Align.LEFT } else bodyPaint
                            val x = if (block.isLtr) MARGIN_X + 8f else MARGIN_X + CONTENT_W - 8f
                            canvas.drawText(line, x, y + 9.5f, p)
                            y += 14f
                        }
                    }
                }
                block.subQuestions.forEach { sq ->
                    if (y + 14f < boxBottom) {
                        canvas.drawText(sq, MARGIN_X + CONTENT_W - 10f, y + 9.5f, TextPaint(bodyPaint).apply { color = secondary; typeface = boldTf })
                        y += 15f
                    }
                }
                repeat(block.answerLines.coerceIn(0, 5)) {
                    if (y + 10f < boxBottom) {
                        canvas.drawLine(MARGIN_X + 10f, y + 8f, MARGIN_X + CONTENT_W - 10f, y + 8f, Paint().apply {
                            color = Color.parseColor("#475569")
                            strokeWidth = 0.8f
                            pathEffect = DashPathEffect(floatArrayOf(2f, 2f), 0f)
                        })
                        y += 13f
                    }
                }
            }
            StudioQuestionKind.GEO -> {
                if (block.essayPrompt.isNotBlank()) {
                    canvas.drawText(
                        RaqimFormatters.formatDigits(block.essayPrompt, useArabic).take(78),
                        MARGIN_X + CONTENT_W - 8f, y + 9.5f, bodyPaint
                    )
                    y += 15f
                }
                val gw = 150f
                val gh = 78f
                val gl = (PAGE_W - gw) / 2f
                val gt = y + 2f
                val gr = RectF(gl, gt, gl + gw, gt + gh)
                canvas.drawRoundRect(gr, 6f, 6f, Paint().apply { color = Color.parseColor("#F8FAFC") })
                canvas.drawRoundRect(gr, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.2f; color = primary })
                val cx = PAGE_W / 2f
                val cy = gt + gh / 2f
                val rad = 28f
                canvas.drawCircle(cx, cy, rad, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.5f; color = secondary })
                val pUp = Path().apply {
                    moveTo(cx, cy - rad * 0.94f)
                    lineTo(cx + rad * 0.88f, cy + rad * 0.56f)
                    lineTo(cx - rad * 0.88f, cy + rad * 0.56f)
                    close()
                }
                canvas.drawPath(pUp, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f; color = Color.parseColor("#FFB300") })
                val pDn = Path().apply {
                    moveTo(cx, cy + rad * 0.94f)
                    lineTo(cx + rad * 0.88f, cy - rad * 0.56f)
                    lineTo(cx - rad * 0.88f, cy - rad * 0.56f)
                    close()
                }
                canvas.drawPath(pDn, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.1f
                    color = primary
                    pathEffect = DashPathEffect(floatArrayOf(3f, 2f), 0f)
                })
                canvas.drawCircle(cx, cy, 4.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondary })
                y = gt + gh + 8f
                repeat(block.answerLines.coerceIn(0, 3)) {
                    if (y + 10f < boxBottom) {
                        canvas.drawLine(MARGIN_X + 10f, y + 8f, MARGIN_X + CONTENT_W - 10f, y + 8f, Paint().apply {
                            color = Color.parseColor("#475569")
                            strokeWidth = 0.8f
                            pathEffect = DashPathEffect(floatArrayOf(2f, 2f), 0f)
                        })
                        y += 12f
                    }
                }
            }
        }
        return boxBottom + 6f
    }

    private fun drawBubble(
        canvas: Canvas, cx: Float, cy: Float, r: Float, label: String,
        cornerPercent: Int, stroke: Paint, txt: TextPaint
    ) {
        if (cornerPercent >= 45) {
            canvas.drawCircle(cx, cy, r, Paint().apply { color = Color.WHITE })
            canvas.drawCircle(cx, cy, r, stroke)
        } else {
            val cr = (r * 2f) * (cornerPercent / 100f)
            val rf = RectF(cx - r, cy - r, cx + r, cy + r)
            canvas.drawRoundRect(rf, cr, cr, Paint().apply { color = Color.WHITE })
            canvas.drawRoundRect(rf, cr, cr, stroke)
        }
        canvas.drawText(label, cx, cy + 2.6f, txt)
    }

    private fun drawEdgeSignature(canvas: Canvas, text: String, tf: Typeface) {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = 9.5f
            color = Color.argb(66, 15, 23, 42)
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        canvas.save()
        canvas.translate(18f, PAGE_H / 2f)
        canvas.rotate(-90f)
        canvas.drawText(text, 0f, 0f, p)
        canvas.restore()
    }

    private fun drawFooter(
        canvas: Canvas,
        paper: ExamStudioPaper,
        modelLabel: String,
        pageNum: Int,
        totalPages: Int,
        primary: Int,
        secondary: Int,
        bgLight: Int,
        boldTf: Typeface,
        useArabic: Boolean
    ) {
        val topY = PAGE_H - 58f
        canvas.drawLine(MARGIN_X, topY, MARGIN_X + CONTENT_W, topY, Paint().apply { color = primary; strokeWidth = 1.6f })
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = boldTf; textSize = 8.4f; color = primary; isFakeBoldText = true; textAlign = Paint.Align.CENTER }
        val sp = TextPaint(p).apply { color = secondary; textSize = 8.8f }
        canvas.drawText("أستاذ المادة", MARGIN_X + CONTENT_W * 0.83f, topY + 12f, p)
        canvas.drawText(paper.teacherName, MARGIN_X + CONTENT_W * 0.83f, topY + 24f, sp)
        canvas.drawText("رئيس الكنترول", PAGE_W / 2f, topY + 12f, p)
        canvas.drawText(paper.controlOfficer, PAGE_W / 2f, topY + 24f, sp)
        canvas.drawText("مدير المدرسة", MARGIN_X + CONTENT_W * 0.17f, topY + 12f, p)
        canvas.drawText(paper.principalName, MARGIN_X + CONTENT_W * 0.17f, topY + 24f, sp)

        val noteRect = RectF(MARGIN_X, PAGE_H - 26f, MARGIN_X + CONTENT_W, PAGE_H - 11f)
        canvas.drawRoundRect(noteRect, 3f, 3f, Paint().apply { color = bgLight })
        canvas.drawRoundRect(noteRect, 3f, 3f, Paint().apply { style = Paint.Style.STROKE; strokeWidth = 0.8f; color = secondary })
        val note = if (pageNum == 1 && totalPages > 1) {
            "للأسئلة بقية في الورقة الثانية >>> (النموذج $modelLabel - صفحة 1 من $totalPages)"
        } else {
            "تم التصميم والإخراج بواسطة: محرر الرَّقيم التربوي ® | برمجة وتطوير: سهيل الهزبري (النموذج $modelLabel - صفحة $pageNum من $totalPages)"
        }
        canvas.drawText(
            RaqimFormatters.formatDigits(note, useArabic),
            PAGE_W / 2f, PAGE_H - 15.5f,
            TextPaint(p).apply { textSize = 7.6f }
        )
    }
}
