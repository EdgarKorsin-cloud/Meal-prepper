package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val salt: String,
    val iterations: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val isPaidOwner: Boolean = false
)

@Entity(
    tableName = "kitchens",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class KitchenEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val name: String,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "inventory_items",
    foreignKeys = [
        ForeignKey(
            entity = KitchenEntity::class,
            parentColumns = ["id"],
            childColumns = ["kitchenId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["kitchenId"])]
)
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kitchenId: Long,
    val name: String,
    val category: String, // Produce, Protein, Dairy, Grains, Pantry, Other
    val quantity: Double,
    val unit: String,     // g, oz, cups, units, ml, tbsp
    val expiryDate: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
    val calories: Int = 0,
    val proteinGrams: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val fatGrams: Double = 0.0
)

@Entity(
    tableName = "recipes",
    indices = [Index(value = ["userId"])]
)
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long? = null, // null = preset built-in recipe
    val title: String,
    val description: String,
    val prepMinutes: Int,
    val servings: Int,
    val category: String, // Breakfast, Lunch, Dinner, Snack
    val ingredientsJson: String, // JSON serialized list of IngredientItem
    val instructionsJson: String, // JSON serialized list of String steps
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val source: String = "manual", // preset, manual, scanned
    val imageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "meal_intake_logs",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId", "dateEpochDay"])]
)
data class MealIntakeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val dateEpochDay: Long,
    val mealType: String, // Breakfast, Lunch, Dinner, Snack
    val recipeId: Long? = null,
    val recipeTitle: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "user_goals",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class UserGoalEntity(
    @PrimaryKey val userId: Long,
    val dailyCalorieTarget: Int = 2000,
    val dailyProteinGrams: Double = 140.0,
    val dailyCarbsGrams: Double = 200.0,
    val dailyFatGrams: Double = 65.0
)

data class RecipeIngredient(
    val name: String,
    val amount: Double,
    val unit: String
)

@Entity(
    tableName = "common_ingredients",
    indices = [
        Index(value = ["normalizedName"], unique = true),
        Index(value = ["category"])
    ]
)
data class IngredientNutritionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val normalizedName: String,
    val category: String,
    val caloriesPer100g: Int,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double = 0.0,
    val defaultUnit: String = "g",
    val gramsPerUnit: Double = 100.0,
    val searchKeywords: String = ""
)

@Entity(
    tableName = "scheduled_meals",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = KitchenEntity::class,
            parentColumns = ["id"],
            childColumns = ["kitchenId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId", "dateEpochDay"]),
        Index(value = ["kitchenId"])
    ]
)
data class ScheduledMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val kitchenId: Long,
    val recipeId: Long? = null,
    val recipeTitle: String,
    val dateEpochDay: Long,
    val mealType: String, // Breakfast, Lunch, Dinner, Snack
    val servings: Int = 1,
    val ingredientsJson: String = "[]",
    val status: String = "SCHEDULED", // SCHEDULED, TAKEN, SKIPPED, CHANGED
    val calories: Int = 0,
    val proteinGrams: Double = 0.0,
    val carbsGrams: Double = 0.0,
    val fatGrams: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

