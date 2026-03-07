package com.trainingtracker.data

import com.trainingtracker.data.entity.WeightRecordEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Order matters: US-style MM/dd/yyyy first so "10/13/2025" parses as Oct 13, 2025 (not dd/MM)
private val dateFormats = listOf(
    SimpleDateFormat("M/d/yyyy", Locale.US),
    SimpleDateFormat("MM/dd/yyyy", Locale.US),
    SimpleDateFormat("yyyy-MM-dd", Locale.US),
    SimpleDateFormat("yyyy/MM/dd", Locale.US),
    SimpleDateFormat("dd/MM/yyyy", Locale.US),
    SimpleDateFormat("MM-dd-yyyy", Locale.US),
    SimpleDateFormat("yyyyMMdd", Locale.US)
).also { list -> list.forEach { it.isLenient = false } }

/**
 * Import weight records from CSV text.
 * Expected format (header optional):
 *   body_part,exercise,date,weight_kg
 *   Chest,Bench Press,2024-01-15,60
 *  胸,卧推,2024-01-20,62.5
 * Body part and exercise can be English name or 中文 name. Date in yyyy-MM-dd or MM/dd/yyyy etc.
 * Optional column weight_lb: if weight_kg is empty, weight_lb is used and converted to kg.
 */
suspend fun importFromCsv(
    database: AppDatabase,
    csvText: String
): ImportResult {
    val bodyPartDao = database.bodyPartDao()
    val exerciseDao = database.exerciseDao()
    val weightRecordDao = database.weightRecordDao()
    val bodyParts = bodyPartDao.getAll()
    val lines = csvText.lines().map { it.trim() }.filter { it.isNotBlank() }
    if (lines.isEmpty()) return ImportResult(0, 0, listOf("Empty input"))

    val header = lines[0].split(",").map { it.trim().lowercase() }
    val isHeader = header.any { it.contains("body") || it.contains("exercise") || it.contains("date") || it.contains("weight") || it.contains("部位") || it.contains("动作") || it.contains("日期") || it.contains("重量") }
    val dataLines = if (isHeader && lines.size > 1) lines.drop(1) else lines

    val colBody = header.indexOfFirst { it.contains("body") || it == "body_part" || it.contains("部位") }.takeIf { it >= 0 } ?: 0
    val colExercise = header.indexOfFirst { it.contains("exercise") || it.contains("动作") }.takeIf { it >= 0 } ?: 1
    val colDate = header.indexOfFirst { it.contains("date") || it.contains("日期") }.takeIf { it >= 0 } ?: 2
    val colKg = header.indexOfFirst { it.contains("weight_kg") || it == "kg" || it.contains("重量") }.takeIf { it >= 0 } ?: header.indexOfFirst { it.contains("weight") }.takeIf { it >= 0 } ?: 3
    val colLb = header.indexOfFirst { it.contains("weight_lb") || it == "lb" }.takeIf { it >= 0 } ?: -1

    val toInsert = mutableListOf<WeightRecordEntity>()
    val errors = mutableListOf<String>()

    for ((index, line) in dataLines.withIndex()) {
        val cols = line.split(",").map { it.trim() }
        if (cols.size < 4) {
            errors.add("Line ${index + 1}: need at least 4 columns (body_part,exercise,date,weight_kg)")
            continue
        }
        val bodyPartName = cols.getOrNull(colBody).orEmpty()
        val exerciseName = cols.getOrNull(colExercise).orEmpty()
        val dateStr = cols.getOrNull(colDate).orEmpty()
        val kgStr = cols.getOrNull(colKg).orEmpty()
        val lbStr = if (colLb >= 0) cols.getOrNull(colLb).orEmpty() else ""

        val bodyPart = bodyParts.find { p ->
            p.name.equals(bodyPartName, true) || (p.nameZh ?: "").equals(bodyPartName, true)
        }
        if (bodyPart == null) {
            errors.add("Line ${index + 1}: unknown body part \"$bodyPartName\"")
            continue
        }

        val exercises = exerciseDao.getByBodyPart(bodyPart.id)
        val exercise = exercises.find { e ->
            e.name.equals(exerciseName, true) || (e.nameZh ?: "").equals(exerciseName, true)
        }
        if (exercise == null) {
            errors.add("Line ${index + 1}: unknown exercise \"$exerciseName\" for $bodyPartName")
            continue
        }

        val dateMs = parseDate(dateStr)
        if (dateMs == null) {
            errors.add("Line ${index + 1}: invalid date \"$dateStr\"")
            continue
        }

        var weightKg = kgStr.toDoubleOrNull()
        if (weightKg == null && lbStr.isNotBlank()) {
            val lb = lbStr.toDoubleOrNull()
            if (lb != null) weightKg = lb / 2.20462
        }
        if (weightKg == null || weightKg <= 0) {
            errors.add("Line ${index + 1}: invalid weight (need weight_kg or weight_lb)")
            continue
        }

        toInsert.add(
            WeightRecordEntity(
                exerciseId = exercise.id,
                date = dateMs,
                weightKg = weightKg,
                weightLb = weightKg * 2.20462
            )
        )
    }

    if (toInsert.isNotEmpty()) {
        weightRecordDao.insertAll(toInsert)
    }
    val imported = toInsert.size

    return ImportResult(
        imported = imported,
        skipped = errors.size,
        errors = errors.take(20)
    )
}

private fun parseDate(s: String): Long? {
    val trimmed = s.trim()
    for (fmt in dateFormats) {
        try {
            val date = fmt.parse(trimmed) ?: continue
            val cal = Calendar.getInstance(Locale.US)
            cal.time = date
            if (cal.get(Calendar.YEAR) !in 2000..2030) continue // reject wrong century
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        } catch (_: Exception) { }
    }
    return null
}
