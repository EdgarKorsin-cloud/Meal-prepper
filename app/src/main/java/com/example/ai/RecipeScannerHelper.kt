package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import com.example.data.NutritionEngine
import com.example.data.model.InventoryItemEntity
import com.example.data.model.RecipeIngredient
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.regex.Pattern
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ScannedRecipeDraft(
    val title: String,
    val description: String,
    val prepMinutes: Int,
    val servings: Int,
    val category: String,
    val ingredients: List<RecipeIngredient>,
    val instructions: List<String>,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val rawOcrText: String = ""
)

data class OcrLegibilityReport(
    val score: Double,
    val legibleWordCount: Int,
    val gibberishTokenCount: Int,
    val isLegible: Boolean
)

object RecipeScannerHelper {
    private const val TAG = "RecipeScanner"

    private val model by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    private val textRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val shortValidWords = setOf(
        "de", "en", "el", "la", "los", "las", "un", "una", "con", "sin", "al", "del", "por", "para", "o", "y",
        "of", "in", "on", "to", "or", "and", "the", "for", "with", "no", "kg", "gr", "mg", "ml", "oz", "lb",
        "lbs", "tsp", "tbsp", "cda", "cdas", "cdta", "cdtas", "pcs", "pc", "pza", "pzas", "pan", "sal", "ajo",
        "tea", "soy", "egg", "ham", "oat", "rye", "fig", "yam", "pea", "cod", "bbq"
    )

    private val culinaryKeywords = setOf(
        "ingrediente", "ingredientes", "ingredient", "ingredients", "receta", "recipe",
        "preparacion", "preparación", "instrucciones", "instructions", "directions", "pasos",
        "porciones", "servings", "tiempo", "prep", "taza", "tazas", "cup", "cups",
        "cucharada", "cucharadita", "gramos", "grams", "kilos", "libras", "unidades",
        "pollo", "chicken", "carne", "beef", "cerdo", "pork", "salmon", "salmón", "atun", "atún",
        "huevo", "huevos", "egg", "eggs", "leche", "milk", "queso", "cheese", "arroz", "rice",
        "pasta", "avena", "oats", "harina", "flour", "aceite", "oil", "sal", "salt", "pimienta",
        "pepper", "ajo", "garlic", "cebolla", "onion", "tomate", "tomato", "espinaca", "spinach",
        "aguacate", "avocado", "frijoles", "beans", "limon", "limón", "lemon", "azucar", "azúcar",
        "sugar", "mantequilla", "butter", "yogur", "yogurt", "pan", "bread", "tortilla", "salsa",
        "mezclar", "cocinar", "hervir", "cortar", "picar", "hornear", "mix", "cook", "bake", "chop",
        "desayuno", "almuerzo", "comida", "cena", "merienda", "breakfast", "lunch", "dinner", "snack"
    )

    private val receiptNoiseTerms = setOf(
        "subtotal", "total", "iva", "tax", "propina", "tip", "cambio", "change",
        "efectivo", "cash", "visa", "mastercard", "amex", "debit", "credit",
        "gracias", "thank you", "recibo", "receipt", "ticket", "factura", "rfc",
        "sucursal", "cajero", "cashier", "terminal", "aprobado", "approved"
    )

