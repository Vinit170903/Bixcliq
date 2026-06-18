package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.ui.ClassroomViewModel
import com.example.ui.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ClassroomViewModel = viewModel()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val context = LocalContext.current

                // Listen to statusMessage flow from Room database repository
                val statusMessage by viewModel.statusMessage.collectAsState()
                LaunchedEffect(statusMessage) {
                    statusMessage?.let { msg ->
                        scope.launch {
                            snackbarHostState.showSnackbar(msg)
                            viewModel.clearStatusMessage()
                        }
                    }
                }

                // Simple state-based Backstack Navigation system
                val backStack = remember { mutableStateListOf(Screen.login) }
                val currentScreen = backStack.last()

                fun navigateTo(screen: Screen) {
                    backStack.add(screen)
                }

                fun navigateBack() {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    } else {
                        Toast.makeText(context, "Closing application...", Toast.LENGTH_SHORT).show()
                    }
                }

                // Intercept back gesture natively
                BackHandler {
                    navigateBack()
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            Screen.login -> {
                                LoginScreen(
                                    viewModel = viewModel,
                                    onNavigateNext = { navigateTo(Screen.dashboard) }
                                )
                            }
                            Screen.dashboard -> {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateTo = { screen -> navigateTo(screen) }
                                )
                            }
                            Screen.student_management -> {
                                StudentManagementScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navigateBack() }
                                )
                            }
                            Screen.qr_generator -> {
                                QRGeneratorScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navigateBack() }
                                )
                            }
                            Screen.quiz_creation -> {
                                QuizCreationScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navigateBack() }
                                )
                            }
                            Screen.live_scanner -> {
                                LiveScannerScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navigateBack() },
                                    onNavigateToResults = { navigateTo(Screen.results) }
                                )
                            }
                            Screen.results -> {
                                ResultsScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        // Clear backstack to dashboard to avoid looping back to active scanning session
                                        backStack.clear()
                                        backStack.addAll(listOf(Screen.login, Screen.dashboard))
                                    },
                                    onNavigateToAnalytics = { navigateTo(Screen.analytics_dashboard) }
                                )
                            }
                            Screen.analytics_dashboard -> {
                                AnalyticsDashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navigateBack() }
                                )
                            }
                            Screen.reports -> {
                                ReportsScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navigateBack() }
                                )
                            }
                            Screen.settings -> {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navigateBack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
