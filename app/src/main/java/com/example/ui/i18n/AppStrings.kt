package com.example.ui.i18n

object AppStrings {

    fun get(lang: AppLanguage): Strings = when (lang) {
        AppLanguage.ES_LATAM -> StringsEsLatam
        AppLanguage.EN -> StringsEn
    }

    interface Strings {
        // App Core
        val appName: String
        val appTagline: String
        val offlineNotice: String

        // Navigation Tabs
        val navPantry: String
        val navRecipes: String
        val navSuggest: String
        val navTracker: String

        // Top Bar
        val defaultKitchenName: String
        val kitchenLabel: String
        val addKitchen: String
        val newKitchenPrompt: String
        val logout: String
        val logoutConfirm: String
        val cancel: String
        val confirm: String
        val adFreeBadge: String
        val languageSelector: String

        // Auth & Fullscreen Setup Flow
        val step1Title: String
        val step2Title: String
        val step3Title: String
        val step4Title: String
        val loginTab: String
        val registerTab: String
        val usernameLabel: String
        val usernamePlaceholder: String
        val passwordLabel: String
        val passwordPlaceholder: String
        val googleSignIn: String
        val orPasswordDivider: String
        val btnNextKitchen: String
        val btnSignIn: String
        val btnInstantDemo: String
        val commonPasswordNotice: String
        val securePasswordNotice: String
        val kitchenNameLabel: String
        val kitchenNamePlaceholder: String
        val quickKitchenPresetsLabel: String
        val cookingStyleLabel: String
        val btnBack: String
        val btnNextGoals: String
        val goalsTitle: String
        val goalsSubtitle: String
        val btnNextReview: String
        val allSetTitle: String
        val allSetSubtitle: String
        val btnEnterKitchen: String
        val overviewAccount: String
        val overviewKitchen: String
        val overviewStyle: String
        val overviewCalories: String
        val overviewMacros: String

        // Inventory Screen
        val inventoryTitle: String
        val inventorySubtitle: String
        val addItemButton: String
        val searchInventory: String
        val emptyInventoryTitle: String
        val emptyInventorySubtitle: String
        val categoryAll: String
        val categoryProtein: String
        val categoryVegetables: String
        val categoryFruits: String
        val categoryDairy: String
        val categoryGrains: String
        val categoryPantry: String
        val categoryOther: String
        val expiresInDays: (Int) -> String
        val expired: String
        val quantityLabel: String
        val unitLabel: String
        val expiryDateLabel: String
        val saveItem: String

        // Recipes Screen
        val recipesTitle: String
        val scanPhotoButton: String
        val foodFactsDbButton: String
        val addRecipeFab: String
        val scanDialogTitle: String
        val scanDialogDescription: String
        val btnTakePhoto: String
        val btnPickGallery: String
        val analyzingPhoto: String
        val analyzingSubtitle: String
        val reviewScannedRecipe: String
        val recipeSavedSuccess: String

        // Suggestions Screen
        val suggestionsTitle: String
        val suggestionsSubtitle: String
        val targetCaloriesFilter: String
        val strictInventoryOnly: String
        val cookThisMeal: String
        val missingIngredientsCount: (Int) -> String
        val allIngredientsInStock: String

        // Tracker Screen
        val dailyTrackerTab: String
        val doctorReportTab: String
        val dailyIntakeHeader: String
        val caloriesLabel: String
        val proteinLabel: String
        val carbsLabel: String
        val fatLabel: String
        val remainingKcal: (Int) -> String
        val overTargetKcal: (Int) -> String
        val quickLogFab: String
        val quickLogTitle: String
        val mealTypeBreakfast: String
        val mealTypeLunch: String
        val mealTypeDinner: String
        val mealTypeSnack: String
        val noMealsLoggedToday: String
        val scheduledMealsHeader: String
        val markAsTaken: String
        val skipMeal: String
        val changeMeal: String
        val mealTakenBadge: String
        val mealSkippedBadge: String
        val mealChangedBadge: String
        val noScheduledMealsToday: String
        val changeMealDialogTitle: String

