package com.example.ui.screens.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AccountingEntity
import com.example.data.AppPreferences
import com.example.data.DocumentEntity
import com.example.data.SchoolEntity
import com.example.data.StudentEntity
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldActionButton
import com.example.ui.components.MetricPill
import com.example.ui.components.PaperPreviewHeader
import com.example.ui.components.ToolTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.PaperGold
import com.example.ui.theme.PaperHeaderEmerald
import com.example.ui.theme.PaperInk
import com.example.ui.theme.PaperInkMuted
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftGold
import com.example.util.PdfSection
import com.example.util.RaqimFormatters
import com.example.util.RaqimPdfRequest

@Composable
private fun docFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AntiqueGold,
    unfocusedBorderColor = GlassBorderSubtle,
    focusedTextColor = IvoryText,
    unfocusedTextColor = IvoryText,
    focusedLabelColor = SoftGold,
    unfocusedLabelColor = SlateText
)

// Tool #11: School ID Cards & Seat Number Cards
@Composable
fun IdCardsScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    students: List<StudentEntity>,
    onBack: () -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val useArabic = prefs.useArabicNumerals
    var cardMode by remember { mutableStateOf("seat") } // "id" or "seat"
    val accent = RaqimFormatters.parseColorSafe(prefs.paperTintHex)

    fun buildPdf() = RaqimPdfRequest(
        fileName = if (cardMode == "seat") "seat_cards" else "student_id_cards",
        title = if (cardMode == "seat") "بطاقات أرقام الجلوس للطلاب" else "البطاقات التعريفية للطلاب",
        school = school,
        prefs = prefs,
        sections = listOf(
            PdfSection(
                heading = "بيانات البطاقات الجاهزة للقص والطباعة",
                tableHeaders = listOf("م", "اسم الطالب", "الصف / الشعبة", "رقم الجلوس", "ملاحظة"),
                tableRows = students.mapIndexed { i, s ->
                    listOf("${i + 1}", s.fullName, "${s.grade}/${s.section}", s.seatNumber.ifBlank { "-" }, if (cardMode == "seat") "بطاقة جلوس" else "بطاقة طالب")
                }
            )
        )
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "محرر البطاقات المدرسية",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = cardMode == "seat", onClick = { cardMode = "seat" }, label = { Text("بطاقات أرقام الجلوس") })
                        FilterChip(selected = cardMode == "id", onClick = { cardMode = "id" }, label = { Text("البطاقات التعريفية") })
                    }
                }
                items(students, key = { it.id }) { st ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PaperWhite,
                        border = BorderStroke(1.8.dp, accent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(
                                Modifier.fillMaxWidth().background(accent, RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(school.name, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(if (cardMode == "seat") "بطاقة رقم جلوس" else "بطاقة تعريفية", color = Color(0xFFFDE68A), style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(52.dp).clip(CircleShape).background(accent.copy(alpha = 0.12f)).border(1.dp, accent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.School, null, tint = accent, modifier = Modifier.size(28.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(st.fullName, color = PaperInk, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("الصف: ${st.grade}  •  الشعبة: ${st.section}", color = PaperInkMuted, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        RaqimFormatters.formatDigits(
                                            if (cardMode == "seat") "رقم الجلوس: ${st.seatNumber.ifBlank { "—" }}" else "العام الدراسي: ${school.academicYear}",
                                            useArabic
                                        ),
                                        color = accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = PaperInk, modifier = Modifier.size(44.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// Tool #12: Certificates Editor with Ornate Generated Gold/Emerald Frame
@Composable
fun CertificatesScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    students: List<StudentEntity>,
    docs: List<DocumentEntity>,
    onBack: () -> Unit,
    onSave: (DocumentEntity) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val active = docs.firstOrNull()
    var template by remember { mutableStateOf(active?.templateStyle ?: "excellence") }
    var title by remember { mutableStateOf(active?.title ?: "شهادة شكر وتقدير وتفوق") }
    var studentName by remember { mutableStateOf(active?.recipientOrStudent ?: students.firstOrNull()?.fullName.orEmpty()) }
    var body by remember { mutableStateOf(active?.bodyText ?: "تسر إدارة ${school.name} أن تمنح هذه الشهادة تقديراً للتميز العلمي والانضباط الأخلاقي.") }

    val templates = listOf("excellence" to "تفوق علمي", "success" to "شهادة نجاح", "honor" to "شكر وتكريم")

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_cert_frame_1798755467448)
    } else null

    fun buildPdf() = RaqimPdfRequest(
        fileName = "certificate_${studentName.take(15)}",
        title = title,
        subtitle = "تُمنح للطالب / الطالبة: $studentName",
        school = school,
        prefs = prefs,
        isCertificate = true,
        sections = listOf(PdfSection(title, "$body\n\nالاسم: $studentName"))
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "محرر الشهادات التقديرية",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    // Live Certificate Frame Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, AntiqueGold, RoundedCornerShape(14.dp))
                    ) {
                        AsyncImage(
                            model = R.drawable.img_cert_frame_1798755467448,
                            contentDescription = "إطار الشهادة الذهبي",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(school.name, color = PaperGold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(title, fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, color = PaperHeaderEmerald, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(6.dp))
                            Text(studentName.ifBlank { "اسم الطالب" }, fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, color = PaperInk, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(6.dp))
                            Text(body, color = PaperInkMuted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, maxLines = 3)
                        }
                    }
                }
                item {
                    val fc = docFieldColors()
                    GlassCard(strong = true) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                templates.forEach { (k, label) ->
                                    FilterChip(
                                        selected = template == k,
                                        onClick = {
                                            template = k
                                            title = when (k) {
                                                "success" -> "شهادة نجاح واجتياز"
                                                "honor" -> "شهادة شكر وتكريم"
                                                else -> "شهادة شكر وتقدير وتفوق"
                                            }
                                        },
                                        label = { Text(label) }
                                    )
                                }
                            }
                            Text("اختيار سريع من قاعدة الطلاب:", color = SoftGold, style = MaterialTheme.typography.labelSmall)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                students.take(8).forEach { st ->
                                    FilterChip(
                                        selected = studentName == st.fullName,
                                        onClick = { studentName = st.fullName },
                                        label = { Text(st.fullName.split(" ").take(2).joinToString(" ")) }
                                    )
                                }
                            }
                            OutlinedTextField(title, { title = it }, label = { Text("عنوان الشهادة") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            OutlinedTextField(studentName, { studentName = it }, label = { Text("اسم المكرّم / الطالب") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            OutlinedTextField(body, { body = it }, label = { Text("نص الشهادة") }, minLines = 3, modifier = Modifier.fillMaxWidth(), colors = fc)
                            GoldActionButton(
                                text = "حفظ الشهادة",
                                onClick = {
                                    onSave(
                                        (active ?: DocumentEntity(schoolId = school.id, docType = "certificate", title = title))
                                            .copy(title = title, recipientOrStudent = studentName, bodyText = body, templateStyle = template)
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

// Tool #13 & #14: Books/Research Editor AND Official Memos Editor
@Composable
fun DocumentEditorScreen(
    docType: String, // "book" or "memo"
    school: SchoolEntity,
    prefs: AppPreferences,
    docs: List<DocumentEntity>,
    onBack: () -> Unit,
    onSave: (DocumentEntity) -> Unit,
    onDelete: (DocumentEntity) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val isMemo = docType == "memo"
    var selectedId by remember(docs.size) { mutableStateOf(docs.firstOrNull()?.id ?: 0L) }
    val active = docs.firstOrNull { it.id == selectedId } ?: docs.firstOrNull()

    var title by remember(active?.id) { mutableStateOf(active?.title ?: if (isMemo) "مذكرة رسمية جديدة" else "ملزمة تعليمية جديدة") }
    var recipient by remember(active?.id) { mutableStateOf(active?.recipientOrStudent ?: if (isMemo) "إلى من يهمه الأمر" else "إعداد المعلم") }
    var refNum by remember(active?.id) { mutableStateOf(active?.refNumber ?: "٢٠٢٦/٠١") }
    var body by remember(active?.id) { mutableStateOf(active?.bodyText ?: "") }
    val accent = RaqimFormatters.parseColorSafe(prefs.paperTintHex)

    fun buildPdf() = RaqimPdfRequest(
        fileName = if (isMemo) "official_memo_$refNum" else "booklet_${title.take(16)}",
        title = title,
        subtitle = if (isMemo) "المرجع: $refNum • $recipient" else recipient,
        school = school,
        prefs = prefs,
        sections = listOf(PdfSection(if (isMemo) "نص المخاطبة الرسمية" else "المحتوى والفصول", body))
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = if (isMemo) "المذكرات والوثائق الرسمية" else "محرر الكتب والبحوث والملازم",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        docs.forEach { d ->
                            FilterChip(selected = d.id == active?.id, onClick = { selectedId = d.id }, label = { Text(d.title.take(18)) })
                        }
                        FilterChip(
                            selected = selectedId == 0L,
                            onClick = { selectedId = 0L; title = ""; body = "" },
                            label = { Text("+ جديد") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AntiqueGold, selectedLabelColor = MidnightDeep)
                        )
                    }
                }
                item { PaperPreviewHeader(school, title.ifBlank { "معاينة الوثيقة" }, recipient, accent) }
                item {
                    val fc = docFieldColors()
                    GlassCard(strong = true) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(title, { title = it }, label = { Text(if (isMemo) "موضوع المذكرة" else "عنوان الكتاب / الملزمة") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(recipient, { recipient = it }, label = { Text(if (isMemo) "الجهة المرسل إليها" else "المؤلف / القسم") }, modifier = Modifier.weight(1f), colors = fc)
                                if (isMemo) {
                                    OutlinedTextField(refNum, { refNum = it }, label = { Text("الرقم المرجعي") }, modifier = Modifier.width(120.dp), colors = fc)
                                }
                            }
                            OutlinedTextField(body, { body = it }, label = { Text(if (isMemo) "نص الوثيقة الرسمية" else "الفصول والمحتوى") }, minLines = 7, modifier = Modifier.fillMaxWidth(), colors = fc)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoldActionButton(
                                    text = "حفظ الوثيقة",
                                    onClick = {
                                        onSave(
                                            (active?.takeIf { selectedId != 0L } ?: DocumentEntity(schoolId = school.id, docType = docType, title = title))
                                                .copy(title = title.ifBlank { "وثيقة" }, recipientOrStudent = recipient, refNumber = refNum, bodyText = body)
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    icon = { Icon(Icons.Rounded.Save, null) }
                                )
                                if (active != null && selectedId != 0L) {
                                    IconButton(onClick = { onDelete(active); selectedId = 0L }) {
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
}

// Tool #15: Simplified School Accounting System
@Composable
fun AccountingScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    entries: List<AccountingEntity>,
    onBack: () -> Unit,
    onSave: (AccountingEntity) -> Unit,
    onDelete: (AccountingEntity) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val useArabic = prefs.useArabicNumerals
    val totalIncome = entries.filter { it.entryType == "income" }.sumOf { it.amount }
    val totalExpense = entries.filter { it.entryType == "expense" }.sumOf { it.amount }
    val netBalance = totalIncome - totalExpense

    var entryType by remember { mutableStateOf("income") }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("رسوم دراسية") }
    var amount by remember { mutableStateOf("") }
    var studentName by remember { mutableStateOf("") }

    fun buildPdf() = RaqimPdfRequest(
        fileName = "school_accounting_report",
        title = "التقرير المالي المدرسي المبسط",
        subtitle = "صافي الرصيد: ${RaqimFormatters.formatMoney(netBalance, useArabic)}",
        school = school,
        prefs = prefs,
        sections = listOf(
            PdfSection(
                heading = "ملخص الإيرادات والمصروفات",
                tableHeaders = listOf("التاريخ", "النوع", "البيان", "التصنيف", "المبلغ"),
                tableRows = entries.map {
                    listOf(
                        it.dateIso,
                        if (it.entryType == "income") "إيراد" else "مصروف",
                        it.title,
                        it.category,
                        RaqimFormatters.formatMoney(it.amount, useArabic)
                    )
                }
            )
        )
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = "النظام المحاسبي المدرسي المبسط",
                schoolName = school.name,
                onBack = onBack,
                onPrint = { onPdfAction(buildPdf(), true, false) },
                onExportPdf = { onPdfAction(buildPdf(), false, false) },
                onShareWhatsApp = { onPdfAction(buildPdf(), false, true) }
            )
            LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricPill("الإيرادات", RaqimFormatters.formatMoney(totalIncome, useArabic), EmeraldTeal, Modifier.weight(1f))
                        MetricPill("المصروفات", RaqimFormatters.formatMoney(totalExpense, useArabic), RoseAlert, Modifier.weight(1f))
                        MetricPill("الصافي", RaqimFormatters.formatMoney(netBalance, useArabic), AntiqueGold, Modifier.weight(1f))
                    }
                }
                item {
                    val fc = docFieldColors()
                    GlassCard(strong = true, accentBorder = EmeraldTeal) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = entryType == "income", onClick = { entryType = "income"; category = "رسوم دراسية" }, label = { Text("إيراد / رسوم") })
                                FilterChip(selected = entryType == "expense", onClick = { entryType = "expense"; category = "قرطاسية وطباعة" }, label = { Text("مصروف") })
                            }
                            OutlinedTextField(title, { title = it }, label = { Text("البيان / الوصف") }, modifier = Modifier.fillMaxWidth(), colors = fc, singleLine = true)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(amount, { amount = it }, label = { Text("المبلغ (ر.ي)") }, modifier = Modifier.weight(1f), colors = fc, singleLine = true)
                                OutlinedTextField(category, { category = it }, label = { Text("التصنيف") }, modifier = Modifier.weight(1f), colors = fc, singleLine = true)
                            }
                            OutlinedTextField(studentName, { studentName = it }, label = { Text("اسم الطالب (اختياري)") }, modifier = Modifier.fillMaxWidth(), colors = fc, singleLine = true)
                            GoldActionButton(
                                text = "تسجيل القيد المالي",
                                onClick = {
                                    val amt = amount.toDoubleOrNull() ?: 0.0
                                    if (title.isNotBlank() && amt > 0.0) {
                                        onSave(AccountingEntity(schoolId = school.id, entryType = entryType, category = category, title = title.trim(), amount = amt, studentName = studentName.trim()))
                                        title = ""; amount = ""; studentName = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                icon = { Icon(Icons.Rounded.Add, null) }
                            )
                        }
                    }
                }
                items(entries, key = { it.id }) { e ->
                    val isIncome = e.entryType == "income"
                    GlassCard(accentBorder = if (isIncome) EmeraldTeal else RoseAlert) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(e.title, color = IvoryText, fontWeight = FontWeight.Bold)
                                Text("${e.category} • ${e.dateIso}", color = SlateText, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                (if (isIncome) "+ " else "- ") + RaqimFormatters.formatMoney(e.amount, useArabic),
                                color = if (isIncome) EmeraldTeal else RoseAlert,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { onDelete(e) }) {
                                Icon(Icons.Rounded.Delete, "حذف", tint = RoseAlert, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
