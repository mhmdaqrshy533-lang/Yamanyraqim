package com.example.ui.screens.tools

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

data class ExamStudioTheme(
    val id: String,
    val number: Int,
    val label: String,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val bgLight: Color,
    val pageBg: Color,
    val gradStart: Color,
    val gradEnd: Color,
    val qHeaderBg: Color,
    val qHeaderColor: Color,
    val qRadiusDp: Float,
    val qTopStartRadiusDp: Float = qRadiusDp,
    val qTopEndRadiusDp: Float = qRadiusDp,
    val qBottomStartRadiusDp: Float = qRadiusDp,
    val qBottomEndRadiusDp: Float = qRadiusDp,
    val qBorderWidthDp: Float,
    val qBorderColor: Color,
    val qHeaderBorderRightDp: Float,
    val qHeaderBorderRightColor: Color,
    val qHeaderBorderBottomDp: Float,
    val qHeaderBorderBottomColor: Color,
    val bubbleCornerPercent: Int,
    val titleRadiusDp: Float,
    val titleTopStartDp: Float = titleRadiusDp,
    val titleTopEndDp: Float = titleRadiusDp,
    val titleBottomStartDp: Float = titleRadiusDp,
    val titleBottomEndDp: Float = titleRadiusDp,
    val isDoubleBorder: Boolean = false,
    val isDashedHeaderBottom: Boolean = false
)

object ExamStudioThemes {
    val royal = ExamStudioTheme(
        id = "royal", number = 1, label = "1. الملكي الكلاسيكي (كحلي + ذهبي)",
        primary = Color(0xFF0F172A), secondary = Color(0xFF0D47A1), accent = Color(0xFFFFB300),
        bgLight = Color(0xFFF1F5F9), pageBg = Color(0xFFFFFFFF),
        gradStart = Color(0xFF0F172A), gradEnd = Color(0xFF0D47A1),
        qHeaderBg = Color(0xFF0F172A), qHeaderColor = Color(0xFFFFFFFF),
        qRadiusDp = 6f, qBorderWidthDp = 1.2f, qBorderColor = Color(0xFF334155),
        qHeaderBorderRightDp = 5f, qHeaderBorderRightColor = Color(0xFFFFB300),
        qHeaderBorderBottomDp = 0f, qHeaderBorderBottomColor = Color.Transparent,
        bubbleCornerPercent = 50, titleRadiusDp = 6f
    )

    val emerald = ExamStudioTheme(
        id = "emerald", number = 2, label = "2. الزمردي الأكاديمي (أخضر + نحاسي)",
        primary = Color(0xFF064E3B), secondary = Color(0xFF047857), accent = Color(0xFFD97706),
        bgLight = Color(0xFFECFDF5), pageBg = Color(0xFFFFFFFF),
        gradStart = Color(0xFF064E3B), gradEnd = Color(0xFF10B981),
        qHeaderBg = Color(0xFFD1FAE5), qHeaderColor = Color(0xFF064E3B),
        qRadiusDp = 12f, qBorderWidthDp = 1.5f, qBorderColor = Color(0xFF065F46),
        qHeaderBorderRightDp = 8f, qHeaderBorderRightColor = Color(0xFFD97706),
        qHeaderBorderBottomDp = 1f, qHeaderBorderBottomColor = Color(0xFF064E3B),
        bubbleCornerPercent = 30, titleRadiusDp = 20f
    )

    val crimson = ExamStudioTheme(
        id = "crimson", number = 3, label = "3. العنابي الرسمي (خمري + ذهبي)",
        primary = Color(0xFF7F1D1D), secondary = Color(0xFF991B1B), accent = Color(0xFFCA8A04),
        bgLight = Color(0xFFFEF2F2), pageBg = Color(0xFFFFFFFF),
        gradStart = Color(0xFF450A0A), gradEnd = Color(0xFF991B1B),
        qHeaderBg = Color(0xFF7F1D1D), qHeaderColor = Color(0xFFFFFFFF),
        qRadiusDp = 0f, qBorderWidthDp = 1.5f, qBorderColor = Color(0xFF7F1D1D),
        qHeaderBorderRightDp = 0f, qHeaderBorderRightColor = Color.Transparent,
        qHeaderBorderBottomDp = 3f, qHeaderBorderBottomColor = Color(0xFFCA8A04),
        bubbleCornerPercent = 22, titleRadiusDp = 0f
    )

