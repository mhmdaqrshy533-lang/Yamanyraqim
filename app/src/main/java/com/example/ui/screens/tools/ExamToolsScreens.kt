package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.DocumentEntity
import com.example.data.ExamEntity
import com.example.data.SchoolEntity
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldActionButton
import com.example.ui.components.PaperPreviewHeader
import com.example.ui.components.ToolTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.PaperBorder
import com.example.ui.theme.PaperInk
import com.example.ui.theme.PaperInkMuted
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftGold
import com.example.util.PdfSection
import com.example.util.RaqimFormatters
import com.example.util.RaqimPdfRequest
import org.json.JSONArray
import org.json.JSONObject

private fun darkFieldColors() = @Composable {
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AntiqueGold,
        unfocusedBorderColor = GlassBorderSubtle,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText,
        focusedLabelColor = SoftGold,
        unfocusedLabelColor = SlateText
    )
}

data class TradQuestion(val text: String, val marks: Int, val kind: String = "مقالي")
data class McqItem(
    val q: String,
    val type: String = "mcq", // "mcq" or "tf"
    val a: String = "",
    val b: String = "",
    val c: String = "",
    val d: String = "",
    val correct: String = "a",
    val marks: Int = 5
)

private fun parseTradQuestions(json: String): List<TradQuestion> = try {
    val arr = JSONArray(json)
    List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        TradQuestion(
            text = o.optString("text"),
            marks = o.optInt("marks", 10),
            kind = o.optString("kind", "مقالي")
        )
    }
} catch (_: Exception) { emptyList() }

private fun encodeTradQuestions(list: List<TradQuestion>): String = JSONArray().apply {
    list.forEach { put(JSONObject().put("text", it.text).put("marks", it.marks).put("kind", it.kind)) }
}.toString()

private fun parseMcqItems(json: String): List<McqItem> = try {
    val arr = JSONArray(json)
    List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        McqItem(
            q = o.optString("q"),
            type = o.optString("type", "mcq"),
            a = o.optString("a"),
            b = o.optString("b"),
            c = o.optString("c"),
            d = o.optString("d"),
            correct = o.optString("correct", "a"),
            marks = o.optInt("marks", 5)
        )
    }
} catch (_: Exception) { emptyList() }

private fun encodeMcqItems(list: List<McqItem>): String = JSONArray().apply {
    list.forEach {
        put(
            JSONObject().put("q", it.q).put("type", it.type)
                .put("a", it.a).put("b", it.b).put("c", it.c).put("d", it.d)
                .put("correct", it.correct).put("marks", it.marks)
        )
    }
}.toString()

