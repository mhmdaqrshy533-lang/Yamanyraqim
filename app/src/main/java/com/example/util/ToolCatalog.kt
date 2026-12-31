package com.example.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolCategory(val label: String) {
    ALL("الكل"),
    EXAMS("الامتحانات"),
    GRADES("الرصد والدرجات"),
    PLANNING("التخطيط"),
    DOCS("الوثائق"),
    FINANCE("المالية")
}

data class RaqimTool(
    val id: String,
    val number: Int,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val category: ToolCategory,
    val icon: ImageVector,
    val accent: Color,
    val badge: String? = null
)

object ToolCatalog {
    val allTools: List<RaqimTool> = listOf(
        RaqimTool(
            id = "traditional_exam",
            number = 1,
            title = "محرر الامتحانات التقليدية",
            shortTitle = "الامتحانات التقليدية",
            subtitle = "صفحات متعددة، قسيمة رقم الجلوس، وتكرار العام السابق",
            category = ToolCategory.EXAMS,
            icon = Icons.Rounded.HistoryEdu,
            accent = Color(0xFFD4AF37),
            badge = "جاهزية عالية"
        ),
        RaqimTool(
            id = "mcq_exam",
            number = 2,
            title = "محرر امتحانات الأتمتة",
            shortTitle = "امتحانات الأتمتة",
            subtitle = "اختيار من متعدد وصح/خطأ مع توليد نموذج أ/ب ومفتاح الحل",
            category = ToolCategory.EXAMS,
            icon = Icons.Rounded.Quiz,
            accent = Color(0xFF14B8A6),
            badge = "نموذج أ/ب"
        ),
        RaqimTool(
            id = "equations_geo",
            number = 3,
            title = "المعادلات والرسوم الهندسية",
            shortTitle = "المعادلات والهندسة",
            subtitle = "صياغة المعادلات الرياضية ورسم الأشكال الهندسية",
            category = ToolCategory.EXAMS,
            icon = Icons.Rounded.Functions,
            accent = Color(0xFF38BDF8)
        ),
        RaqimTool(
            id = "daily_plan",
            number = 4,
            title = "دفتر الخطة اليومية للمعلم",
            shortTitle = "الخطة اليومية",
            subtitle = "الأهداف والأنشطة والتقويم والواجب لكل حصة",
            category = ToolCategory.PLANNING,
            icon = Icons.Rounded.Today,
            accent = Color(0xFF34D399)
        ),
        RaqimTool(
            id = "term_plan",
            number = 5,
            title = "دفتر الخطة الفصلية",
            shortTitle = "الخطة الفصلية",
            subtitle = "توزيع المنهج على الأسابيع وتتبع نسبة الإنجاز",
            category = ToolCategory.PLANNING,
            icon = Icons.Rounded.CalendarMonth,
            accent = Color(0xFF2DD4BF)
        ),
        RaqimTool(
            id = "monthly_grades",
            number = 6,
            title = "سجلات المحصلات الشهرية",
            shortTitle = "المحصلات الشهرية",
            subtitle = "الأول والثاني والثالث، الدرجات العظمى، والخلاصة التلقائية",
            category = ToolCategory.GRADES,
            icon = Icons.Rounded.TableChart,
            accent = Color(0xFFFBBF24),
            badge = "مرتبط بالطلاب"
        ),
        RaqimTool(
            id = "year_work",
            number = 7,
            title = "دفتر أعمال السنة",
            shortTitle = "أعمال السنة",
            subtitle = "تقييم مستمر (مشاركة، واجبات، سلوك) مدمج مع الاختبار",
            category = ToolCategory.GRADES,
            icon = Icons.Rounded.FactCheck,
            accent = Color(0xFFFB923C)
        ),
        RaqimTool(
            id = "attendance",
            number = 8,
            title = "سجلات حضور وغياب الطلاب",
            shortTitle = "الحضور والغياب",
            subtitle = "رصد يومي سريع وإحصاءات الانضباط والنسب",
            category = ToolCategory.GRADES,
            icon = Icons.Rounded.Checklist,
            accent = Color(0xFF4ADE80)
        ),
        RaqimTool(
            id = "students_db",
            number = 9,
            title = "قاعدة بيانات الطلاب",
            shortTitle = "بيانات الطلاب",
            subtitle = "مصدر الحقيقة المشترك، أرقام الجلوس واستيراد CSV",
            category = ToolCategory.GRADES,
            icon = Icons.Rounded.Groups,
            accent = Color(0xFF60A5FA),
            badge = "المرجع المشترك"
        ),
        RaqimTool(
            id = "results_sheet",
            number = 10,
            title = "مولد كشوفات وسجلات النتائج",
            shortTitle = "كشوفات النتائج",
            subtitle = "تجميع المحصلات والنهائي، الترتيب والمعدلات للاعتماد",
            category = ToolCategory.GRADES,
            icon = Icons.Rounded.School,
            accent = Color(0xFFEBD07A),
            badge = "للكونترول"
        ),
        RaqimTool(
            id = "id_cards",
            number = 11,
            title = "محرر البطاقات المدرسية",
            shortTitle = "البطاقات المدرسية",
            subtitle = "بطاقات تعريفية وبطاقات أرقام الجلوس الجاهزة للطباعة",
            category = ToolCategory.DOCS,
            icon = Icons.Rounded.Badge,
            accent = Color(0xFF38BDF8)
        ),
        RaqimTool(
            id = "certificates",
            number = 12,
            title = "محرر الشهادات التقديرية والمدرسية",
            shortTitle = "الشهادات التقديرية",
            subtitle = "قوالب نجاح وتفوق وتكريم بإطار ذهبي فخم",
            category = ToolCategory.DOCS,
            icon = Icons.Rounded.WorkspacePremium,
            accent = Color(0xFFD4AF37)
        ),
        RaqimTool(
            id = "books_research",
            number = 13,
            title = "محرر الكتب والبحوث",
            shortTitle = "الكتب والبحوث",
            subtitle = "إعداد الملازم والملخصات والبحوث التربوية المنظمة",
            category = ToolCategory.DOCS,
            icon = Icons.Rounded.MenuBook,
            accent = Color(0xFFA78BFA)
        ),
        RaqimTool(
            id = "official_docs",
            number = 14,
            title = "محرر المذكرات والوثائق الرسمية",
            shortTitle = "المذكرات الرسمية",
            subtitle = "مخاطبات إدارية ودعوات أولياء الأمور بترويسة رسمية",
            category = ToolCategory.DOCS,
            icon = Icons.Rounded.Description,
            accent = Color(0xFF94A3B8)
        ),
        RaqimTool(
            id = "accounting",
            number = 15,
            title = "النظام المحاسبي المدرسي المبسط",
            shortTitle = "المحاسبة المدرسية",
            subtitle = "إدارة الرسوم والمصروفات وصافي الأرصدة مع كشف PDF",
            category = ToolCategory.FINANCE,
            icon = Icons.Rounded.AccountBalanceWallet,
            accent = Color(0xFF10B981)
        )
    )

    fun findById(id: String): RaqimTool? = allTools.firstOrNull { it.id == id }
}
