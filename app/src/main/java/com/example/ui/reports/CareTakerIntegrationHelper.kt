package com.example.ui.reports

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.data.model.WeeklyNutritionReport
import com.example.ui.i18n.AppLanguage

object CareTakerIntegrationHelper {

    private val TARGET_CARETAKER_PACKAGES = listOf(
        "com.caretaker",
        "com.caretaker.app",
        "com.caretacker",
        "com.caretacker.app",
        "com.example.caretaker",
        "com.example.caretacker"
    )

    fun sendReportToCareTakerApp(
        context: Context,
        report: WeeklyNutritionReport,
        language: AppLanguage = AppLanguage.ES_LATAM
    ): Boolean {
        val isEs = language == AppLanguage.ES_LATAM
        return try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TITLE,
                    if (isEs) "Reporte Nutricional CareTaker • ${report.patientName}" else "CareTaker Nutrition Report • ${report.patientName}"
                )
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    if (isEs) {
                        "Reporte Semanal de Nutrición para Cita Médica (${report.reportingPeriodLabel})"
                    } else {
                        "Patient Weekly Nutrition Report for Doctor Appointment (${report.reportingPeriodLabel})"
                    }
                )
                putExtra(Intent.EXTRA_TEXT, report.clinicalSummaryText)

                putExtra("com.caretaker.EXTRA_REPORT_JSON", report.asCareTakerJsonPayload)
                putExtra("com.caretaker.EXTRA_PATIENT_NAME", report.patientName)
                putExtra("com.caretaker.EXTRA_PATIENT_ID", report.userId)
                putExtra("com.caretaker.EXTRA_START_DATE_EPOCH", report.startEpochDay)
                putExtra("com.caretaker.EXTRA_END_DATE_EPOCH", report.endEpochDay)
                putExtra("com.caretaker.EXTRA_AVG_CALORIES", report.avgDailyCalories)
                putExtra("com.caretaker.EXTRA_AVG_PROTEIN", report.avgDailyProteinGrams)
                putExtra("com.caretaker.EXTRA_AVG_CARBS", report.avgDailyCarbsGrams)
                putExtra("com.caretaker.EXTRA_AVG_FAT", report.avgDailyFatGrams)
                putExtra("com.caretaker.EXTRA_CALORIE_TARGET", report.calorieTarget)
                putExtra("com.caretaker.EXTRA_ADHERENCE_PERCENT", report.targetAdherenceRatePercent)
                putExtra("com.caretaker.EXTRA_DOCTOR_NOTES", report.clinicalNotesForDoctor)
            }

            val packageManager = context.packageManager
            var foundDirectApp = false
            for (pkg in TARGET_CARETAKER_PACKAGES) {
                try {
                    packageManager.getPackageInfo(pkg, 0)
                    sendIntent.setPackage(pkg)
                    foundDirectApp = true
                    break
                } catch (_: Exception) {
                }
            }

            if (foundDirectApp) {
                sendIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(sendIntent)
                Toast.makeText(
                    context,
                    if (isEs) "Transmitiendo reporte semanal a la app CareTaker..." else "Transmitting weekly report to CareTaker app...",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val chooser = Intent.createChooser(
                    sendIntent,
                    if (isEs) "Enviar Reporte a CareTaker / Cita Médica" else "Feed Report to CareTaker App / Doctor Appointment"
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                Toast.makeText(
                    context,
                    if (isEs) "Selecciona CareTaker o mensajería médica para enviar el reporte." else "Select CareTaker app or Doctor messaging to deliver report.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            true
        } catch (e: Exception) {
            Toast.makeText(
                context,
                if (isEs) "No se pudo abrir CareTaker: ${e.localizedMessage}" else "Could not open CareTaker app: ${e.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
            false
        }
    }

    fun exportDoctorReport(
        context: Context,
        report: WeeklyNutritionReport,
        language: AppLanguage = AppLanguage.ES_LATAM
    ) {
        val isEs = language == AppLanguage.ES_LATAM
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    if (isEs) {
                        "Reporte Nutricional para Doctor (${report.patientName} • ${report.reportingPeriodLabel})"
                    } else {
                        "Doctor Appointment Nutrition Report (${report.patientName} • ${report.reportingPeriodLabel})"
                    }
                )
                putExtra(Intent.EXTRA_TEXT, report.clinicalSummaryText)
            }
            val chooser = Intent.createChooser(
                shareIntent,
                if (isEs) "Compartir Reporte Clínico con Doctor" else "Share Clinical Report with Doctor"
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                if (isEs) "Error al compartir reporte: ${e.localizedMessage}" else "Failed to share report: ${e.localizedMessage}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun copyReportToClipboard(
        context: Context,
        report: WeeklyNutritionReport,
        language: AppLanguage = AppLanguage.ES_LATAM
    ) {
        val isEs = language == AppLanguage.ES_LATAM
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText(
            if (isEs) "Reporte Nutricional del Paciente" else "Patient Nutrition Report",
            report.clinicalSummaryText
        )
        clipboard?.setPrimaryClip(clip)
        Toast.makeText(
            context,
            if (isEs) "¡Reporte clínico copiado al portapapeles!" else "Clinical report copied to clipboard for doctor appointment!",
            Toast.LENGTH_LONG
        ).show()
    }
}
