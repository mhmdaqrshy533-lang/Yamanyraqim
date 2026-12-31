package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import org.json.JSONArray
import org.json.JSONObject

@Database(
    entities = [
        SchoolEntity::class,
        StudentEntity::class,
        ExamEntity::class,
        MonthlyGradeEntity::class,
        YearWorkEntity::class,
        AttendanceEntity::class,
        LessonPlanEntity::class,
        DocumentEntity::class,
        AccountingEntity::class,
        ToolMetaEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RaqimDatabase : RoomDatabase() {
    abstract fun raqimDao(): RaqimDao

    companion object {
        @Volatile
        private var INSTANCE: RaqimDatabase? = null

        fun getInstance(context: Context): RaqimDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RaqimDatabase::class.java,
                    "raqim_educational_db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object SeedData {
    suspend fun ensureSeeded(dao: RaqimDao) {
        if (dao.countSchools() > 0) return

        // Default School: مدرسة اليرموك النموذجية — تعز / شرعب الرونة
        val yarmoukId = dao.insertSchool(
            SchoolEntity(
                name = "مدرسة اليرموك النموذجية",
                republicLine = "الجمهورية اليمنية",
                ministryLine = "وزارة التربية والتعليم",
                governorateLine = "مكتب التربية م/ تعز",
                districtLine = "مديرية شرعب الرونة",
                academicYear = "2026 - 2027",
                principalName = "أ. محمد عبد الله الهزبري",
                controlOfficerName = "أ. خالد أحمد القحطاني",
                accentHex = "#0F5C4D",
                isDefault = true
            )
        )

        // Secondary example school in «مدارس أخرى»
        val alnoorId = dao.insertSchool(
            SchoolEntity(
                name = "مدرسة النور الأساسية والثانوية",
                republicLine = "الجمهورية اليمنية",
                ministryLine = "وزارة التربية والتعليم",
                governorateLine = "مكتب التربية م/ تعز",
                districtLine = "مديرية المظفر",
                academicYear = "2026 - 2027",
                principalName = "أ. عبد الرحمن سعيد",
                controlOfficerName = "أ. نبيل علي مرشد",
                accentHex = "#1E3A5F",
                isDefault = false
            )
        )

        // Students for مدرسة اليرموك النموذجية
        val yarmoukStudents = listOf(
            StudentEntity(schoolId = yarmoukId, fullName = "أحمد محمد علي الشرعبي", grade = "التاسع", section = "أ", seatNumber = "1001", guardianPhone = "771234561", notes = "متفوق"),
            StudentEntity(schoolId = yarmoukId, fullName = "عمر خالد سعيد الهزبري", grade = "التاسع", section = "أ", seatNumber = "1002", guardianPhone = "771234562", notes = "ملتزم"),
            StudentEntity(schoolId = yarmoukId, fullName = "فاطمة عبد الله يحيى المقطري", grade = "التاسع", section = "أ", seatNumber = "1003", guardianPhone = "771234563", notes = "متميزة في الرياضيات"),
            StudentEntity(schoolId = yarmoukId, fullName = "سارة حسن إبراهيم الصبري", grade = "التاسع", section = "أ", seatNumber = "1004", guardianPhone = "771234564"),
            StudentEntity(schoolId = yarmoukId, fullName = "يوسف طارق قاسم الحميري", grade = "التاسع", section = "ب", seatNumber = "1005", guardianPhone = "771234565"),
            StudentEntity(schoolId = yarmoukId, fullName = "مريم ناصر صالح العريقي", grade = "التاسع", section = "ب", seatNumber = "1006", guardianPhone = "771234566"),
            StudentEntity(schoolId = yarmoukId, fullName = "إبراهيم فهد عبده الذبحاني", grade = "الثامن", section = "أ", seatNumber = "2001", guardianPhone = "772345671"),
            StudentEntity(schoolId = yarmoukId, fullName = "آية جمال أمين الحاج", grade = "الثامن", section = "أ", seatNumber = "2002", guardianPhone = "772345672")
        )
        val studentIds = yarmoukStudents.map { dao.insertStudent(it) }

        // Seed 2 students for second school to verify isolation
        dao.insertStudent(StudentEntity(schoolId = alnoorId, fullName = "بلال ماجد سيف القدسي", grade = "العاشر", section = "أ", seatNumber = "3001", guardianPhone = "773001122"))
        dao.insertStudent(StudentEntity(schoolId = alnoorId, fullName = "رغد وليد حسن الأصبحي", grade = "العاشر", section = "أ", seatNumber = "3002", guardianPhone = "773001133"))

        // Monthly Grades for مدرسة اليرموك
        val scoreTuples = listOf(
            listOf(19.0, 20.0, 18.5, 38.0),
            listOf(17.5, 18.0, 19.0, 35.0),
            listOf(20.0, 19.5, 20.0, 39.5),
            listOf(16.0, 17.5, 18.0, 33.0),
            listOf(14.0, 15.5, 16.0, 28.0),
            listOf(18.5, 19.0, 18.0, 36.5),
            listOf(15.0, 14.5, 16.0, 29.0),
            listOf(19.0, 18.5, 19.5, 37.0)
        )
        studentIds.forEachIndexed { idx, sId ->
            val t = scoreTuples[idx]
            dao.insertMonthlyGrade(
                MonthlyGradeEntity(
                    schoolId = yarmoukId,
                    studentId = sId,
                    subject = "الرياضيات",
                    term = "الفصل الدراسي الأول",
                    m1Score = t[0], m2Score = t[1], m3Score = t[2], finalScore = t[3]
                )
            )
            dao.insertYearWork(
                YearWorkEntity(
                    schoolId = yarmoukId,
                    studentId = sId,
                    subject = "الرياضيات",
                    participation = (t[0] / 2.0).coerceAtMost(10.0),
                    homework = (t[1] / 2.0).coerceAtMost(10.0),
                    behavior = 9.0,
                    quizzes = (t[2] / 2.0).coerceAtMost(10.0),
                    examIntegration = t[3]
                )
            )
            dao.insertAttendance(
                AttendanceEntity(
                    schoolId = yarmoukId,
                    studentId = sId,
                    dateIso = "2026-12-31",
                    status = when (idx) {
                        4 -> "absent"
                        6 -> "late"
                        else -> "present"
                    }
                )
            )
        }

        // Traditional Exam template
        val tradQuestions = JSONArray().apply {
            put(JSONObject().put("text", "السؤال الأول: عرّف كلاً من (المجموعة المنتهية، المعادلة الخطية، النظير الجمعي).").put("marks", 15).put("kind", "مقالي / تعاريف"))
            put(JSONObject().put("text", "السؤال الثاني: أوجد ناتج الحل للمعادلة التالية: ٣س + ٧ = ٢٢ موضحاً الخطوات.").put("marks", 15).put("kind", "مسألة حسابية"))
            put(JSONObject().put("text", "السؤال الثالث: أكمل الفراغات بما يناسبها علمياً:\nأ) مجموع زوايا المثلث يساوي ..........\nب) مساحة المستطيل = الطول × ..........").put("marks", 10).put("kind", "إكمال فراغات"))
            put(JSONObject().put("text", "السؤال الرابع: مثلث قائم الزاوية طولا ضلعي القائمة فيه ٣ سم و ٤ سم، احسب طول الوتر.").put("marks", 10).put("kind", "هندسة"))
        }
        dao.insertExam(
            ExamEntity(
                schoolId = yarmoukId,
                title = "اختبار نهاية الفصل الدراسي الأول — رياضيات",
                subject = "الرياضيات",
                grade = "التاسع",
                term = "الفصل الدراسي الأول",
                examDate = "2026-12-31",
                durationMinutes = 90,
                totalMarks = 50,
                type = "traditional",
                includeSeatSlip = true,
                contentJson = tradQuestions.toString()
            )
        )

        // MCQ Automation Exam template
        val mcqQuestions = JSONArray().apply {
            put(JSONObject().put("q", "ما هي قيمة ٣² + ٤² ؟").put("type", "mcq").put("a", "25").put("b", "14").put("c", "12").put("d", "49").put("correct", "a").put("marks", 10))
            put(JSONObject().put("q", "مجموع زوايا الشكل الرباعي يساوي 360 درجة.").put("type", "tf").put("a", "صح").put("b", "خطأ").put("c", "").put("d", "").put("correct", "a").put("marks", 5))
            put(JSONObject().put("q", "العنصر المحايد للضرب هو:").put("type", "mcq").put("a", "الصفر").put("b", "الواحد").put("c", "الاثنان").put("d", "سالب واحد").put("correct", "b").put("marks", 10))
            put(JSONObject().put("q", "العدد الأولي الوحيد الزوجي هو العدد 2.").put("type", "tf").put("a", "صح").put("b", "خطأ").put("c", "").put("d", "").put("correct", "a").put("marks", 5))
        }
        dao.insertExam(
            ExamEntity(
                schoolId = yarmoukId,
                title = "نموذج أتمتة الفصل الأول — رياضيات",
                subject = "الرياضيات",
                grade = "التاسع",
                term = "الفصل الدراسي الأول",
                examDate = "2026-12-31",
                durationMinutes = 60,
                totalMarks = 30,
                type = "mcq",
                includeSeatSlip = true,
                contentJson = mcqQuestions.toString()
            )
        )

        // Daily & Term Lesson Plans
        dao.insertLessonPlan(
            LessonPlanEntity(
                schoolId = yarmoukId,
                planType = "daily",
                subject = "الرياضيات",
                grade = "التاسع",
                title = "حل المعادلات الخطية بمتغير واحد",
                periodOrWeek = "الحصة الثانية",
                objectives = "١) أن يعرّف الطالب المعادلة الخطية.\n٢) أن يجد مجموعة الحل بدقة.",
                activities = "تمهيد على السبورة + عمل ثنائي لحل ٣ أمثلة تطبيقية.",
                evaluation = "حل المسألة (٢س - ٥ = ١١) في دفتر الحصة.",
                homeworkOrNotes = "حل التمارين ١ و ٢ و ٤ صفحة ٤٢.",
                isCompleted = true,
                dateLabel = "الأربعاء 2026/12/31"
            )
        )
        dao.insertLessonPlan(
            LessonPlanEntity(
                schoolId = yarmoukId,
                planType = "term",
                subject = "الرياضيات",
                grade = "التاسع",
                title = "الوحدة الأولى: المجموعات والعلاقات",
                periodOrWeek = "الأسبوع الأول والثاني",
                objectives = "تمييز المجموعات والعمليات عليها (التقاطع والاتحاد).",
                activities = "أوراق عمل وتمثيل أشكال فن.",
                evaluation = "اختبار قصير ١٠ درجات.",
                isCompleted = true,
                dateLabel = "سبتمبر 2026"
            )
        )
        dao.insertLessonPlan(
            LessonPlanEntity(
                schoolId = yarmoukId,
                planType = "term",
                subject = "الرياضيات",
                grade = "التاسع",
                title = "الوحدة الثانية: التحليل والمقادير الجبرية",
                periodOrWeek = "الأسبوع الثالث والرابع",
                objectives = "إخراج العامل المشترك وتحليل الفرق بين مربعين.",
                activities = "تدريبات جماعية ومناقشة الأخطاء الشائعة.",
                evaluation = "تطبيق صفي ومحصلة أولى.",
                isCompleted = false,
                dateLabel = "أكتوبر 2026"
            )
        )

        // Documents (Memo, Certificate, Booklet, Equation sheet)
        dao.insertDocument(
            DocumentEntity(
                schoolId = yarmoukId,
                docType = "memo",
                title = "إشعار اجتماع مجلس الآباء والمعلمين",
                subtitle = "دعوة حضور رسمية",
                recipientOrStudent = "الإخوة أولياء أمور الطلاب المحترمين",
                refNumber = "١٤٤٨/١٢",
                docDate = "2026-12-31",
                bodyText = "تهديكم إدارة مدرسة اليرموك النموذجية أطيب التحايا، وتتشرف بدعوتكم لحضور الاجتماع الدوري لمجلس الآباء والمعلمين لمناقشة نتائج المحصلات الشهرية وخطط التحسين للعام الدراسي الحالي، وذلك يوم السبت الساعة التاسعة صباحاً في ساحة المدرسة.\nحضوركم دعمٌ لمسيرة أبنائنا التعليمية.",
                templateStyle = "official"
            )
        )
        dao.insertDocument(
            DocumentEntity(
                schoolId = yarmoukId,
                docType = "certificate",
                title = "شهادة شكر وتقدير وتفوق",
                subtitle = "لوحة الشرف المدرسية",
                recipientOrStudent = "فاطمة عبد الله يحيى المقطري",
                refNumber = "ت/٢٠٢٦/٠١",
                docDate = "2026-12-31",
                bodyText = "تسر إدارة مدرسة اليرموك النموذجية أن تمنح الطالبة المتفوقة هذه الشهادة تقديراً لتميزها العلمي والتزامها الأخلاقي وحصولها على المركز الأول في الفصل الدراسي الأول بمعدل ممتاز.",
                templateStyle = "excellence"
            )
        )
        dao.insertDocument(
            DocumentEntity(
                schoolId = yarmoukId,
                docType = "book",
                title = "ملزمة المراجعة الشاملة في الرياضيات",
                subtitle = "الصف التاسع الأساسي",
                recipientOrStudent = "إعداد قسم الرياضيات",
                docDate = "2026-12-31",
                bodyText = "الفصل الأول: ملخص القوانين الأساسية\n- قانون فيثاغورس: أ² + ب² = ج²\n- الفرق بين مربعين: س² - ص² = (س - ص)(س + ص)\n\nالفصل الثاني: نماذج تدريبية محلولة مع أسئلة الوزارة للأعوام السابقة."
            )
        )
        dao.insertDocument(
            DocumentEntity(
                schoolId = yarmoukId,
                docType = "equation",
                title = "نظرية فيثاغورس والمعادلة التربيعية",
                subtitle = "ورقة عمل هندسية",
                bodyText = "س = (-ب ± √(ب² - 4أج)) ÷ 2أ\nج² = أ² + ب²",
                extraJson = JSONObject().put("shape", "right_triangle").put("labelA", "أ = 3 سم").put("labelB", "ب = 4 سم").put("labelC", "ج = 5 سم").toString()
            )
        )

        // Accounting sample entries
        dao.insertAccounting(AccountingEntity(schoolId = yarmoukId, entryType = "income", category = "رسوم دراسية", title = "قسط دراسي — أحمد الشرعبي", amount = 25000.0, studentName = "أحمد محمد علي الشرعبي", dateIso = "2026-12-28"))
        dao.insertAccounting(AccountingEntity(schoolId = yarmoukId, entryType = "income", category = "مقصف وكتب", title = "إيراد ملازم ومطبوعات الفصل الأول", amount = 18500.0, dateIso = "2026-12-29"))
        dao.insertAccounting(AccountingEntity(schoolId = yarmoukId, entryType = "expense", category = "قرطاسية وطباعة", title = "شراء أحبار وورق تصوير A4 للكنترول", amount = 12000.0, dateIso = "2026-12-30"))
        dao.insertAccounting(AccountingEntity(schoolId = yarmoukId, entryType = "expense", category = "صيانة ومرافق", title = "صيانة سبورات وإضاءة الفصول", amount = 8500.0, dateIso = "2026-12-31"))

        // Favorite & recent defaults
        dao.upsertToolMeta(ToolMetaEntity("traditional_exam", isFavorite = true, lastOpenedAt = System.currentTimeMillis()))
        dao.upsertToolMeta(ToolMetaEntity("mcq_exam", isFavorite = true, lastOpenedAt = System.currentTimeMillis() - 1000))
        dao.upsertToolMeta(ToolMetaEntity("students_db", isFavorite = true, lastOpenedAt = System.currentTimeMillis() - 2000))
        dao.upsertToolMeta(ToolMetaEntity("monthly_grades", isFavorite = true, lastOpenedAt = System.currentTimeMillis() - 3000))
        dao.upsertToolMeta(ToolMetaEntity("results_sheet", isFavorite = false, lastOpenedAt = System.currentTimeMillis() - 4000))
    }
}
