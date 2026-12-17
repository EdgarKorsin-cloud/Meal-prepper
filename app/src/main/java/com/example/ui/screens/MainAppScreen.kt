package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.ui.components.GuidedDemoTourOverlay
import com.example.ui.components.GuidedTourCatalog
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.RecipeEntity
import com.example.data.model.UserEntity
import com.example.ui.MealPrepperViewModel
import com.example.ui.components.AdFreeUpgradeDialog
import com.example.ui.components.MarginAdBanner
import com.example.ui.components.PrivacyPolicyModal
import com.example.ui.components.TopKitchenBar
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandNavy

import com.example.ui.i18n.AppStrings

enum class NavTab(val title: String) {
    PANTRY("Pantry"),
    RECIPES("Recipes"),
    SUGGESTIONS("Suggest"),
    TRACKER("Tracker")
}

@Composable
fun MainAppScreen(
    viewModel: MealPrepperViewModel,
    currentUser: UserEntity,
    onSignOut: () -> Unit = { viewModel.logout() },
    onUserUpdated: (UserEntity) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedRecipeForDetail by remember { mutableStateOf<RecipeEntity?>(null) }
    var showUpgradeDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showLiveCameraScanner by remember { mutableStateOf(false) }
    var scannerInitialMode by remember { mutableStateOf(ScanTargetMode.RECIPE_CARD) }
    var scannerAllowModeSwitching by remember { mutableStateOf(true) }

    val context = LocalContext.current

    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val strings = AppStrings.get(currentLanguage)

    val vmUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val effectiveUser = vmUser ?: currentUser
    val isPaidOwner = effectiveUser.isPaidOwner

    val activeKitchen by viewModel.activeKitchen.collectAsStateWithLifecycle()
    val kitchens by viewModel.kitchens.collectAsStateWithLifecycle()
    val inventory by viewModel.activeInventory.collectAsStateWithLifecycle()
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    val suggestedRecipes by viewModel.suggestedRecipes.collectAsStateWithLifecycle()
    val isSuggesting by viewModel.isSuggesting.collectAsStateWithLifecycle()
    val dailyGoal by viewModel.dailyGoal.collectAsStateWithLifecycle()
    val todayLogs by viewModel.todayLogs.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val scanDraft by viewModel.scanDraft.collectAsStateWithLifecycle()
    val isGuidedTourActive by viewModel.isGuidedTourActive.collectAsStateWithLifecycle()
    val guidedTourStep by viewModel.guidedTourStep.collectAsStateWithLifecycle()

    // Automatically transition to the feature tab corresponding to the active tour step
    LaunchedEffect(guidedTourStep, isGuidedTourActive) {
        if (isGuidedTourActive) {
            val step = GuidedTourCatalog.steps.getOrNull(guidedTourStep)
            if (step != null) {
                selectedTab = step.tabIndex
            }
        }
    }

    BackHandler(enabled = showLiveCameraScanner || isGuidedTourActive || selectedTab != 0) {
        if (showLiveCameraScanner) {
            showLiveCameraScanner = false
        } else if (isGuidedTourActive) {
            viewModel.dismissGuidedTour()
        } else {
            selectedTab = 0
        }
    }

    Scaffold(
        topBar = {
            TopKitchenBar(
                currentUser = effectiveUser,
                activeKitchen = activeKitchen,
                kitchens = kitchens,
                onSelectKitchen = { viewModel.selectKitchen(it) },
                onAddKitchen = { viewModel.addKitchen(it) },
                onLogout = onSignOut,
                onUpgradeClick = { showUpgradeDialog = true },
                language = currentLanguage,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onStartTourClick = { viewModel.startGuidedTour(0) }
            )
        },
        bottomBar = {
            Column {
                // If user is verified as paid owner, NO ads show anywhere!
                if (!isPaidOwner) {
                    MarginAdBanner(
                        language = currentLanguage,
                        onUpgradeClick = { showUpgradeDialog = true }
                    )
                }
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp
                ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Default.Kitchen else Icons.Outlined.Kitchen,
                            contentDescription = strings.navPantry
                        )
                    },
                    label = { Text(strings.navPantry, fontSize = 11.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandNavy,
                        selectedTextColor = BrandNavy,
                        indicatorColor = BrandCyan.copy(alpha = 0.3f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_tab_pantry")
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 1) Icons.Default.Book else Icons.Outlined.Book,
                            contentDescription = strings.navRecipes
                        )
                    },
                    label = { Text(strings.navRecipes, fontSize = 11.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandNavy,
                        selectedTextColor = BrandNavy,
                        indicatorColor = BrandCyan.copy(alpha = 0.3f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_tab_recipes")
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 2) Icons.Default.AutoAwesome else Icons.Outlined.AutoAwesome,
                            contentDescription = strings.navSuggest
                        )
                    },
                    label = { Text(strings.navSuggest, fontSize = 11.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandNavy,
                        selectedTextColor = BrandNavy,
                        indicatorColor = BrandCyan.copy(alpha = 0.3f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_tab_suggest")
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == 3) Icons.Default.PieChart else Icons.Outlined.PieChart,
                            contentDescription = strings.navTracker
                        )
                    },
                    label = { Text(strings.navTracker, fontSize = 11.sp, fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandNavy,
                        selectedTextColor = BrandNavy,
                        indicatorColor = BrandCyan.copy(alpha = 0.3f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    ),
                    modifier = Modifier.testTag("nav_tab_tracker")
                )
            }
        }
    }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showLiveCameraScanner) {
                CameraRecipeScannerScreen(
                    viewModel = viewModel,
                    activeKitchen = activeKitchen,
                    initialScanMode = scannerInitialMode,
                    allowModeSwitching = scannerAllowModeSwitching,
                    onNavigateBack = { showLiveCameraScanner = false },
                    onOpenPantry = {
                        showLiveCameraScanner = false
                        selectedTab = 0
                    },
                    onOpenRecipes = {
                        showLiveCameraScanner = false
                        selectedTab = 1
                    }
                )
            } else {
                when (selectedTab) {
                    0 -> InventoryScreen(
                        viewModel = viewModel,
                        activeKitchen = activeKitchen,
                        inventory = inventory,
                        onOpenLiveCameraScanner = {
                            scannerInitialMode = ScanTargetMode.INGREDIENTS_LIST
                            scannerAllowModeSwitching = false
                            showLiveCameraScanner = true
                        }
                    )
                    1 -> RecipesScreen(
                        viewModel = viewModel,
                        recipes = recipes,
                        isScanning = isScanning,
                        scanDraft = scanDraft,
                        currentUser = effectiveUser,
                        onUpgradeClick = { showUpgradeDialog = true },
                        onOpenLiveCameraScanner = {
                            scannerInitialMode = ScanTargetMode.RECIPE_CARD
                            scannerAllowModeSwitching = true
                            showLiveCameraScanner = true
                        }
                    )
                    2 -> SuggestionsScreen(
                        viewModel = viewModel,
                        activeKitchen = activeKitchen,
                        suggestedRecipes = suggestedRecipes,
                        isSuggesting = isSuggesting,
                        dailyGoal = dailyGoal,
                        todayLogs = todayLogs,
                        onOpenRecipe = { selectedRecipeForDetail = it }
                    )
                    3 -> TrackerScreen(
                        viewModel = viewModel,
                        dailyGoal = dailyGoal,
                        todayLogs = todayLogs,
                        initialTrackerTab = if (isGuidedTourActive && guidedTourStep == 4) 1 else 0
                    )
                }
            }

            // Recipe Detail Modal when opened from suggestions
            selectedRecipeForDetail?.let { recipe ->
                RecipeDetailModal(
                    recipe = recipe,
                    viewModel = viewModel,
                    language = currentLanguage,
                    onDismiss = { selectedRecipeForDetail = null },
                    onLogMeal = { mealType ->
                        viewModel.logRecipeAsEaten(mealType, recipe)
                        selectedRecipeForDetail = null
                    },
                    onDelete = {
                        viewModel.deleteRecipe(recipe)
                        selectedRecipeForDetail = null
                    }
                )
            }

            // Ad-Free Upgrade & Ownership Verification Dialog
            if (showUpgradeDialog) {
                AdFreeUpgradeDialog(
                    currentUsernameOrEmail = effectiveUser.username,
                    language = currentLanguage,
                    onDismiss = { showUpgradeDialog = false },
                    onConfirmPurchase = {
                        val activity = context as? Activity
                        if (activity != null) {
                            val launched = viewModel.launchBillingFlow(activity)
                            if (!launched) {
                                // Fallback to instant in-app grant
                                viewModel.upgradeToAdFree { success, _, updatedUser ->
                                    if (success) {
                                        showUpgradeDialog = false
                                        if (updatedUser != null) {
                                            onUserUpdated(updatedUser)
                                        }
                                    }
                                }
                            } else {
                                showUpgradeDialog = false
                            }
                        } else {
                            viewModel.upgradeToAdFree { success, _, updatedUser ->
                                if (success) {
                                    showUpgradeDialog = false
                                    if (updatedUser != null) {
                                        onUserUpdated(updatedUser)
                                    }
                                }
                            }
                        }
                    },
                    onVerifyOwnership = { identifier ->
                        viewModel.verifyPaidOwnership(identifier) { success, _, updatedUser ->
                            if (success) {
                                showUpgradeDialog = false
                                if (updatedUser != null) {
                                    onUserUpdated(updatedUser)
                                }
                            }
                        }
                    },
                    onRestorePurchases = {
                        viewModel.restorePurchases { found ->
                            if (found) {
                                showUpgradeDialog = false
                            }
                        }
                    },
                    onViewPrivacyPolicy = {
                        showPrivacyPolicyDialog = true
                    }
                )
            }

            // Google Play Data Safety & Privacy Policy Modal
            if (showPrivacyPolicyDialog) {
                PrivacyPolicyModal(
                    language = currentLanguage,
                    onDismiss = { showPrivacyPolicyDialog = false }
                )
            }

            // Interactive Multi-Step Guided Demo Tour Overlay
            if (isGuidedTourActive) {
                GuidedDemoTourOverlay(
                    currentStepIndex = guidedTourStep,
                    totalSteps = GuidedTourCatalog.steps.size,
                    language = currentLanguage,
                    onNextStep = { viewModel.nextGuidedTourStep() },
                    onPreviousStep = { viewModel.previousGuidedTourStep() },
                    onSkipTour = { viewModel.dismissGuidedTour() }
                )
            }
        }
    }
}
