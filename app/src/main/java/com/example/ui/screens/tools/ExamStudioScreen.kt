package com.example.ui.screens.tools

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppPreferences
import com.example.data.ExamEntity
import com.example.data.SchoolEntity
import com.example.ui.components.RaqimStarEmblem
import com.example.ui.theme.CairoFontFamily
import com.example.util.ExamStudioPdfRenderer
import com.example.util.OmrGradingReport
import com.example.util.OmrImageProcessor
import com.example.util.OmrStatus
import com.example.util.PdfExportHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

private val FutGold = Color(0xFFFFB300)
private val FutTeal = Color(0xFF14B8A6)
private val FutSky = Color(0xFF38BDF8)
private val FutRose = Color(0xFFFB7185)
private val FutPanelBg = Color(0xCC0F172A)

@Composable
fun ExamStudioScreen(
    school: SchoolEntity,
    prefs: AppPreferences,
    exams: List<ExamEntity>,
    initialShowOmr: Boolean = false,
    initialLowVision: Boolean = false,
    onBack: () -> Unit,
    onSaveExam: (ExamEntity) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val useArabic = prefs.useArabicNumerals

    // Strict Landscape Orientation Lock while inside the Futuristic Exam Studio!
    DisposableEffect(activity) {
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = prevOrientation
        }
    }

    val savedStudioExam = remember(exams) {
        exams.firstOrNull { it.contentJson.contains("raqim_exam_studio_v2") }
    }

    var paper by remember(savedStudioExam?.id, school.id) {
        mutableStateOf(
            if (savedStudioExam != null) {
                decodeExamStudioPaper(savedStudioExam.contentJson, school.name, school.principalName, school.controlOfficerName)
            } else {
                ExamStudioPaper(
                    schoolName = school.name.ifBlank { "مدرسة اليرموك النموذجية" },
                    academicYear = school.academicYear.ifBlank { "2026 / 2027" },
                    principalName = school.principalName.ifBlank { "أ / محمد عبدالمغني" },
                    controlOfficer = school.controlOfficerName.ifBlank { "..........." }
                )
            }
        )
    }

    var currentModel by remember { mutableStateOf("A") } // "A" or "B"
    var currentThemeId by remember { mutableStateOf("royal") }
    val activeTheme = ExamStudioThemes.byId(currentThemeId)
    var activeTab by remember { mutableStateOf(0) } // 0=البيانات 1=الأسئلة 2=القوالب 3=المفتاح
    var paperScale by remember { mutableFloatStateOf(0.95f) }
    var lowVisionMode by remember(initialLowVision) { mutableStateOf(initialLowVision) }
    var showOmrView by remember(initialShowOmr) { mutableStateOf(initialShowOmr) }
    var isExporting by remember { mutableStateOf(false) }

    var mainLogoBmp by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkBmp by remember { mutableStateOf<Bitmap?>(null) }
    var customTypeface by remember { mutableStateOf<Typeface?>(null) }
    var customFontFamily by remember { mutableStateOf<FontFamily>(CairoFontFamily) }
    var omrReport by remember { mutableStateOf<OmrGradingReport?>(null) }
    var omrSeatInput by remember { mutableStateOf("1001") }

    // Arabic TTS for Low-Vision mode
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsEngine?.language = Locale.forLanguageTag("ar")
            }
        }
        ttsEngine = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    fun saveCurrent() {
        val json = encodeExamStudioPaper(paper)
        val totalMarks = computeBlockMarks(paper.blocksA)
        val target = (savedStudioExam ?: ExamEntity(
            schoolId = school.id,
            title = paper.examTitle,
            subject = paper.subject,
            grade = paper.grade,
            type = "traditional"
        )).copy(
            schoolId = school.id,
            title = paper.examTitle,
            subject = paper.subject,
            grade = paper.grade,
            totalMarks = totalMarks,
            type = "traditional",
            contentJson = json,
            updatedAt = System.currentTimeMillis()
        )
        onSaveExam(target)
    }

    fun updateActiveBlocks(transform: (List<StudioQuestionBlock>) -> List<StudioQuestionBlock>) {
        paper = if (currentModel == "B") {
            paper.copy(blocksB = transform(paper.blocksB))
        } else {
            paper.copy(blocksA = transform(paper.blocksA))
        }
    }

    // Zero-permission PickVisualMedia & SAF launchers
    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                withContext(Dispatchers.Main) {
                    if (bmp != null) { mainLogoBmp = bmp; onNotify("تم رفع شعار المدرسة") }
                }
            }
        }
    }
    val watermarkPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                withContext(Dispatchers.Main) {
                    if (bmp != null) { watermarkBmp = bmp; onNotify("تم رفع العلامة المائية") }
                }
            }
        }
    }
    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val tempFile = File(context.cacheDir, "custom_exam_font.ttf")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                    }
                    val tf = Typeface.createFromFile(tempFile)
                    withContext(Dispatchers.Main) {
                        customTypeface = tf
                        customFontFamily = FontFamily(tf)
                        onNotify("تم تطبيق الخط المخصص")
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) { onNotify("اختر ملف خط TTF أو OTF صالح") }
                }
            }
        }
    }
    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val json = encodeExamStudioPaper(paper)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                    withContext(Dispatchers.Main) { onNotify("تم تصدير ملف .raq.json بنجاح") }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) { onNotify("تعذر تصدير ملف المشروع") }
                }
            }
        }
    }
    val importJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    val loaded = decodeExamStudioPaper(text, school.name, school.principalName, school.controlOfficerName)
                    withContext(Dispatchers.Main) {
                        paper = loaded
                        saveCurrent()
                        onNotify("تم استيراد الامتحان من ملف JSON بنجاح")
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) { onNotify("ملف JSON غير صالح") }
                }
            }
        }
    }
    val omrImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) {
                    val key = extractOmrKey(if (currentModel == "B") paper.blocksB else paper.blocksA)
                    val report = OmrImageProcessor.gradeBitmap(bmp, key, currentModel)
                    withContext(Dispatchers.Main) {
                        omrReport = report
                        onNotify("الدرجة: ${report.score}/${report.total} (${report.needsReviewCount} مراجعة)")
                    }
                } else {
                    withContext(Dispatchers.Main) { onNotify("تعذر قراءة صورة الإجابة") }
                }
            }
        }
    }

    fun exportExamPdf(doPrint: Boolean, shareWhatsApp: Boolean) {
        if (isExporting) return
        isExporting = true
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    ExamStudioPdfRenderer.renderExamPdf(
                        context = context, paper = paper, theme = activeTheme, model = currentModel,
                        useArabicDigits = useArabic, mainLogo = mainLogoBmp, watermarkLogo = watermarkBmp,
                        lowVision = lowVisionMode, customTypeface = customTypeface
                    )
                }
                when {
                    doPrint -> PdfExportHelper.printPdfFile(context, file, paper.examTitle)
                    shareWhatsApp -> PdfExportHelper.shareFile(context, file, "application/pdf", "${paper.examTitle} (${currentModel})", true)
                    else -> {
                        onNotify("تم تصدير PDF الملوّن والمحفوظ الإطار")
                        PdfExportHelper.shareFile(context, file, "application/pdf", "${paper.examTitle} - $currentModel", false)
                    }
                }
            } catch (e: Exception) {
                onNotify("خطأ في التصدير: ${e.localizedMessage.orEmpty()}")
            } finally {
                isExporting = false
            }
        }
    }

    fun exportOmrPdf() {
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                ExamStudioPdfRenderer.renderOmrBubbleSheetPdf(context, paper, activeTheme, currentModel, useArabic)
            }
            PdfExportHelper.shareFile(context, file, "application/pdf", "ورقة إجابة OMR - نموذج $currentModel", false)
        }
    }

    val activeBlocks = if (currentModel == "B") paper.blocksB else paper.blocksA
    val page1Blocks = activeBlocks.filter { it.page == 1 }
    val page2Blocks = activeBlocks.filter { it.page != 1 }
    val totalPages = if (page2Blocks.isNotEmpty()) 2 else 1

    // Futuristic Cyber-Navy Glass Workspace (STRICT LANDSCAPE)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF172554), Color(0xFF090D16)),
                    radius = 1200f
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            // Sticky Futuristic Topbar matching HTML studio-topbar
            Surface(
                color = Color(0xDA0F172A),
                border = BorderStroke(1.dp, FutGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "رجوع", tint = FutGold)
                    }
                    RaqimStarEmblem(size = 30.dp)
                    Column(modifier = Modifier.padding(end = 6.dp)) {
                        Text("استوديو محرر الامتحانات — أفقي", fontFamily = CairoFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color.White, maxLines = 1)
                        Text("محرر الرَّقيم التربوي • سهيل الهزبري", fontFamily = CairoFontFamily, fontSize = 9.sp, color = FutGold, maxLines = 1)
                    }

                    Row(
                        modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TopActionPill("النموذج (أ)", currentModel == "A", FutGold, Color(0xFF0F172A)) {
                            currentModel = "A"
                        }
                        TopActionPill("النموذج (ب)", currentModel == "B", FutTeal, Color(0xFF042F2E)) {
                            currentModel = "B"
                        }
                        TopActionPill("توليد ب من أ", false, FutSky, Color(0xFF082F49), icon = {
                            Icon(Icons.Rounded.Shuffle, null, modifier = Modifier.size(13.dp))
                        }) {
                            paper = paper.copy(blocksB = generateModelBFromA(paper.blocksA))
                            currentModel = "B"
                            currentThemeId = "teal"
                            saveCurrent()
                            onNotify("تم توليد النموذج (ب) من (أ) مع إعادة ترتيب الخيارات وتحديث المفتاح")
                        }
                        TopActionPill(
                            if (lowVisionMode) "ضعفاء النظر ✓" else "ضعفاء النظر",
                            lowVisionMode,
                            Color.Yellow,
                            Color.Black,
                            icon = { Icon(Icons.Rounded.Visibility, null, modifier = Modifier.size(13.dp)) }
                        ) { lowVisionMode = !lowVisionMode }
                        TopActionPill(
                            if (showOmrView) "عرض الورقة" else "مصحح OMR",
                            showOmrView,
                            FutTeal,
                            Color(0xFF042F2E),
                            icon = { Icon(Icons.Rounded.QrCodeScanner, null, modifier = Modifier.size(13.dp)) }
                        ) { showOmrView = !showOmrView }
                        TopActionPill("حفظ", false, Color(0xFF1E293B), FutGold, border = FutGold.copy(alpha = 0.6f), icon = {
                            Icon(Icons.Rounded.Save, null, modifier = Modifier.size(13.dp))
                        }) { saveCurrent() }
                        TopActionPill(
                            if (isExporting) "جارٍ..." else "تصدير PDF",
                            false, FutTeal, Color(0xFF042F2E),
                            icon = { Icon(Icons.Rounded.PictureAsPdf, null, modifier = Modifier.size(13.dp)) }
                        ) { exportExamPdf(doPrint = false, shareWhatsApp = false) }
                        TopActionPill("طباعة", false, FutGold, Color(0xFF0F172A), icon = {
                            Icon(Icons.Rounded.Print, null, modifier = Modifier.size(13.dp))
                        }) { exportExamPdf(doPrint = true, shareWhatsApp = false) }
                        TopActionPill("واتساب", false, Color(0xFF065F46), Color.White, icon = {
                            Icon(Icons.Rounded.Share, null, modifier = Modifier.size(13.dp))
                        }) { exportExamPdf(doPrint = false, shareWhatsApp = true) }
                    }
                }
            }

            // Strict Landscape Split-Pane Workspace (Left/Right 39% Editor + 61% Live A4 Preview)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pane 1: Glassmorphic 4-Tab Editor Pane
                Surface(
                    color = FutPanelBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0x4094A3B8)),
                    modifier = Modifier.weight(0.39f).fillMaxHeight()
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // 4 Exact Tabs matching HTML reference
                        val tabLabels = listOf("البيانات", "الأسئلة", "القوالب", "المفتاح")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            tabLabels.forEachIndexed { idx, lbl ->
                                val selected = activeTab == idx
                                Surface(
                                    onClick = { activeTab = idx },
                                    color = if (selected) FutGold else Color(0x18FFFFFF),
                                    border = BorderStroke(1.dp, if (selected) FutGold else Color(0x28FFFFFF)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(Modifier.padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            lbl,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            color = if (selected) Color(0xFF0F172A) else Color(0xFFCBD5E1),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (activeTab) {
                                0 -> StudioMetaTab(
                                    paper = paper,
                                    onUpdatePaper = { paper = it }
                                )
                                1 -> StudioQuestionsTab(
                                    model = currentModel,
                                    blocks = activeBlocks,
                                    useArabic = useArabic,
                                    onAddBlock = { kind ->
                                        val newBlk = when (kind) {
                                            StudioQuestionKind.TF -> StudioQuestionBlock(
                                                id = "tf_${System.currentTimeMillis()}", page = 1, kind = kind,
                                                title = "ظلل الدائرة (ص) أمام الصحيح و(خ) أمام الخاطئ:",
                                                marksLabel = "(2 درجات)", marksValue = 2,
                                                tfItems = listOf(StudioTfStatement("عبارة جديدة للصح والخطأ.", true))
                                            )
                                            StudioQuestionKind.MCQ -> StudioQuestionBlock(
                                                id = "mcq_${System.currentTimeMillis()}", page = 1, kind = kind,
                                                title = "اختر الإجابة الصحيحة بتظليل الدائرة المناسبة:",
                                                marksLabel = "(2 درجات)", marksValue = 2,
                                                mcqItems = listOf(StudioMcqQuestion("سؤال اختيار من متعدد جديد:", listOf("الخيار أ", "الخيار ب", "الخيار ج", "الخيار د"), 0))
                                            )
                                            StudioQuestionKind.GEO -> StudioQuestionBlock(
                                                id = "geo_${System.currentTimeMillis()}", page = 2, kind = kind,
                                                title = "هندسة الأشكال",
                                                marksLabel = "(4 درجات)", marksValue = 4,
                                                essayPrompt = "احسب مساحة الشكل الهندسي المرسوم بدلالة نصف القطر (نق):",
                                                answerLines = 2, geoShape = "mandala", modelAnswer = "حسب المعطيات"
                                            )
                                            StudioQuestionKind.ESSAY -> StudioQuestionBlock(
                                                id = "e_${System.currentTimeMillis()}", page = 2, kind = kind,
                                                title = "سؤال مقالي / إعراب",
                                                marksLabel = "(4 درجات)", marksValue = 4,
                                                essayPrompt = "اكتب نص السؤال المقالي هنا...",
                                                answerLines = 2, modelAnswer = ""
                                            )
                                        }
                                        updateActiveBlocks { it + newBlk }
                                    },
                                    onUpdateBlock = { updated ->
                                        updateActiveBlocks { list -> list.map { if (it.id == updated.id) updated else it } }
                                    },
                                    onDeleteBlock = { id ->
                                        updateActiveBlocks { list -> list.filterNot { it.id == id } }
                                    },
                                    onMoveBlock = { from, to ->
                                        updateActiveBlocks { list ->
                                            val m = list.toMutableList()
                                            val item = m.removeAt(from)
                                            m.add(to, item)
                                            m
                                        }
                                    }
                                )
                                2 -> StudioStyleTab(
                                    currentThemeId = currentThemeId,
                                    paperScale = paperScale,
                                    onSelectTheme = { currentThemeId = it },
                                    onChangeScale = { paperScale = it },
                                    onPickLogo = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    onPickWatermark = { watermarkPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    onPickFont = { fontPicker.launch(arrayOf("*/*")) },
                                    onExportJson = { exportJsonLauncher.launch("Raqeem_Exam_Model_$currentModel.raq.json") },
                                    onImportJson = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) }
                                )
                                else -> StudioKeyTab(
                                    model = currentModel,
                                    blocks = activeBlocks,
                                    useArabic = useArabic,
                                    onOpenOmr = { showOmrView = true }
                                )
                            }
                        }
                    }
                }

                // Pane 2: Live A4 Preview Pane (or OMR Bubble Sheet + Real Bitmap Grader)
                Box(
                    modifier = Modifier.weight(0.61f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (!showOmrView) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth(paperScale.coerceIn(0.65f, 1.0f))) {
                                    ExamStudioPageCard(
                                        paper = paper, theme = activeTheme, model = currentModel,
                                        pageNumber = 1, totalPages = totalPages, blocks = page1Blocks,
                                        startingQuestionIndex = 0, useArabicDigits = useArabic,
                                        lowVision = lowVisionMode, mainLogo = mainLogoBmp, watermarkLogo = watermarkBmp,
                                        fontFamily = customFontFamily,
                                        onEditHeader = { activeTab = 0 },
                                        onEditMeta = { activeTab = 0 },
                                        onEditBlock = { activeTab = 1 },
                                        onSpeakText = { ttsEngine?.speak(it, TextToSpeech.QUEUE_FLUSH, null, null) }
                                    )
                                }
                            }
                            if (page2Blocks.isNotEmpty()) {
                                item {
                                    Box(modifier = Modifier.fillMaxWidth(paperScale.coerceIn(0.65f, 1.0f))) {
                                        ExamStudioPageCard(
                                            paper = paper, theme = activeTheme, model = currentModel,
                                            pageNumber = 2, totalPages = totalPages, blocks = page2Blocks,
                                            startingQuestionIndex = page1Blocks.size, useArabicDigits = useArabic,
                                            lowVision = lowVisionMode, mainLogo = mainLogoBmp, watermarkLogo = watermarkBmp,
                                            fontFamily = customFontFamily,
                                            onEditHeader = { activeTab = 0 },
                                            onEditMeta = { activeTab = 0 },
                                            onEditBlock = { activeTab = 1 },
                                            onSpeakText = { ttsEngine?.speak(it, TextToSpeech.QUEUE_FLUSH, null, null) }
                                        )
                                    }
                                }
                            }
                        } else {
                            // OMR Grader Card + Printable Bubble Sheet
                            item {
                                Surface(
                                    color = FutPanelBg,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, FutTeal.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("مصحح OMR الحقيقي — نموذج (${if (currentModel == "B") "ب" else "أ"})", color = FutGold, fontFamily = CairoFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Button(
                                                    onClick = { omrImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = FutTeal, contentColor = Color(0xFF042F2E))
                                                ) {
                                                    Icon(Icons.Rounded.QrCodeScanner, null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("تصحيح صورة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                                OutlinedButton(onClick = { exportOmrPdf() }, border = BorderStroke(1.dp, FutGold)) {
                                                    Text("PDF البابل شيت", color = Color.White, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                        omrReport?.let { rep ->
                                            Surface(color = Color(0xFF1E293B), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, FutGold.copy(alpha = 0.4f))) {
                                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                        Text("الدرجة: ${rep.score}/${rep.total} (${rep.percentage}%)", color = FutTeal, fontWeight = FontWeight.Black)
                                                        Text("الزوايا: ${rep.cornerMarksDetected}/4", color = FutGold, fontSize = 11.sp)
                                                    }
                                                    OutlinedTextField(
                                                        value = omrSeatInput,
                                                        onValueChange = { omrSeatInput = it },
                                                        label = { Text("رقم الجلوس للتصدير") },
                                                        singleLine = true,
                                                        colors = studioFieldColors(),
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                    rep.results.forEachIndexed { idx, r ->
                                                        val opts = if (r.isTf) listOf("ص", "خ") else listOf("أ", "ب", "ج", "د")
                                                        val statusColor = when (r.status) {
                                                            OmrStatus.CORRECT -> FutTeal
                                                            OmrStatus.WRONG -> FutRose
                                                            else -> FutGold
                                                        }
                                                        Row(
                                                            Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Text("س${r.number}: ${r.status.label}", color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                                opts.forEachIndexed { oIdx, lbl ->
                                                                    val picked = r.detectedIndex == oIdx
                                                                    Surface(
                                                                        onClick = {
                                                                            val updated = rep.results.toMutableList()
                                                                            val st = if (oIdx == r.correctIndex) OmrStatus.CORRECT else OmrStatus.WRONG
                                                                            updated[idx] = r.copy(detectedIndex = oIdx, status = st)
                                                                            omrReport = rep.copy(
                                                                                results = updated,
                                                                                score = updated.count { it.status == OmrStatus.CORRECT },
                                                                                needsReviewCount = updated.count { it.status == OmrStatus.BLANK || it.status == OmrStatus.DOUBLE }
                                                                            )
                                                                        },
                                                                        color = if (picked) FutGold else Color(0xFF0F172A),
                                                                        shape = CircleShape,
                                                                        border = BorderStroke(1.dp, if (oIdx == r.correctIndex) FutTeal else Color(0x44FFFFFF))
                                                                    ) {
                                                                        Text(lbl, color = if (picked) Color.Black else Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                    Button(
                                                        onClick = {
                                                            val csv = OmrImageProcessor.reportToCsv(rep, omrSeatInput)
                                                            val f = PdfExportHelper.createExportTextFile(context, "OMR_Result_$omrSeatInput.csv", csv)
                                                            PdfExportHelper.shareFile(context, f, "text/csv", "نتيجة OMR رقم $omrSeatInput", false)
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = FutGold, contentColor = Color(0xFF0F172A)),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(6.dp))
                                                        Text("تصدير CSV / Excel", fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                val previewMap = omrReport?.results?.associate { it.number to it.detectedIndex } ?: emptyMap()
                                OmrBubbleSheetPreview(paper, activeTheme, currentModel, useArabic, previewMap)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopActionPill(
    label: String,
    active: Boolean,
    activeBg: Color,
    fg: Color,
    border: Color? = null,
    icon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val bg = if (active) activeBg else activeBg.copy(alpha = 0.85f)
    Surface(
        onClick = onClick,
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(7.dp),
        border = if (active) BorderStroke(1.5.dp, Color.White) else border?.let { BorderStroke(1.dp, it) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            icon?.invoke()
            Text(label, fontFamily = CairoFontFamily, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
