package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppPreferences
import com.example.data.SchoolEntity
import com.example.data.ToolMetaEntity
import com.example.ui.components.RaqimBookPenLogo
import com.example.ui.components.RaqimNebulaBackdrop
import com.example.ui.components.RaqimToolVectorIcon
import com.example.ui.components.RefCyanGlow
import com.example.ui.components.RefEmerald
import com.example.ui.components.RefGlassBorder
import com.example.ui.components.RefGlassBottom
import com.example.ui.components.RefGlassTop
import com.example.ui.components.RefGold
import com.example.ui.components.RefGoldSoft
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightElevated
import com.example.util.RaqimFormatters
import com.example.util.RaqimTool
import com.example.util.ToolCatalog
import com.example.util.ToolCategory

@Composable
fun HomeScreen(
    school: SchoolEntity?,
    schoolCount: Int,
    studentCount: Int,
    examCount: Int,
    preferences: AppPreferences,
    autosaveLabel: String,
    toolMeta: List<ToolMetaEntity>,
    lowVisionEnabled: Boolean = false,
    onToggleLowVision: () -> Unit = {},
    onOpenTool: (String) -> Unit,
    onOpenOmr: () -> Unit = { onOpenTool("traditional_exam") },
    onToggleFavorite: (String) -> Unit,
    onToggleNumerals: () -> Unit,
    onOpenSchoolsSheet: () -> Unit,
    onOpenSettingsSheet: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ToolCategory.ALL) }
    var showStatusDialog by remember { mutableStateOf(false) }

    val useArabic = preferences.useArabicNumerals
    val metaMap = remember(toolMeta) { toolMeta.associateBy { it.toolId } }
    val scale = if (lowVisionEnabled) 1.13f else 1.0f

    val filteredTools = remember(searchQuery, selectedCategory) {
        ToolCatalog.allTools.filter { tool ->
            val matchCat = selectedCategory == ToolCategory.ALL || tool.category == selectedCategory
            val q = searchQuery.trim()
            val matchSearch = q.isEmpty() ||
                tool.title.contains(q, ignoreCase = true) ||
                tool.shortTitle.contains(q, ignoreCase = true) ||
                tool.subtitle.contains(q, ignoreCase = true) ||
                tool.category.label.contains(q, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    // Categories in exact visual order from the reference screenshot (+ finance accessible by scroll)
    val displayCategories = remember {
        listOf(
            ToolCategory.ALL,
            ToolCategory.EXAMS,
            ToolCategory.GRADES,
            ToolCategory.PLANNING,
            ToolCategory.DOCS,
            ToolCategory.FINANCE
        )
    }

    RaqimNebulaBackdrop(showSparkles = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Scrollable main content matching exact Home reference
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Top Header + Center Glowing Logo + Title + Search + Filter Chips
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 3-Zone Top Header Row (in RTL: Start = Right, End = Left)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // RIGHT SIDE (Start in RTL): «مدارس أخرى» Glass Card
                            Surface(
                                onClick = onOpenSchoolsSheet,
                                shape = RoundedCornerShape(14.dp),
                                color = if (lowVisionEnabled) Color(0xFF142430) else Color(0x701B3345),
                                border = BorderStroke(
                                    1.dp,
                                    if (lowVisionEnabled) RefGold else Color(0x667C9EB5)
                                ),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(top = 4.dp)
                                    .testTag("schools_switcher_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AccountCircle,
                                        contentDescription = "مدارس أخرى",
                                        tint = Color(0xFFD8E6F0),
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column(horizontalAlignment = Alignment.Start) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "مدارس أخرى",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = (11.5f * scale).sp,
                                                color = Color(0xFFF3F8FC),
                                                maxLines = 1
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = null,
                                                tint = Color(0xFFCDE0EC),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = school?.name ?: "مدرسة اليرموك النموذجية",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = (8.8f * scale).sp,
                                            color = Color(0xFFBBCAD6),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.width(84.dp)
                                        )
                                    }
                                }
                            }

                            // CENTER: Glowing Open Book & Fountain Pen Emblem
                            RaqimBookPenLogo(
                                size = 56.dp,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 2.dp)
                            )

                            // LEFT SIDE (End in RTL): Status pill + Bell + Low-Vision toggle
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    // Notification Bell Glass Button
                                    Surface(
                                        onClick = { showStatusDialog = true },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0x661C3040),
                                        border = BorderStroke(1.dp, Color(0x557C98AD)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("notifications_status_button")
                                    ) {
                                        Box(
                                            modifier = Modifier.size(32.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Notifications,
                                                contentDescription = "حالة التطبيق والتنبيهات",
                                                tint = Color(0xFFE6F0F7),
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }

                                    // Offline status green checkmark pill («غير متصل»)
                                    Surface(
                                        onClick = { showStatusDialog = true },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0x7011342D),
                                        border = BorderStroke(1.dp, RefEmerald.copy(alpha = 0.65f)),
                                        modifier = Modifier.testTag("offline_status_pill")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "غير متصل",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.sp,
                                                color = Color(0xFFE8FFF8),
                                                maxLines = 1
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = RefEmerald,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }

                                // «ضعفاء النظر» Accessibility Toggle Pill
                                Surface(
                                    onClick = onToggleLowVision,
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (lowVisionEnabled) RefGold.copy(alpha = 0.28f) else Color(0x661C3040),
                                    border = BorderStroke(
                                        1.dp,
                                        if (lowVisionEnabled) RefGold else Color(0x557C98AD)
                                    ),
                                    modifier = Modifier.testTag("home_low_vision_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "ضعفاء النظر",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp,
                                            color = if (lowVisionEnabled) RefGoldSoft else Color(0xFFDDE8F0),
                                            maxLines = 1
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = if (lowVisionEnabled) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                            contentDescription = "وضع ضعفاء النظر",
                                            tint = if (lowVisionEnabled) RefGoldSoft else Color(0xFFDDE8F0),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Main Centered App Title & Developer Credit
                        Text(
                            text = "محرر الرَّقيم التربوي",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (20f * scale).sp,
                            color = Color(0xFFF8FAFC),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "برمجة وتطوير: المهندس سهيل الهزبري",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = (10.5f * scale).sp,
                            color = RefGold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(12.dp))

                        // Sleek Glass Search Bar matching screenshot
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0x881B2F3E), Color(0x88243A4A))
                                    )
                                )
                                .border(
                                    1.dp,
                                    if (lowVisionEnabled) RefGold else Color(0x667B96A8),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "بحث",
                                    tint = Color(0xFFB5C7D4),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "ابحث عن أداة أو سجل...",
                                            fontFamily = CairoFontFamily,
                                            fontSize = (13f * scale).sp,
                                            color = Color(0xFFAABCCB),
                                            maxLines = 1
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        cursorBrush = SolidColor(RefGold),
                                        textStyle = TextStyle(
                                            fontFamily = CairoFontFamily,
                                            fontSize = (13f * scale).sp,
                                            color = Color(0xFFF8FAFC)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("home_search_input")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = "مسح البحث",
                                            tint = Color(0xFFC5D5E2),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Centered Category Filter Pill Strip matching screenshot
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            displayCategories.forEach { cat ->
                                val selected = selectedCategory == cat
                                Surface(
                                    onClick = { selectedCategory = cat },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) Color(0xAA3A3320) else Color(0x661C2E3C),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) RefGold else Color(0x557591A4)
                                    ),
                                    modifier = Modifier.testTag("filter_${cat.name.lowercase()}")
                                ) {
                                    Text(
                                        text = cat.label,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = (11f * scale).sp,
                                        color = if (selected) RefGoldSoft else Color(0xFFDBE7F0),
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                    }
                }

                // 3-Column x 5-Row Glass Tool Grid matching exact screenshot
                items(filteredTools, key = { it.id }) { tool ->
                    val isFav = metaMap[tool.id]?.isFavorite == true
                    RefToolGlassCard(
                        tool = tool,
                        useArabic = useArabic,
                        isFavorite = isFav,
                        lowVision = lowVisionEnabled,
                        scale = scale,
                        onOpen = { onOpenTool(tool.id) },
                        onToggleFavorite = { onToggleFavorite(tool.id) }
                    )
                }

                // Active Status Banner pill below the 15-tool grid
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            onClick = onOpenOmr,
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0x881A3342),
                            border = BorderStroke(1.dp, Color(0x88649BA8)),
                            modifier = Modifier.testTag("active_omr_studio_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = RefCyanGlow,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "استوديو الامتحانات ومصحح OMR نشط الآن",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (11.5f * scale).sp,
                                    color = Color(0xFFF1F7FB)
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = RefGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Frosted Glass Bottom Navigation Bar matching exact screenshot
            RefBottomNavBar(
                onHome = {
                    searchQuery = ""
                    selectedCategory = ToolCategory.ALL
                },
                onExams = { onOpenTool("traditional_exam") },
                onOmr = onOpenOmr,
                onStudents = { onOpenTool("students_db") },
                onMore = onOpenSettingsSheet
            )
        }
    }

    // Status & Quick Controls Dialog (accessed via Bell icon or «غير متصل» pill)
    if (showStatusDialog) {
        AlertDialog(
            onDismissRequest = { showStatusDialog = false },
            containerColor = MidnightElevated,
            title = {
                Text(
                    "حالة المنظومة والتخزين المحلي",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = RefGoldSoft,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusInfoRow("الوضع الحالي", "يعمل دون اتصال بالإنترنت (Offline-First)")
                    StatusInfoRow("الحفظ التلقائي", autosaveLabel)
                    StatusInfoRow("المدارس المسجلة", RaqimFormatters.formatNumber(schoolCount, useArabic))
                    StatusInfoRow("عدد الطلاب", RaqimFormatters.formatNumber(studentCount, useArabic))
                    StatusInfoRow("الامتحانات المحفوظة", RaqimFormatters.formatNumber(examCount, useArabic))
                    HorizontalDivider(color = Color(0x33FFFFFF))
                    Surface(
                        onClick = onToggleNumerals,
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0x3314B8A6),
                        border = BorderStroke(1.dp, RefEmerald.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = RefEmerald, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("نظام الأرقام في الجداول", fontFamily = CairoFontFamily, color = Color(0xFFF1F5F9), fontSize = 12.5.sp)
                            }
                            Text(
                                text = if (useArabic) "مشرقية (١٢٣)" else "إنجليزية (123)",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = RefGoldSoft,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStatusDialog = false
                        onOpenSettingsSheet()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RefGold, contentColor = MidnightDeep)
                ) {
                    Text("الإعدادات والنسخ الاحتياطي", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStatusDialog = false }) {
                    Text("إغلاق", fontFamily = CairoFontFamily, color = Color(0xFFB6C7D6))
                }
            }
        )
    }
}

