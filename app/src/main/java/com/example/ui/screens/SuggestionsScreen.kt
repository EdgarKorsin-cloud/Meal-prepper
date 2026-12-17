package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.RecipeMatchResult
import com.example.data.model.KitchenEntity
import com.example.data.model.MealIntakeLogEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.UserGoalEntity
import com.example.ui.MealPrepperViewModel
import com.example.ui.components.MealTimeDropdownSection
import com.example.ui.components.MealTimeTag
import com.example.ui.components.RecipeInlineSummaryBlock
import com.example.ui.components.calculateSummaryForRecipe
import com.example.ui.components.currentMealTimeTag
import com.example.ui.components.defaultMealTimeExpansionState
import com.example.ui.components.groupByMealTimeTag
import com.example.ui.i18n.AppLanguage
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
fun SuggestionsScreen(
    viewModel: MealPrepperViewModel,
    activeKitchen: KitchenEntity?,
    suggestedRecipes: List<RecipeMatchResult>,
    isSuggesting: Boolean,
    dailyGoal: UserGoalEntity?,
    todayLogs: List<MealIntakeLogEntity>,
    onOpenRecipe: (RecipeEntity) -> Unit
) {
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isEs = currentLanguage == AppLanguage.ES_LATAM
    val activeMealTime = remember { currentMealTimeTag() }
    var expandedMealSections by remember { mutableStateOf(defaultMealTimeExpansionState()) }
    val groupedSuggestions = remember(suggestedRecipes) {
        groupByMealTimeTag(suggestedRecipes) { it.recipe.category }
    }

    // Mode: 0 = Single Meal Target, 1 = Daily Remaining Budget
    var selectedMode by remember { mutableIntStateOf(0) }

    // Targets
    var targetCalories by remember { mutableFloatStateOf(500f) }
    var minProteinInput by remember { mutableStateOf("") }
    var maxCarbsInput by remember { mutableStateOf("") }
    var maxFatInput by remember { mutableStateOf("") }
    var strictInventoryOnly by remember { mutableStateOf(false) }
    var showAdvancedFilters by remember { mutableStateOf(false) }

    // Calculate remaining daily budget
    val consumedCalories = todayLogs.sumOf { it.calories }
    val remainingCalories = (dailyGoal?.dailyCalorieTarget ?: 2000) - consumedCalories
    val targetDailyBudget = if (remainingCalories > 150) remainingCalories else 300

    // Trigger initial suggestions on load or when kitchen changes
    LaunchedEffect(activeKitchen?.id, selectedMode) {
        val effectiveCalories = if (selectedMode == 1) targetDailyBudget else targetCalories.toInt()
        viewModel.getSuggestions(
            targetCalories = effectiveCalories,
            calorieTolerance = 180,
            minProtein = minProteinInput.toDoubleOrNull(),
            maxCarbs = maxCarbsInput.toDoubleOrNull(),
            maxFat = maxFatInput.toDoubleOrNull(),
            strictInventoryOnly = strictInventoryOnly
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Target Intake Controls Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Scope Switcher Tabs
                    TabRow(
                        selectedTabIndex = selectedMode,
                        containerColor = BrandSand,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedMode]),
                                color = BrandNavy,
                                height = 3.dp
                            )
                        },
                        modifier = Modifier.clip(RoundedCornerShape(10.dp))
                    ) {
                        Tab(
                            selected = selectedMode == 0,
                            onClick = { selectedMode = 0 },
                            text = {
                                Text(
                                    if (isEs) "Meta por Comida" else "Meal Intake Goal",
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedMode == 0) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedMode == 0) BrandNavy else Color.Gray
                                )
                            }
                        )
                        Tab(
                            selected = selectedMode == 1,
                            onClick = { selectedMode = 1 },
                            text = {
                                Text(
                                    if (isEs) "Restante del Día" else "Daily Remaining",
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedMode == 1) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedMode == 1) BrandNavy else Color.Gray
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (selectedMode == 0) {
                        // Slider for Meal Intake Goal
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isEs) "Calorías Objetivo:" else "Calorie Target:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${targetCalories.toInt()} kcal (±180)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MacroCalorie
                            )
                        }

                        Slider(
                            value = targetCalories,
                            onValueChange = { targetCalories = it },
                            valueRange = 250f..1100f,
                            steps = 17,
                            colors = SliderDefaults.colors(
                                thumbColor = BrandNavy,
                                activeTrackColor = BrandNavy,
                                inactiveTrackColor = BrandSand
                            ),
                            modifier = Modifier.testTag("calorie_target_slider")
                        )
                    } else {
                        // Daily Remaining Budget display
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BrandSand, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (isEs) "PRESUPUESTO CALÓRICO RESTANTE" else "REMAINING CALORIE BUDGET",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandIndigo
                                    )
                                    Text("$targetDailyBudget kcal", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MacroCalorie)
                                    Text(
                                        if (isEs) {
                                            "Meta: ${dailyGoal?.dailyCalorieTarget ?: 2000} kcal • Consumido: $consumedCalories kcal"
                                        } else {
                                            "Goal: ${dailyGoal?.dailyCalorieTarget ?: 2000} kcal • Consumed: $consumedCalories kcal"
                                        },
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(BrandCyan.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Inventory Strict Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEs) "Solo Inventario Disponible" else "Strict Pantry Matching",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandNavy
                            )
                            Text(
                                text = if (strictInventoryOnly) {
                                    if (isEs) "Solo recetas 100% en despensa" else "Only 100% in-stock recipes"
                                } else {
                                    if (isEs) "Muestra coincidencias cercanas" else "Shows close matches with missing items"
                                },
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Switch(
                            checked = strictInventoryOnly,
                            onCheckedChange = { strictInventoryOnly = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BrandMint
                            ),
                            modifier = Modifier.testTag("strict_matching_switch")
                        )
                    }

                    // Advanced Macro Filters expandable
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAdvancedFilters = !showAdvancedFilters }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = null, tint = BrandIndigo, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showAdvancedFilters) {
                                if (isEs) "Ocultar Límites de Macros" else "Hide Macro Limits"
                            } else {
                                if (isEs) "Filtrar por Macronutrientes (P, C, G)" else "Filter by Macronutrients (P, C, F)"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandIndigo
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedFilters) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = minProteinInput,
                                    onValueChange = { minProteinInput = it },
                                    label = { Text(if (isEs) "Mín P (g)" else "Min P (g)") },
                                    placeholder = { Text("30") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = maxCarbsInput,
                                    onValueChange = { maxCarbsInput = it },
                                    label = { Text(if (isEs) "Máx C (g)" else "Max C (g)") },
                                    placeholder = { Text("50") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = maxFatInput,
                                    onValueChange = { maxFatInput = it },
                                    label = { Text(if (isEs) "Máx G (g)" else "Max F (g)") },
                                    placeholder = { Text("20") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Apply Button
                    Button(
                        onClick = {
                            val effectiveCal = if (selectedMode == 1) targetDailyBudget else targetCalories.toInt()
                            viewModel.getSuggestions(
                                targetCalories = effectiveCal,
                                calorieTolerance = 180,
                                minProtein = minProteinInput.toDoubleOrNull(),
                                maxCarbs = maxCarbsInput.toDoubleOrNull(),
                                maxFat = maxFatInput.toDoubleOrNull(),
                                strictInventoryOnly = strictInventoryOnly
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("apply_suggestions_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isEs) "Buscar Recetas" else "Find Matching Meals", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Suggestions List
            if (isSuggesting) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BrandNavy)
                }
            } else if (suggestedRecipes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Kitchen, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isEs) "Ninguna receta coincide con esta meta" else "No recipes fit this exact target",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = BrandNavy,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isEs) {
                                "Prueba ampliar el rango de calorías, desactivar 'Solo Inventario Disponible' o agregar ingredientes a ${activeKitchen?.name ?: "tu cocina"}."
                            } else {
                                "Try increasing your calorie range, disabling 'Strict Pantry Matching', or adding more staples to ${activeKitchen?.name ?: "your kitchen"}."
                            },
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(MealTimeTag.entries, key = { "suggest_group_${it.key}" }) { mealTag ->
                        val tagResults = groupedSuggestions[mealTag].orEmpty()
                        if (tagResults.isNotEmpty()) {
                            val isRelevant = mealTag == activeMealTime
                            MealTimeDropdownSection(
                                tag = mealTag,
                                count = tagResults.size,
                                isRelevantToDeviceTime = isRelevant,
                                isExpanded = expandedMealSections[mealTag] ?: isRelevant,
                                language = currentLanguage,
                                onToggleExpand = {
                                    val nextState = !(expandedMealSections[mealTag] ?: isRelevant)
                                    expandedMealSections = expandedMealSections.toMutableMap().apply {
                                        put(mealTag, nextState)
                                    }
                                }
                            ) {
                                tagResults.forEach { result ->
                                    SuggestionCard(
                                        result = result,
                                        language = currentLanguage,
                                        onClick = { onOpenRecipe(result.recipe) },
                                        onLog = {
                                            viewModel.logRecipeAsEaten(mealTag.key, result.recipe)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestionCard(
    result: RecipeMatchResult,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onClick: () -> Unit,
    onLog: () -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    val isComplete = result.matchPercentage == 100
    val summary = remember(result.recipe.id, result.recipe.ingredientsJson, result.recipe.servings) {
        calculateSummaryForRecipe(result.recipe)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Inventory Match Header Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isComplete) BrandMint.copy(alpha = 0.2f) else Color(0xFFFFF3CD))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isComplete) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (isComplete) BrandMint else Color(0xFF856404),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isComplete) {
                                if (isEs) "100% En Despensa • Lista para Cocinar" else "100% In-Stock • Ready to Cook"
                            } else {
                                if (isEs) {
                                    "${result.matchPercentage}% Disponible (${result.matchedIngredients}/${result.totalIngredients})"
                                } else {
                                    "${result.matchPercentage}% In-Stock (${result.matchedIngredients}/${result.totalIngredients})"
                                }
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isComplete) BrandNavy else Color(0xFF856404)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${result.recipe.prepMinutes} min",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = result.recipe.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = BrandNavy
            )

            Text(
                text = result.recipe.description,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 2,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // Missing items banner if any
            if (result.missingIngredients.isNotEmpty()) {
                Text(
                    text = if (isEs) "Falta: ${result.missingIngredients.joinToString(", ")}" else "Missing: ${result.missingIngredients.joinToString(", ")}",
                    fontSize = 11.sp,
                    color = Color(0xFFB45309),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            // Calculated Recipe Summary View (Calories, Protein, Carbs, Fats from Ingredients List)
            RecipeInlineSummaryBlock(
                summary = summary,
                language = language,
                trailingAction = {
                    Button(
                        onClick = onLog,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandMint),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            if (isEs) "Registrar" else "Log Meal",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavy
                        )
                    }
                }
            )
        }
    }
}
