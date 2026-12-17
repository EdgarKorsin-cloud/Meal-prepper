package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy

/**
 * Model describing each guided tour step.
 */
data class GuidedTourStep(
    val stepIndex: Int,
    val tabIndex: Int,          // 0 = Pantry, 1 = Recipes, 2 = Suggest, 3 = Tracker
    val trackerSubTab: Int = 0, // 0 = Daily Intake & Goals, 1 = Doctor & CareTaker Report
    val categoryBadge: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val highlights: List<String>,
    val icon: ImageVector,
    val actionHint: String
)

object GuidedTourCatalog {
    val steps = listOf(
        // STEP 0: Daily Calorie & Macro Dashboard
        GuidedTourStep(
            stepIndex = 0,
            tabIndex = 3,
            trackerSubTab = 0,
            categoryBadge = "NUTRITION & MACROS",
            title = "Daily Calorie & Macro Dashboard",
            subtitle = "Goal Progress & 7-Day Trend",
            description = "Track daily calories, Protein/Carbs/Fat targets, macro splits, and your 7-day consistency at a glance.",
            highlights = listOf(
                "Calorie Radial Gauge",
                "Macro Goal Bars",
                "Macro Donut Chart",
                "7-Day Trend Line"
            ),
            icon = Icons.Default.Speed,
            actionHint = "Tap 'Edit Goals' to switch targets anytime."
        ),

        // STEP 1: Multi-Kitchen Pantry & Expiration Tracking
        GuidedTourStep(
            stepIndex = 1,
            tabIndex = 0,
            trackerSubTab = 0,
            categoryBadge = "SMART PANTRY",
            title = "Multi-Kitchen Inventory & Expirations",
            subtitle = "Prevent Waste with Freshness Alerts",
            description = "Manage ingredients across kitchens with color-coded expiration alerts and live pantry calorie/macro totals.",
            highlights = listOf(
                "Multi-Kitchen Switcher",
                "Freshness Alerts",
                "Pantry Macro Totals",
                "Quick Stock Controls"
            ),
            icon = Icons.Default.Kitchen,
            actionHint = "Tap '+' to add items with auto-filled macros."
        ),

        // STEP 2: ML Kit Camera Recipe Scanner
        GuidedTourStep(
            stepIndex = 2,
            tabIndex = 1,
            trackerSubTab = 0,
            categoryBadge = "ON-DEVICE ML KIT",
            title = "Camera Recipe Photo Scanner",
            subtitle = "Digitize Cookbooks 100% Offline",
            description = "Scan recipe cards or grocery lists with CameraX & ML Kit OCR to auto-extract ingredients offline.",
            highlights = listOf(
                "On-Device ML Kit OCR",
                "Auto Macro Estimates",
                "Recipe Card Capture",
                "Direct Cookbook Save"
            ),
            icon = Icons.Default.CameraAlt,
            actionHint = "Tap 'Scan Recipe' to digitize a printed card."
        ),

        // STEP 3: Zero-Waste Recipe Matching Engine
        GuidedTourStep(
            stepIndex = 3,
            tabIndex = 2,
            trackerSubTab = 0,
            categoryBadge = "ZERO-WASTE ENGINE",
            title = "Smart Pantry Recipe Matcher",
            subtitle = "Cook With What You Already Have",
            description = "Ranks recipes by pantry match %, prioritizes expiring food, and fits your remaining calorie budget.",
            highlights = listOf(
                "Pantry Match %",
                "Expiring Priority",
                "Calorie Budget Fit",
                "One-Tap Meal Log"
            ),
            icon = Icons.Default.AutoAwesome,
            actionHint = "Look for 100% Match meals to cook right away."
        ),

        // STEP 4: Clinical Doctor & CareTaker Weekly Report
        GuidedTourStep(
            stepIndex = 4,
            tabIndex = 3,
            trackerSubTab = 1,
            categoryBadge = "CLINICAL EXPORT",
            title = "Doctor & CareTaker Weekly Report",
            subtitle = "Clinical Summaries for Appointments",
            description = "Generates weekly calorie, macro, and adherence reports ready to share with your physician or CareTaker app.",
            highlights = listOf(
                "7-Day Averages",
                "Goal Adherence %",
                "Clinical Notes",
                "CareTaker App Export"
            ),
            icon = Icons.Default.Assessment,
            actionHint = "Tap 'Export Report' to share your weekly summary."
        )
    )

