package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.LoginViewModel
import com.example.ui.MealPrepperViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.BrandSand
import com.example.ui.theme.MealPrepperTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory App Check initialization with launch intent before UI/ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            MealPrepperTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                    color = BrandSand
                ) {
                    val loginViewModel: LoginViewModel = viewModel()
                    val mealPrepperViewModel: MealPrepperViewModel = viewModel()
                    MealPrepperApp(
                        viewModel = mealPrepperViewModel,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun MealPrepperApp(
    viewModel: MealPrepperViewModel,
    loginViewModel: LoginViewModel
) {
    val context = LocalContext.current
    val currentUser by loginViewModel.currentUser.collectAsStateWithLifecycle()
    val authMessage by loginViewModel.authMessage.collectAsStateWithLifecycle()
    val authError by loginViewModel.authError.collectAsStateWithLifecycle()
    val isLoading by loginViewModel.isLoading.collectAsStateWithLifecycle()

    // Attempt silent auto-sign in on startup if Google account was previously connected
    LaunchedEffect(Unit) {
        loginViewModel.attemptAutoSignIn(context)
    }

    // Keep meal prepper viewModel in sync with authenticated user
    LaunchedEffect(currentUser) {
        viewModel.setCurrentUser(currentUser)
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            viewModel = viewModel,
            loginViewModel = loginViewModel,
            authMessage = authMessage,
            authError = authError,
            isLoading = isLoading
        )
    } else {
        MainAppScreen(
            viewModel = viewModel,
            currentUser = user,
            onSignOut = {
                loginViewModel.signOut(context)
                viewModel.logout()
            },
            onUserUpdated = { updated ->
                loginViewModel.updateCurrentUser(updated)
            }
        )
    }
}
