
package com.ryle.eloqua.Navigation

import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.google.firebase.auth.FirebaseAuth
import com.ryle.eloqua.Data.AuthViewModel
import com.ryle.eloqua.Data.FavoritesRepository
import com.ryle.eloqua.Models.FavoriteItem
import com.ryle.eloqua.Models.UserPreferences
import com.ryle.eloqua.ui.screens.Auth.ForgotPasswordScreen
import com.ryle.eloqua.ui.screens.Auth.LoginScreen
import com.ryle.eloqua.ui.screens.Auth.RegisterScreen
import com.ryle.eloqua.ui.screens.mainscreens.CommunicationScreen
import com.ryle.eloqua.ui.screens.mainscreens.FavoritesScreen
import com.ryle.eloqua.ui.screens.mainscreens.HomeScreen
import com.ryle.eloqua.ui.screens.mainscreens.OnboardingScreen
import com.ryle.eloqua.ui.screens.mainscreens.SettingsScreen
import com.ryle.eloqua.ui.screens.mainscreens.SplashScreen
import com.ryle.eloqua.ui.screens.speech.TextToSpeechManager
import com.ryle.eloqua.ui.screens.speech.VoiceTextScreen
import com.ryle.eloqua.ui.theme.ELOQUAAppearance

private const val PREFERENCES_FILE = "eloqua_user_preferences"
private const val ONBOARDING_COMPLETED_KEY = "onboarding_completed"

