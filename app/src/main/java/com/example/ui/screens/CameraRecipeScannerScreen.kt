package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.view.MotionEvent
import android.view.Surface
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.RecipeScannerHelper
import com.example.ai.ScannedRecipeDraft
import com.example.data.NutritionEngine
import com.example.data.model.InventoryItemEntity
import com.example.data.model.KitchenEntity
import com.example.data.model.RecipeIngredient
import com.example.ui.MealPrepperViewModel
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.localizedMealType
import com.example.ui.i18n.localizedPantryCategory
import com.example.ui.i18n.localizedUnitLabel
import com.example.ui.theme.BrandBlueActive
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandNavyDark
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandSand
import com.example.ui.theme.MacroCalorie
import com.example.ui.theme.MacroCarbs
import com.example.ui.theme.MacroFat
import com.example.ui.theme.MacroProtein
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ScanTargetMode(val label: String, val labelEs: String, val description: String) {
    RECIPE_CARD("Recipe Card", "Tarjeta de Receta", "Scans title, ingredients, steps & computes macros"),
    INGREDIENTS_LIST("Ingredients List", "Lista de Ingredientes", "Scans checklist or receipt & updates pantry");

    fun localizedLabel(language: AppLanguage): String =
        if (language == AppLanguage.ES_LATAM) labelEs else label
}

