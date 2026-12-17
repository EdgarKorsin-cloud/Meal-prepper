# Meal Prepper

> An Android meal planning, pantry inventory, nutrition tracking, and AI recipe-scanning app built with Kotlin, Jetpack Compose, Room, and Firebase.

[![Platform](https://img.shields.io/badge/Platform-Android%20(Kotlin)-brightgreen)](https://developer.android.com/)
<!-- Optional: Add badges for License, Play Store / APK release, or Demo -->

---

## Overview

**Meal Prepper** is an Android application designed to help users manage pantry inventory, plan and schedule meals, track daily nutrition and weekly reports, discover recipe suggestions, and scan recipes from photos. Built in Kotlin with an offline-capable local database layer (`Room`), state management via `ViewModel`s, and Firebase/Play Billing integrations, it is structured for both everyday meal prep workflows and portfolio demonstration.

> *Note for reviewers:* Exported from Google AI Studio and organized as a multi-layered Android Gradle project with unit, Robolectric, and instrumented test suites.

---

## Key Features & App Modules

* **Pantry & Inventory Management:** Track ingredients and stock levels (`InventoryScreen.kt`, `PantryInventoryComponent.kt`, `CommonIngredientNutritionCatalog.kt`, `PresetRecipes.kt`).
* **Recipes, Meal Scheduling & Suggestions:** Browse and manage recipes (`RecipesScreen.kt`), schedule meals (`ScheduleMealDialog.kt`, `MealTimeGrouping.kt`), and explore recommendations (`SuggestionsScreen.kt`).
* **AI Photo Recipe Scanner:** Capture or select recipe photos (`CameraRecipeScannerScreen.kt`, `PhotoRecipeScannerUI.kt`, `RecipeScannerHelper.kt`) alongside Firebase initialization and App Check helpers (`FirebaseInitHelper.kt`, `AppCheckHelper.kt`).
* **Nutrition Tracking & Weekly Reporting:** Monitor daily targets and logs (`TrackerScreen.kt`, `DailyGoalsDashboard.kt`, `RecipeNutritionSummaryCard.kt`, `NutritionEngine.kt`), review weekly summaries (`WeeklyReportModels.kt`, `WeeklyReportView.kt`), and integrate caregiver reporting (`CareTakerIntegrationHelper.kt`).
* **Authentication, Billing, Security & Localization:** Includes auth flows (`AuthScreen.kt`, `LoginViewModel.kt`), Google Play Billing (`PlayBillingManager.kt`), security helpers (`SecurityHelper.kt`), privacy controls (`PrivacyPolicyModal.kt`), guided onboarding (`GuidedDemoTourOverlay.kt`), and multi-language UI strings (`AppLanguage.kt`, `AppStrings.kt`).

---

## Architecture & Project Structure

* **Language & UI:** Kotlin and Jetpack Compose (`MainActivity.kt`, `ui/theme/Color.kt`, `Type.kt`, `Theme.kt`, `ui/screens/`, `ui/components/`).
* **State Management:** `MealPrepperViewModel.kt` and `LoginViewModel.kt`.
* **Local Persistence & Data Layer:** Room database (`AppDatabase.kt`, `Entities.kt`, `Daos.kt`) coordinated through `MealPrepperRepository.kt`.
* **Build & Testing:** Gradle Kotlin DSL (`build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`), JUnit (`ExampleUnitTest.kt`), Robolectric (`ExampleRobolectricTest.kt`), and Android Instrumented Tests (`ExampleInstrumentedTest.kt`).

```text
meal-prepper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── .env.example
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/
        │   │   ├── MainActivity.kt
        │   │   ├── ai/         # Recipe scanner, Firebase & App Check helpers
        │   │   ├── billing/    # PlayBillingManager.kt
        │   │   ├── data/       # Room DB, DAOs, entities, repo, nutrition & presets
        │   │   ├── security/   # SecurityHelper.kt
        │   │   └── ui/         # Screens, components, ViewModels, i18n, reports, theme
        │   └── res/            # Layouts/drawables, mipmaps, strings, themes, XML rules
        ├── test/               # Unit & Robolectric tests
        └── androidTest/        # Instrumented Android tests
