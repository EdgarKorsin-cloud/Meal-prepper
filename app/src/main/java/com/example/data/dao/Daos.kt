package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.InventoryItemEntity
import com.example.data.model.KitchenEntity
import com.example.data.model.MealIntakeLogEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username OR LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM user_goals WHERE userId = :userId LIMIT 1")
    fun getUserGoalFlow(userId: Long): Flow<UserGoalEntity?>

    @Query("SELECT * FROM user_goals WHERE userId = :userId LIMIT 1")
    suspend fun getUserGoal(userId: Long): UserGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateGoal(goal: UserGoalEntity)

    @Query("UPDATE users SET isPaidOwner = :isPaid WHERE id = :userId")
    suspend fun updatePaidStatus(userId: Long, isPaid: Boolean)

    @Query("SELECT isPaidOwner FROM users WHERE id = :userId LIMIT 1")
    suspend fun isUserPaidOwner(userId: Long): Boolean?

    @Query("SELECT isPaidOwner FROM users WHERE id = :userId LIMIT 1")
    fun isUserPaidOwnerFlow(userId: Long): Flow<Boolean?>
}

@Dao
interface KitchenDao {
    @Query("SELECT * FROM kitchens WHERE userId = :userId ORDER BY isDefault DESC, name ASC")
    fun getKitchensForUser(userId: Long): Flow<List<KitchenEntity>>

    @Query("SELECT * FROM kitchens WHERE userId = :userId ORDER BY isDefault DESC, name ASC")
    suspend fun getKitchensListSync(userId: Long): List<KitchenEntity>

    @Query("SELECT * FROM kitchens WHERE id = :kitchenId LIMIT 1")
    suspend fun getKitchenById(kitchenId: Long): KitchenEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKitchen(kitchen: KitchenEntity): Long

    @Update
    suspend fun updateKitchen(kitchen: KitchenEntity)

    @Delete
    suspend fun deleteKitchen(kitchen: KitchenEntity)

    @Query("UPDATE kitchens SET isDefault = 0 WHERE userId = :userId")
    suspend fun clearDefaultKitchens(userId: Long)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items WHERE kitchenId = :kitchenId ORDER BY category ASC, name ASC")
    fun getInventoryForKitchen(kitchenId: Long): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE kitchenId = :kitchenId")
    suspend fun getInventoryListSync(kitchenId: Long): List<InventoryItemEntity>

    @Query("SELECT * FROM inventory_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Long): InventoryItemEntity?

    @Query("SELECT * FROM inventory_items WHERE kitchenId = :kitchenId AND (name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%') ORDER BY name ASC")
    fun searchInventory(kitchenId: Long, query: String): Flow<List<InventoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: InventoryItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<InventoryItemEntity>): List<Long>

    @Update
    suspend fun updateItem(item: InventoryItemEntity)

    @Delete
    suspend fun deleteItem(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)
}

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes WHERE userId IS NULL OR userId = :userId ORDER BY createdAt DESC")
    fun getAllRecipes(userId: Long): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE userId IS NULL OR userId = :userId ORDER BY createdAt DESC")
    suspend fun getAllRecipesSync(userId: Long): List<RecipeEntity>

    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    suspend fun getRecipeById(id: Long): RecipeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>)

    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)

    @Query("SELECT COUNT(*) FROM recipes WHERE userId IS NULL")
    suspend fun countPresetRecipes(): Int
}

@Dao
interface MealIntakeLogDao {
    @Query("SELECT * FROM meal_intake_logs WHERE userId = :userId AND dateEpochDay = :dateEpochDay ORDER BY loggedAt DESC")
    fun getLogsForDate(userId: Long, dateEpochDay: Long): Flow<List<MealIntakeLogEntity>>

    @Query("SELECT * FROM meal_intake_logs WHERE userId = :userId AND dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay ORDER BY dateEpochDay ASC, loggedAt ASC")
    fun getLogsForDateRange(userId: Long, startEpochDay: Long, endEpochDay: Long): Flow<List<MealIntakeLogEntity>>

    @Query("SELECT * FROM meal_intake_logs WHERE userId = :userId AND dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay ORDER BY dateEpochDay ASC, loggedAt ASC")
    suspend fun getLogsForDateRangeSync(userId: Long, startEpochDay: Long, endEpochDay: Long): List<MealIntakeLogEntity>

    @Query("SELECT * FROM meal_intake_logs WHERE userId = :userId ORDER BY dateEpochDay DESC, loggedAt DESC LIMIT 200")
    fun getAllRecentLogs(userId: Long): Flow<List<MealIntakeLogEntity>>

