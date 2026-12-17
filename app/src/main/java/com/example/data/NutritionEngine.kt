package com.example.data

import com.example.data.model.IngredientNutritionEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.RecipeIngredient

data class NutritionEstimate(
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val fiberGrams: Double = 0.0
)

data class CategoryNutrition(
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val itemCount: Int
)

data class PantryNutritionalSummary(
    val totalCalories: Int,
    val totalProteinGrams: Double,
    val totalCarbsGrams: Double,
    val totalFatGrams: Double,
    val totalFiberGrams: Double = 0.0,
    val totalItemsTracked: Int = 0,
    val itemsWithNutritionalData: Int = 0,
    val daysOfFuel: Double = 0.0,
    val categoryBreakdown: Map<String, CategoryNutrition> = emptyMap()
) {
    val totalMacroGrams: Double
        get() = totalProteinGrams + totalCarbsGrams + totalFatGrams

    val proteinPercentage: Double
        get() = if (totalMacroGrams > 0) kotlin.math.round((totalProteinGrams / totalMacroGrams) * 100.0) else 0.0

    val carbsPercentage: Double
        get() = if (totalMacroGrams > 0) kotlin.math.round((totalCarbsGrams / totalMacroGrams) * 100.0) else 0.0

    val fatPercentage: Double
        get() = if (totalMacroGrams > 0) kotlin.math.max(0.0, 100.0 - proteinPercentage - carbsPercentage) else 0.0
}

data class IngredientNutritionBreakdown(
    val ingredient: RecipeIngredient,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val matchedCatalog: Boolean = true
)

data class RecipeNutritionalSummary(
    val totalCalories: Int,
    val totalProteinGrams: Double,
    val totalCarbsGrams: Double,
    val totalFatGrams: Double,
    val totalFiberGrams: Double = 0.0,
    val perServingCalories: Int,
    val perServingProteinGrams: Double,
    val perServingCarbsGrams: Double,
    val perServingFatGrams: Double,
    val servings: Int = 1,
    val ingredientBreakdown: List<IngredientNutritionBreakdown> = emptyList()
) {
    val totalMacroGrams: Double
        get() = totalProteinGrams + totalCarbsGrams + totalFatGrams

    val proteinPercentage: Double
        get() = if (totalMacroGrams > 0) kotlin.math.round((totalProteinGrams / totalMacroGrams) * 100.0) else 0.0

    val carbsPercentage: Double
        get() = if (totalMacroGrams > 0) kotlin.math.round((totalCarbsGrams / totalMacroGrams) * 100.0) else 0.0

    val fatPercentage: Double
        get() = if (totalMacroGrams > 0) kotlin.math.max(0.0, 100.0 - proteinPercentage - carbsPercentage) else 0.0
}


object NutritionEngine {

    // Fast-lookup in-memory map of USDA common ingredients from catalog
    private val catalogItems: List<IngredientNutritionEntity> by lazy {
        CommonIngredientNutritionCatalog.list
    }

    fun findMatchInCatalog(name: String): IngredientNutritionEntity? {
        val clean = name.lowercase().trim()
        if (clean.isBlank()) return null

        // 1. Exact normalized match
        catalogItems.firstOrNull { it.normalizedName == clean }?.let { return it }

        // 2. Direct name contains or clean contains normalized
        catalogItems.firstOrNull { 
            clean.contains(it.normalizedName) || it.normalizedName.contains(clean)
        }?.let { return it }

        // 3. Search keywords match
        catalogItems.firstOrNull { item ->
            val keywords = item.searchKeywords.split(",").map { it.trim().lowercase() }
            keywords.any { kw -> kw.isNotBlank() && (clean.contains(kw) || kw.contains(clean)) }
        }?.let { return it }

        return null
    }

