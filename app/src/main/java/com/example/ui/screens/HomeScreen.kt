package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.SchoolEntity
import com.example.data.ToolMetaEntity
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.MetricPill
import com.example.ui.components.StatusDot
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.EmeraldTeal
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassFillStrong
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MutedText
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SoftGold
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
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleNumerals: () -> Unit,
    onOpenSchoolsSheet: () -> Unit,
    onOpenSettingsSheet: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ToolCategory.ALL) }
    val useArabic = preferences.useArabicNumerals

    val metaMap = remember(toolMeta) { toolMeta.associateBy { it.toolId } }
    val recentOrFavorite = remember(toolMeta) {
        val favs = ToolCatalog.allTools.filter { metaMap[it.id]?.isFavorite == true }
        val recents = ToolCatalog.allTools
            .filter { (metaMap[it.id]?.lastOpenedAt ?: 0L) > 0L && it !in favs }
            .sortedByDescending { metaMap[it.id]?.lastOpenedAt ?: 0L }
        (favs + recents).take(6)
    }

    val filteredTools = remember(searchQuery, selectedCategory) {
        ToolCatalog.allTools.filter { tool ->
            val matchCat = selectedCategory == ToolCategory.ALL || tool.category == selectedCategory
            val q = searchQuery.trim()
            val matchSearch = q.isEmpty() ||
                tool.title.contains(q, ignoreCase = true) ||
                tool.subtitle.contains(q, ignoreCase = true) ||
                tool.category.label.contains(q, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    GlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Glass Action Bar
            Surface(
                color = GlassFillStrong,
                border = BorderStroke(0.5.dp, GlassBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Active School Switcher («مدارس أخرى»)
                    Surface(
                        onClick = onOpenSchoolsSheet,
                        shape = RoundedCornerShape(14.dp),
                        color = AntiqueGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("schools_switcher_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.AccountBalance,
                                contentDescription = "مدارس أخرى",
                                tint = AntiqueGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = school?.name ?: "مدرسة اليرموك النموذجية",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IvoryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "مدارس أخرى (${RaqimFormatters.formatNumber(schoolCount, useArabic)}) • ${school?.districtLine.orEmpty()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(6.dp))

                    // Arabic / English Numerals toggle
                    Surface(
                        onClick = onToggleNumerals,
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldTeal.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EmeraldTeal.copy(alpha = 0.4f)),
                        modifier = Modifier.testTag("numerals_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = "تبديل الأرقام", tint = EmeraldTeal, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (useArabic) "١٢٣" else "123",
                                style = MaterialTheme.typography.labelMedium,
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Print & Backup Settings
                    IconButton(
                        onClick = onOpenSettingsSheet,
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = "إعدادات الطباعة والنسخ الاحتياطي",
                            tint = IvoryText
                        )
                    }
                }
            }

            // Main Scrollable Grid Content
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 158.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Hero Banner & Offline Status
                item(span = { GridItemSpan(maxLineSpan) }) {
                    GlassCard(strong = true, accentBorder = AntiqueGold) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "محرر الرَّقيم التربوي",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = SoftGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "برمجة وتطوير: المهندس / سهيل الهزبري",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateText
                                    )
                                }
                                Surface(
                                    color = EmeraldTeal.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, EmeraldTeal.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusDot(EmeraldTeal, 7.dp)
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = "أوفلاين • $autosaveLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = IvoryText
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetricPill(
                                    label = "الطلاب",
                                    value = RaqimFormatters.formatNumber(studentCount, useArabic),
                                    accent = SapphireBlue,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricPill(
                                    label = "الامتحانات",
                                    value = RaqimFormatters.formatNumber(examCount, useArabic),
                                    accent = AntiqueGold,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricPill(
                                    label = "الأدوات",
                                    value = RaqimFormatters.formatNumber(15, useArabic),
                                    accent = EmeraldTeal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Instant Search Field
                item(span = { GridItemSpan(maxLineSpan) }) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_input"),
                        placeholder = {
                            Text("ابحث في الأدوات الـ ١٥ (امتحان، درجات، شهادة...)", color = MutedText, style = MaterialTheme.typography.bodyMedium)
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AntiqueGold) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "مسح البحث", tint = SlateText)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AntiqueGold,
                            unfocusedBorderColor = GlassBorderSubtle,
                            focusedContainerColor = GlassFillStrong,
                            unfocusedContainerColor = GlassFillStrong,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        )
                    )
                }

                // Quick Category Filter Chips
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ToolCategory.entries.forEach { cat ->
                            val selected = selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = {
                                    Text(cat.label, style = MaterialTheme.typography.labelMedium)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = GlassFillStrong,
                                    labelColor = SlateText,
                                    selectedContainerColor = AntiqueGold,
                                    selectedLabelColor = MidnightDeep
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = GlassBorderSubtle,
                                    selectedBorderColor = AntiqueGold
                                ),
                                modifier = Modifier.testTag("filter_${cat.name.lowercase()}")
                            )
                        }
                    }
                }

                // Recent & Favorites Strip
                if (recentOrFavorite.isNotEmpty() && searchQuery.isBlank() && selectedCategory == ToolCategory.ALL) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "الأخيرة والمفضلة",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText
                                )
                                Text(
                                    text = "وصول سريع",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AntiqueGold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(recentOrFavorite, key = { "fav_${it.id}" }) { tool ->
                                    Surface(
                                        onClick = { onOpenTool(tool.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = GlassFillStrong,
                                        border = BorderStroke(1.dp, tool.accent.copy(alpha = 0.35f)),
                                        modifier = Modifier.testTag("quick_tool_${tool.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(tool.accent.copy(alpha = 0.18f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(tool.icon, contentDescription = null, tint = tool.accent, modifier = Modifier.size(18.dp))
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = tool.shortTitle,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = IvoryText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section Title for 15 Tools
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "الأدوات التربوية (${RaqimFormatters.formatNumber(filteredTools.size, useArabic)})",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = EmeraldTeal, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("حفظ فوري", style = MaterialTheme.typography.labelSmall, color = EmeraldTeal)
                        }
                    }
                }

                // 15 Tool Cards
                items(filteredTools, key = { it.id }) { tool ->
                    val isFav = metaMap[tool.id]?.isFavorite == true
                    ToolGlassCard(
                        tool = tool,
                        useArabic = useArabic,
                        isFavorite = isFav,
                        onOpen = { onOpenTool(tool.id) },
                        onToggleFavorite = { onToggleFavorite(tool.id) }
                    )
                }

                // Footer credit & print shortcut
                item(span = { GridItemSpan(maxLineSpan) }) {
                    GlassCard(
                        onClick = onOpenSettingsSheet,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("إعدادات الطباعة A4 والنسخ الاحتياطي (.raq.json)", style = MaterialTheme.typography.titleSmall, color = SoftGold)
                                Text("تخصيص ألوان الجداول • نطاق الصفحات • تجاوز الصفحات الفارغة", style = MaterialTheme.typography.bodySmall, color = SlateText)
                            }
                            Icon(Icons.Rounded.Print, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolGlassCard(
    tool: RaqimTool,
    useArabic: Boolean,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    GlassCard(
        onClick = onOpen,
        accentBorder = if (tool.badge != null) tool.accent else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tool_card_${tool.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(tool.accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = tool.title,
                        tint = tool.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_btn_${tool.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة",
                        tint = if (isFavorite) AntiqueGold else MutedText,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = RaqimFormatters.formatNumber(tool.number, useArabic),
                    style = MaterialTheme.typography.labelSmall,
                    color = tool.accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(tool.accent.copy(alpha = 0.14f), CircleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                if (tool.badge != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = tool.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = tool.shortTitle,
                style = MaterialTheme.typography.titleSmall,
                color = IvoryText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = tool.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SlateText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