        // Weekly Doctor Report & CareTaker Feed
        val reportPeriodLabel: String
        val caretakerHeroTitle: String
        val caretakerHeroDescription: String
        val btnFeedCareTaker: String
        val btnExportDoctor: String
        val btnCopyReport: String
        val btnPreviewReport: String
        val weeklySummaryTitle: String
        val targetAdherencePill: (Int) -> String
        val dailyCaloricAvg: String
        val totalWeeklyCalories: String
        val doctorNotesHeader: String
        val doctorNotesEmpty: String
        val btnEditDoctorNotes: String
        val dayByDayLogHeader: String
        val mealsCountLabel: (Int) -> String
        val noMealsThisDay: String
        val reportCopiedToast: String
        val caretakerTransmittingToast: String

        // Ads & Upgrade
        val sponsoredAdBadge: String
        val skipAdInSeconds: (Int) -> String
        val skipAdButton: String
        val removeAdsForeverButton: String
        val adFreeDialogTitle: String
        val adFreeDialogSubtitle: String
        val adFreePrice: String
        val restorePurchases: String
        val privacyPolicy: String
        val privacyPolicyTitle: String
        val privacyPolicyText: String
    }

    object StringsEsLatam : Strings {
        override val appName = "Meal Prepper"
        override val appTagline = "Recetas Inteligentes • Múltiples Cocinas • 100% Sin Conexión"
        override val offlineNotice = "Base de datos SQLite local • 100% Privada y Sin Conexión"

        override val navPantry = "Despensa"
        override val navRecipes = "Recetas"
        override val navSuggest = "Sugerir"
        override val navTracker = "Registro"

        override val defaultKitchenName = "Cocina Principal"
        override val kitchenLabel = "Cocina"
        override val addKitchen = "Agregar Cocina"
        override val newKitchenPrompt = "Nombre de la nueva cocina o despensa:"
        override val logout = "Cerrar Sesión"
        override val logoutConfirm = "¿Deseas cerrar sesión? Tus datos locales se conservan de forma segura en este dispositivo."
        override val cancel = "Cancelar"
        override val confirm = "Aceptar"
        override val adFreeBadge = "Sin Anuncios"
        override val languageSelector = "Idioma / Language"

        override val step1Title = "Paso 1 de 3 • Registro"
        override val step2Title = "Paso 2 de 3 • Configurar Cocina"
        override val step3Title = "Paso 3 de 3 • Metas de Nutrición"
        override val step4Title = "¡Todo Listo, Chef!"
        override val loginTab = "Iniciar Sesión"
        override val registerTab = "Crear Cuenta"
        override val usernameLabel = "Nombre de usuario"
        override val usernamePlaceholder = "Elige tu nombre de usuario"
        override val passwordLabel = "Contraseña"
        override val passwordPlaceholder = "Mínimo 4 caracteres"
        override val googleSignIn = "Continuar con Google"
        override val orPasswordDivider = "O USA USUARIO Y CONTRASEÑA"
        override val btnNextKitchen = "Siguiente: Personalizar Cocina"
        override val btnSignIn = "Entrar a mi Cocina"
        override val btnInstantDemo = "No signup demo"
        override val commonPasswordNotice = "Contraseña común detectada. Reforzada con sal criptográfica de 8 a 12 iteraciones."
        override val securePasswordNotice = "Seguridad criptográfica: Hash salado SHA-256 de 8 iteraciones."
        override val kitchenNameLabel = "Nombre de la Cocina Principal"
        override val kitchenNamePlaceholder = "Ej. Cocina Principal, Despensa Familiar"
        override val quickKitchenPresetsLabel = "Sugerencias de nombres:"
        override val cookingStyleLabel = "Estilo de Cocina / Enfoque Nutricional:"
        override val btnBack = "Atrás"
        override val btnNextGoals = "Siguiente: Metas Diarias"
        override val goalsTitle = "Personaliza tus Metas Diarias"
        override val goalsSubtitle = "Elige un perfil nutricional para calcular sugerencias y registrar déficits."
        override val btnNextReview = "Siguiente: Revisar"
        override val allSetTitle = "¡Todo Listo para Cocinar!"
        override val allSetSubtitle = "Tu perfil, cocina personalizada y metas de nutrición están configurados."
        override val btnEnterKitchen = "Entrar a Mi Cocina"
        override val overviewAccount = "Cuenta"
        override val overviewKitchen = "Cocina Principal"
        override val overviewStyle = "Enfoque"
        override val overviewCalories = "Calorías Diarias"
        override val overviewMacros = "Distribución de Macros"

