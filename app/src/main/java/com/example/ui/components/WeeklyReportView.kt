package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DayNutritionSummary
import com.example.data.model.WeeklyNutritionReport
import com.example.ui.MealPrepperViewModel
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.localizedMealType
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandSand
import com.example.ui.theme.MacroCalorie
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.MacroFat
import com.example.ui.theme.MacroProtein
import java.util.Locale

@Composable
fun WeeklyReportView(
    viewModel: MealPrepperViewModel,
    report: WeeklyNutritionReport?,
    currentWeekOffset: Int,
    doctorNotes: String,
    language: AppLanguage = AppLanguage.ES_LATAM,
    modifier: Modifier = Modifier
) {
    val isEs = language == AppLanguage.ES_LATAM
    val strings = AppStrings.get(language)
    val context = LocalContext.current
    var showReportPreviewDialog by remember { mutableStateOf(false) }
    var showEditNotesDialog by remember { mutableStateOf(false) }
    var editingNotes by remember { mutableStateOf(doctorNotes) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("weekly_report_view"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Week Selection Chips
        item {
            Column {
                Text(
                    text = strings.reportPeriodLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavy.copy(alpha = 0.7f),
                    modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                )

                val periodLabels = if (isEs) {
                    listOf(
                        0 to "Esta Semana",
                        1 to "Semana Pasada",
                        2 to "Hace 2 Semanas",
                        3 to "Hace 3 Semanas"
                    )
                } else {
                    listOf(
                        0 to "This Week",
                        1 to "Last Week",
                        2 to "2 Weeks Ago",
                        3 to "3 Weeks Ago"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    periodLabels.forEach { (offset, label) ->
                        FilterChip(
                            selected = currentWeekOffset == offset,
                            onClick = { viewModel.setReportWeekOffset(offset) },
                            label = { Text(label, fontSize = 12.sp, fontWeight = if (currentWeekOffset == offset) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandNavy,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = BrandNavy
                            ),
                            border = BorderStroke(1.dp, if (currentWeekOffset == offset) BrandNavy else Color(0xFFDADCE0)),
                            modifier = Modifier.testTag("week_filter_$offset")
                        )
                    }
                }
            }
        }

        if (report == null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            if (isEs) "Sin Comidas Registradas en este Período" else "No Meals Logged for this Period",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = BrandNavy,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (isEs) "Registra comidas para generar tu reporte semanal médico y de CareTaker." else "Log meals to generate your weekly physician and CareTaker report.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // Hero: CareTaker App & Doctor Appointment Export Hub
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("caretaker_export_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandNavy),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(BrandCyan.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalHospital,
                                    contentDescription = strings.doctorReportTab,
                                    tint = BrandCyan,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = strings.caretakerHeroTitle,
                                        color = BrandCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(BrandMint)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            if (isEs) "CLÍNICO" else "CLINICAL",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Text(
                                    text = report.reportingPeriodLabel,
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isEs) {
                                        "Paciente: ${report.patientName} • ${report.totalMealsLogged} comidas registradas"
                                    } else {
                                        "Patient: ${report.patientName} • ${report.totalMealsLogged} meals tracked"
                                    },
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = strings.caretakerHeroDescription,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Primary Inter-App Feed Action: CareTaker App Feed Button
                        Button(
                            onClick = { viewModel.sendReportToCareTaker(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("feed_caretaker_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandCyan,
                                contentColor = BrandNavy
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Send, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.btnFeedCareTaker,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Secondary Clinical Actions: Export / Print for Doctor & Copy
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.exportDoctorReport(context) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("export_doctor_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.btnExportDoctor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = { viewModel.copyDoctorReport(context) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("copy_doctor_report_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.btnCopyReport, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = { showReportPreviewDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("preview_doctor_report_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.btnPreviewReport, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Clinical Nutrition & Macro Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.weeklySummaryTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )

                            // Adherence Pill
                            val adherenceColor = if (report.targetAdherenceRatePercent >= 70.0) BrandMint else BrandOrange
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(adherenceColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = strings.targetAdherencePill(report.targetAdherenceRatePercent.toInt()),
                                    color = adherenceColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Calorie Average Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.dailyCaloricAvg,
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "${report.avgDailyCalories}",
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MacroCalorie
                                    )
                                    Text(
                                        text = if (isEs) " / ${report.calorieTarget} kcal meta" else " / ${report.calorieTarget} kcal target",
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = strings.totalWeeklyCalories,
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "${report.totalCalories} kcal",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandNavy
                                )
                            }
                        }

                        val calFraction = (report.avgDailyCalories.toFloat() / report.calorieTarget.toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { calFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MacroCalorie,
                            trackColor = Color(0xFFF1F5F9)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Macro Breakdown Pillars
                        val avgLabel = if (isEs) "prom" else "avg"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WeeklyMacroPillar(
                                label = strings.proteinLabel,
                                avgGrams = report.avgDailyProteinGrams,
                                targetGrams = report.proteinTarget,
                                avgWord = avgLabel,
                                color = MacroProtein,
                                modifier = Modifier.weight(1f)
                            )
                            WeeklyMacroPillar(
                                label = if (isEs) "Carbs" else "Carbs",
                                avgGrams = report.avgDailyCarbsGrams,
                                targetGrams = report.carbsTarget,
                                avgWord = avgLabel,
                                color = MacroCarbs,
                                modifier = Modifier.weight(1f)
                            )
                            WeeklyMacroPillar(
                                label = strings.fatLabel,
                                avgGrams = report.avgDailyFatGrams,
                                targetGrams = report.fatTarget,
                                avgWord = avgLabel,
                                color = MacroFat,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Doctor Appointment Consultation Notes Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Medication, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.doctorNotesHeader,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandNavy
                                )
                            }
                            IconButton(
                                onClick = {
                                    editingNotes = doctorNotes
                                    showEditNotesDialog = true
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = strings.btnEditDoctorNotes, tint = BrandNavy, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (doctorNotes.isNotBlank()) {
                            Text(
                                text = doctorNotes,
                                fontSize = 12.sp,
                                color = BrandNavy,
                                lineHeight = 16.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BrandSand, RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            )
                        } else {
                            Text(
                                text = strings.doctorNotesEmpty,
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }
            }

            // Day-by-Day Meal Breakdown Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.dayByDayLogHeader,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (isEs) "${report.daysTracked} de 7 días registrados" else "${report.daysTracked} of 7 days logged",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            // Day-by-Day Breakdown Cards
            items(report.days, key = { it.dateEpochDay }) { day ->
                DayNutritionCard(day = day, language = language)
            }
        }
    }

    // Edit Doctor Notes Dialog
    if (showEditNotesDialog) {
        AlertDialog(
            onDismissRequest = { showEditNotesDialog = false },
            title = { Text(if (isEs) "Notas de Consulta Médica" else "Doctor Appointment Notes", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        if (isEs) {
                            "Agrega preguntas, notas de medicamentos u observaciones para incluir en el reporte CareTaker para tu médico:"
                        } else {
                            "Add questions, medication notes, or observations to include in the CareTaker export for your doctor:"
                        },
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = editingNotes,
                        onValueChange = { editingNotes = it },
                        placeholder = {
                            Text(
                                if (isEs) {
                                    "Ej. Preguntar sobre suplemento de magnesio, niveles de glucosa tras desayuno..."
                                } else {
                                    "e.g. Ask doctor about magnesium supplement, blood glucose levels after breakfast..."
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("doctor_notes_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateDoctorNotes(editingNotes)
                        showEditNotesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
                ) {
                    Text(if (isEs) "Guardar Notas" else "Save Notes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNotesDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Full Report Document Preview Dialog
    if (showReportPreviewDialog && report != null) {
        AlertDialog(
            onDismissRequest = { showReportPreviewDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = BrandNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isEs) "Documento de Reporte Clínico" else "Clinical Report Document",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                ) {
                    Text(
                        text = if (isEs) "Preparado para médico y app CareTaker:" else "Prepared for physician & CareTaker app:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item {
                                Text(
                                    text = report.clinicalSummaryText,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    color = Color(0xFF1E293B)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showReportPreviewDialog = false
                        viewModel.sendReportToCareTaker(context)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
                ) {
                    Text(if (isEs) "Enviar a CareTaker" else "Send to CareTaker")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportPreviewDialog = false }) {
                    Text(if (isEs) "Cerrar" else "Close")
                }
            }
        )
    }
}

@Composable
private fun WeeklyMacroPillar(
    label: String,
    avgGrams: Double,
    targetGrams: Double,
    avgWord: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${avgGrams.toInt()}g",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BrandNavy
            )
            Text(
                text = "$avgWord / ${targetGrams.toInt()}g",
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun DayNutritionCard(
    day: DayNutritionSummary,
    language: AppLanguage = AppLanguage.ES_LATAM
) {
    val isEs = language == AppLanguage.ES_LATAM
    val strings = AppStrings.get(language)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (day.mealsCount > 0) Color.White else Color(0xFFF8FAFC)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (day.mealsCount > 0) 1.dp else 0.dp),
        border = BorderStroke(0.5.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = day.dateFormatted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "(${strings.mealsCountLabel(day.mealsCount)})",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                if (day.mealsCount > 0) {
                    Text(
                        text = "${day.totalCalories} kcal",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MacroCalorie
                    )
                } else {
                    Text(
                        text = if (isEs) "Sin registro" else "Unrecorded",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }

            if (day.mealsCount > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("P: ${day.totalProtein.toInt()}g", fontSize = 11.sp, color = MacroProtein, fontWeight = FontWeight.SemiBold)
                    Text("C: ${day.totalCarbs.toInt()}g", fontSize = 11.sp, color = MacroCarbs, fontWeight = FontWeight.SemiBold)
                    Text(if (isEs) "G: ${day.totalFat.toInt()}g" else "F: ${day.totalFat.toInt()}g", fontSize = 11.sp, color = MacroFat, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(6.dp))

                day.meals.forEach { meal ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BrandSand)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = localizedMealType(meal.mealType, language),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandNavy
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = meal.recipeTitle,
                                fontSize = 12.sp,
                                color = BrandNavy,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = "${meal.calories} kcal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}
