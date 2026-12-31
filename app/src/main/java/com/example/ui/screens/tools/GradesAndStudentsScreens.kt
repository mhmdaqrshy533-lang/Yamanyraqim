package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.AttendanceEntity
import com.example.data.MonthlyGradeEntity
import com.example.data.SchoolEntity
import com.example.data.StudentEntity
import com.example.data.YearWorkEntity
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldActionButton
import com.example.ui.components.MetricPill
import com.example.ui.components.ToolTopBar
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftGold
import com.example.util.PdfSection
import com.example.util.RaqimFormatters
import com.example.util.RaqimPdfRequest

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AntiqueGold,
    unfocusedBorderColor = GlassBorderSubtle,
    focusedTextColor = IvoryText,
    unfocusedTextColor = IvoryText,
    focusedLabelColor = SoftGold,
    unfocusedLabelColor = SlateText
)

// Tool #6: Monthly Grades Register (linked to students)
@Composable
fun MonthlyGradesScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    students: List<StudentEntity>,
    grades: List<MonthlyGradeEntity>,
    onBack: () -> Unit,
    onSyncStudents: (String) -> Unit,
    onSaveGrade: (MonthlyGradeEntity) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val useArabic = prefs.useArabicNumerals
    var subject by remember { mutableStateOf("الرياضيات") }
    var m1Label by remember { mutableStateOf("المحصلة ١") }
    var m2Label by remember { mutableStateOf("المحصلة ٢") }
    var m3Label by remember { mutableStateOf("المحصلة ٣") }
    var editingGrade by remember { mutableStateOf<MonthlyGradeEntity?>(null) }

    val studentMap = remember(students) { students.associateBy { it.id } }
    val filtered = remember(grades, subject) { grades.filter { it.subject == subject } }

    fun buildPdf() = RaqimPdfRequest(
        fileName = "monthly_grades_$subject",
        title = "سجل المحصلات الشهرية — $subject",
        subtitle = "إجمالي الطلاب: ${filtered.size}",
        school = school,
        prefs = prefs,
        sections = listOf(
            PdfSection(
                heading = "كشف رصد المحصلات والخلاصة التلقائية",
                tableHeaders = listOf("م", "اسم الطالب", m1Label, m2Label, m3Label, "النهائي", "المجموع"),
                tableRows = filtered.mapIndexed { i, g ->
                    val name = studentMap[g.studentId]?.fullName ?: "طالب"
                    val total = g.m1Score + g.m2Score + g.m3Score + g.finalScore
                    listOf(
                        "${i + 1}",
                        name,
                        RaqimFormatters.formatDecimal(g.m1Score, useArabic),
                        RaqimFormatters.formatDecimal(g.m2Score, useArabic),
                        RaqimFormatters.formatDecimal(g.m3Score, useArabic),
                        RaqimFormatters.formatDecimal(g.finalScore, useArabic),
                        RaqimFormatters.formatDecimal(total, useArabic)
                    )
                }
            )
        )
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "سجلات المحصلات الشهرية",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    val fc = fieldColors()
                    GlassCard(strong = true, accentBorder = AntiqueGold) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(subject, { subject = it }, label = { Text("المادة") }, singleLine = true, colors = fc, modifier = Modifier.weight(1f))
                                GoldActionButton(
                                    text = "مزامنة الطلاب",
                                    onClick = { onSyncStudents(subject.trim().ifEmpty { "الرياضيات" }) },
                                    icon = { Icon(Icons.Rounded.Sync, null, modifier = Modifier.size(18.dp)) }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(m1Label, { m1Label = it }, label = { Text("مسمى ١") }, singleLine = true, colors = fc, modifier = Modifier.weight(1f))
                                OutlinedTextField(m2Label, { m2Label = it }, label = { Text("مسمى ٢") }, singleLine = true, colors = fc, modifier = Modifier.weight(1f))
                                OutlinedTextField(m3Label, { m3Label = it }, label = { Text("مسمى ٣") }, singleLine = true, colors = fc, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                items(filtered, key = { it.id }) { g ->
                    val st = studentMap[g.studentId]
                    val sum = g.m1Score + g.m2Score + g.m3Score + g.finalScore
                    val maxSum = g.m1Max + g.m2Max + g.m3Max + g.finalMax
                    val pct = if (maxSum > 0) (sum / maxSum) * 100.0 else 0.0
                    GlassCard(onClick = { editingGrade = g }) {
                        Column(Modifier.padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(st?.fullName ?: "طالب غير معروف", color = IvoryText, fontWeight = FontWeight.Bold)
                                    Text("الصف ${st?.grade ?: ""} • رقم الجلوس: ${RaqimFormatters.formatDigits(st?.seatNumber ?: "-", useArabic)}", color = SlateText, style = MaterialTheme.typography.labelSmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(RaqimFormatters.formatDecimal(sum, useArabic), color = AntiqueGold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(RaqimFormatters.gradeAppreciation(pct), color = EmeraldTeal, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("$m1Label: ${RaqimFormatters.formatDecimal(g.m1Score, useArabic)}/${RaqimFormatters.formatDecimal(g.m1Max, useArabic)}", color = SlateText, style = MaterialTheme.typography.bodySmall)
                                Text("$m2Label: ${RaqimFormatters.formatDecimal(g.m2Score, useArabic)}/${RaqimFormatters.formatDecimal(g.m2Max, useArabic)}", color = SlateText, style = MaterialTheme.typography.bodySmall)
                                Text("$m3Label: ${RaqimFormatters.formatDecimal(g.m3Score, useArabic)}/${RaqimFormatters.formatDecimal(g.m3Max, useArabic)}", color = SlateText, style = MaterialTheme.typography.bodySmall)
                            }
                            Text("الاختبار النهائي: ${RaqimFormatters.formatDecimal(g.finalScore, useArabic)}/${RaqimFormatters.formatDecimal(g.finalMax, useArabic)}  •  اضغط للتعديل", color = SoftGold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    editingGrade?.let { g ->
        var s1 by remember { mutableStateOf(g.m1Score.toString()) }
        var s2 by remember { mutableStateOf(g.m2Score.toString()) }
        var s3 by remember { mutableStateOf(g.m3Score.toString()) }
        var sf by remember { mutableStateOf(g.finalScore.toString()) }
        var max1 by remember { mutableStateOf(g.m1Max.toString()) }
        val fc = fieldColors()
        AlertDialog(
            onDismissRequest = { editingGrade = null },
            containerColor = MidnightElevated,
            title = { Text(studentMap[g.studentId]?.fullName ?: "تعديل الدرجات", color = SoftGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(s1, { s1 = it }, label = { Text("$m1Label (من $max1)") }, colors = fc, singleLine = true)
                    OutlinedTextField(s2, { s2 = it }, label = { Text("$m2Label") }, colors = fc, singleLine = true)
                    OutlinedTextField(s3, { s3 = it }, label = { Text("$m3Label") }, colors = fc, singleLine = true)
                    OutlinedTextField(sf, { sf = it }, label = { Text("الاختبار النهائي (من ${g.finalMax.toInt()})") }, colors = fc, singleLine = true)
                    OutlinedTextField(max1, { max1 = it }, label = { Text("الدرجة العظمى للمحصلات") }, colors = fc, singleLine = true)
                }
            },
            confirmButton = {
                GoldActionButton("حفظ", onClick = {
                    val mVal = max1.toDoubleOrNull() ?: 20.0
                    onSaveGrade(
                        g.copy(
                            m1Name = m1Label, m2Name = m2Label, m3Name = m3Label,
                            m1Max = mVal, m2Max = mVal, m3Max = mVal,
                            m1Score = (s1.toDoubleOrNull() ?: 0.0).coerceIn(0.0, mVal),
                            m2Score = (s2.toDoubleOrNull() ?: 0.0).coerceIn(0.0, mVal),
                            m3Score = (s3.toDoubleOrNull() ?: 0.0).coerceIn(0.0, mVal),
                            finalScore = (sf.toDoubleOrNull() ?: 0.0).coerceIn(0.0, g.finalMax)
                        )
                    )
                    editingGrade = null
                })
            },
            dismissButton = { TextButton({ editingGrade = null }) { Text("إلغاء", color = SlateText) } }
        )
    }
}

// Tool #7: Year Work Continuous Assessment
@Composable
fun YearWorkScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    students: List<StudentEntity>,
    records: List<YearWorkEntity>,
    onBack: () -> Unit,
    onSyncStudents: (String) -> Unit,
    onSave: (YearWorkEntity) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val useArabic = prefs.useArabicNumerals
    val studentMap = remember(students) { students.associateBy { it.id } }
    var editing by remember { mutableStateOf<YearWorkEntity?>(null) }

    fun buildPdf() = RaqimPdfRequest(
        fileName = "year_work_register",
        title = "دفتر أعمال السنة والتقييم المستمر",
        school = school,
        prefs = prefs,
        sections = listOf(
            PdfSection(
                heading = "تفصيل أعمال السنة والدمج مع الاختبارات",
                tableHeaders = listOf("الطالب", "مشاركة", "واجبات", "سلوك", "اختبارات قصيرة", "المجموع"),
                tableRows = records.map {
                    val tot = it.participation + it.homework + it.behavior + it.quizzes
                    listOf(
                        studentMap[it.studentId]?.fullName ?: "",
                        RaqimFormatters.formatDecimal(it.participation, useArabic),
                        RaqimFormatters.formatDecimal(it.homework, useArabic),
                        RaqimFormatters.formatDecimal(it.behavior, useArabic),
                        RaqimFormatters.formatDecimal(it.quizzes, useArabic),
                        RaqimFormatters.formatDecimal(tot, useArabic)
                    )
                }
            )
        )
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "دفتر أعمال السنة",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    GoldActionButton(
                        text = "مزامنة جميع الطلاب مع دفتر أعمال السنة",
                        onClick = { onSyncStudents("الرياضيات") },
                        modifier = Modifier.fillMaxWidth(),
                        icon = { Icon(Icons.Rounded.Sync, null) }
                    )
                }
                items(records, key = { it.id }) { r ->
                    val tot = r.participation + r.homework + r.behavior + r.quizzes
                    GlassCard(onClick = { editing = r }) {
                        Column(Modifier.padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(studentMap[r.studentId]?.fullName ?: "طالب", color = IvoryText, fontWeight = FontWeight.Bold)
                                Text(
                                    RaqimFormatters.formatDigits("الأعمال: ${RaqimFormatters.formatDecimal(tot, useArabic)} | مع الاختبار: ${RaqimFormatters.formatDecimal(tot + r.examIntegration, useArabic)}", useArabic),
                                    color = AntiqueGold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                RaqimFormatters.formatDigits("مشاركة: ${r.participation} • واجبات: ${r.homework} • سلوك: ${r.behavior} • قصيرة: ${r.quizzes}", useArabic),
                                color = SlateText, style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }

    editing?.let { r ->
        var p by remember { mutableStateOf(r.participation.toString()) }
        var h by remember { mutableStateOf(r.homework.toString()) }
        var b by remember { mutableStateOf(r.behavior.toString()) }
        var q by remember { mutableStateOf(r.quizzes.toString()) }
        var ex by remember { mutableStateOf(r.examIntegration.toString()) }
        val fc = fieldColors()
        AlertDialog(
            onDismissRequest = { editing = null },
            containerColor = MidnightElevated,
            title = { Text(studentMap[r.studentId]?.fullName ?: "تعديل أعمال السنة", color = SoftGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(p, { p = it }, label = { Text("المشاركة (١٠)") }, colors = fc, singleLine = true)
                    OutlinedTextField(h, { h = it }, label = { Text("الواجبات (١٠)") }, colors = fc, singleLine = true)
                    OutlinedTextField(b, { b = it }, label = { Text("السلوك والانضباط (١٠)") }, colors = fc, singleLine = true)
                    OutlinedTextField(q, { q = it }, label = { Text("الاختبارات القصيرة (١٠)") }, colors = fc, singleLine = true)
                    OutlinedTextField(ex, { ex = it }, label = { Text("درجة الاختبار المدمج") }, colors = fc, singleLine = true)
                }
            },
            confirmButton = {
                GoldActionButton("حفظ", onClick = {
                    onSave(r.copy(
                        participation = p.toDoubleOrNull() ?: 0.0,
                        homework = h.toDoubleOrNull() ?: 0.0,
                        behavior = b.toDoubleOrNull() ?: 0.0,
                        quizzes = q.toDoubleOrNull() ?: 0.0,
                        examIntegration = ex.toDoubleOrNull() ?: 0.0
                    ))
                    editing = null
                })
            },
            dismissButton = { TextButton({ editing = null }) { Text("إلغاء", color = SlateText) } }
        )
    }
}

// Tool #8: Attendance & Discipline Register
@Composable
fun AttendanceScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    students: List<StudentEntity>,
    records: List<AttendanceEntity>,
    onBack: () -> Unit,
    onMark: (Long, String, String) -> Unit,
    onMarkAllPresent: (String) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val useArabic = prefs.useArabicNumerals
    var dateIso by remember { mutableStateOf("2026-12-31") }
    val todayMap = remember(records, dateIso) {
        records.filter { it.dateIso == dateIso }.associateBy { it.studentId }
    }
    val presentCount = students.count { (todayMap[it.id]?.status ?: "present") == "present" }
    val absentCount = students.count { todayMap[it.id]?.status == "absent" }
    val excusedCount = students.count { todayMap[it.id]?.status == "excused" }
    val rate = if (students.isEmpty()) 100 else ((presentCount * 100) / students.size)

    fun buildPdf() = RaqimPdfRequest(
        fileName = "attendance_$dateIso",
        title = "سجل حضور وغياب الطلاب — $dateIso",
        subtitle = "نسبة الانضباط: $rate%",
        school = school,
        prefs = prefs,
        sections = listOf(
            PdfSection(
                heading = "كشف الحضور اليومي",
                tableHeaders = listOf("م", "اسم الطالب", "الصف", "الحالة"),
                tableRows = students.mapIndexed { i, st ->
                    val statusAr = when (todayMap[st.id]?.status ?: "present") {
                        "absent" -> "غائب"
                        "excused" -> "مستأذن"
                        "late" -> "متأخر"
                        else -> "حاضر"
                    }
                    listOf("${i + 1}", st.fullName, "${st.grade}/${st.section}", statusAr)
                }
            )
        )
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "سجلات حضور وغياب الطلاب",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricPill("حاضر", RaqimFormatters.formatNumber(presentCount, useArabic), EmeraldTeal, Modifier.weight(1f))
                        MetricPill("غائب", RaqimFormatters.formatNumber(absentCount, useArabic), RoseAlert, Modifier.weight(1f))
                        MetricPill("مستأذن", RaqimFormatters.formatNumber(excusedCount, useArabic), AmberWarn, Modifier.weight(1f))
                        MetricPill("الانضباط", RaqimFormatters.formatDigits("$rate%", useArabic), AntiqueGold, Modifier.weight(1f))
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(dateIso, { dateIso = it }, label = { Text("التاريخ") }, singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                        GoldActionButton("تحضير الكل", onClick = { onMarkAllPresent(dateIso) })
                    }
                }
                items(students, key = { it.id }) { st ->
                    val status = todayMap[st.id]?.status ?: "present"
                    GlassCard {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(st.fullName, color = IvoryText, fontWeight = FontWeight.Bold)
                                Text("${st.grade} - ${st.section}", color = SlateText, style = MaterialTheme.typography.labelSmall)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    "present" to "حاضر",
                                    "absent" to "غائب",
                                    "excused" to "مستأذن",
                                    "late" to "متأخر"
                                ).forEach { (key, label) ->
                                    val selected = status == key
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onMark(st.id, dateIso, key) },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = when (key) {
                                                "absent" -> RoseAlert
                                                "excused" -> AmberWarn
                                                "late" -> SapphireBlue
                                                else -> EmeraldTeal
                                            },
                                            selectedLabelColor = MidnightDeep
                                        )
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

// Tool #9: Students Database (Single Source of Truth)
@Composable
fun StudentsDatabaseScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    students: List<StudentEntity>,
    onBack: () -> Unit,
    onSaveStudent: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onAutoSeatNumbers: () -> Unit,
    onExportCsv: () -> Unit,
    onImportCsv: () -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val useArabic = prefs.useArabicNumerals
    var search by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<StudentEntity?>(null) }
    val filtered = remember(students, search) {
        if (search.isBlank()) students else students.filter {
            it.fullName.contains(search, true) || it.grade.contains(search, true) || it.seatNumber.contains(search, true)
        }
    }

    fun buildPdf() = RaqimPdfRequest(
        fileName = "students_database",
        title = "كشف قاعدة بيانات الطلاب",
        subtitle = "العدد الكلي: ${students.size}",
        school = school,
        prefs = prefs,
        sections = listOf(
            PdfSection(
                heading = "بيانات الطلاب وأرقام الجلوس",
                tableHeaders = listOf("م", "الاسم الكامل", "الصف", "الشعبة", "رقم الجلوس", "هاتف ولي الأمر"),
                tableRows = students.mapIndexed { i, s ->
                    listOf("${i + 1}", s.fullName, s.grade, s.section, s.seatNumber, s.guardianPhone)
                }
            )
        )
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "قاعدة بيانات الطلاب",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedTextField(search, { search = it }, label = { Text("بحث بالاسم أو الصف أو رقم الجلوس") }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = fieldColors())
                }
                item {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GoldActionButton(
                            text = "إضافة طالب",
                            onClick = { editing = StudentEntity(schoolId = school.id, fullName = "", grade = "التاسع", section = "أ") },
                            icon = { Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp)) }
                        )
                        AssistChip(
                            onClick = onAutoSeatNumbers,
                            label = { Text("ترقيم الجلوس تلقائياً") },
                            leadingIcon = { Icon(Icons.Rounded.AutoFixHigh, null, modifier = Modifier.size(16.dp), tint = AntiqueGold) }
                        )
                        AssistChip(
                            onClick = onImportCsv,
                            label = { Text("استيراد CSV") },
                            leadingIcon = { Icon(Icons.Rounded.Upload, null, modifier = Modifier.size(16.dp), tint = EmeraldTeal) }
                        )
                        AssistChip(
                            onClick = onExportCsv,
                            label = { Text("تصدير CSV") },
                            leadingIcon = { Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp), tint = SapphireBlue) }
                        )
                    }
                }
                items(filtered, key = { it.id }) { s ->
                    GlassCard {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(s.fullName, color = IvoryText, fontWeight = FontWeight.Bold)
                                Text(
                                    RaqimFormatters.formatDigits("الصف ${s.grade} / ${s.section} • الجلوس: ${s.seatNumber.ifBlank { "-" }}", useArabic),
                                    color = SoftGold, style = MaterialTheme.typography.bodySmall
                                )
                                if (s.guardianPhone.isNotBlank()) {
                                    Text("ولي الأمر: ${RaqimFormatters.formatDigits(s.guardianPhone, useArabic)}", color = SlateText, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            IconButton(onClick = { editing = s }) {
                                Icon(Icons.Rounded.Edit, "تعديل", tint = IvoryText)
                            }
                            IconButton(onClick = { onDeleteStudent(s) }) {
                                Icon(Icons.Rounded.Delete, "حذف", tint = RoseAlert)
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { st ->
        var name by remember { mutableStateOf(st.fullName) }
        var grade by remember { mutableStateOf(st.grade) }
        var section by remember { mutableStateOf(st.section) }
        var seat by remember { mutableStateOf(st.seatNumber) }
        var phone by remember { mutableStateOf(st.guardianPhone) }
        var notes by remember { mutableStateOf(st.notes) }
        val fc = fieldColors()
        AlertDialog(
            onDismissRequest = { editing = null },
            containerColor = MidnightElevated,
            title = { Text(if (st.id == 0L) "إضافة طالب جديد" else "تعديل بيانات الطالب", color = SoftGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("الاسم الرباعي") }, colors = fc, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(grade, { grade = it }, label = { Text("الصف") }, colors = fc, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(section, { section = it }, label = { Text("الشعبة") }, colors = fc, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(seat, { seat = it }, label = { Text("رقم الجلوس") }, colors = fc, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(phone, { phone = it }, label = { Text("هاتف ولي الأمر") }, colors = fc, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(notes, { notes = it }, label = { Text("ملاحظات") }, colors = fc, singleLine = true)
                }
            },
            confirmButton = {
                GoldActionButton("حفظ", onClick = {
                    if (name.isNotBlank()) {
                        onSaveStudent(st.copy(fullName = name.trim(), grade = grade.trim(), section = section.trim(), seatNumber = seat.trim(), guardianPhone = phone.trim(), notes = notes.trim()))
                        editing = null
                    }
                })
            },
            dismissButton = { TextButton({ editing = null }) { Text("إلغاء", color = SlateText) } }
        )
    }
}

// Tool #10: Results Sheet Generator (with Rank & Average)
@Composable
fun ResultsSheetScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    students: List<StudentEntity>,
    grades: List<MonthlyGradeEntity>,
    onBack: () -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val useArabic = prefs.useArabicNumerals
    val ranked = remember(students, grades) {
        students.map { st ->
            val stGrades = grades.filter { it.studentId == st.id }
            val total = stGrades.sumOf { it.m1Score + it.m2Score + it.m3Score + it.finalScore }
            val max = stGrades.sumOf { it.m1Max + it.m2Max + it.m3Max + it.finalMax }.takeIf { it > 0 } ?: 100.0
            val pct = (total / max) * 100.0
            Triple(st, total, pct)
        }.sortedByDescending { it.third }
    }

    val passCount = ranked.count { it.third >= 50.0 }
    val avgPct = if (ranked.isEmpty()) 0.0 else ranked.map { it.third }.average()

    fun buildPdf() = RaqimPdfRequest(
        fileName = "official_results_sheet",
        title = "كشف النتائج والترتيب العام للطلاب",
        subtitle = "نسبة النجاح: ${if (ranked.isEmpty()) 0 else (passCount * 100 / ranked.size)}%",
        school = school,
        prefs = prefs,
        sections = listOf(
            PdfSection(
                heading = "الكشف المعتمد للكنترول",
                tableHeaders = listOf("الترتيب", "الاسم الكامل", "رقم الجلوس", "المجموع", "المعدل", "التقدير"),
                tableRows = ranked.mapIndexed { idx, (st, total, pct) ->
                    listOf(
                        "${idx + 1}",
                        st.fullName,
                        st.seatNumber.ifBlank { "-" },
                        RaqimFormatters.formatDecimal(total, useArabic),
                        "${RaqimFormatters.formatDecimal(pct, useArabic)}%",
                        RaqimFormatters.gradeAppreciation(pct)
                    )
                }
            )
        )
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "مولد كشوفات وسجلات النتائج",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricPill("المتوسط العام", "${RaqimFormatters.formatDecimal(avgPct, useArabic)}%", AntiqueGold, Modifier.weight(1f))
                        MetricPill("الناجحون", RaqimFormatters.formatNumber(passCount, useArabic), EmeraldTeal, Modifier.weight(1f))
                        MetricPill("العدد", RaqimFormatters.formatNumber(ranked.size, useArabic), SapphireBlue, Modifier.weight(1f))
                    }
                }
                items(ranked, key = { it.first.id }) { (st, total, pct) ->
                    val rank = ranked.indexOfFirst { it.first.id == st.id } + 1
                    GlassCard(accentBorder = if (rank <= 3) AntiqueGold else null) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (rank <= 3) AntiqueGold else MidnightElevated,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    RaqimFormatters.formatDigits("#$rank", useArabic),
                                    color = if (rank <= 3) MidnightDeep else IvoryText,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(st.fullName, color = IvoryText, fontWeight = FontWeight.Bold)
                                Text("${st.grade} - ${st.section} • الجلوس: ${RaqimFormatters.formatDigits(st.seatNumber.ifBlank { "-" }, useArabic)}", color = SlateText, style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${RaqimFormatters.formatDecimal(pct, useArabic)}%", color = EmeraldTeal, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("${RaqimFormatters.formatDecimal(total, useArabic)} • ${RaqimFormatters.gradeAppreciation(pct)}", color = SoftGold, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
