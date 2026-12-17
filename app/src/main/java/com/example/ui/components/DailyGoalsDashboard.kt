package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MealIntakeLogEntity
import com.example.data.model.UserGoalEntity
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BrandBlueActive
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
import java.time.LocalDate

/**
 * High-impact Daily Calorie & Macro Intake Goals Dashboard.
 * Visualizes targets vs actuals using:
 * - Circular Calorie Radial Gauge
 * - Detailed Macro Progress Bars with grams, % and calorie contribution
 * - Macronutrient Distribution Donut Chart
 * - Meal Breakdown Bar Chart (Breakfast, Lunch, Dinner, Snack)
 * - 7-Day Consistency & Adherence Trend Chart
 */
@Composable
fun DailyGoalsDashboard(
    dailyGoal: UserGoalEntity?,
    todayLogs: List<MealIntakeLogEntity>,
    weeklyLogs: List<MealIntakeLogEntity>,
    onEditGoalsClick: () -> Unit,
    language: AppLanguage = AppLanguage.ES_LATAM,
    modifier: Modifier = Modifier
) {
    val isEs = language == AppLanguage.ES_LATAM
    val targetCalories = dailyGoal?.dailyCalorieTarget ?: 2000
    val targetProtein = dailyGoal?.dailyProteinGrams ?: 140.0
    val targetCarbs = dailyGoal?.dailyCarbsGrams ?: 200.0
    val targetFat = dailyGoal?.dailyFatGrams ?: 65.0

    val consumedCalories = todayLogs.sumOf { it.calories }
    val consumedProtein = todayLogs.sumOf { it.proteinGrams }
    val consumedCarbs = todayLogs.sumOf { it.carbsGrams }
    val consumedFat = todayLogs.sumOf { it.fatGrams }

    val remainingCalories = targetCalories - consumedCalories
    val calPercent = if (targetCalories > 0) ((consumedCalories.toFloat() / targetCalories.toFloat()) * 100).toInt() else 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. HERO CALORIE RADIAL GAUGE CARD ---
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = BrandNavy),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_calorie_hero_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = BrandCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEs) "PANEL DE NUTRICIÓN DIARIA" else "DAILY NUTRITION DASHBOARD",
                            color = BrandCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (isEs) "Metas de Calorías y Macros" else "Calorie & Macro Goals",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Edit Goals Button
                    IconButton(
                        onClick = onEditGoalsClick,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .testTag("btn_edit_dashboard_goals")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = if (isEs) "Editar Metas" else "Edit Goals",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Center Radial Gauge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CalorieRadialGauge(
                            consumed = consumedCalories,
                            target = targetCalories,
                            modifier = Modifier.size(140.dp)
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$consumedCalories",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = if (isEs) "de $targetCalories kcal" else "of $targetCalories kcal",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (consumedCalories > targetCalories) Color(0xFFEF4444) else BrandCyan)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$calPercent%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandNavy
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Calorie Summary Stats
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardMetricBadge(
                            label = if (remainingCalories >= 0) {
                                if (isEs) "Restantes" else "Remaining"
                            } else {
                                if (isEs) "Excedido" else "Over Goal"
                            },
                            value = "${kotlin.math.abs(remainingCalories)} kcal",
                            color = if (remainingCalories >= 0) BrandMint else Color(0xFFEF4444)
                        )

                        DashboardMetricBadge(
                            label = if (isEs) "Meta Diaria" else "Target Goal",
                            value = "$targetCalories kcal",
                            color = BrandCyan
                        )

                        DashboardMetricBadge(
                            label = if (isEs) "Hoy" else "Logged Today",
                            value = if (isEs) "${todayLogs.size} comidas" else "${todayLogs.size} meals",
                            color = Color.White
                        )
                    }
                }
            }
        }

        // --- 2. MACRONUTRIENT GOALS WITH DETAILED PROGRESS BARS ---
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("macro_goals_progress_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = BrandNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEs) "Metas de Macronutrientes" else "Macronutrient Targets",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (isEs) "Actual / Meta" else "Current / Goal",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Protein Bar
                MacroGoalItem(
                    name = if (isEs) "Proteína" else "Protein",
                    currentGrams = consumedProtein,
                    targetGrams = targetProtein,
                    color = BrandMint,
                    kcalPerGram = 4,
                    testTag = "macro_protein_bar"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Carbs Bar
                MacroGoalItem(
                    name = if (isEs) "Carbohidratos" else "Carbohydrates",
                    currentGrams = consumedCarbs,
                    targetGrams = targetCarbs,
                    color = BrandCyan,
                    kcalPerGram = 4,
                    testTag = "macro_carbs_bar"
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Fat Bar
                MacroGoalItem(
                    name = if (isEs) "Grasas" else "Dietary Fat",
                    currentGrams = consumedFat,
                    targetGrams = targetFat,
                    color = MacroFat,
                    kcalPerGram = 9,
                    testTag = "macro_fat_bar"
                )
            }
        }

        // --- 3. MACRO DISTRIBUTION DONUT / RATIO CHART ---
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("macro_distribution_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = null,
                        tint = BrandNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEs) "Proporción Calórica de Macros" else "Macro Calorie Ratio",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (isEs) "Real vs Meta" else "Actual vs Target",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                MacroDistributionDonutChart(
                    proteinGrams = consumedProtein,
                    carbsGrams = consumedCarbs,
                    fatGrams = consumedFat,
                    targetProteinGrams = targetProtein,
                    targetCarbsGrams = targetCarbs,
                    targetFatGrams = targetFat,
                    language = language
                )
            }
        }

        // --- 4. CALORIES BY MEAL TIME BREAKDOWN CHART ---
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("meal_breakdown_chart_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = BrandNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEs) "Calorías por Comida" else "Calories by Meal Time",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (isEs) "Desayuno, Almuerzo, Cena, Snack" else "Breakfast, Lunch, Dinner, Snack",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                MealTimeBarChart(
                    logs = todayLogs,
                    targetDailyCalories = targetCalories,
                    language = language
                )
            }
        }

        // --- 5. 7-DAY INTAKE ADHERENCE TREND CHART ---
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weekly_trend_chart_card")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = BrandNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEs) "Tendencia de 7 Días" else "7-Day Calorie Trend",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (isEs) "Consistencia con la meta" else "Target consistency",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                WeeklyIntakeTrendChart(
                    logs = weeklyLogs,
                    targetCalories = targetCalories,
                    language = language
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Canvas Drawing Components
// ---------------------------------------------------------------------------