@Composable
private fun StatusInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontFamily = CairoFontFamily, fontSize = 12.sp, color = Color(0xFF9FB4C4))
        Text(value, fontFamily = CairoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFF1F7FB))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RefToolGlassCard(
    tool: RaqimTool,
    useArabic: Boolean,
    isFavorite: Boolean,
    lowVision: Boolean,
    scale: Float,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val borderColor = when {
        lowVision -> RefGold.copy(alpha = 0.9f)
        isFavorite -> RefGold.copy(alpha = 0.72f)
        else -> RefGlassBorder
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = if (lowVision) {
                        listOf(Color(0xEE182B3A), Color(0xEE0F1D29))
                    } else {
                        listOf(RefGlassTop, RefGlassBottom)
                    }
                )
            )
            .border(if (isFavorite || lowVision) 1.3.dp else 1.dp, borderColor, shape)
            .combinedClickable(
                onClick = onOpen,
                onLongClick = onToggleFavorite
            )
            .padding(horizontal = 4.dp, vertical = 8.dp)
            .testTag("tool_card_${tool.id}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            RaqimToolVectorIcon(
                toolId = tool.id,
                size = 44.dp
            )
            Text(
                text = tool.shortTitle,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (11.2f * scale).sp,
                lineHeight = (14f * scale).sp,
                color = Color(0xFFF6FAFD),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xB8323626))
                    .border(0.6.dp, RefGold.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = "أداة ${RaqimFormatters.formatNumber(tool.number, useArabic)}",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.sp,
                    color = RefGoldSoft,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun RefBottomNavBar(
    onHome: () -> Unit,
    onExams: () -> Unit,
    onOmr: () -> Unit,
    onStudents: () -> Unit,
    onMore: () -> Unit
) {
    Surface(
        color = Color(0xE60C1924),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(thickness = 0.8.dp, color = Color(0x66567286))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RefNavItem(
                    label = "الرئيسية",
                    icon = Icons.Outlined.Home,
                    selected = true,
                    onClick = onHome,
                    testTag = "nav_home",
                    modifier = Modifier.weight(1f)
                )
                RefNavItem(
                    label = "الامتحانات",
                    icon = Icons.Outlined.Description,
                    selected = false,
                    onClick = onExams,
                    testTag = "nav_exams",
                    modifier = Modifier.weight(1f)
                )
                RefNavItem(
                    label = "مصحح OMR",
                    icon = Icons.Outlined.QrCodeScanner,
                    selected = false,
                    onClick = onOmr,
                    testTag = "nav_omr",
                    modifier = Modifier.weight(1f)
                )
                RefNavItem(
                    label = "الطلاب",
                    icon = Icons.Outlined.Storage,
                    selected = false,
                    onClick = onStudents,
                    testTag = "nav_students",
                    modifier = Modifier.weight(1f)
                )
                RefNavItem(
                    label = "المزيد",
                    icon = Icons.Outlined.Settings,
                    selected = false,
                    onClick = onMore,
                    testTag = "nav_more",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RefNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val activeTint = RefGoldSoft
    val inactiveTint = Color(0xFFBACAD6)
    val tint = if (selected) activeTint else inactiveTint
    Box(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(46.dp)
                    .height(22.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0x55E7C05D), Color.Transparent)
                        )
                    )
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.sp,
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