        override val inventoryTitle = "Inventario de Despensa"
        override val inventorySubtitle = "Gestiona ingredientes y fechas de vencimiento sin conexión"
        override val addItemButton = "+ Agregar Ingrediente"
        override val searchInventory = "Buscar en despensa..."
        override val emptyInventoryTitle = "Despensa Vacía"
        override val emptyInventorySubtitle = "Agrega ingredientes a tu despensa para recibir sugerencias de recetas basadas en lo que tienes."
        override val categoryAll = "Todos"
        override val categoryProtein = "Proteínas"
        override val categoryVegetables = "Verduras / Vegetales"
        override val categoryFruits = "Frutas"
        override val categoryDairy = "Lácteos"
        override val categoryGrains = "Granos / Cereales"
        override val categoryPantry = "Despensa"
        override val categoryOther = "Otros"
        override val expiresInDays = { days: Int -> if (days == 0) "Vence hoy" else if (days == 1) "Vence mañana" else "Vence en $days días" }
        override val expired = "Vencido"
        override val quantityLabel = "Cantidad"
        override val unitLabel = "Unidad (g, ml, pza, taza, oz)"
        override val expiryDateLabel = "Fecha de Vencimiento (opcional)"
        override val saveItem = "Guardar Ingrediente"

        override val recipesTitle = "Libro de Recetas"
        override val scanPhotoButton = "Escanear Foto"
        override val foodFactsDbButton = "Base de Alimentos"
        override val addRecipeFab = "Nueva Receta"
        override val scanDialogTitle = "Escanear Foto de Receta"
        override val scanDialogDescription = "Toma una foto de un libro, tarjeta o ingredientes escritos para transcribir y calcular nutrientes de forma instantánea."
        override val btnTakePhoto = "Tomar Foto con Cámara"
        override val btnPickGallery = "Elegir de la Galería"
        override val analyzingPhoto = "Analizando Foto de Receta..."
        override val analyzingSubtitle = "Extrayendo ingredientes, pasos de cocción y calculando macros nutricionales."
        override val reviewScannedRecipe = "Revisar Receta Escaneada"
        override val recipeSavedSuccess = "¡Receta guardada en tu libro de recetas!"

        override val suggestionsTitle = "Sugerencias Inteligentes"
        override val suggestionsSubtitle = "Recetas que puedes cocinar hoy según tu despensa y metas calóricas"
        override val targetCaloriesFilter = "Calorías Objetivo"
        override val strictInventoryOnly = "Solo con ingredientes disponibles"
        override val cookThisMeal = "Cocinar y Registrar Comida"
        override val missingIngredientsCount = { count: Int -> if (count == 0) "¡Tienes todo!" else "Faltan $count ingredientes" }
        override val allIngredientsInStock = "100% en despensa"

        override val dailyTrackerTab = "Registro Diario"
        override val doctorReportTab = "Reporte Médico y CareTaker"
        override val dailyIntakeHeader = "REGISTRO DE INGESTA DIARIA"
        override val caloriesLabel = "Calorías"
        override val proteinLabel = "Proteína"
        override val carbsLabel = "Carbohidratos"
        override val fatLabel = "Grasas"
        override val remainingKcal = { kcal: Int -> "$kcal kcal restantes" }
        override val overTargetKcal = { kcal: Int -> "$kcal kcal sobre la meta" }
        override val quickLogFab = "Registrar Comida"
        override val quickLogTitle = "Registro Rápido de Comida"
        override val mealTypeBreakfast = "Desayuno"
        override val mealTypeLunch = "Almuerzo"
        override val mealTypeDinner = "Cena"
        override val mealTypeSnack = "Merienda / Snack"
        override val noMealsLoggedToday = "No has registrado comidas hoy"
        override val scheduledMealsHeader = "Comidas Programadas para Hoy"
        override val markAsTaken = "Tomada ✓"
        override val skipMeal = "Omitir ✕"
        override val changeMeal = "Cambiar ✎"
        override val mealTakenBadge = "Consumida • Registrada"
        override val mealSkippedBadge = "Omitida"
        override val mealChangedBadge = "Modificada"
        override val noScheduledMealsToday = "No tienes comidas programadas para hoy"
        override val changeMealDialogTitle = "Modificar Comida Programada"

