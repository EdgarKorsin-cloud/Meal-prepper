package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ai.ScannedRecipeDraft
import com.example.data.NutritionEngine
import com.example.data.model.RecipeIngredient
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.localizedMealType
import com.example.ui.i18n.localizedUnitLabel
import com.example.ui.screens.formatQty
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

/**
 * Dedicated Hero Banner on RecipesScreen to highlight and trigger the on-device ML Kit camera scanner.
 */
@Composable
fun PhotoRecipeScannerHeroBanner(
    language: AppLanguage = AppLanguage.ES_LATAM,
    onTriggerCamera: () -> Unit,
    onTriggerGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEs = language == AppLanguage.ES_LATAM
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("photo_recipe_scanner_hero_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(BrandCyan.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = if (isEs) "Escáner de Cámara" else "Camera Scanner",
                        tint = BrandNavy,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isEs) "Escáner de Recetas por Foto" else "Photo Recipe Scanner",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavy
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BrandMint.copy(alpha = 0.25f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isEs) "ML Kit Local" else "ML Kit On-Device",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857)
                            )
                        }
                    }
                    Text(
                        text = if (isEs) {
                            "Fotografía cualquier recetario, tarjeta o menú para extraer ingredientes y nutrición al instante."
                        } else {
                            "Snap any cookbook, card, or menu to extract ingredients & nutrition instantly."
                        },
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Primary Camera Trigger Button
                Button(
                    onClick = onTriggerCamera,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("btn_trigger_camera")
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = BrandCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEs) "Tomar Foto" else "Take Photo",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                // Secondary Gallery Button
                OutlinedButton(
                    onClick = onTriggerGallery,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_pick_gallery")
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = BrandNavy,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEs) "Galería" else "Gallery",
                        color = BrandNavy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * Full-featured interactive UI modal displaying the extracted text, parsed ingredients,
 * dynamic nutritional facts recalculation, and camera trigger for re-scanning.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoRecipeScannerModal(
    draft: ScannedRecipeDraft,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit,
    onRetakeCamera: () -> Unit,
    onPickGallery: () -> Unit,
    onSave: (ScannedRecipeDraft) -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Extracted Ingredients, 1 = Raw ML Kit OCR Text

    // Editable recipe fields
    var title by remember { mutableStateOf(draft.title) }
    var prepMinutes by remember { mutableStateOf(draft.prepMinutes.toString()) }
    var servings by remember { mutableStateOf(draft.servings.toString()) }
    var category by remember { mutableStateOf(draft.category) }
    var ingredients by remember { mutableStateOf(draft.ingredients) }
    var instructions by remember { mutableStateOf(draft.instructions) }

    // Dynamic nutritional calculations powered by NutritionEngine
    val currentServings = servings.toIntOrNull() ?: 1
    val computedNutrition = remember(ingredients, currentServings) {
        NutritionEngine.estimateNutritionForIngredients(ingredients, currentServings.coerceAtLeast(1))
    }

    // Add ingredient form states
    var showAddIngredientRow by remember { mutableStateOf(false) }
    var newIngName by remember { mutableStateOf("") }
    var newIngAmount by remember { mutableStateOf("100") }
    var newIngUnit by remember { mutableStateOf("g") }

    val commonUnits = listOf("g", "ml", "taza", "cda", "cdta", "unidad", "oz", "lb")

    // Category selection states
    val categories = listOf("Breakfast", "Lunch", "Dinner", "Snack")
    var categoryExpanded by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BrandSand),
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxSize(0.92f)
                .padding(vertical = 12.dp)
                .testTag("photo_recipe_scanner_modal")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top App Bar / Header
                Card(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(BrandCyan),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = BrandNavy,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEs) "Escáner OCR de Recetas" else "ML Kit Recipe Photo Scanner",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isEs) "Extraído y analizado sin conexión" else "Extracted & Parsed On-Device",
                                    fontSize = 11.sp,
                                    color = BrandCyan
                                )
                            }

                            // Dismiss button
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isEs) "Cerrar" else "Close",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Camera & Gallery Retake Trigger Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onRetakeCamera,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandCyan),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_retake_camera")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = BrandNavy,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    if (isEs) "Volver a Tomar" else "Retake Photo",
                                    color = BrandNavy,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }

                            OutlinedButton(
                                onClick = onPickGallery,
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                border = ButtonDefaults.outlinedButtonBorder(true).copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(Color.White.copy(alpha = 0.6f))
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_repick_gallery")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    if (isEs) "Elegir de Galería" else "Pick Gallery",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Tab Switcher: Extracted Ingredients vs Raw Extracted OCR Text
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = BrandNavy,
                            height = 3.dp
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(15.dp), tint = if (selectedTab == 0) BrandNavy else Color.Gray)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEs) "Ingredientes (${ingredients.size})" else "Extracted Ingredients (${ingredients.size})",
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == 0) BrandNavy else Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        modifier = Modifier.testTag("tab_extracted_ingredients")
                    )

                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Science, contentDescription = null, modifier = Modifier.size(15.dp), tint = if (selectedTab == 1) BrandNavy else Color.Gray)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEs) "Texto OCR Sin Procesar" else "Raw ML Kit OCR Text",
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == 1) BrandNavy else Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        modifier = Modifier.testTag("tab_raw_ocr_text")
                    )
                }

                // Scrollable Body Content
                Box(modifier = Modifier.weight(1f)) {
                    if (selectedTab == 0) {
                        // TAB 0: Extracted Ingredients Display Area & Nutritional Facts
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            // Live Nutritional Breakdown Card
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = BrandNavy),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("nutrition_facts_dashboard")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isEs) "ESTIMACIÓN NUTRICIONAL EN VIVO" else "LIVE NUTRITIONAL ESTIMATE",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandCyan
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(
                                            text = if (isEs) "Por Porción (${servings}x)" else "Per Serving (${servings}x)",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "${computedNutrition.calories} kcal",
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = if (isEs) {
                                                    "Calculado de ${ingredients.size} ingredientes"
                                                } else {
                                                    "Calculated from ${ingredients.size} ingredients"
                                                },
                                                fontSize = 10.sp,
                                                color = Color.White.copy(alpha = 0.7f)
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            NutrientChip(label = if (isEs) "Prot" else "Protein", value = "${computedNutrition.proteinGrams.toInt()}g", color = BrandMint)
                                            NutrientChip(label = "Carbs", value = "${computedNutrition.carbsGrams.toInt()}g", color = BrandCyan)
                                            NutrientChip(label = if (isEs) "Grasas" else "Fat", value = "${computedNutrition.fatGrams.toInt()}g", color = MacroFat)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Recipe Name & Category Row
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text(if (isEs) "Título de Receta (Detectado por OCR)" else "Recipe Title (Detected by OCR)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_recipe_title")
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = prepMinutes,
                                    onValueChange = { prepMinutes = it },
                                    label = { Text("Prep (min)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = servings,
                                    onValueChange = { servings = it },
                                    label = { Text(if (isEs) "Porciones" else "Servings") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = categoryExpanded,
                                    onExpandedChange = { categoryExpanded = it },
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    OutlinedTextField(
                                        value = localizedMealType(category, language),
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text(if (isEs) "Categoría" else "Category") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = categoryExpanded,
                                        onDismissRequest = { categoryExpanded = false }
                                    ) {
                                        categories.forEach { cat ->
                                            DropdownMenuItem(
                                                text = { Text(localizedMealType(cat, language)) },
                                                onClick = {
                                                    category = cat
                                                    categoryExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // --- EXTRACTED INGREDIENTS DISPLAY AREA ---
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("extracted_ingredients_display_area")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isEs) "Ingredientes Extraídos" else "Extracted Ingredients",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandNavy
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(BrandSand)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isEs) "${ingredients.size} detectados" else "${ingredients.size} detected",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandNavy
                                            )
                                        }

                                        Spacer(modifier = Modifier.weight(1f))

                                        TextButton(
                                            onClick = { showAddIngredientRow = !showAddIngredientRow },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("btn_toggle_add_ingredient")
                                        ) {
                                            Icon(
                                                imageVector = if (showAddIngredientRow) Icons.Default.Close else Icons.Default.Add,
                                                contentDescription = null,
                                                tint = BrandNavy,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (showAddIngredientRow) {
                                                    if (isEs) "Cancelar" else "Cancel"
                                                } else {
                                                    if (isEs) "+ Agregar" else "+ Add Item"
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandNavy
                                            )
                                        }
                                    }

                                    // Add Missing Ingredient Form
                                    if (showAddIngredientRow) {
                                        Card(
                                            shape = RoundedCornerShape(10.dp),
                                            colors = CardDefaults.cardColors(containerColor = BrandSand),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = if (isEs) "Agregar Ingrediente Faltante" else "Add Item Missed in Photo",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandNavy
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    OutlinedTextField(
                                                        value = newIngName,
                                                        onValueChange = { newIngName = it },
                                                        placeholder = { Text("Ej. Avena, Pollo", fontSize = 11.sp) },
                                                        singleLine = true,
                                                        modifier = Modifier
                                                            .weight(2f)
                                                            .testTag("input_new_ing_name")
                                                    )

                                                    OutlinedTextField(
                                                        value = newIngAmount,
                                                        onValueChange = { newIngAmount = it },
                                                        placeholder = { Text("100", fontSize = 11.sp) },
                                                        singleLine = true,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .testTag("input_new_ing_amount")
                                                    )

                                                    OutlinedTextField(
                                                        value = newIngUnit,
                                                        onValueChange = { newIngUnit = it },
                                                        placeholder = { Text("g", fontSize = 11.sp) },
                                                        singleLine = true,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .testTag("input_new_ing_unit")
                                                    )

                                                    Button(
                                                        onClick = {
                                                            if (newIngName.isNotBlank()) {
                                                                val amt = newIngAmount.toDoubleOrNull() ?: 100.0
                                                                ingredients = ingredients + RecipeIngredient(
                                                                    name = newIngName.trim(),
                                                                    amount = amt,
                                                                    unit = newIngUnit.trim().ifBlank { "g" }
                                                                )
                                                                newIngName = ""
                                                                newIngAmount = "100"
                                                                showAddIngredientRow = false
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = if (newIngName.isNotBlank() || newIngAmount.isNotBlank()) BrandBlueActive else BrandNavy
                                                        ),
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                        modifier = Modifier.testTag("btn_confirm_add_ingredient")
                                                    ) {
                                                        Icon(Icons.Default.Check, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Display list of extracted ingredients
                                    if (ingredients.isEmpty()) {
                                        Text(
                                            text = if (isEs) {
                                                "No se detectaron ingredientes. Toca '+ Agregar' para añadirlos."
                                            } else {
                                                "No ingredients detected. Tap '+ Add Item' to insert ingredients."
                                            },
                                            fontSize = 12.sp,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(vertical = 12.dp)
                                        )
                                    } else {
                                        ingredients.forEachIndexed { index, ing ->
                                            IngredientRowItem(
                                                ingredient = ing,
                                                language = language,
                                                onDelete = {
                                                    ingredients = ingredients.toMutableList().also { it.removeAt(index) }
                                                },
                                                onUpdate = { updated ->
                                                    ingredients = ingredients.toMutableList().also { it[index] = updated }
                                                }
                                            )
                                            if (index < ingredients.size - 1) {
                                                HorizontalDivider(color = BrandSand.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 4.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Cooking Instructions Section
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (isEs) "Pasos de Preparación (${instructions.size})" else "Preparation Steps (${instructions.size})",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandNavy
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    instructions.forEachIndexed { idx, step ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(BrandCyan.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${idx + 1}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = BrandNavy
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = step,
                                                fontSize = 12.sp,
                                                color = Color.DarkGray,
                                                lineHeight = 16.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // TAB 1: Raw ML Kit OCR Extracted Text Display Area
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("raw_ocr_text_display_container")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Science,
                                            contentDescription = null,
                                            tint = BrandNavy,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isEs) "Texto OCR ML Kit en Dispositivo" else "On-Device ML Kit OCR Raw Stream",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = BrandNavy
                                        )
                                        Spacer(modifier = Modifier.weight(1f))

                                        // Copy raw text button
                                        IconButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText("Recipe OCR Text", draft.rawOcrText)
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(
                                                    context,
                                                    if (isEs) "¡Texto OCR copiado al portapapeles!" else "OCR text copied to clipboard!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            modifier = Modifier.testTag("btn_copy_ocr_text")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = if (isEs) "Copiar Texto OCR" else "Copy OCR Text",
                                                tint = BrandNavy,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(BrandSand)
                                            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                            .padding(12.dp)
                                            .testTag("raw_ocr_text_display")
                                    ) {
                                        Text(
                                            text = draft.rawOcrText.ifBlank {
                                                if (isEs) "No se detectó texto en la imagen." else "No raw text detected from image."
                                            },
                                            fontSize = 12.sp,
                                            color = Color.Black,
                                            lineHeight = 18.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF047857),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isEs) {
                                                "Texto transcrito en el dispositivo sin latencia en la nube."
                                            } else {
                                                "Text transcribed on-device with zero cloud latency."
                                            },
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Footer Action Bar
                Card(
                    shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_discard_scan")
                        ) {
                            Text(if (isEs) "Descartar" else "Discard", color = Color.Gray, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                val cal = computedNutrition.calories
                                val p = computedNutrition.proteinGrams
                                val c = computedNutrition.carbsGrams
                                val f = computedNutrition.fatGrams

                                onSave(
                                    draft.copy(
                                        title = title.trim().ifBlank { draft.title },
                                        prepMinutes = prepMinutes.toIntOrNull() ?: draft.prepMinutes,
                                        servings = currentServings,
                                        category = category,
                                        ingredients = ingredients,
                                        instructions = instructions,
                                        calories = cal,
                                        proteinGrams = p,
                                        carbsGrams = c,
                                        fatGrams = f
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (title.isNotBlank() || ingredients.isNotEmpty()) BrandBlueActive else BrandNavy
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("btn_save_scanned_recipe")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = BrandCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isEs) "Guardar Receta" else "Save to Library",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual extracted ingredient item card with amount badge, name, inline quantity editor,
 * and remove action.
 */
@Composable
private fun IngredientRowItem(
    ingredient: RecipeIngredient,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDelete: () -> Unit,
    onUpdate: (RecipeIngredient) -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    var isEditing by remember { mutableStateOf(false) }
    var editAmount by remember { mutableStateOf(formatQty(ingredient.amount)) }
    var editName by remember { mutableStateOf(ingredient.name) }
    var editUnit by remember { mutableStateOf(ingredient.unit) }

    if (isEditing) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .background(BrandSand.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    singleLine = true,
                    label = { Text(if (isEs) "Ingrediente" else "Ingredient") },
                    modifier = Modifier.weight(2f)
                )
                OutlinedTextField(
                    value = editAmount,
                    onValueChange = { editAmount = it },
                    singleLine = true,
                    label = { Text(if (isEs) "Cant." else "Qty") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = editUnit,
                    onValueChange = { editUnit = it },
                    singleLine = true,
                    label = { Text(if (isEs) "Unid." else "Unit") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { isEditing = false }) {
                    Text(if (isEs) "Cancelar" else "Cancel", fontSize = 11.sp, color = Color.Gray)
                }
                Button(
                    onClick = {
                        val parsedAmt = editAmount.toDoubleOrNull() ?: ingredient.amount
                        onUpdate(
                            ingredient.copy(
                                name = editName.trim().ifBlank { ingredient.name },
                                amount = parsedAmt,
                                unit = editUnit.trim().ifBlank { ingredient.unit }
                            )
                        )
                        isEditing = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (editName.isNotBlank() || editAmount.isNotBlank()) BrandBlueActive else BrandNavy
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(if (isEs) "Listo" else "Done", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(BrandCyan.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${formatQty(ingredient.amount)} ${localizedUnitLabel(ingredient.unit, language)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavy
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = ingredient.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = BrandNavy,
                modifier = Modifier.weight(1f)
            )

            // Edit button
            IconButton(
                onClick = { isEditing = true },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = if (isEs) "Editar Ingrediente" else "Edit Ingredient",
                    tint = Color.Gray,
                    modifier = Modifier.size(15.dp)
                )
            }

            // Delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = if (isEs) "Eliminar Ingrediente" else "Delete Ingredient",
                    tint = Color.Gray.copy(alpha = 0.7f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun NutrientChip(label: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = label, fontSize = 9.sp, color = Color.White.copy(alpha = 0.75f))
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
