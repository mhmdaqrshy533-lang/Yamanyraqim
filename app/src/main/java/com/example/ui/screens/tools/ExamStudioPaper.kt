package com.example.ui.screens.tools

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.util.RaqimFormatters

@Composable
fun ExamStudioPageCard(
    paper: ExamStudioPaper,
    theme: ExamStudioTheme,
    model: String, // "A" or "B"
    pageNumber: Int,
    totalPages: Int,
    blocks: List<StudioQuestionBlock>,
    startingQuestionIndex: Int,
    useArabicDigits: Boolean,
    lowVision: Boolean,
    mainLogo: Bitmap?,
    watermarkLogo: Bitmap?,
    fontFamily: FontFamily = CairoFontFamily,
    onEditHeader: () -> Unit,
    onEditMeta: () -> Unit,
    onEditBlock: (StudioQuestionBlock) -> Unit,
    onSpeakText: (String) -> Unit
) {
    val modelLabel = if (model == "B") "ب" else "أ"
    val primary = if (lowVision) Color.Black else theme.primary
    val secondary = if (lowVision) Color.Black else theme.secondary
    val accent = if (lowVision) Color.Black else theme.accent
    val bgLight = if (lowVision) Color(0xFFF3F4F6) else theme.bgLight
    val pageBg = if (lowVision) Color.White else theme.pageBg
    val qShape = RoundedCornerShape(
        topStart = theme.qTopStartRadiusDp.dp,
        topEnd = theme.qTopEndRadiusDp.dp,
        bottomEnd = theme.qBottomEndRadiusDp.dp,
        bottomStart = theme.qBottomStartRadiusDp.dp
    )
    val titleShape = RoundedCornerShape(
        topStart = theme.titleTopStartDp.dp,
        topEnd = theme.titleTopEndDp.dp,
        bottomEnd = theme.titleBottomEndDp.dp,
        bottomStart = theme.titleBottomStartDp.dp
    )
    val scaleFactor = if (lowVision) 1.24f else 1.0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(4.dp))
            .background(pageBg, RoundedCornerShape(4.dp))
            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp))
    ) {
        // 4 crisp L-shaped OMR corner registration brackets matching the futuristic studio reference
        Canvas(modifier = Modifier.matchParentSize()) {
            val pad = 8.dp.toPx()
            val len = 18.dp.toPx()
            val sw = 2.dp.toPx()
            val ink = Color(0xFF0F172A)
            // Top-left
            drawLine(ink, Offset(pad, pad), Offset(pad + len, pad), sw)
            drawLine(ink, Offset(pad, pad), Offset(pad, pad + len), sw)
            // Top-right
            drawLine(ink, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), sw)
            drawLine(ink, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), sw)
            // Bottom-left
            drawLine(ink, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), sw)
            drawLine(ink, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), sw)
            // Bottom-right
            drawLine(ink, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), sw)
            drawLine(ink, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), sw)
        }

        // Centered semi-transparent grayscale watermark logo
        if (watermarkLogo != null) {
            Image(
                bitmap = watermarkLogo.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(210.dp)
                    .alpha(0.11f)
            )
        }

        // Left vertical rotated edge signature matching the HTML template
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = paper.edgeSignature,
                fontFamily = fontFamily,
                fontSize = 7.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0F172A).copy(alpha = 0.25f),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .wrapContentWidth(unbounded = true)
                    .rotate(-90f)
                    .offset(y = 0.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 22.dp, top = 10.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (pageNumber == 1) {
                // Triple Official Yemeni Header (clickable to edit)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onEditHeader)
                        .padding(bottom = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = paper.rightHeader,
                        fontFamily = fontFamily,
                        fontSize = (8.5f * scaleFactor).sp,
                        lineHeight = (12f * scaleFactor).sp,
                        fontWeight = FontWeight.Bold,
                        color = primary,
                        modifier = Modifier.weight(1f)
                    )
                    // Center Logo Box
                    Box(
                        modifier = Modifier
                            .width(74.dp)
                            .height(58.dp)
                            .then(
                                if (mainLogo == null) {
                                    Modifier.border(
                                        1.dp,
                                        secondary.copy(alpha = 0.7f),
                                        RoundedCornerShape(4.dp)
                                    )
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (mainLogo != null) {
                            Image(
                                bitmap = mainLogo.asImageBitmap(),
                                contentDescription = "شعار المدرسة",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(2.dp)
                            )
                        } else {
                            Text(
                                "شعار المدرسة",
                                fontFamily = fontFamily,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = secondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        val leftStyleColor = primary
                        val lSize = (8.5f * scaleFactor).sp
                        val lLine = (12f * scaleFactor).sp
                        Text(paper.schoolName, fontFamily = fontFamily, fontSize = lSize, lineHeight = lLine, fontWeight = FontWeight.Bold, color = leftStyleColor, textAlign = TextAlign.End)
                        Text(paper.controlTitle, fontFamily = fontFamily, fontSize = (7.8f * scaleFactor).sp, lineHeight = lLine, fontWeight = FontWeight.Bold, color = leftStyleColor, textAlign = TextAlign.End)
                        Text(
                            RaqimFormatters.formatDigits("العام الدراسي: ${paper.academicYear}", useArabicDigits),
                            fontFamily = fontFamily, fontSize = lSize, lineHeight = lLine, fontWeight = FontWeight.Bold, color = leftStyleColor, textAlign = TextAlign.End
                        )
                        Text(
                            "النموذج: ( $modelLabel )",
                            fontFamily = fontFamily, fontSize = lSize, lineHeight = lLine, fontWeight = FontWeight.Black, color = secondary, textAlign = TextAlign.End
                        )
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.8.dp).background(primary))

                // Gradient Exam Title Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(titleShape)
                        .background(
                            if (lowVision) Brush.horizontalGradient(listOf(Color.Black, Color.Black))
                            else Brush.linearGradient(listOf(theme.gradStart, theme.gradEnd))
                        )
                        .clickable(onClick = onEditMeta)
                ) {
                    Text(
                        text = if (model == "B") "${paper.examTitle} (النموذج ب)" else paper.examTitle,
                        fontFamily = fontFamily,
                        fontSize = (11.5f * scaleFactor).sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp, horizontal = 6.dp)
                    )
                    Box(Modifier.fillMaxWidth().height(2.5.dp).background(accent))
                }

                // 4-Column Meta Grid
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bgLight, qShape)
                        .border(1.dp, primary, qShape)
                        .clickable(onClick = onEditMeta)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetaCell("المادة: ${paper.subject}", primary, fontFamily, scaleFactor, Modifier.weight(1f))
                    MetaCell("الصف: ${paper.grade}", primary, fontFamily, scaleFactor, Modifier.weight(1f))
                    MetaCell("الزمن: ${paper.duration}", primary, fontFamily, scaleFactor, Modifier.weight(1f))
                    MetaCell("الفترة: ${paper.period}", primary, fontFamily, scaleFactor, Modifier.weight(0.9f))
                }

                // Dashed Student Info Slip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.8f), qShape)
                        .dashedBorder(1.dp, secondary, 4f)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("اسم الطالب: ...............................", fontFamily = fontFamily, fontSize = (8.2f * scaleFactor).sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.weight(1.7f), maxLines = 1)
                    Text("رقم الجلوس: ............", fontFamily = fontFamily, fontSize = (8.2f * scaleFactor).sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.weight(1f), maxLines = 1)
                    Text("الشعبة: .......", fontFamily = fontFamily, fontSize = (8.2f * scaleFactor).sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.weight(0.7f), maxLines = 1)
                }

                // Red Anti-Cheat Warning Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFEF2F2))
                        .border(1.dp, Color(0xFF991B1B), RoundedCornerShape(4.dp))
                ) {
                    Box(Modifier.width(4.dp).height(26.dp).background(Color(0xFF991B1B)))
                    Text(
                        text = paper.antiCheatText,
                        fontFamily = fontFamily,
                        fontSize = (7.2f * scaleFactor).sp,
                        lineHeight = (10.5f * scaleFactor).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7F1D1D),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                // Bismillah Note
                Text(
                    text = if (model == "B") "أجب مستعيناً بالله عن جميع الأسئلة التالية (مع مراعاة اختلاف الترتيب في النموذج ب):" else paper.bismillahNote,
                    fontFamily = fontFamily,
                    fontSize = (9f * scaleFactor).sp,
                    fontWeight = FontWeight.Bold,
                    color = primary,
                    textDecoration = TextDecoration.Underline,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                )
            } else {
                // Page 2 Continuation Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bgLight, qShape)
                        .border(1.dp, primary, qShape)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetaCell("تابع الامتحان: ${paper.subject}", primary, fontFamily, scaleFactor, Modifier.weight(1.1f))
                    MetaCell("الصف: ${paper.grade}", primary, fontFamily, scaleFactor, Modifier.weight(1f))
                    MetaCell(paper.schoolName.replace("مدرسة ", ""), primary, fontFamily, scaleFactor, Modifier.weight(1f))
                    MetaCell("نموذج $modelLabel ($pageNumber من $totalPages)", primary, fontFamily, scaleFactor, Modifier.weight(0.9f))
                }
                Spacer(Modifier.height(2.dp))
            }

            // Question Blocks
            blocks.forEachIndexed { idx, block ->
                val ordinal = ExamStudioDefaults.questionOrdinals.getOrElse(startingQuestionIndex + idx) {
                    "السؤال (${startingQuestionIndex + idx + 1})"
                }
                StudioQuestionBlockView(
                    block = block,
                    ordinal = ordinal,
                    theme = theme,
                    primary = primary,
                    secondary = secondary,
                    qShape = qShape,
                    useArabicDigits = useArabicDigits,
                    lowVision = lowVision,
                    scaleFactor = scaleFactor,
                    fontFamily = fontFamily,
                    onClick = { onEditBlock(block) },
                    onSpeak = {
                        val speech = buildString {
                            append(ordinal).append(". ").append(block.title).append(". ")
                            append(block.essayPrompt)
                            block.tfItems.forEach { append(it.text).append(". ") }
                            block.mcqItems.forEach { append(it.prompt).append(". ") }
                        }
                        onSpeakText(speech)
                    }
                )
            }

            // Renaissance Motivational Banner on final page
            if (pageNumber == totalPages && paper.renaissanceBanner.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.85f), qShape)
                        .dashedBorder(1.5.dp, accent, 6f)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = paper.renaissanceBanner,
                        fontFamily = fontFamily,
                        fontSize = (8.6f * scaleFactor).sp,
                        lineHeight = (13.5f * scaleFactor).sp,
                        fontWeight = FontWeight.Bold,
                        color = primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Footer with 3 Signatures + Page Note
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().height(1.8.dp).background(primary))
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SignatureCol("أستاذ المادة", paper.teacherName, primary, secondary, fontFamily, scaleFactor, Modifier.weight(1f))
                SignatureCol("رئيس الكنترول", paper.controlOfficer, primary, secondary, fontFamily, scaleFactor, Modifier.weight(0.9f))
                SignatureCol("مدير المدرسة", paper.principalName, primary, secondary, fontFamily, scaleFactor, Modifier.weight(1f))
            }
            val footerNote = if (pageNumber == 1 && totalPages > 1) {
                "للأسئلة بقية في الورقة الثانية >>> (النموذج $modelLabel - صفحة 1 من $totalPages)"
            } else {
                "تم التصميم والإخراج بواسطة: محرر الرَّقيم التربوي ® | برمجة وتطوير: سهيل الهزبري (النموذج $modelLabel - صفحة $pageNumber من $totalPages)"
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgLight, RoundedCornerShape(3.dp))
                    .border(0.8.dp, secondary, RoundedCornerShape(3.dp))
                    .padding(vertical = 2.dp, horizontal = 4.dp)
            ) {
                Text(
                    text = RaqimFormatters.formatDigits(footerNote, useArabicDigits),
                    fontFamily = fontFamily,
                    fontSize = 7.4.sp,
                    fontWeight = FontWeight.Bold,
                    color = primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StudioQuestionBlockView(
    block: StudioQuestionBlock,
    ordinal: String,
    theme: ExamStudioTheme,
    primary: Color,
    secondary: Color,
    qShape: RoundedCornerShape,
    useArabicDigits: Boolean,
    lowVision: Boolean,
    scaleFactor: Float,
    fontFamily: FontFamily,
    onClick: () -> Unit,
    onSpeak: () -> Unit
) {
    val qHeaderBg = if (lowVision) Color.Black else theme.qHeaderBg
    val qHeaderColor = if (lowVision) Color.White else theme.qHeaderColor
    val qBorderColor = if (lowVision) Color.Black else theme.qBorderColor
    val bubbleShape = RoundedCornerShape(percent = theme.bubbleCornerPercent)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(qShape)
            .border(
                width = if (lowVision) 1.8.dp else theme.qBorderWidthDp.dp,
                color = qBorderColor,
                shape = qShape
            )
            .background(Color.White.copy(alpha = 0.65f))
            .clickable(onClick = onClick)
    ) {
        // Question Header Bar with theme right/bottom borders
        Column(modifier = Modifier.fillMaxWidth().background(qHeaderBg)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (theme.qHeaderBorderRightDp > 0f && !lowVision) {
                    Box(Modifier.width(theme.qHeaderBorderRightDp.dp).height(24.dp).background(theme.qHeaderBorderRightColor))
                }
                Row(
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val hdrTxt = if (block.title.isNotBlank()) "$ordinal: ${block.title}" else "$ordinal:"
                    Text(
                        text = RaqimFormatters.formatDigits(hdrTxt, useArabicDigits),
                        fontFamily = fontFamily,
                        fontSize = (8.8f * scaleFactor).sp,
                        fontWeight = FontWeight.Bold,
                        color = qHeaderColor,
                        modifier = Modifier.weight(1f),
                        maxLines = 2
                    )
                    if (block.marksLabel.isNotBlank()) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = RaqimFormatters.formatDigits(block.marksLabel, useArabicDigits),
                            fontFamily = fontFamily,
                            fontSize = (8f * scaleFactor).sp,
                            fontWeight = FontWeight.Bold,
                            color = qHeaderColor
                        )
                    }
                    if (lowVision) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            onClick = onSpeak,
                            color = Color.Yellow,
                            shape = CircleShape
                        ) {
                            Text("🔊", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                        }
                    }
                }
            }
            if (theme.qHeaderBorderBottomDp > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(theme.qHeaderBorderBottomDp.dp)
                        .background(if (lowVision) Color.White else theme.qHeaderBorderBottomColor)
                )
            }
        }

        // Body Content
        val dir = if (block.isLtr) LayoutDirection.Ltr else LayoutDirection.Rtl
        CompositionLocalProvider(LocalLayoutDirection provides dir) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                when (block.kind) {
                    StudioQuestionKind.TF -> {
                        block.tfItems.forEachIndexed { i, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 1.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = RaqimFormatters.formatDigits("${i + 1}. ${item.text}", useArabicDigits),
                                    fontFamily = fontFamily,
                                    fontSize = (8.6f * scaleFactor).sp,
                                    lineHeight = (12f * scaleFactor).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    StudioBubble("ص", primary, bubbleShape, if (lowVision) 20.dp else 15.dp)
                                    StudioBubble("خ", primary, bubbleShape, if (lowVision) 20.dp else 15.dp)
                                }
                            }
                            if (i < block.tfItems.lastIndex) {
                                HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 0.6.dp)
                            }
                        }
                    }
                    StudioQuestionKind.MCQ -> {
                        val letters = listOf("أ", "ب", "ج", "د")
                        block.mcqItems.forEachIndexed { i, item ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 1.5.dp)) {
                                Text(
                                    text = RaqimFormatters.formatDigits("${i + 1}- ${item.prompt}", useArabicDigits),
                                    fontFamily = fontFamily,
                                    fontSize = (8.6f * scaleFactor).sp,
                                    lineHeight = (12f * scaleFactor).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    item.options.take(4).forEachIndexed { oIdx, opt ->
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            StudioBubble(letters[oIdx], primary, bubbleShape, if (lowVision) 17.dp else 13.dp)
                                            Text(
                                                text = opt,
                                                fontFamily = fontFamily,
                                                fontSize = (8f * scaleFactor).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            if (i < block.mcqItems.lastIndex) {
                                HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 0.6.dp)
                            }
                        }
                    }
                    StudioQuestionKind.ESSAY -> {
                        if (block.centeredQuote.isNotBlank()) {
                            Text(
                                text = block.centeredQuote,
                                fontFamily = fontFamily,
                                fontSize = (9f * scaleFactor).sp,
                                fontWeight = FontWeight.Black,
                                color = primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            )
                        }
                        if (block.essayPrompt.isNotBlank()) {
                            Text(
                                text = RaqimFormatters.formatDigits(block.essayPrompt, useArabicDigits),
                                fontFamily = fontFamily,
                                fontSize = (8.6f * scaleFactor).sp,
                                lineHeight = (12.5f * scaleFactor).sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                        block.subQuestions.forEach { sq ->
                            Text(
                                text = sq,
                                fontFamily = fontFamily,
                                fontSize = (8.3f * scaleFactor).sp,
                                fontWeight = FontWeight.Bold,
                                color = secondary
                            )
                        }
                        repeat(block.answerLines.coerceIn(0, 5)) {
                            Canvas(Modifier.fillMaxWidth().height(11.dp)) {
                                drawLine(
                                    color = Color(0xFF475569),
                                    start = Offset(0f, size.height - 1f),
                                    end = Offset(size.width, size.height - 1f),
                                    strokeWidth = 1.2f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
                                )
                            }
                        }
                    }
                    StudioQuestionKind.GEO -> {
                        if (block.essayPrompt.isNotBlank()) {
                            Text(
                                text = RaqimFormatters.formatDigits(block.essayPrompt, useArabicDigits),
                                fontFamily = fontFamily,
                                fontSize = (8.6f * scaleFactor).sp,
                                lineHeight = (12.5f * scaleFactor).sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .width(154.dp)
                                    .height(86.dp)
                            ) {
                                val w = size.width
                                val h = size.height
                                drawRoundRect(
                                    color = Color(0xFFF8FAFC),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                )
                                drawRoundRect(
                                    color = primary,
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                    style = Stroke(width = 1.2.dp.toPx())
                                )
                                val cx = w / 2f
                                val cy = h / 2f
                                val r = h * 0.36f
                                drawCircle(
                                    color = secondary,
                                    radius = r,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 1.6.dp.toPx())
                                )
                                val triUp = Path().apply {
                                    moveTo(cx, cy - r * 0.94f)
                                    lineTo(cx + r * 0.88f, cy + r * 0.56f)
                                    lineTo(cx - r * 0.88f, cy + r * 0.56f)
                                    close()
                                }
                                drawPath(triUp, color = Color(0xFFFFB300), style = Stroke(width = 1.6.dp.toPx()))
                                val triDown = Path().apply {
                                    moveTo(cx, cy + r * 0.94f)
                                    lineTo(cx + r * 0.88f, cy - r * 0.56f)
                                    lineTo(cx - r * 0.88f, cy - r * 0.56f)
                                    close()
                                }
                                drawPath(
                                    triDown,
                                    color = primary,
                                    style = Stroke(width = 1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f)))
                                )
                                drawCircle(color = secondary, radius = 4.5.dp.toPx(), center = Offset(cx, cy))
                            }
                        }
                        if (block.answerLines > 0) {
                            repeat(block.answerLines.coerceIn(0, 3)) {
                                Canvas(Modifier.fillMaxWidth().height(10.dp)) {
                                    drawLine(
                                        color = Color(0xFF475569),
                                        start = Offset(0f, size.height - 1f),
                                        end = Offset(size.width, size.height - 1f),
                                        strokeWidth = 1.2f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioBubble(label: String, borderColor: Color, shape: RoundedCornerShape, size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(Color.White, shape)
            .border(1.2.dp, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 7.5.sp, fontWeight = FontWeight.Black, color = borderColor, lineHeight = 8.sp)
    }
}

@Composable
private fun MetaCell(text: String, color: Color, fontFamily: FontFamily, scaleFactor: Float, modifier: Modifier) {
    Text(
        text = text,
        fontFamily = fontFamily,
        fontSize = (7.8f * scaleFactor).sp,
        fontWeight = FontWeight.Bold,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun SignatureCol(role: String, name: String, primary: Color, secondary: Color, fontFamily: FontFamily, scaleFactor: Float, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(role, fontFamily = fontFamily, fontSize = (8f * scaleFactor).sp, fontWeight = FontWeight.Black, color = primary, maxLines = 1)
        Text(name, fontFamily = fontFamily, fontSize = (7.8f * scaleFactor).sp, fontWeight = FontWeight.Bold, color = secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// Live printable OMR Bubble Sheet preview with 4 solid black corner fiducial marks
@Composable
fun OmrBubbleSheetPreview(
    paper: ExamStudioPaper,
    theme: ExamStudioTheme,
    model: String,
    useArabicDigits: Boolean,
    shadedPreviewMap: Map<Int, Int?> = emptyMap()
) {
    val entries = extractOmrKey(if (model == "B") paper.blocksB else paper.blocksA)
    val modelLabel = if (model == "B") "ب" else "أ"
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(4.dp))
            .background(Color.White, RoundedCornerShape(4.dp))
            .padding(10.dp)
    ) {
        // 4 Fiducial Corner Marks
        Box(Modifier.size(14.dp).background(Color.Black).align(Alignment.TopStart))
        Box(Modifier.size(14.dp).background(Color.Black).align(Alignment.TopEnd))
        Box(Modifier.size(14.dp).background(Color.Black).align(Alignment.BottomStart))
        Box(Modifier.size(14.dp).background(Color.Black).align(Alignment.BottomEnd))

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.4.dp, theme.primary, RoundedCornerShape(6.dp))
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ورقة الإجابة الآلية (OMR Bubble Sheet) — نموذج ($modelLabel)", color = theme.primary, fontWeight = FontWeight.Black, fontSize = 11.sp)
                Text("${paper.schoolName} • ${paper.subject} • ${paper.grade}", color = Color.DarkGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("CODE: RAQIM-OMR-$model  •  الفقرات: ${RaqimFormatters.formatNumber(entries.size, useArabicDigits)}", color = theme.secondary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
            }

            entries.forEach { entry ->
                val opts = if (entry.isTf) listOf("ص", "خ") else listOf("أ", "ب", "ج", "د")
                val shaded = shadedPreviewMap[entry.number]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (entry.number % 2 == 1) Color(0xFFF8FAFC) else Color.Transparent, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        RaqimFormatters.formatDigits("(${entry.number}) ${entry.prompt.take(28)}", useArabicDigits),
                        fontSize = 8.8.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        opts.forEachIndexed { oIdx, lbl ->
                            val isFilled = shaded == oIdx
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(if (isFilled) Color(0xFF111827) else Color.White, CircleShape)
                                    .border(1.3.dp, Color.Black, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, fontSize = 8.sp, fontWeight = FontWeight.Black, color = if (isFilled) Color.White else Color.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.dashedBorder(width: androidx.compose.ui.unit.Dp, color: Color, dashPx: Float): Modifier =
    this.drawBehind {
        val stroke = Stroke(
            width = width.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, dashPx), 0f)
        )
        drawRoundRect(
            color = color,
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = stroke
        )
    }