@Composable
fun CameraRecipeScannerScreen(
    viewModel: MealPrepperViewModel,
    activeKitchen: KitchenEntity?,
    initialScanMode: ScanTargetMode = ScanTargetMode.RECIPE_CARD,
    allowModeSwitching: Boolean = true,
    onNavigateBack: () -> Unit,
    onOpenPantry: () -> Unit = {},
    onOpenRecipes: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isEs = currentLanguage == AppLanguage.ES_LATAM

    var scanMode by remember(initialScanMode) { mutableStateOf(initialScanMode) }
    var autoAddToRoom by remember { mutableStateOf(true) }

    // Camera permission state
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            Toast.makeText(
                context,
                if (isEs) "Se necesita permiso de cámara para escanear con CameraX" else "Camera permission needed to scan cards with CameraX",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    BackHandler {
        onNavigateBack()
    }

    // CameraX runtime state
    var camera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var isFrontCamera by remember { mutableStateOf(false) }
    var isTorchEnabled by remember { mutableStateOf(false) }

    // Processing & scan results
    var isProcessing by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var lastRecognizedOcrText by remember { mutableStateOf<String?>(null) }
    var autoAddedRecipeId by remember { mutableStateOf<Long?>(null) }
    var autoAddedItemsCount by remember { mutableStateOf<Int?>(null) }

    // Scanned data models
    var scannedRecipeDraft by remember { mutableStateOf<ScannedRecipeDraft?>(null) }
    var scannedInventoryItems by remember { mutableStateOf<List<InventoryItemEntity>>(emptyList()) }

    // Editable fields for recipe card mode
    var editTitle by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf("Dinner") }
    var editServings by remember { mutableStateOf("2") }
    var editPrepMinutes by remember { mutableStateOf("20") }
    var editIngredients by remember { mutableStateOf<List<RecipeIngredient>>(emptyList()) }
    var editInstructions by remember { mutableStateOf<List<String>>(emptyList()) }

    // Rebind CameraX whenever camera permission or front/back selection changes
    LaunchedEffect(hasCameraPermission, isFrontCamera, previewViewRef) {
        val pv = previewViewRef ?: return@LaunchedEffect
        if (!hasCameraPermission) return@LaunchedEffect
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val rotation = pv.display?.rotation ?: Surface.ROTATION_0
                val preview = Preview.Builder()
                    .setTargetRotation(rotation)
                    .build()
                    .also { it.surfaceProvider = pv.surfaceProvider }

                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .setTargetRotation(rotation)
                    .build()
                imageCapture = capture

                val cameraSelector = if (isFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    capture
                )
            } catch (exc: Exception) {
                Log.e("CameraScanner", "Use case binding failed", exc)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    // Helper: process image bitmap via orientation-aware & legibility-checked ML Kit Text Recognition
    fun processBitmapWithMlKit(bitmap: Bitmap, rotationDegrees: Int = 0) {
        isProcessing = true
        autoAddedRecipeId = null
        autoAddedItemsCount = null
        statusMessage = if (isEs) "Analizando texto con ML Kit sin conexión..." else "Reading text with ML Kit on-device..."

        coroutineScope.launch(Dispatchers.Default) {
            try {
                val cleanText = RecipeScannerHelper.recognizeBestOcrText(
                    bitmap = bitmap,
                    initialRotationDegrees = rotationDegrees
                )
                if (cleanText.isNullOrBlank()) {
                    withContext(Dispatchers.Main) {
                        lastRecognizedOcrText = null
                        scannedRecipeDraft = null
                        scannedInventoryItems = emptyList()
                        isProcessing = false
                        statusMessage = if (isEs) {
                            "No se detectó texto legible. Enfoca la tarjeta con buena luz y mantén la cámara estable."
                        } else {
                            "No readable text detected. Hold steady over printed text with good lighting and try again."
                        }
                    }
                    return@launch
                }

                if (scanMode == ScanTargetMode.RECIPE_CARD) {
                    val draft = RecipeScannerHelper.parseOcrTextToRecipeDraft(cleanText)
                    withContext(Dispatchers.Main) {
                        lastRecognizedOcrText = cleanText
                        if (draft.ingredients.isEmpty()) {
                            scannedRecipeDraft = draft
                            editTitle = draft.title
                            editCategory = draft.category
                            editServings = draft.servings.toString()
                            editPrepMinutes = draft.prepMinutes.toString()
                            editIngredients = draft.ingredients
                            editInstructions = draft.instructions
                            statusMessage = if (isEs) {
                                "Texto detectado, pero sin ingredientes claros. Revisa o vuelve a escanear."
                            } else {
                                "Text found, but no clear ingredients matched. Review or rescan closer."
                            }
                            isProcessing = false
                        } else {
                            scannedRecipeDraft = draft
                            editTitle = draft.title
                            editCategory = draft.category
                            editServings = draft.servings.toString()
                            editPrepMinutes = draft.prepMinutes.toString()
                            editIngredients = draft.ingredients
                            editInstructions = draft.instructions

                            if (autoAddToRoom) {
                                viewModel.saveRecipe(
                                    title = draft.title,
                                    description = draft.description,
                                    prepMinutes = draft.prepMinutes,
                                    servings = draft.servings,
                                    category = draft.category,
                                    ingredients = draft.ingredients,
                                    instructions = draft.instructions,
                                    calories = draft.calories,
                                    protein = draft.proteinGrams,
                                    carbs = draft.carbsGrams,
                                    fat = draft.fatGrams,
                                    source = "CameraX ML Kit Scan"
                                ) { insertedId ->
                                    autoAddedRecipeId = insertedId
                                    statusMessage = if (isEs) "✓ ¡Guardada automáticamente en Room!" else "✓ Automatically saved to Room Database!"
                                    isProcessing = false
                                }
                            } else {
                                statusMessage = if (isEs) "Receta reconocida. Revisa y toca Guardar." else "Recipe card recognized. Review & tap Save to Room."
                                isProcessing = false
                            }
                        }
                    }
                } else {
                    val items = RecipeScannerHelper.parseOcrTextToInventoryItems(
                        ocrText = cleanText,
                        kitchenId = activeKitchen?.id ?: 0
                    )
                    withContext(Dispatchers.Main) {
                        lastRecognizedOcrText = cleanText
                        scannedInventoryItems = items
                        if (autoAddToRoom && items.isNotEmpty()) {
                            viewModel.addInventoryItems(items) { count ->
                                autoAddedItemsCount = count
                                statusMessage = if (isEs) {
                                    "✓ ¡Se agregaron $count ingredientes a la Despensa!"
                                } else {
                                    "✓ Added $count ingredients to Kitchen Pantry in Room!"
                                }
                                isProcessing = false
                            }
                        } else {
                            statusMessage = if (items.isNotEmpty()) {
                                if (isEs) {
                                    "Se encontraron ${items.size} ingredientes. Revisa y guarda en Despensa."
                                } else {
                                    "Found ${items.size} ingredients. Review & tap Save to Pantry."
                                }
                            } else {
                                if (isEs) {
                                    "No se identificaron ingredientes claros. Acerca la lista con buena luz."
                                } else {
                                    "Could not identify clear ingredients. Hold closer with good lighting."
                                }
                            }
                            isProcessing = false
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("CameraScanner", "Text recognition failed", e)
                withContext(Dispatchers.Main) {
                    isProcessing = false
                    statusMessage = if (isEs) "Error en OCR ML Kit: ${e.message}" else "ML Kit OCR failed: ${e.message}"
                }
            }
        }
    }

    // Trigger CameraX shutter capture
    fun capturePhotoAndScan() {
        val capture = imageCapture ?: run {
            Toast.makeText(
                context,
                if (isEs) "Iniciando cámara, espera un momento..." else "Camera is initializing, please wait...",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        isProcessing = true
        statusMessage = if (isEs) "Capturando foto de alta resolución..." else "Capturing high-resolution photo..."

        val executor = ContextCompat.getMainExecutor(context)
        capture.takePicture(
            executor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    val rotationDegrees = imageProxy.imageInfo.rotationDegrees
                    val bitmap = imageProxy.toBitmap()
                    imageProxy.close()
                    processBitmapWithMlKit(bitmap, rotationDegrees)
                }

                override fun onError(exception: ImageCaptureException) {
                    isProcessing = false
                    statusMessage = if (isEs) "Error al capturar foto: ${exception.message}" else "Photo capture failed: ${exception.message}"
                    Log.e("CameraScanner", "Capture error", exception)
                }
            }
        )
    }

    // Gallery Picker as flexible backup with EXIF orientation support
    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            isProcessing = true
            statusMessage = if (isEs) "Cargando imagen..." else "Loading selected photo..."
            coroutineScope.launch(Dispatchers.IO) {
                val uprightBitmap = RecipeScannerHelper.loadUprightBitmap(context, uri, 2048)
                withContext(Dispatchers.Main) {
                    if (uprightBitmap != null) {
                        processBitmapWithMlKit(uprightBitmap, rotationDegrees = 0)
                    } else {
                        isProcessing = false
                        statusMessage = if (isEs) "No se pudo cargar la foto seleccionada." else "Could not load selected photo."
                    }
                }
            }
        }
    }

    // Demo samples for quick evaluation without physical paper cards
    fun loadSampleCardOrList() {
        val sampleText = if (scanMode == ScanTargetMode.RECIPE_CARD) {
            """
            Mediterranean Garlic Lemon Salmon
            Category: Dinner
            Prep time: 25 minutes
            Servings: 2
            
            Ingredients:
            - 400g Salmon fillets
            - 2 tbsp Olive oil
            - 3 cloves Garlic minced
            - 1 Lemon juiced
            - 150g Baby spinach
            - 1 pinch Sea salt & black pepper
            
            Instructions:
            1. Season salmon fillets with garlic, lemon juice, salt and black pepper.
            2. Heat olive oil in skillet over medium heat.
            3. Sear salmon 4-5 minutes per side until golden brown.
            4. Sauté baby spinach with remaining pan juices and serve hot.
            """.trimIndent()
        } else {
            """
            Weekly Kitchen Pantry Checklist
            - 2 lbs Chicken breasts
            - 1 bag Organic baby spinach
            - 4 Avocados
            - 500g Greek yogurt
            - 1 box Brown rice
            - 2 cans Black beans
            - 1 bottle Extra virgin olive oil
            - 1 box Whole wheat pasta
            """.trimIndent()
        }

        isProcessing = true
        statusMessage = if (isEs) "Simulando escaneo CameraX ML Kit..." else "Simulating CameraX ML Kit scan..."

        coroutineScope.launch(Dispatchers.Default) {
            if (scanMode == ScanTargetMode.RECIPE_CARD) {
                val draft = RecipeScannerHelper.parseOcrTextToRecipeDraft(sampleText)
                withContext(Dispatchers.Main) {
                    scannedRecipeDraft = draft
                    editTitle = draft.title
                    editCategory = draft.category
                    editServings = draft.servings.toString()
                    editPrepMinutes = draft.prepMinutes.toString()
                    editIngredients = draft.ingredients
                    editInstructions = draft.instructions

                    if (autoAddToRoom) {
                        viewModel.saveRecipe(
                            title = draft.title,
                            description = draft.description,
                            prepMinutes = draft.prepMinutes,
                            servings = draft.servings,
                            category = draft.category,
                            ingredients = draft.ingredients,
                            instructions = draft.instructions,
                            calories = draft.calories,
                            protein = draft.proteinGrams,
                            carbs = draft.carbsGrams,
                            fat = draft.fatGrams,
                            source = "CameraX ML Kit Demo"
                        ) { insertedId ->
                            autoAddedRecipeId = insertedId
                            statusMessage = if (isEs) "✓ ¡Agregada automáticamente en Room!" else "✓ Automatically added to Room Database!"
                            isProcessing = false
                        }
                    } else {
                        statusMessage = if (isEs) "Tarjeta analizada. Lista para guardar." else "Sample card parsed. Ready to save."
                        isProcessing = false
                    }
                }
            } else {
                val items = RecipeScannerHelper.parseOcrTextToInventoryItems(
                    ocrText = sampleText,
                    kitchenId = activeKitchen?.id ?: 0
                )
                withContext(Dispatchers.Main) {
                    scannedInventoryItems = items
                    if (autoAddToRoom && items.isNotEmpty()) {
                        viewModel.addInventoryItems(items) { count ->
                            autoAddedItemsCount = count
                            statusMessage = if (isEs) {
                                "✓ ¡Se agregaron $count ingredientes a la Despensa!"
                            } else {
                                "✓ Automatically added $count ingredients to Pantry in Room!"
                            }
                            isProcessing = false
                        }
                    } else {
                        statusMessage = if (isEs) {
                            "Analizados ${items.size} elementos. Listos para Despensa."
                        } else {
                            "Parsed ${items.size} items. Ready to save to Pantry."
                        }
                        isProcessing = false
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandSand)
    ) {
        // Top App Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            colors = CardDefaults.cardColors(containerColor = BrandNavy)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("camerax_scanner_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isEs) "Atrás" else "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEs) "Escáner CameraX" else "CameraX Scanner",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isEs) "Reconocimiento ML Kit y Room" else "ML Kit Text Recognition & Room Persistence",
                            fontSize = 12.sp,
                            color = BrandCyan
                        )
                    }

                    // Auto-Add Switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isEs) "Auto-Agregar" else "Auto-Add",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (autoAddToRoom) BrandMint else Color.White.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = autoAddToRoom,
                            onCheckedChange = { autoAddToRoom = it },
                            modifier = Modifier.testTag("auto_add_to_room_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = BrandMint,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.Gray
                            )
                        )
                    }
                }

                if (allowModeSwitching) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Mode Selector Segmented Chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ScanTargetMode.entries.forEach { mode ->
                            val isSelected = scanMode == mode
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    scanMode = mode
                                    statusMessage = null
                                },
                                label = {
                                    Text(
                                        text = mode.localizedLabel(currentLanguage),
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (mode == ScanTargetMode.RECIPE_CARD) Icons.Default.Restaurant else Icons.Default.Kitchen,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandCyan,
                                    selectedLabelColor = BrandNavy,
                                    selectedLeadingIconColor = BrandNavy,
                                    containerColor = Color.White.copy(alpha = 0.15f),
                                    labelColor = Color.White,
                                    iconColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("scan_mode_chip_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Main Body: Viewfinder + Results
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // CameraX Viewfinder Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .testTag("camerax_viewfinder_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (hasCameraPermission) {
                            // CameraX Surface Provider View with tap-to-focus
                            AndroidView(
                                factory = { ctx ->
                                    PreviewView(ctx).apply {
                                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                        scaleType = PreviewView.ScaleType.FILL_CENTER
                                        setOnTouchListener { view, event ->
                                            if (event.action == MotionEvent.ACTION_UP) {
                                                val point = meteringPointFactory.createPoint(event.x, event.y)
                                                val action = FocusMeteringAction.Builder(point).build()
                                                camera?.cameraControl?.startFocusAndMetering(action)
                                                view.performClick()
                                            }
                                            true
                                        }
                                    }.also { pv ->
                                        previewViewRef = pv
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            // Visual Card Boundary Guides Overlay
                            val infiniteTransition = rememberInfiniteTransition(label = "scan_pulse")
                            val scannerOffsetY by infiniteTransition.animateFloat(
                                initialValue = 0.15f,
                                targetValue = 0.85f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(2200, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "scanner_line"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp)
                                    .border(2.dp, BrandCyan.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                            ) {
                                // Pulsing scanning beam
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .align(Alignment.TopCenter)
                                        .padding(top = (scannerOffsetY * 250).dp)
                                        .background(BrandMint)
                                )

                                Text(
                                    text = if (scanMode == ScanTargetMode.RECIPE_CARD) {
                                        if (isEs) "Toca para enfocar • Alinea la receta" else "Tap to focus • Align recipe card"
                                    } else {
                                        if (isEs) "Toca para enfocar • Alinea los ingredientes" else "Tap to focus • Align ingredients list"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            // Camera Controls (Flash & Camera switch) with 48dp accessible touch targets
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        isTorchEnabled = !isTorchEnabled
                                        camera?.cameraControl?.enableTorch(isTorchEnabled)
                                    },
                                    modifier = Modifier.testTag("camerax_torch_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.6f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isTorchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                            contentDescription = if (isEs) "Linterna" else "Flashlight",
                                            tint = if (isTorchEnabled) BrandMint else Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { isFrontCamera = !isFrontCamera },
                                    modifier = Modifier.testTag("camerax_flip_camera_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.6f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Cameraswitch,
                                            contentDescription = if (isEs) "Cambiar Cámara" else "Switch Camera",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            // Permission needed view
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    tint = BrandCyan,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isEs) "Permiso de Cámara Requerido" else "Camera Permission Required",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isEs) {
                                        "Permite acceso a la cámara para escanear tarjetas de recetas e ingredientes."
                                    } else {
                                        "Grant camera access to scan recipe cards & ingredients directly."
                                    },
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandMint),
                                    modifier = Modifier.testTag("grant_camera_permission_button")
                                ) {
                                    Text(
                                        if (isEs) "Conceder Permiso" else "Grant Permission",
                                        color = BrandNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Capture & Action Controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Pick from Gallery
                    OutlinedButton(
                        onClick = { galleryPicker.launch("image/*") },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("camerax_gallery_picker_button")
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEs) "Galería" else "Gallery", color = BrandNavy, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    // Main Camera Shutter Button
                    Button(
                        onClick = { capturePhotoAndScan() },
                        enabled = hasCameraPermission && !isProcessing,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandNavy,
                            disabledContainerColor = BrandNavy.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("camerax_capture_button")
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(color = BrandCyan, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                        } else {
                            Icon(Icons.Default.PhotoCamera, contentDescription = if (isEs) "Escanear" else "Scan", tint = BrandCyan, modifier = Modifier.size(32.dp))
                        }
                    }

                    // Load Sample Card / List Demo Button (critical for testing in emulator)
                    OutlinedButton(
                        onClick = { loadSampleCardOrList() },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("camerax_sample_demo_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BrandMint, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEs) "Tarjeta Demo" else "Sample Card", color = BrandNavy, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Status & Feedback Banner
            statusMessage?.let { msg ->
                item {
                    val isSuccess = msg.contains("✓")
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSuccess) BrandMint.copy(alpha = 0.15f) else Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSuccess) BrandMint else BrandNavy.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("camerax_scan_status_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(
                                imageVector = if (isSuccess) Icons.Default.Check else Icons.Default.Refresh,
                                contentDescription = null,
                                tint = if (isSuccess) BrandMint else BrandNavy,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = msg,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandNavy,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Compact Recognized OCR Text preview when legible text was extracted
            lastRecognizedOcrText?.takeIf { it.isNotBlank() }?.let { ocrPreview ->
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("camerax_detected_text_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isEs) "Texto Detectado (OCR)" else "Detected Text (OCR)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = ocrPreview.lines().take(6).joinToString("\n"),
                                fontSize = 11.sp,
                                color = Color.DarkGray,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Results Section: Recipe Card Mode
            if (scanMode == ScanTargetMode.RECIPE_CARD && scannedRecipeDraft != null) {
                item {
                    val hasRecipeInput = editTitle.isNotBlank() || editIngredients.isNotEmpty()
                    // Requirement 2: All the adding and saving buttons have to change to a lighter shade of blue when the input fields have information
                    val saveButtonColor = if (hasRecipeInput) BrandBlueActive else BrandNavy
                    val liveServings = (editServings.toIntOrNull() ?: 2).coerceAtLeast(1)
                    val liveNutrition = remember(editIngredients, liveServings) {
                        NutritionEngine.estimateNutritionForIngredients(editIngredients, liveServings)
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(BrandCyan.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = BrandNavy, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (isEs) "Detalles de Receta Escaneada" else "Scanned Recipe Details",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandNavy
                                    )
                                    Text(
                                        if (isEs) "Editable antes de guardar en Room" else "Editable before saving to Room database",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                                if (autoAddedRecipeId != null) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(BrandMint.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("Room DB #$autoAddedRecipeId", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Recipe Title Input
                            OutlinedTextField(
                                value = editTitle,
                                onValueChange = { editTitle = it },
                                label = { Text(if (isEs) "Título de la Receta" else "Recipe Title") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("scanned_recipe_title_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandBlueActive,
                                    unfocusedBorderColor = BrandNavy.copy(alpha = 0.3f)
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = localizedMealType(editCategory, currentLanguage),
                                    onValueChange = { editCategory = it },
                                    label = { Text(if (isEs) "Categoría" else "Category") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = editServings,
                                    onValueChange = { editServings = it },
                                    label = { Text(if (isEs) "Porciones" else "Servings") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = editPrepMinutes,
                                    onValueChange = { editPrepMinutes = it },
                                    label = { Text("Prep (min)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Live Nutrition Macros Preview
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrandSand.copy(alpha = 0.6f))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(if (isEs) "Calorías" else "Calories", fontSize = 10.sp, color = Color.Gray)
                                    Text("${liveNutrition.calories} kcal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MacroCalorie)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(if (isEs) "Proteína" else "Protein", fontSize = 10.sp, color = Color.Gray)
                                    Text("${liveNutrition.proteinGrams.toInt()}g", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MacroProtein)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Carbs", fontSize = 10.sp, color = Color.Gray)
                                    Text("${liveNutrition.carbsGrams.toInt()}g", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MacroCarbs)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(if (isEs) "Grasas" else "Fat", fontSize = 10.sp, color = Color.Gray)
                                    Text("${liveNutrition.fatGrams.toInt()}g", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MacroFat)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Ingredients List preview
                            Text(
                                text = if (isEs) "Ingredientes (${editIngredients.size}):" else "Ingredients (${editIngredients.size}):",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            editIngredients.forEachIndexed { _, ing ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(BrandMint)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${ing.name}: ${ing.amount.toInt()} ${localizedUnitLabel(ing.unit, currentLanguage)}",
                                        fontSize = 12.sp,
                                        color = BrandNavyDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Adding and Saving Action Buttons (Requirement 2 compliant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val servingsVal = editServings.toIntOrNull() ?: 2
                                        val prepVal = editPrepMinutes.toIntOrNull() ?: 20
                                        val draft = scannedRecipeDraft ?: return@Button

                                        viewModel.saveRecipe(
                                            title = editTitle.ifBlank { draft.title },
                                            description = draft.description,
                                            prepMinutes = prepVal,
                                            servings = servingsVal,
                                            category = editCategory,
                                            ingredients = editIngredients,
                                            instructions = editInstructions,
                                            calories = liveNutrition.calories,
                                            protein = liveNutrition.proteinGrams,
                                            carbs = liveNutrition.carbsGrams,
                                            fat = liveNutrition.fatGrams,
                                            source = "CameraX ML Kit"
                                        ) { newId ->
                                            autoAddedRecipeId = newId
                                            statusMessage = if (isEs) "✓ ¡Receta guardada en Room!" else "✓ Recipe saved to Room Database!"
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = saveButtonColor),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_scanned_recipe_to_room_button")
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isEs) "Guardar Receta" else "Save to Room DB", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }

                                OutlinedButton(
                                    onClick = onOpenRecipes,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(if (isEs) "Ver Recetas" else "View Recipes", color = BrandNavy, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            // Results Section: Ingredients List Mode
            if (scanMode == ScanTargetMode.INGREDIENTS_LIST && scannedInventoryItems.isNotEmpty()) {
                val hasItems = scannedInventoryItems.isNotEmpty()
                // Requirement 2: All the adding and saving buttons have to change to a lighter shade of blue when the input fields have information
                val saveIngredientsButtonColor = if (hasItems) BrandBlueActive else BrandNavy

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(BrandMint.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Kitchen, contentDescription = null, tint = Color(0xFF047857), modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (isEs) "Ingredientes de Despensa Encontrados" else "Pantry Ingredients Found",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandNavy
                                    )
                                    Text(
                                        if (isEs) "${scannedInventoryItems.size} elementos detectados" else "${scannedInventoryItems.size} items parsed from checklist",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                                if (autoAddedItemsCount != null) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(BrandMint.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            if (isEs) "Despensa +$autoAddedItemsCount" else "Pantry +$autoAddedItemsCount",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF065F46)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // List of scanned items
                            scannedInventoryItems.forEachIndexed { index, item ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BrandSand.copy(alpha = 0.4f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BrandNavy.copy(alpha = 0.08f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            localizedPantryCategory(item.category, currentLanguage),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandNavy
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(item.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = BrandNavy, modifier = Modifier.weight(1f))
                                    Text("${item.quantity.toInt()} ${localizedUnitLabel(item.unit, currentLanguage)}", fontSize = 12.sp, color = Color.Gray)
                                    IconButton(
                                        onClick = {
                                            scannedInventoryItems = scannedInventoryItems.filterIndexed { i, _ -> i != index }
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = if (isEs) "Eliminar" else "Remove",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Adding and Saving Action Buttons (Requirement 2 compliant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (scannedInventoryItems.isNotEmpty()) {
                                            viewModel.addInventoryItems(scannedInventoryItems) { count ->
                                                autoAddedItemsCount = count
                                                statusMessage = if (isEs) {
                                                    "✓ ¡Se agregaron $count ingredientes a la Despensa!"
                                                } else {
                                                    "✓ Added $count ingredients to Pantry in Room Database!"
                                                }
                                            }
                                        }
                                    },
                                    enabled = scannedInventoryItems.isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = saveIngredientsButtonColor,
                                        disabledContainerColor = BrandNavy.copy(alpha = 0.4f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("save_scanned_ingredients_to_room_button")
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (isEs) "Agregar a Despensa" else "Add All to Pantry",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }

                                OutlinedButton(
                                    onClick = onOpenPantry,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(if (isEs) "Ver Despensa" else "View Pantry", color = BrandNavy, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
