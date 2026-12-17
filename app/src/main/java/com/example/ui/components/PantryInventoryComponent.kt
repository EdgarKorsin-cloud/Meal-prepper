package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.RecipeScannerHelper
import com.example.data.CommonIngredientNutritionCatalog
import com.example.data.NutritionEngine
import com.example.data.model.InventoryItemEntity
import com.example.data.model.RecipeIngredient
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.canonicalPantryCategoryKey
import com.example.ui.i18n.localizedPantryCategory
import com.example.ui.i18n.localizedUnitLabel
import com.example.ui.theme.BrandBlueActive
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandSand
import com.example.ui.theme.MacroCalorie
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.MacroFat
import com.example.ui.theme.MacroProtein
import kotlinx.coroutines.launch
import java.time.LocalDate

val PANTRY_CATEGORIES = listOf("All", "Produce", "Protein", "Dairy", "Grains & Pasta", "Pantry & Spices", "Other")
val PANTRY_UNITS = listOf("g", "oz", "cups", "units", "pcs", "ml", "tbsp", "tsp")

fun isItemExpiringSoon(item: InventoryItemEntity, today: LocalDate = LocalDate.now()): Boolean {
    val exp = item.expiryDate?.trim()
    if (exp.isNullOrBlank()) return false
    return try {
        val expDate = LocalDate.parse(exp)
        val daysUntil = java.time.temporal.ChronoUnit.DAYS.between(today, expDate)
        daysUntil in 0..3
    } catch (_: Exception) {
        exp.contains("1 day", ignoreCase = true) ||
            exp.contains("2 day", ignoreCase = true) ||
            exp.contains("3 day", ignoreCase = true) ||
            exp.contains("1 día", ignoreCase = true) ||
            exp.contains("2 día", ignoreCase = true) ||
            exp.contains("3 día", ignoreCase = true)
    }
}

