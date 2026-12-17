package com.example.ai

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

object FirebaseInitHelper {
    private const val TAG = "FirebaseInitHelper"

    @Synchronized
    fun ensureInitialized(context: Context): FirebaseApp? {
        val appContext = context.applicationContext ?: context
        return try {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                return FirebaseApp.getInstance()
            }

            // Attempt to initialize from google-services resources if available
            val resourceOptions = try {
                FirebaseOptions.fromResource(appContext)
            } catch (_: Exception) {
                null
            }

            if (resourceOptions != null) {
                return FirebaseApp.initializeApp(appContext, resourceOptions)
            }

            // Fallback FirebaseOptions for offline / local-first operation
            val fallbackOptions = FirebaseOptions.Builder()
                .setApplicationId(appContext.packageName)
                .setApiKey("AIzaSyMealPrepperDevOfflineKey000000000000")
                .setProjectId("meal-prepper-local")
                .build()

            Log.i(TAG, "Initializing default FirebaseApp with fallback options.")
            FirebaseApp.initializeApp(appContext, fallbackOptions)
        } catch (t: Throwable) {
            Log.w(TAG, "Firebase initialization handled safely: ${t.message}")
            try {
                if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                    FirebaseApp.getInstance()
                } else null
            } catch (_: Throwable) {
                null
            }
        }
    }
}
