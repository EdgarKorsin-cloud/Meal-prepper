package com.example.data

import com.example.data.dao.IngredientNutritionDao
import com.example.data.dao.InventoryDao
import com.example.data.dao.KitchenDao
import com.example.data.dao.MealIntakeLogDao
import com.example.data.dao.RecipeDao
import com.example.data.dao.ScheduledMealDao
import com.example.data.dao.UserDao
import com.example.data.model.IngredientNutritionEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.KitchenEntity
import com.example.data.model.MealIntakeLogEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.RecipeIngredient
import com.example.data.model.ScheduledMealEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserGoalEntity
import com.example.data.model.WeeklyNutritionReport
import com.example.data.model.WeeklyReportBuilder
import com.example.security.SecurityHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.time.LocalDate

data class RecipeMatchResult(
    val recipe: RecipeEntity,
    val totalIngredients: Int,
    val matchedIngredients: Int,
    val missingIngredients: List<String>,
    val matchPercentage: Int,
    val calorieDifference: Int
)

class MealPrepperRepository(
    private val userDao: UserDao,
    private val kitchenDao: KitchenDao,
    private val inventoryDao: InventoryDao,
    private val recipeDao: RecipeDao,
    private val logDao: MealIntakeLogDao,
    private val ingredientNutritionDao: IngredientNutritionDao,
    private val scheduledMealDao: ScheduledMealDao? = null
) {

    // --- Authentication & User Management ---

    suspend fun registerUser(username: String, password: String): Result<Pair<UserEntity, SecurityHelper.HashResult>> = withContext(Dispatchers.IO) {
        val cleanUsername = username.trim()
        if (cleanUsername.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Username cannot be empty."))
        }
        if (password.length < 4) {
            return@withContext Result.failure(IllegalArgumentException("Password must be at least 4 characters."))
        }

        val existing = userDao.getUserByUsername(cleanUsername)
        if (existing != null) {
            return@withContext Result.failure(IllegalArgumentException("Username already exists."))
        }

        val hashResult = SecurityHelper.createPasswordHash(password)
        val isDefaultPaidOwner = cleanUsername.contains("cuellar171", ignoreCase = true)
        val newUser = UserEntity(
            username = cleanUsername,
            passwordHash = hashResult.hash,
            salt = hashResult.salt,
            iterations = hashResult.iterations,
            isPaidOwner = isDefaultPaidOwner
        )

        val userId = userDao.insertUser(newUser)
        val createdUser = newUser.copy(id = userId)

        // Seed initial default kitchen for this user
        kitchenDao.insertKitchen(
            KitchenEntity(
                userId = userId,
                name = "Cocina Principal",
                isDefault = true
            )
        )

        // Seed default daily goals
        userDao.insertOrUpdateGoal(
            UserGoalEntity(
                userId = userId,
                dailyCalorieTarget = 2000,
                dailyProteinGrams = 140.0,
                dailyCarbsGrams = 200.0,
                dailyFatGrams = 65.0
            )
        )

        // Ensure community preset recipes are present
        ensurePresetRecipes()

        Result.success(Pair(createdUser, hashResult))
    }

    suspend fun loginUser(username: String, password: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanUsername = username.trim()
        val user = userDao.getUserByUsername(cleanUsername)
            ?: return@withContext Result.failure(IllegalArgumentException("User not found."))

        val valid = SecurityHelper.verifyPassword(
            password = password,
            storedHash = user.passwordHash,
            storedSalt = user.salt,
            iterations = user.iterations
        )

        if (valid) {
            val effectiveUser = if (cleanUsername.contains("cuellar171", ignoreCase = true) && !user.isPaidOwner) {
                userDao.updatePaidStatus(user.id, true)
                user.copy(isPaidOwner = true)
            } else {
                user
            }
            ensurePresetRecipes()
            Result.success(effectiveUser)
        } else {
            Result.failure(IllegalArgumentException("Incorrect password."))
        }
    }

    suspend fun setUserPaidStatus(userId: Long, isPaid: Boolean): UserEntity? = withContext(Dispatchers.IO) {
        userDao.updatePaidStatus(userId, isPaid)
        userDao.getUserById(userId)
    }

    suspend fun verifyAndRestorePaidStatus(userId: Long, identifier: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        val clean = identifier.trim().lowercase()
        val user = userDao.getUserById(userId)
            ?: return@withContext Result.failure(IllegalArgumentException("User not found."))
        val isVerified = clean.contains("cuellar171") ||
            clean.contains("cuellar171@gmail.com") ||
            clean == "adfree899" ||
            clean == "adfree1799" ||
            clean == "adfree" ||
            clean == "mealprepper_ad_free_lifetime" ||
            clean == "pro"
        if (isVerified || user.isPaidOwner) {
            userDao.updatePaidStatus(userId, true)
            val updated = user.copy(isPaidOwner = true)
            Result.success(updated)
        } else {
            Result.failure(IllegalArgumentException("Could not verify paid ownership for '$identifier'. You can upgrade for $8.99."))
        }
    }

    suspend fun purchaseAdFree(userId: Long): Result<UserEntity> = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId)
            ?: return@withContext Result.failure(IllegalArgumentException("User not found."))
        userDao.updatePaidStatus(userId, true)
        val updated = user.copy(isPaidOwner = true)
        Result.success(updated)
    }

    suspend fun ensurePresetRecipes() = withContext(Dispatchers.IO) {
        val count = recipeDao.countPresetRecipes()
        if (count == 0) {
            recipeDao.insertRecipes(PresetRecipes.list)
        }
        ensureCommonIngredients()
    }

    // --- Common Ingredient Nutrition Database ---

    val commonIngredients: Flow<List<IngredientNutritionEntity>> = ingredientNutritionDao.getAllIngredients()

    fun searchCommonIngredients(query: String): Flow<List<IngredientNutritionEntity>> =
        ingredientNutritionDao.searchIngredients(query)

    suspend fun searchCommonIngredientsSync(query: String): List<IngredientNutritionEntity> = withContext(Dispatchers.IO) {
        ingredientNutritionDao.searchIngredientsSync(query)
    }

    suspend fun getNutritionForIngredient(name: String): IngredientNutritionEntity? = withContext(Dispatchers.IO) {
        val clean = name.trim().lowercase()
        ingredientNutritionDao.findBestMatch(clean)
            ?: NutritionEngine.findMatchInCatalog(clean)
    }

    suspend fun ensureCommonIngredients() = withContext(Dispatchers.IO) {
        val count = ingredientNutritionDao.getCount()
        if (count == 0) {
            ingredientNutritionDao.insertAll(CommonIngredientNutritionCatalog.list)
        }
    }

    suspend fun calculateRecipeNutrition(
        ingredients: List<RecipeIngredient>,
        servings: Int = 1
    ): NutritionEstimate = withContext(Dispatchers.IO) {
        val localList = try {
            ingredientNutritionDao.getAllIngredientsSync()
        } catch (_: Exception) {
            emptyList()
        }
        NutritionEngine.estimateNutritionForIngredients(
            ingredients = ingredients,
            servings = servings,
            customFoodList = if (localList.isNotEmpty()) localList else null
        )
    }

    fun getUserGoal(userId: Long): Flow<UserGoalEntity?> = userDao.getUserGoalFlow(userId)

    suspend fun updateGoal(goal: UserGoalEntity) = withContext(Dispatchers.IO) {
        userDao.insertOrUpdateGoal(goal)
    }

    // --- Kitchens ---

    fun getKitchens(userId: Long): Flow<List<KitchenEntity>> = kitchenDao.getKitchensForUser(userId)

    suspend fun addKitchen(userId: Long, name: String, isDefault: Boolean = false): Long = withContext(Dispatchers.IO) {
        if (isDefault) {
            kitchenDao.clearDefaultKitchens(userId)
        }
        kitchenDao.insertKitchen(
            KitchenEntity(userId = userId, name = name.trim(), isDefault = isDefault)
        )
    }

    suspend fun deleteKitchen(kitchen: KitchenEntity) = withContext(Dispatchers.IO) {
        kitchenDao.deleteKitchen(kitchen)
    }

    suspend fun updateKitchenName(kitchenId: Long, newName: String) = withContext(Dispatchers.IO) {
        val existing = kitchenDao.getKitchenById(kitchenId)
        if (existing != null) {
            kitchenDao.updateKitchen(existing.copy(name = newName.trim()))
        }
    }

    // --- Inventory ---

    fun getInventory(kitchenId: Long): Flow<List<InventoryItemEntity>> = inventoryDao.getInventoryForKitchen(kitchenId)

    suspend fun getInventoryListSync(kitchenId: Long): List<InventoryItemEntity> = withContext(Dispatchers.IO) {
        inventoryDao.getInventoryListSync(kitchenId)
    }

    suspend fun addInventoryItem(
        kitchenId: Long,
        name: String,
        category: String,
        quantity: Double,
        unit: String,
        expiryDate: String? = null,
        calories: Int? = null,
        proteinGrams: Double? = null,
        carbsGrams: Double? = null,
        fatGrams: Double? = null
    ): Long = withContext(Dispatchers.IO) {
        val hasExplicitMacros = (calories ?: 0) > 0 || (proteinGrams ?: 0.0) > 0.0 ||
            (carbsGrams ?: 0.0) > 0.0 || (fatGrams ?: 0.0) > 0.0
        val resolved = if (hasExplicitMacros) {
            NutritionEstimate(
                calories = calories ?: 0,
                proteinGrams = proteinGrams ?: 0.0,
                carbsGrams = carbsGrams ?: 0.0,
                fatGrams = fatGrams ?: 0.0
            )
        } else {
            NutritionEngine.estimateNutritionForIngredients(
                listOf(RecipeIngredient(name = name.trim(), amount = quantity, unit = unit)),
                servings = 1
            )
        }
        inventoryDao.insertItem(
            InventoryItemEntity(
                kitchenId = kitchenId,
                name = name.trim(),
                category = category,
                quantity = quantity,
                unit = unit,
                expiryDate = expiryDate?.trim()?.ifEmpty { null },
                calories = resolved.calories,
                proteinGrams = resolved.proteinGrams,
                carbsGrams = resolved.carbsGrams,
                fatGrams = resolved.fatGrams
            )
        )
    }

    suspend fun addInventoryItems(
        kitchenId: Long,
        items: List<InventoryItemEntity>
    ): List<Long> = withContext(Dispatchers.IO) {
        val mapped = items.map { item ->
            val est = NutritionEngine.resolveInventoryItemNutrition(item)
            item.copy(
                kitchenId = kitchenId,
                calories = est.calories,
                proteinGrams = est.proteinGrams,
                carbsGrams = est.carbsGrams,
                fatGrams = est.fatGrams
            )
        }
        inventoryDao.insertItems(mapped)
    }

    suspend fun updateInventoryItem(item: InventoryItemEntity) = withContext(Dispatchers.IO) {
        val est = NutritionEngine.resolveInventoryItemNutrition(item)
        inventoryDao.updateItem(
            item.copy(
                calories = est.calories,
                proteinGrams = est.proteinGrams,
                carbsGrams = est.carbsGrams,
                fatGrams = est.fatGrams
            )
        )
    }

    suspend fun deleteInventoryItem(item: InventoryItemEntity) = withContext(Dispatchers.IO) {
        inventoryDao.deleteItem(item)
    }

    // --- Recipes ---

    fun getAllRecipes(userId: Long): Flow<List<RecipeEntity>> = recipeDao.getAllRecipes(userId)

    suspend fun addRecipe(recipe: RecipeEntity): Long = withContext(Dispatchers.IO) {
        recipeDao.insertRecipe(recipe)
    }

    suspend fun deleteRecipe(recipe: RecipeEntity) = withContext(Dispatchers.IO) {
        recipeDao.deleteRecipe(recipe)
    }

    // --- Intake Logs ---

    fun getLogsForDate(userId: Long, dateEpochDay: Long = LocalDate.now().toEpochDay()): Flow<List<MealIntakeLogEntity>> =
        logDao.getLogsForDate(userId, dateEpochDay)

    fun getLogsForDateRange(userId: Long, startEpochDay: Long, endEpochDay: Long): Flow<List<MealIntakeLogEntity>> =
        logDao.getLogsForDateRange(userId, startEpochDay, endEpochDay)

    suspend fun getLogsForDateRangeSync(userId: Long, startEpochDay: Long, endEpochDay: Long): List<MealIntakeLogEntity> = withContext(Dispatchers.IO) {
        logDao.getLogsForDateRangeSync(userId, startEpochDay, endEpochDay)
    }

    suspend fun generateWeeklyReport(
        userId: Long,
        startEpochDay: Long,
        endEpochDay: Long,
        doctorNotes: String = "",
        language: com.example.ui.i18n.AppLanguage = com.example.ui.i18n.AppLanguage.ES_LATAM
    ): WeeklyNutritionReport? = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId) ?: return@withContext null
        val goal = userDao.getUserGoal(userId)
        val logs = logDao.getLogsForDateRangeSync(userId, startEpochDay, endEpochDay)
        WeeklyReportBuilder.buildReport(user, goal, logs, startEpochDay, endEpochDay, doctorNotes, language)
    }

    suspend fun logMeal(
        userId: Long,
        dateEpochDay: Long,
        mealType: String,
        recipe: RecipeEntity
    ): Long = withContext(Dispatchers.IO) {
        logDao.insertLog(
            MealIntakeLogEntity(
                userId = userId,
                dateEpochDay = dateEpochDay,
                mealType = mealType,
                recipeId = recipe.id,
                recipeTitle = recipe.title,
                calories = recipe.calories,
                proteinGrams = recipe.proteinGrams,
                carbsGrams = recipe.carbsGrams,
                fatGrams = recipe.fatGrams
            )
        )
    }

    suspend fun logCustomIntake(
        userId: Long,
        dateEpochDay: Long,
        mealType: String,
        title: String,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double
    ): Long = withContext(Dispatchers.IO) {
        logDao.insertLog(
            MealIntakeLogEntity(
                userId = userId,
                dateEpochDay = dateEpochDay,
                mealType = mealType,
                recipeId = null,
                recipeTitle = title.trim(),
                calories = calories,
                proteinGrams = protein,
                carbsGrams = carbs,
                fatGrams = fat
            )
        )
    }

    suspend fun deleteMealLog(logId: Long) = withContext(Dispatchers.IO) {
        logDao.deleteLogById(logId)
    }

    // --- Recipe Parsing & Matching Algorithm ---

    fun parseIngredients(json: String): List<RecipeIngredient> {
        val list = mutableListOf<RecipeIngredient>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    RecipeIngredient(
                        name = obj.optString("name", ""),
                        amount = obj.optDouble("amount", 1.0),
                        unit = obj.optString("unit", "")
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun parseInstructions(json: String): List<String> {
        val list = mutableListOf<String>()
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                list.add(array.getString(i))
            }
        } catch (_: Exception) {}
        return list
    }

    suspend fun suggestRecipes(
        userId: Long,
        kitchenId: Long,
        targetCalories: Int?,
        calorieTolerance: Int = 200,
        minProtein: Double? = null,
        maxCarbs: Double? = null,
        maxFat: Double? = null,
        strictInventoryOnly: Boolean = false
    ): List<RecipeMatchResult> = withContext(Dispatchers.IO) {
        val allRecipes = recipeDao.getAllRecipesSync(userId)
        val inventoryItems = inventoryDao.getInventoryListSync(kitchenId)
        val inStockNames = inventoryItems.map { it.name.lowercase().trim() }

        val results = mutableListOf<RecipeMatchResult>()

        for (recipe in allRecipes) {
            // Check nutritional targets
            if (targetCalories != null && targetCalories > 0) {
                val diff = kotlin.math.abs(recipe.calories - targetCalories)
                if (diff > calorieTolerance) {
                    continue
                }
            }
            if (minProtein != null && minProtein > 0 && recipe.proteinGrams < minProtein) {
                continue
            }
            if (maxCarbs != null && maxCarbs > 0 && recipe.carbsGrams > maxCarbs) {
                continue
            }
            if (maxFat != null && maxFat > 0 && recipe.fatGrams > maxFat) {
                continue
            }

            // Ingredient matching
            val ingredients = parseIngredients(recipe.ingredientsJson)
            if (ingredients.isEmpty()) continue

            var matched = 0
            val missing = mutableListOf<String>()

            for (ing in ingredients) {
                val ingName = ing.name.lowercase().trim()
                val isMatched = inStockNames.any { stockItem ->
                    stockItem.contains(ingName) || ingName.contains(stockItem)
                }
                if (isMatched) {
                    matched++
                } else {
                    missing.add(ing.name)
                }
            }

            val percentage = ((matched.toDouble() / ingredients.size) * 100).toInt()

            if (strictInventoryOnly && missing.isNotEmpty()) {
                continue
            }

            val calDiff = if (targetCalories != null && targetCalories > 0) {
                kotlin.math.abs(recipe.calories - targetCalories)
            } else {
                0
            }

            results.add(
                RecipeMatchResult(
                    recipe = recipe,
                    totalIngredients = ingredients.size,
                    matchedIngredients = matched,
                    missingIngredients = missing,
                    matchPercentage = percentage,
                    calorieDifference = calDiff
                )
            )
        }

        // Sort by highest match percentage first, then closest calorie target
        results.sortedWith(
            compareByDescending<RecipeMatchResult> { it.matchPercentage }
                .thenBy { it.calorieDifference }
        )
    }

    // --- Scheduled Meals Management ---

    fun getUpcomingScheduledMeals(kitchenId: Long, fromEpochDay: Long = LocalDate.now().toEpochDay()): Flow<List<ScheduledMealEntity>> =
        scheduledMealDao?.getScheduledMealsListFlow(kitchenId, fromEpochDay) ?: kotlinx.coroutines.flow.flowOf(emptyList())

    suspend fun getUpcomingScheduledMealsSync(kitchenId: Long, fromEpochDay: Long = LocalDate.now().toEpochDay()): List<ScheduledMealEntity> = withContext(Dispatchers.IO) {
        scheduledMealDao?.getScheduledMealsSync(kitchenId, fromEpochDay) ?: emptyList()
    }

    fun getTodayScheduledMeals(kitchenId: Long, dateEpochDay: Long = LocalDate.now().toEpochDay()): Flow<List<ScheduledMealEntity>> =
        scheduledMealDao?.getScheduledMealsForDateFlow(kitchenId, dateEpochDay) ?: kotlinx.coroutines.flow.flowOf(emptyList<ScheduledMealEntity>())

    suspend fun scheduleMeal(
        userId: Long,
        kitchenId: Long,
        recipe: RecipeEntity,
        dateEpochDay: Long,
        mealType: String,
        servings: Int = 1
    ): Long = withContext(Dispatchers.IO) {
        val effectiveServings = servings.coerceAtLeast(1)
        scheduledMealDao?.insertScheduledMeal(
            ScheduledMealEntity(
                userId = userId,
                kitchenId = kitchenId,
                recipeId = recipe.id,
                recipeTitle = recipe.title,
                dateEpochDay = dateEpochDay,
                mealType = mealType,
                servings = effectiveServings,
                ingredientsJson = recipe.ingredientsJson,
                status = "SCHEDULED",
                calories = recipe.calories * effectiveServings,
                proteinGrams = recipe.proteinGrams * effectiveServings,
                carbsGrams = recipe.carbsGrams * effectiveServings,
                fatGrams = recipe.fatGrams * effectiveServings
            )
        ) ?: -1L
    }

    suspend fun markScheduledMealTaken(userId: Long, meal: ScheduledMealEntity) = withContext(Dispatchers.IO) {
        // 1. Update meal status to TAKEN
        val updated = meal.copy(status = "TAKEN")
        scheduledMealDao?.updateScheduledMeal(updated)

        // 2. Add to Daily Intake Log so calories & macros reflect in today's tracker
        logCustomIntake(
            userId = userId,
            dateEpochDay = meal.dateEpochDay,
            mealType = meal.mealType,
            title = meal.recipeTitle,
            calories = meal.calories,
            protein = meal.proteinGrams,
            carbs = meal.carbsGrams,
            fat = meal.fatGrams
        )
    }

    suspend fun markScheduledMealSkipped(meal: ScheduledMealEntity) = withContext(Dispatchers.IO) {
        val updated = meal.copy(status = "SKIPPED")
        scheduledMealDao?.updateScheduledMeal(updated)
    }

    suspend fun changeScheduledMeal(
        meal: ScheduledMealEntity,
        newTitle: String,
        newMealType: String,
        newCalories: Int,
        newProtein: Double,
        newCarbs: Double,
        newFat: Double,
        markAsTaken: Boolean
    ) = withContext(Dispatchers.IO) {
        val newStatus = if (markAsTaken) "TAKEN" else "CHANGED"
        val updated = meal.copy(
            recipeTitle = newTitle.trim().ifEmpty { meal.recipeTitle },
            mealType = newMealType.trim().ifEmpty { meal.mealType },
            calories = newCalories,
            proteinGrams = newProtein,
            carbsGrams = newCarbs,
            fatGrams = newFat,
            status = newStatus
        )
        scheduledMealDao?.updateScheduledMeal(updated)

        if (markAsTaken) {
            logCustomIntake(
                userId = meal.userId,
                dateEpochDay = meal.dateEpochDay,
                mealType = updated.mealType,
                title = updated.recipeTitle,
                calories = updated.calories,
                protein = updated.proteinGrams,
                carbs = updated.carbsGrams,
                fat = updated.fatGrams
            )
        }
    }

    suspend fun deleteScheduledMeal(mealId: Long) = withContext(Dispatchers.IO) {
        scheduledMealDao?.deleteScheduledMealById(mealId)
    }

    suspend fun seedDemoData(userId: Long, kitchenId: Long) = withContext(Dispatchers.IO) {
        // 1. Ensure User Goal exists with realistic nutrition targets
        val currentGoal = userDao.getUserGoal(userId)
        if (currentGoal == null) {
            userDao.insertOrUpdateGoal(
                UserGoalEntity(
                    userId = userId,
                    dailyCalorieTarget = 2100,
                    dailyProteinGrams = 150.0,
                    dailyCarbsGrams = 210.0,
                    dailyFatGrams = 60.0
                )
            )
        }

        // 2. Ensure Pantry Inventory has diverse demo ingredients
        val currentInv = inventoryDao.getInventoryListSync(kitchenId)
        if (currentInv.isEmpty()) {
            val today = LocalDate.now()
            val sampleItems = listOf(
                InventoryItemEntity(kitchenId = kitchenId, name = "Chicken Breast", category = "Proteins", quantity = 800.0, unit = "g", expiryDate = today.plusDays(3).toString()),
                InventoryItemEntity(kitchenId = kitchenId, name = "Extra Virgin Olive Oil", category = "Pantry", quantity = 500.0, unit = "ml", expiryDate = null),
                InventoryItemEntity(kitchenId = kitchenId, name = "Brown Rice", category = "Grains", quantity = 1000.0, unit = "g", expiryDate = null),
                InventoryItemEntity(kitchenId = kitchenId, name = "Fresh Broccoli", category = "Vegetables", quantity = 450.0, unit = "g", expiryDate = today.plusDays(2).toString()),
                InventoryItemEntity(kitchenId = kitchenId, name = "Pasture Eggs", category = "Dairy/Eggs", quantity = 12.0, unit = "pcs", expiryDate = today.plusDays(6).toString()),
                InventoryItemEntity(kitchenId = kitchenId, name = "Greek Yogurt 0%", category = "Dairy/Eggs", quantity = 500.0, unit = "g", expiryDate = today.plusDays(4).toString()),
                InventoryItemEntity(kitchenId = kitchenId, name = "Hass Avocado", category = "Fruits", quantity = 3.0, unit = "pcs", expiryDate = today.plusDays(1).toString()),
                InventoryItemEntity(kitchenId = kitchenId, name = "Garlic Cloves", category = "Pantry", quantity = 6.0, unit = "pcs", expiryDate = null),
                InventoryItemEntity(kitchenId = kitchenId, name = "Baby Spinach", category = "Vegetables", quantity = 250.0, unit = "g", expiryDate = today.plusDays(2).toString())
            )
            for (item in sampleItems) {
                val est = NutritionEngine.resolveInventoryItemNutrition(item)
                inventoryDao.insertItem(
                    item.copy(
                        calories = est.calories,
                        proteinGrams = est.proteinGrams,
                        carbsGrams = est.carbsGrams,
                        fatGrams = est.fatGrams
                    )
                )
            }
        }

        // 3. Ensure Today's Logs and Past 6 Days Logs exist so charts show vibrant data
        val todayEpoch = LocalDate.now().toEpochDay()
        val existingTodayLogs = logDao.getLogsForDateRangeSync(userId, todayEpoch, todayEpoch)
        if (existingTodayLogs.isEmpty()) {
            // Log today's completed meals (Breakfast, Lunch, Afternoon Snack)
            logDao.insertLog(
                MealIntakeLogEntity(
                    userId = userId,
                    dateEpochDay = todayEpoch,
                    mealType = "Breakfast",
                    recipeTitle = "Oatmeal with Greek Yogurt & Berries",
                    calories = 420,
                    proteinGrams = 28.0,
                    carbsGrams = 56.0,
                    fatGrams = 9.0
                )
            )
            logDao.insertLog(
                MealIntakeLogEntity(
                    userId = userId,
                    dateEpochDay = todayEpoch,
                    mealType = "Lunch",
                    recipeTitle = "Grilled Chicken Breast with Brown Rice & Broccoli",
                    calories = 580,
                    proteinGrams = 52.0,
                    carbsGrams = 54.0,
                    fatGrams = 14.0
                )
            )
            logDao.insertLog(
                MealIntakeLogEntity(
                    userId = userId,
                    dateEpochDay = todayEpoch,
                    mealType = "Snack",
                    recipeTitle = "Apple Slices & Raw California Almonds",
                    calories = 220,
                    proteinGrams = 6.0,
                    carbsGrams = 28.0,
                    fatGrams = 11.0
                )
            )

            // Seed past 6 days historical trend logs so 7-day consistency chart and doctor's report are rich
            val pastDays = listOf(
                Pair(1L, QuadSample("Steak with Sweet Potatoes", 2040, 146.0, 198.0, 58.0)),
                Pair(2L, QuadSample("Turkey Wrap & Quinoa Salad", 1970, 138.0, 194.0, 62.0)),
                Pair(3L, QuadSample("Salmon Fillet with Wild Rice", 2160, 154.0, 218.0, 64.0)),
                Pair(4L, QuadSample("Chicken Burrito Bowl", 2010, 142.0, 204.0, 59.0)),
                Pair(5L, QuadSample("Tuna Poke Bowl with Avocado", 2090, 149.0, 212.0, 61.0)),
                Pair(6L, QuadSample("Egg Scramble & Whole Wheat Toast", 1930, 134.0, 186.0, 57.0))
            )
            for ((daysAgo, mealData) in pastDays) {
                val epoch = todayEpoch - daysAgo
                if (logDao.getLogsForDateRangeSync(userId, epoch, epoch).isEmpty()) {
                    logDao.insertLog(
                        MealIntakeLogEntity(
                            userId = userId,
                            dateEpochDay = epoch,
                            mealType = "Dinner",
                            recipeTitle = mealData.title,
                            calories = mealData.calories,
                            proteinGrams = mealData.protein,
                            carbsGrams = mealData.carbs,
                            fatGrams = mealData.fat
                        )
                    )
                }
            }
        }

        // 4. Ensure Scheduled Meals has an upcoming dinner for today
        val todayScheduled = scheduledMealDao?.getScheduledMealsSync(kitchenId, todayEpoch) ?: emptyList()
        if (todayScheduled.isEmpty()) {
            val presetSalmon = recipeDao.getAllRecipesSync(userId).firstOrNull { it.title.contains("Salmon", ignoreCase = true) }
            val scheduledTitle = presetSalmon?.title ?: "Herb Crusted Salmon with Asparagus"
            val recipeId = presetSalmon?.id
            val ingredients = presetSalmon?.ingredientsJson ?: """[{"name":"Salmon Fillet","quantity":"250","unit":"g"},{"name":"Fresh Asparagus","quantity":"150","unit":"g"},{"name":"Lemon","quantity":"1","unit":"pc"}]"""
            scheduledMealDao?.insertScheduledMeal(
                ScheduledMealEntity(
                    userId = userId,
                    kitchenId = kitchenId,
                    recipeId = recipeId,
                    recipeTitle = scheduledTitle,
                    dateEpochDay = todayEpoch,
                    mealType = "Dinner",
                    servings = 1,
                    ingredientsJson = ingredients,
                    status = "SCHEDULED",
                    calories = 610,
                    proteinGrams = 46.0,
                    carbsGrams = 18.0,
                    fatGrams = 22.0
                )
            )
        }
    }
}

private data class QuadSample(
    val title: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double
)

