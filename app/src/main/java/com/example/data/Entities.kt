package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schools")
data class SchoolEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val republicLine: String = "الجمهورية اليمنية",
    val ministryLine: String = "وزارة التربية والتعليم",
    val governorateLine: String = "مكتب التربية م/ تعز",
    val districtLine: String = "مديرية شرعب الرونة",
    val academicYear: String = "2026 - 2027",
    val principalName: String = "أ. محمد عبد الله الهزبري",
    val controlOfficerName: String = "أ. خالد أحمد القحطاني",
    val accentHex: String = "#0F5C4D",
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: Long,
    val fullName: String,
    val grade: String,
    val section: String = "أ",
    val seatNumber: String = "",
    val guardianPhone: String = "",
    val notes: String = ""
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: Long,
    val title: String,
    val subject: String,
    val grade: String,
    val term: String = "الفصل الدراسي الأول",
    val examDate: String = "2026-12-31",
    val durationMinutes: Int = 90,
    val totalMarks: Int = 50,
    val type: String = "traditional", // "traditional" or "mcq"
    val includeSeatSlip: Boolean = true,
    val headerNotes: String = "أجب عن جميع الأسئلة التالية بخط واضح ومنظم.",
    val contentJson: String = "[]",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "monthly_grades")
data class MonthlyGradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: Long,
    val studentId: Long,
    val subject: String,
    val term: String = "الفصل الدراسي الأول",
    val m1Name: String = "المحصلة الأولى",
    val m2Name: String = "المحصلة الثانية",
    val m3Name: String = "المحصلة الثالثة",
    val m1Max: Double = 20.0,
    val m2Max: Double = 20.0,
    val m3Max: Double = 20.0,
    val m1Score: Double = 0.0,
    val m2Score: Double = 0.0,
    val m3Score: Double = 0.0,
    val finalMax: Double = 40.0,
    val finalScore: Double = 0.0
)

@Entity(tableName = "year_work")
data class YearWorkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: Long,
    val studentId: Long,
    val subject: String,
    val participation: Double = 0.0,
    val homework: Double = 0.0,
    val behavior: Double = 0.0,
    val quizzes: Double = 0.0,
    val examIntegration: Double = 0.0,
    val maxTotal: Double = 40.0
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: Long,
    val studentId: Long,
    val dateIso: String,
    val status: String = "present", // present | absent | excused | late
    val note: String = ""
)

@Entity(tableName = "lesson_plans")
data class LessonPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: Long,
    val planType: String, // "daily" | "term"
    val subject: String,
    val grade: String,
    val title: String,
    val periodOrWeek: String,
    val objectives: String = "",
    val activities: String = "",
    val evaluation: String = "",
    val homeworkOrNotes: String = "",
    val isCompleted: Boolean = false,
    val dateLabel: String = ""
)

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: Long,
    val docType: String, // "book" | "memo" | "certificate" | "id_card" | "equation"
    val title: String,
    val subtitle: String = "",
    val recipientOrStudent: String = "",
    val refNumber: String = "",
    val docDate: String = "2026-12-31",
    val bodyText: String = "",
    val templateStyle: String = "excellence",
    val accentHex: String = "#0F5C4D",
    val extraJson: String = "{}",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "accounting")
data class AccountingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: Long,
    val entryType: String, // "income" | "expense"
    val category: String,
    val title: String,
    val amount: Double,
    val studentName: String = "",
    val dateIso: String = "2026-12-31",
    val notes: String = ""
)

@Entity(tableName = "tool_meta")
data class ToolMetaEntity(
    @PrimaryKey val toolId: String,
    val isFavorite: Boolean = false,
    val lastOpenedAt: Long = 0L
)