    val cyber = ExamStudioTheme(
        id = "cyber", number = 4, label = "4. السايبر المستقبلي (أسود + نيون سماوي)",
        primary = Color(0xFF09090B), secondary = Color(0xFF0891B2), accent = Color(0xFF06B6D4),
        bgLight = Color(0xFFECFEFF), pageBg = Color(0xFFFFFFFF),
        gradStart = Color(0xFF09090B), gradEnd = Color(0xFF164E63),
        qHeaderBg = Color(0xFF18181B), qHeaderColor = Color(0xFF22D3EE),
        qRadiusDp = 2f, qBorderWidthDp = 2f, qBorderColor = Color(0xFF09090B),
        qHeaderBorderRightDp = 9f, qHeaderBorderRightColor = Color(0xFF06B6D4),
        qHeaderBorderBottomDp = 1f, qHeaderBorderBottomColor = Color(0xFF06B6D4),
        bubbleCornerPercent = 0, titleRadiusDp = 2f
    )

    val imperial = ExamStudioTheme(
        id = "imperial", number = 5, label = "5. البنفسجي الإمبراطوري (مخملي ناعم)",
        primary = Color(0xFF3B0764), secondary = Color(0xFF6B21A8), accent = Color(0xFFC084FC),
        bgLight = Color(0xFFFAF5FF), pageBg = Color(0xFFFFFFFF),
        gradStart = Color(0xFF3B0764), gradEnd = Color(0xFF7E22CE),
        qHeaderBg = Color(0xFFF3E8FF), qHeaderColor = Color(0xFF3B0764),
        qRadiusDp = 10f, qBorderWidthDp = 1.5f, qBorderColor = Color(0xFF7E22CE),
        qHeaderBorderRightDp = 0f, qHeaderBorderRightColor = Color.Transparent,
        qHeaderBorderBottomDp = 2f, qHeaderBorderBottomColor = Color(0xFF3B0764),
        bubbleCornerPercent = 50, titleRadiusDp = 12f,
        isDashedHeaderBottom = true
    )

    val teal = ExamStudioTheme(
        id = "teal", number = 6, label = "6. الفيروزي البحري (زوايا متقاطعة)",
        primary = Color(0xFF134E4A), secondary = Color(0xFF0F766E), accent = Color(0xFF14B8A6),
        bgLight = Color(0xFFF0FDFA), pageBg = Color(0xFFFFFFFF),
        gradStart = Color(0xFF115E59), gradEnd = Color(0xFF0D9488),
        qHeaderBg = Color(0xFF134E4A), qHeaderColor = Color(0xFFFFFFFF),
        qRadiusDp = 12f, qTopStartRadiusDp = 14f, qTopEndRadiusDp = 2f,
        qBottomStartRadiusDp = 2f, qBottomEndRadiusDp = 14f,
        qBorderWidthDp = 1.5f, qBorderColor = Color(0xFF0F766E),
        qHeaderBorderRightDp = 6f, qHeaderBorderRightColor = Color(0xFF14B8A6),
        qHeaderBorderBottomDp = 0f, qHeaderBorderBottomColor = Color.Transparent,
        bubbleCornerPercent = 50, titleRadiusDp = 12f,
        titleTopStartDp = 14f, titleTopEndDp = 2f, titleBottomStartDp = 2f, titleBottomEndDp = 14f
    )

    val bronze = ExamStudioTheme(
        id = "bronze", number = 7, label = "7. النحاسي الكلاسيكي (طابع مخطوطة)",
        primary = Color(0xFF451A03), secondary = Color(0xFF78350F), accent = Color(0xFFB45309),
        bgLight = Color(0xFFFFFBEB), pageBg = Color(0xFFFFFDF7),
        gradStart = Color(0xFF451A03), gradEnd = Color(0xFF92400E),
        qHeaderBg = Color(0xFFFEF3C7), qHeaderColor = Color(0xFF451A03),
        qRadiusDp = 4f, qBorderWidthDp = 1.6f, qBorderColor = Color(0xFF78350F),
        qHeaderBorderRightDp = 4f, qHeaderBorderRightColor = Color(0xFFB45309),
        qHeaderBorderBottomDp = 2f, qHeaderBorderBottomColor = Color(0xFF78350F),
        bubbleCornerPercent = 50, titleRadiusDp = 4f,
        isDoubleBorder = true
    )

