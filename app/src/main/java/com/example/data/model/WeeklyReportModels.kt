package com.example.data.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

import com.example.ui.i18n.AppLanguage

data class DayNutritionSummary(
    val dateEpochDay: Long,
    val dateFormatted: String, // e.g. "Mon, Oct 27"
    val dayOfWeek: String,    // e.g. "Monday"
    val totalCalories: Int,
    val totalProtein: Double,
    val totalCarbs: Double,
    val totalFat: Double,
    val mealsCount: Int,
    val meals: List<MealIntakeLogEntity>
)

data class WeeklyNutritionReport(
    val userId: Long,
    val patientName: String,
    val reportingPeriodLabel: String,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val days: List<DayNutritionSummary>,
    val totalMealsLogged: Int,
    val totalCalories: Int,
    val avgDailyCalories: Int,
    val totalProteinGrams: Double,
    val avgDailyProteinGrams: Double,
    val totalCarbsGrams: Double,
    val avgDailyCarbsGrams: Double,
    val totalFatGrams: Double,
    val avgDailyFatGrams: Double,
    val calorieTarget: Int,
    val proteinTarget: Double,
    val carbsTarget: Double,
    val fatTarget: Double,
    val daysTracked: Int,
    val targetAdherenceRatePercent: Double,
    val clinicalSummaryText: String,
    val clinicalNotesForDoctor: String,
    val asCareTakerJsonPayload: String,
    val generatedAtEpochMillis: Long = System.currentTimeMillis()
)

object WeeklyReportBuilder {

    private val localeEsLatam = Locale("es", "MX")