/**
 * Circular radial gauge drawn on Canvas with smooth animated stroke.
 */
@Composable
fun CalorieRadialGauge(
    consumed: Int,
    target: Int,
    modifier: Modifier = Modifier
) {
    val progress = remember(consumed, target) {
        if (target > 0) (consumed.toFloat() / target.toFloat()).coerceIn(0f, 1.25f) else 0f
    }

    val animatedSweep = remember { Animatable(0f) }

    LaunchedEffect(progress) {
        animatedSweep.animateTo(
            targetValue = progress,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier) {
        val strokeWidth = 13.dp.toPx()
        val arcSize = size.minDimension - strokeWidth
        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

        // Background track (240 degree sweep)
        drawArc(
            color = Color.White.copy(alpha = 0.15f),
            startAngle = 150f,
            sweepAngle = 240f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(arcSize, arcSize),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Progress Arc
        val currentSweep = (animatedSweep.value.coerceAtMost(1f)) * 240f
        val isOver = consumed > target

        drawArc(
            brush = Brush.sweepGradient(
                colors = if (isOver) listOf(Color(0xFFF87171), Color(0xFFEF4444))
                else listOf(BrandCyan, BrandMint)
            ),
            startAngle = 150f,
            sweepAngle = currentSweep,
            useCenter = false,
            topLeft = topLeft,
            size = Size(arcSize, arcSize),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

/**
 * Modern Macronutrient Goal Item with progress bar, % pill, and calorie calculation.
 */
@Composable
private fun MacroGoalItem(
    name: String,
    currentGrams: Double,
    targetGrams: Double,
    color: Color,
    kcalPerGram: Int,
    testTag: String
) {
    val progress = remember(currentGrams, targetGrams) {
        if (targetGrams > 0) (currentGrams.toFloat() / targetGrams.toFloat()).coerceIn(0f, 1.5f) else 0f
    }
    val percent = (progress * 100).toInt()
    val totalCalories = (currentGrams * kcalPerGram).toInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = name,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = BrandNavy
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "${currentGrams.toInt()}g",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = BrandNavy
            )
            Text(
                text = " / ${targetGrams.toInt()}g",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(color.copy(alpha = 0.2f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$percent%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavy
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(BrandSand)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress.coerceAtMost(1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "$totalCalories kcal ($kcalPerGram kcal/g)",
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
}

/**
 * Donut chart visualizing the macro calorie distribution ratio (Protein vs Carbs vs Fat).
 */
@Composable
fun MacroDistributionDonutChart(
    proteinGrams: Double,
    carbsGrams: Double,
    fatGrams: Double,
    targetProteinGrams: Double,
    targetCarbsGrams: Double,
    targetFatGrams: Double,
    language: AppLanguage = AppLanguage.ES_LATAM,
    modifier: Modifier = Modifier
) {
    val isEs = language == AppLanguage.ES_LATAM
    val pKcal = (proteinGrams * 4).toFloat()
    val cKcal = (carbsGrams * 4).toFloat()
    val fKcal = (fatGrams * 9).toFloat()
    val totalKcal = (pKcal + cKcal + fKcal).coerceAtLeast(1f)

    val pPct = ((pKcal / totalKcal) * 100).toInt()
    val cPct = ((cKcal / totalKcal) * 100).toInt()
    val fPct = (100 - pPct - cPct).coerceAtLeast(0)

    // Target ratios
    val targetTotalKcal = ((targetProteinGrams * 4) + (targetCarbsGrams * 4) + (targetFatGrams * 9)).coerceAtLeast(1.0)
    val targetPPct = (((targetProteinGrams * 4) / targetTotalKcal) * 100).toInt()
    val targetCPct = (((targetCarbsGrams * 4) / targetTotalKcal) * 100).toInt()
    val targetFPct = (100 - targetPPct - targetCPct).coerceAtLeast(0)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Donut Canvas
        Box(
            modifier = Modifier.size(110.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(105.dp)) {
                val strokeWidth = 14.dp.toPx()
                val arcSize = size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                if (totalKcal <= 1f) {
                    drawArc(
                        color = Color.LightGray.copy(alpha = 0.5f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth)
                    )
                } else {
                    val pSweep = (pKcal / totalKcal) * 360f
                    val cSweep = (cKcal / totalKcal) * 360f
                    val fSweep = (fKcal / totalKcal) * 360f

                    var currentAngle = -90f

                    // Protein
                    drawArc(
                        color = BrandMint,
                        startAngle = currentAngle,
                        sweepAngle = pSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth)
                    )
                    currentAngle += pSweep

                    // Carbs
                    drawArc(
                        color = BrandCyan,
                        startAngle = currentAngle,
                        sweepAngle = cSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth)
                    )
                    currentAngle += cSweep

                    // Fat
                    drawArc(
                        color = MacroFat,
                        startAngle = currentAngle,
                        sweepAngle = fSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${totalKcal.toInt()}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavy
                )
                Text(if (isEs) "kcal macros" else "macro kcal", fontSize = 9.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Ratio Breakdown Column
        val goalWord = if (isEs) "Meta" else "Goal"
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DonutLegendRow(
                label = if (isEs) "Proteína" else "Protein",
                color = BrandMint,
                actualPct = pPct,
                targetPct = targetPPct,
                goalWord = goalWord
            )
            DonutLegendRow(
                label = "Carbs",
                color = BrandCyan,
                actualPct = cPct,
                targetPct = targetCPct,
                goalWord = goalWord
            )
            DonutLegendRow(
                label = if (isEs) "Grasas" else "Fat",
                color = MacroFat,
                actualPct = fPct,
                targetPct = targetFPct,
                goalWord = goalWord
            )
        }
    }
}

@Composable
private fun DonutLegendRow(
    label: String,
    color: Color,
    actualPct: Int,
    targetPct: Int,
    goalWord: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = BrandNavy,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$actualPct%",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = BrandNavy
        )
        Text(
            text = " ($goalWord $targetPct%)",
            fontSize = 10.sp,
            color = Color.Gray
        )
    }
}

/**
 * Vertical bar chart breaking down consumed calories by meal period (Breakfast, Lunch, Dinner, Snack).
 */
@Composable
fun MealTimeBarChart(
    logs: List<MealIntakeLogEntity>,
    targetDailyCalories: Int,
    language: AppLanguage = AppLanguage.ES_LATAM,
    modifier: Modifier = Modifier
) {
    val isEs = language == AppLanguage.ES_LATAM
    val bCal = logs.filter { it.mealType.equals("Breakfast", ignoreCase = true) || it.mealType.contains("Desayuno", ignoreCase = true) }.sumOf { it.calories }
    val lCal = logs.filter { it.mealType.equals("Lunch", ignoreCase = true) || it.mealType.contains("Almuerzo", ignoreCase = true) }.sumOf { it.calories }
    val dCal = logs.filter { it.mealType.equals("Dinner", ignoreCase = true) || it.mealType.contains("Cena", ignoreCase = true) }.sumOf { it.calories }
    val sCal = logs.filter { it.mealType.equals("Snack", ignoreCase = true) || it.mealType.contains("Colación", ignoreCase = true) || it.mealType.contains("Merienda", ignoreCase = true) }.sumOf { it.calories }

    val maxCal = maxOf(bCal, lCal, dCal, sCal, 800).toFloat()

    val meals = if (isEs) {
        listOf(
            Triple("Desay", bCal, BrandCyan),
            Triple("Almu", lCal, BrandMint),
            Triple("Cena", dCal, BrandNavy),
            Triple("Snack", sCal, MacroFat)
        )
    } else {
        listOf(
            Triple("Break", bCal, BrandCyan),
            Triple("Lunch", lCal, BrandMint),
            Triple("Dinne", dCal, BrandNavy),
            Triple("Snack", sCal, MacroFat)
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            meals.forEach { (name, cal, color) ->
                val barFraction = (cal / maxCal).coerceIn(0.08f, 1f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (cal > 0) "$cal" else "0",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (cal > 0) BrandNavy else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(100.dp * barFraction)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(if (cal > 0) color else Color.LightGray.copy(alpha = 0.4f))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = name,
                        fontSize = 10.sp,
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/**
 * 7-Day Consistency & Adherence Bar Chart visualizing daily calories compared to target goal line.
 */
@Composable
fun WeeklyIntakeTrendChart(
    logs: List<MealIntakeLogEntity>,
    targetCalories: Int,
    language: AppLanguage = AppLanguage.ES_LATAM,
    modifier: Modifier = Modifier
) {
    val isEs = language == AppLanguage.ES_LATAM
    val today = LocalDate.now()
    val days = (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        val epoch = date.toEpochDay()
        val cals = logs.filter { it.dateEpochDay == epoch }.sumOf { it.calories }
        val dayLabel = if (isEs) {
            when (date.dayOfWeek) {
                java.time.DayOfWeek.MONDAY -> "Lun"
                java.time.DayOfWeek.TUESDAY -> "Mar"
                java.time.DayOfWeek.WEDNESDAY -> "Mié"
                java.time.DayOfWeek.THURSDAY -> "Jue"
                java.time.DayOfWeek.FRIDAY -> "Vie"
                java.time.DayOfWeek.SATURDAY -> "Sáb"
                java.time.DayOfWeek.SUNDAY -> "Dom"
            }
        } else {
            date.dayOfWeek.name.take(3)
        }
        Triple(dayLabel, cals, epoch == today.toEpochDay())
    }

    val maxCal = maxOf(days.maxOf { it.second }, targetCalories, 2200).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            // Target line drawn across the chart
            Canvas(modifier = Modifier.fillMaxSize()) {
                val targetFraction = (targetCalories / maxCal).coerceIn(0.1f, 0.95f)
                val targetY = size.height * (1f - targetFraction)

                drawLine(
                    color = Color.Gray.copy(alpha = 0.5f),
                    start = Offset(0f, targetY),
                    end = Offset(size.width, targetY),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            }

            // Days Bars
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEach { (label, cals, isToday) ->
                    val barFraction = if (cals > 0) (cals / maxCal).coerceIn(0.08f, 1f) else 0.05f

                    // Color: Green if within target tolerance, Coral if over, Cyan if under
                    val barColor = when {
                        cals == 0 -> Color.LightGray.copy(alpha = 0.35f)
                        cals > targetCalories + 150 -> Color(0xFFEF4444)
                        cals in (targetCalories - 200)..(targetCalories + 150) -> BrandMint
                        else -> BrandCyan
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (cals > 0) {
                            Text(
                                text = "$cals",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(105.dp * barFraction)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(barColor)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isToday) (if (isEs) "Hoy" else "Today") else label,
                            fontSize = 10.sp,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (isToday) BrandNavy else Color.Gray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Target goal footnote
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .background(Color.Gray)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isEs) "Meta: $targetCalories kcal" else "Goal Target: $targetCalories kcal",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }

            val avgCalories = if (days.count { it.second > 0 } > 0) {
                days.filter { it.second > 0 }.map { it.second }.average().toInt()
            } else 0

            Text(
                text = if (isEs) "Prom 7d: $avgCalories kcal/día" else "7-Day Avg: $avgCalories kcal/day",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = BrandNavy
            )
        }
    }
}

@Composable
private fun DashboardMetricBadge(
    label: String,
    value: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.75f)
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

/**
 * Edit Goals Modal with instant fitness presets (Muscle Build, Fat Loss, Balanced, Custom).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditGoalsDialog(
    initialTargetCalories: Int,
    initialTargetProtein: Double,
    initialTargetCarbs: Double,
    initialTargetFat: Double,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit,
    onSave: (calories: Int, protein: Double, carbs: Double, fat: Double) -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    var caloriesStr by remember { mutableStateOf(initialTargetCalories.toString()) }
    var proteinStr by remember { mutableStateOf(initialTargetProtein.toInt().toString()) }
    var carbsStr by remember { mutableStateOf(initialTargetCarbs.toInt().toString()) }
    var fatStr by remember { mutableStateOf(initialTargetFat.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = BrandNavy)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isEs) "Personalizar Metas Nutricionales" else "Customize Nutrition Targets",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = BrandNavy
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isEs) "Elige un ajuste rápido o ajusta tus metas de calorías y macros:" else "Select a quick preset or fine-tune your calorie and macronutrient targets:",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Presets Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GoalPresetChip(
                        name = if (isEs) "Ganar Músculo" else "Muscle Gain",
                        onClick = {
                            caloriesStr = "2400"
                            proteinStr = "180"
                            carbsStr = "240"
                            fatStr = "80"
                        }
                    )
                    GoalPresetChip(
                        name = if (isEs) "Perder Grasa" else "Fat Loss",
                        onClick = {
                            caloriesStr = "1700"
                            proteinStr = "150"
                            carbsStr = "110"
                            fatStr = "65"
                        }
                    )
                    GoalPresetChip(
                        name = if (isEs) "Balanceado" else "Balanced",
                        onClick = {
                            caloriesStr = "2000"
                            proteinStr = "140"
                            carbsStr = "200"
                            fatStr = "65"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = caloriesStr,
                    onValueChange = { caloriesStr = it },
                    label = { Text(if (isEs) "Meta Diaria de Calorías (kcal)" else "Daily Calorie Target (kcal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = proteinStr,
                        onValueChange = { proteinStr = it },
                        label = { Text(if (isEs) "Proteína (g)" else "Protein (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbsStr,
                        onValueChange = { carbsStr = it },
                        label = { Text("Carbs (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatStr,
                        onValueChange = { fatStr = it },
                        label = { Text(if (isEs) "Grasas (g)" else "Fat (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cal = caloriesStr.toIntOrNull() ?: initialTargetCalories
                    val p = proteinStr.toDoubleOrNull() ?: initialTargetProtein
                    val c = carbsStr.toDoubleOrNull() ?: initialTargetCarbs
                    val f = fatStr.toDoubleOrNull() ?: initialTargetFat
                    onSave(cal, p, c, f)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (caloriesStr.isNotBlank() || proteinStr.isNotBlank() || carbsStr.isNotBlank() || fatStr.isNotBlank()) BrandBlueActive else BrandNavy
                )
            ) {
                Text(if (isEs) "Guardar Metas" else "Save Targets", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEs) "Cancelar" else "Cancel")
            }
        }
    )
}

@Composable
private fun GoalPresetChip(
    name: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BrandCyan.copy(alpha = 0.2f))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = name,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrandNavy
        )
    }
}
