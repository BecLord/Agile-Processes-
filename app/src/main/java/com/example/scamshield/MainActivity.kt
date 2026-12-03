package com.example.scamshield

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.scamshield.ui.theme.ScamShieldTheme
import com.example.scamshield.ui.ModelComparisonScreen

enum class AppScreen {
    LANDING,
    REGISTER,
    LOGIN,
    DASHBOARD,
    VIEW_SCAM_CALL,
    SCAM_CALL_LOG,
    CONTACT_ADMIN,
    RESET_PASSWORD,
    MODEL_COMPARISON
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScamShieldTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.LANDING) }
                var selectedBlockedCall by remember { mutableStateOf<com.example.scamshield.data.BlockedCall?>(null) }

                BackHandler(enabled = currentScreen != AppScreen.LANDING && currentScreen != AppScreen.DASHBOARD) {
                    when (currentScreen) {
                        AppScreen.VIEW_SCAM_CALL -> currentScreen = AppScreen.SCAM_CALL_LOG
                        AppScreen.SCAM_CALL_LOG, AppScreen.CONTACT_ADMIN, AppScreen.MODEL_COMPARISON -> currentScreen = AppScreen.DASHBOARD
                        AppScreen.REGISTER, AppScreen.LOGIN, AppScreen.RESET_PASSWORD -> currentScreen = AppScreen.LANDING
                        else -> currentScreen = AppScreen.DASHBOARD
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (currentScreen == AppScreen.DASHBOARD ||
                            currentScreen == AppScreen.SCAM_CALL_LOG ||
                            currentScreen == AppScreen.CONTACT_ADMIN ||
                            currentScreen == AppScreen.MODEL_COMPARISON ||
                            currentScreen == AppScreen.VIEW_SCAM_CALL) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                tonalElevation = 8.dp
                            ) {
                                val navItems = listOf(
                                    Triple(AppScreen.DASHBOARD, "Shield", "🛡️"),
                                    Triple(AppScreen.SCAM_CALL_LOG, "Past Scams", "🚨"),
                                    Triple(AppScreen.CONTACT_ADMIN, "Support", "💬"),
                                    Triple(AppScreen.MODEL_COMPARISON, "Metrics", "📊")
                                )

                                navItems.forEach { (screen, label, icon) ->
                                    val isSelected = when (screen) {
                                        AppScreen.SCAM_CALL_LOG -> currentScreen == AppScreen.SCAM_CALL_LOG || currentScreen == AppScreen.VIEW_SCAM_CALL
                                        else -> currentScreen == screen
                                    }

                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = {
                                            if (currentScreen != screen) {
                                                currentScreen = screen
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                                            )
                                        },
                                        icon = { Text(icon) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    when (currentScreen) {
                        AppScreen.LANDING -> LandingScreen(
                            onNavigateToRegister = { currentScreen = AppScreen.REGISTER },
                            onNavigateToLogin = { currentScreen = AppScreen.LOGIN },
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.REGISTER -> RegisterScreen(
                            onNavigateToLogin = { currentScreen = AppScreen.LOGIN },
                            onNavigateToLanding = { currentScreen = AppScreen.LANDING },
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.LOGIN -> LoginScreen(
                            onNavigateToRegister = { currentScreen = AppScreen.REGISTER },
                            onNavigateToSignIn = { currentScreen = AppScreen.DASHBOARD },
                            onNavigateToForgotPassword = { currentScreen = AppScreen.RESET_PASSWORD },
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.DASHBOARD -> DashboardScreen(
                            onNavigateToViewScamCall = { currentScreen = AppScreen.SCAM_CALL_LOG },
                            onNavigateToModelComparison = { currentScreen = AppScreen.MODEL_COMPARISON },
                            onLogout = { currentScreen = AppScreen.LANDING },
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.VIEW_SCAM_CALL -> {
                            val call = selectedBlockedCall
                            ViewScamCallScreen(
                                phoneNumber = call?.phoneNumber ?: "+1 (800) 555-0199",
                                classification = call?.classification ?: "AI Voice Scam Call",
                                scamPercentage = ((call?.classificationConfidence ?: 0.85f) * 100).toInt(),
                                timestamp = if (call != null) formatCallTime(call.timestampMillis) else "Today, 14:32",
                                durationSeconds = call?.durationSeconds ?: 18,
                                onNavigateBack = { currentScreen = AppScreen.SCAM_CALL_LOG },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        AppScreen.SCAM_CALL_LOG -> ScamCallLogScreen(
                            context = this@MainActivity,
                            onNavigateToCallDetails = { call ->
                                selectedBlockedCall = call
                                currentScreen = AppScreen.VIEW_SCAM_CALL
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.CONTACT_ADMIN -> ContactAdminScreen(
                            context = this@MainActivity,
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.RESET_PASSWORD -> ResetPasswordScreen(
                            onNavigateToLogin = { currentScreen = AppScreen.LOGIN },
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.MODEL_COMPARISON -> ModelComparisonScreen(
                            onNavigateBack = { currentScreen = AppScreen.DASHBOARD },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}
