package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.FirebaseInitHelper
import com.example.data.AppDatabase
import com.example.data.MealPrepperRepository
import com.example.data.model.UserEntity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Loading : LoginUiState
    data class Authenticated(val user: UserEntity, val firebaseUser: FirebaseUser? = null) : LoginUiState
    data class Error(val message: String) : LoginUiState
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val TAG = "LoginViewModel"
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = MealPrepperRepository(
        userDao = database.userDao(),
        kitchenDao = database.kitchenDao(),
        inventoryDao = database.inventoryDao(),
        recipeDao = database.recipeDao(),
        logDao = database.mealIntakeLogDao(),
        ingredientNutritionDao = database.ingredientNutritionDao(),
        scheduledMealDao = database.scheduledMealDao()
    )

    private val auth: FirebaseAuth? = try {
        FirebaseInitHelper.ensureInitialized(application)
        Firebase.auth
    } catch (e: Throwable) {
        Log.w(TAG, "Firebase Auth not available, proceeding with local Room auth: ${e.message}")
        null
    }

    private val credentialManager: CredentialManager? = try {
        CredentialManager.create(application)
    } catch (e: Throwable) {
        Log.w(TAG, "CredentialManager creation skipped: ${e.message}")
        null
    }

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _firebaseUser = MutableStateFlow<FirebaseUser?>(auth?.currentUser)
    val firebaseUser: StateFlow<FirebaseUser?> = _firebaseUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    init {
        // Observe Firebase Auth state changes safely if available
        try {
            auth?.addAuthStateListener { firebaseAuth ->
                val user = firebaseAuth.currentUser
                _firebaseUser.value = user
                if (user != null && _currentUser.value == null) {
                    // Synchronize Firebase user with local Room account
                    viewModelScope.launch {
                        syncFirebaseUserWithLocal(user)
                    }
                }
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Auth state listener registration skipped: ${e.message}")
        }
    }

    // --- Google Sign-In with Credential Manager ---

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            _authMessage.value = null
            _uiState.value = LoginUiState.Loading

            val currentAuth = auth
            val cm = credentialManager
            if (currentAuth == null || cm == null) {
                val errorMsg = "Google Sign-In is unavailable in offline mode. Please use username/password."
                _authError.value = errorMsg
                _isLoading.value = false
                _uiState.value = LoginUiState.Error(errorMsg)
                return@launch
            }

            val resId = activity.resources.getIdentifier("default_web_client_id", "string", activity.packageName)
            val clientId = if (resId != 0) activity.getString(resId) else null

            if (clientId.isNullOrBlank()) {
                val errorMsg = "Google Sign-In configuration (default_web_client_id) is not provisioned."
                _authError.value = errorMsg
                _isLoading.value = false
                _uiState.value = LoginUiState.Error(errorMsg)
                return@launch
            }

            try {
                val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInOption)
                    .build()

                val result = cm.getCredential(activity, request)
                val credential = result.credential

                if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                    val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                    val authResult = currentAuth.signInWithCredential(authCredential).await()
                    val fUser = authResult.user

                    if (fUser != null) {
                        val localUser = syncFirebaseUserWithLocal(fUser)
                        _currentUser.value = localUser
                        _authMessage.value = "Signed in with Google as ${fUser.displayName ?: fUser.email}!"
                        _uiState.value = LoginUiState.Authenticated(localUser, fUser)
                    } else {
                        throw IllegalStateException("Firebase user was null after Google credential sign in.")
                    }
                } else {
                    val msg = "Unexpected credential format returned."
                    _authError.value = msg
                    _uiState.value = LoginUiState.Error(msg)
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w(TAG, "Google Sign-In was cancelled or dismissed: ${e.message}", e)
                _uiState.value = LoginUiState.Idle
            } catch (e: Exception) {
                Log.e(TAG, "Google Sign-In failed", e)
                val msg = e.localizedMessage ?: "Google Sign-In failed."
                _authError.value = msg
                _uiState.value = LoginUiState.Error(msg)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun attemptAutoSignIn(context: Context) {
        val currentAuth = auth ?: return
        if (currentAuth.currentUser != null) {
            val user = currentAuth.currentUser!!
            viewModelScope.launch {
                val localUser = syncFirebaseUserWithLocal(user)
                _currentUser.value = localUser
                _uiState.value = LoginUiState.Authenticated(localUser, user)
            }
            return
        }

        val cm = credentialManager ?: return

        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId == 0) return
        val clientId = context.getString(resId)
        if (clientId.isBlank()) return

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        viewModelScope.launch {
            try {
                val result = cm.getCredential(context, request)
                val credential = result.credential
                if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                    val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                    val authResult = currentAuth.signInWithCredential(authCredential).await()
                    val fUser = authResult.user
                    if (fUser != null) {
                        val localUser = syncFirebaseUserWithLocal(fUser)
                        _currentUser.value = localUser
                        _uiState.value = LoginUiState.Authenticated(localUser, fUser)
                    }
                }
            } catch (_: Exception) {
                // Silent auto sign-in skipped gracefully
            }
        }
    }

    private suspend fun syncFirebaseUserWithLocal(firebaseUser: FirebaseUser): UserEntity {
        val emailOrName = firebaseUser.displayName ?: firebaseUser.email ?: "google_user_${firebaseUser.uid.take(6)}"
        val cleanName = emailOrName.replace(" ", "_").lowercase()
        val isTargetPaidOwner = (firebaseUser.email?.contains("cuellar171", ignoreCase = true) == true) ||
                                cleanName.contains("cuellar171")

        // Check if user already exists in local Room SQLite
        val existing = repository.loginUser(cleanName, "google_oauth_pass_${firebaseUser.uid}")
        val user = if (existing.isSuccess) {
            existing.getOrThrow()
        } else {
            // Register local account linked with Google login
            val regResult = repository.registerUser(cleanName, "google_oauth_pass_${firebaseUser.uid}")
            if (regResult.isSuccess) {
                regResult.getOrThrow().first
            } else {
                // If username clash, try with UID suffix
                val fallbackName = "user_${firebaseUser.uid.take(8)}"
                val fallback = repository.registerUser(fallbackName, "google_oauth_pass_${firebaseUser.uid}")
                fallback.getOrNull()?.first ?: UserEntity(
                    id = 1L,
                    username = cleanName,
                    passwordHash = "",
                    salt = "",
                    iterations = 8,
                    isPaidOwner = isTargetPaidOwner
                )
            }
        }

        return if (isTargetPaidOwner && !user.isPaidOwner) {
            repository.setUserPaidStatus(user.id, true) ?: user.copy(isPaidOwner = true)
        } else {
            user
        }
    }

    // --- Local Room SQLite Username & Password Flows ---

    fun login(username: String, password: String) {
        val cleanU = username.trim()
        if (cleanU.isBlank()) {
            _authError.value = "Please enter your username."
            return
        }
        if (password.isBlank()) {
            _authError.value = "Please enter your password."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            _authMessage.value = null
            _uiState.value = LoginUiState.Loading

            val result = repository.loginUser(cleanU, password)
            result.fold(
                onSuccess = { user ->
                    _currentUser.value = user
                    _authMessage.value = "Welcome back, ${user.username}! (Authenticated via ${user.iterations}-step salt)"
                    _uiState.value = LoginUiState.Authenticated(user)
                },
                onFailure = { err ->
                    val msg = err.message ?: "Invalid username or password."
                    _authError.value = msg
                    _uiState.value = LoginUiState.Error(msg)
                }
            )
            _isLoading.value = false
        }
    }

    fun register(username: String, password: String) {
        val cleanU = username.trim()
        if (cleanU.isBlank()) {
            _authError.value = "Please enter a username."
            return
        }
        if (password.length < 4) {
            _authError.value = "Password must be at least 4 characters."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            _authMessage.value = null
            _uiState.value = LoginUiState.Loading

            val result = repository.registerUser(cleanU, password)
            result.fold(
                onSuccess = { (user, hashResult) ->
                    _currentUser.value = user
                    val commonNotice = if (hashResult.isCommonPassword) {
                        "Notice: Password matched top 100 common passwords. Hardened with random ${hashResult.iterations}-round salt."
                    } else {
                        "Account created securely with 8-step salted hashing."
                    }
                    _authMessage.value = commonNotice
                    _uiState.value = LoginUiState.Authenticated(user)
                },
                onFailure = { err ->
                    val msg = err.message ?: "Failed to create account."
                    _authError.value = msg
                    _uiState.value = LoginUiState.Error(msg)
                }
            )
            _isLoading.value = false
        }
    }

    fun quickStartDemoUser() {
        viewModelScope.launch {
            _isLoading.value = true
            _authError.value = null
            _authMessage.value = null
            _uiState.value = LoginUiState.Loading

            val loginRes = repository.loginUser("chef_demo", "password")
            if (loginRes.isSuccess) {
                val user = loginRes.getOrThrow()
                val kitchens = repository.getKitchens(user.id).firstOrNull() ?: emptyList()
                val kitchenId = kitchens.firstOrNull()?.id ?: repository.addKitchen(user.id, "Kitchen (Casa)", true)
                repository.seedDemoData(user.id, kitchenId)
                _currentUser.value = user
                _authMessage.value = "Welcome back, chef_demo!"
                _uiState.value = LoginUiState.Authenticated(user)
            } else {
                val regRes = repository.registerUser("chef_demo", "password")
                regRes.fold(
                    onSuccess = { (user, hashResult) ->
                        val kitchens = repository.getKitchens(user.id).firstOrNull() ?: emptyList()
                        val kitchenId = kitchens.firstOrNull()?.id ?: repository.addKitchen(user.id, "Kitchen (Casa)", true)
                        viewModelScope.launch { repository.seedDemoData(user.id, kitchenId) }
                        _currentUser.value = user
                        _authMessage.value = "Demo profile created! (Hardened with ${hashResult.iterations}-round salt)"
                        _uiState.value = LoginUiState.Authenticated(user)
                    },
                    onFailure = { err ->
                        val msg = err.message ?: "Failed to initialize demo profile."
                        _authError.value = msg
                        _uiState.value = LoginUiState.Error(msg)
                    }
                )
            }
            _isLoading.value = false
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            try {
                auth?.signOut()
            } catch (e: Throwable) {
                Log.w(TAG, "Auth sign out error: ${e.message}")
            }
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Throwable) {
                Log.w(TAG, "Failed to clear credential state", e)
            }
            _currentUser.value = null
            _firebaseUser.value = null
            _authMessage.value = "Logged out successfully."
            _authError.value = null
            _uiState.value = LoginUiState.Idle
        }
    }

    fun updateCurrentUser(user: UserEntity) {
        _currentUser.value = user
    }

    fun upgradeToAdFree(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.purchaseAdFree(user.id)
            res.fold(
                onSuccess = { updated ->
                    _currentUser.value = updated
                    _authMessage.value = "Verified Paid Owner! Ads permanently removed."
                    onResult(true, "Successfully upgraded to Ad-Free!")
                },
                onFailure = { err ->
                    val msg = err.message ?: "Failed to complete upgrade."
                    _authError.value = msg
                    onResult(false, msg)
                }
            )
        }
    }

    fun verifyPaidOwnerEmail(emailOrCode: String, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val res = repository.verifyAndRestorePaidStatus(user.id, emailOrCode)
            res.fold(
                onSuccess = { updated ->
                    _currentUser.value = updated
                    _authMessage.value = "Verified Paid Owner! Ads permanently removed."
                    onResult(true, "Ownership verified! Ads have been removed.")
                },
                onFailure = { err ->
                    val msg = err.message ?: "Verification failed."
                    _authError.value = msg
                    onResult(false, msg)
                }
            )
        }
    }

    fun clearAuthMessages() {
        _authError.value = null
        _authMessage.value = null
        if (_uiState.value is LoginUiState.Error) {
            _uiState.value = LoginUiState.Idle
        }
    }
}
