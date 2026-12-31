package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import com.example.util.RaqimFormatters

private val StudioGold = Color(0xFFFFB300)
private val StudioCyan = Color(0xFF38BDF8)
private val StudioTeal = Color(0xFF14B8A6)
private val StudioRose = Color(0xFFFB7185)
private val StudioBgDark = Color(0xFF020617)
private val StudioSlate = Color(0xFFCBD5E1)

@Composable
internal fun studioFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StudioGold,
    unfocusedBorderColor = Color(0x5594A3B8),
    focusedTextColor = Color(0xFFF8FAFC),
    unfocusedTextColor = Color(0xFFF8FAFC),
    focusedContainerColor = StudioBgDark.copy(alpha = 0.72f),
    unfocusedContainerColor = StudioBgDark.copy(alpha = 0.55f),
    focusedLabelColor = StudioGold,
    unfocusedLabelColor = StudioSlate,
    cursorColor = StudioGold
)

@Composable
internal fun StudioMetaTab(
    paper: ExamStudioPaper,
    onUpdatePaper: (ExamStudioPaper) -> Unit
) {
    val fc = studioFieldColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = paper.rightHeader,
            onValueChange = { onUpdatePaper(paper.copy(rightHeader = it)) },
            label = { Text("الترويسة اليمنى (الجمهورية/الوزارة/المحافظة/المديرية)", fontSize = 10.sp) },
            minLines = 3,
            colors = fc,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = paper.schoolName,
            onValueChange = { onUpdatePaper(paper.copy(schoolName = it)) },
            label = { Text("اسم المدرسة", fontSize = 10.sp) },
            singleLine = true,
            colors = fc,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = paper.examTitle,
            onValueChange = { onUpdatePaper(paper.copy(examTitle = it)) },
            label = { Text("عنوان الامتحان", fontSize = 10.sp) },
            singleLine = true,
            colors = fc,
            modifier = Modifier.fillMaxWidth()
        )
        Text("اختر المادة:", fontFamily = CairoFontFamily, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = StudioGold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ExamStudioDefaults.subjects.forEach { s ->
                FilterChip(
                    selected = paper.subject == s,
                    onClick = { onUpdatePaper(paper.copy(subject = s)) },
                    label = { Text(s, fontSize = 10.sp, maxLines = 1) }
                )
            }
        }
        Text("اختر الصف:", fontFamily = CairoFontFamily, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = StudioGold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            ExamStudioDefaults.grades.forEach { g ->
                FilterChip(
                    selected = paper.grade == g,
                    onClick = { onUpdatePaper(paper.copy(grade = g)) },
                    label = { Text(g, fontSize = 10.sp, maxLines = 1) }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = paper.duration,
                onValueChange = { onUpdatePaper(paper.copy(duration = it)) },
                label = { Text("الزمن", fontSize = 10.sp) },
                singleLine = true,
                colors = fc,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = paper.academicYear,
                onValueChange = { onUpdatePaper(paper.copy(academicYear = it)) },
                label = { Text("العام الدراسي", fontSize = 10.sp) },
                singleLine = true,
                colors = fc,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = paper.teacherName,
                onValueChange = { onUpdatePaper(paper.copy(teacherName = it)) },
                label = { Text("أستاذ المادة", fontSize = 10.sp) },
                singleLine = true,
                colors = fc,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = paper.principalName,
                onValueChange = { onUpdatePaper(paper.copy(principalName = it)) },
                label = { Text("مدير المدرسة", fontSize = 10.sp) },
                singleLine = true,
                colors = fc,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = paper.controlOfficer,
            onValueChange = { onUpdatePaper(paper.copy(controlOfficer = it)) },
            label = { Text("رئيس الكنترول", fontSize = 10.sp) },
            singleLine = true,
            colors = fc,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = paper.edgeSignature,
            onValueChange = { onUpdatePaper(paper.copy(edgeSignature = it)) },
            label = { Text("توقيع الحافة الجانبية", fontSize = 10.sp) },
            singleLine = true,
            colors = fc,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun StudioQuestionsTab(
    model: String,
    blocks: List<StudioQuestionBlock>,
    useArabic: Boolean,
    onAddBlock: (StudioQuestionKind) -> Unit,
    onUpdateBlock: (StudioQuestionBlock) -> Unit,
    onDeleteBlock: (String) -> Unit,
    onMoveBlock: (Int, Int) -> Unit
) {
    val totalMarks = computeBlockMarks(blocks)
    val fc = studioFieldColors()
    val hasWarn = totalMarks <= 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Live Score Status Bar matching HTML score-bar
        Surface(
            color = if (hasWarn) Color(0x33EF4444) else Color(0x2814B8A6),
            border = BorderStroke(1.dp, if (hasWarn) Color(0x99EF4444) else StudioTeal.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(9.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "مجموع الدرجات (${if (model == "B") "ب" else "أ"}):",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = if (hasWarn) Color(0xFFFECACA) else Color(0xFFCCFBF1)
                )
                Text(
                    RaqimFormatters.formatNumber(totalMarks, useArabic),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = if (hasWarn) StudioRose else StudioGold
                )
            }
        }

        // 4 Quick-Add Question Buttons (2x2 Grid matching HTML)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAddBtn("+ صح / خطأ", StudioGold, Color(0xFF0F172A), Modifier.weight(1f)) { onAddBlock(StudioQuestionKind.TF) }
            QuickAddBtn("+ اختيار متعدد", StudioCyan, Color(0xFF082F49), Modifier.weight(1f)) { onAddBlock(StudioQuestionKind.MCQ) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAddBtn("+ مقالي / إعراب", Color(0xFF334155), Color(0xFFF8FAFC), Modifier.weight(1f)) { onAddBlock(StudioQuestionKind.ESSAY) }
            QuickAddBtn("+ شكل هندسي", StudioTeal, Color(0xFF042F2E), Modifier.weight(1f)) { onAddBlock(StudioQuestionKind.GEO) }
        }

        // Editable question cards
        blocks.forEachIndexed { idx, blk ->
            Surface(
                color = Color(0xB31E293B),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0x4494A3B8)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "#${idx + 1} (${blk.kind.name}) • ص${blk.page}",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = StudioGold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (idx > 0) onMoveBlock(idx, idx - 1) },
                                enabled = idx > 0
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, "أعلى", tint = if (idx > 0) StudioCyan else Color.Gray, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { if (idx < blocks.lastIndex) onMoveBlock(idx, idx + 1) },
                                enabled = idx < blocks.lastIndex
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, "أسفل", tint = if (idx < blocks.lastIndex) StudioCyan else Color.Gray, modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { onDeleteBlock(blk.id) }) {
                                Icon(Icons.Rounded.Delete, "حذف", tint = StudioRose, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = blk.title,
                            onValueChange = { onUpdateBlock(blk.copy(title = it)) },
                            label = { Text("عنوان السؤال", fontSize = 9.5.sp) },
                            singleLine = true,
                            colors = fc,
                            modifier = Modifier.weight(1.7f)
                        )
                        OutlinedTextField(
                            value = blk.marksValue.toString(),
                            onValueChange = { raw ->
                                val num = raw.filter { c -> c.isDigit() }.toIntOrNull() ?: 0
                                onUpdateBlock(blk.copy(marksValue = num, marksLabel = if (num > 0) "($num درجات)" else ""))
                            },
                            label = { Text("الدرجة", fontSize = 9.5.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fc,
                            modifier = Modifier.weight(0.7f)
                        )
                    }

                    when (blk.kind) {
                        StudioQuestionKind.TF -> {
                            val raw = blk.tfItems.joinToString("\n") { it.text }
                            OutlinedTextField(
                                value = raw,
                                onValueChange = { txt ->
                                    val updated = txt.lines().filter { it.isNotBlank() }.mapIndexed { i, line ->
                                        blk.tfItems.getOrNull(i)?.copy(text = line) ?: StudioTfStatement(line, true)
                                    }
                                    onUpdateBlock(blk.copy(tfItems = updated))
                                },
                                label = { Text("الفقرات (سطر لكل فقرة)", fontSize = 9.5.sp) },
                                minLines = 2,
                                colors = fc,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        StudioQuestionKind.MCQ -> {
                            blk.mcqItems.forEachIndexed { qIdx, mq ->
                                OutlinedTextField(
                                    value = mq.prompt,
                                    onValueChange = { newPrompt ->
                                        val list = blk.mcqItems.toMutableList()
                                        list[qIdx] = mq.copy(prompt = newPrompt)
                                        onUpdateBlock(blk.copy(mcqItems = list))
                                    },
                                    label = { Text("فقرة ${qIdx + 1}", fontSize = 9.sp) },
                                    singleLine = true,
                                    colors = fc,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        StudioQuestionKind.ESSAY, StudioQuestionKind.GEO -> {
                            OutlinedTextField(
                                value = blk.essayPrompt,
                                onValueChange = { onUpdateBlock(blk.copy(essayPrompt = it)) },
                                label = { Text("نص السؤال", fontSize = 9.5.sp) },
                                minLines = 2,
                                colors = fc,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = blk.modelAnswer,
                                onValueChange = { onUpdateBlock(blk.copy(modelAnswer = it)) },
                                label = { Text("الإجابة النموذجية (للمفتاح)", fontSize = 9.5.sp) },
                                singleLine = true,
                                colors = fc,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAddBtn(label: String, bg: Color, fg: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, fontFamily = CairoFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, color = fg, maxLines = 1)
        }
    }
}

@Composable
internal fun StudioStyleTab(
    currentThemeId: String,
    paperScale: Float,
    onSelectTheme: (String) -> Unit,
    onChangeScale: (Float) -> Unit,
    onPickLogo: () -> Unit,
    onPickWatermark: () -> Unit,
    onPickFont: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("القوالب البصرية (10 قوالب رسمية)", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = StudioGold)
        ExamStudioThemes.all.forEach { t ->
            val selected = t.id == currentThemeId
            Surface(
                onClick = { onSelectTheme(t.id) },
                color = if (selected) Color(0x33FFB300) else Color(0x551E293B),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (selected) StudioGold else Color(0x3394A3B8)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(t.primary).border(2.dp, t.accent, CircleShape))
                    Text(
                        t.label,
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = Color(0xFFF8FAFC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0x3394A3B8))

        Text("تكبير المعاينة (${(paperScale * 100).toInt()}%)", fontFamily = CairoFontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = StudioCyan)
        Slider(
            value = paperScale,
            onValueChange = onChangeScale,
            valueRange = 0.65f..1.05f,
            colors = SliderDefaults.colors(thumbColor = StudioGold, activeTrackColor = StudioCyan)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onPickLogo, border = BorderStroke(1.dp, StudioGold.copy(alpha = 0.6f)), modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Image, null, tint = StudioGold, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("الشعار", fontSize = 10.5.sp, color = Color.White, maxLines = 1)
            }
            OutlinedButton(onClick = onPickWatermark, border = BorderStroke(1.dp, StudioCyan.copy(alpha = 0.6f)), modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.WaterDrop, null, tint = StudioCyan, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("علامة مائية", fontSize = 10.5.sp, color = Color.White, maxLines = 1)
            }
        }

        OutlinedButton(onClick = onPickFont, border = BorderStroke(1.dp, Color(0x66FFFFFF)), modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.FontDownload, null, tint = StudioGold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("استيراد خط مخصص (TTF / OTF)", fontSize = 11.sp, color = Color.White)
        }

        HorizontalDivider(color = Color(0x3394A3B8))

        Text("ملفات المشروع (.raq.json)", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = StudioGold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onExportJson,
                colors = ButtonDefaults.buttonColors(containerColor = StudioGold, contentColor = Color(0xFF0F172A)),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Download, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("تصدير", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onImportJson,
                border = BorderStroke(1.dp, StudioCyan),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Upload, null, tint = StudioCyan, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("استيراد", fontSize = 11.sp, color = Color.White)
            }
        }
    }
}

@Composable
internal fun StudioKeyTab(
    model: String,
    blocks: List<StudioQuestionBlock>,
    useArabic: Boolean,
    onOpenOmr: () -> Unit
) {
    val letters = listOf("أ", "ب", "ج", "د")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "مفتاح الإجابة الآلي — النموذج (${if (model == "B") "ب" else "أ"})",
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            color = StudioGold
        )
        Button(
            onClick = onOpenOmr,
            colors = ButtonDefaults.buttonColors(containerColor = StudioTeal, contentColor = Color(0xFF042F2E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.QrCodeScanner, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("فتح ورقة البابل شيت ومصحح OMR", fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
        HorizontalDivider(color = Color(0x3394A3B8))

        blocks.forEachIndexed { idx, blk ->
            Surface(
                color = Color(0x881E293B),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        RaqimFormatters.formatDigits("${idx + 1}. ${blk.title.ifBlank { blk.essayPrompt.take(36) }}", useArabic),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFFF8FAFC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    when (blk.kind) {
                        StudioQuestionKind.TF -> blk.tfItems.forEachIndexed { i, st ->
                            Text(
                                "  (${i + 1}) ${if (st.isTrue) "ص ✓" else "خ ✗"}",
                                fontSize = 10.5.sp,
                                color = if (st.isTrue) StudioTeal else StudioRose,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StudioQuestionKind.MCQ -> blk.mcqItems.forEachIndexed { i, mq ->
                            val lbl = letters.getOrElse(mq.correctIndex) { "أ" }
                            val optTxt = mq.options.getOrElse(mq.correctIndex) { "" }
                            Text(
                                "  (${i + 1}) $lbl — $optTxt",
                                fontSize = 10.5.sp,
                                color = StudioCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        StudioQuestionKind.ESSAY, StudioQuestionKind.GEO -> {
                            Text(
                                "  ${blk.modelAnswer.ifBlank { "يُقيّم حسب الإجابة النموذجية للمعلم" }}",
                                fontSize = 10.5.sp,
                                color = StudioGold
                            )
                        }
                    }
                }
            }
        }
    }
}