        override val reportPeriodLabel = "PERÍODO DE REPORTE"
        override val caretakerHeroTitle = "REPORTE MÉDICO Y CARETAKER"
        override val caretakerHeroDescription = "Alimenta los valores nutricionales directamente a la aplicación de monitoreo de pacientes CareTaker para que tu médico o nutriólogo los revise en tu próxima consulta."
        override val btnFeedCareTaker = "Alimentar a la App CareTaker"
        override val btnExportDoctor = "Exportar para Doctor"
        override val btnCopyReport = "Copiar Texto"
        override val btnPreviewReport = "Vista Previa"
        override val weeklySummaryTitle = "Resumen Semanal de Macros"
        override val targetAdherencePill = { pct: Int -> "$pct% Adherencia a la Meta" }
        override val dailyCaloricAvg = "Promedio Calórico Diario"
        override val totalWeeklyCalories = "Total Semanal"
        override val doctorNotesHeader = "Notas de Consulta para el Doctor / Cuidador"
        override val doctorNotesEmpty = "No hay notas añadidas. Toca editar para escribir preguntas, medicamentos o dudas sobre tu alimentación para la consulta."
        override val btnEditDoctorNotes = "Editar Notas para el Doctor"
        override val dayByDayLogHeader = "REGISTRO DE COMIDAS DÍA POR DÍA"
        override val mealsCountLabel = { count: Int -> "$count comidas" }
        override val noMealsThisDay = "Sin comidas registradas en este día"
        override val reportCopiedToast = "¡Reporte clínico copiado al portapapeles para tu cita médica!"
        override val caretakerTransmittingToast = "Transmitiendo reporte nutricional a la app CareTaker..."

        override val sponsoredAdBadge = "ESPACIO DE ANUNCIO EN VIDEO"
        override val skipAdInSeconds = { sec: Int -> "Saltar en ${sec}s" }
        override val skipAdButton = "Saltar Anuncio"
        override val removeAdsForeverButton = "Eliminar Anuncios para Siempre ($8.99)"
        override val adFreeDialogTitle = "Actualizar a Versión Sin Anuncios"
        override val adFreeDialogSubtitle = "Acceso de por vida • Sin interrupciones"
        override val adFreePrice = "$8.99 pago único"
        override val restorePurchases = "Restaurar Compras"
        override val privacyPolicy = "Política de Privacidad"
        override val privacyPolicyTitle = "Política de Privacidad y Seguridad"
        override val privacyPolicyText = "Meal Prepper está diseñado como una aplicación con arquitectura local y privada. Todos tus inventarios, recetas, registros nutricionales e información médica se almacenan de manera local y encriptada en la base de datos SQLite de tu dispositivo. La cámara se utiliza exclusivamente para el escaneo y reconocimiento de texto de recetas en el dispositivo. No compartimos, vendemos ni transmitimos tus datos a terceros. Cumplimos con todas las directrices de seguridad de datos de Google Play."
    }

    object StringsEn : Strings {
        override val appName = "Meal Prepper"
        override val appTagline = "Smart Recipes • Multi-Kitchen • 100% Offline"
        override val offlineNotice = "Local SQLite database • 100% Private and Offline"

        override val navPantry = "Pantry"
        override val navRecipes = "Recipes"
        override val navSuggest = "Suggest"
        override val navTracker = "Tracker"

        override val defaultKitchenName = "Main Kitchen"
        override val kitchenLabel = "Kitchen"
        override val addKitchen = "Add Kitchen"
        override val newKitchenPrompt = "Name of new kitchen or pantry:"
        override val logout = "Log Out"
        override val logoutConfirm = "Do you want to log out? Your local data remains securely stored on this device."
        override val cancel = "Cancel"
        override val confirm = "Confirm"
        override val adFreeBadge = "Ad-Free"
        override val languageSelector = "Language / Idioma"

