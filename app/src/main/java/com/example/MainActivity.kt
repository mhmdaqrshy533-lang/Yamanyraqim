package com.example

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SchoolEntity
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrintSettingsBottomSheet
import com.example.ui.screens.SchoolsBottomSheet
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.tools.AccountingScreen
import com.example.ui.screens.tools.AttendanceScreen
import com.example.ui.screens.tools.CertificatesScreen
import com.example.ui.screens.tools.DocumentEditorScreen
import com.example.ui.screens.tools.EquationsGeoScreen
import com.example.ui.screens.tools.ExamStudioScreen
import com.example.ui.screens.tools.IdCardsScreen
import com.example.ui.screens.tools.LessonPlanScreen
import com.example.ui.screens.tools.McqExamScreen
import com.example.ui.screens.tools.MonthlyGradesScreen
import com.example.ui.screens.tools.ResultsSheetScreen
import com.example.ui.screens.tools.StudentsDatabaseScreen
import com.example.ui.screens.tools.YearWorkScreen
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.RaqimTheme
import com.example.util.PdfExportHelper
import com.example.util.RaqimFormatters
import com.example.util.RaqimPdfRequest
import com.example.viewmodel.RaqimViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as RaqimApplication
        setContent {
            RaqimTheme {
                val vm: RaqimViewModel = viewModel(
                    factory = RaqimViewModel.Factory(app.repository, app.preferencesManager)
                )
                RaqimAppRoot(viewModel = vm)
            }
        }
    }
}

