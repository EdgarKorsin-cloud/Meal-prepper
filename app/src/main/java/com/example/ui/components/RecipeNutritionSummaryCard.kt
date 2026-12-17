package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NutritionEngine
import com.example.data.RecipeNutritionalSummary
import com.example.data.model.RecipeEntity
import com.example.data.model.RecipeIngredient
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandSand
import com.example.ui.theme.MacroCalorie
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.MacroFat
import com.example.ui.theme.MacroProtein

/**
 * Helper to compute a [RecipeNutritionalSummary] directly from a [RecipeEntity]'s ingredientsJson,
 * falling back cleanly to the recipe's stored values only when the recipe has no listed ingredients.
 */
fun calculateSummaryForRecipe(
    recipe: RecipeEntity,
    ingredients: List<RecipeIngredient> = NutritionEngine.parseIngredientsJson(recipe.ingredientsJson)
): RecipeNutritionalSummary {
    return if (ingredients.isNotEmpty()) {
        NutritionEngine.calculateRecipeSummaryFromIngredients(
            ingredients = ingredients,
            servings = recipe.servings
        )
    } else {
        val effServings = recipe.servings.coerceAtLeast(1)
        RecipeNutritionalSummary(
            totalCalories = recipe.calories * effServings,
            totalProteinGrams = recipe.proteinGrams * effServings,
            totalCarbsGrams = recipe.carbsGrams * effServings,
            totalFatGrams = recipe.fatGrams * effServings,
            perServingCalories = recipe.calories,
            perServingProteinGrams = recipe.proteinGrams,
            perServingCarbsGrams = recipe.carbsGrams,
            perServingFatGrams = recipe.fatGrams,
            servings = effServings,
            ingredientBreakdown = emptyList()
        )
    }
}

/**
 * Dedicated Nutritional Summary View for a recipe, calculating total Calories, Protein,
 * Carbohydrates, and Fats directly from the recipe's ingredients list with an expandable
 * ingredient-by-ingredient macro breakdown.
 */