        override val step1Title = "Step 1 of 3 • Registration"
        override val step2Title = "Step 2 of 3 • Kitchen Setup"
        override val step3Title = "Step 3 of 3 • Nutrition Goals"
        override val step4Title = "All Set, Chef!"
        override val loginTab = "Log In"
        override val registerTab = "Create Account"
        override val usernameLabel = "Username"
        override val usernamePlaceholder = "Choose your username"
        override val passwordLabel = "Password"
        override val passwordPlaceholder = "Minimum 4 characters"
        override val googleSignIn = "Continue with Google"
        override val orPasswordDivider = "OR USE USERNAME & PASSWORD"
        override val btnNextKitchen = "Next: Customize Kitchen"
        override val btnSignIn = "Sign In to Kitchen"
        override val btnInstantDemo = "No signup demo"
        override val commonPasswordNotice = "Common password detected. Hardened with 8–12 round salted hash."
        override val securePasswordNotice = "Cryptographic security: 8-round salted SHA-256 PBKDF2 hashing."
        override val kitchenNameLabel = "Primary Kitchen Name"
        override val kitchenNamePlaceholder = "e.g. Home Kitchen, Studio Pantry"
        override val quickKitchenPresetsLabel = "Name suggestions:"
        override val cookingStyleLabel = "Cooking Style / Focus:"
        override val btnBack = "Back"
        override val btnNextGoals = "Next: Daily Goals"
        override val goalsTitle = "Personalize Daily Goals"
        override val goalsSubtitle = "Choose a nutrition profile to calculate suggestions and track deficits."
        override val btnNextReview = "Next: Review"
        override val allSetTitle = "You're All Set!"
        override val allSetSubtitle = "Your profile, kitchen, and nutrition goals are configured and ready."
        override val btnEnterKitchen = "Enter My Kitchen"
        override val overviewAccount = "Account"
        override val overviewKitchen = "Primary Kitchen"
        override val overviewStyle = "Focus"
        override val overviewCalories = "Daily Calories"
        override val overviewMacros = "Macro Distribution"

        override val inventoryTitle = "Pantry Inventory"
        override val inventorySubtitle = "Manage ingredients and expiration dates offline"
        override val addItemButton = "+ Add Ingredient"
        override val searchInventory = "Search pantry..."
        override val emptyInventoryTitle = "Empty Pantry"
        override val emptyInventorySubtitle = "Add ingredients to your pantry to get smart recipe suggestions based on what you have."
        override val categoryAll = "All"
        override val categoryProtein = "Protein"
        override val categoryVegetables = "Vegetables"
        override val categoryFruits = "Fruits"
        override val categoryDairy = "Dairy"
        override val categoryGrains = "Grains"
        override val categoryPantry = "Pantry"
        override val categoryOther = "Other"
        override val expiresInDays = { days: Int -> if (days == 0) "Expires today" else if (days == 1) "Expires tomorrow" else "Expires in $days days" }
        override val expired = "Expired"
        override val quantityLabel = "Quantity"
        override val unitLabel = "Unit (g, ml, unit, cup, oz)"
        override val expiryDateLabel = "Expiration Date (optional)"
        override val saveItem = "Save Ingredient"

        override val recipesTitle = "Recipe Book"
        override val scanPhotoButton = "Scan Photo"
        override val foodFactsDbButton = "Food Facts DB"
        override val addRecipeFab = "New Recipe"
        override val scanDialogTitle = "Scan Recipe Photo"
        override val scanDialogDescription = "Take a photo of a cookbook, recipe card, or handwritten ingredients to transcribe and calculate nutrition offline."
        override val btnTakePhoto = "Take Photo with Camera"
        override val btnPickGallery = "Choose from Photo Gallery"
        override val analyzingPhoto = "Analyzing Recipe Photo..."
        override val analyzingSubtitle = "Extracting ingredients, cooking steps, and calculating nutritional macros."
        override val reviewScannedRecipe = "Review Scanned Recipe"
        override val recipeSavedSuccess = "Recipe saved to your recipe book!"