    val graphite = ExamStudioTheme(
        id = "graphite", number = 8, label = "8. القرافيت المطفي (أفضل للأبيض والأسود)",
        primary = Color(0xFF111827), secondary = Color(0xFF374151), accent = Color(0xFF000000),
        bgLight = Color(0xFFF3F4F6), pageBg = Color(0xFFFFFFFF),
        gradStart = Color(0xFF111827), gradEnd = Color(0xFF374151),
        qHeaderBg = Color(0xFFE5E7EB), qHeaderColor = Color(0xFF000000),
        qRadiusDp = 0f, qBorderWidthDp = 2f, qBorderColor = Color(0xFF000000),
        qHeaderBorderRightDp = 8f, qHeaderBorderRightColor = Color(0xFF000000),
        qHeaderBorderBottomDp = 1.5f, qHeaderBorderBottomColor = Color(0xFF000000),
        bubbleCornerPercent = 50, titleRadiusDp = 0f
    )

    val sunset = ExamStudioTheme(
        id = "sunset", number = 9, label = "9. الغروب الهندسي (برتقالي + كحلي)",
        primary = Color(0xFF1E293B), secondary = Color(0xFFC2410C), accent = Color(0xFFEA580C),
        bgLight = Color(0xFFFFF7ED), pageBg = Color(0xFFFFFFFF),
        gradStart = Color(0xFF1E293B), gradEnd = Color(0xFFC2410C),
        qHeaderBg = Color(0xFF1E293B), qHeaderColor = Color(0xFFFFEDD5),
        qRadiusDp = 8f, qBorderWidthDp = 1.5f, qBorderColor = Color(0xFF1E293B),
        qHeaderBorderRightDp = 6f, qHeaderBorderRightColor = Color(0xFFEA580C),
        qHeaderBorderBottomDp = 0f, qHeaderBorderBottomColor = Color.Transparent,
        bubbleCornerPercent = 25, titleRadiusDp = 28f
    )

    val sky = ExamStudioTheme(
        id = "sky", number = 10, label = "10. الأزرق السماوي المودرن (بطاقات)",
        primary = Color(0xFF0C4A6E), secondary = Color(0xFF0284C7), accent = Color(0xFF38BDF8),
        bgLight = Color(0xFFF0F9FF), pageBg = Color(0xFFFFFFFF),
        gradStart = Color(0xFF0369A1), gradEnd = Color(0xFF0284C7),
        qHeaderBg = Color(0xFFE0F2FE), qHeaderColor = Color(0xFF0C4A6E),
        qRadiusDp = 10f, qBorderWidthDp = 1.2f, qBorderColor = Color(0xFFBAE6FD),
        qHeaderBorderRightDp = 0f, qHeaderBorderRightColor = Color.Transparent,
        qHeaderBorderBottomDp = 2f, qHeaderBorderBottomColor = Color(0xFF0284C7),
        bubbleCornerPercent = 50, titleRadiusDp = 10f
    )

    val all: List<ExamStudioTheme> = listOf(
        royal, emerald, crimson, cyber, imperial, teal, bronze, graphite, sunset, sky
    )

    fun byId(id: String): ExamStudioTheme = all.firstOrNull { it.id == id } ?: royal
}

data class StudioTfStatement(
    val text: String,
    val isTrue: Boolean = true
)

data class StudioMcqQuestion(
    val prompt: String,
    val options: List<String>, // 4 options أ ب ج د
    val correctIndex: Int = 0
)

enum class StudioQuestionKind(val label: String) {
    TF("صح / خطأ (فقاعات ص / خ)"),
    MCQ("اختيار من متعدد (فقاعات أ / ب / ج / د)"),
    ESSAY("سؤال مقالي / نصي / إعراب"),
    GEO("شكل هندسي (مانديلا / رسم بياني)")
}

