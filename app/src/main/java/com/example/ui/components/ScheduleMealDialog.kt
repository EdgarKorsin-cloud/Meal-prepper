package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RecipeEntity
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.localizedMealType
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandNavy
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleMealDialog(
    recipes: List<RecipeEntity>,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit,
    onConfirm: (recipe: RecipeEntity, dateEpochDay: Long, mealType: String, servings: Int) -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    if (recipes.isEmpty()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(if (isEs) "No Hay Recetas Disponibles" else "No Recipes Available", fontWeight = FontWeight.Bold) },
            text = { Text(if (isEs) "Agrega o escanea al menos una receta antes de programar comidas." else "Please add or import at least one recipe before scheduling meals.") },
            confirmButton = {
                TextButton(onClick = onDismiss) { Text(if (isEs) "Entendido" else "OK") }
            }
        )
        return
    }

    var selectedRecipeIndex by remember { mutableIntStateOf(0) }
    var recipeDropdownExpanded by remember { mutableStateOf(false) }

    val todayEpoch = remember { LocalDate.now().toEpochDay() }
    val dateOptions = remember(isEs, todayEpoch) {
        if (isEs) {
            listOf(
                "Hoy" to todayEpoch,
                "Mañana" to todayEpoch + 1,
                "En 2 Días" to todayEpoch + 2,
                "En 3 Días" to todayEpoch + 3,
                "En 4 Días" to todayEpoch + 4
            )
        } else {
            listOf(
                "Today" to todayEpoch,
                "Tomorrow" to todayEpoch + 1,
                "In 2 Days" to todayEpoch + 2,
                "In 3 Days" to todayEpoch + 3,
                "In 4 Days" to todayEpoch + 4
            )
        }
    }
    var selectedDateOptionIndex by remember { mutableIntStateOf(0) }

    val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")
    val defaultMealType = remember(selectedRecipeIndex, recipes) {
        val cat = recipes.getOrNull(selectedRecipeIndex)?.category
        if (cat != null) normalizeMealTimeTag(cat).key else currentMealTimeTag().key
    }
    var selectedMealType by remember(defaultMealType) { mutableStateOf(defaultMealType) }

    var servings by remember { mutableIntStateOf(1) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEs) "Programar Próxima Comida" else "Schedule an Upcoming Meal",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = BrandNavy
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("schedule_meal_dialog")
            ) {
                Text(if (isEs) "SELECCIONAR RECETA" else "SELECT RECIPE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))

                ExposedDropdownMenuBox(
                    expanded = recipeDropdownExpanded,
                    onExpandedChange = { recipeDropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = recipes.getOrNull(selectedRecipeIndex)?.title ?: if (isEs) "Seleccionar Receta" else "Select Recipe",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = recipeDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = recipeDropdownExpanded,
                        onDismissRequest = { recipeDropdownExpanded = false }
                    ) {
                        recipes.forEachIndexed { index, recipe ->
                            DropdownMenuItem(
                                text = { Text("${recipe.title} (${localizedMealType(recipe.category, language)})") },
                                onClick = {
                                    selectedRecipeIndex = index
                                    recipeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(if (isEs) "FECHA PROGRAMADA" else "SCHEDULE DATE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(dateOptions.size) { index ->
                        val (label, _) = dateOptions[index]
                        val isSelected = selectedDateOptionIndex == index
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BrandNavy else Color(0xFFE2E8F0))
                                .clickable { selectedDateOptionIndex = index }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else Color.Black,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(if (isEs) "MOMENTO DEL DÍA" else "MEAL TYPE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    mealTypes.forEach { type ->
                        val isSelected = selectedMealType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BrandCyan else Color(0xFFE2E8F0))
                                .clickable { selectedMealType = type }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = localizedMealType(type, language),
                                color = if (isSelected) BrandNavy else Color.Black,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(if (isEs) "PORCIONES" else "SERVINGS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 2, 4, 6).forEach { count ->
                        val isSelected = servings == count
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) BrandIndigo else Color(0xFFE2E8F0))
                                .clickable { servings = count }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$count",
                                color = if (isSelected) Color.White else Color.Black,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val recipe = recipes.getOrNull(selectedRecipeIndex)
                    if (recipe != null) {
                        val (_, dateEpoch) = dateOptions[selectedDateOptionIndex]
                        onConfirm(recipe, dateEpoch, selectedMealType, servings)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("confirm_schedule_meal_button")
            ) {
                Text(if (isEs) "Programar Comida" else "Schedule Meal", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEs) "Cancelar" else "Cancel", color = Color.Gray)
            }
        }
    )
}
