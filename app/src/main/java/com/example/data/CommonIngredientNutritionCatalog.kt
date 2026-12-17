package com.example.data

import com.example.data.model.IngredientNutritionEntity

object CommonIngredientNutritionCatalog {

    val list: List<IngredientNutritionEntity> = listOf(
        // ==================== POULTRY & MEAT ====================
        IngredientNutritionEntity(
            name = "Chicken Breast (Cooked, Roasted)",
            normalizedName = "chicken breast",
            category = "Poultry & Meat",
            caloriesPer100g = 165,
            proteinPer100g = 31.0,
            carbsPer100g = 0.0,
            fatPer100g = 3.6,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 140.0,
            searchKeywords = "chicken, chicken breast, cooked chicken, baked chicken, poultry, lean protein, pollo, pechuga, pechuga de pollo, pollo cocido, pollo asado"
        ),
        IngredientNutritionEntity(
            name = "Chicken Breast (Raw)",
            normalizedName = "chicken breast raw",
            category = "Poultry & Meat",
            caloriesPer100g = 120,
            proteinPer100g = 22.5,
            carbsPer100g = 0.0,
            fatPer100g = 2.6,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 172.0, // 1 medium breast
            searchKeywords = "raw chicken, poultry, white meat, raw breast, pollo crudo, pechuga cruda"
        ),
        IngredientNutritionEntity(
            name = "Chicken Thigh (Skinless, Cooked)",
            normalizedName = "chicken thigh",
            category = "Poultry & Meat",
            caloriesPer100g = 209,
            proteinPer100g = 26.0,
            carbsPer100g = 0.0,
            fatPer100g = 10.9,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 110.0,
            searchKeywords = "chicken thigh, dark meat, poultry, muslo de pollo, muslos de pollo"
        ),
        IngredientNutritionEntity(
            name = "Ground Turkey (93/7 Lean)",
            normalizedName = "ground turkey",
            category = "Poultry & Meat",
            caloriesPer100g = 150,
            proteinPer100g = 20.0,
            carbsPer100g = 0.0,
            fatPer100g = 8.0,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 112.0, // 4 oz serving
            searchKeywords = "turkey, ground turkey, lean turkey, poultry, pavo, pavo molido, carne de pavo molida"
        ),
        IngredientNutritionEntity(
            name = "Lean Ground Beef (90/10)",
            normalizedName = "ground beef",
            category = "Poultry & Meat",
            caloriesPer100g = 176,
            proteinPer100g = 20.0,
            carbsPer100g = 0.0,
            fatPer100g = 10.0,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 112.0,
            searchKeywords = "beef, ground beef, minced beef, burger, red meat, carne molida, carne de res, picadillo, res"
        ),
        IngredientNutritionEntity(
            name = "Flank Steak (Lean, Cooked)",
            normalizedName = "flank steak",
            category = "Poultry & Meat",
            caloriesPer100g = 192,
            proteinPer100g = 28.0,
            carbsPer100g = 0.0,
            fatPer100g = 8.2,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 150.0,
            searchKeywords = "steak, flank steak, beef, sirloin, red meat, carne asada, falda de res, bife, bistec"
        ),
        IngredientNutritionEntity(
            name = "Pork Tenderloin (Cooked)",
            normalizedName = "pork tenderloin",
            category = "Poultry & Meat",
            caloriesPer100g = 143,
            proteinPer100g = 26.0,
            carbsPer100g = 0.0,
            fatPer100g = 3.5,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 120.0,
            searchKeywords = "pork, pork tenderloin, lean pork, pork loin, cerdo, lomo de cerdo, carne de puerco, chancho"
        ),
        IngredientNutritionEntity(
            name = "Turkey Bacon",
            normalizedName = "turkey bacon",
            category = "Poultry & Meat",
            caloriesPer100g = 368,
            proteinPer100g = 30.0,
            carbsPer100g = 3.0,
            fatPer100g = 26.0,
            fiberPer100g = 0.0,
            defaultUnit = "unit",
            gramsPerUnit = 15.0, // 1 strip
            searchKeywords = "bacon, turkey bacon, breakfast meat"
        ),

        // ==================== FISH & SEAFOOD ====================
        IngredientNutritionEntity(
            name = "Atlantic Salmon (Cooked)",
            normalizedName = "salmon",
            category = "Fish & Seafood",
            caloriesPer100g = 206,
            proteinPer100g = 22.0,
            carbsPer100g = 0.0,
            fatPer100g = 12.3,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 150.0, // 1 fillet
            searchKeywords = "salmon, salmon fillet, fish, seafood, omega 3, salmón, salmon, filete de salmón, pescado"
        ),
        IngredientNutritionEntity(
            name = "Canned Tuna (in Water)",
            normalizedName = "tuna",
            category = "Fish & Seafood",
            caloriesPer100g = 116,
            proteinPer100g = 26.0,
            carbsPer100g = 0.0,
            fatPer100g = 0.8,
            fiberPer100g = 0.0,
            defaultUnit = "unit",
            gramsPerUnit = 142.0, // 1 can drained
            searchKeywords = "tuna, canned tuna, albacore, fish, seafood, lean protein, atún, atun, atún en lata, pescado"
        ),
        IngredientNutritionEntity(
            name = "Shrimp (Cooked)",
            normalizedName = "shrimp",
            category = "Fish & Seafood",
            caloriesPer100g = 99,
            proteinPer100g = 24.0,
            carbsPer100g = 0.2,
            fatPer100g = 0.3,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 12.0, // 1 large shrimp
            searchKeywords = "shrimp, prawns, shellfish, seafood, camarón, camaron, camarones, mariscos"
        ),
        IngredientNutritionEntity(
            name = "Cod (Pacific, Cooked)",
            normalizedName = "cod",
            category = "Fish & Seafood",
            caloriesPer100g = 105,
            proteinPer100g = 23.0,
            carbsPer100g = 0.0,
            fatPer100g = 0.9,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 150.0,
            searchKeywords = "cod, white fish, seafood, lean fish, bacalao, pescado blanco"
        ),
        IngredientNutritionEntity(
            name = "Tilapia (Cooked)",
            normalizedName = "tilapia",
            category = "Fish & Seafood",
            caloriesPer100g = 128,
            proteinPer100g = 26.0,
            carbsPer100g = 0.0,
            fatPer100g = 2.7,
            fiberPer100g = 0.0,
            defaultUnit = "g",
            gramsPerUnit = 130.0,
            searchKeywords = "tilapia, white fish, fish, seafood, mojarra, pescado"
        ),

        // ==================== EGGS & DAIRY ====================
        IngredientNutritionEntity(
            name = "Large Egg (Whole)",
            normalizedName = "egg",
            category = "Eggs & Dairy",
            caloriesPer100g = 143,
            proteinPer100g = 12.6,
            carbsPer100g = 0.7,
            fatPer100g = 9.5,
            fiberPer100g = 0.0,
            defaultUnit = "unit",
            gramsPerUnit = 50.0, // 1 large egg = ~72 cal, 6.3g protein
            searchKeywords = "egg, eggs, whole egg, boiled egg, fried egg, breakfast, huevo, huevos, blanquillo"
        ),
        IngredientNutritionEntity(
            name = "Egg Whites (Liquid or Raw)",
            normalizedName = "egg whites",
            category = "Eggs & Dairy",
            caloriesPer100g = 52,
            proteinPer100g = 10.9,
            carbsPer100g = 0.7,
            fatPer100g = 0.2,
            fiberPer100g = 0.0,
            defaultUnit = "cups",
            gramsPerUnit = 243.0,
            searchKeywords = "egg white, whites, liquid egg whites, pure protein, clara de huevo, claras de huevo, claras"
        ),
        IngredientNutritionEntity(
            name = "Greek Yogurt (Nonfat, Plain)",
            normalizedName = "greek yogurt",
            category = "Eggs & Dairy",
            caloriesPer100g = 59,
            proteinPer100g = 10.0,
            carbsPer100g = 3.6,
            fatPer100g = 0.4,
            fiberPer100g = 0.0,
            defaultUnit = "cup",
            gramsPerUnit = 170.0, // standard container
            searchKeywords = "greek yogurt, yogurt, nonfat yogurt, plain yogurt, dairy, yogur griego, yogurt griego, yogur"
        ),
        IngredientNutritionEntity(
            name = "Cottage Cheese (Low Fat 2%)",
            normalizedName = "cottage cheese",
            category = "Eggs & Dairy",
            caloriesPer100g = 81,
            proteinPer100g = 11.0,
            carbsPer100g = 4.3,
            fatPer100g = 2.3,
            fiberPer100g = 0.0,
            defaultUnit = "cup",
            gramsPerUnit = 226.0,
            searchKeywords = "cottage cheese, curd, casein, low fat dairy"
        ),
        IngredientNutritionEntity(
            name = "Whole Milk (Cow's)",
            normalizedName = "milk",
            category = "Eggs & Dairy",
            caloriesPer100g = 61,
            proteinPer100g = 3.2,
            carbsPer100g = 4.8,
            fatPer100g = 3.3,
            fiberPer100g = 0.0,
            defaultUnit = "cup",
            gramsPerUnit = 244.0,
            searchKeywords = "milk, whole milk, cow milk, dairy"
        ),
        IngredientNutritionEntity(
            name = "Skim Milk (Nonfat)",
            normalizedName = "skim milk",
            category = "Eggs & Dairy",
            caloriesPer100g = 34,
            proteinPer100g = 3.4,
            carbsPer100g = 5.0,
            fatPer100g = 0.1,
            fiberPer100g = 0.0,
            defaultUnit = "cup",
            gramsPerUnit = 245.0,
            searchKeywords = "skim milk, nonfat milk, dairy"
        ),
        IngredientNutritionEntity(
            name = "Unsweetened Almond Milk",
            normalizedName = "almond milk",
            category = "Eggs & Dairy",
            caloriesPer100g = 15,
            proteinPer100g = 0.6,
            carbsPer100g = 0.3,
            fatPer100g = 1.2,
            fiberPer100g = 0.2,
            defaultUnit = "cup",
            gramsPerUnit = 240.0,
            searchKeywords = "almond milk, nut milk, plant milk, dairy free"
        ),
        IngredientNutritionEntity(
            name = "Oat Milk (Unsweetened)",
            normalizedName = "oat milk",
            category = "Eggs & Dairy",
            caloriesPer100g = 45,
            proteinPer100g = 1.0,
            carbsPer100g = 6.5,
            fatPer100g = 1.5,
            fiberPer100g = 0.8,
            defaultUnit = "cup",
            gramsPerUnit = 240.0,
            searchKeywords = "oat milk, oatmilk, plant milk, vegan milk"
        ),
        IngredientNutritionEntity(
            name = "Cheddar Cheese (Shredded)",
            normalizedName = "cheddar cheese",
            category = "Eggs & Dairy",
            caloriesPer100g = 403,
            proteinPer100g = 25.0,
            carbsPer100g = 1.3,
            fatPer100g = 33.0,
            fiberPer100g = 0.0,
            defaultUnit = "oz",
            gramsPerUnit = 28.35,
            searchKeywords = "cheese, cheddar, cheddar cheese, dairy"
        ),
        IngredientNutritionEntity(
            name = "Part-Skim Mozzarella",
            normalizedName = "mozzarella",
            category = "Eggs & Dairy",
            caloriesPer100g = 254,
            proteinPer100g = 24.0,
            carbsPer100g = 2.8,
            fatPer100g = 16.0,
            fiberPer100g = 0.0,
            defaultUnit = "oz",
            gramsPerUnit = 28.35,
            searchKeywords = "mozzarella, cheese, pizza cheese, string cheese"
        ),
        IngredientNutritionEntity(
            name = "Parmesan Cheese (Grated)",
            normalizedName = "parmesan",
            category = "Eggs & Dairy",
            caloriesPer100g = 431,
            proteinPer100g = 38.0,
            carbsPer100g = 4.1,
            fatPer100g = 29.0,
            fiberPer100g = 0.0,
            defaultUnit = "tbsp",
            gramsPerUnit = 10.0,
            searchKeywords = "parmesan, parmigiano, cheese, hard cheese"
        ),

        // ==================== GRAINS & STARCHES ====================
        IngredientNutritionEntity(
            name = "Brown Rice (Cooked)",
            normalizedName = "brown rice",
            category = "Grains & Starches",
            caloriesPer100g = 112,
            proteinPer100g = 2.6,
            carbsPer100g = 23.5,
            fatPer100g = 0.9,
            fiberPer100g = 1.8,
            defaultUnit = "cup",
            gramsPerUnit = 195.0,
            searchKeywords = "brown rice, rice, whole grains, cooked rice, arroz integral, arroz"
        ),
        IngredientNutritionEntity(
            name = "White Rice (Jasmine / Basmati, Cooked)",
            normalizedName = "white rice",
            category = "Grains & Starches",
            caloriesPer100g = 130,
            proteinPer100g = 2.7,
            carbsPer100g = 28.2,
            fatPer100g = 0.3,
            fiberPer100g = 0.4,
            defaultUnit = "cup",
            gramsPerUnit = 158.0,
            searchKeywords = "white rice, rice, jasmine rice, basmati rice, steamed rice, arroz, arroz blanco, arroz jazmin, arroz basmati"
        ),
        IngredientNutritionEntity(
            name = "Rolled Oats (Dry)",
            normalizedName = "oats",
            category = "Grains & Starches",
            caloriesPer100g = 379,
            proteinPer100g = 13.2,
            carbsPer100g = 67.7,
            fatPer100g = 6.5,
            fiberPer100g = 10.1,
            defaultUnit = "cup",
            gramsPerUnit = 80.0, // 1/2 cup = 40g ~ 150 cal
            searchKeywords = "oats, oatmeal, rolled oats, quick oats, porridge, avena, hojuelas de avena, avena en hojuelas"
        ),
        IngredientNutritionEntity(
            name = "Quinoa (Cooked)",
            normalizedName = "quinoa",
            category = "Grains & Starches",
            caloriesPer100g = 120,
            proteinPer100g = 4.4,
            carbsPer100g = 21.3,
            fatPer100g = 1.9,
            fiberPer100g = 2.8,
            defaultUnit = "cup",
            gramsPerUnit = 185.0,
            searchKeywords = "quinoa, ancient grains, cooked quinoa, quinua"
        ),
        IngredientNutritionEntity(
            name = "Sweet Potato (Baked with skin)",
            normalizedName = "sweet potato",
            category = "Grains & Starches",
            caloriesPer100g = 90,
            proteinPer100g = 2.0,
            carbsPer100g = 20.7,
            fatPer100g = 0.1,
            fiberPer100g = 3.3,
            defaultUnit = "unit",
            gramsPerUnit = 130.0, // medium sweet potato
            searchKeywords = "sweet potato, yam, baked sweet potato, tubers, camote, batata, boniato, papa dulce"
        ),
        IngredientNutritionEntity(
            name = "Russet Potato (Boiled / Baked)",
            normalizedName = "potato",
            category = "Grains & Starches",
            caloriesPer100g = 87,
            proteinPer100g = 1.9,
            carbsPer100g = 20.1,
            fatPer100g = 0.1,
            fiberPer100g = 1.8,
            defaultUnit = "unit",
            gramsPerUnit = 173.0,
            searchKeywords = "potato, potatoes, russet, baked potato, starch, papa, patata, papas, patatas"
        ),
        IngredientNutritionEntity(
            name = "Whole Wheat Pasta (Cooked)",
            normalizedName = "whole wheat pasta",
            category = "Grains & Starches",
            caloriesPer100g = 149,
            proteinPer100g = 6.0,
            carbsPer100g = 30.0,
            fatPer100g = 0.9,
            fiberPer100g = 4.5,
            defaultUnit = "cup",
            gramsPerUnit = 140.0,
            searchKeywords = "whole wheat pasta, pasta, noodles, spaghetti, penne, pasta integral, fideos integrales, espagueti integral"
        ),
        IngredientNutritionEntity(
            name = "Enriched Pasta / Noodles (Cooked)",
            normalizedName = "pasta",
            category = "Grains & Starches",
            caloriesPer100g = 158,
            proteinPer100g = 5.8,
            carbsPer100g = 31.0,
            fatPer100g = 0.9,
            fiberPer100g = 1.8,
            defaultUnit = "cup",
            gramsPerUnit = 140.0,
            searchKeywords = "pasta, noodles, spaghetti, macaroni, fettuccine, fideos, espagueti, macarrones"
        ),
        IngredientNutritionEntity(
            name = "100% Whole Wheat Bread",
            normalizedName = "bread",
            category = "Grains & Starches",
            caloriesPer100g = 247,
            proteinPer100g = 13.0,
            carbsPer100g = 41.0,
            fatPer100g = 3.4,
            fiberPer100g = 7.0,
            defaultUnit = "unit",
            gramsPerUnit = 38.0, // 1 slice
            searchKeywords = "bread, whole wheat bread, toast, slice bread, sandwich, pan, pan integral, pan tostado, tostada"
        ),
        IngredientNutritionEntity(
            name = "Sourdough Bread",
            normalizedName = "sourdough bread",
            category = "Grains & Starches",
            caloriesPer100g = 260,
            proteinPer100g = 9.0,
            carbsPer100g = 51.0,
            fatPer100g = 1.5,
            fiberPer100g = 2.4,
            defaultUnit = "unit",
            gramsPerUnit = 50.0,
            searchKeywords = "sourdough, artisan bread, bread slice, pan de masa madre, pan artesanal"
        ),
        IngredientNutritionEntity(
            name = "Corn Tortilla",
            normalizedName = "corn tortilla",
            category = "Grains & Starches",
            caloriesPer100g = 218,
            proteinPer100g = 5.7,
            carbsPer100g = 45.0,
            fatPer100g = 2.8,
            fiberPer100g = 6.3,
            defaultUnit = "unit",
            gramsPerUnit = 28.0, // ~60 cal per tortilla
            searchKeywords = "tortilla, corn tortilla, taco shell, wraps, tortilla de maiz, tortillas"
        ),
        IngredientNutritionEntity(
            name = "Whole Wheat Flour Tortilla",
            normalizedName = "tortilla",
            category = "Grains & Starches",
            caloriesPer100g = 310,
            proteinPer100g = 8.5,
            carbsPer100g = 50.0,
            fatPer100g = 8.0,
            fiberPer100g = 6.0,
            defaultUnit = "unit",
            gramsPerUnit = 45.0,
            searchKeywords = "tortilla, flour tortilla, wrap, burrito, tortilla de harina, wraps"
        ),

        // ==================== VEGETABLES & GREENS ====================
        IngredientNutritionEntity(
            name = "Broccoli (Florets, Fresh)",
            normalizedName = "broccoli",
            category = "Vegetables & Greens",
            caloriesPer100g = 34,
            proteinPer100g = 2.8,
            carbsPer100g = 6.6,
            fatPer100g = 0.4,
            fiberPer100g = 2.6,
            defaultUnit = "cup",
            gramsPerUnit = 91.0,
            searchKeywords = "broccoli, florets, green veg, cruciferous, steamed broccoli, brócoli, brocoli"
        ),
        IngredientNutritionEntity(
            name = "Baby Spinach (Raw)",
            normalizedName = "spinach",
            category = "Vegetables & Greens",
            caloriesPer100g = 23,
            proteinPer100g = 2.9,
            carbsPer100g = 3.6,
            fatPer100g = 0.4,
            fiberPer100g = 2.2,
            defaultUnit = "cup",
            gramsPerUnit = 30.0,
            searchKeywords = "spinach, baby spinach, leafy greens, salad, espinaca, espinacas, hojas verdes"
        ),
        IngredientNutritionEntity(
            name = "Kale (Raw)",
            normalizedName = "kale",
            category = "Vegetables & Greens",
            caloriesPer100g = 49,
            proteinPer100g = 4.3,
            carbsPer100g = 8.8,
            fatPer100g = 0.9,
            fiberPer100g = 3.6,
            defaultUnit = "cup",
            gramsPerUnit = 67.0,
            searchKeywords = "kale, leafy greens, superfood, col rizada, kale"
        ),
        IngredientNutritionEntity(
            name = "Asparagus (Spears, Fresh)",
            normalizedName = "asparagus",
            category = "Vegetables & Greens",
            caloriesPer100g = 20,
            proteinPer100g = 2.2,
            carbsPer100g = 3.9,
            fatPer100g = 0.1,
            fiberPer100g = 2.1,
            defaultUnit = "unit",
            gramsPerUnit = 16.0, // 1 spear
            searchKeywords = "asparagus, spears, green vegetables, espárrago, esparrago, espárragos, esparragos"
        ),
        IngredientNutritionEntity(
            name = "Zucchini (Fresh)",
            normalizedName = "zucchini",
            category = "Vegetables & Greens",
            caloriesPer100g = 17,
            proteinPer100g = 1.2,
            carbsPer100g = 3.1,
            fatPer100g = 0.3,
            fiberPer100g = 1.0,
            defaultUnit = "unit",
            gramsPerUnit = 196.0,
            searchKeywords = "zucchini, courgette, squash, calabacín, calabacin, calabacita, zapallito, zuchini"
        ),
        IngredientNutritionEntity(
            name = "Bell Pepper (Red / Green / Yellow)",
            normalizedName = "bell pepper",
            category = "Vegetables & Greens",
            caloriesPer100g = 31,
            proteinPer100g = 1.0,
            carbsPer100g = 6.0,
            fatPer100g = 0.3,
            fiberPer100g = 2.1,
            defaultUnit = "unit",
            gramsPerUnit = 150.0,
            searchKeywords = "bell pepper, capsicum, sweet pepper, paprika, pimiento, pimentón, pimenton, chile dulce, morrón, morron"
        ),
        IngredientNutritionEntity(
            name = "Carrots (Raw)",
            normalizedName = "carrots",
            category = "Vegetables & Greens",
            caloriesPer100g = 41,
            proteinPer100g = 0.9,
            carbsPer100g = 9.6,
            fatPer100g = 0.2,
            fiberPer100g = 2.8,
            defaultUnit = "unit",
            gramsPerUnit = 61.0, // 1 medium carrot
            searchKeywords = "carrot, carrots, root vegetable, zanahoria, zanahorias"
        ),
        IngredientNutritionEntity(
            name = "Green Beans (Fresh)",
            normalizedName = "green beans",
            category = "Vegetables & Greens",
            caloriesPer100g = 31,
            proteinPer100g = 1.8,
            carbsPer100g = 7.0,
            fatPer100g = 0.2,
            fiberPer100g = 2.7,
            defaultUnit = "cup",
            gramsPerUnit = 100.0,
            searchKeywords = "green beans, string beans, snap beans, ejotes, judías verdes, habichuelas, chauchas"
        ),
        IngredientNutritionEntity(
            name = "Cauliflower (Florets)",
            normalizedName = "cauliflower",
            category = "Vegetables & Greens",
            caloriesPer100g = 25,
            proteinPer100g = 1.9,
            carbsPer100g = 5.0,
            fatPer100g = 0.3,
            fiberPer100g = 2.0,
            defaultUnit = "cup",
            gramsPerUnit = 107.0,
            searchKeywords = "cauliflower, cauliflower rice, white veg, coliflor"
        ),
        IngredientNutritionEntity(
            name = "White / Cremini Mushrooms",
            normalizedName = "mushrooms",
            category = "Vegetables & Greens",
            caloriesPer100g = 22,
            proteinPer100g = 3.1,
            carbsPer100g = 3.3,
            fatPer100g = 0.3,
            fiberPer100g = 1.0,
            defaultUnit = "cup",
            gramsPerUnit = 70.0,
            searchKeywords = "mushrooms, champignon, cremini, portobello, champiñones, champinones, hongos, setas"
        ),
        IngredientNutritionEntity(
            name = "Yellow / Red Onion",
            normalizedName = "onion",
            category = "Vegetables & Greens",
            caloriesPer100g = 40,
            proteinPer100g = 1.1,
            carbsPer100g = 9.3,
            fatPer100g = 0.1,
            fiberPer100g = 1.7,
            defaultUnit = "unit",
            gramsPerUnit = 110.0,
            searchKeywords = "onion, red onion, white onion, diced onion, allium, cebolla, cebolla blanca, cebolla morada, cebolla roja"
        ),
        IngredientNutritionEntity(
            name = "Garlic Clove",
            normalizedName = "garlic",
            category = "Vegetables & Greens",
            caloriesPer100g = 149,
            proteinPer100g = 6.4,
            carbsPer100g = 33.1,
            fatPer100g = 0.5,
            fiberPer100g = 2.1,
            defaultUnit = "unit",
            gramsPerUnit = 5.0, // 1 clove
            searchKeywords = "garlic, garlic cloves, minced garlic, allium, ajo, dientes de ajo, ajo picado"
        ),
        IngredientNutritionEntity(
            name = "Cucumber (with peel)",
            normalizedName = "cucumber",
            category = "Vegetables & Greens",
            caloriesPer100g = 15,
            proteinPer100g = 0.7,
            carbsPer100g = 3.6,
            fatPer100g = 0.1,
            fiberPer100g = 0.5,
            defaultUnit = "unit",
            gramsPerUnit = 300.0,
            searchKeywords = "cucumber, salad, pickles, pepino, pepinos"
        ),
        IngredientNutritionEntity(
            name = "Roma / Cherry Tomatoes",
            normalizedName = "tomatoes",
            category = "Vegetables & Greens",
            caloriesPer100g = 18,
            proteinPer100g = 0.9,
            carbsPer100g = 3.9,
            fatPer100g = 0.2,
            fiberPer100g = 1.2,
            defaultUnit = "unit",
            gramsPerUnit = 62.0, // 1 plum tomato
            searchKeywords = "tomato, tomatoes, cherry tomatoes, roma tomato, tomate, tomates, jitomate, jitomates"
        ),

        // ==================== FRUITS & BERRIES ====================
        IngredientNutritionEntity(
            name = "Hass Avocado",
            normalizedName = "avocado",
            category = "Fruits",
            caloriesPer100g = 160,
            proteinPer100g = 2.0,
            carbsPer100g = 8.5,
            fatPer100g = 14.7,
            fiberPer100g = 6.7,
            defaultUnit = "unit",
            gramsPerUnit = 150.0, // 1 medium avocado ~ 240 cal
            searchKeywords = "avocado, hass avocado, healthy fats, guacamole, aguacate, palta, palta hass, aguacate hass"
        ),
        IngredientNutritionEntity(
            name = "Banana (Medium)",
            normalizedName = "banana",
            category = "Fruits",
            caloriesPer100g = 89,
            proteinPer100g = 1.1,
            carbsPer100g = 22.8,
            fatPer100g = 0.3,
            fiberPer100g = 2.6,
            defaultUnit = "unit",
            gramsPerUnit = 118.0, // 1 banana ~ 105 cal
            searchKeywords = "banana, bananas, fruit, potassium, plátano, platano, banano, banana, guineo"
        ),
        IngredientNutritionEntity(
            name = "Fresh Blueberries",
            normalizedName = "blueberries",
            category = "Fruits",
            caloriesPer100g = 57,
            proteinPer100g = 0.7,
            carbsPer100g = 14.5,
            fatPer100g = 0.3,
            fiberPer100g = 2.4,
            defaultUnit = "cup",
            gramsPerUnit = 148.0,
            searchKeywords = "blueberries, berries, antioxidants, fruit, arándanos, arandanos, moras azules"
        ),
        IngredientNutritionEntity(
            name = "Fresh Strawberries",
            normalizedName = "strawberries",
            category = "Fruits",
            caloriesPer100g = 32,
            proteinPer100g = 0.7,
            carbsPer100g = 7.7,
            fatPer100g = 0.3,
            fiberPer100g = 2.0,
            defaultUnit = "cup",
            gramsPerUnit = 152.0,
            searchKeywords = "strawberries, berries, fruit, vitamin c, fresas, frutillas"
        ),
        IngredientNutritionEntity(
            name = "Honeycrisp / Gala Apple",
            normalizedName = "apple",
            category = "Fruits",
            caloriesPer100g = 52,
            proteinPer100g = 0.3,
            carbsPer100g = 13.8,
            fatPer100g = 0.2,
            fiberPer100g = 2.4,
            defaultUnit = "unit",
            gramsPerUnit = 182.0, // 1 medium apple ~ 95 cal
            searchKeywords = "apple, apples, honeycrisp, gala, fruit, manzana, manzanas"
        ),

        // ==================== HEALTHY FATS, OILS, NUTS & SEEDS ====================
        IngredientNutritionEntity(
            name = "Extra Virgin Olive Oil",
            normalizedName = "olive oil",
            category = "Healthy Fats & Oils",
            caloriesPer100g = 884,
            proteinPer100g = 0.0,
            carbsPer100g = 0.0,
            fatPer100g = 100.0,
            fiberPer100g = 0.0,
            defaultUnit = "tbsp",
            gramsPerUnit = 14.0, // 1 tbsp ~ 124 cal
            searchKeywords = "olive oil, evoo, cooking oil, oil, healthy fat, aceite de oliva, aceite de oliva extra virgen, aceite"
        ),
        IngredientNutritionEntity(
            name = "Avocado Oil",
            normalizedName = "avocado oil",
            category = "Healthy Fats & Oils",
            caloriesPer100g = 884,
            proteinPer100g = 0.0,
            carbsPer100g = 0.0,
            fatPer100g = 100.0,
            fiberPer100g = 0.0,
            defaultUnit = "tbsp",
            gramsPerUnit = 14.0,
            searchKeywords = "avocado oil, cooking oil, oil, aceite de aguacate, aceite de palta"
        ),
        IngredientNutritionEntity(
            name = "Creamy Peanut Butter (Natural)",
            normalizedName = "peanut butter",
            category = "Healthy Fats & Oils",
            caloriesPer100g = 588,
            proteinPer100g = 25.1,
            carbsPer100g = 20.0,
            fatPer100g = 50.4,
            fiberPer100g = 6.0,
            defaultUnit = "tbsp",
            gramsPerUnit = 16.0, // 1 tbsp ~ 94 cal
            searchKeywords = "peanut butter, pb, nut butter, spreads, mantequilla de maní, crema de cacahuate, maní, cacahuate"
        ),
        IngredientNutritionEntity(
            name = "Almond Butter",
            normalizedName = "almond butter",
            category = "Healthy Fats & Oils",
            caloriesPer100g = 614,
            proteinPer100g = 21.0,
            carbsPer100g = 18.8,
            fatPer100g = 55.5,
            fiberPer100g = 10.3,
            defaultUnit = "tbsp",
            gramsPerUnit = 16.0,
            searchKeywords = "almond butter, nut butter, spreads, mantequilla de almendras, crema de almendras"
        ),
        IngredientNutritionEntity(
            name = "Raw Almonds",
            normalizedName = "almonds",
            category = "Nuts & Seeds",
            caloriesPer100g = 579,
            proteinPer100g = 21.2,
            carbsPer100g = 21.6,
            fatPer100g = 49.9,
            fiberPer100g = 12.5,
            defaultUnit = "oz",
            gramsPerUnit = 28.35, // 1 oz ~ 164 cal
            searchKeywords = "almonds, nuts, raw almonds, snacks, almendras, almendra"
        ),
        IngredientNutritionEntity(
            name = "Walnut Halves",
            normalizedName = "walnuts",
            category = "Nuts & Seeds",
            caloriesPer100g = 654,
            proteinPer100g = 15.2,
            carbsPer100g = 13.7,
            fatPer100g = 65.2,
            fiberPer100g = 6.7,
            defaultUnit = "oz",
            gramsPerUnit = 28.35,
            searchKeywords = "walnuts, nuts, omega 3, nueces, nuez"
        ),
        IngredientNutritionEntity(
            name = "Chia Seeds",
            normalizedName = "chia seeds",
            category = "Nuts & Seeds",
            caloriesPer100g = 486,
            proteinPer100g = 16.5,
            carbsPer100g = 42.1,
            fatPer100g = 30.7,
            fiberPer100g = 34.4,
            defaultUnit = "tbsp",
            gramsPerUnit = 12.0,
            searchKeywords = "chia seeds, chia, superfood, fiber, semillas de chía, chia"
        ),
        IngredientNutritionEntity(
            name = "Ground Flaxseed",
            normalizedName = "flaxseed",
            category = "Nuts & Seeds",
            caloriesPer100g = 534,
            proteinPer100g = 18.3,
            carbsPer100g = 28.9,
            fatPer100g = 42.2,
            fiberPer100g = 27.3,
            defaultUnit = "tbsp",
            gramsPerUnit = 7.0,
            searchKeywords = "flaxseed, flax meal, seeds, omega 3, linaza, linaza molida"
        ),

        // ==================== BEANS, LEGUMES & VEGETARIAN PROTEINS ====================
        IngredientNutritionEntity(
            name = "Firm Tofu (Soybean Curd)",
            normalizedName = "tofu",
            category = "Beans & Legumes",
            caloriesPer100g = 83,
            proteinPer100g = 10.0,
            carbsPer100g = 2.0,
            fatPer100g = 5.0,
            fiberPer100g = 1.0,
            defaultUnit = "g",
            gramsPerUnit = 100.0,
            searchKeywords = "tofu, firm tofu, soybean curd, vegan protein, plant based, queso de soya"
        ),
        IngredientNutritionEntity(
            name = "Cooked Black Beans",
            normalizedName = "black beans",
            category = "Beans & Legumes",
            caloriesPer100g = 132,
            proteinPer100g = 8.9,
            carbsPer100g = 23.7,
            fatPer100g = 0.5,
            fiberPer100g = 8.7,
            defaultUnit = "cup",
            gramsPerUnit = 172.0,
            searchKeywords = "black beans, beans, legumes, frijoles, frijoles negros, caraotas, caraotas negras, porotos negros, alubias negras"
        ),
        IngredientNutritionEntity(
            name = "Chickpeas / Garbanzo Beans (Cooked)",
            normalizedName = "chickpeas",
            category = "Beans & Legumes",
            caloriesPer100g = 164,
            proteinPer100g = 8.9,
            carbsPer100g = 27.4,
            fatPer100g = 2.6,
            fiberPer100g = 7.6,
            defaultUnit = "cup",
            gramsPerUnit = 164.0,
            searchKeywords = "chickpeas, garbanzo beans, hummus, legumes, garbanzos, garbanzo"
        ),
        IngredientNutritionEntity(
            name = "Brown Lentils (Cooked)",
            normalizedName = "lentils",
            category = "Beans & Legumes",
            caloriesPer100g = 116,
            proteinPer100g = 9.0,
            carbsPer100g = 20.1,
            fatPer100g = 0.4,
            fiberPer100g = 7.9,
            defaultUnit = "cup",
            gramsPerUnit = 198.0,
            searchKeywords = "lentils, brown lentils, red lentils, legumes, lentejas, lenteja"
        ),
        IngredientNutritionEntity(
            name = "Edamame (Shelled, Cooked)",
            normalizedName = "edamame",
            category = "Beans & Legumes",
            caloriesPer100g = 122,
            proteinPer100g = 11.9,
            carbsPer100g = 8.9,
            fatPer100g = 5.2,
            fiberPer100g = 5.2,
            defaultUnit = "cup",
            gramsPerUnit = 155.0,
            searchKeywords = "edamame, soybeans, green soybeans, legumes, soya verde"
        ),

        // ==================== PANTRY, SWEETENERS & SUPPLEMENTS ====================
        IngredientNutritionEntity(
            name = "Whey Protein Isolate Powder (Vanilla/Choc)",
            normalizedName = "protein powder",
            category = "Pantry & Condiments",
            caloriesPer100g = 370,
            proteinPer100g = 82.0,
            carbsPer100g = 5.0,
            fatPer100g = 2.0,
            fiberPer100g = 1.0,
            defaultUnit = "unit",
            gramsPerUnit = 30.0, // 1 scoop = ~110 cal, 25g protein
            searchKeywords = "protein powder, whey protein, whey isolate, protein shake, proteína en polvo, proteina, proteína whey, batido de proteínas"
        ),
        IngredientNutritionEntity(
            name = "Pure Honey",
            normalizedName = "honey",
            category = "Pantry & Condiments",
            caloriesPer100g = 304,
            proteinPer100g = 0.3,
            carbsPer100g = 82.4,
            fatPer100g = 0.0,
            fiberPer100g = 0.2,
            defaultUnit = "tbsp",
            gramsPerUnit = 21.0, // 1 tbsp ~ 64 cal
            searchKeywords = "honey, sweetener, pure honey, raw honey"
        ),
        IngredientNutritionEntity(
            name = "Pure Maple Syrup",
            normalizedName = "maple syrup",
            category = "Pantry & Condiments",
            caloriesPer100g = 260,
            proteinPer100g = 0.0,
            carbsPer100g = 67.0,
            fatPer100g = 0.1,
            fiberPer100g = 0.0,
            defaultUnit = "tbsp",
            gramsPerUnit = 20.0, // 1 tbsp ~ 52 cal
            searchKeywords = "maple syrup, pancake syrup, sweetener"
        ),
        IngredientNutritionEntity(
            name = "Soy Sauce (Tamari / Shoyu)",
            normalizedName = "soy sauce",
            category = "Pantry & Condiments",
            caloriesPer100g = 53,
            proteinPer100g = 8.1,
            carbsPer100g = 4.9,
            fatPer100g = 0.6,
            fiberPer100g = 0.8,
            defaultUnit = "tbsp",
            gramsPerUnit = 16.0,
            searchKeywords = "soy sauce, shoyu, tamari, seasoning, condiment"
        ),
        IngredientNutritionEntity(
            name = "Tomato Sauce / Marinara",
            normalizedName = "marinara",
            category = "Pantry & Condiments",
            caloriesPer100g = 48,
            proteinPer100g = 1.6,
            carbsPer100g = 8.0,
            fatPer100g = 1.4,
            fiberPer100g = 1.9,
            defaultUnit = "cup",
            gramsPerUnit = 250.0,
            searchKeywords = "tomato sauce, marinara, pasta sauce"
        )
    )

    fun search(query: String, limit: Int = 10): List<IngredientNutritionEntity> {
        val q = query.lowercase().trim()
        if (q.isBlank()) return emptyList()
        return list.filter { item ->
            item.normalizedName.contains(q) ||
            item.name.lowercase().contains(q) ||
            item.searchKeywords.lowercase().contains(q)
        }.take(limit)
    }
}