data class StudioQuestionBlock(
    val id: String,
    val page: Int, // 1 or 2
    val kind: StudioQuestionKind,
    val title: String,
    val marksLabel: String = "",
    val marksValue: Int = 0,
    val tfItems: List<StudioTfStatement> = emptyList(),
    val mcqItems: List<StudioMcqQuestion> = emptyList(),
    val essayPrompt: String = "",
    val centeredQuote: String = "",
    val subQuestions: List<String> = emptyList(),
    val answerLines: Int = 1,
    val isLtr: Boolean = false,
    val geoShape: String = "mandala",
    val modelAnswer: String = ""
)

data class ExamStudioPaper(
    val rightHeader: String = "الجمهورية اليمنية\nوزارة التربية والتعليم والبحث العلمي\nمكتب التربية والتعليم محافظة تعز\nإدارة التربية والتعليم مديرية شرعب الرونة",
    val schoolName: String = "مدرسة اليرموك النموذجية",
    val controlTitle: String = "لجنة النظام والمراقبة (الكنترول)",
    val academicYear: String = "2026 / 2027",
    val examTitle: String = "امتحان نهاية العام الدراسي 2025-2026م",
    val subject: String = "اللغة العربية",
    val grade: String = "الثاني الثانوي",
    val duration: String = "ثلاث ساعات",
    val period: String = "الصباحية",
    val examType: String = "هجين (موضوعي + مقالي)",
    val teacherName: String = "الأستاذ القدير / عبدالقوي الهزبري",
    val controlOfficer: String = "...........",
    val principalName: String = "أ / محمد عبدالمغني",
    val antiCheatText: String = "⚠️ تنبيه هام: سيتم تعقب الإجابات المتشابهة بالنظام الآلي وتصنيف الغش إلكترونياً؛ التزم الهدوء والاعتماد على النفس.",
    val bismillahNote: String = "أجب مستعيناً بالله عن جميع الأسئلة التالية:",
    val renaissanceBanner: String = "أنتم لستم مجرد طلاب يؤدون ورقة امتحان، بل أنتم جيل النهضة وصنّاع الغد المشرق؛ فكل حرف تكتبونه اليوم بصدق وعزم هو لبنة في صرح وطنكم، وكل فكرة تنيرونها بعقولكم هي قبس يرفع راية العلم والمعرفة في مدرسة اليرموك النموذجية، فامضوا واثقين بأن المستقبل لمن يتقن ويبني.",
    val edgeSignature: String = "محرر الرَّقيم التربوي ® برمجة وتطوير / سهيل الهزبري",
    val blocksA: List<StudioQuestionBlock> = defaultBlocksA(),
    val blocksB: List<StudioQuestionBlock> = defaultBlocksB()
)

object ExamStudioDefaults {
    val subjects = listOf(
        "اللغة العربية", "الرياضيات", "الفيزياء", "الكيمياء", "الأحياء",
        "العلوم", "اللغة الإنجليزية", "التربية الإسلامية", "الاجتماعيات", "الحاسوب"
    )
    val grades = listOf(
        "الأول الثانوي", "الثاني الثانوي", "الثالث الثانوي",
        "التاسع الأساسي", "الثامن الأساسي", "السابع الأساسي", "السادس الأساسي"
    )
    val durations = listOf("ساعة واحدة", "ساعة ونصف", "ساعتان", "ثلاث ساعات")
    val periods = listOf("الصباحية", "المسائية")
    val examTypes = listOf("هجين (موضوعي + مقالي)", "تقليدي", "أتمتة (بابل شيت OMR)")
    val questionOrdinals = listOf(
        "السؤال الأول", "السؤال الثاني", "السؤال الثالث", "السؤال الرابع",
        "السؤال الخامس", "السؤال السادس", "السؤال السابع", "السؤال الثامن",
        "السؤال التاسع", "السؤال العاشر", "السؤال الحادي عشر", "السؤال الثاني عشر",
        "السؤال الثالث عشر", "السؤال الرابع عشر", "السؤال الخامس عشر"
    )
    val pdfQualities = listOf(
        Triple("light", "خفيف جداً (0.62)", 62),
        Triple("balanced", "متوازن (0.74)", 74),
        Triple("sharp", "واضح (0.85)", 85)
    )
}

