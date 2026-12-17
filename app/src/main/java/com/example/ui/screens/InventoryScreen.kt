package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.NutritionEngine
import com.example.data.model.KitchenEntity
import com.example.data.model.InventoryItemEntity
import com.example.ui.MealPrepperViewModel
import com.example.ui.components.PantryInventoryComponent
import com.example.ui.i18n.AppLanguage

val CATEGORIES = listOf("All", "Produce", "Protein", "Dairy", "Grains & Pasta", "Pantry & Spices", "Other")
val UNITS = listOf("g", "oz", "cups", "units", "pcs", "ml", "tbsp", "tsp")

fun formatQty(qty: Double): String {
    return if (qty % 1.0 == 0.0) qty.toInt().toString() else "%.1f".format(qty)
}

@Composable
fun InventoryScreen(
    viewModel: MealPrepperViewModel,
    activeKitchen: KitchenEntity?,
    inventory: List<InventoryItemEntity>,
    onOpenLiveCameraScanner: () -> Unit = {}
) {
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val fallbackKitchenName = if (currentLanguage == AppLanguage.ES_LATAM) "Despensa de Cocina" else "Kitchen Pantry"

    PantryInventoryComponent(
        kitchenName = activeKitchen?.name ?: fallbackKitchenName,
        inventory = inventory,
        language = currentLanguage,
        onAddItem = { name, cat, qty, unit, exp, cal, prot, carbs, fat ->
            viewModel.addInventoryItem(name, cat, qty, unit, exp, cal, prot, carbs, fat)
        },
        onUpdateItem = { item ->
            viewModel.updateInventoryItem(item)
        },
        onDeleteItem = { item ->
            viewModel.deleteInventoryItem(item)
        },
        onIncrementQuantity = { item ->
            val step = if (item.unit == "g" || item.unit == "ml") 50.0 else 1.0
            val updated = NutritionEngine.recalculateNutritionForQuantityChange(item, item.quantity + step)
            viewModel.updateInventoryItem(updated)
        },
        onDecrementQuantity = { item ->
            val step = if (item.unit == "g" || item.unit == "ml") 50.0 else 1.0
            val newQty = (item.quantity - step).coerceAtLeast(0.0)
            if (newQty <= 0.0) {
                viewModel.deleteInventoryItem(item)
            } else {
                val updated = NutritionEngine.recalculateNutritionForQuantityChange(item, newQty)
                viewModel.updateInventoryItem(updated)
            }
        },
        onOpenScanner = onOpenLiveCameraScanner
    )
}
