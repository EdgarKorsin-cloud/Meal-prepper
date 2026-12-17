package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.ScannedRecipeDraft
import com.example.data.NutritionEngine
import com.example.data.model.IngredientNutritionEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.RecipeIngredient
import com.example.ui.MealPrepperViewModel
import com.example.ui.theme.BrandBlueActive
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandSand
import com.example.ui.theme.MacroCalorie
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.MacroFat
import com.example.ui.theme.MacroProtein

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import com.example.data.model.UserEntity
import com.example.ui.components.MealTimeDropdownSection
import com.example.ui.components.MealTimeTag
import com.example.ui.components.PhotoRecipeScannerHeroBanner
import com.example.ui.components.PhotoRecipeScannerModal
import com.example.ui.components.RecipeInlineSummaryBlock
import com.example.ui.components.RecipeNutritionSummaryCard
import com.example.ui.components.ScheduleMealDialog
import com.example.ui.components.VideoAdPosition
import com.example.ui.components.VideoAdSpaceDialog
import com.example.ui.components.calculateSummaryForRecipe
import com.example.ui.components.currentMealTimeTag
import com.example.ui.components.defaultMealTimeExpansionState
import com.example.ui.components.groupByMealTimeTag
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.localizedMealType
import com.example.ui.i18n.localizedPantryCategory
import com.example.ui.i18n.localizedUnitLabel
import com.example.ui.theme.BrandOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    viewModel: MealPrepperViewModel,
    recipes: List<RecipeEntity>,
    isScanning: Boolean,
    scanDraft: ScannedRecipeDraft?,
    currentUser: UserEntity? = null,
    onUpgradeClick: () -> Unit = {},
    onOpenLiveCameraScanner: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPaidOwner = currentUser?.isPaidOwner == true
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isEs = currentLanguage == AppLanguage.ES_LATAM
    val strings = AppStrings.get(currentLanguage)
    val activeMealTime = remember { currentMealTimeTag() }
    var expandedMealSections by remember { mutableStateOf(defaultMealTimeExpansionState()) }
    val groupedRecipes = remember(recipes) { groupByMealTimeTag(recipes) { it.category } }

    var selectedRecipe by remember { mutableStateOf<RecipeEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showScanChoiceDialog by remember { mutableStateOf(false) }
    var showFoodNutritionDbDialog by remember { mutableStateOf(false) }

    // Video Ad Dialog states (free users only)
    var showOpeningVideoAd by remember { mutableStateOf(false) }
    var showClosingVideoAd by remember { mutableStateOf(false) }
    var pendingCloseDraftAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val scanError by viewModel.scanError.collectAsStateWithLifecycle()
    LaunchedEffect(scanError) {
        val err = scanError
        if (!err.isNullOrBlank()) {
            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
            viewModel.clearScanError()
        }
    }

    var pendingCameraPhotoUri by remember { mutableStateOf<Uri?>(null) }

    // Image Pickers
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.scanRecipePhoto(context = context, imageUri = uri)
        }
    }

    val fullResCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val uri = pendingCameraPhotoUri
        if (success && uri != null) {
            viewModel.scanRecipePhoto(context = context, imageUri = uri)
        }
    }

    fun launchFullResSystemCamera() {
        try {
            val photoFile = File.createTempFile("recipe_scan_", ".jpg", context.cacheDir)
            val photoUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            pendingCameraPhotoUri = photoUri
            fullResCameraLauncher.launch(photoUri)
        } catch (_: Exception) {
            onOpenLiveCameraScanner()
        }
    }

    // Camera Permission Launcher with user-friendly handling
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            launchFullResSystemCamera()
        } else {
            Toast.makeText(
                context,
                if (isEs) {
                    "Se necesita permiso de cámara para escanear recetas. También puedes elegir de tu galería."
                } else {
                    "Camera permission is needed to snap recipes. You can also pick from your gallery."
                },
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun launchCameraWithPermissionCheck() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            launchFullResSystemCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun onTriggerScanPhoto() {
        if (!isPaidOwner) {
            // Free user: show video ad space before scanner
            showOpeningVideoAd = true
        } else {
            // Verified paid owner: completely ad-free!
            showScanChoiceDialog = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.recipesTitle,
                                color = BrandCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEs) "${recipes.size} Recetas Saludables" else "${recipes.size} Healthy Recipes",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEs) "Datos nutricionales guardados localmente" else "Nutritional facts stored in local database",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 12.sp
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Scan Recipe Button
                            Button(
                                onClick = { onTriggerScanPhoto() },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandCyan),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("scan_recipe_button")
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.scanPhotoButton, color = BrandNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            // View Local Food Facts DB Button
                            OutlinedButton(
                                onClick = { showFoodNutritionDbDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = ButtonDefaults.outlinedButtonBorder(true).copy(brush = androidx.compose.ui.graphics.SolidColor(Color.White.copy(alpha = 0.6f))),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("view_food_db_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.foodFactsDbButton, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Recipe List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Photo Recipe Scanner ML Kit Hero Banner with direct Camera trigger button
                item {
                    PhotoRecipeScannerHeroBanner(
                        language = currentLanguage,
                        onTriggerCamera = {
                            if (!isPaidOwner) {
                                showOpeningVideoAd = true
                            } else {
                                onOpenLiveCameraScanner()
                            }
                        },
                        onTriggerGallery = {
                            photoPickerLauncher.launch("image/*")
                        }
                    )
                }

                items(MealTimeTag.entries, key = { "recipe_group_${it.key}" }) { mealTag ->
                    val tagRecipes = groupedRecipes[mealTag].orEmpty()
                    if (tagRecipes.isNotEmpty()) {
                        val isRelevant = mealTag == activeMealTime
                        MealTimeDropdownSection(
                            tag = mealTag,
                            count = tagRecipes.size,
                            isRelevantToDeviceTime = isRelevant,
                            isExpanded = expandedMealSections[mealTag] ?: isRelevant,
                            language = currentLanguage,
                            onToggleExpand = {
                                val nextState = !(expandedMealSections[mealTag] ?: isRelevant)
                                expandedMealSections = expandedMealSections.toMutableMap().apply {
                                    put(mealTag, nextState)
                                }
                            }
                        ) {
                            tagRecipes.forEach { recipe ->
                                RecipeCard(
                                    recipe = recipe,
                                    language = currentLanguage,
                                    onClick = { selectedRecipe = recipe },
                                    onQuickLog = {
                                        viewModel.logRecipeAsEaten(mealTag.key, recipe)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Add Recipe FAB
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_recipe_fab"),
            containerColor = BrandNavy,
            contentColor = BrandCyan
        ) {
            Icon(Icons.Default.Add, contentDescription = strings.addRecipeFab, modifier = Modifier.size(28.dp))
        }

        // Scanning Loading Overlay
        if (isScanning) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = BrandNavy, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(strings.analyzingPhoto, fontWeight = FontWeight.Bold, color = BrandNavy, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            strings.analyzingSubtitle,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // Scan Choice Dialog (Camera or Gallery)
    if (showScanChoiceDialog) {
        AlertDialog(
            onDismissRequest = { showScanChoiceDialog = false },
            title = { Text(strings.scanDialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        strings.scanDialogDescription,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = {
                            showScanChoiceDialog = false
                            launchCameraWithPermissionCheck()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = BrandNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.btnTakePhoto, color = BrandNavy, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            showScanChoiceDialog = false
                            photoPickerLauncher.launch("image/*")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = BrandNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.btnPickGallery, color = BrandNavy, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showScanChoiceDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Opening Video Ad Space (Free Users)
    if (showOpeningVideoAd && !isPaidOwner) {
        VideoAdSpaceDialog(
            position = VideoAdPosition.OPENING_SCANNER,
            language = currentLanguage,
            onDismiss = {
                showOpeningVideoAd = false
                showScanChoiceDialog = true
            },
            onUpgradeClick = {
                showOpeningVideoAd = false
                onUpgradeClick()
            }
        )
    }

    // Closing Video Ad Space (Free Users)
    if (showClosingVideoAd && !isPaidOwner) {
        VideoAdSpaceDialog(
            position = VideoAdPosition.CLOSING_SCANNER,
            language = currentLanguage,
            onDismiss = {
                showClosingVideoAd = false
                pendingCloseDraftAction?.invoke()
                pendingCloseDraftAction = null
            },
            onUpgradeClick = {
                showClosingVideoAd = false
                pendingCloseDraftAction?.invoke()
                pendingCloseDraftAction = null
                onUpgradeClick()
            }
        )
    }

    // Photo Recipe Scanner Review & Extracted Ingredients Display Modal
    scanDraft?.let { draft ->
        PhotoRecipeScannerModal(
            draft = draft,
            language = currentLanguage,
            onDismiss = {
                if (!isPaidOwner) {
                    pendingCloseDraftAction = { viewModel.clearScanDraft() }
                    showClosingVideoAd = true
                } else {
                    viewModel.clearScanDraft()
                }
            },
            onRetakeCamera = {
                launchCameraWithPermissionCheck()
            },
            onPickGallery = {
                photoPickerLauncher.launch("image/*")
            },
            onSave = { updatedDraft ->
                viewModel.saveRecipe(
                    title = updatedDraft.title,
                    description = updatedDraft.description,
                    prepMinutes = updatedDraft.prepMinutes,
                    servings = updatedDraft.servings,
                    category = updatedDraft.category,
                    ingredients = updatedDraft.ingredients,
                    instructions = updatedDraft.instructions,
                    calories = updatedDraft.calories,
                    protein = updatedDraft.proteinGrams,
                    carbs = updatedDraft.carbsGrams,
                    fat = updatedDraft.fatGrams,
                    source = "scanned"
                )
                if (!isPaidOwner) {
                    pendingCloseDraftAction = { viewModel.clearScanDraft() }
                    showClosingVideoAd = true
                } else {
                    viewModel.clearScanDraft()
                }
            }
        )
    }

    // Recipe Detail Modal
    selectedRecipe?.let { recipe ->
        RecipeDetailModal(
            recipe = recipe,
            viewModel = viewModel,
            language = currentLanguage,
            onDismiss = { selectedRecipe = null },
            onLogMeal = { mealType ->
                viewModel.logRecipeAsEaten(mealType, recipe)
                selectedRecipe = null
            },
            onDelete = {
                viewModel.deleteRecipe(recipe)
                selectedRecipe = null
            }
        )
    }

    // Manual Add Recipe Dialog
    if (showAddDialog) {
        ManualRecipeAddDialog(
            viewModel = viewModel,
            language = currentLanguage,
            onDismiss = { showAddDialog = false },
            onSave = { title, desc, prep, servings, category, ingredients, steps, cal, p, c, f ->
                viewModel.saveRecipe(
                    title = title,
                    description = desc,
                    prepMinutes = prep,
                    servings = servings,
                    category = category,
                    ingredients = ingredients,
                    instructions = steps,
                    calories = cal,
                    protein = p,
                    carbs = c,
                    fat = f,
                    source = "manual"
                )
                showAddDialog = false
            }
        )
    }

    // Local Ingredient Nutrition Facts Database Dialog
    if (showFoodNutritionDbDialog) {
        IngredientNutritionCatalogDialog(
            viewModel = viewModel,
            language = currentLanguage,
            onDismiss = { showFoodNutritionDbDialog = false }
        )
    }
}

@Composable
fun RecipeCard(
    recipe: RecipeEntity,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onClick: () -> Unit,
    onQuickLog: () -> Unit
) {
    val summary = remember(recipe.id, recipe.ingredientsJson, recipe.servings) {
        calculateSummaryForRecipe(recipe)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("recipe_card_${recipe.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Category badge
                Box(
                    modifier = Modifier
                        .background(BrandNavy.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = localizedMealType(recipe.category, language),
                        color = BrandNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (recipe.source == "scanned") {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(BrandCyan.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            if (language == AppLanguage.ES_LATAM) "Escaneada" else "Photo Scanned",
                            color = BrandNavy,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${recipe.prepMinutes}m", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = recipe.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = BrandNavy
            )

            Text(
                text = recipe.description,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 2,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            // Calculated Recipe Summary View (Calories, Protein, Carbs, Fats from Ingredients List)
            RecipeInlineSummaryBlock(
                summary = summary,
                language = language,
                trailingAction = {
                    IconButton(
                        onClick = onQuickLog,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BrandMint.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = if (language == AppLanguage.ES_LATAM) "Registrar Comida" else "Quick Log Meal",
                            tint = BrandMint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun MacroBadge(label: String, value: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$label: ",
                fontSize = 11.sp,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BrandNavy
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailModal(
    recipe: RecipeEntity,
    viewModel: MealPrepperViewModel,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit,
    onLogMeal: (String) -> Unit,
    onDelete: () -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    val ingredients = remember(recipe) { viewModel.parseIngredients(recipe.ingredientsJson) }
    val instructions = remember(recipe) { viewModel.parseInstructions(recipe.instructionsJson) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(localizedMealType(recipe.category, language).uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandCyan)
                    Text(recipe.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrandNavy)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = if (isEs) "Cerrar" else "Close", tint = Color.Gray)
                }
            }

            Text(recipe.description, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 6.dp))

            // Full Recipe Nutritional Summary View calculated from Ingredients List
            RecipeNutritionSummaryCard(
                recipe = recipe,
                ingredients = ingredients,
                language = language,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Ingredients
            val servingsLabel = if (isEs) {
                if (recipe.servings == 1) "porción" else "porciones"
            } else {
                if (recipe.servings == 1) "serving" else "servings"
            }
            Text(
                if (isEs) "INGREDIENTES (${recipe.servings} $servingsLabel)" else "INGREDIENTS (${recipe.servings} $servingsLabel)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = BrandNavy
            )
            Spacer(modifier = Modifier.height(6.dp))
            ingredients.forEach { ing ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(BrandMint)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(ing.name, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = BrandNavy, modifier = Modifier.weight(1f))
                    Text("${formatQty(ing.amount)} ${localizedUnitLabel(ing.unit, language)}", fontSize = 13.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Instructions
            Text(
                if (isEs) "PASOS DE PREPARACIÓN" else "PREPARATION STEPS",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = BrandNavy
            )
            Spacer(modifier = Modifier.height(6.dp))
            instructions.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("${index + 1}.", fontWeight = FontWeight.Bold, color = BrandIndigo, fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(step, fontSize = 13.sp, color = Color(0xFF334155), lineHeight = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Log Buttons
            Text(
                if (isEs) "REGISTRAR ESTA RECETA COMO:" else "LOG THIS RECIPE AS:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Breakfast", "Lunch", "Dinner", "Snack").forEach { type ->
                    OutlinedButton(
                        onClick = { onLogMeal(type) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Text(
                            localizedMealType(type, language),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavy,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Schedule for Later
            Button(
                onClick = { showScheduleDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("recipe_schedule_meal_button"),
                colors = ButtonDefaults.buttonColors(containerColor = BrandNavy),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isEs) "Programar para Próxima Comida" else "Schedule for Upcoming Meal",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (recipe.userId != null) {
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isEs) "Eliminar Receta" else "Delete Recipe", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showScheduleDialog) {
        ScheduleMealDialog(
            recipes = listOf(recipe),
            language = language,
            onDismiss = { showScheduleDialog = false },
            onConfirm = { rec, dateEpoch, type, serv ->
                viewModel.scheduleMeal(rec, dateEpoch, type, serv) {
                    showScheduleDialog = false
                    onDismiss()
                }
            }
        )
    }
}

@Composable
fun MacroNutrientItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun ScannedRecipeReviewDialog(
    draft: ScannedRecipeDraft,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit,
    onSave: (ScannedRecipeDraft) -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    var title by remember { mutableStateOf(draft.title) }
    var prepMinutes by remember { mutableStateOf(draft.prepMinutes.toString()) }
    var servings by remember { mutableStateOf(draft.servings.toString()) }
    var calories by remember { mutableStateOf(draft.calories.toString()) }
    var protein by remember { mutableStateOf(draft.proteinGrams.toString()) }
    var carbs by remember { mutableStateOf(draft.carbsGrams.toString()) }
    var fat by remember { mutableStateOf(draft.fatGrams.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEs) "Revisar Receta Escaneada" else "Review Scanned Recipe", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    if (isEs) {
                        "Extrajimos estos datos de tu foto. Puedes editar cualquier detalle antes de guardar en tu biblioteca."
                    } else {
                        "We extracted the following from your photo. You can edit any details before saving to your recipe library."
                    },
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isEs) "Título de la Receta" else "Recipe Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = prepMinutes,
                        onValueChange = { prepMinutes = it },
                        label = { Text("Prep (min)") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = servings,
                        onValueChange = { servings = it },
                        label = { Text(if (isEs) "Porciones" else "Servings") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (isEs) "Información Nutricional por Porción" else "Nutrition Facts per Serving",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = BrandNavy
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text(if (isEs) "Calorías" else "Calories") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text(if (isEs) "Proteína (g)" else "Protein (g)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carbs (g)") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text(if (isEs) "Grasas (g)" else "Fat (g)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (isEs) "Ingredientes Detectados (${draft.ingredients.size}):" else "Ingredients Detected (${draft.ingredients.size}):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                draft.ingredients.forEach { ing ->
                    Text("• ${ing.name} (${formatQty(ing.amount)} ${localizedUnitLabel(ing.unit, language)})", fontSize = 12.sp, color = Color.Gray)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        draft.copy(
                            title = title,
                            prepMinutes = prepMinutes.toIntOrNull() ?: draft.prepMinutes,
                            servings = servings.toIntOrNull() ?: draft.servings,
                            calories = calories.toIntOrNull() ?: draft.calories,
                            proteinGrams = protein.toDoubleOrNull() ?: draft.proteinGrams,
                            carbsGrams = carbs.toDoubleOrNull() ?: draft.carbsGrams,
                            fatGrams = fat.toDoubleOrNull() ?: draft.fatGrams
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (title.isNotBlank()) BrandBlueActive else BrandNavy
                )
            ) {
                Text(if (isEs) "Guardar Receta" else "Save to Library")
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
fun ManualRecipeAddDialog(
    viewModel: MealPrepperViewModel,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int, String, List<RecipeIngredient>, List<String>, Int, Double, Double, Double) -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var prepMinutes by remember { mutableStateOf("20") }
    var servings by remember { mutableStateOf("2") }
    var category by remember { mutableStateOf("Dinner") }

    // Ingredient list
    var ingName by remember { mutableStateOf("") }
    var ingAmount by remember { mutableStateOf("100") }
    var ingUnit by remember { mutableStateOf("g") }
    var ingredientList by remember { mutableStateOf(listOf<RecipeIngredient>()) }

    // Step input
    var stepText by remember { mutableStateOf("") }
    var stepList by remember { mutableStateOf(listOf<String>()) }

    // Nutrition
    var calories by remember { mutableStateOf("400") }
    var protein by remember { mutableStateOf("30") }
    var carbs by remember { mutableStateOf("35") }
    var fat by remember { mutableStateOf("12") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEs) "Crear Receta" else "Create Recipe", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isEs) "Título de la Receta" else "Recipe Title") },
                    placeholder = { Text(if (isEs) "Ej. Tostada con Aguacate y Huevo" else "e.g. Avocado Toast with Egg") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isEs) "Descripción Breve" else "Short Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = prepMinutes,
                        onValueChange = { prepMinutes = it },
                        label = { Text("Prep (min)") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = servings,
                        onValueChange = { servings = it },
                        label = { Text(if (isEs) "Porciones" else "Servings") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    if (isEs) "Momento de Comida:" else "Meal Time Tag:",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = BrandNavy
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    items(MealTimeTag.entries) { tag ->
                        FilterChip(
                            selected = category.equals(tag.key, ignoreCase = true),
                            onClick = { category = tag.key },
                            label = { Text(tag.localizedLabel(language), fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandNavy,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                // Add Ingredient sub-row
                Text(
                    if (isEs) "Agregar Ingredientes:" else "Add Ingredients:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = BrandNavy
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = ingName,
                        onValueChange = { ingName = it },
                        label = { Text(if (isEs) "Nombre" else "Name") },
                        modifier = Modifier.weight(1.5f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedTextField(
                        value = ingAmount,
                        onValueChange = { ingAmount = it },
                        label = { Text(if (isEs) "Cant." else "Qty") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedTextField(
                        value = ingUnit,
                        onValueChange = { ingUnit = it },
                        label = { Text(if (isEs) "Unid." else "Unit") },
                        modifier = Modifier.weight(0.9f)
                    )
                    IconButton(
                        onClick = {
                            if (ingName.isNotBlank()) {
                                val amountVal = ingAmount.toDoubleOrNull() ?: 1.0
                                ingredientList = ingredientList + RecipeIngredient(ingName.trim(), amountVal, ingUnit)
                                ingName = ""
                                // Auto estimate nutrition
                                val s = servings.toIntOrNull() ?: 1
                                val est = viewModel.estimateNutrition(ingredientList, s)
                                calories = est.calories.toString()
                                protein = est.proteinGrams.toString()
                                carbs = est.carbsGrams.toString()
                                fat = est.fatGrams.toString()
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (ingName.isNotBlank() || ingAmount.isNotBlank()) BrandBlueActive.copy(alpha = 0.15f) else Color.Transparent)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = if (isEs) "Agregar" else "Add",
                            tint = if (ingName.isNotBlank() || ingAmount.isNotBlank()) BrandBlueActive else BrandNavy
                        )
                    }
                }

                // Autocomplete suggestion chips from local SQLite database
                val commonDbIngredients by viewModel.commonIngredients.collectAsStateWithLifecycle()
                val quickSuggestions = remember(ingName, commonDbIngredients) {
                    if (ingName.length >= 2) {
                        val q = ingName.lowercase().trim()
                        commonDbIngredients.filter {
                            it.normalizedName.contains(q) || it.name.lowercase().contains(q) || it.searchKeywords.lowercase().contains(q)
                        }.take(5)
                    } else emptyList()
                }

                if (quickSuggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        if (isEs) "Autocompletar de base local:" else "Auto-fill from local food database:",
                        fontSize = 11.sp,
                        color = BrandCyan,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        items(quickSuggestions) { suggestion ->
                            SuggestionChip(
                                onClick = {
                                    ingName = suggestion.name
                                    ingUnit = suggestion.defaultUnit
                                    ingAmount = if (suggestion.defaultUnit == "unit") "1" else if (suggestion.defaultUnit in listOf("cup", "tbsp")) "1" else "100"
                                },
                                label = {
                                    Text(
                                        "${suggestion.name} (${suggestion.caloriesPer100g} kcal)",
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

                ingredientList.forEach { ing ->
                    Text("• ${ing.name} (${formatQty(ing.amount)} ${localizedUnitLabel(ing.unit, language)})", fontSize = 12.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                // Steps
                Text(
                    if (isEs) "Agregar Paso de Preparación:" else "Add Instruction Step:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = BrandNavy
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = stepText,
                        onValueChange = { stepText = it },
                        placeholder = { Text(if (isEs) "Ej. Sellar el pollo en sartén..." else "e.g., Sear chicken in pan...") },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (stepText.isNotBlank()) {
                                stepList = stepList + stepText.trim()
                                stepText = ""
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (stepText.isNotBlank()) BrandBlueActive.copy(alpha = 0.15f) else Color.Transparent)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = if (isEs) "Agregar Paso" else "Add Step",
                            tint = if (stepText.isNotBlank()) BrandBlueActive else BrandNavy
                        )
                    }
                }
                stepList.forEachIndexed { i, s ->
                    Text("${i + 1}. $s", fontSize = 12.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    if (isEs) "Información Nutricional por Porción:" else "Nutrition Facts per Serving:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = BrandNavy
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Cal") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("P (g)") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("C (g)") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text(if (isEs) "G (g)" else "F (g)") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            title,
                            description.ifBlank { if (isEs) "Comida preparada en casa." else "Home prepared meal." },
                            prepMinutes.toIntOrNull() ?: 20,
                            servings.toIntOrNull() ?: 1,
                            category,
                            ingredientList,
                            stepList.ifEmpty { listOf(if (isEs) "¡Preparar y disfrutar!" else "Prepare and enjoy!") },
                            calories.toIntOrNull() ?: 400,
                            protein.toDoubleOrNull() ?: 25.0,
                            carbs.toDoubleOrNull() ?: 35.0,
                            fat.toDoubleOrNull() ?: 12.0
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (title.isNotBlank() || description.isNotBlank() || ingredientList.isNotEmpty()) BrandBlueActive else BrandNavy
                )
            ) {
                Text(if (isEs) "Guardar Receta" else "Save Recipe")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEs) "Cancelar" else "Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientNutritionCatalogDialog(
    viewModel: MealPrepperViewModel,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onDismiss: () -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    val commonIngredients by viewModel.commonIngredients.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember(commonIngredients) {
        listOf("All") + commonIngredients.map { it.category }.distinct().sorted()
    }

    val filteredList = remember(commonIngredients, searchQuery, selectedCategory) {
        commonIngredients.filter { item ->
            val matchesCategory = selectedCategory == "All" || item.category == selectedCategory
            val matchesSearch = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true) ||
                item.searchKeywords.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isEs) "Base de Ingredientes Comunes" else "Common Ingredient Facts",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = BrandNavy
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    if (isEs) {
                        "Guardado en SQLite local • Acceso inmediato sin internet"
                    } else {
                        "Cached locally in Room SQLite • Instant offline access with 0 API calls"
                    },
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            if (isEs) "Buscar ingredientes (Pollo, Arroz, Salmón...)" else "Search ingredients (Chicken, Rice, Salmon...)"
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(localizedPantryCategory(cat, language), fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandNavy,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    if (isEs) "BASE DE DATOS (${filteredList.size} ELEMENTOS):" else "DATABASE (${filteredList.size} ITEMS):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavy
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredList, key = { it.id }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BrandSand),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            item.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = BrandNavy
                                        )
                                        Text(
                                            localizedPantryCategory(item.category, language),
                                            fontSize = 11.sp,
                                            color = BrandCyan,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        "${item.caloriesPer100g} kcal / 100g",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MacroCalorie
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("P: ${item.proteinPer100g}g", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MacroProtein)
                                    Text("C: ${item.carbsPer100g}g", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MacroCarbs)
                                    Text("${if (isEs) "G" else "F"}: ${item.fatPer100g}g", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MacroFat)
                                    Text("${if (isEs) "Fibra" else "Fiber"}: ${item.fiberPer100g}g", fontSize = 11.sp, color = Color(0xFF16A34A))
                                }

                                if (item.defaultUnit != "g" && item.gramsPerUnit > 0) {
                                    Text(
                                        if (isEs) {
                                            "Porción estándar: 1 ${localizedUnitLabel(item.defaultUnit, language)} ≈ ${item.gramsPerUnit.toInt()}g"
                                        } else {
                                            "Standard portion: 1 ${item.defaultUnit} ≈ ${item.gramsPerUnit.toInt()}g"
                                        },
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
            ) {
                Text(if (isEs) "Listo" else "Done")
            }
        }
    )
}