/**
 * Reusable, production-grade UI component to track pantry inventory items in Room.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryInventoryComponent(
    kitchenName: String,
    inventory: List<InventoryItemEntity>,
    onAddItem: (
        name: String,
        category: String,
        quantity: Double,
        unit: String,
        expiryDate: String?,
        calories: Int?,
        proteinGrams: Double?,
        carbsGrams: Double?,
        fatGrams: Double?
    ) -> Unit,
    onUpdateItem: (item: InventoryItemEntity) -> Unit,
    onDeleteItem: (item: InventoryItemEntity) -> Unit,
    onIncrementQuantity: (item: InventoryItemEntity) -> Unit,
    onDecrementQuantity: (item: InventoryItemEntity) -> Unit,
    onOpenScanner: (() -> Unit)? = null,
    language: AppLanguage = AppLanguage.ES_LATAM,
    modifier: Modifier = Modifier
) {
    val isEs = language == AppLanguage.ES_LATAM
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showExpiringOnly by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var itemToDelete by remember { mutableStateOf<InventoryItemEntity?>(null) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val filteredItems = remember(inventory, searchQuery, selectedCategory, showExpiringOnly, language) {
        val today = LocalDate.now()
        inventory.filter { item ->
            val matchesCategory = selectedCategory == "All" ||
                item.category.equals(selectedCategory, ignoreCase = true) ||
                canonicalPantryCategoryKey(item.category).equals(selectedCategory, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                item.name.contains(searchQuery.trim(), ignoreCase = true) ||
                item.category.contains(searchQuery.trim(), ignoreCase = true) ||
                localizedPantryCategory(item.category, language).contains(searchQuery.trim(), ignoreCase = true)
            val matchesExpiry = !showExpiringOnly || isItemExpiringSoon(item, today)
            matchesCategory && matchesSearch && matchesExpiry
        }
    }

    val expiringSoonCount = remember(inventory) {
        val today = LocalDate.now()
        inventory.count { isItemExpiringSoon(it, today) }
    }

    fun jumpToInventoryList(filterExpiringOnly: Boolean = false) {
        selectedCategory = "All"
        searchQuery = ""
        showExpiringOnly = filterExpiringOnly && expiringSoonCount > 0
        coroutineScope.launch {
            listState.animateScrollToItem(2)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BrandSand)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Tappable Header Stats Card ("Total Items" & "Expiring Soon" -> Jumps to Inventory / Despensa List)
            item(key = "pantry_header_stats_card") {
                Card(
                    onClick = { jumpToInventoryList(filterExpiringOnly = false) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                        .testTag("pantry_header_stats_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandNavy),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = kitchenName.uppercase(),
                                    color = BrandCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = if (isEs) "${inventory.size} Ingredientes en Despensa" else "${inventory.size} Ingredients in Stock",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isEs) "Toca para ir a la lista de Despensa ↓" else "Tap to view Despensa / Inventory list ↓",
                                    color = BrandCyan.copy(alpha = 0.9f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(BrandCyan.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Kitchen,
                                    contentDescription = null,
                                    tint = BrandCyan,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PantryMetricBadge(
                                label = if (isEs) "Artículos Totales" else "Total Items",
                                value = "${inventory.size}",
                                color = BrandCyan,
                                onClick = { jumpToInventoryList(filterExpiringOnly = false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pantry_total_items_badge")
                            )
                            PantryMetricBadge(
                                label = if (isEs) "Por Vencer" else "Expiring Soon",
                                value = if (isEs) "$expiringSoonCount art." else "$expiringSoonCount items",
                                color = if (expiringSoonCount > 0) BrandOrange else BrandMint,
                                onClick = { jumpToInventoryList(filterExpiringOnly = expiringSoonCount > 0) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pantry_expiring_soon_badge")
                            )
                        }

                        if (onOpenScanner != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onOpenScanner,
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BrandCyan.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_pantry_scan_card_camerax")
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEs) "Escanear Lista de Ingredientes con CameraX" else "Scan Ingredients List with CameraX",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 2. Nutritional Summary Card
            item(key = "pantry_nutritional_summary") {
                PantryNutritionalSummaryCard(
                    inventory = inventory,
                    language = language,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 3. Inventory / Despensa List Header + Search + Category Chips
            item(key = "pantry_inventory_list_anchor") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("pantry_inventory_list_header"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isEs) "Lista de Despensa (${filteredItems.size})" else "Inventory / Despensa List (${filteredItems.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavy
                        )

                        if (showExpiringOnly) {
                            FilterChip(
                                selected = true,
                                onClick = { showExpiringOnly = false },
                                label = {
                                    Text(
                                        text = if (isEs) "Por Vencer ✕" else "Expiring Soon ✕",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandOrange,
                                    selectedLabelColor = Color.White
                                )
                            )
                        } else if (listState.firstVisibleItemIndex >= 2) {
                            TextButton(
                                onClick = { coroutineScope.launch { listState.animateScrollToItem(0) } },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isEs) "↑ Resumen" else "↑ Overview",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandNavy
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = if (isEs) "Buscar ingredientes (ej. Pollo, Arroz)..." else "Search ingredients (e.g. Chicken, Rice)...",
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = if (isEs) "Buscar" else "Search",
                                tint = BrandNavy,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = if (isEs) "Limpiar" else "Clear",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = BrandNavy,
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("pantry_search_input")
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(PANTRY_CATEGORIES) { cat ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                label = {
                                    Text(
                                        text = localizedPantryCategory(cat, language),
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandNavy,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White,
                                    labelColor = BrandNavy
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) BrandNavy else Color(0xFFCBD5E1)
                                ),
                                modifier = Modifier.testTag("pantry_filter_${cat.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }
            }

            // 4. Ingredients List or Empty State
            if (filteredItems.isEmpty()) {
                item(key = "pantry_empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(BrandNavy.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Kitchen,
                                    contentDescription = null,
                                    tint = BrandNavy,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text(
                                text = when {
                                    showExpiringOnly -> if (isEs) "No hay artículos por vencer en 3 días" else "No expiring items within 3 days"
                                    searchQuery.isNotEmpty() -> if (isEs) "Sin ingredientes que coincidan con '$searchQuery'" else "No ingredients matching '$searchQuery'"
                                    else -> if (isEs) "No hay ingredientes en esta categoría" else "No ingredients in this category"
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )
                            Text(
                                text = if (isEs) "Agrega ingredientes para controlar cantidades, fechas y macros." else "Add ingredients to track quantities and calculate nutrition.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                lineHeight = 16.sp
                            )
                            if (showExpiringOnly) {
                                OutlinedButton(onClick = { showExpiringOnly = false }) {
                                    Text(if (isEs) "Mostrar Todos" else "Show All Items", color = BrandNavy, fontWeight = FontWeight.Bold)
                                }
                            }
                            Button(
                                onClick = { showAddDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("empty_add_ingredient_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEs) "Agregar Ingrediente" else "Add Ingredient", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        PantryItemCard(
                            item = item,
                            language = language,
                            onIncrement = { onIncrementQuantity(item) },
                            onDecrement = { onDecrementQuantity(item) },
                            onEdit = { itemToEdit = item },
                            onDelete = { itemToDelete = item }
                        )
                    }
                }
            }
        }

        // Floating Action Button to Add Ingredient
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = BrandNavy,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_ingredient_fab")
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = if (isEs) "Agregar Ingrediente" else "Add Ingredient",
                tint = BrandCyan
            )
        }

        // --- DIALOG: ADD INGREDIENT ---
        if (showAddDialog) {
            AddEditIngredientDialog(
                title = if (isEs) "Agregar Ingrediente a Despensa" else "Add Ingredient to Pantry",
                confirmButtonLabel = if (isEs) "Agregar a Despensa" else "Add to Pantry",
                initialName = "",
                initialCategory = if (selectedCategory != "All") selectedCategory else "Produce",
                initialQuantity = "200",
                initialUnit = "g",
                initialExpiry = "",
                isEditMode = false,
                language = language,
                onDismiss = { showAddDialog = false },
                onConfirm = { name, cat, qty, unit, exp, cal, prot, carbs, fat ->
                    onAddItem(name, cat, qty, unit, exp, cal, prot, carbs, fat)
                    showAddDialog = false
                }
            )
        }

        // --- DIALOG: EDIT INGREDIENT ---
        itemToEdit?.let { item ->
            val currentMacros = NutritionEngine.resolveInventoryItemNutrition(item)
            AddEditIngredientDialog(
                title = if (isEs) "Editar Ingrediente" else "Edit Ingredient",
                confirmButtonLabel = if (isEs) "Guardar Cambios" else "Save Changes",
                initialName = item.name,
                initialCategory = item.category,
                initialQuantity = formatQtyString(item.quantity),
                initialUnit = item.unit,
                initialExpiry = item.expiryDate ?: "",
                initialCalories = currentMacros.calories,
                initialProtein = currentMacros.proteinGrams,
                initialCarbs = currentMacros.carbsGrams,
                initialFat = currentMacros.fatGrams,
                isEditMode = true,
                language = language,
                onDismiss = { itemToEdit = null },
                onConfirm = { name, cat, qty, unit, exp, cal, prot, carbs, fat ->
                    val updated = item.copy(
                        name = name.trim(),
                        category = cat,
                        quantity = qty,
                        unit = unit,
                        expiryDate = exp?.ifBlank { null },
                        updatedAt = System.currentTimeMillis(),
                        calories = cal,
                        proteinGrams = prot,
                        carbsGrams = carbs,
                        fatGrams = fat
                    )
                    onUpdateItem(updated)
                    itemToEdit = null
                }
            )
        }

        // --- DIALOG: CONFIRM DELETE ---
        itemToDelete?.let { item ->
            AlertDialog(
                onDismissRequest = { itemToDelete = null },
                title = {
                    Text(
                        text = if (isEs) "¿Eliminar Ingrediente?" else "Remove Ingredient?",
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                },
                text = {
                    Text(
                        text = if (isEs) {
                            "¿Seguro que deseas eliminar '${item.name}' (${formatQtyString(item.quantity)} ${localizedUnitLabel(item.unit, language)}) de tu despensa?"
                        } else {
                            "Are you sure you want to remove '${item.name}' (${formatQtyString(item.quantity)} ${item.unit}) from your kitchen pantry?"
                        },
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteItem(item)
                            itemToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text(if (isEs) "Eliminar" else "Remove", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { itemToDelete = null }) {
                        Text(if (isEs) "Cancelar" else "Cancel")
                    }
                }
            )
        }
    }
}

/**
 * Individual Ingredient Item Card with Expiration Date positioned cleanly directly under the name
 * (prevents truncation on Samsung S25 Ultra and narrow screens), all 4 macro nutrient chips,
 * and quick quantity stepper.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantryItemCard(
    item: InventoryItemEntity,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    language: AppLanguage = AppLanguage.ES_LATAM,
    modifier: Modifier = Modifier
) {
    val isEs = language == AppLanguage.ES_LATAM
    val isSoon = remember(item.expiryDate) { isItemExpiringSoon(item) }
    val itemMacros = remember(
        item.id,
        item.name,
        item.quantity,
        item.unit,
        item.calories,
        item.proteinGrams,
        item.carbsGrams,
        item.fatGrams
    ) {
        NutritionEngine.resolveInventoryItemNutrition(item)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("pantry_item_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Top Row: Avatar + Name + Expiration Date below Name + Edit/Delete buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(BrandSand),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getPantryCategoryIcon(item.category),
                        contentDescription = localizedPantryCategory(item.category, language),
                        tint = BrandNavy,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = BrandNavy,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Expiration Date placed directly UNDER the item name for full horizontal readability
                    if (!item.expiryDate.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSoon) BrandOrange.copy(alpha = 0.16f)
                                    else BrandCyan.copy(alpha = 0.15f)
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                .testTag("pantry_item_expiry_${item.id}")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isSoon) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFC2410C),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = if (isEs) "Vence: ${item.expiryDate}" else "Exp: ${item.expiryDate}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSoon) Color(0xFFC2410C) else BrandNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Text(
                        text = localizedPantryCategory(item.category, language),
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("btn_edit_ingredient_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = if (isEs) "Editar Ingrediente" else "Edit Ingredient",
                            tint = BrandNavy.copy(alpha = 0.75f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("btn_delete_ingredient_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = if (isEs) "Eliminar Ingrediente" else "Remove Ingredient",
                            tint = Color.Gray.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = BrandSand.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Row: All 4 Macro Nutrient Chips + Quantity Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FlowRow(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pantry_item_macros_${item.id}"),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ItemMacroBadge(
                        text = "${itemMacros.calories} kcal",
                        color = MacroCalorie
                    )
                    ItemMacroBadge(
                        text = "P ${formatMacroShort(itemMacros.proteinGrams)}g",
                        color = MacroProtein
                    )
                    ItemMacroBadge(
                        text = "C ${formatMacroShort(itemMacros.carbsGrams)}g",
                        color = MacroCarbs
                    )
                    ItemMacroBadge(
                        text = "${if (isEs) "G" else "F"} ${formatMacroShort(itemMacros.fatGrams)}g",
                        color = MacroFat
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Quantity Stepper: [-] [qty unit] [+]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(BrandSand)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    IconButton(
                        onClick = onDecrement,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = if (isEs) "Disminuir Cantidad" else "Decrease Quantity",
                            tint = BrandNavy,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = "${formatQtyString(item.quantity)} ${localizedUnitLabel(item.unit, language)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    IconButton(
                        onClick = onIncrement,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = if (isEs) "Aumentar Cantidad" else "Increase Quantity",
                            tint = BrandNavy,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemMacroBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1
        )
    }
}

/**
 * Dialog component supporting both ADDING and EDITING an ingredient with editable + auto-filled macros.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditIngredientDialog(
    title: String,
    confirmButtonLabel: String,
    initialName: String,
    initialCategory: String,
    initialQuantity: String,
    initialUnit: String,
    initialExpiry: String,
    initialCalories: Int = 0,
    initialProtein: Double = 0.0,
    initialCarbs: Double = 0.0,
    initialFat: Double = 0.0,
    isEditMode: Boolean = false,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        category: String,
        quantity: Double,
        unit: String,
        expiry: String?,
        calories: Int,
        proteinGrams: Double,
        carbsGrams: Double,
        fatGrams: Double
    ) -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    var name by remember { mutableStateOf(initialName) }
    var category by remember { mutableStateOf(canonicalPantryCategoryKey(initialCategory).let { if (it == "All") "Other" else it }) }
    var quantity by remember { mutableStateOf(initialQuantity) }
    var unit by remember { mutableStateOf(initialUnit) }
    var expiry by remember { mutableStateOf(initialExpiry) }

    var caloriesText by remember {
        mutableStateOf(if (isEditMode && initialCalories > 0) initialCalories.toString() else "")
    }
    var proteinText by remember {
        mutableStateOf(if (isEditMode && initialProtein > 0.0) formatMacroShort(initialProtein) else "")
    }
    var carbsText by remember {
        mutableStateOf(if (isEditMode && initialCarbs > 0.0) formatMacroShort(initialCarbs) else "")
    }
    var fatText by remember {
        mutableStateOf(if (isEditMode && initialFat > 0.0) formatMacroShort(initialFat) else "")
    }
    var macrosManuallyEdited by remember { mutableStateOf(isEditMode) }
    var autoFilledMatchedCatalog by remember { mutableStateOf(false) }

    LaunchedEffect(name, quantity, unit, macrosManuallyEdited) {
        if (!macrosManuallyEdited && name.trim().length >= 2) {
            val q = quantity.toDoubleOrNull() ?: 1.0
            val matchedCatalog = NutritionEngine.findMatchInCatalog(name) != null
            val est = NutritionEngine.estimateNutritionForIngredients(
                listOf(RecipeIngredient(name = name.trim(), amount = q, unit = unit)),
                servings = 1
            )
            autoFilledMatchedCatalog = matchedCatalog
            caloriesText = est.calories.toString()
            proteinText = formatMacroShort(est.proteinGrams)
            carbsText = formatMacroShort(est.carbsGrams)
            fatText = formatMacroShort(est.fatGrams)
        } else if (!macrosManuallyEdited && name.trim().length < 2) {
            autoFilledMatchedCatalog = false
        }
    }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var unitDropdownExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, fontWeight = FontWeight.Bold, color = BrandNavy) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                errorMessage?.let { error ->
                    Text(text = error, color = Color(0xFFEF4444), fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                }

                // Ingredient Name with real-time food catalog matching
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                        macrosManuallyEdited = false
                        if (it.length >= 3) {
                            val detectedCat = RecipeScannerHelper.classifyPantryCategory(it)
                            if (detectedCat != "Other") {
                                category = detectedCat
                            }
                        }
                    },
                    label = { Text(if (isEs) "Nombre del Ingrediente" else "Ingredient Name") },
                    placeholder = { Text(if (isEs) "Ej. Pechuga de Pollo, Aguacate, Arroz" else "e.g. Chicken Breast, Avocado, Brown Rice") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ingredient_name_input")
                )

                // Quick Auto-fill Suggestion Chips from Food Catalog
                val quickMatches = remember(name) {
                    if (name.length >= 2) {
                        CommonIngredientNutritionCatalog.list.filter {
                            it.name.contains(name.trim(), ignoreCase = true) ||
                                it.normalizedName.contains(name.trim().lowercase()) ||
                                it.searchKeywords.contains(name.trim().lowercase())
                        }.take(4)
                    } else emptyList()
                }

                if (quickMatches.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isEs) "Autocompletar del catálogo nutricional:" else "Auto-fill from nutrition catalog:",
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
                        items(quickMatches) { match ->
                            SuggestionChip(
                                onClick = {
                                    name = match.name.substringBefore(" (")
                                    category = RecipeScannerHelper.classifyPantryCategory(match.name)
                                    unit = match.defaultUnit
                                    macrosManuallyEdited = false
                                    errorMessage = null
                                },
                                label = {
                                    Text(
                                        text = "${match.name.substringBefore(" (")} (${match.caloriesPer100g} kcal)",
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

                Spacer(modifier = Modifier.height(10.dp))

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = localizedPantryCategory(category, language),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(if (isEs) "Categoría" else "Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        PANTRY_CATEGORIES.filter { it != "All" }.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(localizedPantryCategory(cat, language)) },
                                onClick = {
                                    category = cat
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quantity & Unit Row
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = {
                            quantity = it
                            macrosManuallyEdited = false
                            errorMessage = null
                        },
                        label = { Text(if (isEs) "Cantidad" else "Quantity") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ingredient_quantity_input")
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    ExposedDropdownMenuBox(
                        expanded = unitDropdownExpanded,
                        onExpandedChange = { unitDropdownExpanded = !unitDropdownExpanded },
                        modifier = Modifier.width(120.dp)
                    ) {
                        OutlinedTextField(
                            value = localizedUnitLabel(unit, language),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(if (isEs) "Unidad" else "Unit") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = unitDropdownExpanded,
                            onDismissRequest = { unitDropdownExpanded = false }
                        ) {
                            PANTRY_UNITS.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(localizedUnitLabel(u, language)) },
                                    onClick = {
                                        unit = u
                                        macrosManuallyEdited = false
                                        unitDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Auto-filled Nutrition Banner + Editable Macro Fields
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ingredient_autofill_nutrition_card"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (autoFilledMatchedCatalog) BrandMint.copy(alpha = 0.12f) else BrandSand.copy(alpha = 0.6f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (autoFilledMatchedCatalog) BrandMint.copy(alpha = 0.4f) else Color(0xFFCBD5E1)
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (autoFilledMatchedCatalog) Color(0xFF047857) else BrandNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    autoFilledMatchedCatalog && isEs -> "Macronutrientes autocompletados (${quantity.ifEmpty { "1" }} ${localizedUnitLabel(unit, language)})"
                                    autoFilledMatchedCatalog -> "Auto-filled Nutrition (${quantity.ifEmpty { "1" }} $unit)"
                                    isEs -> "Macronutrientes del Ingrediente"
                                    else -> "Ingredient Macronutrients"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (autoFilledMatchedCatalog) Color(0xFF047857) else BrandNavy
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = caloriesText,
                                onValueChange = {
                                    caloriesText = it
                                    macrosManuallyEdited = true
                                },
                                label = { Text("Kcal", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ingredient_calories_input")
                            )
                            OutlinedTextField(
                                value = proteinText,
                                onValueChange = {
                                    proteinText = it
                                    macrosManuallyEdited = true
                                },
                                label = { Text("P (g)", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ingredient_protein_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = carbsText,
                                onValueChange = {
                                    carbsText = it
                                    macrosManuallyEdited = true
                                },
                                label = { Text("C (g)", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ingredient_carbs_input")
                            )
                            OutlinedTextField(
                                value = fatText,
                                onValueChange = {
                                    fatText = it
                                    macrosManuallyEdited = true
                                },
                                label = { Text(if (isEs) "G (g)" else "F (g)", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ingredient_fat_input")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Optional Expiration Date
                OutlinedTextField(
                    value = expiry,
                    onValueChange = { expiry = it },
                    label = { Text(if (isEs) "Fecha de Vencimiento (opcional)" else "Optional Expiration / Best By") },
                    placeholder = { Text(if (isEs) "Ej. 2026-11-20 o en 5 días" else "e.g. 2026-11-20 or in 5 days") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = if (isEs) "Por favor ingresa el nombre del ingrediente." else "Please enter an ingredient name."
                        return@Button
                    }
                    val qty = quantity.toDoubleOrNull()
                    if (qty == null || qty <= 0.0) {
                        errorMessage = if (isEs) "Por favor ingresa una cantidad válida mayor a 0." else "Please enter a valid positive quantity."
                        return@Button
                    }
                    val fallbackEst = NutritionEngine.estimateNutritionForIngredients(
                        listOf(RecipeIngredient(name = name.trim(), amount = qty, unit = unit)),
                        servings = 1
                    )
                    val finalCal = caloriesText.toIntOrNull() ?: fallbackEst.calories
                    val finalProt = proteinText.toDoubleOrNull() ?: fallbackEst.proteinGrams
                    val finalCarbs = carbsText.toDoubleOrNull() ?: fallbackEst.carbsGrams
                    val finalFat = fatText.toDoubleOrNull() ?: fallbackEst.fatGrams

                    onConfirm(
                        name.trim(),
                        category,
                        qty,
                        unit,
                        expiry.trim().ifEmpty { null },
                        finalCal,
                        finalProt,
                        finalCarbs,
                        finalFat
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (name.isNotBlank() || quantity.isNotBlank() || expiry.isNotBlank()) BrandBlueActive else BrandNavy
                ),
                modifier = Modifier.testTag("save_ingredient_button")
            ) {
                Text(confirmButtonLabel, fontWeight = FontWeight.Bold)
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
private fun PantryMetricBadge(
    label: String,
    value: String,
    color: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
                Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
            }
            if (onClick != null) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = label,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

fun getPantryCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "produce", "vegetables", "fruits" -> Icons.Default.Spa
        "protein", "proteins" -> Icons.Default.Fastfood
        "dairy", "dairy/eggs" -> Icons.Default.Egg
        "grains & pasta", "grains" -> Icons.Default.Grass
        "pantry & spices", "pantry" -> Icons.Default.LocalDrink
        else -> Icons.Default.Kitchen
    }
}

fun formatQtyString(qty: Double): String {
    return if (qty % 1.0 == 0.0) qty.toInt().toString() else "%.1f".format(qty)
}

private fun formatMacroShort(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else "%.1f".format(rounded)
}

/**
 * Dedicated nutritional summary card that calculates total calories, protein, carbs,
 * and fat based on all ingredients currently stored in the pantry inventory.
 */