@Composable
fun RecipeNutritionSummaryCard(
    recipe: RecipeEntity,
    ingredients: List<RecipeIngredient>,
    language: AppLanguage = AppLanguage.ES_LATAM,
    initiallyExpanded: Boolean = false,
    modifier: Modifier = Modifier
) {
    var expandedBreakdown by remember(recipe.id) { mutableStateOf(initiallyExpanded) }
    val summary = remember(recipe.id, recipe.ingredientsJson, recipe.servings, ingredients) {
        calculateSummaryForRecipe(recipe, ingredients)
    }
    val isEs = language == AppLanguage.ES_LATAM

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("recipe_nutrition_summary_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrandSand.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(BrandMint.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = null,
                        tint = Color(0xFF047857),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEs) "Resumen Nutricional Total" else "Recipe Nutrition Summary",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                    Text(
                        text = if (isEs) {
                            "Calculado de ${ingredients.size} ingredientes"
                        } else {
                            "Calculated from ${ingredients.size} ingredients"
                        },
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrandNavy)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isEs) {
                            "${summary.servings} ${if (summary.servings == 1) "porción" else "porciones"}"
                        } else {
                            "${summary.servings} ${if (summary.servings == 1) "serving" else "servings"}"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Totals Row: Total Calories + Protein / Carbs / Fat Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isEs) "CALORÍAS TOTALES" else "TOTAL CALORIES",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "${"%,d".format(summary.totalCalories)} kcal",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MacroCalorie
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RecipeMacroTotalPill(
                        label = if (isEs) "Prot" else "Protein",
                        value = "${formatMacroGrams(summary.totalProteinGrams)}g",
                        color = MacroProtein
                    )
                    RecipeMacroTotalPill(
                        label = if (isEs) "Carbs" else "Carbs",
                        value = "${formatMacroGrams(summary.totalCarbsGrams)}g",
                        color = MacroCarbs
                    )
                    RecipeMacroTotalPill(
                        label = if (isEs) "Grasas" else "Fat",
                        value = "${formatMacroGrams(summary.totalFatGrams)}g",
                        color = MacroFat
                    )
                }
            }

            if (summary.servings > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isEs) {
                            "Por porción (÷${summary.servings}): ${summary.perServingCalories} kcal • ${formatMacroGrams(summary.perServingProteinGrams)}g P • ${formatMacroGrams(summary.perServingCarbsGrams)}g C • ${formatMacroGrams(summary.perServingFatGrams)}g G"
                        } else {
                            "Per serving (÷${summary.servings}): ${summary.perServingCalories} kcal • ${formatMacroGrams(summary.perServingProteinGrams)}g P • ${formatMacroGrams(summary.perServingCarbsGrams)}g C • ${formatMacroGrams(summary.perServingFatGrams)}g F"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandNavy
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stacked Energy Distribution Bar
            val protCals = summary.totalProteinGrams * 4.0
            val carbCals = summary.totalCarbsGrams * 4.0
            val fatCals = summary.totalFatGrams * 9.0
            val totalMacroCals = (protCals + carbCals + fatCals).coerceAtLeast(1.0)

            val protPct = (protCals / totalMacroCals).toFloat()
            val carbPct = (carbCals / totalMacroCals).toFloat()
            val fatPct = (fatCals / totalMacroCals).toFloat()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.LightGray.copy(alpha = 0.3f))
            ) {
                if (summary.totalCalories > 0) {
                    Box(
                        modifier = Modifier
                            .weight(protPct.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(MacroProtein)
                    )
                    Box(
                        modifier = Modifier
                            .weight(carbPct.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(MacroCarbs)
                    )
                    Box(
                        modifier = Modifier
                            .weight(fatPct.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(MacroFat)
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${if (isEs) "Proteína" else "Protein"}: ${(protPct * 100).toInt()}%",
                    fontSize = 10.sp,
                    color = MacroProtein,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${if (isEs) "Carbohidratos" else "Carbs"}: ${(carbPct * 100).toInt()}%",
                    fontSize = 10.sp,
                    color = MacroCarbs,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${if (isEs) "Grasas" else "Fat"}: ${(fatPct * 100).toInt()}%",
                    fontSize = 10.sp,
                    color = MacroFat,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (summary.ingredientBreakdown.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { expandedBreakdown = !expandedBreakdown }
                        .padding(vertical = 4.dp)
                        .testTag("recipe_nutrition_breakdown_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (expandedBreakdown) {
                            if (isEs) "Ocultar desglose por ingrediente" else "Hide ingredient breakdown"
                        } else {
                            if (isEs) {
                                "Ver desglose por ingrediente (${summary.ingredientBreakdown.size})"
                            } else {
                                "View breakdown by ingredient (${summary.ingredientBreakdown.size})"
                            }
                        },
                        fontSize = 11.sp,
                        color = BrandNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (expandedBreakdown) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = BrandNavy,
                        modifier = Modifier.size(16.dp)
                    )
                }

                AnimatedVisibility(
                    visible = expandedBreakdown,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        summary.ingredientBreakdown.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${entry.ingredient.name} (${formatQtyDisplay(entry.ingredient.amount)} ${entry.ingredient.unit})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${entry.calories} kcal • ${entry.proteinGrams.toInt()}P/${entry.carbsGrams.toInt()}C/${entry.fatGrams.toInt()}${if (isEs) "G" else "F"}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact expandable summary view embedded directly in recipe cards (Recipes & Sugerir tabs),
 * calculating totals from the recipe's ingredients list.
 */
@Composable
fun RecipeInlineSummaryBlock(
    summary: RecipeNutritionalSummary,
    language: AppLanguage = AppLanguage.ES_LATAM,
    trailingAction: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showIngredientsBreakdown by remember { mutableStateOf(false) }
    val isEs = language == AppLanguage.ES_LATAM

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isEs) {
                    "Total (${summary.ingredientBreakdown.size} ing. • ${summary.servings} porc.)"
                } else {
                    "Total (${summary.ingredientBreakdown.size} ing. • ${summary.servings} serv.)"
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF047857)
            )

            if (summary.ingredientBreakdown.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showIngredientsBreakdown = !showIngredientsBreakdown }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isEs) "Resumen" else "Summary",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                    Icon(
                        imageVector = if (showIngredientsBreakdown) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = BrandNavy,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InlineMacroChip("Cal", "${summary.totalCalories}", MacroCalorie)
            InlineMacroChip("P", "${formatMacroGrams(summary.totalProteinGrams)}g", MacroProtein)
            InlineMacroChip("C", "${formatMacroGrams(summary.totalCarbsGrams)}g", MacroCarbs)
            InlineMacroChip(if (isEs) "G" else "F", "${formatMacroGrams(summary.totalFatGrams)}g", MacroFat)

            Spacer(modifier = Modifier.weight(1f))

            trailingAction?.invoke()
        }

        AnimatedVisibility(
            visible = showIngredientsBreakdown && summary.ingredientBreakdown.isNotEmpty(),
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrandSand.copy(alpha = 0.6f))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                summary.ingredientBreakdown.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.ingredient.name} (${formatQtyDisplay(item.ingredient.amount)} ${item.ingredient.unit})",
                            fontSize = 10.sp,
                            color = BrandNavy,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${item.calories} kcal • ${item.proteinGrams.toInt()}P/${item.carbsGrams.toInt()}C/${item.fatGrams.toInt()}${if (isEs) "G" else "F"}",
                            fontSize = 10.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineMacroChip(label: String, value: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$label: ",
                fontSize = 10.sp,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BrandNavy
            )
        }
    }
}

@Composable
private fun RecipeMacroTotalPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = label, fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

private fun formatMacroGrams(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else "%.1f".format(rounded)
}

private fun formatQtyDisplay(qty: Double): String {
    return if (qty % 1.0 == 0.0) qty.toInt().toString() else "%.1f".format(qty)
}
