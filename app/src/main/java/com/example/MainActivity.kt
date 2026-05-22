package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.RentMapScreen
import com.example.viewmodel.RentMapViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: RentMapViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                
                // Track internal splash-to-onboarding routing state
                var isSplashActive by remember { mutableStateOf(true) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen) {
                        RentMapScreen.SPLASH -> {
                            if (isSplashActive) {
                                SplashOnboardingScreen(
                                    currentStep = "SPLASH",
                                    onFinishedSplash = {
                                        isSplashActive = false
                                    },
                                    onFinishedOnboarding = {}
                                )
                            } else {
                                SplashOnboardingScreen(
                                    currentStep = "ONBOARDING",
                                    onFinishedSplash = {},
                                    onFinishedOnboarding = {
                                        viewModel.switchScreen(RentMapScreen.LOGIN)
                                    }
                                )
                            }
                        }
                        
                        RentMapScreen.ONBOARDING -> {
                            SplashOnboardingScreen(
                                currentStep = "ONBOARDING",
                                onFinishedSplash = {},
                                onFinishedOnboarding = {
                                    viewModel.switchScreen(RentMapScreen.LOGIN)
                                }
                            )
                        }

                        RentMapScreen.LOGIN -> {
                            LoginRegisterScreen(
                                onLoginSuccess = { name, email, role ->
                                    viewModel.registerMockUser(name, email, role)
                                }
                            )
                        }

                        RentMapScreen.MAP_EXPLORER -> {
                            MapExplorerScreen(
                                viewModel = viewModel,
                                onNavigateToDetails = { property ->
                                    viewModel.selectProperty(property)
                                    viewModel.switchScreen(RentMapScreen.PROPERTY_DETAIL)
                                },
                                onNavigateToChat = { property ->
                                    viewModel.startChatSession(property)
                                }
                            )
                        }

                        RentMapScreen.PROPERTY_DETAIL -> {
                            PropertyDetailScreen(
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.goBack()
                                },
                                onNavigateToChat = { property ->
                                    viewModel.startChatSession(property)
                                }
                            )
                        }

                        RentMapScreen.ADD_PROPERTY -> {
                            AddPropertyScreen(
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.goBack()
                                }
                            )
                        }

                        RentMapScreen.CHAT_ROOM -> {
                            ChatScreen(
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.goBack()
                                }
                            )
                        }

                        RentMapScreen.FAVORITES -> {
                            FavoritesScreen(
                                viewModel = viewModel,
                                onNavigateToDetails = { property ->
                                    viewModel.selectProperty(property)
                                    viewModel.switchScreen(RentMapScreen.PROPERTY_DETAIL)
                                },
                                onBack = {
                                    viewModel.goBack()
                                }
                            )
                        }

                        RentMapScreen.NOTIFICATIONS -> {
                            NotificationsScreen(
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.goBack()
                                }
                            )
                        }

                        RentMapScreen.PROFILE -> {
                            ProfileScreen(
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.goBack()
                                }
                            )
                        }

                        RentMapScreen.ADMIN_DASHBOARD -> {
                            AdminDashboardScreen(
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.goBack()
                                }
                            )
                        }
                        
                        else -> {
                            // Stable defensive fallback
                            viewModel.switchScreen(RentMapScreen.MAP_EXPLORER)
                        }
                    }
                }
            }
        }
    }
}