        override val suggestionsTitle = "Smart Suggestions"
        override val suggestionsSubtitle = "Recipes you can cook today matching your pantry and calorie goals"
        override val targetCaloriesFilter = "Target Calories"
        override val strictInventoryOnly = "Strict in-stock inventory only"
        override val cookThisMeal = "Cook and Log Meal"
        override val missingIngredientsCount = { count: Int -> if (count == 0) "All ingredients in stock!" else "Missing $count items" }
        override val allIngredientsInStock = "100% in stock"

        override val dailyTrackerTab = "Daily Intake"
        override val doctorReportTab = "Doctor & CareTaker Report"
        override val dailyIntakeHeader = "DAILY INTAKE TRACKER"
        override val caloriesLabel = "Calories"
        override val proteinLabel = "Protein"
        override val carbsLabel = "Carbs"
        override val fatLabel = "Fat"
        override val remainingKcal = { kcal: Int -> "$kcal kcal remaining" }
        override val overTargetKcal = { kcal: Int -> "$kcal kcal over target" }
        override val quickLogFab = "Log Meal"
        override val quickLogTitle = "Quick Meal Log"
        override val mealTypeBreakfast = "Breakfast"
        override val mealTypeLunch = "Lunch"
        override val mealTypeDinner = "Dinner"
        override val mealTypeSnack = "Snack"
        override val noMealsLoggedToday = "No meals logged today"
        override val scheduledMealsHeader = "Today's Scheduled Meals"
        override val markAsTaken = "Taken ✓"
        override val skipMeal = "Skip ✕"
        override val changeMeal = "Change ✎"
        override val mealTakenBadge = "Consumed • Logged"
        override val mealSkippedBadge = "Skipped"
        override val mealChangedBadge = "Changed"
        override val noScheduledMealsToday = "No meals scheduled for today"
        override val changeMealDialogTitle = "Modify Scheduled Meal"

        override val reportPeriodLabel = "REPORTING PERIOD"
        override val caretakerHeroTitle = "CARETAKER & DOCTOR REPORT"
        override val caretakerHeroDescription = "Feed nutritional values directly to the CareTaker patient monitoring app so your physician or dietitian can review intake trends at upcoming appointments."
        override val btnFeedCareTaker = "Feed to CareTaker App"
        override val btnExportDoctor = "Doctor Export"
        override val btnCopyReport = "Copy Text"
        override val btnPreviewReport = "Preview"
        override val weeklySummaryTitle = "Weekly Macro Summary"
        override val targetAdherencePill = { pct: Int -> "$pct% Target Adherence" }
        override val dailyCaloricAvg = "Daily Caloric Average"
        override val totalWeeklyCalories = "Total Weekly"
        override val doctorNotesHeader = "Doctor / Caregiver Appointment Notes"
        override val doctorNotesEmpty = "No specific consultation notes added. Tap edit to write questions, medication updates, or dietary concerns for your appointment."
        override val btnEditDoctorNotes = "Edit Doctor Notes"
        override val dayByDayLogHeader = "DAY-BY-DAY MEAL INTAKE LOG"
        override val mealsCountLabel = { count: Int -> "$count meals" }
        override val noMealsThisDay = "No meals logged for this day"
        override val reportCopiedToast = "Clinical report copied to clipboard for doctor appointment!"
        override val caretakerTransmittingToast = "Transmitting weekly report to CareTaker app..."

        override val sponsoredAdBadge = "SPONSORED VIDEO AD"
        override val skipAdInSeconds = { sec: Int -> "Skip in ${sec}s" }
        override val skipAdButton = "Skip Ad"
        override val removeAdsForeverButton = "Remove All Ads Forever ($8.99)"
        override val adFreeDialogTitle = "Upgrade to Ad-Free"
        override val adFreeDialogSubtitle = "Lifetime access • Never see ads again"
        override val adFreePrice = "$8.99 one-time payment"
        override val restorePurchases = "Restore Purchases"
        override val privacyPolicy = "Privacy Policy"
        override val privacyPolicyTitle = "Privacy Policy & Data Safety"
        override val privacyPolicyText = "Meal Prepper is built with a local-first, privacy-by-design architecture. All pantry inventories, custom recipes, intake tracker logs, and clinical nutrition summaries are stored strictly on your local device in SQLite. The device camera is utilized strictly for on-device optical character recognition (OCR) of recipe text. We never sell, track, or share your personal data with third parties. Fully compliant with Google Play Data Safety policies."
    }
}