// Tool #1: Traditional Exam Editor
@Composable
fun TraditionalExamScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    exams: List<ExamEntity>,
    onBack: () -> Unit,
    onSave: (ExamEntity) -> Unit,
    onDuplicate: (ExamEntity) -> Unit,
    onDelete: (ExamEntity) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val useArabic = prefs.useArabicNumerals
    val tintColor = RaqimFormatters.parseColorSafe(prefs.paperTintHex)
    var selectedExamId by remember(exams.size) { mutableStateOf(exams.firstOrNull()?.id ?: 0L) }
    val active = exams.firstOrNull { it.id == selectedExamId } ?: exams.firstOrNull()

    var title by remember(active?.id) { mutableStateOf(active?.title ?: "اختبار نهاية الفصل الدراسي الأول") }
    var subject by remember(active?.id) { mutableStateOf(active?.subject ?: "الرياضيات") }
    var grade by remember(active?.id) { mutableStateOf(active?.grade ?: "التاسع") }
    var term by remember(active?.id) { mutableStateOf(active?.term ?: "الفصل الدراسي الأول") }
    var duration by remember(active?.id) { mutableStateOf((active?.durationMinutes ?: 90).toString()) }
    var notes by remember(active?.id) { mutableStateOf(active?.headerNotes ?: "أجب عن جميع الأسئلة التالية بخط واضح.") }
    var includeSlip by remember(active?.id) { mutableStateOf(active?.includeSeatSlip ?: true) }
    val questions = remember(active?.id) {
        mutableStateListOf<TradQuestion>().apply {
            addAll(parseTradQuestions(active?.contentJson ?: "[]"))
        }
    }
    var newQText by remember { mutableStateOf("") }
    var newQMarks by remember { mutableStateOf("10") }
    var showPreview by remember { mutableStateOf(false) }

    val totalMarks = questions.sumOf { it.marks }

    fun buildExam(): ExamEntity = (active ?: ExamEntity(schoolId = school.id, title = title, subject = subject, grade = grade)).copy(
        title = title,
        subject = subject,
        grade = grade,
        term = term,
        durationMinutes = duration.toIntOrNull() ?: 90,
        totalMarks = totalMarks,
        type = "traditional",
        includeSeatSlip = includeSlip,
        headerNotes = notes,
        contentJson = encodeTradQuestions(questions)
    )

    fun buildPdf() = RaqimPdfRequest(
        fileName = "exam_${subject}_$grade",
        title = title,
        subtitle = "$subject • الصف $grade • الزمن: $duration د • الدرجة: $totalMarks",
        school = school,
        prefs = prefs,
        showSeatSlip = includeSlip,
        sections = listOf(
            PdfSection("تعليمات الاختبار", notes)
        ) + questions.mapIndexed { idx, q ->
            PdfSection("السؤال (${idx + 1}) — [${q.kind}] — (${q.marks} درجة)", q.text)
        }
    )

    GlassBackdrop {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "محرر الامتحانات التقليدية",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Saved Exams Switcher & Duplicate Previous Year
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        exams.forEach { ex ->
                            FilterChip(
                                selected = ex.id == active?.id,
                                onClick = { selectedExamId = ex.id },
                                label = { Text("${ex.subject} - ${ex.grade}") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AntiqueGold, selectedLabelColor = MidnightDeep)
                            )
                        }
                        if (active != null) {
                            AssistChip(
                                onClick = { onDuplicate(active) },
                                label = { Text("تكرار العام السابق") },
                                leadingIcon = { Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp), tint = EmeraldTeal) },
                                colors = AssistChipDefaults.assistChipColors(labelColor = IvoryText)
                            )
                        }
                    }
                }

                // View toggle
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !showPreview, onClick = { showPreview = false }, label = { Text("التحرير والأسئلة") })
                        FilterChip(selected = showPreview, onClick = { showPreview = true }, label = { Text("معاينة ورقة A4") })
                    }
                }

                if (showPreview) {
                    item {
                        PaperPreviewHeader(school, title, "$subject • الصف $grade • $totalMarks درجة", tintColor)
                        Spacer(Modifier.height(8.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PaperWhite, RoundedCornerShape(12.dp))
                                .border(1.dp, PaperBorder, RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (includeSlip) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, PaperInkMuted, RoundedCornerShape(6.dp))
                                        .padding(8.dp)
                                ) {
                                    Text("اسم الطالب: ..........................  الصف: $grade  رقم الجلوس: [      ]", style = MaterialTheme.typography.bodySmall, color = PaperInk)
                                }
                            }
                            Text(notes, style = MaterialTheme.typography.bodySmall, color = PaperInkMuted)
                            questions.forEachIndexed { i, q ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, PaperBorder, RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(RaqimFormatters.formatDigits("س${i + 1}: ${q.kind}", useArabic), color = tintColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                        Text(RaqimFormatters.formatDigits("(${q.marks} درجة)", useArabic), color = PaperInkMuted, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(RaqimFormatters.formatDigits(q.text, useArabic), color = PaperInk, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                } else {
                    item {
                        val fc = darkFieldColors()()
                        GlassCard(strong = true) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(title, { title = it }, label = { Text("عنوان الامتحان") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(subject, { subject = it }, label = { Text("المادة") }, modifier = Modifier.weight(1f), colors = fc)
                                    OutlinedTextField(grade, { grade = it }, label = { Text("الصف") }, modifier = Modifier.weight(1f), colors = fc)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(term, { term = it }, label = { Text("الفصل") }, modifier = Modifier.weight(1f), colors = fc)
                                    OutlinedTextField(duration, { duration = it }, label = { Text("الزمن (دقيقة)") }, modifier = Modifier.weight(1f), colors = fc)
                                }
                                OutlinedTextField(notes, { notes = it }, label = { Text("ملاحظات الترويسة") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("تضمين قسيمة رقم الجلوس للكنترول", color = IvoryText, style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = includeSlip, onCheckedChange = { includeSlip = it }, colors = SwitchDefaults.colors(checkedTrackColor = AntiqueGold))
                                }
                                Text(
                                    RaqimFormatters.formatDigits("مجموع الدرجات المحسوب: $totalMarks درجة", useArabic),
                                    color = SoftGold, style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    itemsIndexed(questions) { idx, q ->
                        GlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        RaqimFormatters.formatDigits("سؤال ${idx + 1} (${q.marks} درجة) • ${q.kind}", useArabic),
                                        style = MaterialTheme.typography.labelLarge, color = AntiqueGold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(RaqimFormatters.formatDigits(q.text, useArabic), style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                                }
                                IconButton(onClick = { questions.removeAt(idx) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف السؤال", tint = RoseAlert)
                                }
                            }
                        }
                    }

                    item {
                        val fc = darkFieldColors()()
                        GlassCard(accentBorder = EmeraldTeal) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("إضافة سؤال جديد", color = EmeraldTeal, style = MaterialTheme.typography.titleSmall)
                                OutlinedTextField(newQText, { newQText = it }, label = { Text("نص السؤال") }, modifier = Modifier.fillMaxWidth(), minLines = 2, colors = fc)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(newQMarks, { newQMarks = it }, label = { Text("الدرجة") }, modifier = Modifier.width(100.dp), colors = fc)
                                    GoldActionButton(
                                        text = "إدراج السؤال",
                                        onClick = {
                                            if (newQText.isNotBlank()) {
                                                questions.add(TradQuestion(newQText.trim(), newQMarks.toIntOrNull() ?: 10))
                                                newQText = ""
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        icon = { Icon(Icons.Rounded.Add, null) }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GoldActionButton(
                                text = "حفظ الامتحان",
                                onClick = { onSave(buildExam()) },
                                modifier = Modifier.weight(1f),
                                icon = { Icon(Icons.Rounded.Save, null) }
                            )
                            if (active != null && exams.size > 1) {
                                IconButton(onClick = { onDelete(active) }) {
                                    Icon(Icons.Rounded.Delete, "حذف", tint = RoseAlert)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Tool #2: MCQ Automation Exam Editor with Model A / Model B Shuffle & Answer Key
@Composable
fun McqExamScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    exams: List<ExamEntity>,
    onBack: () -> Unit,
    onSave: (ExamEntity) -> Unit,
    onDuplicate: (ExamEntity) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val useArabic = prefs.useArabicNumerals
    val active = exams.firstOrNull()
    var title by remember(active?.id) { mutableStateOf(active?.title ?: "نموذج أتمتة الفصل الدراسي") }
    var subject by remember(active?.id) { mutableStateOf(active?.subject ?: "الرياضيات") }
    var grade by remember(active?.id) { mutableStateOf(active?.grade ?: "التاسع") }
    var modelVariant by remember { mutableStateOf("أ") } // "أ" or "ب"
    var showAnswerKey by remember { mutableStateOf(true) }
    val items = remember(active?.id) {
        mutableStateListOf<McqItem>().apply { addAll(parseMcqItems(active?.contentJson ?: "[]")) }
    }
    var newQ by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correct by remember { mutableStateOf("a") }

    val displayedItems = remember(items.toList(), modelVariant) {
        if (modelVariant == "ب") items.reversed() else items.toList()
    }

    fun buildPdf() = RaqimPdfRequest(
        fileName = "mcq_${subject}_model_$modelVariant",
        title = "$title — نموذج ($modelVariant)",
        subtitle = "$subject • الصف $grade • المجموع: ${items.sumOf { it.marks }} درجة",
        school = school,
        prefs = prefs,
        showSeatSlip = true,
        sections = displayedItems.mapIndexed { idx, it ->
            val optionsText = if (it.type == "tf") {
                "( ) ${it.a}      ( ) ${it.b}"
            } else {
                "أ) ${it.a}   ب) ${it.b}   ج) ${it.c}   د) ${it.d}"
            }
            PdfSection("(${idx + 1}) ${it.q} [${it.marks} درجات]", optionsText)
        } + if (showAnswerKey) {
            listOf(
                PdfSection(
                    heading = "مفتاح الإجابة المعتمد — نموذج ($modelVariant)",
                    tableHeaders = listOf("رقم السؤال", "الإجابة الصحيحة", "الدرجة"),
                    tableRows = displayedItems.mapIndexed { idx, it ->
                        val ansLabel = when (it.correct) {
                            "a" -> if (it.type == "tf") "صح" else "أ"
                            "b" -> if (it.type == "tf") "خطأ" else "ب"
                            "c" -> "ج"
                            else -> "د"
                        }
                        listOf("${idx + 1}", ansLabel, "${it.marks}")
                    }
                )
            )
        } else emptyList()
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "محرر امتحانات الأتمتة (أ/ب)",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    GlassCard(strong = true, accentBorder = EmeraldTeal) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val fc = darkFieldColors()()
                            OutlinedTextField(title, { title = it }, label = { Text("عنوان اختبار الأتمتة") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(subject, { subject = it }, label = { Text("المادة") }, modifier = Modifier.weight(1f), colors = fc)
                                OutlinedTextField(grade, { grade = it }, label = { Text("الصف") }, modifier = Modifier.weight(1f), colors = fc)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = modelVariant == "أ", onClick = { modelVariant = "أ" }, label = { Text("نموذج أ") })
                                    FilterChip(selected = modelVariant == "ب", onClick = { modelVariant = "ب" }, label = { Text("نموذج ب (مخلوط)") })
                                }
                                IconButton(onClick = { modelVariant = if (modelVariant == "أ") "ب" else "أ" }) {
                                    Icon(Icons.Rounded.Shuffle, "تبديل النموذج", tint = EmeraldTeal)
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("مزامنة وإرفاق مفتاح الإجابة", color = IvoryText, style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = showAnswerKey, onCheckedChange = { showAnswerKey = it }, colors = SwitchDefaults.colors(checkedTrackColor = EmeraldTeal))
                            }
                        }
                    }
                }

                itemsIndexed(displayedItems) { idx, q ->
                    GlassCard {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(RaqimFormatters.formatDigits("${idx + 1}. ${q.q}", useArabic), color = IvoryText, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                IconButton(onClick = { items.remove(q) }) {
                                    Icon(Icons.Rounded.Delete, "حذف", tint = RoseAlert)
                                }
                            }
                            val opts = if (q.type == "tf") "أ) ${q.a}   |   ب) ${q.b}" else "أ) ${q.a}  •  ب) ${q.b}  •  ج) ${q.c}  •  د) ${q.d}"
                            Text(RaqimFormatters.formatDigits(opts, useArabic), color = SlateText, style = MaterialTheme.typography.bodySmall)
                            if (showAnswerKey) {
                                val ansText = when (q.correct) { "a" -> "أ"; "b" -> "ب"; "c" -> "ج"; else -> "د" }
                                Text("الإجابة الصحيحة: $ansText", color = EmeraldTeal, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    val fc = darkFieldColors()()
                    GlassCard(accentBorder = AntiqueGold) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("إضافة سؤال اختيار من متعدد", color = SoftGold, style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(newQ, { newQ = it }, label = { Text("نص السؤال") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(optA, { optA = it }, label = { Text("أ") }, modifier = Modifier.weight(1f), colors = fc)
                                OutlinedTextField(optB, { optB = it }, label = { Text("ب") }, modifier = Modifier.weight(1f), colors = fc)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(optC, { optC = it }, label = { Text("ج") }, modifier = Modifier.weight(1f), colors = fc)
                                OutlinedTextField(optD, { optD = it }, label = { Text("د") }, modifier = Modifier.weight(1f), colors = fc)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("a" to "أ", "b" to "ب", "c" to "ج", "d" to "د").forEach { (k, lbl) ->
                                    FilterChip(selected = correct == k, onClick = { correct = k }, label = { Text("صح: $lbl") })
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoldActionButton(
                                    text = "إضافة السؤال",
                                    onClick = {
                                        if (newQ.isNotBlank()) {
                                            items.add(McqItem(newQ.trim(), "mcq", optA, optB, optC, optD, correct, 5))
                                            newQ = ""; optA = ""; optB = ""; optC = ""; optD = ""
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                GoldActionButton(
                                    text = "حفظ",
                                    onClick = {
                                        val target = (active ?: ExamEntity(schoolId = school.id, title = title, subject = subject, grade = grade, type = "mcq"))
                                            .copy(title = title, subject = subject, grade = grade, type = "mcq", totalMarks = items.sumOf { it.marks }, contentJson = encodeMcqItems(items))
                                        onSave(target)
                                    },
                                    modifier = Modifier.weight(0.7f),
                                    icon = { Icon(Icons.Rounded.Save, null) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Tool #3: Equations & Geometric Drawings
@Composable
fun EquationsGeoScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    docs: List<DocumentEntity>,
    onBack: () -> Unit,
    onSave: (DocumentEntity) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val active = docs.firstOrNull()
    var title by remember(active?.id) { mutableStateOf(active?.title ?: "ورقة عمل المعادلات والهندسة") }
    var eqText by remember(active?.id) { mutableStateOf(active?.bodyText ?: "س² + ص² = نق²\nس = (-ب ± √(ب² - 4أج)) ÷ 2أ") }
    var selectedShape by remember { mutableStateOf("right_triangle") }
    val symbols = listOf("√", "±", "²", "³", "÷", "×", "π", "∑", "∫", "≠", "≤", "≥", "∠", "△", "⊥", "∥")
    val shapes = listOf("right_triangle" to "مثلث قائم", "circle" to "دائرة", "rectangle" to "مستطيل", "axes" to "محاور إحداثية")

    fun buildPdf() = RaqimPdfRequest(
        fileName = "equations_sheet",
        title = title,
        subtitle = "أداة المعادلات والرسوم الهندسية",
        school = school,
        prefs = prefs,
        sections = listOf(
            PdfSection("المعادلات والصيغ الرياضية", eqText),
            PdfSection("الشكل الهندسي المرفق", "نوع الشكل: ${shapes.firstOrNull { it.first == selectedShape }?.second.orEmpty()}")
        )
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "المعادلات والرسوم الهندسية",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    val fc = darkFieldColors()()
                    GlassCard(strong = true) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(title, { title = it }, label = { Text("عنوان ورقة العمل") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            Text("لوحة الرموز الرياضية السريعة:", color = SoftGold, style = MaterialTheme.typography.labelMedium)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                symbols.forEach { sym ->
                                    Surface(
                                        onClick = { eqText += sym },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MidnightElevated,
                                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.4f))
                                    ) {
                                        Text(sym, color = IvoryText, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            OutlinedTextField(eqText, { eqText = it }, label = { Text("صياغة المعادلات والأسئلة") }, minLines = 4, modifier = Modifier.fillMaxWidth(), colors = fc)
                        }
                    }
                }
                item {
                    GlassCard(accentBorder = EmeraldTeal) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("الراسم الهندسي التفاعلي", color = EmeraldTeal, style = MaterialTheme.typography.titleSmall)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                shapes.forEach { (id, label) ->
                                    FilterChip(selected = selectedShape == id, onClick = { selectedShape = id }, label = { Text(label) })
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .background(PaperWhite, RoundedCornerShape(12.dp))
                                    .border(1.dp, PaperBorder, RoundedCornerShape(12.dp))
                                    .padding(16.dp)
                            ) {
                                Canvas(Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height
                                    val ink = Color(0xFF0F5C4D)
                                    val accent = Color(0xFFB8932F)
                                    when (selectedShape) {
                                        "right_triangle" -> {
                                            val p = Path().apply {
                                                moveTo(w * 0.25f, h * 0.18f)
                                                lineTo(w * 0.25f, h * 0.85f)
                                                lineTo(w * 0.78f, h * 0.85f)
                                                close()
                                            }
                                            drawPath(p, ink, style = Stroke(width = 5f))
                                            drawRect(accent, Offset(w * 0.25f, h * 0.85f - 24f), Size(24f, 24f), style = Stroke(3f))
                                        }
                                        "circle" -> {
                                            val r = minOf(w, h) * 0.38f
                                            val c = Offset(w / 2f, h / 2f)
                                            drawCircle(ink, r, c, style = Stroke(5f))
                                            drawLine(accent, c, Offset(c.x + r, c.y), strokeWidth = 4f)
                                            drawCircle(accent, 7f, c)
                                        }
                                        "rectangle" -> {
                                            drawRect(ink, Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.56f), style = Stroke(5f))
                                            drawLine(accent, Offset(w * 0.18f, h * 0.22f), Offset(w * 0.82f, h * 0.78f), strokeWidth = 3f)
                                        }
                                        "axes" -> {
                                            drawLine(ink, Offset(w * 0.1f, h / 2f), Offset(w * 0.9f, h / 2f), strokeWidth = 4f)
                                            drawLine(ink, Offset(w / 2f, h * 0.1f), Offset(w / 2f, h * 0.9f), strokeWidth = 4f)
                                            drawLine(accent, Offset(w * 0.2f, h * 0.8f), Offset(w * 0.8f, h * 0.2f), strokeWidth = 4.5f)
                                        }
                                    }
                                }
                            }
                            GoldActionButton(
                                text = "حفظ الورقة الهندسية",
                                onClick = {
                                    onSave(
                                        (active ?: DocumentEntity(schoolId = school.id, docType = "equation", title = title))
                                            .copy(title = title, bodyText = eqText, extraJson = JSONObject().put("shape", selectedShape).toString())
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                icon = { Icon(Icons.Rounded.Save, null) }
                            )
                        }
                    }
                }
            }
        }
    }
}