    /**
     * Rotates a bitmap upright when needed without mutating when degrees == 0.
     */
    fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap {
        val normalized = ((degrees % 360f) + 360f) % 360f
        if (normalized == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(normalized) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    /**
     * Loads a photo from URI at safe resolution while honoring EXIF orientation tags
     * so Samsung/Pixel gallery & camera URIs are never fed sideways into OCR.
     */
    fun loadUprightBitmap(context: Context, imageUri: Uri, maxDimension: Int = 2048): Bitmap? {
        return try {
            val exifOrientation = context.contentResolver.openInputStream(imageUri)?.use { exifStream ->
                try {
                    ExifInterface(exifStream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } catch (_: Exception) {
                    ExifInterface.ORIENTATION_NORMAL
                }
            } ?: ExifInterface.ORIENTATION_NORMAL

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(imageUri)?.use { boundsStream ->
                BitmapFactory.decodeStream(boundsStream, null, bounds)
            }

            var inSampleSize = 1
            if (bounds.outWidth > maxDimension || bounds.outHeight > maxDimension) {
                val halfW = bounds.outWidth / 2
                val halfH = bounds.outHeight / 2
                while ((halfW / inSampleSize) >= maxDimension && (halfH / inSampleSize) >= maxDimension) {
                    inSampleSize *= 2
                }
            }

            val decodeOpts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(imageUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val matrix = Matrix()
            when (exifOrientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    matrix.postRotate(90f)
                    matrix.preScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    matrix.postRotate(270f)
                    matrix.preScale(-1f, 1f)
                }
            }

            val oriented = if (!matrix.isIdentity) {
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            } else {
                decoded
            }
            scaleDownBitmap(oriented, maxDimension)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load upright bitmap from uri", e)
            null
        }
    }

    /**
     * Scores OCR output to distinguish real recipe/ingredient text from sideways/blurry gibberish.
     */
    fun evaluateOcrLegibility(text: String): OcrLegibilityReport {
        if (text.isBlank()) {
            return OcrLegibilityReport(score = 0.0, legibleWordCount = 0, gibberishTokenCount = 0, isLegible = false)
        }

        val rawTokens = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (rawTokens.isEmpty()) {
            return OcrLegibilityReport(score = 0.0, legibleWordCount = 0, gibberishTokenCount = 0, isLegible = false)
        }

        var legibleWords = 0
        var longRealWords = 0
        var gibberishTokens = 0
        var culinaryHits = 0

        for (raw in rawTokens) {
            val cleaned = raw.trim { ch ->
                ch in ".,;:!?()[]{}\"'•-*✓☐□>#"
            }
            if (cleaned.isBlank()) {
                gibberishTokens++
                continue
            }

            // Skip numeric quantities / weights like "200", "250g", "1/2", "15ml", "2.5"
            if (cleaned.matches(Regex("^\\d+(?:[.,/]\\d+)?(?:g|gr|kg|ml|l|oz|lb|lbs)?$", RegexOption.IGNORE_CASE))) {
                continue
            }

            // Strange non-culinary symbols embedded in token -> likely OCR noise
            if (cleaned.any { it in "|~^_=\\/<>@#$%&*" }) {
                gibberishTokens++
                continue
            }

            val lettersOnly = cleaned.filter { it.isLetter() }
            if (lettersOnly.isEmpty()) {
                gibberishTokens++
                continue
            }

            val lowerLetters = lettersOnly.lowercase()
            if (lowerLetters in culinaryKeywords) {
                culinaryHits++
            }

            val hasVowel = lowerLetters.any { it in "aeiouyáéíóúü" }
            val mostlyLetters = lettersOnly.length.toDouble() / cleaned.length.toDouble() >= 0.65

            if (!mostlyLetters) {
                gibberishTokens++
                continue
            }

            when {
                lowerLetters in shortValidWords -> legibleWords++
                lettersOnly.length >= 3 && hasVowel -> {
                    legibleWords++
                    longRealWords++
                }
                lettersOnly.length == 2 && hasVowel -> legibleWords++
                else -> gibberishTokens++
            }
        }

        val totalAlphaChars = text.count { it.isLetter() }
        val totalNonSpace = text.count { !it.isWhitespace() }.coerceAtLeast(1)
        val alphaRatio = totalAlphaChars.toDouble() / totalNonSpace.toDouble()

        val score = (legibleWords * 3.0) + (longRealWords * 1.5) + (culinaryHits * 5.0) - (gibberishTokens * 2.5)
        val totalAnalyzedTokens = legibleWords + gibberishTokens
        val wordRatio = if (totalAnalyzedTokens > 0) legibleWords.toDouble() / totalAnalyzedTokens.toDouble() else 0.0

        val isLegible = longRealWords >= 1 &&
            legibleWords >= 1 &&
            alphaRatio >= 0.32 &&
            (totalAnalyzedTokens < 4 || wordRatio >= 0.48) &&
            legibleWords >= gibberishTokens &&
            score > 0.0

        return OcrLegibilityReport(
            score = score,
            legibleWordCount = legibleWords,
            gibberishTokenCount = gibberishTokens,
            isLegible = isLegible
        )
    }

    /**
     * Filters OCR text line by line, keeping real culinary/recipe lines and dropping gibberish noise.
     */
    fun filterReadableOcrLines(ocrText: String): List<String> {
        return ocrText.lines()
            .map { line ->
                line.trim()
                    .replace(Regex("[|\\u00A6]+"), "")
                    .trim()
            }
            .filter { line -> isReadableOcrLine(line) }
    }

    private fun isReadableOcrLine(line: String): Boolean {
        if (line.length < 2) return false
        val stripped = line.removePrefix("-").removePrefix("•").removePrefix("*").removePrefix("✓").trim()
        if (stripped.length < 2) return false

        val lower = stripped.lowercase()
        if (receiptNoiseTerms.any { lower == it || lower.startsWith("$it ") || lower.startsWith("$it:") }) {
            return false
        }

        // Price-only lines like "$12.99" or "12.99"
        if (stripped.matches(Regex("^[$€£]?\\s*\\d+(?:[.,]\\d{1,2})?\\s*$"))) return false

        val letters = stripped.count { it.isLetter() }
        val nonSpace = stripped.count { !it.isWhitespace() }.coerceAtLeast(1)
        if (letters < 2) return false
        if (letters.toDouble() / nonSpace.toDouble() < 0.32) return false

        val tokens = stripped.split(Regex("\\s+")).filter { it.isNotBlank() }
        // Drop classic sideways-OCR fragment rows like "l I o e a r" (many 1-char tokens, no real word)
        val hasAnyRealWord = tokens.any { tok ->
            val l = tok.filter { it.isLetter() }.lowercase()
            l.length >= 3 && (l.any { ch -> ch in "aeiouyáéíóúü" } || l in shortValidWords)
        }
        if (!hasAnyRealWord) return false

        val lineReport = evaluateOcrLegibility(stripped)
        if (tokens.size >= 4 && lineReport.gibberishTokenCount > lineReport.legibleWordCount) {
            return false
        }
        return true
    }

    /**
     * Runs on-device ML Kit Text Recognition starting from the camera/EXIF-corrected orientation,
     * automatically probing 90/270/180° rotations if the initial pass looks sideways or unclear,
     * and returns cleaned OCR text (or null if the image contains only unreadable noise).
     */
    suspend fun recognizeBestOcrText(
        bitmap: Bitmap,
        initialRotationDegrees: Int = 0
    ): String? = withContext(Dispatchers.Default) {
        val uprightBitmap = scaleDownBitmap(
            rotateBitmap(bitmap, initialRotationDegrees.toFloat()),
            1600
        )

        var bestText: String? = null
        var bestReport = OcrLegibilityReport(score = -1.0, legibleWordCount = 0, gibberishTokenCount = 0, isLegible = false)

        // Probe upright first; only test alternative orientations if initial pass is ambiguous/garbled
        val rotationsToTry = listOf(0, 90, 270, 180)
        for ((idx, rot) in rotationsToTry.withIndex()) {
            try {
                val inputImage = InputImage.fromBitmap(uprightBitmap, rot)
                val visionText = textRecognizer.process(inputImage).await()
                val raw = visionText.text
                if (raw.isNotBlank()) {
                    val report = evaluateOcrLegibility(raw)
                    if (report.score > bestReport.score) {
                        bestReport = report
                        bestText = raw
                    }
                    // Fast path: crisp upright text needs no extra rotation passes
                    if (idx == 0 && report.isLegible && report.legibleWordCount >= 4 && report.gibberishTokenCount <= 1) {
                        break
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "ML Kit pass failed at rotation=$rot: ${e.message}")
            }
        }

        if (bestText != null && bestReport.isLegible) {
            val cleanedLines = filterReadableOcrLines(bestText)
            if (cleanedLines.isNotEmpty()) {
                return@withContext cleanedLines.joinToString("\n")
            }
        }
        null
    }

    suspend fun analyzeRecipePhoto(
        context: Context,
        imageUri: Uri? = null,
        bitmap: Bitmap? = null,
        rotationDegrees: Int = 0
    ): Result<ScannedRecipeDraft> = withContext(Dispatchers.IO) {
        val targetBitmap: Bitmap? = when {
            bitmap != null -> rotateBitmap(bitmap, rotationDegrees.toFloat())
            imageUri != null -> loadUprightBitmap(context, imageUri, 2048)
            else -> null
        }

        if (targetBitmap == null) {
            return@withContext Result.failure(IllegalArgumentException("Could not load image."))
        }

        // 1. Try Gemini Vision analysis first if configured
        try {
            FirebaseInitHelper.ensureInitialized(context)
            val prompt = """
                You are a nutrition and culinary expert. Analyze this photo of a recipe card, cookbook page, food dish, or handwritten recipe.
                Extract or estimate the recipe details in clean JSON format matching this schema:
                {
                  "title": "Recipe Title",
                  "description": "Brief 1-2 sentence description",
                  "prepMinutes": 20,
                  "servings": 2,
                  "category": "Dinner",
                  "ingredients": [
                    {"name": "Ingredient Name", "amount": 200, "unit": "g"}
                  ],
                  "instructions": [
                    "Step 1...",
                    "Step 2..."
                  ],
                  "calories": 450,
                  "proteinGrams": 40.0,
                  "carbsGrams": 30.0,
                  "fatGrams": 12.0
                }
                Respond with ONLY the JSON object. Do not include markdown code fences or other text.
            """.trimIndent()

            val scaledBitmap = scaleDownBitmap(targetBitmap, 1200)

            val response = withTimeout(15_000L) {
                model.generateContent(
                    content {
                        image(scaledBitmap)
                        text(prompt)
                    }
                )
            }

            val text = response.text
            if (!text.isNullOrBlank()) {
                val cleanJson = text.trim()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                val json = JSONObject(cleanJson)
                val title = json.optString("title", "Scanned Recipe")
                val description = json.optString("description", "Scanned from photo")
                val prepMinutes = json.optInt("prepMinutes", 20)
                val servings = json.optInt("servings", 2).coerceAtLeast(1)
                val category = json.optString("category", "Dinner")

                val ingList = mutableListOf<RecipeIngredient>()
                val ingArray = json.optJSONArray("ingredients")
                if (ingArray != null) {
                    for (i in 0 until ingArray.length()) {
                        val item = ingArray.getJSONObject(i)
                        ingList.add(
                            RecipeIngredient(
                                name = item.optString("name", "Ingredient"),
                                amount = item.optDouble("amount", 100.0),
                                unit = item.optString("unit", "g")
                            )
                        )
                    }
                }

                val stepsList = mutableListOf<String>()
                val stepsArray = json.optJSONArray("instructions")
                if (stepsArray != null) {
                    for (i in 0 until stepsArray.length()) {
                        stepsList.add(stepsArray.getString(i))
                    }
                }

                var calories = json.optInt("calories", 0)
                var protein = json.optDouble("proteinGrams", 0.0)
                var carbs = json.optDouble("carbsGrams", 0.0)
                var fat = json.optDouble("fatGrams", 0.0)

                if (calories == 0 && ingList.isNotEmpty()) {
                    val computed = NutritionEngine.estimateNutritionForIngredients(ingList, servings)
                    calories = computed.calories
                    protein = computed.proteinGrams
                    carbs = computed.carbsGrams
                    fat = computed.fatGrams
                }

                return@withContext Result.success(
                    ScannedRecipeDraft(
                        title = title,
                        description = description,
                        prepMinutes = prepMinutes,
                        servings = servings,
                        category = category,
                        ingredients = ingList,
                        instructions = stepsList,
                        calories = calories,
                        proteinGrams = protein,
                        carbsGrams = carbs,
                        fatGrams = fat
                    )
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Gemini Vision scan not available (${e.message}), executing on-device ML Kit OCR...")
        }

        // 2. Real On-Device ML Kit OCR Recognition with rotation normalization & gibberish filter
        try {
            val cleanOcrText = recognizeBestOcrText(targetBitmap, initialRotationDegrees = 0)
            if (!cleanOcrText.isNullOrBlank()) {
                val draft = parseOcrTextToRecipeDraft(cleanOcrText)
                return@withContext Result.success(draft)
            }
        } catch (e: Exception) {
            Log.e(TAG, "ML Kit OCR processing error", e)
        }

        // 3. No legible text found — reject cleanly instead of inventing gibberish
        Result.failure(IllegalStateException("NO_LEGIBLE_TEXT"))
    }

    /**
     * Parses real scanned OCR text into title, ingredient list with units and amounts,
     * prep steps, and calculates real macros using NutritionEngine.
     */
    fun parseOcrTextToRecipeDraft(ocrText: String): ScannedRecipeDraft {
        val lines = filterReadableOcrLines(ocrText)

        if (lines.isEmpty()) {
            return ScannedRecipeDraft(
                title = "Receta Escaneada",
                description = "Sin texto legible detectado.",
                prepMinutes = 20,
                servings = 2,
                category = "Dinner",
                ingredients = emptyList(),
                instructions = emptyList(),
                calories = 0,
                proteinGrams = 0.0,
                carbsGrams = 0.0,
                fatGrams = 0.0,
                rawOcrText = ocrText
            )
        }

        var detectedTitle = ""
        val detectedIngredients = mutableListOf<RecipeIngredient>()
        val detectedInstructions = mutableListOf<String>()

        var inIngredientsSection = false
        var inInstructionsSection = false

        // Common units regex (uses explicit boundary after units so "libras"/"latas" aren't misread as "L")
        val unitPattern = Pattern.compile(
            "^(?:(\\d+(?:[.,/]\\d+)?)\\s*)?(tazas?|cups?|tbsp|cucharadas?|cdas?|tsp|cucharaditas?|cdtas?|gramos?|grams?|gr?|kg|kilos?|ml|litros?|oz|lbs?|libras?|rebanadas?|piezas?|pzas?|dientes?|unidades?|pinch|l(?=\\s|$))?\\s*(?:de\\s+)?(.+)$",
            Pattern.CASE_INSENSITIVE
        )

        for (line in lines) {
            val lower = line.lowercase()

            // Section boundary markers
            if (lower.startsWith("ingrediente") || lower == "ingredients" || lower == "ingredients:") {
                inIngredientsSection = true
                inInstructionsSection = false
                continue
            }
            if (lower.startsWith("instruccion") || lower.startsWith("preparaci") ||
                lower.startsWith("pasos") || lower.startsWith("directions") || lower.startsWith("method")
            ) {
                inIngredientsSection = false
                inInstructionsSection = true
                continue
            }

            // Metadata lines on recipe cards (e.g. "Category: Dinner", "Prep time: 25 min", "Servings: 2")
            if (lower.startsWith("category:") || lower.startsWith("categoría:") ||
                lower.startsWith("prep time:") || lower.startsWith("tiempo:") ||
                lower.startsWith("servings:") || lower.startsWith("porciones:")
            ) {
                continue
            }

            // Extract Title from top non-header lines
            if (detectedTitle.isEmpty() && !inIngredientsSection && !inInstructionsSection) {
                if (line.length in 3..60 && !lower.contains("tiempo") && !lower.contains("porciones") && !lower.contains("servings")) {
                    detectedTitle = cleanRecipeTitle(line)
                    continue
                }
            }

            // Check if line looks like an ingredient
            val isBulletLine = line.startsWith("-") || line.startsWith("•") || line.startsWith("*")
            val startsWithNumber = line.firstOrNull()?.isDigit() == true

            if ((inIngredientsSection || (startsWithNumber && !startsWithStepIndicator(line)) || isBulletLine) && !inInstructionsSection) {
                val cleanLine = line.removePrefix("-").removePrefix("•").removePrefix("*").trim()
                val lineMatcher = unitPattern.matcher(cleanLine)

                if (lineMatcher.matches()) {
                    val amountStr = lineMatcher.group(1)
                    val unitStr = lineMatcher.group(2) ?: "g"
                    val nameStr = lineMatcher.group(3) ?: cleanLine

                    val amount = parseAmount(amountStr)
                    val cleanName = cleanIngredientName(nameStr)

                    if (cleanName.isNotBlank() && cleanName.length > 2 && isReadableOcrLine(cleanName)) {
                        detectedIngredients.add(
                            RecipeIngredient(
                                name = cleanName,
                                amount = amount,
                                unit = normalizeUnit(unitStr)
                            )
                        )
                        continue
                    }
                }
            }

            // Check if line looks like an instruction step
            if (inInstructionsSection || startsWithStepIndicator(line) || isCookingInstruction(line)) {
                val stepText = line.replace(Regex("^\\d+[.)-]\\s*"), "").trim()
                if (stepText.length > 5) {
                    detectedInstructions.add(stepText)
                }
            }
        }

        // If no title detected, use first available clean line
        if (detectedTitle.isBlank()) {
            detectedTitle = cleanRecipeTitle(lines.firstOrNull() ?: "Receta Escaneada")
        }

        // If no explicit ingredients parsed, only fall back to short clean ingredient-like lines
        if (detectedIngredients.isEmpty()) {
            for (line in lines.take(6)) {
                if (!cleanRecipeTitle(line).equals(detectedTitle, ignoreCase = true) &&
                    line.length in 3..40 &&
                    !startsWithStepIndicator(line) &&
                    !isCookingInstruction(line)
                ) {
                    val cleaned = cleanIngredientName(line.removePrefix("-").removePrefix("•").trim())
                    if (cleaned.length > 2 && isReadableOcrLine(cleaned)) {
                        detectedIngredients.add(
                            RecipeIngredient(
                                name = cleaned,
                                amount = 100.0,
                                unit = "g"
                            )
                        )
                    }
                }
            }
        }

        // If instructions are empty, use remaining lines
        if (detectedInstructions.isEmpty()) {
            val usedNames = detectedIngredients.map { it.name.lowercase() }
            val remaining = lines.filter { line ->
                !cleanRecipeTitle(line).equals(detectedTitle, ignoreCase = true) &&
                    !usedNames.any { line.lowercase().contains(it) }
            }
            if (remaining.isNotEmpty()) {
                detectedInstructions.addAll(remaining.take(5))
            } else {
                detectedInstructions.add("Preparar y combinar todos los ingredientes en una cacerola o sartén.")
                detectedInstructions.add("Cocinar a temperatura adecuada hasta alcanzar el término deseado.")
            }
        }

        val servings = 2
        val prepMinutes = 20
        val category = determineCategory(detectedTitle, detectedIngredients)

        // Calculate accurate nutrition from actual recognized ingredients
        val nutrition = NutritionEngine.estimateNutritionForIngredients(detectedIngredients, servings)

        return ScannedRecipeDraft(
            title = detectedTitle,
            description = "Escaneado mediante reconocimiento de texto en dispositivo.",
            prepMinutes = prepMinutes,
            servings = servings,
            category = category,
            ingredients = detectedIngredients,
            instructions = detectedInstructions,
            calories = nutrition.calories,
            proteinGrams = nutrition.proteinGrams,
            carbsGrams = nutrition.carbsGrams,
            fatGrams = nutrition.fatGrams,
            rawOcrText = ocrText
        )
    }

    private fun cleanRecipeTitle(raw: String): String {
        return raw.replace(Regex("^(receta|recipe|como hacer|how to make)\\s*[:\\-]?\\s*", RegexOption.IGNORE_CASE), "")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
    }

    private fun cleanIngredientName(raw: String): String {
        return raw.replace(Regex("[.,;:!]$"), "")
            .replace(Regex("^(de|of)\\s+", RegexOption.IGNORE_CASE), "")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { it.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() } }
    }

    private fun parseAmount(str: String?): Double {
        if (str.isNullOrBlank()) return 100.0
        return try {
            if (str.contains("/")) {
                val parts = str.split("/")
                val num = parts[0].toDoubleOrNull() ?: 1.0
                val den = parts[1].toDoubleOrNull() ?: 1.0
                if (den != 0.0) kotlin.math.round((num / den) * 100.0) / 100.0 else 1.0
            } else {
                str.replace(",", ".").toDoubleOrNull() ?: 100.0
            }
        } catch (_: Exception) {
            100.0
        }
    }

    private fun normalizeUnit(raw: String): String {
        val lower = raw.lowercase().trim()
        return when {
            lower.contains("taza") || lower.contains("cup") -> "cups"
            lower.contains("cda") || lower.contains("cucharada") || lower.contains("tbsp") -> "tbsp"
            lower.contains("cdta") || lower.contains("cucharadita") || lower.contains("tsp") -> "tsp"
            lower.contains("kg") || lower.contains("kilo") -> "kg"
            lower.contains("ml") -> "ml"
            lower.contains("lb") || lower.contains("libra") -> "lb"
            lower.contains("oz") -> "oz"
            lower == "l" || lower.contains("litro") -> "L"
            lower.contains("piez") || lower.contains("pza") || lower.contains("diente") || lower.contains("unit") || lower.contains("unidad") -> "units"
            else -> "g"
        }
    }

    private fun startsWithStepIndicator(line: String): Boolean {
        return line.matches(Regex("^(\\d+[.)]|paso\\s*\\d+|step\\s*\\d+).*", RegexOption.IGNORE_CASE))
    }

    private fun isCookingInstruction(line: String): Boolean {
        val lower = line.lowercase()
        val verbs = listOf(
            "picar", "cortar", "mezclar", "agregar", "cocinar", "hervir", "calentar",
            "freír", "hornear", "revolver", "servir", "marinar", "sazonar",
            "chop", "mix", "add", "cook", "bake", "boil", "heat", "fry", "stir",
            "serve", "season", "marinate", "grill", "sear", "sauté", "let rest"
        )
        return verbs.any { lower.startsWith(it) || lower.contains(" $it ") }
    }

    private fun determineCategory(title: String, ingredients: List<RecipeIngredient>): String {
        val combined = (title + " " + ingredients.joinToString { it.name }).lowercase()
        return when {
            combined.contains("huevo") || combined.contains("egg") || combined.contains("avena") || combined.contains("pancake") || combined.contains("tostada") -> "Breakfast"
            combined.contains("ensalada") || combined.contains("soup") || combined.contains("sopa") || combined.contains("sandwich") -> "Lunch"
            combined.contains("postre") || combined.contains("galleta") || combined.contains("pastel") || combined.contains("cookie") -> "Snack"
            else -> "Dinner"
        }
    }

    private fun scaleDownBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap

        val ratio = width.toFloat() / height.toFloat()
        val targetWidth: Int
        val targetHeight: Int

        if (ratio > 1) {
            targetWidth = maxDimension
            targetHeight = (maxDimension / ratio).toInt().coerceAtLeast(1)
        } else {
            targetHeight = maxDimension
            targetWidth = (maxDimension * ratio).toInt().coerceAtLeast(1)
        }

        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { result -> continuation.resume(result) }
        addOnFailureListener { exception -> continuation.resumeWithException(exception) }
        addOnCanceledListener { continuation.cancel() }
    }

    /**
     * Parses real scanned OCR text of grocery receipts, handwritten ingredient lists,
     * or pantry checklists into individual InventoryItemEntity records for Room.
     */
    fun parseOcrTextToInventoryItems(ocrText: String, kitchenId: Long = 0): List<InventoryItemEntity> {
        val lines = filterReadableOcrLines(ocrText)
        if (lines.isEmpty()) return emptyList()

        val results = mutableListOf<InventoryItemEntity>()
        val pattern = Pattern.compile(
            "^(?:(\\d+(?:[.,/]\\d+)?)\\s*)?(tazas?|cups?|tbsp|cucharadas?|cdas?|tsp|cucharaditas?|cdtas?|gramos?|grams?|gr?|kg|kilos?|ml|litros?|oz|lbs?|libras?|cans?|latas?|boxes?|cajas?|bags?|bolsas?|packs?|paquetes?|bottles?|botellas?|rebanadas?|piezas?|pzas?|pcs|dientes?|unidades?|pinch|l(?=\\s|$))?\\s*(?:de\\s+)?(.+)$",
            Pattern.CASE_INSENSITIVE
        )

        for (line in lines) {
            val clean = line.removePrefix("-").removePrefix("•").removePrefix("*").removePrefix("✓").trim()
            if (clean.length < 2) continue
            val lower = clean.lowercase()
            // Skip title-like headers
            if (lower == "shopping list" || lower == "grocery list" || lower == "pantry" ||
                lower == "ingredients" || lower == "ingredientes" || lower == "lista de compras" ||
                lower.contains("checklist")
            ) continue

            val matcher = pattern.matcher(clean)
            val (amount, unit, rawName) = if (matcher.matches()) {
                val amountStr = matcher.group(1)
                val amountVal = if (amountStr?.contains("/") == true) parseAmount(amountStr) else amountStr?.replace(",", ".")?.toDoubleOrNull() ?: 1.0
                val unitVal = normalizePantryUnit(matcher.group(2) ?: "pcs")
                val nameVal = matcher.group(3) ?: clean
                Triple(amountVal, unitVal, nameVal)
            } else {
                Triple(1.0, "pcs", clean)
            }

            val finalName = cleanIngredientName(rawName)
            if (finalName.length >= 2 && isReadableOcrLine(finalName)) {
                val category = classifyPantryCategory(finalName)
                val est = NutritionEngine.estimateNutritionForIngredients(
                    listOf(RecipeIngredient(name = finalName, amount = amount, unit = unit)),
                    servings = 1
                )
                results.add(
                    InventoryItemEntity(
                        kitchenId = kitchenId,
                        name = finalName,
                        category = category,
                        quantity = amount,
                        unit = unit,
                        expiryDate = null,
                        calories = est.calories,
                        proteinGrams = est.proteinGrams,
                        carbsGrams = est.carbsGrams,
                        fatGrams = est.fatGrams
                    )
                )
            }
        }
        return results
    }

    fun classifyPantryCategory(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.contains("pollo") || lower.contains("chicken") || lower.contains("carne") || lower.contains("beef") ||
            lower.contains("pavo") || lower.contains("turkey") || lower.contains("cerdo") || lower.contains("pork") ||
            lower.contains("salmón") || lower.contains("salmon") || lower.contains("atún") || lower.contains("tuna") ||
            lower.contains("pescado") || lower.contains("fish") || lower.contains("huevo") || lower.contains("egg") ||
            lower.contains("tofu") || lower.contains("camar") || lower.contains("shrimp") || lower.contains("steak") -> "Protein"

            lower.contains("espinaca") || lower.contains("spinach") || lower.contains("aguacate") || lower.contains("avocado") ||
            lower.contains("tomate") || lower.contains("tomato") || lower.contains("cebolla") || lower.contains("onion") ||
            lower.contains("ajo") || lower.contains("garlic") || lower.contains("lechuga") || lower.contains("lettuce") ||
            lower.contains("zanahoria") || lower.contains("carrot") || lower.contains("brócoli") || lower.contains("broccoli") ||
            lower.contains("manzana") || lower.contains("apple") || lower.contains("plátano") || lower.contains("banana") ||
            lower.contains("limón") || lower.contains("lemon") || lower.contains("pimiento") || lower.contains("pepper") ||
            lower.contains("papa") || lower.contains("potato") || lower.contains("champiñón") || lower.contains("mushroom") ||
            lower.contains("cilantro") || lower.contains("albahaca") || lower.contains("basil") -> "Produce"

            lower.contains("leche") || lower.contains("milk") || lower.contains("queso") || lower.contains("cheese") ||
            lower.contains("yogur") || lower.contains("yogurt") || lower.contains("mantequilla") || lower.contains("butter") ||
            lower.contains("crema") || lower.contains("cream") || lower.contains("cheddar") || lower.contains("mozzarella") -> "Dairy"

            lower.contains("arroz") || lower.contains("rice") || lower.contains("pasta") || lower.contains("fideo") ||
            lower.contains("spaghetti") || lower.contains("pan") || lower.contains("bread") || lower.contains("avena") ||
            lower.contains("oats") || lower.contains("harina") || lower.contains("flour") || lower.contains("tortilla") ||
            lower.contains("cereal") || lower.contains("quinoa") -> "Grains & Pasta"

            lower.contains("aceite") || lower.contains("oil") || lower.contains("sal") || lower.contains("salt") ||
            lower.contains("pimienta") || lower.contains("azúcar") || lower.contains("sugar") || lower.contains("vinagre") ||
            lower.contains("vinegar") || lower.contains("salsa") || lower.contains("sauce") || lower.contains("miel") ||
            lower.contains("honey") || lower.contains("frijol") || lower.contains("bean") || lower.contains("especias") ||
            lower.contains("spice") || lower.contains("canela") || lower.contains("cinnamon") || lower.contains("oregano") -> "Pantry & Spices"

            else -> "Other"
        }
    }

    private fun normalizePantryUnit(raw: String): String {
        val lower = raw.lowercase().trim()
        return when {
            lower.contains("kg") || lower.contains("kilo") -> "kg"
            lower.contains("lb") || lower.contains("libra") -> "lbs"
            lower.contains("oz") -> "oz"
            lower.contains("ml") -> "ml"
            lower.contains("cup") || lower.contains("taza") -> "cups"
            lower.contains("tbsp") || lower.contains("cda") || lower.contains("cucharada") -> "tbsp"
            lower.contains("tsp") || lower.contains("cdta") || lower.contains("cucharadita") -> "tsp"
            lower.contains("can") || lower.contains("lata") -> "cans"
            lower.contains("box") || lower.contains("caja") -> "box"
            lower.contains("bag") || lower.contains("bolsa") -> "bag"
            lower.contains("bottle") || lower.contains("botella") -> "bottle"
            lower == "l" || lower.contains("litro") -> "L"
            lower.contains("g") || lower.contains("gram") -> "g"
            else -> "pcs"
        }
    }
}