@Composable
private fun RaqimAppRoot(viewModel: RaqimViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val splashReady by viewModel.splashReady.collectAsStateWithLifecycle()
    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val schools by viewModel.schools.collectAsStateWithLifecycle()
    val activeSchool by viewModel.activeSchool.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val traditionalExams by viewModel.traditionalExams.collectAsStateWithLifecycle()
    val mcqExams by viewModel.mcqExams.collectAsStateWithLifecycle()
    val monthlyGrades by viewModel.monthlyGrades.collectAsStateWithLifecycle()
    val yearWork by viewModel.yearWork.collectAsStateWithLifecycle()
    val attendance by viewModel.attendance.collectAsStateWithLifecycle()
    val dailyPlans by viewModel.dailyPlans.collectAsStateWithLifecycle()
    val termPlans by viewModel.termPlans.collectAsStateWithLifecycle()
    val memos by viewModel.memos.collectAsStateWithLifecycle()
    val certificates by viewModel.certificates.collectAsStateWithLifecycle()
    val books by viewModel.books.collectAsStateWithLifecycle()
    val equations by viewModel.equations.collectAsStateWithLifecycle()
    val accounting by viewModel.accounting.collectAsStateWithLifecycle()
    val toolMeta by viewModel.toolMeta.collectAsStateWithLifecycle()
    val autosaveLabel by viewModel.autosaveLabel.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }
    var showSchoolsSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var lowVisionEnabled by remember { mutableStateOf(false) }
    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    val safeSchool = activeSchool ?: SchoolEntity(name = "مدرسة اليرموك النموذجية")

    // Snackbar messages
    LaunchedEffect(Unit) {
        viewModel.statusMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Android-Like Back Button Stack Management
    BackHandler(enabled = !showSplash) {
        when {
            showSchoolsSheet -> showSchoolsSheet = false
            showSettingsSheet -> showSettingsSheet = false
            viewModel.popBack() -> Unit
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressTime < 2200L) {
                    (context as? Activity)?.finish()
                } else {
                    lastBackPressTime = now
                    Toast.makeText(
                        context,
                        context.getString(R.string.press_back_again_to_exit),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // Zero-permission SAF launchers for CSV & .raq.json
    val importCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    withContext(Dispatchers.Main) { viewModel.importStudentsFromCsv(text) }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) { viewModel.notify("تعذر قراءة ملف CSV") }
                }
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val csv = RaqimFormatters.studentsToCsv(students)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                    withContext(Dispatchers.Main) { viewModel.notify("تم تصدير ملف CSV بنجاح") }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) { viewModel.notify("تعذر حفظ ملف CSV") }
                }
            }
        }
    }

    val exportRaqJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val json = viewModel.buildRaqJsonBackup()
                    if (json != null) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                        withContext(Dispatchers.Main) { viewModel.notify("تم حفظ حزمة النسخة الاحتياطية .raq.json") }
                    }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) { viewModel.notify("تعذر تصدير ملف النسخة الاحتياطية") }
                }
            }
        }
    }

    val importRaqJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                try {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    withContext(Dispatchers.Main) { viewModel.restoreRaqJson(text) }
                } catch (_: Exception) {
                    withContext(Dispatchers.Main) { viewModel.notify("تعذر قراءة ملف .raq.json") }
                }
            }
        }
    }

    val handlePdfAction: (RaqimPdfRequest, Boolean, Boolean) -> Unit = { req, doPrint, shareWhatsApp ->
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    PdfExportHelper.generatePdf(context, req)
                }
                when {
                    doPrint -> PdfExportHelper.printPdfFile(context, file, req.title)
                    shareWhatsApp -> PdfExportHelper.shareFile(
                        context = context,
                        file = file,
                        mimeType = "application/pdf",
                        caption = "${req.title} — ${safeSchool.name} (محرر الرَّقيم التربوي)",
                        preferWhatsApp = true
                    )
                    else -> {
                        viewModel.notify("تم إنشاء ملف PDF مضغوط وجاهز للمشاركة")
                        PdfExportHelper.shareFile(
                            context = context,
                            file = file,
                            mimeType = "application/pdf",
                            caption = req.title,
                            preferWhatsApp = false
                        )
                    }
                }
            } catch (e: Exception) {
                viewModel.notify("تعذر توليد ملف PDF: ${e.localizedMessage ?: ""}")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(targetState = showSplash, animationSpec = tween(420), label = "splash_home") { isSplash ->
            if (isSplash) {
                SplashScreen(
                    dbReady = splashReady,
                    schoolName = safeSchool.name,
                    schoolCount = schools.size.coerceAtLeast(1),
                    onFinished = { showSplash = false }
                )
            } else {
                Crossfade(targetState = currentRoute, animationSpec = tween(240), label = "route_switch") { route ->
                    when (route) {
                        "home" -> HomeScreen(
                            school = safeSchool,
                            schoolCount = schools.size.coerceAtLeast(1),
                            studentCount = students.size,
                            examCount = traditionalExams.size + mcqExams.size,
                            preferences = preferences,
                            autosaveLabel = autosaveLabel,
                            toolMeta = toolMeta,
                            lowVisionEnabled = lowVisionEnabled,
                            onToggleLowVision = {
                                lowVisionEnabled = !lowVisionEnabled
                                viewModel.notify(
                                    if (lowVisionEnabled) "تم تفعيل وضع ضعفاء النظر والتباين العالي"
                                    else "تم إيقاف وضع ضعفاء النظر"
                                )
                            },
                            onOpenTool = { viewModel.openTool(it) },
                            onOpenOmr = { viewModel.openTool("omr_scanner") },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onToggleNumerals = { viewModel.toggleNumerals() },
                            onOpenSchoolsSheet = { showSchoolsSheet = true },
                            onOpenSettingsSheet = { showSettingsSheet = true }
                        )
                        "traditional_exam" -> ExamStudioScreen(
                            school = safeSchool,
                            prefs = preferences,
                            exams = traditionalExams,
                            initialShowOmr = false,
                            initialLowVision = lowVisionEnabled,
                            onBack = { viewModel.popBack() },
                            onSaveExam = { viewModel.saveExam(it) },
                            onNotify = { viewModel.notify(it) }
                        )
                        "omr_scanner" -> ExamStudioScreen(
                            school = safeSchool,
                            prefs = preferences,
                            exams = traditionalExams,
                            initialShowOmr = true,
                            initialLowVision = lowVisionEnabled,
                            onBack = { viewModel.popBack() },
                            onSaveExam = { viewModel.saveExam(it) },
                            onNotify = { viewModel.notify(it) }
                        )
                        "mcq_exam" -> McqExamScreen(
                            school = safeSchool,
                            prefs = preferences,
                            exams = mcqExams,
                            onBack = { viewModel.popBack() },
                            onSave = { viewModel.saveExam(it) },
                            onDuplicate = { viewModel.duplicateExam(it) },
                            onPdfAction = handlePdfAction
                        )
                        "equations_geo" -> EquationsGeoScreen(
                            school = safeSchool,
                            prefs = preferences,
                            docs = equations,
                            onBack = { viewModel.popBack() },
                            onSave = { viewModel.saveDocument(it) },
                            onPdfAction = handlePdfAction
                        )
                        "daily_plan" -> LessonPlanScreen(
                            planType = "daily",
                            school = safeSchool,
                            prefs = preferences,
                            plans = dailyPlans,
                            onBack = { viewModel.popBack() },
                            onSave = { viewModel.saveLessonPlan(it) },
                            onDelete = { viewModel.deleteLessonPlan(it) },
                            onPdfAction = handlePdfAction
                        )
                        "term_plan" -> LessonPlanScreen(
                            planType = "term",
                            school = safeSchool,
                            prefs = preferences,
                            plans = termPlans,
                            onBack = { viewModel.popBack() },
                            onSave = { viewModel.saveLessonPlan(it) },
                            onDelete = { viewModel.deleteLessonPlan(it) },
                            onPdfAction = handlePdfAction
                        )
                        "monthly_grades" -> MonthlyGradesScreen(
                            school = safeSchool,
                            prefs = preferences,
                            students = students,
                            grades = monthlyGrades,
                            onBack = { viewModel.popBack() },
                            onSyncStudents = { viewModel.syncStudentsToMonthlyGrades(it) },
                            onSaveGrade = { viewModel.saveMonthlyGrade(it) },
                            onPdfAction = handlePdfAction
                        )
                        "year_work" -> YearWorkScreen(
                            school = safeSchool,
                            prefs = preferences,
                            students = students,
                            records = yearWork,
                            onBack = { viewModel.popBack() },
                            onSyncStudents = { viewModel.syncStudentsToYearWork(it) },
                            onSave = { viewModel.saveYearWork(it) },
                            onPdfAction = handlePdfAction
                        )
                        "attendance" -> AttendanceScreen(
                            school = safeSchool,
                            prefs = preferences,
                            students = students,
                            records = attendance,
                            onBack = { viewModel.popBack() },
                            onMark = { id, date, status -> viewModel.markAttendance(id, date, status) },
                            onMarkAllPresent = { date -> viewModel.markAllPresent(date) },
                            onPdfAction = handlePdfAction
                        )
                        "students_db" -> StudentsDatabaseScreen(
                            school = safeSchool,
                            prefs = preferences,
                            students = students,
                            onBack = { viewModel.popBack() },
                            onSaveStudent = { viewModel.saveStudent(it) },
                            onDeleteStudent = { viewModel.deleteStudent(it) },
                            onAutoSeatNumbers = { viewModel.autoAssignSeatNumbers() },
                            onExportCsv = { exportCsvLauncher.launch("students_${safeSchool.name}.csv") },
                            onImportCsv = { importCsvLauncher.launch(arrayOf("text/*", "application/vnd.ms-excel")) },
                            onPdfAction = handlePdfAction
                        )
                        "results_sheet" -> ResultsSheetScreen(
                            school = safeSchool,
                            prefs = preferences,
                            students = students,
                            grades = monthlyGrades,
                            onBack = { viewModel.popBack() },
                            onPdfAction = handlePdfAction
                        )
                        "id_cards" -> IdCardsScreen(
                            school = safeSchool,
                            prefs = preferences,
                            students = students,
                            onBack = { viewModel.popBack() },
                            onPdfAction = handlePdfAction
                        )
                        "certificates" -> CertificatesScreen(
                            school = safeSchool,
                            prefs = preferences,
                            students = students,
                            docs = certificates,
                            onBack = { viewModel.popBack() },
                            onSave = { viewModel.saveDocument(it) },
                            onPdfAction = handlePdfAction
                        )
                        "books_research" -> DocumentEditorScreen(
                            docType = "book",
                            school = safeSchool,
                            prefs = preferences,
                            docs = books,
                            onBack = { viewModel.popBack() },
                            onSave = { viewModel.saveDocument(it) },
                            onDelete = { viewModel.deleteDocument(it) },
                            onPdfAction = handlePdfAction
                        )
                        "official_docs" -> DocumentEditorScreen(
                            docType = "memo",
                            school = safeSchool,
                            prefs = preferences,
                            docs = memos,
                            onBack = { viewModel.popBack() },
                            onSave = { viewModel.saveDocument(it) },
                            onDelete = { viewModel.deleteDocument(it) },
                            onPdfAction = handlePdfAction
                        )
                        "accounting" -> AccountingScreen(
                            school = safeSchool,
                            prefs = preferences,
                            entries = accounting,
                            onBack = { viewModel.popBack() },
                            onSave = { viewModel.saveAccounting(it) },
                            onDelete = { viewModel.deleteAccounting(it) },
                            onPdfAction = handlePdfAction
                        )
                    }
                }
            }
        }

        // Bottom Sheets
        if (showSchoolsSheet) {
            SchoolsBottomSheet(
                schools = schools,
                activeSchoolId = safeSchool.id,
                onDismiss = { showSchoolsSheet = false },
                onSelectSchool = { viewModel.selectSchool(it) },
                onSaveSchool = { viewModel.saveSchool(it) },
                onDeleteSchool = { viewModel.deleteSchool(it) }
            )
        }
        if (showSettingsSheet) {
            PrintSettingsBottomSheet(
                preferences = preferences,
                onDismiss = { showSettingsSheet = false },
                onToggleNumerals = { viewModel.toggleNumerals() },
                onSelectTint = { viewModel.updatePaperTint(it) },
                onToggleSkipBlank = { viewModel.updateSkipBlankPages(it) },
                onToggleCompressed = { viewModel.updateCompressedPdf(it) },
                onToggleLandscape = { viewModel.updateLandscapePrint(it) },
                onToggleWatermark = { viewModel.updateShowWatermark(it) },
                onUpdatePageRange = { viewModel.updatePageRange(it) },
                onExportRaqJson = { exportRaqJsonLauncher.launch("${safeSchool.name}.raq.json") },
                onImportRaqJson = { importRaqJsonLauncher.launch(arrayOf("application/json", "*/*")) }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(12.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = MidnightElevated,
                contentColor = IvoryText,
                actionColor = AntiqueGold
            )
        }
    }
}
