package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.SchoolEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldActionButton
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TableTintPresets
import com.example.util.RaqimFormatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolsBottomSheet(
    schools: List<SchoolEntity>,
    activeSchoolId: Long,
    onDismiss: () -> Unit,
    onSelectSchool: (Long) -> Unit,
    onSaveSchool: (SchoolEntity) -> Unit,
    onDeleteSchool: (SchoolEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingSchool by remember { mutableStateOf<SchoolEntity?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = IvoryText
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = AntiqueGold)
                    Spacer(Modifier.width(8.dp))
                    Text("مدارس أخرى (تبديل وعزل البيانات)", style = MaterialTheme.typography.titleMedium, color = SoftGold)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = SlateText)
                }
            }
            Text(
                "كل مدرسة تحتفظ بملفها المستقل بالكامل (الطلاب، الامتحانات، الدرجات، الترويسات، والتواقيع).",
                style = MaterialTheme.typography.bodySmall,
                color = SlateText
            )
            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(260.dp)
            ) {
                items(schools, key = { it.id }) { s ->
                    val isActive = s.id == activeSchoolId
                    GlassCard(
                        onClick = {
                            onSelectSchool(s.id)
                            onDismiss()
                        },
                        accentBorder = if (isActive) AntiqueGold else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isActive) Icons.Rounded.CheckCircle else Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                tint = if (isActive) EmeraldTeal else AntiqueGold
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.name, style = MaterialTheme.typography.titleSmall, color = IvoryText, fontWeight = FontWeight.Bold)
                                Text("${s.governorateLine} • ${s.districtLine}", style = MaterialTheme.typography.bodySmall, color = SlateText)
                                Text("المدير: ${s.principalName}", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                            }
                            IconButton(onClick = { editingSchool = s }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "تعديل المدرسة", tint = IvoryText, modifier = Modifier.size(19.dp))
                            }
                            if (schools.size > 1) {
                                IconButton(onClick = { onDeleteSchool(s) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف المدرسة", tint = RoseAlert, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            GoldActionButton(
                text = "إضافة مدرسة جديدة",
                onClick = {
                    editingSchool = SchoolEntity(
                        name = "",
                        governorateLine = "مكتب التربية م/ تعز",
                        districtLine = "مديرية شرعب الرونة",
                        principalName = "",
                        controlOfficerName = ""
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("add_school_button"),
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) }
            )
        }
    }

    editingSchool?.let { draft ->
        SchoolEditDialog(
            initial = draft,
            onDismiss = { editingSchool = null },
            onSave = {
                onSaveSchool(it)
                editingSchool = null
            }
        )
    }
}

@Composable
private fun SchoolEditDialog(
    initial: SchoolEntity,
    onDismiss: () -> Unit,
    onSave: (SchoolEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var gov by remember { mutableStateOf(initial.governorateLine) }
    var district by remember { mutableStateOf(initial.districtLine) }
    var year by remember { mutableStateOf(initial.academicYear) }
    var principal by remember { mutableStateOf(initial.principalName) }
    var control by remember { mutableStateOf(initial.controlOfficerName) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AntiqueGold,
        unfocusedBorderColor = GlassBorderSubtle,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText,
        focusedLabelColor = SoftGold,
        unfocusedLabelColor = SlateText
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightElevated,
        title = {
            Text(if (initial.id == 0L) "إضافة مدرسة جديدة" else "تعديل بيانات المدرسة", color = SoftGold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("اسم المدرسة") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(gov, { gov = it }, label = { Text("مكتب التربية / المحافظة") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(district, { district = it }, label = { Text("المديرية / المنطقة") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(year, { year = it }, label = { Text("العام الدراسي") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(principal, { principal = it }, label = { Text("اسم مدير المدرسة") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(control, { control = it }, label = { Text("مسؤول الكنترول") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            GoldActionButton(
                text = "حفظ",
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            initial.copy(
                                name = name.trim(),
                                governorateLine = gov.trim(),
                                districtLine = district.trim(),
                                academicYear = year.trim(),
                                principalName = principal.trim(),
                                controlOfficerName = control.trim()
                            )
                        )
                    }
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = SlateText) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrintSettingsBottomSheet(
    preferences: AppPreferences,
    onDismiss: () -> Unit,
    onToggleNumerals: () -> Unit,
    onSelectTint: (String) -> Unit,
    onToggleSkipBlank: (Boolean) -> Unit,
    onToggleCompressed: (Boolean) -> Unit,
    onToggleLandscape: (Boolean) -> Unit,
    onToggleWatermark: (Boolean) -> Unit,
    onUpdatePageRange: (String) -> Unit,
    onExportRaqJson: () -> Unit,
    onImportRaqJson: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pageRange by remember(preferences.pageRangeText) { mutableStateOf(preferences.pageRangeText) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = IvoryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("إعدادات الطباعة A4 والنسخ الاحتياطي", style = MaterialTheme.typography.titleMedium, color = SoftGold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = SlateText)
                }
            }

            // Table Tint Presets
            Text("لون التظليل والحدود للجداول والترويسات", style = MaterialTheme.typography.labelLarge, color = IvoryText)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TableTintPresets.forEach { (label, hex) ->
                    val color = RaqimFormatters.parseColorSafe(hex)
                    val selected = preferences.paperTintHex.equals(hex, ignoreCase = true)
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) AntiqueGold else GlassBorderSubtle,
                                    shape = CircleShape
                                )
                                .clickable { onSelectTint(hex) }
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(label.split(" ").first(), style = MaterialTheme.typography.labelSmall, color = SlateText, maxLines = 1)
                    }
                }
            }

            OutlinedTextField(
                value = pageRange,
                onValueChange = {
                    pageRange = it
                    onUpdatePageRange(it)
                },
                label = { Text("نطاق صفحات الطباعة (مثال: الكل أو 1-3)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = GlassBorderSubtle,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText,
                    focusedLabelColor = SoftGold,
                    unfocusedLabelColor = SlateText
                )
            )

            SettingSwitchRow("استخدام الأرقام العربية المشرقية (١٢٣)", preferences.useArabicNumerals) { onToggleNumerals() }
            SettingSwitchRow("تجاوز الصفحات والأقسام الفارغة تلقائياً", preferences.skipBlankPages, onToggleSkipBlank)
            SettingSwitchRow("تصدير PDF مضغوط (سريع لواتساب)", preferences.compressedPdf, onToggleCompressed)
            SettingSwitchRow("إظهار العلامة المائية باسم المدرسة", preferences.showWatermark, onToggleWatermark)
            SettingSwitchRow("اتجاه أفقي للطباعة (A4 Landscape)", preferences.isLandscapePrint, onToggleLandscape)

            HorizontalDivider(color = GlassBorderSubtle)

            Text("النسخ الاحتياطي وتبادل البيانات (.raq.json)", style = MaterialTheme.typography.labelLarge, color = SoftGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldActionButton(
                    text = "تصدير .raq.json",
                    onClick = onExportRaqJson,
                    modifier = Modifier.weight(1f).testTag("export_raq_json_btn"),
                    icon = { Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                OutlinedButton(
                    onClick = onImportRaqJson,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("import_raq_json_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldTeal)
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, tint = EmeraldTeal, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("استيراد حزمة", color = IvoryText, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = IvoryText, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MidnightSurface,
                checkedTrackColor = AntiqueGold,
                uncheckedThumbColor = SlateText,
                uncheckedTrackColor = MidnightElevated
            )
        )
    }
}
