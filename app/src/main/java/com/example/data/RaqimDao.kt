package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RaqimDao {
    // Schools
    @Query("SELECT * FROM schools ORDER BY isDefault DESC, id ASC")
    fun observeSchools(): Flow<List<SchoolEntity>>

    @Query("SELECT * FROM schools ORDER BY isDefault DESC, id ASC")
    suspend fun getAllSchools(): List<SchoolEntity>

    @Query("SELECT COUNT(*) FROM schools")
    suspend fun countSchools(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchool(school: SchoolEntity): Long

    @Update
    suspend fun updateSchool(school: SchoolEntity)

    @Delete
    suspend fun deleteSchool(school: SchoolEntity)

    // Students
    @Query("SELECT * FROM students WHERE schoolId = :schoolId ORDER BY grade ASC, section ASC, seatNumber ASC, fullName ASC")
    fun observeStudents(schoolId: Long): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE schoolId = :schoolId")
    suspend fun getStudentsForSchool(schoolId: Long): List<StudentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<StudentEntity>)

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("DELETE FROM students WHERE schoolId = :schoolId")
    suspend fun deleteStudentsForSchool(schoolId: Long)

    // Exams
    @Query("SELECT * FROM exams WHERE schoolId = :schoolId AND type = :type ORDER BY updatedAt DESC")
    fun observeExams(schoolId: Long, type: String): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE schoolId = :schoolId")
    suspend fun getExamsForSchool(schoolId: Long): List<ExamEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: ExamEntity): Long

    @Update
    suspend fun updateExam(exam: ExamEntity)

    @Delete
    suspend fun deleteExam(exam: ExamEntity)

    // Monthly Grades
    @Query("SELECT * FROM monthly_grades WHERE schoolId = :schoolId ORDER BY subject ASC, id ASC")
    fun observeMonthlyGrades(schoolId: Long): Flow<List<MonthlyGradeEntity>>

    @Query("SELECT * FROM monthly_grades WHERE schoolId = :schoolId")
    suspend fun getMonthlyGradesForSchool(schoolId: Long): List<MonthlyGradeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonthlyGrade(grade: MonthlyGradeEntity): Long

    @Update
    suspend fun updateMonthlyGrade(grade: MonthlyGradeEntity)

    @Delete
    suspend fun deleteMonthlyGrade(grade: MonthlyGradeEntity)

    // Year Work
    @Query("SELECT * FROM year_work WHERE schoolId = :schoolId ORDER BY subject ASC, id ASC")
    fun observeYearWork(schoolId: Long): Flow<List<YearWorkEntity>>

    @Query("SELECT * FROM year_work WHERE schoolId = :schoolId")
    suspend fun getYearWorkForSchool(schoolId: Long): List<YearWorkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertYearWork(work: YearWorkEntity): Long

    @Update
    suspend fun updateYearWork(work: YearWorkEntity)

    @Delete
    suspend fun deleteYearWork(work: YearWorkEntity)

    // Attendance
    @Query("SELECT * FROM attendance WHERE schoolId = :schoolId ORDER BY dateIso DESC, id DESC")
    fun observeAttendance(schoolId: Long): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE schoolId = :schoolId")
    suspend fun getAttendanceForSchool(schoolId: Long): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(item: AttendanceEntity): Long

    @Query("DELETE FROM attendance WHERE schoolId = :schoolId AND studentId = :studentId AND dateIso = :dateIso")
    suspend fun clearAttendanceForDate(schoolId: Long, studentId: Long, dateIso: String)

    // Lesson Plans
    @Query("SELECT * FROM lesson_plans WHERE schoolId = :schoolId AND planType = :planType ORDER BY id ASC")
    fun observeLessonPlans(schoolId: Long, planType: String): Flow<List<LessonPlanEntity>>

    @Query("SELECT * FROM lesson_plans WHERE schoolId = :schoolId")
    suspend fun getLessonPlansForSchool(schoolId: Long): List<LessonPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonPlan(plan: LessonPlanEntity): Long

    @Update
    suspend fun updateLessonPlan(plan: LessonPlanEntity)

    @Delete
    suspend fun deleteLessonPlan(plan: LessonPlanEntity)

    // Documents
    @Query("SELECT * FROM documents WHERE schoolId = :schoolId AND docType = :docType ORDER BY updatedAt DESC")
    fun observeDocuments(schoolId: Long, docType: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE schoolId = :schoolId")
    suspend fun getDocumentsForSchool(schoolId: Long): List<DocumentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity): Long

    @Update
    suspend fun updateDocument(doc: DocumentEntity)

    @Delete
    suspend fun deleteDocument(doc: DocumentEntity)

    // Accounting
    @Query("SELECT * FROM accounting WHERE schoolId = :schoolId ORDER BY dateIso DESC, id DESC")
    fun observeAccounting(schoolId: Long): Flow<List<AccountingEntity>>

    @Query("SELECT * FROM accounting WHERE schoolId = :schoolId")
    suspend fun getAccountingForSchool(schoolId: Long): List<AccountingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounting(entry: AccountingEntity): Long

    @Update
    suspend fun updateAccounting(entry: AccountingEntity)

    @Delete
    suspend fun deleteAccounting(entry: AccountingEntity)

    // Tool metadata (favorites & recent)
    @Query("SELECT * FROM tool_meta")
    fun observeToolMeta(): Flow<List<ToolMetaEntity>>

    @Query("SELECT * FROM tool_meta WHERE toolId = :toolId")
    suspend fun getToolMeta(toolId: String): ToolMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertToolMeta(meta: ToolMetaEntity)
}