@Composable
fun AppNavHost(
    navController: NavHostController,
    appearance: String = ELOQUAAppearance.FOREST_GREEN,
    onAppearanceSelected: (String) -> Unit = {}
) {
    val context = LocalContext.current

    val authViewModel = remember {
        AuthViewModel()
    }

    val isLoading by authViewModel.isLoading.collectAsState()
    val errorMessage by authViewModel.errorMessage.collectAsState()
    val successMessage by authViewModel.successMessage.collectAsState()
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()

    val favoritesRepository = remember {
        FavoritesRepository()
    }

    val favoriteItems = remember {
        mutableStateListOf<FavoriteItem>()
    }

    var userPreferences by remember {
        mutableStateOf(UserPreferences())
    }

    var selectedTextSize by remember {
        mutableStateOf(18f)
    }

    var speechReadyVersion by remember {
        mutableIntStateOf(0)
    }

    val textToSpeechManager = remember(context) {
        TextToSpeechManager(
            context = context,
            onReadyChanged = {
                speechReadyVersion++
            }
        )
    }

    DisposableEffect(textToSpeechManager) {
        onDispose {
            textToSpeechManager.shutdown()
        }
    }

    val availableVoiceObjects = remember(
        speechReadyVersion,
        textToSpeechManager
    ) {
        textToSpeechManager.availableVoices
    }

    val availableVoices = remember(availableVoiceObjects) {
        availableVoiceObjects.map { it.name }
    }

    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    // Load the signed-in user's preferences and favorites.
    LaunchedEffect(isAuthenticated, currentUserId) {
        favoriteItems.clear()

        if (isAuthenticated && currentUserId != null) {

            val preferencesStore = context.getSharedPreferences(
                PREFERENCES_FILE,
                Context.MODE_PRIVATE
            )

            userPreferences = UserPreferences(
                selectedLanguage = preferencesStore.getString(
                    "${currentUserId}_language",
                    "en"
                ) ?: "en",

                selectedVoiceName = preferencesStore.getString(
                    "${currentUserId}_voice",
                    ""
                ) ?: "",

                speechRate = preferencesStore.getFloat(
                    "${currentUserId}_speech_rate",
                    1.0f
                ),

                preferredVoiceGender = preferencesStore.getString(
                    "${currentUserId}_voice_gender",
                    "female"
                ) ?: "female"
            )

            selectedTextSize = preferencesStore.getFloat(
                "${currentUserId}_text_size",
                18f
            )

            // Restore this user's saved appearance.
            val savedAppearance = preferencesStore.getString(
                "${currentUserId}_appearance",
                ELOQUAAppearance.FOREST_GREEN
            ) ?: ELOQUAAppearance.FOREST_GREEN

            onAppearanceSelected(
                when (savedAppearance) {
                    ELOQUAAppearance.LIGHT -> ELOQUAAppearance.LIGHT
                    ELOQUAAppearance.DARK -> ELOQUAAppearance.DARK
                    else -> ELOQUAAppearance.FOREST_GREEN
                }
            )

            favoritesRepository.loadFavorites(
                onSuccess = { items ->
                    if (
                        FirebaseAuth.getInstance().currentUser?.uid ==
                        currentUserId
                    ) {
                        favoriteItems.clear()
                        favoriteItems.addAll(items)
                    }
                },
                onError = {
                    // Keep the screen usable if loading fails.
                }
            )

        } else {
            userPreferences = UserPreferences()
            selectedTextSize = 18f

            onAppearanceSelected(ELOQUAAppearance.FOREST_GREEN)
        }
    }

    // Persist settings for the current account.
    LaunchedEffect(
        userPreferences,
        selectedTextSize,
        currentUserId,
        isAuthenticated
    ) {
        if (isAuthenticated && currentUserId != null) {

            context.getSharedPreferences(
                PREFERENCES_FILE,
                Context.MODE_PRIVATE
            ).edit()
                .putString(
                    "${currentUserId}_language",
                    userPreferences.selectedLanguage
                )
                .putString(
                    "${currentUserId}_voice",
                    userPreferences.selectedVoiceName
                )
                .putFloat(
                    "${currentUserId}_speech_rate",
                    userPreferences.speechRate
                )
                .putString(
                    "${currentUserId}_voice_gender",
                    userPreferences.preferredVoiceGender
                )
                .putFloat(
                    "${currentUserId}_text_size",
                    selectedTextSize
                )
                .apply()
        }
    }

    // Synchronise settings with the shared speech engine.
    LaunchedEffect(
        userPreferences.selectedLanguage,
        userPreferences.selectedVoiceName,
        userPreferences.speechRate,
        speechReadyVersion
    ) {
        val languageReady = textToSpeechManager.setLanguage(
            userPreferences.selectedLanguage
        )

        textToSpeechManager.setSpeechRate(
            userPreferences.speechRate
        )

        if (
            languageReady &&
            userPreferences.selectedVoiceName.isNotBlank()
        ) {
            textToSpeechManager.setVoiceByName(
                userPreferences.selectedVoiceName
            )
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val authRouteNames = setOf(
        Routes.AUTH
    )

    // Navigate to Home after successful authentication.
    LaunchedEffect(isAuthenticated, currentRoute) {
        if (
            isAuthenticated &&
            (
                    currentRoute in authRouteNames ||
                            currentRoute == Routes.REGISTER
                    )
        ) {
            navController.navigate(Routes.HOME) {
                popUpTo(navController.graph.id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    val mainRoutes = setOf(
        Routes.HOME,
        Routes.COMMUNICATION,
        Routes.SPEECH,
        Routes.FAVORITES
    )

    // Shared Firebase favorite-saving function.
    val saveFavorite: (FavoriteItem) -> Unit = { item ->

        if (favoriteItems.none { it.id == item.id }) {

            favoritesRepository.addFavorite(
                item = item,
                onSuccess = {
                    if (favoriteItems.none { it.id == item.id }) {
                        favoriteItems.add(item)
                    }
                }
            )
        }
    }

    Scaffold(
        bottomBar = {
            if (currentRoute in mainRoutes) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->

                        if (route != currentRoute) {

                            val returnedToDestination =
                                navController.popBackStack(
                                    route,
                                    inclusive = false
                                )

                            if (!returnedToDestination) {
                                navController.navigate(route) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {

            // SPLASH
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {

                        val preferences =
                            context.getSharedPreferences(
                                PREFERENCES_FILE,
                                Context.MODE_PRIVATE
                            )

                        val isUserSignedIn =
                            FirebaseAuth.getInstance().currentUser != null

                        val hasCompletedOnboarding =
                            preferences.getBoolean(
                                ONBOARDING_COMPLETED_KEY,
                                false
                            )

                        val destination = when {
                            isUserSignedIn -> Routes.HOME
                            hasCompletedOnboarding -> Routes.AUTH
                            else -> Routes.ONBOARDING
                        }

                        navController.navigate(destination) {
                            popUpTo(Routes.SPLASH) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // ONBOARDING
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    onGetStarted = {

                        context.getSharedPreferences(
                            PREFERENCES_FILE,
                            Context.MODE_PRIVATE
                        ).edit()
                            .putBoolean(
                                ONBOARDING_COMPLETED_KEY,
                                true
                            )
                            .apply()

                        val destination =
                            if (
                                FirebaseAuth.getInstance().currentUser != null
                            ) {
                                Routes.HOME
                            } else {
                                Routes.AUTH
                            }

                        navController.navigate(destination) {
                            popUpTo(Routes.ONBOARDING) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // LOGIN
            composable(Routes.AUTH) {
                LoginScreen(
                    isLoading = isLoading,
                    errorMessage = errorMessage,

                    onLogin = { email, password ->
                        authViewModel.login(email, password)
                    },

                    onForgotPassword = {
                        authViewModel.clearMessages()
                        navController.navigate(Routes.FORGOT_PASSWORD)
                    },

                    onRegister = {
                        authViewModel.clearMessages()
                        navController.navigate(Routes.REGISTER)
                    }
                )
            }

            // REGISTER
            composable(Routes.REGISTER) {
                RegisterScreen(
                    isLoading = isLoading,
                    errorMessage = errorMessage,

                    onRegister = { name, email, password ->
                        authViewModel.register(
                            name,
                            email,
                            password
                        )
                    },

                    onLogin = {
                        authViewModel.clearMessages()
                        navController.popBackStack()
                    }
                )
            }

            // FORGOT PASSWORD
            composable(Routes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    isLoading = isLoading,
                    successMessage = successMessage,
                    errorMessage = errorMessage,

                    onSendResetLink = { email ->
                        authViewModel.sendPasswordReset(email)
                    },

                    onBackToLogin = {
                        authViewModel.clearMessages()
                        navController.popBackStack()
                    }
                )
            }

            // HOME
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenCommunication = {
                        navController.navigate(Routes.COMMUNICATION)
                    },

                    onOpenSpeech = {
                        navController.navigate(Routes.SPEECH)
                    },

                    onOpenFavorites = {
                        navController.navigate(Routes.FAVORITES)
                    },

                    onOpenSettings = {
                        navController.navigate(Routes.SETTINGS)
                    },

                    onSpeak = { message ->
                        textToSpeechManager.speak(message)
                    },

                    selectedLanguage = userPreferences.selectedLanguage,
                    onAddFavorite = saveFavorite
                )
            }

            // PICTURES
            composable(Routes.COMMUNICATION) {
                CommunicationScreen(
                    onSpeak = { text ->
                        textToSpeechManager.speak(text)
                    },

                    selectedLanguage = userPreferences.selectedLanguage,
                    onAddFavorite = saveFavorite
                )
            }

            // VOICE AND TEXT
            composable(Routes.SPEECH) {
                VoiceTextScreen(
                    speechManager = textToSpeechManager,
                    isTtsReady = textToSpeechManager.ready,
                    speechRate = userPreferences.speechRate,
                    selectedLanguage = userPreferences.selectedLanguage,

                    onSpeechRateChange = { rate ->

                        textToSpeechManager.setSpeechRate(rate)

                        userPreferences = userPreferences.copy(
                            speechRate = rate
                        )
                    }
                )
            }

            // FAVORITES
            composable(Routes.FAVORITES) {
                FavoritesScreen(
                    favoriteItems = favoriteItems.toList(),
                    selectedLanguage = userPreferences.selectedLanguage,

                    onSpeak = { message ->
                        textToSpeechManager.speak(message)
                    },

                    onRemoveFavorite = { item ->

                        favoritesRepository.removeFavorite(
                            itemId = item.id,
                            onSuccess = {
                                favoriteItems.removeAll {
                                    it.id == item.id
                                }
                            }
                        )
                    }
                )
            }

            // SETTINGS
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    preferences = userPreferences,
                    availableVoices = availableVoices,
                    availableVoiceObjects = availableVoiceObjects,
                    selectedTextSize = selectedTextSize,

                    selectedAppearance = appearance,

                    onAppearanceSelected = { newAppearance ->

                        val validAppearance = when (newAppearance) {
                            ELOQUAAppearance.LIGHT ->
                                ELOQUAAppearance.LIGHT

                            ELOQUAAppearance.DARK ->
                                ELOQUAAppearance.DARK

                            else ->
                                ELOQUAAppearance.FOREST_GREEN
                        }

                        if (isAuthenticated && currentUserId != null) {
                            context.getSharedPreferences(
                                PREFERENCES_FILE,
                                Context.MODE_PRIVATE
                            ).edit()
                                .putString(
                                    "${currentUserId}_appearance",
                                    validAppearance
                                )
                                .apply()
                        }

                        onAppearanceSelected(validAppearance)
                    },

                    onLanguageSelected = { language ->

                        val languageChanged =
                            textToSpeechManager.setLanguage(language)

                        if (languageChanged) {
                            userPreferences = userPreferences.copy(
                                selectedLanguage = language,
                                selectedVoiceName = ""
                            )
                        }
                    },

                    onVoiceSelected = { voiceName ->

                        textToSpeechManager.setVoiceByName(voiceName)

                        userPreferences = userPreferences.copy(
                            selectedVoiceName = voiceName
                        )
                    },

                    onVoicePreview = { voiceName ->
                        textToSpeechManager.previewVoiceByName(voiceName)
                    },

                    onSpeechRateChanged = { rate ->

                        textToSpeechManager.setSpeechRate(rate)

                        userPreferences = userPreferences.copy(
                            speechRate = rate
                        )
                    },

                    onTextSizeChanged = { size ->
                        selectedTextSize = size
                    },

                    onPreferencesChanged = { preferences ->
                        userPreferences = preferences
                    },

                    onLogout = {

                        favoriteItems.clear()
                        authViewModel.logout()

                        userPreferences = UserPreferences()
                        selectedTextSize = 18f

                        // Reset the active appearance.
                        // The saved account preference remains stored.
                        onAppearanceSelected(
                            ELOQUAAppearance.FOREST_GREEN
                        )

                        navController.navigate(Routes.AUTH) {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