fun defaultBlocksA(): List<StudioQuestionBlock> = listOf(
    StudioQuestionBlock(
        id = "tf_1", page = 1, kind = StudioQuestionKind.TF,
        title = "ظلل الدائرة (ص) أمام العبارة الصحيحة، والدائرة (خ) أمام العبارة الخاطئة فيما يأتي:",
        marksLabel = "(5 درجات)", marksValue = 5,
        tfItems = listOf(
            StudioTfStatement("لا يكن أهلك أشقى الناس بك، نوع الأسلوب أمر.", isTrue = false),
            StudioTfStatement("بئس الطعام الحرام «المخصوص بالذم هو الطعام».", isTrue = false),
            StudioTfStatement("ما أدرك بالحواس ولم يؤخذ من غيره فهو اسم ذات.", isTrue = true),
            StudioTfStatement("اسم الفاعل من سعى «ساعي».", isTrue = false),
            StudioTfStatement("كاتب رسالة الغفران هو أبو العلاء المعري.", isTrue = true)
        )
    ),
    StudioQuestionBlock(
        id = "mcq_1", page = 1, kind = StudioQuestionKind.MCQ,
        title = "اختر الإجابة الصحيحة بتظليل الدائرة المناسبة:",
        marksLabel = "(5 درجات)", marksValue = 5,
        mcqItems = listOf(
            StudioMcqQuestion("اسم المفعول من بنى ............", listOf("مبنا", "باني", "مبني", "كل ما سبق"), 2),
            StudioMcqQuestion("مصدر تفانى ........", listOf("متفاني", "تفانياً", "تفني", "كل ما سبق"), 1),
            StudioMcqQuestion("كيفما اسم شرط للـ.........", listOf("الحال", "الزمان", "المكان", "كل ما سبق"), 0),
            StudioMcqQuestion("الكنز الذي يملكه الإنسان ورأس ماله الأثمن في هذه الحياة.........", listOf("الوقت", "الزراعة", "الصناعة", "كل ما سبق"), 0),
            StudioMcqQuestion("اللهم بارك لأمتي في.........", listOf("مالها", "ولدها", "بكورها", "كل ما سبق"), 2)
        )
    ),
    StudioQuestionBlock(
        id = "e_3", page = 1, kind = StudioQuestionKind.ESSAY,
        title = "", marksLabel = "(درجة واحدة)", marksValue = 1,
        essayPrompt = "يمتاز الوقت بثلاث خصائص عظيمة اذكرها .", answerLines = 1
    ),
    StudioQuestionBlock(
        id = "e_4", page = 1, kind = StudioQuestionKind.ESSAY,
        title = "", marksLabel = "(درجة واحدة)", marksValue = 1,
        essayPrompt = "ما العلاقة بين النهضة واستغلال الوقت ؟", answerLines = 1
    ),
    StudioQuestionBlock(
        id = "e_5", page = 1, kind = StudioQuestionKind.ESSAY,
        title = "", marksLabel = "(3 درجات)", marksValue = 3,
        essayPrompt = "أكمل: على قدر أهل العزم ....................................................................",
        subQuestions = listOf("أ- من القائل؟", "ب- علام يدل التقديم والتأخير في قوله على قدر أهل العزم ؟"),
        answerLines = 1
    ),
    StudioQuestionBlock(
        id = "e_6", page = 1, kind = StudioQuestionKind.ESSAY,
        title = "", marksLabel = "", marksValue = 2,
        essayPrompt = "أكمل: سيذكرني قومي ....................................................................",
        subQuestions = listOf("أ- من القائل؟", "ب- بم توحي كلمات البيت؟"),
        answerLines = 1
    ),
    StudioQuestionBlock(
        id = "e_7", page = 2, kind = StudioQuestionKind.ESSAY,
        title = "", marksLabel = "", marksValue = 2,
        centeredQuote = "« اسمية طلبية وبجامد وبما ولن وبقد وبالتسويف »",
        essayPrompt = "علام يدل هذا البيت ؟", answerLines = 2
    ),
    StudioQuestionBlock(
        id = "e_8", page = 2, kind = StudioQuestionKind.ESSAY,
        title = "", marksLabel = "(درجة واحدة)", marksValue = 1,
        essayPrompt = "إن شاء الله بإنشاء السدود نحافظ على ثروتنا المائية ، لماذا فصلت إن شاء الأولى ووصلت إنشاء الثانية ؟",
        answerLines = 2
    ),
    StudioQuestionBlock(
        id = "e_9", page = 2, kind = StudioQuestionKind.ESSAY,
        title = "", marksLabel = "", marksValue = 2,
        essayPrompt = "يبذل الأعداء جهوداً لمنع الاكتفاء الذاتي . لتحويل الجملة إلى مبنية للمجهول نقول :",
        answerLines = 2
    ),
    StudioQuestionBlock(
        id = "e_10", page = 2, kind = StudioQuestionKind.ESSAY,
        title = "", marksLabel = "", marksValue = 2,
        essayPrompt = "صحح الأخطاء الإملائية الآتية فيما تحته خط :\nان الزراعه مهنتنا ستئدي للنهوظ بلوطن .",
        answerLines = 2
    ),
    StudioQuestionBlock(
        id = "e_11", page = 2, kind = StudioQuestionKind.ESSAY,
        title = "", marksLabel = "", marksValue = 2,
        essayPrompt = "اعرب الجملة : قم للمعلم .",
        answerLines = 3
    )
)

