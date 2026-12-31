package com.example.data

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class RaqimRepository(private val dao: RaqimDao) {

    suspend fun ensureSeeded() = SeedData.ensureSeeded(dao)

    fun observeSchools(): Flow<List<SchoolEntity>> = dao.observeSchools()
    suspend fun insertSchool(s: SchoolEntity): Long = dao.insertSchool(s)
    suspend fun updateSchool(s: SchoolEntity) = dao.updateSchool(s)
    suspend fun deleteSchool(s: SchoolEntity) = dao.deleteSchool(s)

    fun observeStudents(schoolId: Long): Flow<List<StudentEntity>> = dao.observeStudents(schoolId)
    suspend fun insertStudent(s: StudentEntity): Long = dao.insertStudent(s)
    suspend fun insertStudents(list: List<StudentEntity>) = dao.insertStudents(list)
    suspend fun updateStudent(s: StudentEntity) = dao.updateStudent(s)
    suspend fun deleteStudent(s: StudentEntity) = dao.deleteStudent(s)

    fun observeExams(schoolId: Long, type: String): Flow<List<ExamEntity>> = dao.observeExams(schoolId, type)
    suspend fun insertExam(e: ExamEntity): Long = dao.insertExam(e)
    suspend fun updateExam(e: ExamEntity) = dao.updateExam(e)
    suspend fun deleteExam(e: ExamEntity) = dao.deleteExam(e)

    fun observeMonthlyGrades(schoolId: Long): Flow<List<MonthlyGradeEntity>> = dao.observeMonthlyGrades(schoolId)
    suspend fun insertMonthlyGrade(g: MonthlyGradeEntity): Long = dao.insertMonthlyGrade(g)
    suspend fun updateMonthlyGrade(g: MonthlyGradeEntity) = dao.updateMonthlyGrade(g)
    suspend fun deleteMonthlyGrade(g: MonthlyGradeEntity) = dao.deleteMonthlyGrade(g)

    fun observeYearWork(schoolId: Long): Flow<List<YearWorkEntity>> = dao.observeYearWork(schoolId)
    suspend fun insertYearWork(w: YearWorkEntity): Long = dao.insertYearWork(w)
    suspend fun updateYearWork(w: YearWorkEntity) = dao.updateYearWork(w)
    suspend fun deleteYearWork(w: YearWorkEntity) = dao.deleteYearWork(w)

    fun observeAttendance(schoolId: Long): Flow<List<AttendanceEntity>> = dao.observeAttendance(schoolId)
    suspend fun setAttendance(schoolId: Long, studentId: Long, dateIso: String, status: String, note: String = "") {
        dao.clearAttendanceForDate(schoolId, studentId, dateIso)
        dao.insertAttendance(
            AttendanceEntity(
                schoolId = schoolId,
                studentId = studentId,
                dateIso = dateIso,
                status = status,
                note = note
            )
        )
    }

    fun observeLessonPlans(schoolId: Long, planType: String): Flow<List<LessonPlanEntity>> =
        dao.observeLessonPlans(schoolId, planType)
    suspend fun insertLessonPlan(p: LessonPlanEntity): Long = dao.insertLessonPlan(p)
    suspend fun updateLessonPlan(p: LessonPlanEntity) = dao.updateLessonPlan(p)
    suspend fun deleteLessonPlan(p: LessonPlanEntity) = dao.deleteLessonPlan(p)

    fun observeDocuments(schoolId: Long, docType: String): Flow<List<DocumentEntity>> =
        dao.observeDocuments(schoolId, docType)
    suspend fun insertDocument(d: DocumentEntity): Long = dao.insertDocument(d)
    suspend fun updateDocument(d: DocumentEntity) = dao.updateDocument(d)
    suspend fun deleteDocument(d: DocumentEntity) = dao.deleteDocument(d)

    fun observeAccounting(schoolId: Long): Flow<List<AccountingEntity>> = dao.observeAccounting(schoolId)
    suspend fun insertAccounting(a: AccountingEntity): Long = dao.insertAccounting(a)
    suspend fun updateAccounting(a: AccountingEntity) = dao.updateAccounting(a)
    suspend fun deleteAccounting(a: AccountingEntity) = dao.deleteAccounting(a)

    fun observeToolMeta(): Flow<List<ToolMetaEntity>> = dao.observeToolMeta()

    suspend fun markToolOpened(toolId: String) {
        val existing = dao.getToolMeta(toolId)
        dao.upsertToolMeta(
            ToolMetaEntity(
                toolId = toolId,
                isFavorite = existing?.isFavorite ?: false,
                lastOpenedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleToolFavorite(toolId: String) {
        val existing = dao.getToolMeta(toolId)
        dao.upsertToolMeta(
            ToolMetaEntity(
                toolId = toolId,
                isFavorite = !(existing?.isFavorite ?: false),
                lastOpenedAt = existing?.lastOpenedAt ?: 0L
            )
        )
    }

    // Export entire school bundle as .raq.json
    suspend fun exportRaqJson(school: SchoolEntity): String {
        val root = JSONObject()
        root.put("format", "raqim_educational_bundle")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        root.put("school", JSONObject().apply {
            put("name", school.name)
            put("republicLine", school.republicLine)
            put("ministryLine", school.ministryLine)
            put("governorateLine", school.governorateLine)
            put("districtLine", school.districtLine)
            put("academicYear", school.academicYear)
            put("principalName", school.principalName)
            put("controlOfficerName", school.controlOfficerName)
            put("accentHex", school.accentHex)
        })

        val studentsArr = JSONArray()
        dao.getStudentsForSchool(school.id).forEach { s ->
            studentsArr.put(JSONObject().apply {
                put("oldId", s.id)
                put("fullName", s.fullName)
                put("grade", s.grade)
                put("section", s.section)
                put("seatNumber", s.seatNumber)
                put("guardianPhone", s.guardianPhone)
                put("notes", s.notes)
            })
        }
        root.put("students", studentsArr)

        val examsArr = JSONArray()
        dao.getExamsForSchool(school.id).forEach { e ->
            examsArr.put(JSONObject().apply {
                put("title", e.title)
                put("subject", e.subject)
                put("grade", e.grade)
                put("term", e.term)
                put("examDate", e.examDate)
                put("durationMinutes", e.durationMinutes)
                put("totalMarks", e.totalMarks)
                put("type", e.type)
                put("includeSeatSlip", e.includeSeatSlip)
                put("headerNotes", e.headerNotes)
                put("contentJson", e.contentJson)
            })
        }
        root.put("exams", examsArr)

        val docsArr = JSONArray()
        dao.getDocumentsForSchool(school.id).forEach { d ->
            docsArr.put(JSONObject().apply {
                put("docType", d.docType)
                put("title", d.title)
                put("subtitle", d.subtitle)
                put("recipientOrStudent", d.recipientOrStudent)
                put("refNumber", d.refNumber)
                put("docDate", d.docDate)
                put("bodyText", d.bodyText)
                put("templateStyle", d.templateStyle)
                put("accentHex", d.accentHex)
                put("extraJson", d.extraJson)
            })
        }
        root.put("documents", docsArr)

        val plansArr = JSONArray()
        dao.getLessonPlansForSchool(school.id).forEach { p ->
            plansArr.put(JSONObject().apply {
                put("planType", p.planType)
                put("subject", p.subject)
                put("grade", p.grade)
                put("title", p.title)
                put("periodOrWeek", p.periodOrWeek)
                put("objectives", p.objectives)
                put("activities", p.activities)
                put("evaluation", p.evaluation)
                put("homeworkOrNotes", p.homeworkOrNotes)
                put("isCompleted", p.isCompleted)
                put("dateLabel", p.dateLabel)
            })
        }
        root.put("plans", plansArr)

        val accArr = JSONArray()
        dao.getAccountingForSchool(school.id).forEach { a ->
            accArr.put(JSONObject().apply {
                put("entryType", a.entryType)
                put("category", a.category)
                put("title", a.title)
                put("amount", a.amount)
                put("studentName", a.studentName)
                put("dateIso", a.dateIso)
                put("notes", a.notes)
            })
        }
        root.put("accounting", accArr)

        return root.toString(2)
    }

    // Import .raq.json as a new isolated school profile
    suspend fun importRaqJson(jsonText: String): Long? {
        return try {
            val root = JSONObject(jsonText)
            val schoolObj = root.optJSONObject("school") ?: return null
            val newSchoolId = dao.insertSchool(
                SchoolEntity(
                    name = schoolObj.optString("name", "مدرسة مستوردة") + " (مستوردة)",
                    republicLine = schoolObj.optString("republicLine", "الجمهورية اليمنية"),
                    ministryLine = schoolObj.optString("ministryLine", "وزارة التربية والتعليم"),
                    governorateLine = schoolObj.optString("governorateLine", ""),
                    districtLine = schoolObj.optString("districtLine", ""),
                    academicYear = schoolObj.optString("academicYear", "2026 - 2027"),
                    principalName = schoolObj.optString("principalName", ""),
                    controlOfficerName = schoolObj.optString("controlOfficerName", ""),
                    accentHex = schoolObj.optString("accentHex", "#0F5C4D"),
                    isDefault = false
                )
            )
            root.optJSONArray("students")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertStudent(
                        StudentEntity(
                            schoolId = newSchoolId,
                            fullName = o.optString("fullName"),
                            grade = o.optString("grade", "الأول"),
                            section = o.optString("section", "أ"),
                            seatNumber = o.optString("seatNumber", ""),
                            guardianPhone = o.optString("guardianPhone", ""),
                            notes = o.optString("notes", "")
                        )
                    )
                }
            }
            root.optJSONArray("exams")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertExam(
                        ExamEntity(
                            schoolId = newSchoolId,
                            title = o.optString("title"),
                            subject = o.optString("subject"),
                            grade = o.optString("grade"),
                            term = o.optString("term"),
                            examDate = o.optString("examDate"),
                            durationMinutes = o.optInt("durationMinutes", 90),
                            totalMarks = o.optInt("totalMarks", 50),
                            type = o.optString("type", "traditional"),
                            includeSeatSlip = o.optBoolean("includeSeatSlip", true),
                            headerNotes = o.optString("headerNotes", ""),
                            contentJson = o.optString("contentJson", "[]")
                        )
                    )
                }
            }
            root.optJSONArray("documents")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertDocument(
                        DocumentEntity(
                            schoolId = newSchoolId,
                            docType = o.optString("docType", "memo"),
                            title = o.optString("title"),
                            subtitle = o.optString("subtitle"),
                            recipientOrStudent = o.optString("recipientOrStudent"),
                            refNumber = o.optString("refNumber"),
                            docDate = o.optString("docDate"),
                            bodyText = o.optString("bodyText"),
                            templateStyle = o.optString("templateStyle"),
                            accentHex = o.optString("accentHex", "#0F5C4D"),
                            extraJson = o.optString("extraJson", "{}")
                        )
                    )
                }
            }
            root.optJSONArray("plans")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertLessonPlan(
                        LessonPlanEntity(
                            schoolId = newSchoolId,
                            planType = o.optString("planType", "daily"),
                            subject = o.optString("subject"),
                            grade = o.optString("grade"),
                            title = o.optString("title"),
                            periodOrWeek = o.optString("periodOrWeek"),
                            objectives = o.optString("objectives"),
                            activities = o.optString("activities"),
                            evaluation = o.optString("evaluation"),
                            homeworkOrNotes = o.optString("homeworkOrNotes"),
                            isCompleted = o.optBoolean("isCompleted", false),
                            dateLabel = o.optString("dateLabel")
                        )
                    )
                }
            }
            root.optJSONArray("accounting")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.insertAccounting(
                        AccountingEntity(
                            schoolId = newSchoolId,
                            entryType = o.optString("entryType", "income"),
                            category = o.optString("category"),
                            title = o.optString("title"),
                            amount = o.optDouble("amount", 0.0),
                            studentName = o.optString("studentName"),
                            dateIso = o.optString("dateIso"),
                            notes = o.optString("notes")
                        )
                    )
                }
            }
            newSchoolId
        } catch (_: Exception) {
            null
        }
    }
}
