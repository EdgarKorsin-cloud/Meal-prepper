package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import com.example.data.CommonIngredientNutritionCatalog
import com.example.data.NutritionEngine
import com.example.data.model.ScheduledMealEntity
import com.example.ui.components.DailyGoalsDashboard
import com.example.ui.components.EditGoalsDialog
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.localizedMealType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MealIntakeLogEntity
import com.example.data.model.UserGoalEntity
import com.example.ui.MealPrepperViewModel
import com.example.ui.components.WeeklyReportView
import com.example.ui.theme.BrandBlueActive
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandSand
import com.example.ui.theme.MacroCalorie
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.MacroFat
import com.example.ui.theme.MacroProtein

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen(
    viewModel: MealPrepperViewModel,
    dailyGoal: UserGoalEntity?,
    todayLogs: List<MealIntakeLogEntity>,
    initialTrackerTab: Int = 0
) {
    val targetCalories = dailyGoal?.dailyCalorieTarget ?: 2000
    val targetProtein = dailyGoal?.dailyProteinGrams ?: 140.0
    val targetCarbs = dailyGoal?.dailyCarbsGrams ?: 200.0
    val targetFat = dailyGoal?.dailyFatGrams ?: 65.0

    val consumedCalories = todayLogs.sumOf { it.calories }
    val consumedProtein = todayLogs.sumOf { it.proteinGrams }
    val consumedCarbs = todayLogs.sumOf { it.carbsGrams }
    val consumedFat = todayLogs.sumOf { it.fatGrams }

    val remainingCalories = targetCalories - consumedCalories
    val calProgress = (consumedCalories.toFloat() / targetCalories.toFloat()).coerceIn(0f, 1f)

    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isEs = currentLanguage == AppLanguage.ES_LATAM
    val strings = AppStrings.get(currentLanguage)
    val todayScheduledMeals by viewModel.todayScheduledMeals.collectAsStateWithLifecycle()
    val weeklyLogs by viewModel.weeklyLogs.collectAsStateWithLifecycle()
    var mealToChange by remember { mutableStateOf<ScheduledMealEntity?>(null) }

    var showEditGoalsDialog by remember { mutableStateOf(false) }
    var showQuickLogDialog by remember { mutableStateOf(false) }

    // Doctor & CareTaker Weekly Report State
    var selectedTrackerTab by remember(initialTrackerTab) { mutableIntStateOf(initialTrackerTab) } // 0 = Daily Intake, 1 = Weekly Doctor Report
    val weeklyReport by viewModel.weeklyReport.collectAsStateWithLifecycle()
    val currentWeekOffset by viewModel.reportWeekOffset.collectAsStateWithLifecycle()
    val doctorNotes by viewModel.doctorNotes.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Segmented Top Tab Switcher: Daily Intake vs Doctor & CareTaker Report
            TabRow(
                selectedTabIndex = selectedTrackerTab,
                containerColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTrackerTab]),
                        color = BrandNavy,
                        height = 3.dp
                    )
                }
            ) {
                Tab(
                    selected = selectedTrackerTab == 0,
                    onClick = { selectedTrackerTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = if (selectedTrackerTab == 0) BrandNavy else Color.Gray
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                strings.dailyTrackerTab,
                                fontWeight = if (selectedTrackerTab == 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTrackerTab == 0) BrandNavy else Color.Gray,
                                fontSize = 13.sp
                            )
                        }
                    },
                    modifier = Modifier.testTag("tab_daily_intake")
                )

                Tab(
                    selected = selectedTrackerTab == 1,
                    onClick = { selectedTrackerTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = if (selectedTrackerTab == 1) BrandNavy else Color.Gray
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                strings.doctorReportTab,
                                fontWeight = if (selectedTrackerTab == 1) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTrackerTab == 1) BrandNavy else Color.Gray,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                    },
                    modifier = Modifier.testTag("tab_doctor_weekly_report")
                )
            }

            if (selectedTrackerTab == 1) {
                WeeklyReportView(
                    viewModel = viewModel,
                    report = weeklyReport,
                    currentWeekOffset = currentWeekOffset,
                    doctorNotes = doctorNotes,
                    language = currentLanguage,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    // Visual Goals & Macros Progress Dashboard
                    item {
                        DailyGoalsDashboard(
                            dailyGoal = dailyGoal,
                            todayLogs = todayLogs,
                            weeklyLogs = weeklyLogs,
                            onEditGoalsClick = { showEditGoalsDialog = true },
                            language = currentLanguage
                        )
                    }

                    // --- SECTION 1: TODAY'S SCHEDULED MEALS ---
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = BrandNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${strings.scheduledMealsHeader} (${todayScheduledMeals.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )
                        }
                    }

                    if (todayScheduledMeals.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.7f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Restaurant,
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = strings.noScheduledMealsToday,
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    } else {
                        items(todayScheduledMeals, key = { "sched_${it.id}" }) { meal ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                                ScheduledMealItemCard(
                                    meal = meal,
                                    strings = strings,
                                    language = currentLanguage,
                                    onMarkTaken = { viewModel.markScheduledMealTaken(meal) },
                                    onSkip = { viewModel.markScheduledMealSkipped(meal) },
                                    onChange = { mealToChange = meal }
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }

                    // --- SECTION 2: TODAY'S INTAKE LOG ---
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.dailyIntakeHeader} (${todayLogs.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            TextButton(onClick = { showQuickLogDialog = true }) {
                                Text(
                                    if (isEs) "+ Registro Rápido" else "+ Quick Add",
                                    color = BrandNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    if (todayLogs.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(BrandSand),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(strings.noMealsLoggedToday, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = BrandNavy)
                                    Text(
                                        if (isEs) {
                                            "Toca + Registro Rápido o '+' abajo para registrar una comida con macros autocompletados."
                                        } else {
                                            "Tap + Quick Add or '+' below to log a meal or food item with auto-filled macros."
                                        },
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        items(todayLogs, key = { "log_${it.id}" }) { log ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                                MealLogCard(
                                    log = log,
                                    language = currentLanguage,
                                    onDelete = { viewModel.deleteMealLog(log.id) }
                                )
                            }
                        }
                    }
                }
            }
}

        // Quick Log FAB (only for daily intake tab)
        if (selectedTrackerTab == 0) {
            FloatingActionButton(
                onClick = { showQuickLogDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("quick_log_fab"),
                containerColor = BrandNavy,
                contentColor = BrandCyan
            ) {
                Icon(Icons.Default.Add, contentDescription = strings.quickLogFab, modifier = Modifier.size(28.dp))
            }
        }
    }

    // Edit Goals Dialog with Presets (Muscle Gain, Fat Loss, Balanced)
    if (showEditGoalsDialog) {
        EditGoalsDialog(
            initialTargetCalories = targetCalories,
            initialTargetProtein = targetProtein,
            initialTargetCarbs = targetCarbs,
            initialTargetFat = targetFat,
            language = currentLanguage,
            onSave = { cal, p, c, f ->
                viewModel.updateGoals(cal, p, c, f)
                showEditGoalsDialog = false
            },
            onDismiss = { showEditGoalsDialog = false }
        )
    }

    // Quick Custom Log Dialog with Auto-fill of Macro Nutrients
    if (showQuickLogDialog) {
        var mealTitle by remember { mutableStateOf("") }
        var mealType by remember { mutableStateOf("Lunch") }
        var quickCal by remember { mutableStateOf("") }
        var quickP by remember { mutableStateOf("") }
        var quickC by remember { mutableStateOf("") }
        var quickF by remember { mutableStateOf("") }
        var mealTypeExpanded by remember { mutableStateOf(false) }
        var autoFilledSourceName by remember { mutableStateOf<String?>(null) }

        val dbLabel = if (isEs) "Base de Alimentos" else "Food DB"
        // Real-time matches from common food nutrition catalog
        val suggestions = remember(mealTitle, isEs) {
            if (mealTitle.length >= 2) {
                val q = mealTitle.trim().lowercase()
                CommonIngredientNutritionCatalog.list.filter {
                    it.normalizedName.contains(q) || it.name.lowercase().contains(q) || it.searchKeywords.contains(q)
                }.take(4).map {
                    Triple(it.name.substringBefore(" ("), it.caloriesPer100g, "${it.proteinPer100g.toInt()}g P • ${it.carbsPer100g.toInt()}g C • $dbLabel")
                }
            } else emptyList()
        }

        // Direct auto-fill if catalog matches exactly or closely
        val directMatch = remember(mealTitle) {
            if (mealTitle.length >= 3) NutritionEngine.getNutritionalInfo(mealTitle, 100.0, "g") else null
        }

        LaunchedEffect(directMatch) {
            if (directMatch != null && (quickCal.isBlank() || autoFilledSourceName != null)) {
                quickCal = directMatch.calories.toString()
                quickP = directMatch.proteinGrams.toInt().toString()
                quickC = directMatch.carbsGrams.toInt().toString()
                quickF = directMatch.fatGrams.toInt().toString()
                autoFilledSourceName = "$dbLabel (100g)"
            }
        }

        val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")

        AlertDialog(
            onDismissRequest = { showQuickLogDialog = false },
            title = { Text(strings.quickLogTitle, fontWeight = FontWeight.Bold, color = BrandNavy) },
            text = {
                Column {
                    ExposedDropdownMenuBox(
                        expanded = mealTypeExpanded,
                        onExpandedChange = { mealTypeExpanded = !mealTypeExpanded }
                    ) {
                        OutlinedTextField(
                            value = localizedMealType(mealType, currentLanguage),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(if (isEs) "Tiempo de Comida" else "Meal Time") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mealTypeExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = mealTypeExpanded,
                            onDismissRequest = { mealTypeExpanded = false }
                        ) {
                            mealTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(localizedMealType(type, currentLanguage)) },
                                    onClick = {
                                        mealType = type
                                        mealTypeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = mealTitle,
                        onValueChange = {
                            mealTitle = it
                            if (it.isBlank()) {
                                autoFilledSourceName = null
                            }
                        },
                        label = { Text(if (isEs) "Nombre de Comida / Alimento" else "Meal / Food Name") },
                        placeholder = { Text(if (isEs) "Ej. Pollo a la Plancha, Salmón, Pan con Aguacate" else "e.g. Grilled Chicken, Salmon, Avocado Toast") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracker_meal_title_input")
                    )

                    // Auto-fill Suggestions Chips
                    if (suggestions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isEs) "Autocompletar macros:" else "Auto-fill macros:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF047857)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            items(suggestions) { (title, cal, _) ->
                                SuggestionChip(
                                    onClick = {
                                        mealTitle = title
                                        val catItem = CommonIngredientNutritionCatalog.list.firstOrNull { it.name.startsWith(title, ignoreCase = true) }
                                        if (catItem != null) {
                                            quickCal = catItem.caloriesPer100g.toString()
                                            quickP = catItem.proteinPer100g.toInt().toString()
                                            quickC = catItem.carbsPer100g.toInt().toString()
                                            quickF = catItem.fatPer100g.toInt().toString()
                                            autoFilledSourceName = "$dbLabel (${catItem.defaultUnit})"
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = "$title ($cal kcal)",
                                            fontSize = 11.sp
                                        )
                                    },
                                    colors = SuggestionChipDefaults.suggestionChipColors(
                                        containerColor = BrandSand,
                                        labelColor = BrandNavy
                                    )
                                )
                            }
                        }
                    }

                    // Auto-filled confirmation badge
                    if (!autoFilledSourceName.isNullOrBlank() && quickCal.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandMint.copy(alpha = 0.12f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BrandMint.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("meal_autofill_macros_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF047857),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEs) "✓ Macros autocompletados desde $autoFilledSourceName" else "✓ Auto-filled macros from $autoFilledSourceName",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF047857)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = quickCal,
                        onValueChange = { quickCal = it },
                        label = { Text(if (isEs) "Calorías (kcal)" else "Calories (kcal)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracker_meal_calories_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = quickP,
                            onValueChange = { quickP = it },
                            label = { Text("P (g)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tracker_meal_protein_input")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(
                            value = quickC,
                            onValueChange = { quickC = it },
                            label = { Text("C (g)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tracker_meal_carbs_input")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        OutlinedTextField(
                            value = quickF,
                            onValueChange = { quickF = it },
                            label = { Text(if (isEs) "G (g)" else "F (g)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tracker_meal_fat_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mealTitle.isNotBlank()) {
                            viewModel.logCustomMeal(
                                mealType = mealType,
                                title = mealTitle.trim(),
                                calories = quickCal.toIntOrNull() ?: 0,
                                protein = quickP.toDoubleOrNull() ?: 0.0,
                                carbs = quickC.toDoubleOrNull() ?: 0.0,
                                fat = quickF.toDoubleOrNull() ?: 0.0
                            )
                            showQuickLogDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mealTitle.isNotBlank() || quickCal.isNotBlank() || quickP.isNotBlank()) BrandBlueActive else BrandNavy
                    )
                ) {
                    Text(if (isEs) "Agregar al Registro" else "Add to Log")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuickLogDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Change Scheduled Meal Dialog
    mealToChange?.let { targetMeal ->
        ChangeScheduledMealDialog(
            meal = targetMeal,
            strings = strings,
            language = currentLanguage,
            onDismiss = { mealToChange = null },
            onSave = { newTitle, newType, newCal, newP, newC, newF, markTaken ->
                viewModel.changeScheduledMeal(
                    meal = targetMeal,
                    newTitle = newTitle,
                    newMealType = newType,
                    newCalories = newCal,
                    newProtein = newP,
                    newCarbs = newC,
                    newFat = newF,
                    markAsTaken = markTaken
                )
                mealToChange = null
            }
        )
    }
}

@Composable
fun MacroColumnItem(
    label: String,
    current: Double,
    target: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Text(label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
        Text(
            text = "${current.toInt()}g",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "/ ${target.toInt()}g",
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = Color.White.copy(alpha = 0.15f)
        )
    }
}

@Composable
fun MealLogCard(
    log: MealIntakeLogEntity,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDelete: () -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = localizedMealType(log.mealType, language).uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandCyan
                )
                Text(
                    text = log.recipeTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavy
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("${log.calories} kcal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MacroCalorie)
                    Text("• ${log.proteinGrams.toInt()}g P", fontSize = 12.sp, color = Color.Gray)
                    Text("• ${log.carbsGrams.toInt()}g C", fontSize = 12.sp, color = Color.Gray)
                    Text(if (isEs) "• ${log.fatGrams.toInt()}g G" else "• ${log.fatGrams.toInt()}g F", fontSize = 12.sp, color = Color.Gray)
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = if (isEs) "Eliminar Registro" else "Delete Log",
                    tint = Color.Gray.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ScheduledMealItemCard(
    meal: ScheduledMealEntity,
    strings: AppStrings.Strings,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onMarkTaken: () -> Unit,
    onSkip: () -> Unit,
    onChange: () -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    val servingsText = if (isEs) {
        if (meal.servings > 1) "porciones" else "porción"
    } else {
        if (meal.servings > 1) "servings" else "serving"
    }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${localizedMealType(meal.mealType, language).uppercase()} • ${meal.servings} $servingsText",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandIndigo
                )

                Spacer(modifier = Modifier.weight(1f))

                // Status Badge
                val (badgeText, badgeBg, badgeTextColor) = when (meal.status.uppercase()) {
                    "TAKEN" -> Triple(strings.mealTakenBadge, BrandMint.copy(alpha = 0.25f), Color(0xFF047857))
                    "SKIPPED" -> Triple(strings.mealSkippedBadge, Color(0xFFF1F5F9), Color(0xFF64748B))
                    "CHANGED" -> Triple(strings.mealChangedBadge, BrandCyan.copy(alpha = 0.25f), BrandNavy)
                    else -> Triple(if (isEs) "Programada" else "Scheduled", BrandSand, BrandNavy)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = meal.recipeTitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BrandNavy
            )

            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("${meal.calories} kcal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MacroCalorie)
                Text("• ${meal.proteinGrams.toInt()}g P", fontSize = 12.sp, color = Color.Gray)
                Text("• ${meal.carbsGrams.toInt()}g C", fontSize = 12.sp, color = Color.Gray)
                Text(if (isEs) "• ${meal.fatGrams.toInt()}g G" else "• ${meal.fatGrams.toInt()}g F", fontSize = 12.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (meal.status.uppercase() != "TAKEN") {
                    Button(
                        onClick = onMarkTaken,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandMint),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("btn_meal_taken_${meal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = BrandNavy,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.markAsTaken,
                            color = BrandNavy,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    androidx.compose.material3.OutlinedButton(
                        onClick = onSkip,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_meal_skip_${meal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = strings.skipMeal,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }

                androidx.compose.material3.OutlinedButton(
                    onClick = onChange,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_meal_change_${meal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = BrandNavy,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = strings.changeMeal,
                        color = BrandNavy,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeScheduledMealDialog(
    meal: ScheduledMealEntity,
    strings: AppStrings.Strings,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit,
    onSave: (newTitle: String, newMealType: String, newCalories: Int, newProtein: Double, newCarbs: Double, newFat: Double, markAsTaken: Boolean) -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    var title by remember { mutableStateOf(meal.recipeTitle) }
    var mealType by remember { mutableStateOf(meal.mealType) }
    var caloriesStr by remember { mutableStateOf(meal.calories.toString()) }
    var proteinStr by remember { mutableStateOf(meal.proteinGrams.toInt().toString()) }
    var carbsStr by remember { mutableStateOf(meal.carbsGrams.toInt().toString()) }
    var fatStr by remember { mutableStateOf(meal.fatGrams.toInt().toString()) }

    val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")
    var mealTypeExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = strings.changeMealDialogTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = BrandNavy
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                ExposedDropdownMenuBox(
                    expanded = mealTypeExpanded,
                    onExpandedChange = { mealTypeExpanded = it }
                ) {
                    OutlinedTextField(
                        value = localizedMealType(mealType, language),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(if (isEs) "Tiempo de Comida" else "Meal Time") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mealTypeExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = mealTypeExpanded,
                        onDismissRequest = { mealTypeExpanded = false }
                    ) {
                        mealTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(localizedMealType(type, language)) },
                                onClick = {
                                    mealType = type
                                    mealTypeExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isEs) "Nombre de Comida / Alimento" else "Meal / Food Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = caloriesStr,
                    onValueChange = { caloriesStr = it },
                    label = { Text(if (isEs) "Calorías (kcal)" else "Calories (kcal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = proteinStr,
                        onValueChange = { proteinStr = it },
                        label = { Text("P (g)") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    OutlinedTextField(
                        value = carbsStr,
                        onValueChange = { carbsStr = it },
                        label = { Text("C (g)") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    OutlinedTextField(
                        value = fatStr,
                        onValueChange = { fatStr = it },
                        label = { Text(if (isEs) "G (g)" else "F (g)") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                androidx.compose.material3.OutlinedButton(
                    onClick = {
                        val cal = caloriesStr.toIntOrNull() ?: meal.calories
                        val p = proteinStr.toDoubleOrNull() ?: meal.proteinGrams
                        val c = carbsStr.toDoubleOrNull() ?: meal.carbsGrams
                        val f = fatStr.toDoubleOrNull() ?: meal.fatGrams
                        onSave(title, mealType, cal, p, c, f, false)
                    }
                ) {
                    Text(if (isEs) "Solo Guardar" else "Save Only", fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        val cal = caloriesStr.toIntOrNull() ?: meal.calories
                        val p = proteinStr.toDoubleOrNull() ?: meal.proteinGrams
                        val c = carbsStr.toDoubleOrNull() ?: meal.carbsGrams
                        val f = fatStr.toDoubleOrNull() ?: meal.fatGrams
                        onSave(title, mealType, cal, p, c, f, true)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (title.isNotBlank() || caloriesStr.isNotBlank() || proteinStr.isNotBlank()) BrandBlueActive else BrandMint
                    )
                ) {
                    Text(if (isEs) "Guardar y Tomar" else "Save & Take", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