    fun estimateNutritionForIngredients(
        ingredients: List<RecipeIngredient>,
        servings: Int = 1,
        customFoodList: List<IngredientNutritionEntity>? = null
    ): NutritionEstimate {
        var totalCal = 0.0
        var totalProtein = 0.0
        var totalCarbs = 0.0
        var totalFat = 0.0
        var totalFiber = 0.0

        val foodPool = customFoodList ?: catalogItems

        for (item in ingredients) {
            val name = item.name.lowercase().trim()
            val matchedEntity = customFoodList?.let { findMatchInList(name, it) } ?: findMatchInCatalog(name)

            val grams = if (matchedEntity != null) {
                convertWithEntity(item.amount, item.unit, name, matchedEntity)
            } else {
                convertToGrams(item.amount, item.unit, name)
            }

            val factor = grams / 100.0

            if (matchedEntity != null) {
                totalCal += matchedEntity.caloriesPer100g * factor
                totalProtein += matchedEntity.proteinPer100g * factor
                totalCarbs += matchedEntity.carbsPer100g * factor
                totalFat += matchedEntity.fatPer100g * factor
                totalFiber += matchedEntity.fiberPer100g * factor
            } else {
                // Baseline fallback estimate (100 kcal, 3g P, 15g C, 3g F)
                totalCal += 100.0 * factor
                totalProtein += 3.0 * factor
                totalCarbs += 15.0 * factor
                totalFat += 3.0 * factor
            }
        }

        val effectiveServings = if (servings > 0) servings else 1
        return NutritionEstimate(
            calories = (totalCal / effectiveServings).toInt(),
            proteinGrams = kotlin.math.round((totalProtein / effectiveServings) * 10.0) / 10.0,
            carbsGrams = kotlin.math.round((totalCarbs / effectiveServings) * 10.0) / 10.0,
            fatGrams = kotlin.math.round((totalFat / effectiveServings) * 10.0) / 10.0,
            fiberGrams = kotlin.math.round((totalFiber / effectiveServings) * 10.0) / 10.0
        )
    }

    private fun findMatchInList(name: String, list: List<IngredientNutritionEntity>): IngredientNutritionEntity? {
        val clean = name.lowercase().trim()
        list.firstOrNull { it.normalizedName == clean }?.let { return it }
        list.firstOrNull { clean.contains(it.normalizedName) || it.normalizedName.contains(clean) }?.let { return it }
        list.firstOrNull { item ->
            val keywords = item.searchKeywords.split(",").map { it.trim().lowercase() }
            keywords.any { kw -> kw.isNotBlank() && (clean.contains(kw) || kw.contains(clean)) }
        }?.let { return it }
        return null
    }

    private fun convertWithEntity(amount: Double, unit: String, name: String, entity: IngredientNutritionEntity): Double {
        val u = unit.lowercase().trim()
        return when {
            u == "kg" || u == "kilo" || u == "kilos" -> amount * 1000.0
            u == "g" || u == "gram" || u == "grams" -> amount
            u == "oz" || u == "ounce" || u == "ounces" -> amount * 28.35
            u == "lb" || u == "lbs" || u == "pound" -> amount * 453.59
            u == "l" || u == "liter" || u == "litro" || u == "litros" -> amount * 1000.0
            u == "ml" -> amount
            u == "cup" || u == "cups" -> {
                if (entity.defaultUnit.equals("cup", ignoreCase = true) && entity.gramsPerUnit > 0) {
                    amount * entity.gramsPerUnit
                } else {
                    amount * 200.0
                }
            }
            u == "tbsp" || u == "tablespoon" -> {
                if (entity.defaultUnit.equals("tbsp", ignoreCase = true) && entity.gramsPerUnit > 0) {
                    amount * entity.gramsPerUnit
                } else {
                    amount * 15.0
                }
            }
            u == "tsp" || u == "teaspoon" -> amount * 5.0
            u == "units" || u == "unit" || u == "piece" || u == "pcs" -> {
                if (entity.gramsPerUnit > 0) {
                    amount * entity.gramsPerUnit
                } else {
                    convertToGrams(amount, unit, name)
                }
            }
            else -> convertToGrams(amount, unit, name)
        }
    }

    fun convertToGrams(amount: Double, unit: String, name: String): Double {
        val u = unit.lowercase().trim()
        return when {
            u == "kg" || u == "kilo" || u == "kilos" -> amount * 1000.0
            u == "g" || u == "gram" || u == "grams" -> amount
            u == "oz" || u == "ounce" || u == "ounces" -> amount * 28.35
            u == "lb" || u == "lbs" || u == "pound" -> amount * 453.59
            u == "l" || u == "liter" || u == "litro" || u == "litros" -> amount * 1000.0
            u == "ml" -> amount
            u == "cup" || u == "cups" -> amount * 200.0
            u == "tbsp" || u == "tablespoon" -> amount * 15.0
            u == "tsp" || u == "teaspoon" -> amount * 5.0
            u == "units" || u == "unit" || u == "piece" || u == "pcs" -> {
                when {
                    name.contains("egg") || name.contains("huevo") -> amount * 50.0
                    name.contains("banana") || name.contains("plátano") -> amount * 118.0
                    name.contains("apple") || name.contains("manzana") -> amount * 180.0
                    name.contains("avocado") || name.contains("aguacate") -> amount * 150.0
                    name.contains("cucumber") || name.contains("pepino") -> amount * 300.0
                    name.contains("bell pepper") || name.contains("pimiento") -> amount * 150.0
                    name.contains("onion") || name.contains("cebolla") -> amount * 110.0
                    name.contains("garlic") || name.contains("ajo") -> amount * 5.0
                    name.contains("bread") || name.contains("pan") -> amount * 38.0
                    else -> amount * 100.0
                }
            }
            else -> amount * 100.0
        }
    }

