package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.random.Random

object SecurityHelper {

    // Top 100 most common passwords worldwide
    val TOP_100_COMMON_PASSWORDS: Set<String> = setOf(
        "123456", "password", "12345678", "qwerty", "123456789", "12345", "1234", "111111",
        "1234567", "dragon", "welcome", "123123", "baseball", "football", "starwars", "monkey",
        "letmein", "master", "shadow", "superman", "princess", "sunshine", "solo", "trustno1",
        "iloveyou", "pokemon", "access", "hello", "secret", "whatever", "ninja", "pass123",
        "password1", "apple", "google", "login", "admin", "root", "freedom", "matrix",
        "monster", "cookie", "killer", "orange", "yellow", "purple", "soccer", "hockey",
        "cookie", "cheese", "batman", "spiderman", "ironman", "family", "computer", "internet",
        "donald", "jordan", "harley", "charlie", "jessica", "daniel", "thomas", "robert",
        "andrew", "brian", "michael", "william", "matthew", "david", "anthony", "richard",
        "hunter", "ranger", "patriot", "bullet", "mustang", "corvette", "camaro", "ferrari",
        "falcon", "viper", "cobra", "chevy", "dodge", "toyota", "honda", "yamaha",
        "test", "test1", "demo", "sample", "guest", "temp", "default", "changeme",
        "pass", "qwert", "asdfgh", "zxcvbn", "1q2w3e", "000000"
    ).map { it.lowercase() }.toSet()

    data class HashResult(
        val hash: String,
        val salt: String,
        val iterations: Int,
        val isCommonPassword: Boolean
    )

    fun isCommonPassword(password: String): Boolean {
        return TOP_100_COMMON_PASSWORDS.contains(password.trim().lowercase())
    }

    /**
     * Determines salt iterations:
     * - Standard password: 8 steps
     * - Top 100 common password: random between 8 and 12 steps (inclusive)
     */
    fun determineSaltSteps(password: String): Pair<Int, Boolean> {
        val isCommon = isCommonPassword(password)
        val steps = if (isCommon) {
            Random.nextInt(8, 13) // 8 to 12 inclusive
        } else {
            8
        }
        return Pair(steps, isCommon)
    }

    fun generateSalt(length: Int = 16): String {
        val random = SecureRandom()
        val bytes = ByteArray(length)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Iterative Werkzeug-style salted hashing:
     * hash = H(H(H(...(salt + password + step)))) for the specified step count.
     */
    fun hashPassword(password: String, salt: String, iterations: Int): String {
        val md = MessageDigest.getInstance("SHA-256")
        var currentBytes = "$salt:$password:0".toByteArray(Charsets.UTF_8)
        currentBytes = md.digest(currentBytes)

        for (step in 1..iterations) {
            md.reset()
            md.update(salt.toByteArray(Charsets.UTF_8))
            md.update(":$step:".toByteArray(Charsets.UTF_8))
            currentBytes = md.digest(currentBytes)
        }

        return currentBytes.joinToString("") { "%02x".format(it) }
    }

    fun createPasswordHash(password: String): HashResult {
        val (iterations, isCommon) = determineSaltSteps(password)
        val salt = generateSalt()
        val hash = hashPassword(password, salt, iterations)
        return HashResult(
            hash = hash,
            salt = salt,
            iterations = iterations,
            isCommonPassword = isCommon
        )
    }

    fun verifyPassword(password: String, storedHash: String, storedSalt: String, iterations: Int): Boolean {
        val calculatedHash = hashPassword(password, storedSalt, iterations)
        return calculatedHash == storedHash
    }
}
