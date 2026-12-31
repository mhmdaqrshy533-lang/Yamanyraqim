package com.example.util

import androidx.compose.ui.graphics.Color
import com.example.data.StudentEntity
import java.util.Locale

object RaqimFormatters {
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun formatDigits(input: String, useArabic: Boolean): String {
        if (!useArabic) {
            val sb = StringBuilder(input.length)
            for (ch in input) {
                val idx = arabicDigits.indexOf(ch)
                sb.append(if (idx >= 0) ('0' + idx) else ch)
            }
            return sb.toString()
        }
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(arabicDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Int, useArabic: Boolean): String =
        formatDigits(value.toString(), useArabic)

    fun formatDecimal(value: Double, useArabic: Boolean): String {
        val raw = if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }
        return formatDigits(raw, useArabic)
    }

    fun formatMoney(value: Double, useArabic: Boolean): String {
        val raw = String.format(Locale.US, "%,.0f", value)
        return formatDigits("$raw ر.ي", useArabic)
    }

    fun gradeAppreciation(percentage: Double): String = when {
        percentage >= 90.0 -> "ممتاز"
        percentage >= 80.0 -> "جيد جداً"
        percentage >= 65.0 -> "جيد"
        percentage >= 50.0 -> "مقبول"
        else -> "دور ثانٍ / راسب"
    }

    fun parseColorSafe(hex: String, fallback: Color = Color(0xFF0F5C4D)): Color {
        return try {
            Color(android.graphics.Color.parseColor(hex))
        } catch (_: Exception) {
            fallback
        }
    }

    fun parsePageRange(rangeText: String, totalPages: Int): List<Int> {
        val trimmed = rangeText.trim()
        if (trimmed.isEmpty() || trimmed == "الكل" || trimmed.equals("all", ignoreCase = true)) {
            return (1..totalPages).toList()
        }
        val english = formatDigits(trimmed, useArabic = false)
        val result = mutableSetOf<Int>()
        english.split(",", "،").forEach { part ->
            val p = part.trim()
            if (p.contains("-")) {
                val bounds = p.split("-")
                val start = bounds.getOrNull(0)?.trim()?.toIntOrNull()
                val end = bounds.getOrNull(1)?.trim()?.toIntOrNull()
                if (start != null && end != null) {
                    val s = start.coerceAtLeast(1)
                    val e = end.coerceAtMost(totalPages)
                    for (i in s..e) result.add(i)
                }
            } else {
                p.toIntOrNull()?.let { n ->
                    if (n in 1..totalPages) result.add(n)
                }
            }
        }
        return if (result.isEmpty()) (1..totalPages).toList() else result.sorted()
    }

    fun studentsToCsv(students: List<StudentEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("\uFEFFالاسم الكامل,الصف,الشعبة,رقم الجلوس,هاتف ولي الأمر,ملاحظات")
        students.forEach { s ->
            fun esc(v: String) = "\"" + v.replace("\"", "\"\"") + "\""
            sb.appendLine(
                listOf(
                    esc(s.fullName),
                    esc(s.grade),
                    esc(s.section),
                    esc(s.seatNumber),
                    esc(s.guardianPhone),
                    esc(s.notes)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun parseStudentsCsv(csv: String, schoolId: Long): List<StudentEntity> {
        val lines = csv.removePrefix("\uFEFF").lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()
        val startIndex = if (lines.first().contains("الاسم") || lines.first().contains("name", ignoreCase = true)) 1 else 0
        val out = mutableListOf<StudentEntity>()
        for (i in startIndex until lines.size) {
            val cols = parseCsvLine(lines[i])
            val name = cols.getOrNull(0)?.trim().orEmpty()
            if (name.isEmpty()) continue
            out.add(
                StudentEntity(
                    schoolId = schoolId,
                    fullName = name,
                    grade = cols.getOrNull(1)?.trim().orEmpty().ifEmpty { "التاسع" },
                    section = cols.getOrNull(2)?.trim().orEmpty().ifEmpty { "أ" },
                    seatNumber = cols.getOrNull(3)?.trim().orEmpty(),
                    guardianPhone = cols.getOrNull(4)?.trim().orEmpty(),
                    notes = cols.getOrNull(5)?.trim().orEmpty()
                )
            )
        }
        return out
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    result.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(c)
            }
            i++
        }
        result.add(sb.toString())
        return result
    }
}