    fun localizedStep(step: GuidedTourStep, language: AppLanguage): GuidedTourStep {
        if (language == AppLanguage.EN) return step
        return when (step.stepIndex) {
            0 -> step.copy(
                categoryBadge = "NUTRICIÓN Y MACROS",
                title = "Panel Diario de Calorías y Macros",
                subtitle = "Metas Diarias y Tendencia de 7 Días",
                description = "Controla tus calorías diarias, metas de Proteína/Carbos/Grasas, proporción calórica y consistencia semanal.",
                highlights = listOf(
                    "Medidor de Calorías",
                    "Barras de Macros",
                    "Gráfico de Donas",
                    "Tendencia de 7 Días"
                ),
                actionHint = "Toca 'Editar Metas' para ajustar tus objetivos cuando quieras."
            )
            1 -> step.copy(
                categoryBadge = "DESPENSA INTELIGENTE",
                title = "Despensa Multi-Cocina y Vencimientos",
                subtitle = "Evita Desperdicios con Alertas",
                description = "Administra ingredientes entre cocinas con alertas de vencimiento y totales de calorías y macros en despensa.",
                highlights = listOf(
                    "Selector de Cocinas",
                    "Alertas de Caducidad",
                    "Macros en Despensa",
                    "Control de Cantidad"
                ),
                actionHint = "Toca '+' para agregar ingredientes con macros autocompletados."
            )
            2 -> step.copy(
                categoryBadge = "ML KIT EN DISPOSITIVO",
                title = "Escáner de Recetas por Cámara",
                subtitle = "Digitaliza Recetarios 100% Sin Conexión",
                description = "Escanea tarjetas de recetas o listas de ingredientes con CameraX y ML Kit OCR sin conexión.",
                highlights = listOf(
                    "OCR ML Kit Local",
                    "Cálculo de Macros",
                    "Captura de Recetas",
                    "Guardado Directo"
                ),
                actionHint = "Toca 'Escanear Foto' para digitalizar una receta impresa."
            )
            3 -> step.copy(
                categoryBadge = "MOTOR CERO DESPERDICIO",
                title = "Sugerencias por Tu Despensa",
                subtitle = "Cocina con lo que ya tienes",
                description = "Ordena recetas por compatibilidad con tu despensa, prioriza alimentos por vencer y se ajusta a tus calorías.",
                highlights = listOf(
                    "% En Despensa",
                    "Prioridad Caducidad",
                    "Ajuste Calórico",
                    "Registro en 1 Toque"
                ),
                actionHint = "Busca recetas con 100% en despensa para cocinar de inmediato."
            )
            else -> step.copy(
                categoryBadge = "EXPORTACIÓN CLÍNICA",
                title = "Reporte Semanal Médico y CareTaker",
                subtitle = "Resúmenes Clínicos para tus Citas",
                description = "Genera reportes semanales de calorías, macros y adherencia listos para compartir con tu doctor o CareTaker.",
                highlights = listOf(
                    "Promedios de 7 Días",
                    "% de Adherencia",
                    "Notas Médicas",
                    "Envío a CareTaker"
                ),
                actionHint = "Toca 'Exportar' para compartir tu resumen semanal."
            )
        }
    }
}

/**
 * Interactive Guided Tour Walkthrough Overlay.
 * Compact, scrollable step box with a two-column checklist and guaranteed reachable navigation buttons.
 */