fun defaultBlocksB(): List<StudioQuestionBlock> {
    val a = defaultBlocksA()
    return a.map { block ->
        when (block.kind) {
            StudioQuestionKind.TF -> block.copy(tfItems = block.tfItems.reversed())
            StudioQuestionKind.MCQ -> block.copy(mcqItems = block.mcqItems.reversed())
            else -> block
        }
    }.let { list ->
        val p1 = list.filter { it.page == 1 }
        val p2 = list.filter { it.page == 2 }
        // Match HTML Model B ordering: MCQ first, then TF, then reversed essays
        val mcq = p1.firstOrNull { it.kind == StudioQuestionKind.MCQ }
        val tf = p1.firstOrNull { it.kind == StudioQuestionKind.TF }
        val p1Essays = p1.filter { it.kind == StudioQuestionKind.ESSAY }.reversed()
        listOfNotNull(mcq, tf) + p1Essays + p2.reversed()
    }
}

fun shuffleInsideBlocks(blocks: List<StudioQuestionBlock>): List<StudioQuestionBlock> =
    blocks.map { b ->
        when (b.kind) {
            StudioQuestionKind.TF -> b.copy(tfItems = b.tfItems.shuffled())
            StudioQuestionKind.MCQ -> b.copy(mcqItems = b.mcqItems.shuffled())
            else -> b
        }
    }

fun reverseInsideBlocks(blocks: List<StudioQuestionBlock>): List<StudioQuestionBlock> =
    blocks.map { b ->
        when (b.kind) {
            StudioQuestionKind.TF -> b.copy(tfItems = b.tfItems.reversed())
            StudioQuestionKind.MCQ -> b.copy(mcqItems = b.mcqItems.reversed())
            else -> b
        }
    }

/**
 * Generates Model B from Model A:
 * - Shuffles question order per page
 * - Shuffles TF statement order (preserving isTrue)
 * - Shuffles MCQ options AND accurately updates each question's correctIndex
 */
fun generateModelBFromA(blocksA: List<StudioQuestionBlock>): List<StudioQuestionBlock> {
    fun remapBlock(b: StudioQuestionBlock): StudioQuestionBlock = when (b.kind) {
        StudioQuestionKind.TF -> b.copy(tfItems = b.tfItems.shuffled())
        StudioQuestionKind.MCQ -> b.copy(
            mcqItems = b.mcqItems.map { q ->
                val pairs = q.options.mapIndexed { idx, opt -> opt to (idx == q.correctIndex) }.shuffled()
                val newCorrect = pairs.indexOfFirst { it.second }.coerceAtLeast(0)
                q.copy(options = pairs.map { it.first }, correctIndex = newCorrect)
            }.shuffled()
        )
        else -> b
    }
    val p1 = blocksA.filter { it.page == 1 }.map(::remapBlock).shuffled()
    val p2 = blocksA.filter { it.page != 1 }.map(::remapBlock).shuffled()
    return p1 + p2
}

