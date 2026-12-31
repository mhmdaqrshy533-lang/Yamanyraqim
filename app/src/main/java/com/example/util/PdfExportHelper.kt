package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.AppPreferences
import com.example.data.SchoolEntity
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

data class PdfSection(
    val heading: String,
    val body: String = "",
    val tableHeaders: List<String> = emptyList(),
    val tableRows: List<List<String>> = emptyList()
)

data class RaqimPdfRequest(
    val fileName: String,
    val title: String,
    val subtitle: String = "",
    val school: SchoolEntity,
    val prefs: AppPreferences,
    val sections: List<PdfSection>,
    val isCertificate: Boolean = false,
    val showSeatSlip: Boolean = false,
    val footerLeft: String = "",
    val footerRight: String = ""
)

object PdfExportHelper {

    private fun exportDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun loadTypeface(context: Context, resId: Int, fallbackBold: Boolean = false): Typeface {
        return try {
            ResourcesCompat.getFont(context, resId)
                ?: if (fallbackBold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        } catch (_: Exception) {
            if (fallbackBold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
    }

    private fun parseHexInt(hex: String, fallback: Int = 0xFF0F5C4D.toInt()): Int {
        return try {
            Color.parseColor(hex)
        } catch (_: Exception) {
            fallback
        }
    }

    fun generatePdf(context: Context, request: RaqimPdfRequest): File {
        val useArabic = request.prefs.useArabicNumerals
        val accent = parseHexInt(request.prefs.paperTintHex)
        val isLandscape = request.isCertificate || request.prefs.isLandscapePrint
        // A4 points (72 dpi): 595 x 842
        val pageWidth = if (isLandscape) 842 else 595
        val pageHeight = if (isLandscape) 595 else 842
        val margin = if (request.isCertificate) 54f else 34f
        val contentWidth = pageWidth - margin * 2

        val titleTf = loadTypeface(context, R.font.cairo, fallbackBold = true)
        val bodyTf = loadTypeface(context, R.font.ibm_plex_sans_arabic)
        val serifTf = loadTypeface(context, R.font.amiri)

        val validSections = if (request.prefs.skipBlankPages) {
            request.sections.filter {
                it.heading.isNotBlank() || it.body.isNotBlank() || it.tableRows.isNotEmpty()
            }
        } else {
            request.sections
        }.ifEmpty { listOf(PdfSection(request.title, "لا توجد بيانات مضافة بعد.")) }

        val pdf = PdfDocument()
        val renderedPages = mutableListOf<PdfDocument.PageInfo>()

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = if (request.isCertificate) serifTf else titleTf
            textSize = if (request.isCertificate) 26f else 15f
            color = accent
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = titleTf
            textSize = 10.5f
            color = Color.parseColor("#1F2937")
            isFakeBoldText = true
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = if (request.isCertificate) serifTf else bodyTf
            textSize = if (request.isCertificate) 16f else 10.5f
            color = Color.parseColor("#111827")
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bodyTf
            textSize = 8.5f
            color = Color.parseColor("#6B7280")
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = Color.parseColor("#CBD5E1")
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = accent
        }

        if (request.isCertificate) {
            val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdf.startPage(info)
            val canvas = page.canvas
            drawCertificatePage(context, canvas, pageWidth, pageHeight, request, titlePaint, bodyPaint, headerPaint, serifTf, useArabic)
            pdf.finishPage(page)
            renderedPages.add(info)
        } else {
            var pageNum = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            var page = pdf.startPage(pageInfo)
            var canvas = page.canvas
            var y = drawFormalHeader(canvas, pageWidth.toFloat(), margin, request, accent, headerPaint, titlePaint, mutedPaint, borderPaint, useArabic)

            if (request.showSeatSlip) {
                y = drawSeatSlip(canvas, margin, y, contentWidth, borderPaint, headerPaint, mutedPaint)
            }

            fun startNextPage() {
                drawPageFooter(canvas, pageWidth.toFloat(), pageHeight.toFloat(), margin, pageNum, request, mutedPaint, borderPaint, useArabic)
                pdf.finishPage(page)
                renderedPages.add(pageInfo)
                pageNum++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                page = pdf.startPage(pageInfo)
                canvas = page.canvas
                y = margin + 10f
                if (request.prefs.showWatermark) {
                    drawWatermark(canvas, pageWidth.toFloat(), pageHeight.toFloat(), request.school.name, titleTf)
                }
            }

            for (section in validSections) {
                if (y > pageHeight - 105f) startNextPage()

                // Section Heading Banner
                if (section.heading.isNotBlank()) {
                    val headingRect = RectF(margin, y, margin + contentWidth, y + 24f)
                    val lightBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(26, Color.red(accent), Color.green(accent), Color.blue(accent))
                        style = Paint.Style.FILL
                    }
                    canvas.drawRoundRect(headingRect, 4f, 4f, lightBg)
                    val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                    canvas.drawRect(margin + contentWidth - 4f, y, margin + contentWidth, y + 24f, barPaint)
                    val secPaint = TextPaint(headerPaint).apply {
                        color = accent
                        textSize = 11.5f
                        textAlign = Paint.Align.RIGHT
                    }
                    canvas.drawText(
                        RaqimFormatters.formatDigits(section.heading, useArabic),
                        margin + contentWidth - 10f,
                        y + 16f,
                        secPaint
                    )
                    y += 30f
                }

                // Body text using StaticLayout for proper Arabic RTL wrapping
                if (section.body.isNotBlank()) {
                    val formattedBody = RaqimFormatters.formatDigits(section.body, useArabic)
                    val layout = StaticLayout.Builder
                        .obtain(formattedBody, 0, formattedBody.length, bodyPaint, contentWidth.toInt() - 8)
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                        .setTextDirection(android.text.TextDirectionHeuristics.RTL)
                        .setLineSpacing(4f, 1.15f)
                        .build()

                    if (y + layout.height > pageHeight - 60f && y > margin + 60f) {
                        startNextPage()
                    }
                    canvas.save()
                    canvas.translate(margin + 4f, y)
                    layout.draw(canvas)
                    canvas.restore()
                    y += layout.height + 12f
                }

                // Table rendering
                if (section.tableHeaders.isNotEmpty() && section.tableRows.isNotEmpty()) {
                    val cols = section.tableHeaders.size
                    val colW = contentWidth / cols
                    val rowH = 22f

                    fun drawTableHeader() {
                        canvas.drawRect(margin, y, margin + contentWidth, y + rowH, accentPaint)
                        val thPaint = TextPaint(headerPaint).apply {
                            color = Color.WHITE
                            textSize = 9.2f
                            textAlign = Paint.Align.CENTER
                        }
                        section.tableHeaders.forEachIndexed { idx, h ->
                            // RTL order: column 0 is rightmost
                            val rightX = margin + contentWidth - idx * colW
                            val centerX = rightX - colW / 2f
                            canvas.drawText(
                                RaqimFormatters.formatDigits(h.take(18), useArabic),
                                centerX,
                                y + 14.5f,
                                thPaint
                            )
                        }
                        y += rowH
                    }

                    if (y + rowH * 2 > pageHeight - 60f) startNextPage()
                    drawTableHeader()

                    val zebraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#F8FAFC")
                    }
                    val cellPaint = TextPaint(bodyPaint).apply {
                        textSize = 9f
                        textAlign = Paint.Align.CENTER
                    }

                    section.tableRows.forEachIndexed { rIdx, row ->
                        if (y + rowH > pageHeight - 62f) {
                            startNextPage()
                            drawTableHeader()
                        }
                        if (rIdx % 2 == 1) {
                            canvas.drawRect(margin, y, margin + contentWidth, y + rowH, zebraPaint)
                        }
                        canvas.drawRect(margin, y, margin + contentWidth, y + rowH, borderPaint)
                        row.forEachIndexed { cIdx, cellVal ->
                            val rightX = margin + contentWidth - cIdx * colW
                            val leftX = rightX - colW
                            canvas.drawLine(leftX, y, leftX, y + rowH, borderPaint)
                            val txt = RaqimFormatters.formatDigits(cellVal, useArabic).take(22)
                            canvas.drawText(txt, (leftX + rightX) / 2f, y + 14.5f, cellPaint)
                        }
                        y += rowH
                    }
                    y += 14f
                }
            }

            // Signatures block
            if (y > pageHeight - 92f) startNextPage()
            val sigPaint = TextPaint(headerPaint).apply {
                textSize = 10f
                textAlign = Paint.Align.CENTER
            }
            val rightFooter = request.footerRight.ifBlank { "مسؤول الكنترول: ${request.school.controlOfficerName}" }
            val leftFooter = request.footerLeft.ifBlank { "مدير المدرسة: ${request.school.principalName}" }
            canvas.drawText(rightFooter, margin + contentWidth * 0.78f, y + 20f, sigPaint)
            canvas.drawText("التوقيع: ..................", margin + contentWidth * 0.78f, y + 40f, mutedPaint.apply { textAlign = Paint.Align.CENTER })
            canvas.drawText(leftFooter, margin + contentWidth * 0.22f, y + 20f, sigPaint)
            canvas.drawText("الختم والتوقيع: ..................", margin + contentWidth * 0.22f, y + 40f, mutedPaint.apply { textAlign = Paint.Align.CENTER })

            drawPageFooter(canvas, pageWidth.toFloat(), pageHeight.toFloat(), margin, pageNum, request, mutedPaint, borderPaint, useArabic)
            pdf.finishPage(page)
            renderedPages.add(pageInfo)
        }

        val safeName = request.fileName.replace(Regex("[^\\p{L}\\p{N}_-]"), "_").ifBlank { "raqim_doc" }
        val file = File(exportDir(context), "$safeName.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    private fun drawCertificatePage(
        context: Context,
        canvas: Canvas,
        width: Int,
        height: Int,
        request: RaqimPdfRequest,
        titlePaint: TextPaint,
        bodyPaint: TextPaint,
        headerPaint: TextPaint,
        serifTf: Typeface,
        useArabic: Boolean
    ) {
        canvas.drawColor(Color.parseColor("#FFFEFA"))
        try {
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = if (request.prefs.compressedPdf) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            }
            val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.img_cert_frame_1798755467448, opts)
            if (bmp != null) {
                val src = Rect(24, 24, bmp.width - 24, bmp.height - 24)
                val dst = Rect(0, 0, width, height)
                canvas.drawBitmap(bmp, src, dst, null)
                bmp.recycle()
            }
        } catch (_: Exception) {
            val frame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 4f
                color = Color.parseColor("#B8932F")
            }
            canvas.drawRect(30f, 30f, width - 30f, height - 30f, frame)
        }

        val centerX = width / 2f
        val topPaint = TextPaint(headerPaint).apply {
            textAlign = Paint.Align.CENTER
            textSize = 13f
            color = Color.parseColor("#0F5C4D")
        }
        canvas.drawText(
            "${request.school.republicLine} — ${request.school.ministryLine} — ${request.school.governorateLine}",
            centerX, 118f, topPaint
        )
        canvas.drawText(request.school.name, centerX, 144f, TextPaint(topPaint).apply {
            textSize = 16f
            color = Color.parseColor("#8C6D1F")
        })

        titlePaint.textSize = 32f
        titlePaint.color = Color.parseColor("#0F5C4D")
        canvas.drawText(request.title, centerX, 206f, titlePaint)

        if (request.subtitle.isNotBlank()) {
            canvas.drawText(request.subtitle, centerX, 240f, TextPaint(bodyPaint).apply {
                textAlign = Paint.Align.CENTER
                textSize = 18f
                color = Color.parseColor("#8C6D1F")
                isFakeBoldText = true
            })
        }

        val mainText = RaqimFormatters.formatDigits(
            request.sections.firstOrNull()?.body.orEmpty(),
            useArabic
        )
        val layout = StaticLayout.Builder
            .obtain(mainText, 0, mainText.length, TextPaint(bodyPaint).apply {
                textSize = 17.5f
                typeface = serifTf
                color = Color.parseColor("#1F2937")
            }, (width - 240))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(android.text.TextDirectionHeuristics.RTL)
            .setLineSpacing(6f, 1.3f)
            .build()
        canvas.save()
        canvas.translate(120f, 278f)
        layout.draw(canvas)
        canvas.restore()

        val sigPaint = TextPaint(headerPaint).apply {
            textAlign = Paint.Align.CENTER
            textSize = 13f
            color = Color.parseColor("#0F5C4D")
        }
        canvas.drawText("مدير المدرسة", width * 0.25f, height - 122f, sigPaint)
        canvas.drawText(request.school.principalName, width * 0.25f, height - 98f, TextPaint(sigPaint).apply {
            color = Color.parseColor("#1F2937")
            isFakeBoldText = false
        })
        canvas.drawText("رائد الصف / المشرف", width * 0.75f, height - 122f, sigPaint)
        canvas.drawText(request.school.controlOfficerName, width * 0.75f, height - 98f, TextPaint(sigPaint).apply {
            color = Color.parseColor("#1F2937")
            isFakeBoldText = false
        })
    }

    private fun drawFormalHeader(
        canvas: Canvas,
        pageWidth: Float,
        margin: Float,
        request: RaqimPdfRequest,
        accent: Int,
        headerPaint: TextPaint,
        titlePaint: TextPaint,
        mutedPaint: TextPaint,
        borderPaint: Paint,
        useArabic: Boolean
    ): Float {
        val contentWidth = pageWidth - margin * 2
        val headerBox = RectF(margin, margin, margin + contentWidth, margin + 76f)
        val stroke = Paint(borderPaint).apply {
            color = accent
            strokeWidth = 1.6f
        }
        canvas.drawRoundRect(headerBox, 6f, 6f, stroke)

        val rightPaint = TextPaint(headerPaint).apply {
            textAlign = Paint.Align.RIGHT
            textSize = 9.5f
        }
        canvas.drawText(request.school.republicLine, margin + contentWidth - 10f, margin + 17f, rightPaint)
        canvas.drawText(request.school.ministryLine, margin + contentWidth - 10f, margin + 32f, rightPaint)
        canvas.drawText(request.school.governorateLine, margin + contentWidth - 10f, margin + 47f, rightPaint)
        canvas.drawText("${request.school.districtLine} — ${request.school.name}", margin + contentWidth - 10f, margin + 62f, TextPaint(rightPaint).apply { color = accent })

        val leftPaint = TextPaint(mutedPaint).apply {
            textAlign = Paint.Align.LEFT
            textSize = 9.2f
            color = Color.parseColor("#374151")
        }
        canvas.drawText(
            RaqimFormatters.formatDigits("العام الدراسي: ${request.school.academicYear}", useArabic),
            margin + 10f, margin + 22f, leftPaint
        )
        if (request.subtitle.isNotBlank()) {
            canvas.drawText(
                RaqimFormatters.formatDigits(request.subtitle, useArabic).take(34),
                margin + 10f, margin + 42f, leftPaint
            )
        }
        canvas.drawText("محرر الرَّقيم التربوي", margin + 10f, margin + 62f, TextPaint(leftPaint).apply { color = accent })

        titlePaint.textAlign = Paint.Align.CENTER
        titlePaint.textSize = 14.5f
        titlePaint.color = accent
        canvas.drawText(
            RaqimFormatters.formatDigits(request.title, useArabic),
            pageWidth / 2f, margin + 98f, titlePaint
        )

        canvas.drawLine(margin, margin + 106f, margin + contentWidth, margin + 106f, stroke)
        if (request.prefs.showWatermark) {
            drawWatermark(canvas, pageWidth, 842f, request.school.name, headerPaint.typeface)
        }
        return margin + 120f
    }

    private fun drawSeatSlip(
        canvas: Canvas,
        margin: Float,
        y: Float,
        contentWidth: Float,
        borderPaint: Paint,
        headerPaint: TextPaint,
        mutedPaint: TextPaint
    ): Float {
        val rect = RectF(margin, y, margin + contentWidth, y + 36f)
        val dash = Paint(borderPaint).apply {
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(6f, 4f), 0f)
        }
        canvas.drawRoundRect(rect, 4f, 4f, dash)
        val p = TextPaint(headerPaint).apply {
            textAlign = Paint.Align.RIGHT
            textSize = 9.5f
        }
        canvas.drawText("اسم الطالب: ....................................................", margin + contentWidth - 10f, y + 16f, p)
        canvas.drawText("الصف/الشعبة: ........................", margin + contentWidth * 0.42f, y + 16f, p)
        canvas.drawText("رقم الجلوس: [            ]", margin + 125f, y + 16f, p)
        canvas.drawText("قسيمة خاصة بالكنترول — تُفصل بعد التسليم", margin + contentWidth - 10f, y + 30f, TextPaint(mutedPaint).apply { textAlign = Paint.Align.RIGHT; textSize = 7.8f })
        return y + 46f
    }

    private fun drawWatermark(canvas: Canvas, width: Float, height: Float, text: String, tf: Typeface) {
        val wm = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = 42f
            color = Color.argb(14, 15, 92, 77)
            textAlign = Paint.Align.CENTER
        }
        canvas.save()
        canvas.rotate(-32f, width / 2f, height / 2f)
        canvas.drawText(text, width / 2f, height / 2f, wm)
        canvas.restore()
    }

    private fun drawPageFooter(
        canvas: Canvas,
        pageWidth: Float,
        pageHeight: Float,
        margin: Float,
        pageNum: Int,
        request: RaqimPdfRequest,
        mutedPaint: TextPaint,
        borderPaint: Paint,
        useArabic: Boolean
    ) {
        val fy = pageHeight - 24f
        canvas.drawLine(margin, fy - 12f, pageWidth - margin, fy - 12f, borderPaint)
        canvas.drawText(
            RaqimFormatters.formatDigits("صفحة $pageNum", useArabic),
            pageWidth / 2f, fy, TextPaint(mutedPaint).apply { textAlign = Paint.Align.CENTER }
        )
        canvas.drawText(
            request.school.name,
            pageWidth - margin, fy, TextPaint(mutedPaint).apply { textAlign = Paint.Align.RIGHT }
        )
        canvas.drawText(
            "برمجة: م/ سهيل الهزبري",
            margin, fy, TextPaint(mutedPaint).apply { textAlign = Paint.Align.LEFT }
        )
    }

    fun printPdfFile(context: Context, pdfFile: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
    }

    fun shareFile(context: Context, file: File, mimeType: String, caption: String, preferWhatsApp: Boolean = false) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (preferWhatsApp) {
                setPackage("com.whatsapp")
            }
        }
        try {
            if (preferWhatsApp) {
                context.startActivity(intent)
            } else {
                context.startActivity(Intent.createChooser(intent, "مشاركة الملف"))
            }
        } catch (_: ActivityNotFoundException) {
            intent.setPackage(null)
            context.startActivity(Intent.createChooser(intent, "مشاركة الملف عبر"))
        }
    }

    fun createExportTextFile(context: Context, fileName: String, content: String): File {
        val file = File(exportDir(context), fileName)
        file.writeText(content, Charsets.UTF_8)
        return file
    }
}
