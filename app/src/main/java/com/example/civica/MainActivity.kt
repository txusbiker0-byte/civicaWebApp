package com.example.civica

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import com.example.civica.ui.dashboard.DashboardScreen
import com.example.civica.ui.login.LoginScreen
import com.example.civica.ui.login.RegistrationScreen
import com.example.civica.ui.status.StatusScreen
import com.example.civica.ui.theme.CivicaTheme

sealed class Screen {
    data object Login : Screen()
    data object Registration : Screen()
    data object Status : Screen()
    data object Dashboard : Screen()
}

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CivicaTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {
                        is Screen.Login -> {
                            LoginScreen(
                                onLoginClick = { doc, pass ->
                                    currentScreen = if (doc == "12345" && pass == "12345") {
                                        Screen.Status
                                    } else {
                                        Screen.Dashboard
                                    }
                                },
                                onRegisterClick = {
                                    currentScreen = Screen.Registration
                                },
                                onLanguageChange = { lang ->
                                    val appLocale = LocaleListCompat.forLanguageTags(lang)
                                    AppCompatDelegate.setApplicationLocales(appLocale)
                                },
                                modifier = Modifier.padding(innerPadding),
                            )
                        }
                        is Screen.Registration -> {
                            RegistrationScreen(
                                onBackClick = {
                                    currentScreen = Screen.Login
                                },
                                onRegisterSubmit = { _, _, _, _, _ ->
                                    // Handle Registration Submit
                                    currentScreen = Screen.Status
                                },
                                modifier = Modifier.padding(innerPadding),
                            )
                        }
                        is Screen.Status -> {
                            StatusScreen(
                                onBackToStart = {
                                    currentScreen = Screen.Login
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.Dashboard -> {
                            DashboardScreen(
                                onLogout = {
                                    currentScreen = Screen.Login
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