fun computeBlockMarks(blocks: List<StudioQuestionBlock>): Int =
    blocks.sumOf { it.marksValue.coerceAtLeast(0) }

fun encodeExamStudioPaper(paper: ExamStudioPaper): String {
    fun encodeBlocks(list: List<StudioQuestionBlock>): JSONArray = JSONArray().apply {
        list.forEach { b ->
            put(JSONObject().apply {
                put("id", b.id)
                put("page", b.page)
                put("kind", b.kind.name)
                put("title", b.title)
                put("marksLabel", b.marksLabel)
                put("marksValue", b.marksValue)
                put("essayPrompt", b.essayPrompt)
                put("centeredQuote", b.centeredQuote)
                put("answerLines", b.answerLines)
                put("isLtr", b.isLtr)
                put("geoShape", b.geoShape)
                put("modelAnswer", b.modelAnswer)
                put("subQuestions", JSONArray(b.subQuestions))
                put("tfItems", JSONArray().apply {
                    b.tfItems.forEach { put(JSONObject().put("text", it.text).put("isTrue", it.isTrue)) }
                })
                put("mcqItems", JSONArray().apply {
                    b.mcqItems.forEach {
                        put(JSONObject().put("prompt", it.prompt).put("options", JSONArray(it.options)).put("correctIndex", it.correctIndex))
                    }
                })
            })
        }
    }

    return JSONObject().apply {
        put("studioFormat", "raqim_exam_studio_v2")
        put("rightHeader", paper.rightHeader)
        put("schoolName", paper.schoolName)
        put("controlTitle", paper.controlTitle)
        put("academicYear", paper.academicYear)
        put("examTitle", paper.examTitle)
        put("subject", paper.subject)
        put("grade", paper.grade)
        put("duration", paper.duration)
        put("period", paper.period)
        put("examType", paper.examType)
        put("teacherName", paper.teacherName)
        put("controlOfficer", paper.controlOfficer)
        put("principalName", paper.principalName)
        put("antiCheatText", paper.antiCheatText)
        put("bismillahNote", paper.bismillahNote)
        put("renaissanceBanner", paper.renaissanceBanner)
        put("edgeSignature", paper.edgeSignature)
        put("blocksA", encodeBlocks(paper.blocksA))
        put("blocksB", encodeBlocks(paper.blocksB))
    }.toString()
}