@Composable
fun GuidedDemoTourOverlay(
    currentStepIndex: Int,
    totalSteps: Int = GuidedTourCatalog.steps.size,
    language: AppLanguage = AppLanguage.ES_LATAM,
    onNextStep: () -> Unit,
    onPreviousStep: () -> Unit,
    onSkipTour: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rawStep = GuidedTourCatalog.steps.getOrNull(currentStepIndex) ?: GuidedTourCatalog.steps.first()
    val step = remember(rawStep, language) { GuidedTourCatalog.localizedStep(rawStep, language) }
    val isEs = language == AppLanguage.ES_LATAM
    val isFirstStep = currentStepIndex == 0
    val isLastStep = currentStepIndex >= totalSteps - 1

    val animatedProgress by animateFloatAsState(
        targetValue = (currentStepIndex + 1).toFloat() / totalSteps.toFloat(),
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "tour_progress"
    )

    val scrollState = rememberScrollState()
    LaunchedEffect(currentStepIndex) {
        scrollState.scrollTo(0)
    }

    // Full screen overlay with solid focused backdrop scrim
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* block background touches */ }
            .testTag("guided_demo_tour_overlay")
    ) {
        val availableHeight = maxHeight
        val isUltraShort = availableHeight < 300.dp
        val maxCardHeight = if (availableHeight > 180.dp) {
            (availableHeight - 48.dp).coerceAtMost(480.dp)
        } else {
            availableHeight
        }

        // Highlighting Banner at the top pointing to the active feature
        if (availableHeight >= 260.dp) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandCyan),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                    .testTag("tour_highlight_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = BrandNavy,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${if (isEs) "VISTA PREVIA" else "PREVIEW"} • ${step.categoryBadge}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandNavy,
                        letterSpacing = 0.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Solid Opaque Tour Walkthrough Card anchored at the bottom (Compact + Scrollable)
        Card(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .heightIn(max = maxCardHeight)
                .align(Alignment.BottomCenter)
                .testTag("guided_tour_card")
        ) {
            if (isUltraShort) {
                // Ultra-short screen fallback: entire step card scrolls including buttons
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    TourStepBodyContent(
                        step = step,
                        currentStepIndex = currentStepIndex,
                        totalSteps = totalSteps,
                        animatedProgress = animatedProgress,
                        language = language,
                        onSkipTour = onSkipTour
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TourNavigationButtonsRow(
                        isFirstStep = isFirstStep,
                        isLastStep = isLastStep,
                        language = language,
                        onPreviousStep = onPreviousStep,
                        onNextStep = onNextStep,
                        onSkipTour = onSkipTour
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Scrollable step content area so smaller screens or large fonts can scroll freely
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(scrollState)
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
                    ) {
                        TourStepBodyContent(
                            step = step,
                            currentStepIndex = currentStepIndex,
                            totalSteps = totalSteps,
                            animatedProgress = animatedProgress,
                            language = language,
                            onSkipTour = onSkipTour
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

                    // Pinned Bottom Navigation Row: [Skip Tour], [Back], [Next Feature]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        TourNavigationButtonsRow(
                            isFirstStep = isFirstStep,
                            isLastStep = isLastStep,
                            language = language,
                            onPreviousStep = onPreviousStep,
                            onNextStep = onNextStep,
                            onSkipTour = onSkipTour
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TourStepBodyContent(
    step: GuidedTourStep,
    currentStepIndex: Int,
    totalSteps: Int,
    animatedProgress: Float,
    language: AppLanguage,
    onSkipTour: () -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    // Header Row: Step counter pill, category badge, and close button
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrandNavy)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${if (isEs) "PASO" else "STEP"} ${currentStepIndex + 1}/$totalSteps",
                    color = BrandCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(BrandCyan.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = step.categoryBadge,
                    color = BrandNavy,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = onSkipTour,
            modifier = Modifier
                .size(28.dp)
                .testTag("btn_close_guided_tour")
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Tour",
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Animated Progress Bar across steps
    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp)),
        color = BrandCyan,
        trackColor = Color(0xFFE2E8F0)
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Compact Feature Title & Subtitle with Icon
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(BrandNavy, Color(0xFF1E293B))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = step.icon,
                contentDescription = null,
                tint = BrandCyan,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BrandNavy,
                lineHeight = 19.sp
            )
            Text(
                text = step.subtitle,
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Concise Feature Description
    Text(
        text = step.description,
        fontSize = 12.sp,
        color = Color(0xFF334155),
        lineHeight = 16.sp
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Compact Two-Column Checklist of Highlights
    val highlightRows = step.highlights.chunked(2)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        highlightRows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowItems.forEach { highlight ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFFF1F5F9))
                            .border(0.5.dp, Color(0xFFCBD5E1), RoundedCornerShape(7.dp))
                            .padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = BrandMint,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = highlight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandNavy,
                            lineHeight = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    // Compact Action Hint Callout
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(BrandMint.copy(alpha = 0.12f))
            .border(1.dp, BrandMint.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "💡 ",
                fontSize = 12.sp
            )
            Text(
                text = step.actionHint,
                fontSize = 11.sp,
                color = BrandNavy,
                fontWeight = FontWeight.Medium,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun TourNavigationButtonsRow(
    isFirstStep: Boolean,
    isLastStep: Boolean,
    language: AppLanguage,
    onPreviousStep: () -> Unit,
    onNextStep: () -> Unit,
    onSkipTour: () -> Unit
) {
    val isEs = language == AppLanguage.ES_LATAM
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onSkipTour,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_skip_guided_tour")
        ) {
            Text(
                text = if (isEs) "Omitir Tour" else "Skip Tour",
                color = Color(0xFF64748B),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        if (!isFirstStep) {
            OutlinedButton(
                onClick = onPreviousStep,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .padding(end = 6.dp)
                    .heightIn(min = 48.dp)
                    .testTag("btn_previous_guided_step")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (isEs) "Anterior" else "Previous",
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(if (isEs) "Atrás" else "Back", fontSize = 12.sp)
            }
        }

        Button(
            onClick = {
                if (isLastStep) {
                    onSkipTour()
                } else {
                    onNextStep()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandNavy,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_next_guided_step")
        ) {
            Text(
                text = if (isLastStep) {
                    if (isEs) "¡Explorar App!" else "Explore App!"
                } else {
                    if (isEs) "Siguiente" else "Next Feature"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(5.dp))
            Icon(
                imageVector = if (isLastStep) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = BrandCyan,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

