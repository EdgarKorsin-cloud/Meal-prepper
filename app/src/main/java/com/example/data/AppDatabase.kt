package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.IngredientNutritionDao
import com.example.data.dao.InventoryDao
import com.example.data.dao.KitchenDao
import com.example.data.dao.MealIntakeLogDao
import com.example.data.dao.RecipeDao
import com.example.data.dao.ScheduledMealDao
import com.example.data.dao.UserDao
import com.example.data.model.IngredientNutritionEntity
import com.example.data.model.InventoryItemEntity
import com.example.data.model.KitchenEntity
import com.example.data.model.MealIntakeLogEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.ScheduledMealEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserGoalEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        KitchenEntity::class,
        InventoryItemEntity::class,
        RecipeEntity::class,
        MealIntakeLogEntity::class,
        UserGoalEntity::class,
        IngredientNutritionEntity::class,
        ScheduledMealEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun kitchenDao(): KitchenDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun recipeDao(): RecipeDao
    abstract fun mealIntakeLogDao(): MealIntakeLogDao
    abstract fun ingredientNutritionDao(): IngredientNutritionDao
    abstract fun scheduledMealDao(): ScheduledMealDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE inventory_items ADD COLUMN calories INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE inventory_items ADD COLUMN proteinGrams REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE inventory_items ADD COLUMN carbsGrams REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE inventory_items ADD COLUMN fatGrams REAL NOT NULL DEFAULT 0.0")
            }
        }

        fun getDatabase(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meal_prepper_database.db"
                )
                    .addMigrations(MIGRATION_6_7)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Populate preset recipes & common nutrition catalog when database is created
                            INSTANCE?.let { database ->
                                scope.launch(Dispatchers.IO) {
                                    database.recipeDao().insertRecipes(PresetRecipes.list)
                                    database.ingredientNutritionDao().insertAll(CommonIngredientNutritionCatalog.list)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