@Composable
fun PantryNutritionalSummaryCard(
    inventory: List<InventoryItemEntity>,
    language: AppLanguage = AppLanguage.ES_LATAM,
    modifier: Modifier = Modifier
) {
    val isEs = language == AppLanguage.ES_LATAM
    var expandedBreakdown by remember { mutableStateOf(false) }
    val summary = remember(inventory) {
        NutritionEngine.calculateNutritionalSummaryForInventory(inventory)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pantry_nutritional_summary_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BrandMint.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = if (isEs) "Nutrición de Despensa" else "Pantry Nutrition",
                        tint = Color(0xFF047857),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEs) "Reservas Nutricionales" else "Pantry Nutritional Reserves",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                    Text(
                        text = if (isEs) "Energía y macros totales en tu cocina" else "Real-time energy & macro totals in kitchen",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrandCyan.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val daysFuel = if (summary.totalCalories > 0) {
                        val daysStr = "%.1f".format(summary.totalCalories / 2000.0)
                        if (isEs) "$daysStr días" else "$daysStr days fuel"
                    } else {
                        if (isEs) "Vacío" else "Empty"
                    }
                    Text(
                        text = daysFuel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isEs) "ENERGÍA TOTAL" else "TOTAL ENERGY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "${"%,d".format(summary.totalCalories)} kcal",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MacroCalorie
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MacroPill(
                        label = if (isEs) "Proteína" else "Protein",
                        value = "${summary.totalProteinGrams.toInt()}g",
                        color = MacroProtein
                    )
                    MacroPill(
                        label = if (isEs) "Carbos" else "Carbs",
                        value = "${summary.totalCarbsGrams.toInt()}g",
                        color = MacroCarbs
                    )
                    MacroPill(
                        label = if (isEs) "Grasas" else "Fat",
                        value = "${summary.totalFatGrams.toInt()}g",
                        color = MacroFat
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val protCals = summary.totalProteinGrams * 4.0
            val carbCals = summary.totalCarbsGrams * 4.0
            val fatCals = summary.totalFatGrams * 9.0
            val totalMacroCals = (protCals + carbCals + fatCals).coerceAtLeast(1.0)

            val protPct = (protCals / totalMacroCals).toFloat()
            val carbPct = (carbCals / totalMacroCals).toFloat()
            val fatPct = (fatCals / totalMacroCals).toFloat()

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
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

                Spacer(modifier = Modifier.height(6.dp))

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
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = BrandSand)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { expandedBreakdown = !expandedBreakdown }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (expandedBreakdown) {
                        if (isEs) "Ocultar desglose por categoría" else "Hide category breakdown"
                    } else {
                        if (isEs) {
                            "Ver desglose por categoría (${summary.categoryBreakdown.size})"
                        } else {
                            "View breakdown by category (${summary.categoryBreakdown.size})"
                        }
                    },
                    fontSize = 11.sp,
                    color = BrandNavy,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = if (expandedBreakdown) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = BrandNavy,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (expandedBreakdown) {
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    summary.categoryBreakdown.forEach { (cat, data) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(BrandSand.copy(alpha = 0.5f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = localizedPantryCategory(cat, language),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (isEs) {
                                    "${data.itemCount} art. • ${data.calories} kcal • ${data.protein.toInt()}P/${data.carbs.toInt()}C/${data.fat.toInt()}G"
                                } else {
                                    "${data.itemCount} items • ${data.calories} kcal • ${data.protein.toInt()}P/${data.carbs.toInt()}C/${data.fat.toInt()}F"
                                },
                                fontSize = 10.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = label, fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
