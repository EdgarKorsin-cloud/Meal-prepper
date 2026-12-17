package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.SecurityHelper
import com.example.ui.LoginViewModel
import com.example.ui.MealPrepperViewModel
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

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings

enum class SetupStep(val stepNumber: Int, val title: String) {
    ACCOUNT(1, "Account Creation"),
    KITCHEN(2, "Kitchen Setup"),
    GOALS(3, "Nutrition Goals"),
    CONFIRMATION(4, "All Set")
}

data class GoalPreset(
    val title: String,
    val description: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    viewModel: MealPrepperViewModel,
    loginViewModel: LoginViewModel? = null,
    authMessage: String?,
    authError: String?,
    isLoading: Boolean = false
) {
    val context = LocalContext.current
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val strings = AppStrings.get(currentLanguage)

    var currentStep by remember { mutableStateOf(SetupStep.ACCOUNT) }
    var selectedAuthTab by remember { mutableIntStateOf(1) } // 0 = Log In, 1 = Create Account

    // Account inputs
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Kitchen inputs (Step 2)
    var kitchenName by remember(currentLanguage) {
        mutableStateOf(if (currentLanguage == AppLanguage.ES_LATAM) "Cocina Principal" else "Home Kitchen")
    }
    var selectedCookingStyle by remember(currentLanguage) {
        mutableStateOf(if (currentLanguage == AppLanguage.ES_LATAM) "Comida Casera Balanceada" else "Balanced Whole Foods")
    }

    // Goals inputs (Step 3)
    val presets = remember(currentLanguage) {
        if (currentLanguage == AppLanguage.ES_LATAM) {
            listOf(
                GoalPreset("Salud y Balance", "Equilibrio ideal para energía y vitalidad diaria", 2000, 130.0, 220.0, 65.0),
                GoalPreset("Alta Proteína / Músculo", "Mayor aporte de aminoácidos para entrenamiento activo", 2400, 175.0, 250.0, 70.0),
                GoalPreset("Déficit Calórico / Definición", "Calorías controladas con macros saciantes", 1750, 150.0, 150.0, 50.0),
                GoalPreset("Bajo en Carbohidratos / Keto", "Bajo índice glucémico con grasas saludables", 1900, 135.0, 45.0, 125.0)
            )
        } else {
            listOf(
                GoalPreset("Balanced Health", "Optimal split for daily energy and vitality", 2000, 130.0, 220.0, 65.0),
                GoalPreset("High Protein / Muscle", "High amino acid support for active lifestyles", 2400, 175.0, 250.0, 70.0),
                GoalPreset("Fat Loss / Lean", "Controlled calories with satiety-focused macros", 1750, 150.0, 150.0, 50.0),
                GoalPreset("Low Carb / Keto", "Low glycemic index with healthy fats", 1900, 135.0, 45.0, 125.0)
            )
        }
    }
    var selectedPresetIndex by remember { mutableIntStateOf(0) }
    var customCalories by remember { mutableIntStateOf(2000) }
    var customProtein by remember { mutableDoubleStateOf(130.0) }
    var customCarbs by remember { mutableDoubleStateOf(220.0) }
    var customFat by remember { mutableDoubleStateOf(65.0) }

    val isCommonPassword = remember(password) {
        if (password.isNotBlank()) SecurityHelper.isCommonPassword(password) else false
    }

    // Handle back button across multi-step wizard
    BackHandler(enabled = currentStep != SetupStep.ACCOUNT) {
        currentStep = when (currentStep) {
            SetupStep.KITCHEN -> SetupStep.ACCOUNT
            SetupStep.GOALS -> SetupStep.KITCHEN
            SetupStep.CONFIRMATION -> SetupStep.GOALS
            SetupStep.ACCOUNT -> SetupStep.ACCOUNT
        }
    }

    // Fullscreen Layout Container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
            .testTag("fullscreen_auth_setup_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Fullscreen Top Header with Multi-Step Progress Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (currentStep != SetupStep.ACCOUNT) {
                        IconButton(
                            onClick = {
                                currentStep = when (currentStep) {
                                    SetupStep.KITCHEN -> SetupStep.ACCOUNT
                                    SetupStep.GOALS -> SetupStep.KITCHEN
                                    SetupStep.CONFIRMATION -> SetupStep.GOALS
                                    SetupStep.ACCOUNT -> SetupStep.ACCOUNT
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = BrandNavy
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(BrandNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = BrandCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Column {
                        Text(
                            text = "Meal Prepper",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandNavy
                        )
                        Text(
                            text = when (currentStep) {
                                SetupStep.ACCOUNT -> if (selectedAuthTab == 1) strings.step1Title else (if (currentLanguage == AppLanguage.ES_LATAM) "Chef Registrado • Iniciar Sesión" else "Returning Chef • Sign In")
                                SetupStep.KITCHEN -> strings.step2Title
                                SetupStep.GOALS -> strings.step3Title
                                SetupStep.CONFIRMATION -> strings.step4Title
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandIndigo.copy(alpha = 0.85f)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Language Switcher Toggle Pill (ES 🇲🇽 / EN 🇺🇸)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandNavy.copy(alpha = 0.1f))
                            .border(0.5.dp, BrandNavy.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .clickable { viewModel.toggleLanguage() }
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                            .testTag("auth_language_toggle_button")
                    ) {
                        Text(
                            text = if (currentLanguage == AppLanguage.ES_LATAM) "🇲🇽 ES" else "🇺🇸 EN",
                            color = BrandNavy,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Step Pills indicator
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(SetupStep.ACCOUNT, SetupStep.KITCHEN, SetupStep.GOALS, SetupStep.CONFIRMATION).forEach { step ->
                            Box(
                                modifier = Modifier
                                    .size(width = if (step == currentStep) 20.dp else 8.dp, height = 6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        if (step == currentStep) BrandOrange
                                        else if (step.stepNumber < currentStep.stepNumber) BrandNavy
                                        else Color.LightGray.copy(alpha = 0.5f)
                                    )
                            )
                        }
                    }
                }
            }

            // Top Linear Progress Bar
            val progress = when (currentStep) {
                SetupStep.ACCOUNT -> 0.25f
                SetupStep.KITCHEN -> 0.55f
                SetupStep.GOALS -> 0.85f
                SetupStep.CONFIRMATION -> 1.0f
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = BrandOrange,
                trackColor = Color(0xFFE2E8F0)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Animated Step Content that takes the full screen height smoothly
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    if (targetState.stepNumber > initialState.stepNumber) {
                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> -width } + fadeOut()
                        )
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> width } + fadeOut()
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                label = "setup_step_transition"
            ) { step ->
                when (step) {
                    // STEP 1: Account Creation & Sign In (Fullscreen)
                    SetupStep.ACCOUNT -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (selectedAuthTab == 1)
                                    (if (currentLanguage == AppLanguage.ES_LATAM) "Crea Tu Cuenta de Chef" else "Create Your Prepper Account")
                                else
                                    (if (currentLanguage == AppLanguage.ES_LATAM) "Bienvenido de Vuelta, Chef" else "Welcome Back, Chef"),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = if (selectedAuthTab == 1)
                                    (if (currentLanguage == AppLanguage.ES_LATAM)
                                        "Configura tu perfil seguro para gestionar cocinas, registrar macros y escanear recetas."
                                    else
                                        "Set up your secure profile to customize kitchens, track macros, and scan recipes.")
                                else
                                    (if (currentLanguage == AppLanguage.ES_LATAM)
                                        "Inicia sesión para acceder a tus cocinas, inventario de despensa y comidas guardadas."
                                    else
                                        "Sign in to access your kitchens, pantry inventory, and saved meal plans."),
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Main Auth Container
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_card"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    // Google Sign-In with Credential Manager
                                    Button(
                                        onClick = {
                                            val activity = context as? Activity
                                            if (activity != null && loginViewModel != null) {
                                                loginViewModel.signInWithGoogle(activity)
                                            }
                                        },
                                        enabled = !isLoading,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("google_sign_in_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = Color(0xFF1F1F1F)
                                        ),
                                        border = BorderStroke(1.dp, Color(0xFFDADCE0)),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
                                    ) {
                                        if (isLoading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = BrandNavy,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.AccountCircle,
                                                    contentDescription = strings.googleSignIn,
                                                    tint = BrandNavy,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    strings.googleSignIn,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.sp,
                                                    color = Color(0xFF1F1F1F)
                                                )
                                            }
                                        }
                                    }

                                    // Divider with "OR USE PASSWORD"
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    ) {
                                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE2E8F0))
                                        Text(
                                            text = "  ${strings.orPasswordDivider}  ",
                                            fontSize = 10.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Bold
                                        )
                                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE2E8F0))
                                    }

                                    // Tab Selector for Local Authentication
                                    TabRow(
                                        selectedTabIndex = selectedAuthTab,
                                        containerColor = BrandSand,
                                        indicator = { tabPositions ->
                                            TabRowDefaults.SecondaryIndicator(
                                                Modifier.tabIndicatorOffset(tabPositions[selectedAuthTab]),
                                                color = BrandNavy,
                                                height = 3.dp
                                            )
                                        },
                                        modifier = Modifier.clip(RoundedCornerShape(10.dp))
                                    ) {
                                        Tab(
                                            selected = selectedAuthTab == 1,
                                            onClick = {
                                                selectedAuthTab = 1
                                                viewModel.clearAuthMessages()
                                                loginViewModel?.clearAuthMessages()
                                            },
                                            text = {
                                                Text(
                                                    strings.registerTab,
                                                    fontWeight = if (selectedAuthTab == 1) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (selectedAuthTab == 1) BrandNavy else Color.Gray,
                                                    fontSize = 13.sp
                                                )
                                            },
                                            modifier = Modifier.testTag("register_tab")
                                        )
                                        Tab(
                                            selected = selectedAuthTab == 0,
                                            onClick = {
                                                selectedAuthTab = 0
                                                viewModel.clearAuthMessages()
                                                loginViewModel?.clearAuthMessages()
                                            },
                                            text = {
                                                Text(
                                                    strings.loginTab,
                                                    fontWeight = if (selectedAuthTab == 0) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (selectedAuthTab == 0) BrandNavy else Color.Gray,
                                                    fontSize = 13.sp
                                                )
                                            },
                                            modifier = Modifier.testTag("login_tab")
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Username Input
                                    OutlinedTextField(
                                        value = username,
                                        onValueChange = {
                                            username = it
                                            if (authError != null) {
                                                viewModel.clearAuthMessages()
                                                loginViewModel?.clearAuthMessages()
                                            }
                                        },
                                        label = { Text(strings.usernameLabel) },
                                        placeholder = { Text(strings.usernamePlaceholder) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Person, contentDescription = null, tint = BrandNavy)
                                        },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("username_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrandNavy,
                                            focusedLabelColor = BrandNavy
                                        ),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Password Input
                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = {
                                            password = it
                                            if (authError != null) {
                                                viewModel.clearAuthMessages()
                                                loginViewModel?.clearAuthMessages()
                                            }
                                        },
                                        label = { Text(strings.passwordLabel) },
                                        placeholder = { Text(if (selectedAuthTab == 1) strings.passwordPlaceholder else strings.passwordLabel) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = BrandNavy)
                                        },
                                        trailingIcon = {
                                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                                Icon(
                                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                                    tint = Color.Gray
                                                )
                                            }
                                        },
                                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("password_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrandNavy,
                                            focusedLabelColor = BrandNavy
                                        ),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                if (selectedAuthTab == 0) {
                                                    if (loginViewModel != null) loginViewModel.login(username, password)
                                                    else viewModel.login(username, password)
                                                } else {
                                                    if (username.isNotBlank() && password.length >= 4) {
                                                        kitchenName = if (username.isNotBlank()) {
                                                            if (currentLanguage == AppLanguage.ES_LATAM) "Cocina de ${username.trim()}" else "${username.trim()}'s Kitchen"
                                                        } else {
                                                            if (currentLanguage == AppLanguage.ES_LATAM) "Cocina Principal" else "Home Kitchen"
                                                        }
                                                        currentStep = SetupStep.KITCHEN
                                                    }
                                                }
                                            }
                                        )
                                    )

                                    // Security Indicator Notice
                                    if (password.isNotBlank() && selectedAuthTab == 1) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    if (isCommonPassword) Color(0xFFFFF3CD) else Color(0xFFE8F5E9),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isCommonPassword) Icons.Default.Info else Icons.Default.Shield,
                                                contentDescription = null,
                                                tint = if (isCommonPassword) Color(0xFF856404) else BrandMint,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isCommonPassword) strings.commonPasswordNotice else strings.securePasswordNotice,
                                                fontSize = 11.sp,
                                                color = if (isCommonPassword) Color(0xFF856404) else Color(0xFF2E7D32),
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }

                                    // Error Banner
                                    if (authError != null) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ErrorOutline,
                                                    contentDescription = null,
                                                    tint = Color(0xFFC62828),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = authError,
                                                    color = Color(0xFFC62828),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }

                                    // Success Banner
                                    if (authMessage != null) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = BrandMint,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = authMessage,
                                                    color = Color(0xFF2E7D32),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Primary Action Button
                                    Button(
                                        onClick = {
                                            if (selectedAuthTab == 0) {
                                                // Returning user sign in
                                                if (loginViewModel != null) loginViewModel.login(username, password)
                                                else viewModel.login(username, password)
                                            } else {
                                                // New user registration flow -> Advance to Kitchen Setup
                                                if (username.isBlank()) {
                                                    viewModel.register(username, password)
                                                } else if (password.length < 4) {
                                                    viewModel.register(username, password)
                                                } else {
                                                    kitchenName = if (currentLanguage == AppLanguage.ES_LATAM) {
                                                        "Cocina de ${username.trim()}"
                                                    } else {
                                                        "${username.trim()}'s Kitchen"
                                                    }
                                                    currentStep = SetupStep.KITCHEN
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("auth_submit_button"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BrandNavy,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = if (selectedAuthTab == 0) strings.btnSignIn else strings.btnNextKitchen,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (selectedAuthTab == 1) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // 1-Tap Quick Start Demo Profile
                                    OutlinedButton(
                                        onClick = {
                                            if (loginViewModel != null) loginViewModel.quickStartDemoUser()
                                            else viewModel.quickStartDemoUser()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("demo_quick_start_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Restaurant,
                                            contentDescription = null,
                                            tint = BrandNavy,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            strings.btnInstantDemo,
                                            color = BrandNavy,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Trust Badge
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = BrandMint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.offlineNotice,
                                    fontSize = 11.sp,
                                    color = BrandIndigo.copy(alpha = 0.75f),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // STEP 2: Kitchen Setup (Fullscreen)
                    SetupStep.KITCHEN -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (currentLanguage == AppLanguage.ES_LATAM) "Nombra Tu Cocina Principal" else "Name Your Primary Kitchen",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = if (currentLanguage == AppLanguage.ES_LATAM)
                                    "Meal Prepper te permite organizar múltiples cocinas, despensas y planes de comida. Personalicemos tu primer espacio."
                                else
                                    "Meal Prepper lets you organize multiple cooking locations, pantries, and meal plans. Let's customize your first space.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kitchen_setup_card"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = strings.kitchenNameLabel,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = BrandNavy
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = kitchenName,
                                        onValueChange = { kitchenName = it },
                                        placeholder = { Text(strings.kitchenNamePlaceholder) },
                                        leadingIcon = {
                                            Icon(Icons.Default.Kitchen, contentDescription = null, tint = BrandNavy)
                                        },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("kitchen_name_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrandNavy,
                                            focusedLabelColor = BrandNavy
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = strings.quickKitchenPresetsLabel,
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val kitchenPresets = if (currentLanguage == AppLanguage.ES_LATAM) {
                                            listOf("Cocina Principal", "Despensa Familiar", "Cocina de Casa", "Refrigerador Oficina", "Casa de Campo")
                                        } else {
                                            listOf("Home Kitchen", "Meal Prep HQ", "Master Suite Pantry", "Studio Kitchen", "Family Kitchen")
                                        }
                                        kitchenPresets.forEach { preset ->
                                            FilterChip(
                                                selected = kitchenName == preset,
                                                onClick = { kitchenName = preset },
                                                label = { Text(preset, fontSize = 11.sp) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = BrandCyan.copy(alpha = 0.3f),
                                                    selectedLabelColor = BrandNavy
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(18.dp))

                                    Text(
                                        text = strings.cookingStyleLabel,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = BrandNavy
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val styles = if (currentLanguage == AppLanguage.ES_LATAM) {
                                            listOf(
                                                "Comida Casera Balanceada",
                                                "Alta en Proteína y Fitness",
                                                "Cenas Rápidas (<30 min)",
                                                "Preparación para la Semana",
                                                "Económica y Práctica",
                                                "Basada en Vegetales"
                                            )
                                        } else {
                                            listOf(
                                                "Balanced Whole Foods",
                                                "High Protein & Fitness",
                                                "Quick Dinners (<30 min)",
                                                "Sunday Batch Cooking",
                                                "Budget-Friendly Pantry",
                                                "Plant Forward"
                                            )
                                        }
                                        styles.forEach { style ->
                                            FilterChip(
                                                selected = selectedCookingStyle == style,
                                                onClick = { selectedCookingStyle = style },
                                                label = { Text(style, fontSize = 11.sp) },
                                                leadingIcon = if (selectedCookingStyle == style) {
                                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                                } else null,
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = BrandOrange.copy(alpha = 0.2f),
                                                    selectedLabelColor = BrandNavy
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Navigation Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { currentStep = SetupStep.ACCOUNT },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(strings.btnBack, color = BrandNavy, fontWeight = FontWeight.SemiBold)
                                }

                                Button(
                                    onClick = {
                                        if (kitchenName.isBlank()) {
                                            kitchenName = if (currentLanguage == AppLanguage.ES_LATAM) "Cocina Principal" else "Home Kitchen"
                                        }
                                        currentStep = SetupStep.GOALS
                                    },
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .height(48.dp)
                                        .testTag("kitchen_setup_next_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(strings.btnNextGoals, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }

                    // STEP 3: Goals Setup (Fullscreen)
                    SetupStep.GOALS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = strings.goalsTitle,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = strings.goalsSubtitle,
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Preset Options
                            presets.forEachIndexed { index, preset ->
                                val isSelected = selectedPresetIndex == index
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable {
                                            selectedPresetIndex = index
                                            customCalories = preset.calories
                                            customProtein = preset.protein
                                            customCarbs = preset.carbs
                                            customFat = preset.fat
                                        }
                                        .testTag("goal_preset_$index"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) Color(0xFFF0FDF4) else Color.White
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) BrandMint else Color(0xFFE2E8F0)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSelected) BrandMint else Color.LightGray.copy(alpha = 0.3f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (isSelected) {
                                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = preset.title,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = BrandNavy
                                                )
                                            }

                                            Text(
                                                text = "${preset.calories} kcal",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                color = MacroCalorie
                                            )
                                        }

                                        Text(
                                            text = preset.description,
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            modifier = Modifier.padding(start = 34.dp, top = 2.dp, bottom = 6.dp)
                                        )

                                        // Macro Breakdown Pills
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 34.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            MacroMiniTag(strings.proteinLabel, "${preset.protein.toInt()}g", MacroProtein)
                                            MacroMiniTag(strings.carbsLabel, "${preset.carbs.toInt()}g", MacroCarbs)
                                            MacroMiniTag(strings.fatLabel, "${preset.fat.toInt()}g", MacroFat)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Fine-tune Calorie Slider Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (currentLanguage == AppLanguage.ES_LATAM) "Ajuste Personalizado de Calorías" else "Fine-Tune Calorie Target",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = BrandNavy
                                        )
                                        Text(
                                            text = "$customCalories kcal / ${if (currentLanguage == AppLanguage.ES_LATAM) "día" else "day"}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = BrandOrange
                                        )
                                    }

                                    Slider(
                                        value = customCalories.toFloat(),
                                        onValueChange = {
                                            customCalories = it.toInt()
                                            // Recalculate macro proportional split
                                            customProtein = (customCalories * 0.30 / 4).coerceAtLeast(60.0)
                                            customCarbs = (customCalories * 0.40 / 4).coerceAtLeast(50.0)
                                            customFat = (customCalories * 0.30 / 9).coerceAtLeast(30.0)
                                        },
                                        valueRange = 1200f..3800f,
                                        steps = 26,
                                        colors = SliderDefaults.colors(
                                            thumbColor = BrandOrange,
                                            activeTrackColor = BrandOrange
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Navigation Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { currentStep = SetupStep.KITCHEN },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(strings.btnBack, color = BrandNavy, fontWeight = FontWeight.SemiBold)
                                }

                                Button(
                                    onClick = { currentStep = SetupStep.CONFIRMATION },
                                    modifier = Modifier
                                        .weight(1.5f)
                                        .height(48.dp)
                                        .testTag("goals_setup_next_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandNavy)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(strings.btnNextReview, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }

                    // STEP 4: All Set / Confirmation (Fullscreen)
                    SetupStep.CONFIRMATION -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(BrandMint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(42.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = strings.allSetTitle,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BrandNavy
                            )

                            Text(
                                text = strings.allSetSubtitle,
                                fontSize = 13.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Summary Card
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("setup_summary_card"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = if (currentLanguage == AppLanguage.ES_LATAM) "Resumen de Configuración" else "Configuration Overview",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = BrandNavy
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    SummaryRow(strings.overviewAccount, username.ifBlank { if (currentLanguage == AppLanguage.ES_LATAM) "Chef Cuenta Google" else "Google Chef Account" }, Icons.Default.Person)
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                                    SummaryRow(strings.overviewKitchen, kitchenName, Icons.Default.Kitchen)
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                                    SummaryRow(strings.overviewStyle, selectedCookingStyle, Icons.Default.Restaurant)
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                                    SummaryRow(strings.overviewCalories, "$customCalories kcal", Icons.Default.LocalFireDepartment)
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                                    SummaryRow(strings.overviewMacros, "${customProtein.toInt()}g ${strings.proteinLabel} • ${customCarbs.toInt()}g ${strings.carbsLabel} • ${customFat.toInt()}g ${strings.fatLabel}", Icons.Default.PieChart)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Highlight features ready
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = BrandCyan.copy(alpha = 0.15f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (currentLanguage == AppLanguage.ES_LATAM) "Lo que está listo para ti:" else "What happens next:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = BrandNavy
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    FeatureCheckItem(if (currentLanguage == AppLanguage.ES_LATAM) "8+ Recetas selectas de alta proteína y balance nutricional desbloqueadas" else "8+ Chef-curated high protein and balanced preset recipes are unlocked")
                                    FeatureCheckItem(if (currentLanguage == AppLanguage.ES_LATAM) "Escáner fotográfico con cálculo de macros offline listo para usar" else "Camera photo recipe scanner powered by Gemini AI is ready to use")
                                    FeatureCheckItem(if (currentLanguage == AppLanguage.ES_LATAM) "Inventario de despensa y lista inteligente de compras activadas" else "Pantry inventory and smart deficit shopping list are activated")
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Complete Setup Button
                            Button(
                                onClick = {
                                    // 1. Register or finalize user account
                                    if (loginViewModel != null) {
                                        loginViewModel.register(username, password)
                                    } else {
                                        viewModel.register(username, password)
                                    }
                                    // 2. Set customized kitchen name and daily targets
                                    viewModel.setupUserEnvironment(
                                        kitchenName = kitchenName,
                                        calorieTarget = customCalories,
                                        protein = customProtein,
                                        carbs = customCarbs,
                                        fat = customFat
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("complete_setup_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandNavy,
                                    contentColor = Color.White
                                )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.btnEnterKitchen,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroMiniTag(label: String, value: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$label: $value",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        }
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = BrandNavy,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(max = 200.dp)
        )
    }
}

@Composable
private fun FeatureCheckItem(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandMint, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, fontSize = 11.sp, color = BrandNavy.copy(alpha = 0.85f), lineHeight = 15.sp)
    }
}