    @Query("SELECT * FROM meal_intake_logs WHERE userId = :userId ORDER BY dateEpochDay DESC, loggedAt DESC LIMIT 200")
    suspend fun getAllRecentLogsSync(userId: Long): List<MealIntakeLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: MealIntakeLogEntity): Long

    @Query("DELETE FROM meal_intake_logs WHERE id = :logId")
    suspend fun deleteLogById(logId: Long)
}

@Dao
interface IngredientNutritionDao {
    @Query("SELECT * FROM common_ingredients ORDER BY category ASC, name ASC")
    fun getAllIngredients(): Flow<List<com.example.data.model.IngredientNutritionEntity>>

    @Query("SELECT * FROM common_ingredients ORDER BY category ASC, name ASC")
    suspend fun getAllIngredientsSync(): List<com.example.data.model.IngredientNutritionEntity>

    @Query("""
        SELECT * FROM common_ingredients 
        WHERE normalizedName LIKE '%' || :query || '%' 
           OR searchKeywords LIKE '%' || :query || '%' 
           OR name LIKE '%' || :query || '%'
        ORDER BY name ASC
        LIMIT 50
    """)
    fun searchIngredients(query: String): Flow<List<com.example.data.model.IngredientNutritionEntity>>

    @Query("""
        SELECT * FROM common_ingredients 
        WHERE normalizedName LIKE '%' || :query || '%' 
           OR searchKeywords LIKE '%' || :query || '%' 
           OR name LIKE '%' || :query || '%'
        ORDER BY name ASC
        LIMIT 50
    """)
    suspend fun searchIngredientsSync(query: String): List<com.example.data.model.IngredientNutritionEntity>

    @Query("SELECT * FROM common_ingredients WHERE normalizedName = :exactName LIMIT 1")
    suspend fun findByExactName(exactName: String): com.example.data.model.IngredientNutritionEntity?

    @Query("""
        SELECT * FROM common_ingredients 
        WHERE normalizedName LIKE '%' || :query || '%' 
           OR searchKeywords LIKE '%' || :query || '%' 
           OR :query LIKE '%' || normalizedName || '%'
        LIMIT 1
    """)
    suspend fun findBestMatch(query: String): com.example.data.model.IngredientNutritionEntity?

    @Query("SELECT COUNT(*) FROM common_ingredients")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<com.example.data.model.IngredientNutritionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: com.example.data.model.IngredientNutritionEntity): Long
}

@Dao
interface ScheduledMealDao {
    @Query("SELECT * FROM scheduled_meals WHERE kitchenId = :kitchenId AND dateEpochDay >= :fromEpochDay ORDER BY dateEpochDay ASC, mealType ASC")
    fun getScheduledMealsForKitchen(kitchenId: Long, fromEpochDay: Long): Flow<com.example.data.model.ScheduledMealEntity>

    @Query("SELECT * FROM scheduled_meals WHERE kitchenId = :kitchenId AND dateEpochDay >= :fromEpochDay ORDER BY dateEpochDay ASC, mealType ASC")
    fun getScheduledMealsListFlow(kitchenId: Long, fromEpochDay: Long): Flow<List<com.example.data.model.ScheduledMealEntity>>

    @Query("SELECT * FROM scheduled_meals WHERE kitchenId = :kitchenId AND dateEpochDay >= :fromEpochDay ORDER BY dateEpochDay ASC, mealType ASC")
    suspend fun getScheduledMealsSync(kitchenId: Long, fromEpochDay: Long): List<com.example.data.model.ScheduledMealEntity>

    @Query("SELECT * FROM scheduled_meals WHERE userId = :userId AND dateEpochDay >= :fromEpochDay ORDER BY dateEpochDay ASC")
    fun getScheduledMealsForUser(userId: Long, fromEpochDay: Long): Flow<List<com.example.data.model.ScheduledMealEntity>>

    @Query("SELECT * FROM scheduled_meals WHERE kitchenId = :kitchenId AND dateEpochDay = :dateEpochDay ORDER BY mealType ASC, id ASC")
    fun getScheduledMealsForDateFlow(kitchenId: Long, dateEpochDay: Long): Flow<List<com.example.data.model.ScheduledMealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduledMeal(meal: com.example.data.model.ScheduledMealEntity): Long

    @androidx.room.Update
    suspend fun updateScheduledMeal(meal: com.example.data.model.ScheduledMealEntity)

    @Query("UPDATE scheduled_meals SET status = :status WHERE id = :id")
    suspend fun updateScheduledMealStatus(id: Long, status: String)

    @Delete
    suspend fun deleteScheduledMeal(meal: com.example.data.model.ScheduledMealEntity)

    @Query("DELETE FROM scheduled_meals WHERE id = :id")
    suspend fun deleteScheduledMealById(id: Long)
}

