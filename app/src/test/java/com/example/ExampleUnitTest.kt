package com.example

import com.example.data.NutritionEngine
import com.example.data.model.RecipeIngredient
import com.example.security.SecurityHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testStandardPasswordHashing() {
        val password = "MyUniqueSafeP@ssw0rd2026"
        assertFalse(SecurityHelper.isCommonPassword(password))

        val result = SecurityHelper.createPasswordHash(password)
        assertEquals(8, result.iterations)
        assertFalse(result.isCommonPassword)
        assertTrue(result.hash.isNotEmpty())
        assertTrue(result.salt.isNotEmpty())

        val isValid = SecurityHelper.verifyPassword(
            password = password,
            storedHash = result.hash,
            storedSalt = result.salt,
            iterations = result.iterations
        )
        assertTrue(isValid)

        val isInvalid = SecurityHelper.verifyPassword(
            password = "WrongPassword",
            storedHash = result.hash,
            storedSalt = result.salt,
            iterations = result.iterations
        )
        assertFalse(isInvalid)
    }

    @Test
    fun testCommonPasswordHardening() {
        val commonPass = "password"
        assertTrue(SecurityHelper.isCommonPassword(commonPass))

        val result = SecurityHelper.createPasswordHash(commonPass)
        assertTrue(result.isCommonPassword)
        assertTrue("Iterations should be between 8 and 12", result.iterations in 8..12)

        val isValid = SecurityHelper.verifyPassword(
            password = commonPass,
            storedHash = result.hash,
            storedSalt = result.salt,
            iterations = result.iterations
        )
        assertTrue(isValid)
    }

    @Test
    fun testTop100DictionaryContainsExpectedPasswords() {
        assertTrue(SecurityHelper.isCommonPassword("123456"))
        assertTrue(SecurityHelper.isCommonPassword("qwerty"))
        assertTrue(SecurityHelper.isCommonPassword("admin"))
        assertTrue(SecurityHelper.isCommonPassword("welcome"))
        assertTrue(SecurityHelper.isCommonPassword("dragon"))
        assertFalse(SecurityHelper.isCommonPassword("complex_uncommon_hash_string_99"))
    }

    @Test
    fun testNutritionEngineEstimation() {
        val ingredients = listOf(
            RecipeIngredient("Chicken Breast", 200.0, "g"),
            RecipeIngredient("Broccoli", 150.0, "g"),
            RecipeIngredient("Olive Oil", 10.0, "ml")
        )

        val estimate = NutritionEngine.estimateNutritionForIngredients(ingredients, servings = 1)

        // Chicken 200g ~ 330 kcal, Broccoli 150g ~ 51 kcal, Olive oil 10ml ~ 88 kcal -> ~469 kcal
        assertTrue("Calories should be around 400-550", estimate.calories in 400..550)
        assertTrue("Protein should be around 55-75g", estimate.proteinGrams in 55.0..75.0)
        assertTrue("Fat should be around 10-25g", estimate.fatGrams in 10.0..25.0)
    }
}