fun canonicalPantryCategoryKey(raw: String): String {
    val norm = raw.trim().lowercase()
    return when {
        norm == "all" || norm == "todos" -> "All"
        norm.contains("produce") || norm.contains("vegetable") || norm.contains("fruit") ||
            norm.contains("verdura") || norm.contains("fruta") -> "Produce"
        norm.contains("protein") || norm.contains("proteína") || norm.contains("meat") -> "Protein"
        norm.contains("dairy") || norm.contains("egg") || norm.contains("lácteo") || norm.contains("huevo") -> "Dairy"
        norm.contains("grain") || norm.contains("pasta") || norm.contains("grano") || norm.contains("cereal") -> "Grains & Pasta"
        norm.contains("pantry") || norm.contains("spice") || norm.contains("despensa") || norm.contains("especia") -> "Pantry & Spices"
        else -> "Other"
    }
}

fun localizedPantryCategory(raw: String, lang: AppLanguage): String {
    if (lang == AppLanguage.EN) {
        return when (raw.trim().lowercase()) {
            "all" -> "All"
            "produce" -> "Produce"
            "vegetables" -> "Vegetables"
            "fruits" -> "Fruits"
            "protein", "proteins" -> "Protein"
            "dairy", "dairy/eggs" -> "Dairy"
            "grains & pasta", "grains" -> "Grains & Pasta"
            "pantry & spices", "pantry" -> "Pantry & Spices"
            "other" -> "Other"
            else -> raw
        }
    }
    return when (raw.trim().lowercase()) {
        "all", "todos" -> "Todos"
        "produce" -> "Frutas y Verduras"
        "vegetables" -> "Verduras"
        "fruits" -> "Frutas"
        "protein", "proteins" -> "Proteínas"
        "dairy" -> "Lácteos"
        "dairy/eggs" -> "Lácteos y Huevos"
        "grains & pasta" -> "Granos y Pasta"
        "grains" -> "Granos"
        "pantry & spices" -> "Despensa y Especias"
        "pantry" -> "Despensa"
        "other" -> "Otros"
        else -> raw
    }
}

fun localizedMealType(raw: String, lang: AppLanguage): String {
    val norm = raw.trim().lowercase()
    return if (lang == AppLanguage.ES_LATAM) {
        when {
            norm.contains("breakfast") || norm.contains("desayuno") -> "Desayuno"
            norm.contains("lunch") || norm.contains("almuerzo") || norm.contains("comida") -> "Almuerzo"
            norm.contains("dinner") || norm.contains("cena") -> "Cena"
            norm.contains("snack") || norm.contains("merienda") -> "Merienda"
            else -> raw
        }
    } else {
        when {
            norm.contains("breakfast") || norm.contains("desayuno") -> "Breakfast"
            norm.contains("lunch") || norm.contains("almuerzo") || norm.contains("comida") -> "Lunch"
            norm.contains("dinner") || norm.contains("cena") -> "Dinner"
            norm.contains("snack") || norm.contains("merienda") -> "Snack"
            else -> raw
        }
    }
}

fun localizedUnitLabel(unit: String, lang: AppLanguage): String {
    if (lang == AppLanguage.EN) return unit
    return when (unit.lowercase().trim()) {
        "cups", "cup" -> "tazas"
        "units", "unit" -> "unid."
        "pcs", "pc" -> "pzas"
        "tbsp" -> "cda"
        "tsp" -> "cdta"
        "lbs", "lb" -> "lb"
        "cans", "can" -> "latas"
        "box" -> "cajas"
        "bag" -> "bolsas"
        "bottle" -> "botellas"
        else -> unit
    }
}