    /**
     * Resolves macro nutrient values for any inventory item.
     * Uses persisted macro fields if non-zero; otherwise computes via USDA catalog or baseline fallback.
     */
    fun resolveInventoryItemNutrition(item: InventoryItemEntity): NutritionEstimate {
        if (item.calories > 0 || item.proteinGrams > 0.0 || item.carbsGrams > 0.0 || item.fatGrams > 0.0) {
            return NutritionEstimate(
                calories = item.calories,
                proteinGrams = item.proteinGrams,
                carbsGrams = item.carbsGrams,
                fatGrams = item.fatGrams
            )
        }
        return estimateNutritionForIngredients(
            listOf(RecipeIngredient(name = item.name, amount = item.quantity, unit = item.unit)),
            servings = 1
        )
    }

    /**
     * Updates an item's quantity and scales/recalculates its stored macro nutrient values cleanly.
     */
    fun recalculateNutritionForQuantityChange(item: InventoryItemEntity, newQuantity: Double): InventoryItemEntity {
        val currentEst = resolveInventoryItemNutrition(item)
        val hasCustomOrStored = item.calories > 0 || item.proteinGrams > 0.0 || item.carbsGrams > 0.0 || item.fatGrams > 0.0
        val scaledEst = if (hasCustomOrStored && item.quantity > 0.0) {
            val ratio = newQuantity / item.quantity
            NutritionEstimate(
                calories = kotlin.math.round(currentEst.calories * ratio).toInt(),
                proteinGrams = kotlin.math.round(currentEst.proteinGrams * ratio * 10.0) / 10.0,
                carbsGrams = kotlin.math.round(currentEst.carbsGrams * ratio * 10.0) / 10.0,
                fatGrams = kotlin.math.round(currentEst.fatGrams * ratio * 10.0) / 10.0
            )
        } else {
            estimateNutritionForIngredients(
                listOf(RecipeIngredient(name = item.name, amount = newQuantity, unit = item.unit)),
                servings = 1
            )
        }
        return item.copy(
            quantity = newQuantity,
            calories = scaledEst.calories,
            proteinGrams = scaledEst.proteinGrams,
            carbsGrams = scaledEst.carbsGrams,
            fatGrams = scaledEst.fatGrams
        )
    }

    /**
     * Calculates total calories, protein, carbs, fat, and per-category breakdown
     * for all ingredients stored in the pantry inventory.
     */
    fun calculateNutritionalSummaryForInventory(
        items: List<InventoryItemEntity>,
        dailyCalorieTarget: Int = 2000
    ): PantryNutritionalSummary {
        var totalCalories = 0
        var totalProtein = 0.0
        var totalCarbs = 0.0
        var totalFat = 0.0
        var totalFiber = 0.0
        var itemsWithNutrition = 0

        val categoryBreakdown = mutableMapOf<String, CategoryNutrition>()

        for (item in items) {
            val est = resolveInventoryItemNutrition(item)

            totalCalories += est.calories
            totalProtein += est.proteinGrams
            totalCarbs += est.carbsGrams
            totalFat += est.fatGrams
            totalFiber += est.fiberGrams
            if (est.calories > 0 || est.proteinGrams > 0 || est.carbsGrams > 0 || est.fatGrams > 0) {
                itemsWithNutrition++
            }

            val currentCat = categoryBreakdown.getOrPut(item.category) { CategoryNutrition(0, 0.0, 0.0, 0.0, 0) }
            categoryBreakdown[item.category] = currentCat.copy(
                calories = currentCat.calories + est.calories,
                protein = kotlin.math.round((currentCat.protein + est.proteinGrams) * 10.0) / 10.0,
                carbs = kotlin.math.round((currentCat.carbs + est.carbsGrams) * 10.0) / 10.0,
                fat = kotlin.math.round((currentCat.fat + est.fatGrams) * 10.0) / 10.0,
                itemCount = currentCat.itemCount + 1
            )
        }

        val target = if (dailyCalorieTarget > 0) dailyCalorieTarget else 2000
        val daysOfFuel = kotlin.math.round((totalCalories.toDouble() / target.toDouble()) * 10.0) / 10.0

        return PantryNutritionalSummary(
            totalCalories = totalCalories,
            totalProteinGrams = kotlin.math.round(totalProtein * 10.0) / 10.0,
            totalCarbsGrams = kotlin.math.round(totalCarbs * 10.0) / 10.0,
            totalFatGrams = kotlin.math.round(totalFat * 10.0) / 10.0,
            totalFiberGrams = kotlin.math.round(totalFiber * 10.0) / 10.0,
            totalItemsTracked = items.size,
            itemsWithNutritionalData = itemsWithNutrition,
            daysOfFuel = daysOfFuel,
            categoryBreakdown = categoryBreakdown
        )
    }

