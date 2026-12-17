package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.RecipeScannerHelper
import com.example.ai.ScannedRecipeDraft
import com.example.data.AppDatabase
import com.example.data.MealPrepperRepository
import com.example.data.NutritionEngine
import com.example.data.RecipeMatchResult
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
import com.example.ui.components.GuidedTourCatalog
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.reports.CareTakerIntegrationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MealPrepperViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = MealPrepperRepository(
        userDao = database.userDao(),
        kitchenDao = database.kitchenDao(),
        inventoryDao = database.inventoryDao(),
        recipeDao = database.recipeDao(),
        logDao = database.mealIntakeLogDao(),
        ingredientNutritionDao = database.ingredientNutritionDao(),
        scheduledMealDao = database.scheduledMealDao()
    )

    // App Language - Default: Spanish Latin America (Español Latam)
    private val _currentLanguage = MutableStateFlow(AppLanguage.ES_LATAM)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    fun setLanguage(lang: AppLanguage) {
        _currentLanguage.value = lang
    }

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == AppLanguage.ES_LATAM) AppLanguage.EN else AppLanguage.ES_LATAM
    }

    fun getStrings(): AppStrings.Strings = AppStrings.get(_currentLanguage.value)

    // Current User Session
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Auth Messages / Security Alerts
    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // Privacy Policy & Data Safety Dialog (Google Play Requirement)
    private val _showPrivacyPolicy = MutableStateFlow(false)
    val showPrivacyPolicy: StateFlow<Boolean> = _showPrivacyPolicy.asStateFlow()

    fun setPrivacyPolicyVisible(visible: Boolean) {
        _showPrivacyPolicy.value = visible
    }

    // Google Play In-App Billing ($8.99 Lifetime Ad-Free)
    val playBillingManager by lazy {
        com.example.billing.PlayBillingManager(
            context = getApplication<Application>().applicationContext,
            coroutineScope = viewModelScope,
            onPurchaseVerified = { _ ->
                upgradeToAdFree()
            }
        )
    }

    fun launchBillingFlow(activity: Activity): Boolean {
        return playBillingManager.launchPurchaseFlow(activity)
    }

    fun restorePurchases(onFinished: (Boolean) -> Unit = {}) {
        playBillingManager.queryExistingPurchases { found ->
            if (found) {
                upgradeToAdFree()
            }
            onFinished(found)
        }
    }

    // Kitchens list
    val kitchens: StateFlow<List<KitchenEntity>> = _currentUser
        .filterNotNull()
        .flatMapLatest { user -> repository.getKitchens(user.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Kitchen
    private val _activeKitchen = MutableStateFlow<KitchenEntity?>(null)
    val activeKitchen: StateFlow<KitchenEntity?> = _activeKitchen.asStateFlow()

    // Active Inventory
    val activeInventory: StateFlow<List<InventoryItemEntity>> = _activeKitchen
        .flatMapLatest { kitchen ->
            if (kitchen != null) repository.getInventory(kitchen.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recipes
    val recipes: StateFlow<List<RecipeEntity>> = _currentUser
        .flatMapLatest { user ->
            repository.getAllRecipes(user?.id ?: 0L)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // User Daily Goal
    val dailyGoal: StateFlow<UserGoalEntity?> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getUserGoal(user.id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Today's Logs
    val todayLogs: StateFlow<List<MealIntakeLogEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getLogsForDate(user.id, LocalDate.now().toEpochDay())
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recipe Suggestions
    private val _suggestedRecipes = MutableStateFlow<List<RecipeMatchResult>>(emptyList())
    val suggestedRecipes: StateFlow<List<RecipeMatchResult>> = _suggestedRecipes.asStateFlow()

    private val _isSuggesting = MutableStateFlow(false)
    val isSuggesting: StateFlow<Boolean> = _isSuggesting.asStateFlow()

    // Recipe Scanner State
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanDraft = MutableStateFlow<ScannedRecipeDraft?>(null)
    val scanDraft: StateFlow<ScannedRecipeDraft?> = _scanDraft.asStateFlow()

    private val _scanError = MutableStateFlow<String?>(null)
    val scanError: StateFlow<String?> = _scanError.asStateFlow()

    // Common Ingredients Database
    val commonIngredients: StateFlow<List<IngredientNutritionEntity>> = repository.commonIngredients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Scheduled Meals for Active Kitchen
    val scheduledMeals: StateFlow<List<ScheduledMealEntity>> = _activeKitchen
        .flatMapLatest { kitchen ->
            if (kitchen != null) repository.getUpcomingScheduledMeals(kitchen.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Today's Scheduled Meals for Active Kitchen
    val todayScheduledMeals: StateFlow<List<ScheduledMealEntity>> = _activeKitchen
        .flatMapLatest { kitchen ->
            if (kitchen != null) repository.getTodayScheduledMeals(kitchen.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Weekly Doctor Nutrition Report & CareTaker Feed
    private val _reportWeekOffset = MutableStateFlow(0) // 0 = Current 7 days, 1 = Previous week, 2 = 2 weeks ago
    val reportWeekOffset: StateFlow<Int> = _reportWeekOffset.asStateFlow()

    private val _doctorNotes = MutableStateFlow("")
    val doctorNotes: StateFlow<String> = _doctorNotes.asStateFlow()

    val weeklyLogs: StateFlow<List<MealIntakeLogEntity>> = combine(
        _currentUser,
        _reportWeekOffset
    ) { user, offset ->
        user to offset
    }.flatMapLatest { (user, offset) ->
        if (user != null) {
            val today = LocalDate.now()
            val endEpoch = today.minusDays((offset * 7).toLong()).toEpochDay()
            val startEpoch = endEpoch - 6
            repository.getLogsForDateRange(user.id, startEpoch, endEpoch)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyReport: StateFlow<WeeklyNutritionReport?> = combine(
        _currentUser,
        dailyGoal,
        _reportWeekOffset,
        weeklyLogs,
        combine(_doctorNotes, _currentLanguage) { notes, lang -> Pair(notes, lang) }
    ) { user, goal, offset, logs, (notes, lang) ->
        if (user == null) return@combine null
        val today = LocalDate.now()
        val endEpoch = today.minusDays((offset * 7).toLong()).toEpochDay()
        val startEpoch = endEpoch - 6
        WeeklyReportBuilder.buildReport(user, goal, logs, startEpoch, endEpoch, notes, lang)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Interactive Guided Feature Tour State (on-demand via Tour button)
    private val _isGuidedTourActive = MutableStateFlow(false)
    val isGuidedTourActive: StateFlow<Boolean> = _isGuidedTourActive.asStateFlow()

    private val _guidedTourStep = MutableStateFlow(0)
    val guidedTourStep: StateFlow<Int> = _guidedTourStep.asStateFlow()

    fun startGuidedTour(initialStep: Int = 0) {
        _guidedTourStep.value = initialStep.coerceIn(0, GuidedTourCatalog.steps.lastIndex)
        _isGuidedTourActive.value = true
    }

    fun nextGuidedTourStep() {
        val next = _guidedTourStep.value + 1
        if (next < GuidedTourCatalog.steps.size) {
            _guidedTourStep.value = next
        } else {
            dismissGuidedTour()
        }
    }

    fun previousGuidedTourStep() {
        val prev = _guidedTourStep.value - 1
        if (prev >= 0) {
            _guidedTourStep.value = prev
        }
    }

    fun dismissGuidedTour() {
        _isGuidedTourActive.value = false
    }


    init {
        // Ensure local common ingredients table is seeded
        viewModelScope.launch {
            repository.ensureCommonIngredients()
        }

        // Automatically select the default kitchen when kitchens update
        viewModelScope.launch {
            kitchens.collect { list ->
                if (list.isNotEmpty() && (_activeKitchen.value == null || !list.any { it.id == _activeKitchen.value?.id })) {
                    val defaultK = list.firstOrNull { it.isDefault } ?: list.first()
                    _activeKitchen.value = defaultK
                }
            }
        }
    }

    // --- Authentication Actions ---

    fun register(username: String, password: String) {
        val cleanU = username.trim()
        if (cleanU.isBlank()) {
            _authError.value = "Please enter a username."
            return
        }
        if (password.length < 4) {
            _authError.value = "Password must be at least 4 characters."
            return
        }
        viewModelScope.launch {
            _authError.value = null
            _authMessage.value = null
            val result = repository.registerUser(cleanU, password)
            result.fold(
                onSuccess = { (user, hashResult) ->
                    _currentUser.value = user
                    val commonNotice = if (hashResult.isCommonPassword) {
                        "Notice: Password matched top 100 common passwords. Hardened with random ${hashResult.iterations}-round salt."
                    } else {
                        "Account created securely with 8-step salted hashing."
                    }
                    _authMessage.value = commonNotice
                },
                onFailure = { err ->
                    _authError.value = err.message ?: "Failed to create account."
                }
            )
        }
    }

    fun login(username: String, password: String) {
        val cleanU = username.trim()
        if (cleanU.isBlank()) {
            _authError.value = "Please enter your username."
            return
        }
        if (password.isBlank()) {
            _authError.value = "Please enter your password."
            return
        }
        viewModelScope.launch {
            _authError.value = null
            _authMessage.value = null
            val result = repository.loginUser(cleanU, password)
            result.fold(
                onSuccess = { user ->
                    _currentUser.value = user
                    _authMessage.value = "Welcome back, ${user.username}! (Authenticated via ${user.iterations}-step salt)"
                },
                onFailure = { err ->
                    _authError.value = err.message ?: "Invalid username or password."
                }
            )
        }
    }

    fun quickStartDemoUser() {
        viewModelScope.launch {
            _authError.value = null
            _authMessage.value = null
            val loginRes = repository.loginUser("chef_demo", "password")
            if (loginRes.isSuccess) {
                val user = loginRes.getOrNull()
                _currentUser.value = user
                _authMessage.value = "Welcome back, chef_demo!"
                if (user != null) {
                    seedDemoDataForUser(user)
                }
            } else {
                val regRes = repository.registerUser("chef_demo", "password")
                regRes.fold(
                    onSuccess = { (user, hashResult) ->
                        _currentUser.value = user
                        _authMessage.value = "Demo profile created! (Hardened with ${hashResult.iterations}-round salt)"
                        seedDemoDataForUser(user)
                    },
                    onFailure = { err ->
                        _authError.value = err.message
                    }
                )
            }
        }
    }

    fun seedDemoDataForUser(user: UserEntity) {
        viewModelScope.launch {
            val kitchensList = repository.getKitchens(user.id).firstOrNull() ?: emptyList()
            val kitchenId = kitchensList.firstOrNull()?.id ?: repository.addKitchen(user.id, "Kitchen (Casa)", true)
            repository.seedDemoData(user.id, kitchenId)
        }
    }

    fun setCurrentUser(user: UserEntity?) {
        val prev = _currentUser.value
        _currentUser.value = user
        if (user != null && user.username == "chef_demo" && (prev == null || prev.username != "chef_demo")) {
            seedDemoDataForUser(user)
        }
    }

    fun upgradeToAdFree(onResult: (Boolean, String, UserEntity?) -> Unit = { _, _, _ -> }) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.purchaseAdFree(user.id)
            res.fold(
                onSuccess = { updated ->
                    _currentUser.value = updated
                    _authMessage.value = "Verified Paid Owner! Ads permanently removed."
                    onResult(true, "Upgrade complete! You now have lifetime Ad-Free access.", updated)
                },
                onFailure = { err ->
                    val msg = err.message ?: "Could not complete purchase."
                    _authError.value = msg
                    onResult(false, msg, null)
                }
            )
        }
    }

    fun verifyPaidOwnership(identifier: String, onResult: (Boolean, String, UserEntity?) -> Unit = { _, _, _ -> }) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.verifyAndRestorePaidStatus(user.id, identifier)
            res.fold(
                onSuccess = { updated ->
                    _currentUser.value = updated
                    _authMessage.value = "Verified Paid Owner! Ads permanently removed."
                    onResult(true, "Ownership verified! Ad-free mode activated.", updated)
                },
                onFailure = { err ->
                    val msg = err.message ?: "Could not verify ownership."
                    _authError.value = msg
                    onResult(false, msg, null)
                }
            )
        }
    }

    fun logout() {
        _currentUser.value = null
        _activeKitchen.value = null
        _suggestedRecipes.value = emptyList()
        _authMessage.value = "Logged out safely. Local data remains private on device."
        _authError.value = null
    }

    fun clearAuthMessages() {
        _authMessage.value = null
        _authError.value = null
    }

    // --- Kitchen Actions ---

    fun selectKitchen(kitchen: KitchenEntity) {
        _activeKitchen.value = kitchen
        // Auto refresh suggestions for the newly selected kitchen
        refreshSuggestions()
    }

    fun addKitchen(name: String, isDefault: Boolean = false) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val id = repository.addKitchen(user.id, name, isDefault)
            if (isDefault || _activeKitchen.value == null) {
                _activeKitchen.value = KitchenEntity(id = id, userId = user.id, name = name, isDefault = isDefault)
            }
        }
    }

    fun deleteKitchen(kitchen: KitchenEntity) {
        viewModelScope.launch {
            repository.deleteKitchen(kitchen)
            if (_activeKitchen.value?.id == kitchen.id) {
                _activeKitchen.value = null
            }
        }
    }

    fun updateKitchenName(kitchenId: Long, newName: String) {
        viewModelScope.launch {
            repository.updateKitchenName(kitchenId, newName)
            if (_activeKitchen.value?.id == kitchenId) {
                _activeKitchen.value = _activeKitchen.value?.copy(name = newName.trim())
            }
        }
    }

    fun setupUserEnvironment(kitchenName: String, calorieTarget: Int, protein: Double, carbs: Double, fat: Double) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.updateGoal(
                com.example.data.model.UserGoalEntity(
                    userId = user.id,
                    dailyCalorieTarget = calorieTarget,
                    dailyProteinGrams = protein,
                    dailyCarbsGrams = carbs,
                    dailyFatGrams = fat
                )
            )
            val currentKitchen = _activeKitchen.value
            if (currentKitchen != null) {
                repository.updateKitchenName(currentKitchen.id, kitchenName)
                _activeKitchen.value = currentKitchen.copy(name = kitchenName.trim())
            } else {
                val newId = repository.addKitchen(user.id, kitchenName.trim(), true)
                _activeKitchen.value = com.example.data.model.KitchenEntity(
                    id = newId,
                    userId = user.id,
                    name = kitchenName.trim(),
                    isDefault = true
                )
            }
        }
    }

    // --- Inventory Actions ---

    fun addInventoryItem(
        name: String,
        category: String,
        quantity: Double,
        unit: String,
        expiryDate: String?,
        calories: Int? = null,
        proteinGrams: Double? = null,
        carbsGrams: Double? = null,
        fatGrams: Double? = null
    ) {
        val kitchen = _activeKitchen.value ?: return
        viewModelScope.launch {
            repository.addInventoryItem(
                kitchenId = kitchen.id,
                name = name,
                category = category,
                quantity = quantity,
                unit = unit,
                expiryDate = expiryDate,
                calories = calories,
                proteinGrams = proteinGrams,
                carbsGrams = carbsGrams,
                fatGrams = fatGrams
            )
            refreshSuggestions()
        }
    }

    fun addInventoryItems(items: List<InventoryItemEntity>, onComplete: ((Int) -> Unit)? = null) {
        val kitchen = _activeKitchen.value ?: return
        viewModelScope.launch {
            val ids = repository.addInventoryItems(kitchen.id, items)
            refreshSuggestions()
            onComplete?.invoke(ids.size)
        }
    }

    fun updateInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            repository.updateInventoryItem(item)
            refreshSuggestions()
        }
    }

    fun deleteInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            repository.deleteInventoryItem(item)
            refreshSuggestions()
        }
    }

    // --- Recipe Actions ---

    fun saveRecipe(
        title: String,
        description: String,
        prepMinutes: Int,
        servings: Int,
        category: String,
        ingredients: List<RecipeIngredient>,
        instructions: List<String>,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double,
        source: String = "manual",
        onComplete: ((Long) -> Unit)? = null
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val ingArray = JSONArray()
            for (ing in ingredients) {
                val obj = JSONObject()
                obj.put("name", ing.name)
                obj.put("amount", ing.amount)
                obj.put("unit", ing.unit)
                ingArray.put(obj)
            }

            val stepArray = JSONArray()
            for (step in instructions) {
                stepArray.put(step)
            }

            val recipe = RecipeEntity(
                userId = user.id,
                title = title.trim(),
                description = description.trim(),
                prepMinutes = prepMinutes,
                servings = servings,
                category = category,
                ingredientsJson = ingArray.toString(),
                instructionsJson = stepArray.toString(),
                calories = calories,
                proteinGrams = protein,
                carbsGrams = carbs,
                fatGrams = fat,
                source = source
            )
            val insertedId = repository.addRecipe(recipe)
            refreshSuggestions()
            onComplete?.invoke(insertedId)
        }
    }

    fun deleteRecipe(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.deleteRecipe(recipe)
            refreshSuggestions()
        }
    }

    fun scanRecipePhoto(context: Context, imageUri: Uri? = null, bitmap: Bitmap? = null) {
        viewModelScope.launch {
            _isScanning.value = true
            _scanError.value = null
            val result = RecipeScannerHelper.analyzeRecipePhoto(context, imageUri, bitmap)
            result.fold(
                onSuccess = { draft ->
                    _scanDraft.value = draft
                    _isScanning.value = false
                },
                onFailure = {
                    val isEs = _currentLanguage.value == AppLanguage.ES_LATAM
                    _scanError.value = if (isEs) {
                        "No se detectó texto legible en la foto. Enfoca la receta con buena luz e intenta de nuevo."
                    } else {
                        "No clear readable text found in photo. Hold steady over printed text with good lighting."
                    }
                    _isScanning.value = false
                }
            )
        }
    }

    fun clearScanDraft() {
        _scanDraft.value = null
    }

    fun clearScanError() {
        _scanError.value = null
    }

    // --- Suggestion Engine ---

    private var lastCalorieTarget: Int? = null
    private var lastTolerance: Int = 200
    private var lastMinProtein: Double? = null
    private var lastMaxCarbs: Double? = null
    private var lastMaxFat: Double? = null
    private var lastStrictOnly: Boolean = false

    fun getSuggestions(
        targetCalories: Int? = null,
        calorieTolerance: Int = 200,
        minProtein: Double? = null,
        maxCarbs: Double? = null,
        maxFat: Double? = null,
        strictInventoryOnly: Boolean = false
    ) {
        val user = _currentUser.value ?: return
        val kitchen = _activeKitchen.value ?: return

        lastCalorieTarget = targetCalories
        lastTolerance = calorieTolerance
        lastMinProtein = minProtein
        lastMaxCarbs = maxCarbs
        lastMaxFat = maxFat
        lastStrictOnly = strictInventoryOnly

        viewModelScope.launch {
            _isSuggesting.value = true
            val results = repository.suggestRecipes(
                userId = user.id,
                kitchenId = kitchen.id,
                targetCalories = targetCalories,
                calorieTolerance = calorieTolerance,
                minProtein = minProtein,
                maxCarbs = maxCarbs,
                maxFat = maxFat,
                strictInventoryOnly = strictInventoryOnly
            )
            _suggestedRecipes.value = results
            _isSuggesting.value = false
        }
    }

    private fun refreshSuggestions() {
        if (_currentUser.value != null && _activeKitchen.value != null) {
            getSuggestions(
                targetCalories = lastCalorieTarget,
                calorieTolerance = lastTolerance,
                minProtein = lastMinProtein,
                maxCarbs = lastMaxCarbs,
                maxFat = lastMaxFat,
                strictInventoryOnly = lastStrictOnly
            )
        }
    }

    // --- Meal Intake Tracker Actions ---

    fun logRecipeAsEaten(mealType: String, recipe: RecipeEntity) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.logMeal(
                userId = user.id,
                dateEpochDay = LocalDate.now().toEpochDay(),
                mealType = mealType,
                recipe = recipe
            )
        }
    }

    fun logCustomMeal(mealType: String, title: String, calories: Int, protein: Double, carbs: Double, fat: Double) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.logCustomIntake(
                userId = user.id,
                dateEpochDay = LocalDate.now().toEpochDay(),
                mealType = mealType,
                title = title,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat
            )
        }
    }

    fun deleteMealLog(logId: Long) {
        viewModelScope.launch {
            repository.deleteMealLog(logId)
        }
    }

    fun updateGoals(calories: Int, protein: Double, carbs: Double, fat: Double) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.updateGoal(
                UserGoalEntity(
                    userId = user.id,
                    dailyCalorieTarget = calories,
                    dailyProteinGrams = protein,
                    dailyCarbsGrams = carbs,
                    dailyFatGrams = fat
                )
            )
        }
    }

    // --- Weekly Nutrition Report & CareTaker Feed Actions ---

    fun setReportWeekOffset(offset: Int) {
        _reportWeekOffset.value = offset.coerceAtLeast(0)
    }

    fun updateDoctorNotes(notes: String) {
        _doctorNotes.value = notes
    }

    fun sendReportToCareTaker(context: Context) {
        val report = weeklyReport.value ?: return
        CareTakerIntegrationHelper.sendReportToCareTakerApp(context, report, _currentLanguage.value)
    }

    fun exportDoctorReport(context: Context) {
        val report = weeklyReport.value ?: return
        CareTakerIntegrationHelper.exportDoctorReport(context, report, _currentLanguage.value)
    }

    fun copyDoctorReport(context: Context) {
        val report = weeklyReport.value ?: return
        CareTakerIntegrationHelper.copyReportToClipboard(context, report, _currentLanguage.value)
    }

    fun parseIngredients(json: String): List<RecipeIngredient> = repository.parseIngredients(json)
    fun parseInstructions(json: String): List<String> = repository.parseInstructions(json)
    fun estimateNutrition(ingredients: List<RecipeIngredient>, servings: Int) =
        NutritionEngine.estimateNutritionForIngredients(ingredients, servings, commonIngredients.value.ifEmpty { null })

    suspend fun getNutritionForIngredient(name: String): IngredientNutritionEntity? =
        repository.getNutritionForIngredient(name)

    fun searchCommonIngredients(query: String) = repository.searchCommonIngredients(query)

    // --- Scheduled Meals Actions ---

    fun scheduleMeal(
        recipe: RecipeEntity,
        dateEpochDay: Long,
        mealType: String,
        servings: Int = 1,
        onSuccess: () -> Unit = {}
    ) {
        val user = _currentUser.value ?: return
        val kitchen = _activeKitchen.value ?: return
        viewModelScope.launch {
            repository.scheduleMeal(
                userId = user.id,
                kitchenId = kitchen.id,
                recipe = recipe,
                dateEpochDay = dateEpochDay,
                mealType = mealType,
                servings = servings
            )
            onSuccess()
        }
    }

    fun deleteScheduledMeal(mealId: Long) {
        viewModelScope.launch {
            repository.deleteScheduledMeal(mealId)
        }
    }

    fun markScheduledMealTaken(meal: ScheduledMealEntity, onDone: () -> Unit = {}) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.markScheduledMealTaken(user.id, meal)
            onDone()
        }
    }

    fun markScheduledMealSkipped(meal: ScheduledMealEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.markScheduledMealSkipped(meal)
            onDone()
        }
    }

    fun changeScheduledMeal(
        meal: ScheduledMealEntity,
        newTitle: String,
        newMealType: String,
        newCalories: Int,
        newProtein: Double,
        newCarbs: Double,
        newFat: Double,
        markAsTaken: Boolean,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.changeScheduledMeal(
                meal = meal,
                newTitle = newTitle,
                newMealType = newMealType,
                newCalories = newCalories,
                newProtein = newProtein,
                newCarbs = newCarbs,
                newFat = newFat,
                markAsTaken = markAsTaken
            )
            onDone()
        }
    }

}

