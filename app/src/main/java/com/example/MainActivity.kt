package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.StringsProvider
import com.example.core.i18n.ThemePreference
import com.example.ui.navigation.RajAppShell
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.RajBookingUltraTheme
import com.example.ui.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel(
                factory = AppViewModel.factory(applicationContext)
            )
            RajBookingUltraApp(viewModel = viewModel)
        }
    }
}

private enum class AuthRoute { LOGIN, REGISTER }

@Composable
fun RajBookingUltraApp(viewModel: AppViewModel) {
    val isSplashFinished by viewModel.isSplashFinished.collectAsStateWithLifecycle()
    val sessionPrefs by viewModel.sessionPrefs.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val authUiState by viewModel.authUiState.collectAsStateWithLifecycle()

    val language = sessionPrefs.language
    val strings = StringsProvider.get(language)
    val darkTheme = when (sessionPrefs.themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    var authRoute by rememberSaveable { mutableStateOf(AuthRoute.LOGIN) }

    fun toggleLanguage() {
        val next = if (language == AppLanguage.BENGALI) AppLanguage.ENGLISH else AppLanguage.BENGALI
        viewModel.setLanguage(next)
    }

    val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    RajBookingUltraTheme(
        darkTheme = darkTheme,
        useBengaliTypography = language == AppLanguage.BENGALI
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Crossfade(
                targetState = when {
                    !isSplashFinished -> "splash"
                    sessionPrefs.loggedInUserId.isNullOrBlank() || currentUser == null -> "auth"
                    else -> "main"
                },
                label = "root_gate"
            ) { stage ->
            when (stage) {
                "splash" -> SplashScreen(
                    strings = strings,
                    onContinue = { viewModel.skipSplash() }
                )

                "auth" -> when (authRoute) {
                    AuthRoute.LOGIN -> LoginScreen(
                        strings = strings,
                        language = language,
                        authUiState = authUiState,
                        onToggleLanguage = ::toggleLanguage,
                        onLoginClick = { identifier, password ->
                            viewModel.login(identifier, password)
                        },
                        onDemoLoginClick = { viewModel.loginWithDemoAccount() },
                        onNavigateToRegister = { authRoute = AuthRoute.REGISTER },
                        onClearError = { viewModel.clearAuthError() }
                    )

                    AuthRoute.REGISTER -> RegisterScreen(
                        strings = strings,
                        language = language,
                        authUiState = authUiState,
                        onToggleLanguage = ::toggleLanguage,
                        onRegisterClick = { name, id, country, lang, pass, confirm ->
                            viewModel.register(name, id, country, lang, pass, confirm)
                        },
                        onNavigateBackToLogin = { authRoute = AuthRoute.LOGIN },
                        onClearError = { viewModel.clearAuthError() }
                    )
                }

                    else -> RajAppShell(
                        viewModel = viewModel,
                        strings = strings,
                        language = language,
                        onToggleLanguage = ::toggleLanguage
                    )
                }
            }
        }
    }
}
