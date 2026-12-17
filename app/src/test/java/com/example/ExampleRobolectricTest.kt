package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.MealPrepperRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Meal Prepper", appName)
    }

    @Test
    fun `test MainActivity launch`() {
        org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
    }

    @Test
    fun `test user registration and login flow in local Room DB`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao()
        )

        // 1. Register new user with custom password
        val regResult = repository.registerUser("chef_alex", "healthyMeals2026")
        assertTrue("Registration should succeed: ${regResult.exceptionOrNull()?.message}", regResult.isSuccess)
        val (user, hashResult) = regResult.getOrThrow()
        assertEquals("chef_alex", user.username)
        assertEquals(8, hashResult.iterations)
        assertFalse(hashResult.isCommonPassword)

        // 2. Successful Login
        val loginResult = repository.loginUser("chef_alex", "healthyMeals2026")
        assertTrue("Login should succeed: ${loginResult.exceptionOrNull()?.message}", loginResult.isSuccess)
        val loggedUser = loginResult.getOrThrow()
        assertEquals("chef_alex", loggedUser.username)

        // 3. Case-Insensitive Login test
        val loginUpper = repository.loginUser("CHEF_ALEX", "healthyMeals2026")
        assertTrue("Case insensitive login should succeed: ${loginUpper.exceptionOrNull()?.message}", loginUpper.isSuccess)

        // 4. Incorrect Password Failure test
        val loginWrongPass = repository.loginUser("chef_alex", "wrongPassword")
        assertTrue("Wrong password should fail", loginWrongPass.isFailure)
        assertEquals("Incorrect password.", loginWrongPass.exceptionOrNull()?.message)

        // 5. Unknown User Failure test
        val loginUnknown = repository.loginUser("non_existent_user_999", "password")
        assertTrue("Unknown user should fail", loginUnknown.isFailure)
        assertEquals("User not found.", loginUnknown.exceptionOrNull()?.message)

        // 6. Common password hardening registration test
        val commonReg = repository.registerUser("common_user", "password")
        assertTrue("Common password registration should succeed", commonReg.isSuccess)
        val (_, commonHash) = commonReg.getOrThrow()
        assertTrue(commonHash.isCommonPassword)
        assertTrue("Iterations should be randomized 8-12", commonHash.iterations in 8..12)

        val commonLogin = repository.loginUser("common_user", "password")
        assertTrue("Common password login should succeed", commonLogin.isSuccess)
    }

    @Test
    fun `test common ingredient nutrition database offline lookup`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao()
        )

        // Ensure database is populated with common ingredients
        repository.ensureCommonIngredients()

        val chicken = repository.getNutritionForIngredient("chicken breast")
        assertTrue("Chicken breast should be found in local database", chicken != null)
        assertTrue("Chicken breast protein per 100g should be > 20g", (chicken?.proteinPer100g ?: 0.0) >= 20.0)

        val egg = repository.getNutritionForIngredient("egg")
        assertTrue("Egg should be found in local database", egg != null)
        assertEquals("unit", egg?.defaultUnit)
        assertEquals(50.0, egg?.gramsPerUnit ?: 0.0, 0.1)

        val salmon = repository.getNutritionForIngredient("salmon")
        assertTrue("Salmon should be found in local database", salmon != null)

        val searchList = repository.searchCommonIngredientsSync("rice")
        assertTrue("Search for 'rice' should return items from local DB", searchList.isNotEmpty())
    }

    @Test
    fun `test free user vs verified paid owner and ad-free upgrade`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao()
        )

        // 1. Regular user is not a paid owner by default (sees ads)
        val regUser = repository.registerUser("standard_chef", "password123")
        assertTrue(regUser.isSuccess)
        val (standardUser, _) = regUser.getOrThrow()
        assertFalse("Standard user must not be paid owner by default", standardUser.isPaidOwner)

        // 2. Upgrade user to Ad-Free for $8.99
        val purchaseResult = repository.purchaseAdFree(standardUser.id)
        assertTrue("Purchase upgrade should succeed", purchaseResult.isSuccess)
        val upgradedUser = purchaseResult.getOrThrow()
        assertTrue("Upgraded user should be marked as paid owner", upgradedUser.isPaidOwner)

        // Check persistence in database
        val isOwnerInDb = database.userDao().isUserPaidOwner(standardUser.id)
        assertEquals(true, isOwnerInDb)

        // 3. User Cuellar171@gmail.com is automatically recognized as verified paid owner
        val cuellarReg = repository.registerUser("Cuellar171@gmail.com", "securePass2026")
        assertTrue(cuellarReg.isSuccess)
        val (cuellarUser, _) = cuellarReg.getOrThrow()
        assertTrue("Cuellar171@gmail.com must be recognized as verified paid owner with zero ads", cuellarUser.isPaidOwner)

        // 4. Verification and restore of paid status
        val anotherUserReg = repository.registerUser("backup_chef", "password123")
        val (backupUser, _) = anotherUserReg.getOrThrow()
        assertFalse(backupUser.isPaidOwner)

        val restoreResult = repository.verifyAndRestorePaidStatus(backupUser.id, "Cuellar171@gmail.com")
        assertTrue("Restoring ownership with Cuellar171@gmail.com must succeed", restoreResult.isSuccess)
        val restoredUser = restoreResult.getOrThrow()
        assertTrue("Restored user must now be paid owner", restoredUser.isPaidOwner)
    }

    @Test
    fun `test registration and setup environment personalization`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao(),
            scheduledMealDao = database.scheduledMealDao()
        )

        // 1. User registers
        val regRes = repository.registerUser("chef_maria", "pass2026")
        assertTrue(regRes.isSuccess)
        val (user, _) = regRes.getOrThrow()

        // 2. Setup Step 2: Customize Kitchen Name
        val kitchens = database.kitchenDao().getKitchensListSync(user.id)
        assertTrue(kitchens.isNotEmpty())
        val defaultKitchen = kitchens.first()
        repository.updateKitchenName(defaultKitchen.id, "Maria's Gourmet Suite")

        val updatedKitchen = database.kitchenDao().getKitchenById(defaultKitchen.id)
        assertEquals("Maria's Gourmet Suite", updatedKitchen?.name)

        // 3. Setup Step 3: Customize Goals (e.g. High Protein Fitness)
        val customGoal = com.example.data.model.UserGoalEntity(
            userId = user.id,
            dailyCalorieTarget = 2400,
            dailyProteinGrams = 175.0,
            dailyCarbsGrams = 250.0,
            dailyFatGrams = 70.0
        )
        repository.updateGoal(customGoal)

        val retrievedGoal = database.userDao().getUserGoal(user.id)
        assertEquals(2400, retrievedGoal?.dailyCalorieTarget)
        assertEquals(175.0, retrievedGoal?.dailyProteinGrams ?: 0.0, 0.1)
    }

    @Test
    fun `test scanned recipe draft saving and nutritional macro computation`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao(),
            scheduledMealDao = database.scheduledMealDao()
        )

        val (user, _) = repository.registerUser("scanner_chef", "password123").getOrThrow()

        // Populate common ingredients so local nutrition calculation works accurately
        repository.ensureCommonIngredients()

        // Draft extracted from photo
        val scannedIngredients = listOf(
            com.example.data.model.RecipeIngredient("Chicken Breast", 300.0, "g"),
            com.example.data.model.RecipeIngredient("Broccoli", 200.0, "g"),
            com.example.data.model.RecipeIngredient("Olive Oil", 15.0, "ml")
        )

        // Estimate nutrition using local DB
        val nutrition = repository.calculateRecipeNutrition(scannedIngredients, servings = 2)
        assertTrue("Calories should be > 200 per serving", nutrition.calories > 200)
        assertTrue("Protein should be > 25g per serving", nutrition.proteinGrams > 25.0)

        // Save recipe to DB
        val recipe = com.example.data.model.RecipeEntity(
            userId = user.id,
            title = "Scanned Chicken & Broccoli Stir-Fry",
            description = "Captured from cookbook photo",
            prepMinutes = 20,
            servings = 2,
            category = "Dinner",
            ingredientsJson = """[{"name":"Chicken Breast","amount":300.0,"unit":"g"},{"name":"Broccoli","amount":200.0,"unit":"g"},{"name":"Olive Oil","amount":15.0,"unit":"ml"}]""",
            instructionsJson = """["Slice chicken","Steam broccoli","Stir fry in oil"]""",
            calories = nutrition.calories,
            proteinGrams = nutrition.proteinGrams,
            carbsGrams = nutrition.carbsGrams,
            fatGrams = nutrition.fatGrams,
            source = "scanned"
        )
        val recipeId = repository.addRecipe(recipe)
        assertTrue(recipeId > 0)

        val saved = database.recipeDao().getRecipeById(recipeId)
        assertEquals("Scanned Chicken & Broccoli Stir-Fry", saved?.title)
        assertEquals("scanned", saved?.source)
        assertEquals(2, saved?.servings)
    }

    @Test
    fun `test weekly nutrition report generation and CareTaker app feed export`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao(),
            scheduledMealDao = database.scheduledMealDao()
        )

        // 1. Register patient user with daily goals: 2000 kcal, 140g Protein, 200g Carbs, 65g Fat
        val (user, _) = repository.registerUser("patient_john", "pass2026").getOrThrow()
        repository.updateGoal(
            com.example.data.model.UserGoalEntity(
                userId = user.id,
                dailyCalorieTarget = 2000,
                dailyProteinGrams = 140.0,
                dailyCarbsGrams = 200.0,
                dailyFatGrams = 65.0
            )
        )

        // 2. Log meals over 7 consecutive days
        val todayEpoch = java.time.LocalDate.now().toEpochDay()
        val startEpoch = todayEpoch - 6

        for (offset in 0..6) {
            val dayEpoch = startEpoch + offset
            // Breakfast
            repository.logCustomIntake(
                userId = user.id,
                dateEpochDay = dayEpoch,
                mealType = "Breakfast",
                title = "Oatmeal with Berries & Whey",
                calories = 450,
                protein = 35.0,
                carbs = 60.0,
                fat = 8.0
            )
            // Lunch
            repository.logCustomIntake(
                userId = user.id,
                dateEpochDay = dayEpoch,
                mealType = "Lunch",
                title = "Grilled Chicken Breast with Brown Rice",
                calories = 650,
                protein = 50.0,
                carbs = 70.0,
                fat = 15.0
            )
            // Dinner
            repository.logCustomIntake(
                userId = user.id,
                dateEpochDay = dayEpoch,
                mealType = "Dinner",
                title = "Salmon Fillet with Roasted Veggies",
                calories = 750,
                protein = 55.0,
                carbs = 40.0,
                fat = 32.0
            )
        }

        // Total daily = 450 + 650 + 750 = 1,850 kcal (Protein: 140g, Carbs: 170g, Fat: 55g)
        // 7 days total calories = 1,850 * 7 = 12,950 kcal

        // 3. Generate Weekly Report
        val doctorNote = "Patient requests physician review on macro distribution prior to cardiologist visit."
        val report = repository.generateWeeklyReport(
            userId = user.id,
            startEpochDay = startEpoch,
            endEpochDay = todayEpoch,
            doctorNotes = doctorNote
        )

        org.junit.Assert.assertNotNull(report)
        assertEquals(user.id, report?.userId)
        assertEquals("Patient john", report?.patientName)
        assertEquals(7, report?.days?.size)
        assertEquals(21, report?.totalMealsLogged)
        assertEquals(12950, report?.totalCalories)
        assertEquals(1850, report?.avgDailyCalories)
        assertEquals(140.0, report?.avgDailyProteinGrams ?: 0.0, 0.1)
        assertEquals(7, report?.daysTracked)
        assertEquals(100.0, report?.targetAdherenceRatePercent ?: 0.0, 0.1)

        // 4. Verify Clinical Summary Document Text in Spanish Latam (default)
        val docTextEs = report?.clinicalSummaryText ?: ""
        assertTrue("Report must contain Spanish doctor appointment header", docTextEs.contains("REPORTE CLÍNICO DE NUTRICIÓN Y ALIMENTACIÓN DEL PACIENTE"))
        assertTrue("Report must state reporting period in Spanish", docTextEs.contains("Período de Reporte"))
        assertTrue("Report must list avg daily calories", docTextEs.contains("1850 kcal"))
        assertTrue("Report must state patient note", docTextEs.contains("cardiologist visit"))
        assertTrue("Report must detail day-by-day meals", docTextEs.contains("Grilled Chicken Breast with Brown Rice"))

        // Also test English report generation
        val reportEn = repository.generateWeeklyReport(
            userId = user.id,
            startEpochDay = startEpoch,
            endEpochDay = todayEpoch,
            doctorNotes = doctorNote,
            language = com.example.ui.i18n.AppLanguage.EN
        )
        val docTextEn = reportEn?.clinicalSummaryText ?: ""
        assertTrue("Report must contain English doctor appointment header", docTextEn.contains("PATIENT NUTRITION & MEAL CLINICAL REPORT"))
        assertTrue("Report must state reporting period in English", docTextEn.contains("Reporting Period"))

        // 5. Verify CareTaker JSON payload is valid and structured for CareTaker ingest
        val jsonPayload = report?.asCareTakerJsonPayload ?: ""
        assertTrue(jsonPayload.contains("\"target_app\": \"CareTaker\""))
        assertTrue(jsonPayload.contains("\"document_type\": \"PATIENT_WEEKLY_NUTRITION_REPORT\""))
        assertTrue(jsonPayload.contains("\"avg_daily_calories\": 1850"))
        assertTrue(jsonPayload.contains("\"total_calories\": 12950"))

        // 6. Test CareTakerIntegrationHelper actions safely
        val feedSuccess = com.example.ui.reports.CareTakerIntegrationHelper.sendReportToCareTakerApp(context, report!!)
        assertTrue("Feeding to CareTaker or opening Android share sheet must succeed", feedSuccess)

        com.example.ui.reports.CareTakerIntegrationHelper.copyReportToClipboard(context, report)
    }

    @Test
    fun `test Spanish Latam complete offline capability and dictionary`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao(),
            scheduledMealDao = database.scheduledMealDao()
        )

        // 1. Verify default language is ES_LATAM and dictionary strings are fully populated
        val stringsEs = com.example.ui.i18n.AppStrings.get(com.example.ui.i18n.AppLanguage.ES_LATAM)
        assertEquals("Despensa", stringsEs.navPantry)
        assertEquals("Recetas", stringsEs.navRecipes)
        assertEquals("Sugerir", stringsEs.navSuggest)
        assertEquals("Registro", stringsEs.navTracker)
        assertEquals("Cocina Principal", stringsEs.defaultKitchenName)

        // 2. Register user and verify initial kitchen is "Cocina Principal"
        val (user, _) = repository.registerUser("chef_latino", "clave2026").getOrThrow()
        val kitchens = database.kitchenDao().getKitchensListSync(user.id)
        assertTrue(kitchens.isNotEmpty())
        assertEquals("Cocina Principal", kitchens.first().name)

        // 3. Ensure offline nutrition database is populated
        repository.ensureCommonIngredients()

        // 4. Test offline lookup with Latin American Spanish terms
        val pollo = repository.getNutritionForIngredient("pechuga de pollo")
        org.junit.Assert.assertNotNull("Pechuga de pollo must resolve offline in DB", pollo)
        assertTrue("Chicken protein must be > 20g per 100g", (pollo?.proteinPer100g ?: 0.0) >= 20.0)

        val frijoles = repository.getNutritionForIngredient("frijoles negros")
        org.junit.Assert.assertNotNull("Frijoles negros must resolve offline in DB", frijoles)
        assertTrue("Black beans fiber must be > 5g per 100g", (frijoles?.fiberPer100g ?: 0.0) >= 5.0)

        val aguacate = repository.getNutritionForIngredient("aguacate")
        org.junit.Assert.assertNotNull("Aguacate must resolve offline in DB", aguacate)
        assertTrue("Avocado fat must be > 10g per 100g", (aguacate?.fatPer100g ?: 0.0) >= 10.0)

        val palta = repository.getNutritionForIngredient("palta")
        org.junit.Assert.assertNotNull("Palta must also resolve offline in DB", palta)

        val arroz = repository.getNutritionForIngredient("arroz blanco")
        org.junit.Assert.assertNotNull("Arroz blanco must resolve offline in DB", arroz)

        val avena = repository.getNutritionForIngredient("avena")
        org.junit.Assert.assertNotNull("Avena must resolve offline in DB", avena)

        // 5. Test offline recipe nutrition calculation with Spanish ingredients
        val spanishIngredients = listOf(
            com.example.data.model.RecipeIngredient("Pechuga de Pollo", 200.0, "g"),
            com.example.data.model.RecipeIngredient("Arroz Blanco", 150.0, "g"),
            com.example.data.model.RecipeIngredient("Aguacate", 50.0, "g"),
            com.example.data.model.RecipeIngredient("Frijoles Negros", 100.0, "g")
        )
        val computedMacros = repository.calculateRecipeNutrition(spanishIngredients, servings = 1)
        assertTrue("Calories for Latin meal must be computed offline (> 400 kcal)", computedMacros.calories > 400)
        assertTrue("Protein must be computed offline (> 40g)", computedMacros.proteinGrams > 40.0)
    }

    @Test
    fun `test scheduled meal tracking status taken skipped changed and intake logging`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao(),
            scheduledMealDao = database.scheduledMealDao()
        )

        val (user, _) = repository.registerUser("track_chef", "pass1234").getOrThrow()
        val kitchen = database.kitchenDao().getKitchensListSync(user.id).first()
        val today = java.time.LocalDate.now().toEpochDay()

        val sampleRecipe = com.example.data.model.RecipeEntity(
            id = 999L,
            userId = user.id,
            title = "Salmon con Esparragos",
            description = "Rico en omega 3",
            prepMinutes = 25,
            servings = 1,
            category = "Cena",
            ingredientsJson = "[]",
            instructionsJson = "[]",
            calories = 520,
            proteinGrams = 42.0,
            carbsGrams = 8.0,
            fatGrams = 22.0
        )

        // 1. Schedule meal for today
        val mealId = repository.scheduleMeal(
            userId = user.id,
            kitchenId = kitchen.id,
            recipe = sampleRecipe,
            dateEpochDay = today,
            mealType = "Dinner",
            servings = 1
        )
        assertTrue(mealId > 0)

        val scheduledMealsToday = repository.getUpcomingScheduledMealsSync(kitchen.id, today)
        val scheduledMeal = scheduledMealsToday.first { it.id == mealId }
        assertEquals("SCHEDULED", scheduledMeal.status)
        assertEquals(520, scheduledMeal.calories)

        // 2. Mark as TAKEN -> verify status is TAKEN and added to daily intake logs
        repository.markScheduledMealTaken(user.id, scheduledMeal)

        val updatedScheduled = repository.getUpcomingScheduledMealsSync(kitchen.id, today).first { it.id == mealId }
        assertEquals("TAKEN", updatedScheduled.status)

        val logsToday = database.mealIntakeLogDao().getLogsForDateRangeSync(user.id, today, today)
        assertTrue("Intake log must contain the taken meal", logsToday.any { it.recipeTitle == "Salmon con Esparragos" && it.calories == 520 })

        // 3. Schedule another meal and mark as SKIPPED
        val skipRecipe = sampleRecipe.copy(id = 1000L, title = "Avena Matutina", calories = 250)
        val skipMealId = repository.scheduleMeal(
            userId = user.id,
            kitchenId = kitchen.id,
            recipe = skipRecipe,
            dateEpochDay = today,
            mealType = "Breakfast",
            servings = 1
        )
        val toSkip = repository.getUpcomingScheduledMealsSync(kitchen.id, today).first { it.id == skipMealId }
        repository.markScheduledMealSkipped(toSkip)

        val skipped = repository.getUpcomingScheduledMealsSync(kitchen.id, today).first { it.id == skipMealId }
        assertEquals("SKIPPED", skipped.status)

        // 4. Change a scheduled meal
        val changeRecipe = sampleRecipe.copy(id = 1001L, title = "Tacos de Pescado", calories = 400)
        val changeMealId = repository.scheduleMeal(
            userId = user.id,
            kitchenId = kitchen.id,
            recipe = changeRecipe,
            dateEpochDay = today,
            mealType = "Lunch",
            servings = 1
        )
        val toChange = repository.getUpcomingScheduledMealsSync(kitchen.id, today).first { it.id == changeMealId }
        repository.changeScheduledMeal(
            meal = toChange,
            newTitle = "Tacos de Salmon Asado",
            newMealType = "Lunch",
            newCalories = 480,
            newProtein = 38.0,
            newCarbs = 25.0,
            newFat = 14.0,
            markAsTaken = true
        )

        val changedMeal = repository.getUpcomingScheduledMealsSync(kitchen.id, today).first { it.id == changeMealId }
        assertEquals("TAKEN", changedMeal.status)
        assertEquals("Tacos de Salmon Asado", changedMeal.recipeTitle)
        assertEquals(480, changedMeal.calories)
    }

    @Test
    fun `test OCR text parser extracts actual scanned recipe without fake chicken breast`() {
        val ocrSample = """
            Sopa De Lentejas Casera
            Ingredientes:
            250 g Lentejas
            100 g Zanahoria
            50 g Cebolla
            10 ml Aceite de Oliva
            Instrucciones:
            1. Picar la zanahoria y la cebolla finamente.
            2. Sofreír las verduras con aceite de oliva.
            3. Agregar las lentejas y agua, cocinar por 30 minutos.
        """.trimIndent()

        val draft = com.example.ai.RecipeScannerHelper.parseOcrTextToRecipeDraft(ocrSample)

        assertEquals("Sopa De Lentejas Casera", draft.title)
        assertTrue("Must detect at least 3 ingredients", draft.ingredients.size >= 3)
        assertTrue("Must detect lentejas", draft.ingredients.any { it.name.contains("Lenteja", ignoreCase = true) })
        assertTrue("Must calculate positive calories from ingredients", draft.calories > 0)
        assertTrue("Must have instructions", draft.instructions.isNotEmpty())
    }

    @Test
    fun `test ad-free pricing $8_99 and ownership restore`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao(),
            scheduledMealDao = database.scheduledMealDao()
        )

        val (user, _) = repository.registerUser("buyer_user", "password123").getOrThrow()
        assertFalse(user.isPaidOwner)

        // Restore using sku identifier
        val verified = repository.verifyAndRestorePaidStatus(user.id, "mealprepper_ad_free_lifetime").getOrThrow()
        assertTrue("User must be marked as paid owner", verified.isPaidOwner)
    }

    @Test
    fun `test seedDemoData populates inventory, logs and scheduled dinner`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao(),
            scheduledMealDao = database.scheduledMealDao()
        )

        val (user, _) = repository.registerUser("chef_demo_test", "password").getOrThrow()
        val kitchenId = repository.addKitchen(user.id, "Demo Kitchen", true)

        repository.seedDemoData(user.id, kitchenId)

        // 1. Verify pantry inventory seeded
        val inv = repository.getInventoryListSync(kitchenId)
        assertTrue("Must seed inventory items", inv.size >= 5)
        assertTrue("Must include Chicken Breast", inv.any { it.name.contains("Chicken", ignoreCase = true) })
        assertTrue("Must include Greek Yogurt", inv.any { it.name.contains("Yogurt", ignoreCase = true) })

        // 2. Verify today's logs seeded
        val todayEpoch = java.time.LocalDate.now().toEpochDay()
        val todayLogs = database.mealIntakeLogDao().getLogsForDateRangeSync(user.id, todayEpoch, todayEpoch)
        assertTrue("Must seed today's meal logs", todayLogs.size >= 3)
        val totalCalories = todayLogs.sumOf { it.calories }
        assertTrue("Must have consumed calories > 1000", totalCalories > 1000)

        // 3. Verify 7-day trend logs exist
        val weekLogs = database.mealIntakeLogDao().getLogsForDateRangeSync(user.id, todayEpoch - 6, todayEpoch)
        assertTrue("Must have 7 days of logs for trend chart", weekLogs.size >= 7)

        // 4. Verify scheduled dinner exists
        val scheduled = database.scheduledMealDao().getScheduledMealsSync(kitchenId, todayEpoch)
        assertTrue("Must have scheduled meal for today", scheduled.isNotEmpty())
        assertEquals("Dinner", scheduled.first().mealType)
    }

    @Test
    fun `test GuidedTourCatalog steps definition and navigation consistency`() {
        val steps = com.example.ui.components.GuidedTourCatalog.steps
        assertEquals("Tour must have 5 curated feature steps", 5, steps.size)

        // Step 0: Daily Dashboard (Tracker tab 3, sub-tab 0)
        assertEquals(0, steps[0].stepIndex)
        assertEquals(3, steps[0].tabIndex)
        assertEquals(0, steps[0].trackerSubTab)
        assertTrue(steps[0].title.contains("Dashboard", ignoreCase = true))

        // Step 1: Smart Pantry (tab 0)
        assertEquals(1, steps[1].stepIndex)
        assertEquals(0, steps[1].tabIndex)

        // Step 2: Recipe Scanner (tab 1)
        assertEquals(2, steps[2].stepIndex)
        assertEquals(1, steps[2].tabIndex)

        // Step 3: Zero-Waste Suggestion Engine (tab 2)
        assertEquals(3, steps[3].stepIndex)
        assertEquals(2, steps[3].tabIndex)

        // Step 4: Clinical Doctor & CareTaker Report (Tracker tab 3, sub-tab 1)
        assertEquals(4, steps[4].stepIndex)
        assertEquals(3, steps[4].tabIndex)
        assertEquals(1, steps[4].trackerSubTab)
        assertTrue(steps[4].title.contains("CareTaker", ignoreCase = true))

        // Ensure all steps have non-empty titles, descriptions, and highlights
        for (step in steps) {
            assertTrue("Title must not be empty", step.title.isNotBlank())
            assertTrue("Description must not be empty", step.description.isNotBlank())
            assertTrue("Highlights must not be empty", step.highlights.isNotEmpty())
            assertTrue("Action hint must not be empty", step.actionHint.isNotBlank())
        }
    }

    @Test
    fun `test pantry Room schema and inventory add edit remove lifecycle`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val inventoryDao = database.inventoryDao()
        val kitchenDao = database.kitchenDao()
        val userDao = database.userDao()

        // 1. Create User and Kitchen in Room
        val userId = userDao.insertUser(com.example.data.model.UserEntity(username = "pantry_tester", passwordHash = "hash123", salt = "salt123", iterations = 10000))
        val kitchenId = kitchenDao.insertKitchen(com.example.data.model.KitchenEntity(userId = userId, name = "Main Home Kitchen", isDefault = true))

        // 2. ADD: Insert ingredients into Room inventory
        val itemId1 = inventoryDao.insertItem(
            com.example.data.model.InventoryItemEntity(
                kitchenId = kitchenId,
                name = "Organic Avocados",
                category = "Produce",
                quantity = 4.0,
                unit = "pcs",
                expiryDate = "2026-11-15"
            )
        )
        val itemId2 = inventoryDao.insertItem(
            com.example.data.model.InventoryItemEntity(
                kitchenId = kitchenId,
                name = "Greek Yogurt 0%",
                category = "Dairy",
                quantity = 500.0,
                unit = "g",
                expiryDate = "2026-11-20"
            )
        )
        assertTrue("Item 1 must be inserted with ID > 0", itemId1 > 0)
        assertTrue("Item 2 must be inserted with ID > 0", itemId2 > 0)

        // Verify retrieval by ID
        val item = inventoryDao.getItemById(itemId1)
        org.junit.Assert.assertNotNull(item)
        assertEquals("Organic Avocados", item?.name)
        assertEquals(4.0, item?.quantity ?: 0.0, 0.001)

        // 3. EDIT: Update ingredient quantity, category, unit, and expiry
        val updatedItem = item!!.copy(
            name = "Ripe Hass Avocados",
            quantity = 2.0,
            expiryDate = "2026-11-12",
            updatedAt = System.currentTimeMillis()
        )
        inventoryDao.updateItem(updatedItem)

        val retrievedAfterUpdate = inventoryDao.getItemById(itemId1)
        assertEquals("Ripe Hass Avocados", retrievedAfterUpdate?.name)
        assertEquals(2.0, retrievedAfterUpdate?.quantity ?: 0.0, 0.001)
        assertEquals("2026-11-12", retrievedAfterUpdate?.expiryDate)

        // 4. REMOVE: Delete ingredient from Room
        inventoryDao.deleteItem(updatedItem)
        val retrievedAfterDelete = inventoryDao.getItemById(itemId1)
        org.junit.Assert.assertNull("Item must be removed after deletion", retrievedAfterDelete)

        // Remaining inventory count should be 1 (Greek Yogurt)
        val remaining = inventoryDao.getInventoryListSync(kitchenId)
        assertEquals(1, remaining.size)
        assertEquals("Greek Yogurt 0%", remaining.first().name)
    }

    @Test
    fun `test CameraX and ML Kit recipe card scanner auto-adds recipe to Room database`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val recipeDao = database.recipeDao()
        val userDao = database.userDao()

        val userId = userDao.insertUser(
            com.example.data.model.UserEntity(
                username = "camerax_tester",
                passwordHash = "hash456",
                salt = "salt456",
                iterations = 10000
            )
        )

        val cardOcrSample = """
            Lemon Herb Grilled Chicken Breast
            Category: Lunch
            Prep Time: 25 minutes
            Servings: 2
            
            Ingredients:
            - 300g Chicken breast
            - 15ml Olive oil
            - 1 clove Garlic minced
            - 1 pinch Oregano
            
            Instructions:
            1. Marinate chicken breast with olive oil, garlic and oregano.
            2. Grill on medium high heat for 6-8 minutes per side.
            3. Let rest 5 minutes before slicing.
        """.trimIndent()

        // Parse OCR text using RecipeScannerHelper
        val draft = com.example.ai.RecipeScannerHelper.parseOcrTextToRecipeDraft(cardOcrSample)
        assertTrue("Draft title must contain chicken", draft.title.lowercase().contains("chicken"))
        assertTrue("Ingredients must be detected", draft.ingredients.isNotEmpty())
        assertTrue("Instructions must be detected", draft.instructions.isNotEmpty())
        assertTrue("Calories must be estimated", draft.calories > 0)

        // Auto-add to Room database
        val ingJson = org.json.JSONArray().apply {
            draft.ingredients.forEach { ing ->
                put(org.json.JSONObject().apply {
                    put("name", ing.name)
                    put("amount", ing.amount)
                    put("unit", ing.unit)
                })
            }
        }.toString()

        val stepJson = org.json.JSONArray().apply {
            draft.instructions.forEach { put(it) }
        }.toString()

        val recipeEntity = com.example.data.model.RecipeEntity(
            userId = userId,
            title = draft.title,
            description = draft.description,
            prepMinutes = draft.prepMinutes,
            servings = draft.servings,
            category = draft.category,
            ingredientsJson = ingJson,
            instructionsJson = stepJson,
            calories = draft.calories,
            proteinGrams = draft.proteinGrams,
            carbsGrams = draft.carbsGrams,
            fatGrams = draft.fatGrams,
            source = "CameraX ML Kit Scan"
        )

        val recipeId = recipeDao.insertRecipe(recipeEntity)
        assertTrue("Recipe must be inserted with ID > 0", recipeId > 0)

        // Verify retrieval from Room database
        val retrieved = recipeDao.getRecipeById(recipeId)
        org.junit.Assert.assertNotNull(retrieved)
        assertEquals(draft.title, retrieved?.title)
        assertEquals("CameraX ML Kit Scan", retrieved?.source)
        assertEquals(userId, retrieved?.userId)
    }

    @Test
    fun `test CameraX and ML Kit ingredients list scanner auto-adds items to pantry in Room database`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val inventoryDao = database.inventoryDao()
        val kitchenDao = database.kitchenDao()
        val userDao = database.userDao()

        val userId = userDao.insertUser(
            com.example.data.model.UserEntity(
                username = "pantry_list_tester",
                passwordHash = "hash789",
                salt = "salt789",
                iterations = 10000
            )
        )
        val kitchenId = kitchenDao.insertKitchen(
            com.example.data.model.KitchenEntity(
                userId = userId,
                name = "Scanner Kitchen",
                isDefault = true
            )
        )

        val groceryChecklistSample = """
            Weekly Grocery Checklist
            - 2 lbs Chicken breasts
            - 3 Avocados
            - 1 box Brown rice
            - 500g Greek yogurt
            - 2 cans Black beans
            - 1 bottle Extra virgin olive oil
        """.trimIndent()

        // Parse OCR list to inventory items
        val scannedItems = com.example.ai.RecipeScannerHelper.parseOcrTextToInventoryItems(groceryChecklistSample, kitchenId)
        assertTrue("Must extract at least 5 grocery items", scannedItems.size >= 5)

        // Check categorization
        val chickenItem = scannedItems.find { it.name.lowercase().contains("chicken") }
        org.junit.Assert.assertNotNull(chickenItem)
        assertEquals("Protein", chickenItem?.category)

        val avocadoItem = scannedItems.find { it.name.lowercase().contains("avocado") }
        org.junit.Assert.assertNotNull(avocadoItem)
        assertEquals("Produce", avocadoItem?.category)

        // Auto-add batch into Room database
        val insertedIds = inventoryDao.insertItems(scannedItems)
        assertEquals(scannedItems.size, insertedIds.size)

        // Verify items in Room
        val inRoom = inventoryDao.getInventoryListSync(kitchenId)
        assertEquals(scannedItems.size, inRoom.size)
    }

    @Test
    fun `test adding and saving button color token changes to lighter blue when input fields have information`() {
        val defaultColor = com.example.ui.theme.BrandNavy
        val activeColor = com.example.ui.theme.BrandBlueActive

        // Verify active lighter shade of blue is distinct from dark navy
        org.junit.Assert.assertNotEquals(defaultColor, activeColor)

        // When input is empty
        val emptyInputName = ""
        val emptyButtonColor = if (emptyInputName.isNotBlank()) activeColor else defaultColor
        assertEquals(defaultColor, emptyButtonColor)

        // When input has information
        val filledInputName = "Fresh Garlic"
        val activeFilledButtonColor = if (filledInputName.isNotBlank()) activeColor else defaultColor
        assertEquals(activeColor, activeFilledButtonColor)
    }

    @Test
    fun `test pantry nutritional summary card calculation with inventory items`() {
        val inventoryItems = listOf(
            com.example.data.model.InventoryItemEntity(
                kitchenId = 1L,
                name = "Chicken Breast",
                category = "Protein",
                quantity = 500.0,
                unit = "g"
            ),
            com.example.data.model.InventoryItemEntity(
                kitchenId = 1L,
                name = "Brown Rice",
                category = "Grains & Pasta",
                quantity = 300.0,
                unit = "g"
            ),
            com.example.data.model.InventoryItemEntity(
                kitchenId = 1L,
                name = "Hass Avocado",
                category = "Produce",
                quantity = 2.0,
                unit = "pcs"
            ),
            com.example.data.model.InventoryItemEntity(
                kitchenId = 1L,
                name = "Olive Oil",
                category = "Pantry & Spices",
                quantity = 50.0,
                unit = "ml"
            )
        )

        val summary = com.example.data.NutritionEngine.calculateNutritionalSummaryForInventory(
            items = inventoryItems,
            dailyCalorieTarget = 2000
        )

        // Verify total calories and macros are aggregated
        assertTrue("Total calories must be > 1000 kcal", summary.totalCalories > 1000)
        assertTrue("Total protein must be > 100g (from 500g chicken)", summary.totalProteinGrams >= 100.0)
        assertTrue("Total carbs must be > 60g (from 300g cooked rice + avocado)", summary.totalCarbsGrams >= 60.0)
        assertTrue("Total fat must be > 40g (from avocado + oil)", summary.totalFatGrams >= 40.0)
        assertEquals(4, summary.totalItemsTracked)
        assertEquals(4, summary.itemsWithNutritionalData)

        // Verify days of fuel estimate
        assertTrue("Days of fuel estimate should be positive", summary.daysOfFuel > 0.5)

        // Verify macro percentage distribution
        val totalPct = summary.proteinPercentage + summary.carbsPercentage + summary.fatPercentage
        assertTrue("Macro percentages must sum to ~100%", totalPct in 99.0..101.0)

        // Verify category breakdown
        assertTrue("Category breakdown must include Protein", summary.categoryBreakdown.any { it.key == "Protein" && it.value.calories > 0 })
        assertTrue("Category breakdown must include Grains & Pasta", summary.categoryBreakdown.any { it.key == "Grains & Pasta" && it.value.calories > 0 })
        assertTrue("Category breakdown must include Produce", summary.categoryBreakdown.any { it.key == "Produce" && it.value.calories > 0 })
    }

    @Test
    fun `test macro auto fill for meal in registro and ingredient in pantry`() {
        // 1. Auto-fill ingredient in Pantry
        val chickenInfo = com.example.data.NutritionEngine.getNutritionalInfo("Chicken Breast", 250.0, "g")
        org.junit.Assert.assertNotNull("Chicken breast nutritional info must be found", chickenInfo)
        assertTrue("250g Chicken breast should have ~412 kcal", (chickenInfo?.calories ?: 0) in 350..500)
        assertTrue("250g Chicken breast should have ~77g protein", (chickenInfo?.proteinGrams ?: 0.0) > 70.0)

        val avocadoInfo = com.example.data.NutritionEngine.getNutritionalInfo("Avocado", 1.0, "pcs")
        org.junit.Assert.assertNotNull("Avocado nutritional info must be found", avocadoInfo)
        assertTrue("1 avocado should have healthy fats (> 20g)", (avocadoInfo?.fatGrams ?: 0.0) > 20.0)

        // 2. Auto-fill in Spanish (Registro or Pantry)
        val pechugaInfo = com.example.data.NutritionEngine.getNutritionalInfo("Pechuga de Pollo", 100.0, "g")
        org.junit.Assert.assertNotNull("Pechuga de Pollo must resolve in Spanish", pechugaInfo)
        assertEquals(165, pechugaInfo?.calories ?: 0)
        assertEquals(31.0, pechugaInfo?.proteinGrams ?: 0.0, 0.5)

        // 3. Search catalog for suggestion chips
        val riceMatches = com.example.data.CommonIngredientNutritionCatalog.search("arroz")
        assertTrue("Search for 'arroz' should return matches for auto-fill chips", riceMatches.isNotEmpty())

        val eggMatches = com.example.data.CommonIngredientNutritionCatalog.search("egg")
        assertTrue("Search for 'egg' should return matches for auto-fill chips", eggMatches.isNotEmpty())
    }

    @Test
    fun `test meal time grouping collapses sections not relevant to device time`() {
        // 8 AM -> Breakfast expanded, Lunch/Snack/Dinner collapsed
        val morningExpansion = com.example.ui.components.defaultMealTimeExpansionState(hour = 8)
        assertEquals(true, morningExpansion[com.example.ui.components.MealTimeTag.BREAKFAST])
        assertEquals(false, morningExpansion[com.example.ui.components.MealTimeTag.LUNCH])
        assertEquals(false, morningExpansion[com.example.ui.components.MealTimeTag.SNACK])
        assertEquals(false, morningExpansion[com.example.ui.components.MealTimeTag.DINNER])

        // 13 PM -> Lunch expanded only
        val lunchExpansion = com.example.ui.components.defaultMealTimeExpansionState(hour = 13)
        assertEquals(false, lunchExpansion[com.example.ui.components.MealTimeTag.BREAKFAST])
        assertEquals(true, lunchExpansion[com.example.ui.components.MealTimeTag.LUNCH])
        assertEquals(false, lunchExpansion[com.example.ui.components.MealTimeTag.SNACK])
        assertEquals(false, lunchExpansion[com.example.ui.components.MealTimeTag.DINNER])

        // 16 PM -> Snack expanded only
        val snackExpansion = com.example.ui.components.defaultMealTimeExpansionState(hour = 16)
        assertEquals(true, snackExpansion[com.example.ui.components.MealTimeTag.SNACK])
        assertEquals(false, snackExpansion[com.example.ui.components.MealTimeTag.BREAKFAST])
        assertEquals(false, snackExpansion[com.example.ui.components.MealTimeTag.LUNCH])
        assertEquals(false, snackExpansion[com.example.ui.components.MealTimeTag.DINNER])

        // 20 PM -> Dinner expanded only
        val dinnerExpansion = com.example.ui.components.defaultMealTimeExpansionState(hour = 20)
        assertEquals(true, dinnerExpansion[com.example.ui.components.MealTimeTag.DINNER])
        assertEquals(false, dinnerExpansion[com.example.ui.components.MealTimeTag.BREAKFAST])
        assertEquals(false, dinnerExpansion[com.example.ui.components.MealTimeTag.LUNCH])
        assertEquals(false, dinnerExpansion[com.example.ui.components.MealTimeTag.SNACK])

        // Preset recipes cover all 4 meal time tags including Snack and normalize Spanish labels
        val grouped = com.example.ui.components.groupByMealTimeTag(com.example.data.PresetRecipes.list) { it.category }
        assertTrue(grouped[com.example.ui.components.MealTimeTag.BREAKFAST]?.isNotEmpty() == true)
        assertTrue(grouped[com.example.ui.components.MealTimeTag.LUNCH]?.isNotEmpty() == true)
        assertTrue(grouped[com.example.ui.components.MealTimeTag.SNACK]?.isNotEmpty() == true)
        assertTrue(grouped[com.example.ui.components.MealTimeTag.DINNER]?.isNotEmpty() == true)

        assertEquals(com.example.ui.components.MealTimeTag.BREAKFAST, com.example.ui.components.normalizeMealTimeTag("Desayuno"))
        assertEquals(com.example.ui.components.MealTimeTag.LUNCH, com.example.ui.components.normalizeMealTimeTag("Almuerzo"))
        assertEquals(com.example.ui.components.MealTimeTag.SNACK, com.example.ui.components.normalizeMealTimeTag("Merienda"))
        assertEquals(com.example.ui.components.MealTimeTag.DINNER, com.example.ui.components.normalizeMealTimeTag("Cena"))
    }

    @Test
    fun `test demo account quick start does not auto-launch tour and Tour can launch independently`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.ui.MealPrepperViewModel(app)

        assertFalse("Tour should not be active initially", vm.isGuidedTourActive.value)

        // Independent Tour launch via Tour button works cleanly
        vm.startGuidedTour(0)
        assertTrue("Standalone Tour should activate on explicit request", vm.isGuidedTourActive.value)
        assertEquals(0, vm.guidedTourStep.value)

        vm.dismissGuidedTour()
        assertFalse("Tour should dismiss cleanly", vm.isGuidedTourActive.value)

        // Quick-start demo account logs in chef_demo without opening tour
        vm.quickStartDemoUser()
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        Thread.sleep(400)
        org.robolectric.shadows.ShadowLooper.idleMainLooper()

        assertFalse("Demo account quick start must NOT auto-launch the guided tour", vm.isGuidedTourActive.value)
        if (vm.currentUser.value != null) {
            assertEquals("chef_demo", vm.currentUser.value?.username)
        }
    }

    @Test
    fun `test recipe nutritional summary calculates totals and per serving macros from ingredients list`() {
        val ingredients = listOf(
            com.example.data.model.RecipeIngredient(name = "Chicken Breast", amount = 400.0, unit = "g"),
            com.example.data.model.RecipeIngredient(name = "Broccoli", amount = 300.0, unit = "g"),
            com.example.data.model.RecipeIngredient(name = "Brown Rice", amount = 150.0, unit = "g"),
            com.example.data.model.RecipeIngredient(name = "Olive Oil", amount = 15.0, unit = "ml")
        )

        val summary = com.example.data.NutritionEngine.calculateRecipeSummaryFromIngredients(
            ingredients = ingredients,
            servings = 2
        )

        assertEquals(4, summary.ingredientBreakdown.size)
        assertEquals(2, summary.servings)
        assertTrue("Total calories should be positive", summary.totalCalories > 0)
        assertTrue("Total protein should be substantial for 400g chicken", summary.totalProteinGrams > 100.0)
        assertTrue("Total carbs should be positive", summary.totalCarbsGrams > 0.0)
        assertTrue("Total fat should be positive", summary.totalFatGrams > 0.0)

        // Verify per-ingredient breakdown sums match overall totals
        assertEquals(summary.totalCalories, summary.ingredientBreakdown.sumOf { it.calories })
        assertEquals(summary.totalCalories / 2, summary.perServingCalories)

        // Verify calculateSummaryForRecipe parses ingredientsJson and ignores stale placeholder stored macros
        val json = """[
            {"name":"Chicken Breast","amount":400.0,"unit":"g"},
            {"name":"Broccoli","amount":300.0,"unit":"g"},
            {"name":"Brown Rice","amount":150.0,"unit":"g"},
            {"name":"Olive Oil","amount":15.0,"unit":"ml"}
        ]"""
        val recipe = com.example.data.model.RecipeEntity(
            id = 99L,
            title = "Chicken Rice Bowl",
            description = "Test recipe",
            prepMinutes = 15,
            servings = 2,
            category = "Lunch",
            ingredientsJson = json,
            instructionsJson = """["Cook and serve"]""",
            calories = 10, // stale/placeholder value that should be overridden by ingredient sum
            proteinGrams = 1.0,
            carbsGrams = 1.0,
            fatGrams = 1.0,
            source = "manual"
        )

        val recipeSummary = com.example.ui.components.calculateSummaryForRecipe(recipe)
        assertEquals(summary.totalCalories, recipeSummary.totalCalories)
        assertEquals(summary.totalProteinGrams, recipeSummary.totalProteinGrams, 0.01)
        assertEquals(summary.totalCarbsGrams, recipeSummary.totalCarbsGrams, 0.01)
        assertEquals(summary.totalFatGrams, recipeSummary.totalFatGrams, 0.01)
    }

    @Test
    fun `test isItemExpiringSoon detects iso dates within 3 days and textual fallbacks`() {
        val today = java.time.LocalDate.of(2026, 5, 10)

        val expiringToday = com.example.data.model.InventoryItemEntity(
            kitchenId = 1L, name = "Milk", category = "Dairy", quantity = 1.0, unit = "units",
            expiryDate = "2026-05-10"
        )
        val expiringInTwoDays = expiringToday.copy(expiryDate = "2026-05-12")
        val expiringInTenDays = expiringToday.copy(expiryDate = "2026-05-20")
        val textFallbackTwoDays = expiringToday.copy(expiryDate = "in 2 days")
        val blankExpiry = expiringToday.copy(expiryDate = "")

        assertTrue(com.example.ui.components.isItemExpiringSoon(expiringToday, today))
        assertTrue(com.example.ui.components.isItemExpiringSoon(expiringInTwoDays, today))
        assertFalse(com.example.ui.components.isItemExpiringSoon(expiringInTenDays, today))
        assertTrue(com.example.ui.components.isItemExpiringSoon(textFallbackTwoDays, today))
        assertFalse(com.example.ui.components.isItemExpiringSoon(blankExpiry, today))
    }

    @Test
    fun `test inventory item macro persistence and Room MIGRATION_6_7`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = AppDatabase.getDatabase(context)
        val repository = MealPrepperRepository(
            userDao = database.userDao(),
            kitchenDao = database.kitchenDao(),
            inventoryDao = database.inventoryDao(),
            recipeDao = database.recipeDao(),
            logDao = database.mealIntakeLogDao(),
            ingredientNutritionDao = database.ingredientNutritionDao()
        )

        // Verify explicit migration from DB v6 to v7 is configured
        assertEquals(6, AppDatabase.MIGRATION_6_7.startVersion)
        assertEquals(7, AppDatabase.MIGRATION_6_7.endVersion)

        val userId = repository.registerUser("macro_pantry_chef", "securePass99").getOrThrow().first.id
        val kitchenId = repository.addKitchen(userId, "Pantry Macro Kitchen", isDefault = true)

        // 1. Catalog auto-filled item (Chicken Breast 200g)
        val chickenId = repository.addInventoryItem(
            kitchenId = kitchenId,
            name = "Chicken Breast",
            category = "Protein",
            quantity = 200.0,
            unit = "g",
            expiryDate = "2026-12-01"
        )
        // 2. Custom macro override item
        val customId = repository.addInventoryItem(
            kitchenId = kitchenId,
            name = "Homemade Salsa",
            category = "Pantry & Spices",
            quantity = 250.0,
            unit = "g",
            calories = 120,
            proteinGrams = 3.5,
            carbsGrams = 22.0,
            fatGrams = 1.5
        )
        // 3. Unknown ingredient fallback
        val unknownId = repository.addInventoryItem(
            kitchenId = kitchenId,
            name = "Mystery Spice",
            category = "Other",
            quantity = 100.0,
            unit = "g"
        )

        val stored = repository.getInventoryListSync(kitchenId)
        val chicken = stored.first { it.id == chickenId }
        val custom = stored.first { it.id == customId }
        val unknown = stored.first { it.id == unknownId }

        assertTrue("Chicken should auto-populate positive calories", chicken.calories > 200)
        assertTrue("Chicken should auto-populate high protein", chicken.proteinGrams > 40.0)
        assertEquals(120, custom.calories)
        assertEquals(3.5, custom.proteinGrams, 0.01)
        assertEquals(22.0, custom.carbsGrams, 0.01)
        assertEquals(1.5, custom.fatGrams, 0.01)
        assertTrue("Unknown ingredient should receive fallback macros", unknown.calories > 0)
    }

    @Test
    fun `test NutritionEngine resolveInventoryItemNutrition and quantity recalculation`() {
        val baseItem = com.example.data.model.InventoryItemEntity(
            kitchenId = 1L,
            name = "Chicken Breast",
            category = "Protein",
            quantity = 100.0,
            unit = "g"
        )
        val computed = com.example.data.NutritionEngine.resolveInventoryItemNutrition(baseItem)
        assertTrue("Catalog lookup should compute positive calories", computed.calories > 100)
        assertTrue("Catalog lookup should compute positive protein", computed.proteinGrams > 20.0)

        // Custom non-zero values must be preserved
        val customItem = baseItem.copy(
            calories = 500,
            proteinGrams = 40.0,
            carbsGrams = 30.0,
            fatGrams = 20.0
        )
        val preserved = com.example.data.NutritionEngine.resolveInventoryItemNutrition(customItem)
        assertEquals(500, preserved.calories)
        assertEquals(40.0, preserved.proteinGrams, 0.01)
        assertEquals(30.0, preserved.carbsGrams, 0.01)
        assertEquals(20.0, preserved.fatGrams, 0.01)

        // Proportional scaling from 100g -> 250g (2.5x)
        val scaledCustom = com.example.data.NutritionEngine.recalculateNutritionForQuantityChange(customItem, 250.0)
        assertEquals(250.0, scaledCustom.quantity, 0.01)
        assertEquals(1250, scaledCustom.calories)
        assertEquals(100.0, scaledCustom.proteinGrams, 0.01)
        assertEquals(75.0, scaledCustom.carbsGrams, 0.01)
        assertEquals(50.0, scaledCustom.fatGrams, 0.01)

        // Unpopulated item recomputes from catalog when quantity changes from 100g -> 250g
        val scaledBase = com.example.data.NutritionEngine.recalculateNutritionForQuantityChange(baseItem, 250.0)
        assertEquals(250.0, scaledBase.quantity, 0.01)
        assertEquals((computed.calories * 2.5).toInt(), scaledBase.calories)
        assertTrue(scaledBase.proteinGrams > computed.proteinGrams * 2.0)
    }

    @Test
    fun `test complete Spanish ES_LATAM localization helpers preserve English defaults`() {
        val esStrings = com.example.ui.i18n.AppStrings.get(com.example.ui.i18n.AppLanguage.ES_LATAM)
        val enStrings = com.example.ui.i18n.AppStrings.get(com.example.ui.i18n.AppLanguage.EN)

        assertEquals("Despensa", esStrings.navPantry)
        assertEquals("Recetas", esStrings.navRecipes)
        assertEquals("Sugerir", esStrings.navSuggest)
        assertEquals("Registro", esStrings.navTracker)
        assertEquals("Pantry", enStrings.navPantry)

        assertEquals("Proteínas", com.example.ui.i18n.localizedPantryCategory("Protein", com.example.ui.i18n.AppLanguage.ES_LATAM))
        assertEquals("Desayuno", com.example.ui.i18n.localizedMealType("Breakfast", com.example.ui.i18n.AppLanguage.ES_LATAM))
        assertEquals("tazas", com.example.ui.i18n.localizedUnitLabel("cups", com.example.ui.i18n.AppLanguage.ES_LATAM))

        val firstEnglishStep = com.example.ui.components.GuidedTourCatalog.steps.first()
        val firstSpanishStep = com.example.ui.components.GuidedTourCatalog.localizedStep(
            firstEnglishStep,
            com.example.ui.i18n.AppLanguage.ES_LATAM
        )
        assertEquals("Daily Calorie & Macro Dashboard", firstEnglishStep.title)
        assertTrue(firstSpanishStep.title != firstEnglishStep.title)
        assertTrue(firstSpanishStep.description != firstEnglishStep.description)
    }

    @Test
    fun `test OCR legibility gate rejects gibberish and accepts valid recipe text`() {
        val sidewaysGibberish = """
            | / . ,
            l I o e
            x # ~ ^
            m n b v c
            $12.99
            0041 9912
        """.trimIndent()
        val reportGibberish = com.example.ai.RecipeScannerHelper.evaluateOcrLegibility(sidewaysGibberish)
        assertFalse("Sideways & symbol gibberish must be rejected", reportGibberish.isLegible)
        assertEquals(0, com.example.ai.RecipeScannerHelper.filterReadableOcrLines(sidewaysGibberish).size)
        assertEquals(0, com.example.ai.RecipeScannerHelper.parseOcrTextToInventoryItems(sidewaysGibberish, 1L).size)

        val validSpanishRecipe = """
            Pechuga con Espinacas
            Ingredientes:
            - 200 g Pechuga de Pollo
            - 1/2 taza de Avena
            - 2 latas de Frijoles Negros
            SUBTOTAL $14.50
            | l x .
            TOTAL $16.82
        """.trimIndent()

        val reportValid = com.example.ai.RecipeScannerHelper.evaluateOcrLegibility(validSpanishRecipe)
        assertTrue("Readable Spanish recipe text must pass legibility gate", reportValid.isLegible)
        assertTrue("Legible text score must beat gibberish", reportValid.score > reportGibberish.score)

        val cleanItems = com.example.ai.RecipeScannerHelper.parseOcrTextToInventoryItems(validSpanishRecipe, 1L)
        assertFalse("Receipt lines & gibberish must be filtered out", cleanItems.any {
            it.name.contains("subtotal", true) || it.name.contains("total", true) || it.name.contains("|")
        })

        val oatsItem = cleanItems.firstOrNull { it.name.contains("Avena", true) }
        org.junit.Assert.assertNotNull(oatsItem)
        assertEquals(0.5, oatsItem!!.quantity, 0.01)
        assertEquals("cups", oatsItem.unit)

        val beansItem = cleanItems.firstOrNull { it.name.contains("Frijoles", true) }
        org.junit.Assert.assertNotNull(beansItem)
        assertEquals("cans", beansItem!!.unit)
    }

    @Test
    fun `test rotateBitmap rotates sensor-landscape image upright to portrait`() {
        val landscapeBitmap = android.graphics.Bitmap.createBitmap(200, 100, android.graphics.Bitmap.Config.ARGB_8888)
        val rotated = com.example.ai.RecipeScannerHelper.rotateBitmap(landscapeBitmap, 90f)
        assertEquals(100, rotated.width)
        assertEquals(200, rotated.height)

        val same = com.example.ai.RecipeScannerHelper.rotateBitmap(landscapeBitmap, 0f)
        assertEquals(200, same.width)
        assertEquals(100, same.height)
    }
}