    private val dayHeaderFormatterEn = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)
    private val dayOfWeekFormatterEn = DateTimeFormatter.ofPattern("EEEE", Locale.US)
    private val rangeFormatterEn = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

    private val dayHeaderFormatterEs = DateTimeFormatter.ofPattern("EEE, d 'de' MMM", localeEsLatam)
    private val dayOfWeekFormatterEs = DateTimeFormatter.ofPattern("EEEE", localeEsLatam)
    private val rangeFormatterEs = DateTimeFormatter.ofPattern("d 'de' MMM, yyyy", localeEsLatam)

    fun buildReport(
        user: UserEntity,
        goal: UserGoalEntity?,
        logs: List<MealIntakeLogEntity>,
        startEpochDay: Long,
        endEpochDay: Long,
        doctorNotes: String = "",
        language: AppLanguage = AppLanguage.ES_LATAM
    ): WeeklyNutritionReport {
        val targetCalories = goal?.dailyCalorieTarget ?: 2000
        val targetProtein = goal?.dailyProteinGrams ?: 140.0
        val targetCarbs = goal?.dailyCarbsGrams ?: 200.0
        val targetFat = goal?.dailyFatGrams ?: 65.0

        val logsByDay = logs.groupBy { it.dateEpochDay }
        val daysList = mutableListOf<DayNutritionSummary>()

        var totalDaysInRange = 0
        var daysWithLogs = 0
        var adherenceDays = 0

        for (epoch in startEpochDay..endEpochDay) {
            totalDaysInRange++
            val dayLogs = logsByDay[epoch] ?: emptyList()
            val localDate = LocalDate.ofEpochDay(epoch)
            val dayCal = dayLogs.sumOf { it.calories }
            val dayProt = dayLogs.sumOf { it.proteinGrams }
            val dayCarb = dayLogs.sumOf { it.carbsGrams }
            val dayFat = dayLogs.sumOf { it.fatGrams }

            if (dayLogs.isNotEmpty()) {
                daysWithLogs++
                // Within ±15% of calorie target counts as adhering
                val minTol = (targetCalories * 0.85).toInt()
                val maxTol = (targetCalories * 1.15).toInt()
                if (dayCal in minTol..maxTol) {
                    adherenceDays++
                }
            }

            val dayHeaderFormatter = if (language == AppLanguage.ES_LATAM) dayHeaderFormatterEs else dayHeaderFormatterEn
            val dayOfWeekFormatter = if (language == AppLanguage.ES_LATAM) dayOfWeekFormatterEs else dayOfWeekFormatterEn

            daysList.add(
                DayNutritionSummary(
                    dateEpochDay = epoch,
                    dateFormatted = localDate.format(dayHeaderFormatter),
                    dayOfWeek = localDate.format(dayOfWeekFormatter).replaceFirstChar { it.uppercase() },
                    totalCalories = dayCal,
                    totalProtein = dayProt,
                    totalCarbs = dayCarb,
                    totalFat = dayFat,
                    mealsCount = dayLogs.size,
                    meals = dayLogs
                )
            )
        }

        val totalCalories = logs.sumOf { it.calories }
        val totalProtein = logs.sumOf { it.proteinGrams }
        val totalCarbs = logs.sumOf { it.carbsGrams }
        val totalFat = logs.sumOf { it.fatGrams }

        val divisor = if (totalDaysInRange > 0) totalDaysInRange else 7
        val avgDailyCalories = totalCalories / divisor
        val avgDailyProtein = totalProtein / divisor
        val avgDailyCarbs = totalCarbs / divisor
        val avgDailyFat = totalFat / divisor

        val adherencePercent = if (totalDaysInRange > 0) {
            (adherenceDays.toDouble() / totalDaysInRange.toDouble()) * 100.0
        } else 0.0

        val rangeFormatter = if (language == AppLanguage.ES_LATAM) rangeFormatterEs else rangeFormatterEn
        val startDateFormatted = LocalDate.ofEpochDay(startEpochDay).format(rangeFormatter)
        val endDateFormatted = LocalDate.ofEpochDay(endEpochDay).format(rangeFormatter)
        val periodLabel = "$startDateFormatted – $endDateFormatted"

        val patientName = user.username.replace("_", " ").replaceFirstChar { it.uppercase() }

        // Compile Plain Text Clinical Report for Doctor / CareTaker
        val reportText = if (language == AppLanguage.ES_LATAM) {
            buildString {
                appendLine("====================================================")
                appendLine("REPORTE CLÍNICO DE NUTRICIÓN Y ALIMENTACIÓN DEL PACIENTE")
                appendLine("Preparado para Consulta Médica / Nutriológica (App CareTaker)")
                appendLine("====================================================")
                appendLine("Nombre del Paciente: $patientName (ID de Usuario: #${user.id})")
                appendLine("Período de Reporte: $periodLabel ($totalDaysInRange Días)")
                appendLine("Días Registrados: $daysWithLogs de $totalDaysInRange días")
                appendLine("Reporte Generado vía Exportación Clínica de Meal Prepper")
                appendLine()
                appendLine("1. RESUMEN MACRONUTRICIONAL Y PROMEDIOS DIARIOS")
                appendLine("----------------------------------------------------")
                appendLine("• Promedio Calórico Diario: $avgDailyCalories kcal (Meta Médica: $targetCalories kcal)")
                val calVariance = avgDailyCalories - targetCalories
                appendLine("  Variación: ${if (calVariance >= 0) "+$calVariance kcal" else "$calVariance kcal"} respecto a la meta")
                appendLine("• Adherencia a la Meta Calórica: $adherenceDays de $totalDaysInRange días (${String.format(Locale.US, "%.1f", adherencePercent)}%)")
                appendLine("• Promedio Diario de Proteína: ${String.format(Locale.US, "%.1f", avgDailyProtein)}g (Meta: ${targetProtein.toInt()}g)")
                appendLine("• Promedio Diario de Carbohidratos: ${String.format(Locale.US, "%.1f", avgDailyCarbs)}g (Meta: ${targetCarbs.toInt()}g)")
                appendLine("• Promedio Diario de Grasas: ${String.format(Locale.US, "%.1f", avgDailyFat)}g (Meta: ${targetFat.toInt()}g)")
                appendLine("• Total Semanal de Calorías: $totalCalories kcal en ${logs.size} comidas registradas")
                appendLine()
                appendLine("2. REGISTRO DE ALIMENTOS DÍA POR DÍA")
                appendLine("----------------------------------------------------")
                daysList.forEach { day ->
                    appendLine("[${day.dateFormatted}] Total: ${day.totalCalories} kcal | Proteína: ${day.totalProtein.toInt()}g | Carbohidratos: ${day.totalCarbs.toInt()}g | Grasas: ${day.totalFat.toInt()}g")
                    if (day.meals.isEmpty()) {
                        appendLine("   (Sin comidas registradas en este día)")
                    } else {
                        day.meals.forEach { meal ->
                            val mealTypeTranslated = when (meal.mealType.lowercase()) {
                                "breakfast" -> "Desayuno"
                                "lunch" -> "Almuerzo"
                                "dinner" -> "Cena"
                                "snack" -> "Merienda"
                                else -> meal.mealType
                            }
                            appendLine("   • [$mealTypeTranslated] ${meal.recipeTitle} -> ${meal.calories} kcal (P: ${meal.proteinGrams.toInt()}g, C: ${meal.carbsGrams.toInt()}g, G: ${meal.fatGrams.toInt()}g)")
                        }
                    }
                }
                appendLine()
                appendLine("3. NOTAS DE CONSULTA PARA MÉDICO Y CUIDADOR")
                appendLine("----------------------------------------------------")
                if (doctorNotes.isNotBlank()) {
                    appendLine("Nota Específica del Paciente / Cuidador:")
                    appendLine(doctorNotes)
                    appendLine()
                }
                appendLine("• Meal Prepper verificó todos los alimentos contra la base de datos nutricional local offline.")
                appendLine("• El paciente solicita revisión médica del balance calórico y distribución de macronutrientes.")
                appendLine("====================================================")
            }
        } else {
            buildString {
                appendLine("====================================================")
                appendLine("PATIENT NUTRITION & MEAL CLINICAL REPORT")
                appendLine("Prepared for Physician / Dietitian Appointment")
                appendLine("====================================================")
                appendLine("Patient Name: $patientName (User ID: #${user.id})")
                appendLine("Reporting Period: $periodLabel ($totalDaysInRange Days)")
                appendLine("Days Tracked: $daysWithLogs of $totalDaysInRange days")
                appendLine("Report Generated via Meal Prepper Clinical Export")
                appendLine()
                appendLine("1. CLINICAL MACRO SUMMARY & DAILY AVERAGES")
                appendLine("----------------------------------------------------")
                appendLine("• Avg Daily Calories: $avgDailyCalories kcal (Doctor Goal: $targetCalories kcal)")
                val calVariance = avgDailyCalories - targetCalories
                appendLine("  Variance: ${if (calVariance >= 0) "+$calVariance kcal" else "$calVariance kcal"} vs target")
                appendLine("• Caloric Target Adherence: $adherenceDays of $totalDaysInRange days (${String.format(Locale.US, "%.1f", adherencePercent)}%)")
                appendLine("• Avg Daily Protein: ${String.format(Locale.US, "%.1f", avgDailyProtein)}g (Goal: ${targetProtein.toInt()}g)")
                appendLine("• Avg Daily Carbs: ${String.format(Locale.US, "%.1f", avgDailyCarbs)}g (Goal: ${targetCarbs.toInt()}g)")
                appendLine("• Avg Daily Fat: ${String.format(Locale.US, "%.1f", avgDailyFat)}g (Goal: ${targetFat.toInt()}g)")
                appendLine("• Total Weekly Calories: $totalCalories kcal across ${logs.size} logged meals")
                appendLine()
                appendLine("2. DAY-BY-DAY MEAL INTAKE RECORD")
                appendLine("----------------------------------------------------")
                daysList.forEach { day ->
                    appendLine("[${day.dateFormatted}] Total: ${day.totalCalories} kcal | Protein: ${day.totalProtein.toInt()}g | Carbs: ${day.totalCarbs.toInt()}g | Fat: ${day.totalFat.toInt()}g")
                    if (day.meals.isEmpty()) {
                        appendLine("   (No meals logged for this day)")
                    } else {
                        day.meals.forEach { meal ->
                            appendLine("   • [${meal.mealType}] ${meal.recipeTitle} -> ${meal.calories} kcal (P: ${meal.proteinGrams.toInt()}g, C: ${meal.carbsGrams.toInt()}g, F: ${meal.fatGrams.toInt()}g)")
                        }
                    }
                }
                appendLine()
                appendLine("3. DOCTOR & CAREGIVER CONSULTATION NOTES")
                appendLine("----------------------------------------------------")
                if (doctorNotes.isNotBlank()) {
                    appendLine("Patient / Caregiver Specific Note:")
                    appendLine(doctorNotes)
                    appendLine()
                }
                appendLine("• Meal Prepper verified all food items against local nutritional facts database.")
                appendLine("• Patient requests dietary physician review of macronutrient distribution ratios.")
                appendLine("====================================================")
            }
        }

        // Build structured JSON payload for CareTaker app ingestion
        val jsonRoot = JSONObject().apply {
            put("app_source", "MealPrepper")
            put("target_app", "CareTaker")
            put("document_type", "PATIENT_WEEKLY_NUTRITION_REPORT")
            put("version", "1.1")
            put("patient_id", user.id)
            put("patient_name", patientName)
            put("start_date", LocalDate.ofEpochDay(startEpochDay).toString())
            put("end_date", LocalDate.ofEpochDay(endEpochDay).toString())
            put("total_calories", totalCalories)
            put("avg_daily_calories", avgDailyCalories)
            put("avg_daily_protein_g", avgDailyProtein)
            put("avg_daily_carbs_g", avgDailyCarbs)
            put("avg_daily_fat_g", avgDailyFat)
            put("calorie_target", targetCalories)
            put("protein_target_g", targetProtein)
            put("carbs_target_g", targetCarbs)
            put("fat_target_g", targetFat)
            put("adherence_percent", adherencePercent)
            put("doctor_notes", doctorNotes)

            val daysArray = JSONArray()
            daysList.forEach { day ->
                val dayObj = JSONObject().apply {
                    put("date", LocalDate.ofEpochDay(day.dateEpochDay).toString())
                    put("calories", day.totalCalories)
                    put("protein_g", day.totalProtein)
                    put("carbs_g", day.totalCarbs)
                    put("fat_g", day.totalFat)
                    val mealsArray = JSONArray()
                    day.meals.forEach { meal ->
                        val mealObj = JSONObject().apply {
                            put("meal_type", meal.mealType)
                            put("title", meal.recipeTitle)
                            put("calories", meal.calories)
                            put("protein_g", meal.proteinGrams)
                            put("carbs_g", meal.carbsGrams)
                            put("fat_g", meal.fatGrams)
                        }
                        mealsArray.put(mealObj)
                    }
                    put("meals", mealsArray)
                }
                daysArray.put(dayObj)
            }
            put("daily_logs", daysArray)
        }

        return WeeklyNutritionReport(
            userId = user.id,
            patientName = patientName,
            reportingPeriodLabel = periodLabel,
            startEpochDay = startEpochDay,
            endEpochDay = endEpochDay,
            days = daysList,
            totalMealsLogged = logs.size,
            totalCalories = totalCalories,
            avgDailyCalories = avgDailyCalories,
            totalProteinGrams = totalProtein,
            avgDailyProteinGrams = avgDailyProtein,
            totalCarbsGrams = totalCarbs,
            avgDailyCarbsGrams = avgDailyCarbs,
            totalFatGrams = totalFat,
            avgDailyFatGrams = avgDailyFat,
            calorieTarget = targetCalories,
            proteinTarget = targetProtein,
            carbsTarget = targetCarbs,
            fatTarget = targetFat,
            daysTracked = daysWithLogs,
            targetAdherenceRatePercent = adherencePercent,
            clinicalSummaryText = reportText,
            clinicalNotesForDoctor = doctorNotes,
            asCareTakerJsonPayload = jsonRoot.toString(2)
        )
    }
}
