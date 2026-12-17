package com.example.data

import com.example.data.model.RecipeEntity
import org.json.JSONArray
import org.json.JSONObject

object PresetRecipes {

    private fun buildIngredientsJson(items: List<Triple<String, Double, String>>): String {
        val array = JSONArray()
        for (item in items) {
            val obj = JSONObject()
            obj.put("name", item.first)
            obj.put("amount", item.second)
            obj.put("unit", item.third)
            array.put(obj)
        }
        return array.toString()
    }

    private fun buildStepsJson(steps: List<String>): String {
        val array = JSONArray()
        for (s in steps) {
            array.put(s)
        }
        return array.toString()
    }

    val list: List<RecipeEntity> = listOf(
        RecipeEntity(
            userId = null,
            title = "Grilled Chicken & Garlic Broccoli Bowl",
            description = "Lean high-protein staple with seasoned tender chicken breast, roasted garlic broccoli florets, and fluffy brown rice.",
            prepMinutes = 25,
            servings = 2,
            category = "Dinner",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Chicken Breast", 400.0, "g"),
                    Triple("Broccoli", 300.0, "g"),
                    Triple("Brown Rice", 150.0, "g"),
                    Triple("Olive Oil", 15.0, "ml"),
                    Triple("Garlic", 3.0, "units")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Cook brown rice according to package directions in salted water.",
                    "Dice chicken breast into 1-inch bite pieces and season with salt, pepper, and minced garlic.",
                    "Heat 10ml olive oil in a skillet over medium-high heat and sear chicken for 6-8 minutes until golden.",
                    "Steam or roast broccoli florets with remaining olive oil until tender-crisp.",
                    "Divide rice, chicken, and broccoli into meal prep containers."
                )
            ),
            calories = 520,
            proteinGrams = 48.0,
            carbsGrams = 42.0,
            fatGrams = 12.0,
            source = "preset"
        ),
        RecipeEntity(
            userId = null,
            title = "Mediterranean Salmon & Quinoa Salad",
            description = "Omega-3 rich pan-seared salmon paired with a zesty herb quinoa salad, diced cucumber, and cherry tomatoes.",
            prepMinutes = 20,
            servings = 2,
            category = "Lunch",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Salmon Fillet", 350.0, "g"),
                    Triple("Quinoa", 120.0, "g"),
                    Triple("Cucumber", 1.0, "units"),
                    Triple("Cherry Tomatoes", 150.0, "g"),
                    Triple("Lemon Juice", 20.0, "ml"),
                    Triple("Olive Oil", 15.0, "ml")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Rinse quinoa and simmer in 240ml water for 15 minutes until liquid is absorbed; let cool.",
                    "Season salmon fillets with sea salt, pepper, and a splash of lemon juice.",
                    "Heat olive oil in a pan and sear salmon skin-side down for 4 minutes, flip and cook 3 minutes.",
                    "Toss cooled quinoa with diced cucumber, halved tomatoes, and lemon vinaigrette.",
                    "Top quinoa bowl with the warm salmon fillet."
                )
            ),
            calories = 580,
            proteinGrams = 42.0,
            carbsGrams = 38.0,
            fatGrams = 24.0,
            source = "preset"
        ),
        RecipeEntity(
            userId = null,
            title = "Power Scramble & Sliced Avocado Toast",
            description = "Fluffy pasture-raised eggs scrambled with baby spinach, served over artisan whole grain toast with ripe sliced avocado.",
            prepMinutes = 12,
            servings = 1,
            category = "Breakfast",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Eggs", 3.0, "units"),
                    Triple("Spinach", 60.0, "g"),
                    Triple("Whole Grain Bread", 2.0, "units"),
                    Triple("Avocado", 0.5, "units"),
                    Triple("Olive Oil", 5.0, "ml")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Whisk eggs vigorously with salt, black pepper, and a tablespoon of water.",
                    "Toast the whole grain bread slices until golden brown and firm.",
                    "Heat olive oil in a non-stick pan, wilt spinach for 60 seconds, then pour in eggs.",
                    "Gently fold eggs on low heat until soft curds form.",
                    "Mash avocado onto toast with chili flakes, spoon eggs alongside or on top."
                )
            ),
            calories = 440,
            proteinGrams = 26.0,
            carbsGrams = 32.0,
            fatGrams = 22.0,
            source = "preset"
        ),
        RecipeEntity(
            userId = null,
            title = "High-Protein Greek Yogurt Parfait",
            description = "Thick unsweetened Greek yogurt layered with antioxidant blueberries, chia seeds, sliced almonds, and raw honey.",
            prepMinutes = 5,
            servings = 1,
            category = "Breakfast",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Greek Yogurt", 250.0, "g"),
                    Triple("Blueberries", 80.0, "g"),
                    Triple("Chia Seeds", 15.0, "g"),
                    Triple("Almonds", 20.0, "g"),
                    Triple("Honey", 10.0, "g")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Spoon half of the Greek yogurt into a glass or meal prep jar.",
                    "Layer half of the fresh blueberries and chia seeds.",
                    "Add remaining yogurt and top with remaining blueberries, crushed almonds, and a honey drizzle.",
                    "Enjoy immediately or refrigerate overnight for chia pudding texture."
                )
            ),
            calories = 360,
            proteinGrams = 30.0,
            carbsGrams = 34.0,
            fatGrams = 11.0,
            source = "preset"
        ),
        RecipeEntity(
            userId = null,
            title = "Lean Turkey & Black Bean Power Chili",
            description = "Hearty slow-cooked ground turkey with black beans, sweet bell peppers, crushed tomatoes, and smoked cumin.",
            prepMinutes = 35,
            servings = 4,
            category = "Dinner",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Ground Turkey", 500.0, "g"),
                    Triple("Black Beans", 240.0, "g"),
                    Triple("Canned Tomatoes", 400.0, "g"),
                    Triple("Bell Pepper", 2.0, "units"),
                    Triple("Onion", 1.0, "units"),
                    Triple("Chili Powder", 10.0, "g")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Brown ground turkey in a Dutch oven or large pot over medium heat; drain excess fat.",
                    "Add diced onion, bell peppers, and chili spices; cook until soft for 5 minutes.",
                    "Pour in black beans (rinsed) and crushed tomatoes with 200ml water or broth.",
                    "Simmer on low heat for 25 minutes until chili thickens and flavors harmonize.",
                    "Divide into 4 meal prep containers. Freezes well for up to 3 months."
                )
            ),
            calories = 390,
            proteinGrams = 38.0,
            carbsGrams = 32.0,
            fatGrams = 8.0,
            source = "preset"
        ),
        RecipeEntity(
            userId = null,
            title = "Sesame Ginger Tofu & Edamame Soba",
            description = "Crispy pan-fried tofu cubes tossed with buckwheat soba noodles, steamed edamame, and a toasted sesame ginger sauce.",
            prepMinutes = 25,
            servings = 2,
            category = "Lunch",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Firm Tofu", 300.0, "g"),
                    Triple("Soba Noodles", 120.0, "g"),
                    Triple("Edamame", 100.0, "g"),
                    Triple("Soy Sauce", 20.0, "ml"),
                    Triple("Sesame Oil", 10.0, "ml"),
                    Triple("Ginger", 1.0, "units")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Press tofu with paper towels and cube. Cook soba noodles for 4 minutes and rinse in cold water.",
                    "Heat sesame oil in a wok and crisp tofu cubes until golden on all sides.",
                    "Add grated ginger, edamame, and soy sauce, simmering for 2 minutes.",
                    "Toss soba noodles into the wok to coat thoroughly in the pan sauce.",
                    "Garnish with sesame seeds and serve warm or chilled."
                )
            ),
            calories = 430,
            proteinGrams = 28.0,
            carbsGrams = 46.0,
            fatGrams = 14.0,
            source = "preset"
        ),
        RecipeEntity(
            userId = null,
            title = "Peanut Butter Banana Muscle Oats",
            description = "Creamy rolled oats cooked with almond milk, topped with natural peanut butter, sliced banana, and hemp seeds.",
            prepMinutes = 8,
            servings = 1,
            category = "Breakfast",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Rolled Oats", 60.0, "g"),
                    Triple("Almond Milk", 200.0, "ml"),
                    Triple("Peanut Butter", 30.0, "g"),
                    Triple("Banana", 1.0, "units"),
                    Triple("Cinnamon", 2.0, "g")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Simmer rolled oats with almond milk and cinnamon in a small saucepan for 5 minutes.",
                    "Stir until creamy and thick, then pour into a warm breakfast bowl.",
                    "Slice fresh banana on top.",
                    "Drizzle all-natural peanut butter across the oats.",
                    "Serve warm with a dusting of cinnamon."
                )
            ),
            calories = 460,
            proteinGrams = 16.0,
            carbsGrams = 62.0,
            fatGrams = 18.0,
            source = "preset"
        ),
        RecipeEntity(
            userId = null,
            title = "Lemon Herb Flank Steak & Sweet Potato",
            description = "Tender marinated lean beef flank steak slices alongside roasted rosemary sweet potato wedges and steamed green beans.",
            prepMinutes = 30,
            servings = 2,
            category = "Dinner",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Flank Steak", 350.0, "g"),
                    Triple("Sweet Potato", 300.0, "g"),
                    Triple("Green Beans", 200.0, "g"),
                    Triple("Olive Oil", 15.0, "ml"),
                    Triple("Rosemary", 5.0, "g")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Preheat oven to 200°C (400°F). Slice sweet potatoes into wedges and toss with olive oil and rosemary.",
                    "Roast sweet potato wedges for 22 minutes until crispy on edges.",
                    "Sear seasoned flank steak in a screaming hot cast iron pan for 3-4 minutes per side for medium.",
                    "Rest meat for 5 minutes, then slice thinly against the grain.",
                    "Steam green beans for 4 minutes and assemble the meal prep plates."
                )
            ),
            calories = 540,
            proteinGrams = 46.0,
            carbsGrams = 44.0,
            fatGrams = 16.0,
            source = "preset"
        ),
        RecipeEntity(
            userId = null,
            title = "Greek Yogurt Berry & Almond Crunch",
            description = "Quick high-protein afternoon snack combining cold Greek yogurt, fresh blueberries, and roasted almonds.",
            prepMinutes = 5,
            servings = 1,
            category = "Snack",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Greek Yogurt", 180.0, "g"),
                    Triple("Blueberries", 60.0, "g"),
                    Triple("Almonds", 20.0, "g"),
                    Triple("Honey", 5.0, "g")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Scoop Greek yogurt into a chilled bowl.",
                    "Top with blueberries, chopped almonds, and a light drizzle of honey."
                )
            ),
            calories = 240,
            proteinGrams = 21.0,
            carbsGrams = 18.0,
            fatGrams = 9.0,
            source = "preset"
        ),
        RecipeEntity(
            userId = null,
            title = "Crisp Cucumber & Avocado Tuna Bites",
            description = "Refreshing low-carb savory snack made with wild tuna, creamy mashed avocado, and crisp cucumber rounds.",
            prepMinutes = 8,
            servings = 1,
            category = "Snack",
            ingredientsJson = buildIngredientsJson(
                listOf(
                    Triple("Tuna", 120.0, "g"),
                    Triple("Avocado", 0.5, "units"),
                    Triple("Cucumber", 1.0, "units"),
                    Triple("Lemon Juice", 10.0, "ml")
                )
            ),
            instructionsJson = buildStepsJson(
                listOf(
                    "Slice cucumber into thick bite-sized rounds.",
                    "Mash avocado with lemon juice and fold in drained tuna.",
                    "Spoon mixture over cucumber slices and season with cracked pepper."
                )
            ),
            calories = 260,
            proteinGrams = 28.0,
            carbsGrams = 8.0,
            fatGrams = 12.0,
            source = "preset"
        )
    )
}
