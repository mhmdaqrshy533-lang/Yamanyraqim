package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AccountingEntity
import com.example.data.AppPreferences
import com.example.data.AttendanceEntity
import com.example.data.DocumentEntity
import com.example.data.ExamEntity
import com.example.data.LessonPlanEntity
import com.example.data.MonthlyGradeEntity
import com.example.data.PreferencesManager
import com.example.data.RaqimRepository
import com.example.data.SchoolEntity
import com.example.data.StudentEntity
import com.example.data.ToolMetaEntity
import com.example.data.YearWorkEntity
import com.example.util.RaqimFormatters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RaqimViewModel(
    private val repository: RaqimRepository,
    private val prefsManager: PreferencesManager
) : ViewModel() {

    private val _splashReady = MutableStateFlow(false)
    val splashReady: StateFlow<Boolean> = _splashReady.asStateFlow()

    private val _statusMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val statusMessage = _statusMessage.asSharedFlow()

    private val _autosaveLabel = MutableStateFlow("تم الحفظ محلياً")
    val autosaveLabel: StateFlow<String> = _autosaveLabel.asStateFlow()

    // Internal navigation stack for Android-like back behavior
    private val _navStack = MutableStateFlow<List<String>>(listOf("home"))
    val currentRoute: StateFlow<String> = _navStack
        .combine(_splashReady) { stack, _ -> stack.lastOrNull() ?: "home" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "home")

    val canPopBack: StateFlow<Boolean> = _navStack
        .combine(_splashReady) { stack, _ -> stack.size > 1 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val preferences: StateFlow<AppPreferences> = prefsManager.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val schools: StateFlow<List<SchoolEntity>> = repository.observeSchools()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeSchool: StateFlow<SchoolEntity?> = combine(schools, preferences) { list, p ->
        list.firstOrNull { it.id == p.activeSchoolId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val activeSchoolId: StateFlow<Long> = activeSchool
        .combine(preferences) { s, p -> s?.id ?: p.activeSchoolId }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1L)

    val students: StateFlow<List<StudentEntity>> = activeSchoolId
        .flatMapLatest { repository.observeStudents(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val traditionalExams: StateFlow<List<ExamEntity>> = activeSchoolId
        .flatMapLatest { repository.observeExams(it, "traditional") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mcqExams: StateFlow<List<ExamEntity>> = activeSchoolId
        .flatMapLatest { repository.observeExams(it, "mcq") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyGrades: StateFlow<List<MonthlyGradeEntity>> = activeSchoolId
        .flatMapLatest { repository.observeMonthlyGrades(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val yearWork: StateFlow<List<YearWorkEntity>> = activeSchoolId
        .flatMapLatest { repository.observeYearWork(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<AttendanceEntity>> = activeSchoolId
        .flatMapLatest { repository.observeAttendance(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyPlans: StateFlow<List<LessonPlanEntity>> = activeSchoolId
        .flatMapLatest { repository.observeLessonPlans(it, "daily") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val termPlans: StateFlow<List<LessonPlanEntity>> = activeSchoolId
        .flatMapLatest { repository.observeLessonPlans(it, "term") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memos: StateFlow<List<DocumentEntity>> = activeSchoolId
        .flatMapLatest { repository.observeDocuments(it, "memo") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val certificates: StateFlow<List<DocumentEntity>> = activeSchoolId
        .flatMapLatest { repository.observeDocuments(it, "certificate") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val books: StateFlow<List<DocumentEntity>> = activeSchoolId
        .flatMapLatest { repository.observeDocuments(it, "book") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val equations: StateFlow<List<DocumentEntity>> = activeSchoolId
        .flatMapLatest { repository.observeDocuments(it, "equation") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accounting: StateFlow<List<AccountingEntity>> = activeSchoolId
        .flatMapLatest { repository.observeAccounting(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val toolMeta: StateFlow<List<ToolMetaEntity>> = repository.observeToolMeta()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _splashReady.value = true
        }
    }

    // Navigation
    fun openTool(toolId: String) {
        val current = _navStack.value
        if (current.lastOrNull() != toolId) {
            _navStack.value = current + toolId
        }
        viewModelScope.launch { repository.markToolOpened(toolId) }
    }

    fun popBack(): Boolean {
        val current = _navStack.value
        if (current.size > 1) {
            _navStack.value = current.dropLast(1)
            return true
        }
        return false
    }

    fun goHome() {
        _navStack.value = listOf("home")
    }

    fun toggleFavorite(toolId: String) {
        viewModelScope.launch { repository.toggleToolFavorite(toolId) }
    }

    private fun markSaved(msg: String? = null) {
        _autosaveLabel.value = "محفوظ تلقائياً"
        if (msg != null) _statusMessage.tryEmit(msg)
    }

    fun notify(msg: String) {
        _statusMessage.tryEmit(msg)
    }

    // Preferences
    fun toggleNumerals() {
        viewModelScope.launch {
            val next = !preferences.value.useArabicNumerals
            prefsManager.setUseArabicNumerals(next)
            markSaved(if (next) "تم التحويل إلى الأرقام العربية (١٢٣)" else "تم التحويل إلى الأرقام الإنجليزية (123)")
        }
    }

    fun updatePaperTint(hex: String) = viewModelScope.launch {
        prefsManager.setPaperTintHex(hex)
        markSaved("تم تحديث لون الجداول والترويسات")
    }

    fun updateSkipBlankPages(enabled: Boolean) = viewModelScope.launch { prefsManager.setSkipBlankPages(enabled) }
    fun updateCompressedPdf(enabled: Boolean) = viewModelScope.launch { prefsManager.setCompressedPdf(enabled) }
    fun updatePageRange(range: String) = viewModelScope.launch { prefsManager.setPageRangeText(range) }
    fun updateLandscapePrint(landscape: Boolean) = viewModelScope.launch { prefsManager.setLandscapePrint(landscape) }
    fun updateShowWatermark(show: Boolean) = viewModelScope.launch { prefsManager.setShowWatermark(show) }

    // Schools
    fun selectSchool(schoolId: Long) = viewModelScope.launch {
        prefsManager.setActiveSchoolId(schoolId)
        val name = schools.value.firstOrNull { it.id == schoolId }?.name.orEmpty()
        markSaved("تم التبديل إلى: $name")
    }

    fun saveSchool(school: SchoolEntity, setActive: Boolean = true) = viewModelScope.launch {
        val id = if (school.id == 0L) {
            repository.insertSchool(school)
        } else {
            repository.updateSchool(school)
            school.id
        }
        if (setActive) prefsManager.setActiveSchoolId(id)
        markSaved("تم حفظ بيانات المدرسة بنجاح")
    }

    fun deleteSchool(school: SchoolEntity) = viewModelScope.launch {
        if (schools.value.size <= 1) {
            notify("لا يمكن حذف المدرسة الوحيدة")
            return@launch
        }
        repository.deleteSchool(school)
        val fallback = schools.value.firstOrNull { it.id != school.id }
        if (fallback != null) prefsManager.setActiveSchoolId(fallback.id)
        markSaved("تم حذف ملف المدرسة")
    }

    // Students
    fun saveStudent(student: StudentEntity) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val normalized = student.copy(schoolId = sId)
        if (normalized.id == 0L) {
            repository.insertStudent(normalized)
            markSaved("تمت إضافة الطالب إلى قاعدة البيانات")
        } else {
            repository.updateStudent(normalized)
            markSaved("تم تحديث بيانات الطالب")
        }
    }

    fun deleteStudent(student: StudentEntity) = viewModelScope.launch {
        repository.deleteStudent(student)
        markSaved("تم حذف الطالب")
    }

    fun autoAssignSeatNumbers(startNumber: Int = 1001) = viewModelScope.launch {
        val list = students.value.sortedWith(compareBy({ it.grade }, { it.section }, { it.fullName }))
        list.forEachIndexed { idx, s ->
            repository.updateStudent(s.copy(seatNumber = (startNumber + idx).toString()))
        }
        markSaved("تم توليد أرقام الجلوس تلقائياً لجميع الطلاب")
    }

    fun importStudentsFromCsv(csvText: String) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val parsed = RaqimFormatters.parseStudentsCsv(csvText, sId)
        if (parsed.isEmpty()) {
            notify("لم يتم العثور على أسماء صالحة في ملف CSV")
        } else {
            repository.insertStudents(parsed)
            markSaved("تم استيراد ${parsed.size} طالباً بنجاح")
        }
    }

    // Exams
    fun saveExam(exam: ExamEntity) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val target = exam.copy(schoolId = sId, updatedAt = System.currentTimeMillis())
        if (target.id == 0L) {
            repository.insertExam(target)
        } else {
            repository.updateExam(target)
        }
        markSaved("تم حفظ الامتحان تلقائياً")
    }

    fun duplicateExam(exam: ExamEntity) = viewModelScope.launch {
        val copy = exam.copy(
            id = 0L,
            title = "${exam.title} (نسخة العام الجديد)",
            updatedAt = System.currentTimeMillis()
        )
        repository.insertExam(copy)
        markSaved("تم تكرار النموذج للعام الحالي بنجاح")
    }

    fun deleteExam(exam: ExamEntity) = viewModelScope.launch {
        repository.deleteExam(exam)
        markSaved("تم حذف النموذج")
    }

    // Monthly Grades
    fun saveMonthlyGrade(grade: MonthlyGradeEntity) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val target = grade.copy(schoolId = sId)
        if (target.id == 0L) {
            repository.insertMonthlyGrade(target)
        } else {
            repository.updateMonthlyGrade(target)
        }
        markSaved("تم حفظ الدرجة وتحديث الخلاصة")
    }

    fun syncStudentsToMonthlyGrades(subject: String) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val existingIds = monthlyGrades.value
            .filter { it.subject == subject }
            .map { it.studentId }
            .toSet()
        var added = 0
        students.value.forEach { st ->
            if (st.id !in existingIds) {
                repository.insertMonthlyGrade(
                    MonthlyGradeEntity(schoolId = sId, studentId = st.id, subject = subject)
                )
                added++
            }
        }
        markSaved(if (added > 0) "تمت مزامنة $added طالباً إلى سجل $subject" else "جميع الطلاب مدرجون مسبقاً")
    }

    // Year Work
    fun saveYearWork(work: YearWorkEntity) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val target = work.copy(schoolId = sId)
        if (target.id == 0L) repository.insertYearWork(target) else repository.updateYearWork(target)
        markSaved("تم حفظ أعمال السنة")
    }

    fun syncStudentsToYearWork(subject: String) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val existing = yearWork.value.filter { it.subject == subject }.map { it.studentId }.toSet()
        students.value.forEach { st ->
            if (st.id !in existing) {
                repository.insertYearWork(YearWorkEntity(schoolId = sId, studentId = st.id, subject = subject))
            }
        }
        markSaved("تمت مزامنة الطلاب مع دفتر أعمال السنة")
    }

    // Attendance
    fun markAttendance(studentId: Long, dateIso: String, status: String) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        repository.setAttendance(sId, studentId, dateIso, status)
        markSaved("تم رصد الحضور")
    }

    fun markAllPresent(dateIso: String) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        students.value.forEach { st ->
            repository.setAttendance(sId, st.id, dateIso, "present")
        }
        markSaved("تم تسجيل جميع الطلاب حاضرين")
    }

    // Lesson Plans
    fun saveLessonPlan(plan: LessonPlanEntity) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val target = plan.copy(schoolId = sId)
        if (target.id == 0L) repository.insertLessonPlan(target) else repository.updateLessonPlan(target)
        markSaved("تم حفظ الخطة بنجاح")
    }

    fun deleteLessonPlan(plan: LessonPlanEntity) = viewModelScope.launch {
        repository.deleteLessonPlan(plan)
        markSaved("تم حذف بند الخطة")
    }

    // Documents (Memos, Certificates, Books, Equations)
    fun saveDocument(doc: DocumentEntity) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val target = doc.copy(schoolId = sId, updatedAt = System.currentTimeMillis())
        if (target.id == 0L) repository.insertDocument(target) else repository.updateDocument(target)
        markSaved("تم حفظ الوثيقة")
    }

    fun deleteDocument(doc: DocumentEntity) = viewModelScope.launch {
        repository.deleteDocument(doc)
        markSaved("تم حذف الوثيقة")
    }

    // Accounting
    fun saveAccounting(entry: AccountingEntity) = viewModelScope.launch {
        val sId = activeSchool.value?.id ?: return@launch
        val target = entry.copy(schoolId = sId)
        if (target.id == 0L) repository.insertAccounting(target) else repository.updateAccounting(target)
        markSaved("تم تسجيل القيد المالي")
    }

    fun deleteAccounting(entry: AccountingEntity) = viewModelScope.launch {
        repository.deleteAccounting(entry)
        markSaved("تم حذف القيد المالي")
    }

    // Backup/Restore .raq.json
    suspend fun buildRaqJsonBackup(): String? {
        val s = activeSchool.value ?: return null
        return repository.exportRaqJson(s)
    }

    fun restoreRaqJson(jsonText: String) = viewModelScope.launch {
        val newId = repository.importRaqJson(jsonText)
        if (newId != null) {
            prefsManager.setActiveSchoolId(newId)
            markSaved("تم استيراد حزمة المدرسة (.raq.json) وتفعيلها")
        } else {
            notify("تعذر قراءة ملف .raq.json، تأكد من صحة الملف")
        }
    }

    class Factory(
        private val repository: RaqimRepository,
        private val prefsManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RaqimViewModel(repository, prefsManager) as T
        }
    }
}
