package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMint
import com.example.ui.theme.BrandNavy
import java.time.LocalTime

enum class MealTimeTag(
    val key: String,
    val labelEn: String,
    val labelEs: String,
    val windowLabel: String,
    val icon: ImageVector
) {
    BREAKFAST(
        key = "Breakfast",
        labelEn = "Breakfast",
        labelEs = "Desayuno",
        windowLabel = "5:00 – 10:59",
        icon = Icons.Default.Coffee
    ),
    LUNCH(
        key = "Lunch",
        labelEn = "Lunch",
        labelEs = "Almuerzo",
        windowLabel = "11:00 – 15:59",
        icon = Icons.Default.LunchDining
    ),
    SNACK(
        key = "Snack",
        labelEn = "Snack",
        labelEs = "Merienda / Snack",
        windowLabel = "16:00 – 17:59",
        icon = Icons.Default.Fastfood
    ),
    DINNER(
        key = "Dinner",
        labelEn = "Dinner",
        labelEs = "Cena",
        windowLabel = "18:00 – 4:59",
        icon = Icons.Default.DinnerDining
    );

    fun localizedLabel(language: AppLanguage): String =
        if (language == AppLanguage.ES_LATAM) labelEs else labelEn
}

/**
 * Maps arbitrary recipe category strings (English or Spanish) to a canonical [MealTimeTag].
 */
fun normalizeMealTimeTag(rawCategory: String?): MealTimeTag {
    val norm = rawCategory?.trim()?.lowercase().orEmpty()
    return when {
        norm.contains("breakfast") || norm.contains("desayuno") || norm.contains("morning") ->
            MealTimeTag.BREAKFAST
        norm.contains("lunch") || norm.contains("almuerzo") || norm.contains("comida") || norm.contains("brunch") ->
            MealTimeTag.LUNCH
        norm.contains("snack") || norm.contains("merienda") || norm.contains("aperitivo") ->
            MealTimeTag.SNACK
        norm.contains("dinner") || norm.contains("cena") || norm.contains("supper") || norm.contains("night") ->
            MealTimeTag.DINNER
        else -> MealTimeTag.LUNCH
    }
}

/**
 * Determines the relevant [MealTimeTag] for the given device hour (defaults to [LocalTime.now]).
 */
fun currentMealTimeTag(hour: Int = LocalTime.now().hour): MealTimeTag {
    val normalizedHour = ((hour % 24) + 24) % 24
    return when (normalizedHour) {
        in 5..10 -> MealTimeTag.BREAKFAST
        in 11..15 -> MealTimeTag.LUNCH
        in 16..17 -> MealTimeTag.SNACK
        else -> MealTimeTag.DINNER
    }
}

/**
 * Builds the default expand/collapse state for all meal time dropdown sections:
 * ONLY the bucket relevant to the current device time starts expanded; all others start collapsed.
 */
fun defaultMealTimeExpansionState(hour: Int = LocalTime.now().hour): Map<MealTimeTag, Boolean> {
    val activeTag = currentMealTimeTag(hour)
    return MealTimeTag.entries.associateWith { it == activeTag }
}

/**
 * Groups items into ordered [MealTimeTag] sections using [categorySelector].
 */
fun <T> groupByMealTimeTag(
    items: List<T>,
    categorySelector: (T) -> String?
): Map<MealTimeTag, List<T>> {
    val grouped = items.groupBy { normalizeMealTimeTag(categorySelector(it)) }
    return MealTimeTag.entries.associateWith { tag -> grouped[tag].orEmpty() }
}

/**
 * Reusable collapsible dropdown header + body for dividing recipes by meal time tag.
 */
@Composable
fun MealTimeDropdownSection(
    tag: MealTimeTag,
    count: Int,
    isRelevantToDeviceTime: Boolean,
    isExpanded: Boolean,
    language: AppLanguage,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("meal_time_section_${tag.key.lowercase()}")
    ) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isRelevantToDeviceTime) BrandNavy else Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isRelevantToDeviceTime) 3.dp else 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onToggleExpand() }
                .testTag("meal_time_dropdown_header_${tag.key.lowercase()}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isRelevantToDeviceTime) BrandCyan.copy(alpha = 0.22f)
                            else BrandNavy.copy(alpha = 0.08f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tag.icon,
                        contentDescription = null,
                        tint = if (isRelevantToDeviceTime) BrandCyan else BrandNavy,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tag.localizedLabel(language),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isRelevantToDeviceTime) Color.White else BrandNavy
                        )
                        if (isRelevantToDeviceTime) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BrandMint)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (language == AppLanguage.ES_LATAM) "AHORA" else "NOW",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BrandNavy
                                )
                            }
                        }
                    }
                    Text(
                        text = tag.windowLabel,
                        fontSize = 11.sp,
                        color = if (isRelevantToDeviceTime) Color.White.copy(alpha = 0.7f) else Color.Gray
                    )
                }

                // Count pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isRelevantToDeviceTime) Color.White.copy(alpha = 0.16f)
                            else BrandNavy.copy(alpha = 0.08f)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$count",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isRelevantToDeviceTime) BrandCyan else BrandNavy
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (language == AppLanguage.ES_LATAM) {
                        if (isExpanded) "Contraer" else "Expandir"
                    } else {
                        if (isExpanded) "Collapse" else "Expand"
                    },
                    tint = if (isRelevantToDeviceTime) Color.White else BrandNavy,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                content()
            }
        }
    }
}
