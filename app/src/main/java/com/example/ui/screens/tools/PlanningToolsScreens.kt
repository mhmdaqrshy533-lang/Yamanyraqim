package com.example.ui.screens.tools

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.LessonPlanEntity
import com.example.data.SchoolEntity
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldActionButton
import com.example.ui.components.ToolTopBar
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftGold
import com.example.util.PdfSection
import com.example.util.RaqimFormatters
import com.example.util.RaqimPdfRequest

@Composable
fun LessonPlanScreen(
    planType: String, // "daily" or "term"
    school: SchoolEntity,
    prefs: AppPreferences,
    plans: List<LessonPlanEntity>,
    onBack: () -> Unit,
    onSave: (LessonPlanEntity) -> Unit,
    onDelete: (LessonPlanEntity) -> Unit,
    onPdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit
) {
    val isDaily = planType == "daily"
    val useArabic = prefs.useArabicNumerals
    var subject by remember { mutableStateOf("الرياضيات") }
    var grade by remember { mutableStateOf("التاسع") }
    var title by remember { mutableStateOf("") }
    var periodOrWeek by remember { mutableStateOf(if (isDaily) "الحصة الأولى" else "الأسبوع الخامس") }
    var objectives by remember { mutableStateOf("") }
    var activities by remember { mutableStateOf("") }
    var evaluation by remember { mutableStateOf("") }
    var homework by remember { mutableStateOf("") }

    val completedCount = plans.count { it.isCompleted }
    val progress = if (plans.isEmpty()) 0f else completedCount.toFloat() / plans.size.toFloat()

    val fc = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AntiqueGold,
        unfocusedBorderColor = GlassBorderSubtle,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText,
        focusedLabelColor = SoftGold,
        unfocusedLabelColor = SlateText
    )

    fun buildPdf() = RaqimPdfRequest(
        fileName = if (isDaily) "daily_lesson_plan" else "term_plan",
        title = if (isDaily) "دفتر الخطة اليومية للمعلم" else "دفتر الخطة الفصلية وتوزيع المنهج",
        subtitle = "نسبة الإنجاز: ${(progress * 100).toInt()}%",
        school = school,
        prefs = prefs,
        sections = listOf(
            PdfSection(
                heading = if (isDaily) "تحضير الدروس اليومية" else "توزيع الوحدات على الأسابيع",
                tableHeaders = listOf(if (isDaily) "الحصة" else "الأسبوع", "المادة / الصف", "عنوان الدرس / الوحدة", "التقويم", "الحالة"),
                tableRows = plans.map {
                    listOf(
                        it.periodOrWeek,
                        "${it.subject} (${it.grade})",
                        it.title,
                        it.evaluation.take(20),
                        if (it.isCompleted) "منجز" else "قيد التنفيذ"
                    )
                }
            )
        )
    )

    GlassBackdrop {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            ToolTopBar(
                title = if (isDaily) "دفتر الخطة اليومية" else "دفتر الخطة الفصلية",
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
                        Column(Modifier.padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("نسبة إنجاز الخطة", color = IvoryText, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    RaqimFormatters.formatDigits("$completedCount / ${plans.size} (${(progress * 100).toInt()}%)", useArabic),
                                    color = EmeraldTeal, fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                                color = EmeraldTeal,
                                trackColor = IvoryText.copy(alpha = 0.14f)
                            )
                        }
                    }
                }

                items(plans, key = { it.id }) { p ->
                    GlassCard(accentBorder = if (p.isCompleted) EmeraldTeal else null) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = p.isCompleted,
                                    onCheckedChange = { onSave(p.copy(isCompleted = it)) },
                                    colors = CheckboxDefaults.colors(checkedColor = EmeraldTeal)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(p.title, color = IvoryText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text("${p.periodOrWeek} • ${p.subject} • الصف ${p.grade}", color = SoftGold, style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { onDelete(p) }) {
                                    Icon(Icons.Rounded.Delete, "حذف", tint = RoseAlert)
                                }
                            }
                            if (p.objectives.isNotBlank()) Text("الأهداف: ${p.objectives}", color = SlateText, style = MaterialTheme.typography.bodySmall)
                            if (p.activities.isNotBlank()) Text("الأنشطة: ${p.activities}", color = SlateText, style = MaterialTheme.typography.bodySmall)
                            if (p.evaluation.isNotBlank()) Text("التقويم: ${p.evaluation}", color = EmeraldTeal, style = MaterialTheme.typography.bodySmall)
                            if (p.homeworkOrNotes.isNotBlank()) Text("الواجب: ${p.homeworkOrNotes}", color = AntiqueGold, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    GlassCard(accentBorder = AntiqueGold) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (isDaily) "إضافة تحضير حصة جديد" else "إضافة وحدة / أسبوع دراسي", color = SoftGold, style = MaterialTheme.typography.titleSmall)
                            OutlinedTextField(title, { title = it }, label = { Text(if (isDaily) "عنوان الدرس" else "اسم الوحدة / الموضوع") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(subject, { subject = it }, label = { Text("المادة") }, modifier = Modifier.weight(1f), colors = fc)
                                OutlinedTextField(grade, { grade = it }, label = { Text("الصف") }, modifier = Modifier.weight(1f), colors = fc)
                            }
                            OutlinedTextField(periodOrWeek, { periodOrWeek = it }, label = { Text(if (isDaily) "الحصة / التاريخ" else "الأسبوع / الشهر") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            OutlinedTextField(objectives, { objectives = it }, label = { Text("الأهداف السلوكية") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            OutlinedTextField(activities, { activities = it }, label = { Text("الأنشطة والوسائل") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            OutlinedTextField(evaluation, { evaluation = it }, label = { Text("التقويم") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            if (isDaily) {
                                OutlinedTextField(homework, { homework = it }, label = { Text("الواجب المنزلي") }, modifier = Modifier.fillMaxWidth(), colors = fc)
                            }
                            GoldActionButton(
                                text = "حفظ في الدفتر",
                                onClick = {
                                    if (title.isNotBlank()) {
                                        onSave(
                                            LessonPlanEntity(
                                                schoolId = school.id,
                                                planType = planType,
                                                subject = subject,
                                                grade = grade,
                                                title = title.trim(),
                                                periodOrWeek = periodOrWeek.trim(),
                                                objectives = objectives.trim(),
                                                activities = activities.trim(),
                                                evaluation = evaluation.trim(),
                                                homeworkOrNotes = homework.trim()
                                            )
                                        )
                                        title = ""; objectives = ""; activities = ""; evaluation = ""; homework = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                icon = { Icon(Icons.Rounded.Add, null) }
                            )
                        }
                    }
                }
            }
        }
    }
}