    /**
     * Finds the best matching nutrition information for a food or ingredient name,
     * calculating exact calories and macros for the requested quantity and unit.
     */
    fun getNutritionalInfo(name: String, quantity: Double = 100.0, unit: String = "g"): NutritionEstimate? {
        val entity = findMatchInCatalog(name) ?: return null
        val grams = convertWithEntity(quantity, unit, name, entity)
        val factor = grams / 100.0
        return NutritionEstimate(
            calories = (entity.caloriesPer100g * factor).toInt(),
            proteinGrams = kotlin.math.round((entity.proteinPer100g * factor) * 10.0) / 10.0,
            carbsGrams = kotlin.math.round((entity.carbsPer100g * factor) * 10.0) / 10.0,
            fatGrams = kotlin.math.round((entity.fatPer100g * factor) * 10.0) / 10.0,
            fiberGrams = kotlin.math.round((entity.fiberPer100g * factor) * 10.0) / 10.0
        )
    }

    /**
     * Parses a recipe's ingredients JSON array string into [RecipeIngredient] models.
     */
    fun parseIngredientsJson(json: String): List<RecipeIngredient> {
        return try {
            val array = org.json.JSONArray(json)
            val result = mutableListOf<RecipeIngredient>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    RecipeIngredient(
                        name = obj.optString("name", ""),
                        amount = obj.optDouble("amount", 0.0),
                        unit = obj.optString("unit", "units")
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Calculates total calories, protein, carbs, fat, fiber, per-serving values,
     * and an individual per-ingredient nutrition breakdown for a recipe's ingredients list.
     */
    fun calculateRecipeSummaryFromIngredients(
        ingredients: List<RecipeIngredient>,
        servings: Int = 1,
        customFoodList: List<IngredientNutritionEntity>? = null
    ): RecipeNutritionalSummary {
        var totalCal = 0
        var totalProtein = 0.0
        var totalCarbs = 0.0
        var totalFat = 0.0
        var totalFiber = 0.0
        val breakdown = mutableListOf<IngredientNutritionBreakdown>()

        for (item in ingredients) {
            val cleanName = item.name.lowercase().trim()
            val matchedEntity = customFoodList?.let { findMatchInList(cleanName, it) }
                ?: findMatchInCatalog(cleanName)

            val est = estimateNutritionForIngredients(
                ingredients = listOf(item),
                servings = 1,
                customFoodList = customFoodList
            )

            totalCal += est.calories
            totalProtein += est.proteinGrams
            totalCarbs += est.carbsGrams
            totalFat += est.fatGrams
            totalFiber += est.fiberGrams

            breakdown.add(
                IngredientNutritionBreakdown(
                    ingredient = item,
                    calories = est.calories,
                    proteinGrams = est.proteinGrams,
                    carbsGrams = est.carbsGrams,
                    fatGrams = est.fatGrams,
                    matchedCatalog = matchedEntity != null
                )
            )
        }

        val effectiveServings = if (servings > 0) servings else 1
        val roundedTotalProtein = kotlin.math.round(totalProtein * 10.0) / 10.0
        val roundedTotalCarbs = kotlin.math.round(totalCarbs * 10.0) / 10.0
        val roundedTotalFat = kotlin.math.round(totalFat * 10.0) / 10.0
        val roundedTotalFiber = kotlin.math.round(totalFiber * 10.0) / 10.0

        return RecipeNutritionalSummary(
            totalCalories = totalCal,
            totalProteinGrams = roundedTotalProtein,
            totalCarbsGrams = roundedTotalCarbs,
            totalFatGrams = roundedTotalFat,
            totalFiberGrams = roundedTotalFiber,
            perServingCalories = totalCal / effectiveServings,
            perServingProteinGrams = kotlin.math.round((roundedTotalProtein / effectiveServings) * 10.0) / 10.0,
            perServingCarbsGrams = kotlin.math.round((roundedTotalCarbs / effectiveServings) * 10.0) / 10.0,
            perServingFatGrams = kotlin.math.round((roundedTotalFat / effectiveServings) * 10.0) / 10.0,
            servings = effectiveServings,
            ingredientBreakdown = breakdown
        )
    }
}