fun decodeExamStudioPaper(json: String, fallbackSchoolName: String, fallbackPrincipal: String, fallbackControl: String): ExamStudioPaper {
    return try {
        val o = JSONObject(json)
        if (o.optString("studioFormat") != "raqim_exam_studio_v2") {
            return ExamStudioPaper(
                schoolName = fallbackSchoolName.ifBlank { "مدرسة اليرموك النموذجية" },
                principalName = fallbackPrincipal.ifBlank { "أ / محمد عبدالمغني" },
                controlOfficer = fallbackControl.ifBlank { "..........." }
            )
        }
        fun parseBlocks(arr: JSONArray?): List<StudioQuestionBlock> {
            if (arr == null) return emptyList()
            return List(arr.length()) { i ->
                val b = arr.getJSONObject(i)
                val kind = runCatching { StudioQuestionKind.valueOf(b.optString("kind", "ESSAY")) }.getOrDefault(StudioQuestionKind.ESSAY)
                val tfArr = b.optJSONArray("tfItems")
                val tf = if (tfArr != null) List(tfArr.length()) { j ->
                    val t = tfArr.getJSONObject(j)
                    StudioTfStatement(t.optString("text"), t.optBoolean("isTrue", true))
                } else emptyList()
                val mcqArr = b.optJSONArray("mcqItems")
                val mcq = if (mcqArr != null) List(mcqArr.length()) { j ->
                    val m = mcqArr.getJSONObject(j)
                    val optArr = m.optJSONArray("options")
                    val opts = if (optArr != null) List(optArr.length()) { k -> optArr.optString(k) } else listOf("", "", "", "")
                    StudioMcqQuestion(m.optString("prompt"), opts, m.optInt("correctIndex", 0))
                } else emptyList()
                val subArr = b.optJSONArray("subQuestions")
                val subs = if (subArr != null) List(subArr.length()) { j -> subArr.optString(j) } else emptyList()
                StudioQuestionBlock(
                    id = b.optString("id", "q_$i"),
                    page = b.optInt("page", 1),
                    kind = kind,
                    title = b.optString("title"),
                    marksLabel = b.optString("marksLabel"),
                    marksValue = b.optInt("marksValue", 0),
                    tfItems = tf,
                    mcqItems = mcq,
                    essayPrompt = b.optString("essayPrompt"),
                    centeredQuote = b.optString("centeredQuote"),
                    subQuestions = subs,
                    answerLines = b.optInt("answerLines", 1),
                    isLtr = b.optBoolean("isLtr", false),
                    geoShape = b.optString("geoShape", "mandala"),
                    modelAnswer = b.optString("modelAnswer", "")
                )
            }
        }
        val bA = parseBlocks(o.optJSONArray("blocksA")).ifEmpty { defaultBlocksA() }
        val bB = parseBlocks(o.optJSONArray("blocksB")).ifEmpty { defaultBlocksB() }
        ExamStudioPaper(
            rightHeader = o.optString("rightHeader", ExamStudioPaper().rightHeader),
            schoolName = o.optString("schoolName", fallbackSchoolName),
            controlTitle = o.optString("controlTitle", "لجنة النظام والمراقبة (الكنترول)"),
            academicYear = o.optString("academicYear", "2026 / 2027"),
            examTitle = o.optString("examTitle", "امتحان نهاية العام الدراسي 2025-2026م"),
            subject = o.optString("subject", "اللغة العربية"),
            grade = o.optString("grade", "الثاني الثانوي"),
            duration = o.optString("duration", "ثلاث ساعات"),
            period = o.optString("period", "الصباحية"),
            examType = o.optString("examType", "هجين (موضوعي + مقالي)"),
            teacherName = o.optString("teacherName", "الأستاذ القدير / عبدالقوي الهزبري"),
            controlOfficer = o.optString("controlOfficer", fallbackControl),
            principalName = o.optString("principalName", fallbackPrincipal),
            antiCheatText = o.optString("antiCheatText", ExamStudioPaper().antiCheatText),
            bismillahNote = o.optString("bismillahNote", ExamStudioPaper().bismillahNote),
            renaissanceBanner = o.optString("renaissanceBanner", ExamStudioPaper().renaissanceBanner),
            edgeSignature = o.optString("edgeSignature", ExamStudioPaper().edgeSignature),
            blocksA = bA,
            blocksB = bB
        )
    } catch (_: Exception) {
        ExamStudioPaper(
            schoolName = fallbackSchoolName.ifBlank { "مدرسة اليرموك النموذجية" },
            principalName = fallbackPrincipal.ifBlank { "أ / محمد عبدالمغني" },
            controlOfficer = fallbackControl.ifBlank { "..........." }
        )
    }
}

// Extract flat objective answer key for OMR bubble sheet & real image grader
data class OmrAnswerEntry(val number: Int, val prompt: String, val isTf: Boolean, val correctIndex: Int)

fun extractOmrKey(blocks: List<StudioQuestionBlock>): List<OmrAnswerEntry> {
    val entries = mutableListOf<OmrAnswerEntry>()
    var n = 1
    blocks.forEach { b ->
        when (b.kind) {
            StudioQuestionKind.TF -> b.tfItems.forEach { st ->
                entries.add(OmrAnswerEntry(n++, st.text, isTf = true, correctIndex = if (st.isTrue) 0 else 1))
            }
            StudioQuestionKind.MCQ -> b.mcqItems.forEach { mq ->
                entries.add(OmrAnswerEntry(n++, mq.prompt, isTf = false, correctIndex = mq.correctIndex.coerceIn(0, 3)))
            }
            else -> Unit
        }
    }
    return entries
}
