package com.tionix.rms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tionix.rms.features.workflow.WorkflowViewModel
import com.tionix.rms.model.WorkflowType
import com.tionix.rms.ui.screens.*
import com.tionix.rms.ui.theme.RmsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RmsTheme {
                RMSAppNavigation()
            }
        }
    }
}

@Composable
fun RMSAppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onTimeout = {
                navController.navigate("login") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("login") {
            LoginScreen(onLoginSuccess = {
                navController.navigate("user_selection") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("user_selection") {
            UserSelectionScreen(onUserSelected = { _ ->
                navController.navigate("dashboard") {
                    popUpTo("user_selection") { inclusive = true }
                }
            })
        }
        composable("dashboard") {
            DashboardScreen(
                onWorkflowSelected = { workflow ->
                    navController.navigate("scanner/${workflow.name}")
                },
                onNavigateToDashboard = {
                    // Already here
                },
                onNavigateToHistory = {
                    navController.navigate("history") {
                        popUpTo("dashboard") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToSettings = {
                    navController.navigate("settings") {
                        popUpTo("dashboard") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
        composable("scanner/{workflowType}") { backStackEntry ->
            val typeStr = backStackEntry.arguments?.getString("workflowType")
            val workflowType = try {
                WorkflowType.valueOf(typeStr ?: "FRESH_BOX_TO_LOCATION")
            } catch (e: IllegalArgumentException) {
                WorkflowType.FRESH_BOX_TO_LOCATION
            }
            val workflowViewModel: WorkflowViewModel = hiltViewModel()
            GenericScannerScreen(
                workflowType = workflowType,
                viewModel = workflowViewModel,
                onComplete = {
                    navController.navigate("summary") {
                        popUpTo("scanner/{workflowType}") { inclusive = true }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("summary") {
            SummaryScreen(onDone = {
                navController.navigate("dashboard") {
                    popUpTo("dashboard") { inclusive = true }
                }
            })
        }
        composable("history") {
            HistoryScreen(
                onNavigateToDashboard = {
                    navController.navigate("dashboard") {
                        popUpTo("dashboard") { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToHistory = {},
                onNavigateToSettings = {
                    navController.navigate("settings") {
                        popUpTo("dashboard") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
        composable("settings") {
            SettingsScreen(
                onNavigateToDashboard = {
                    navController.navigate("dashboard") {
                        popUpTo("dashboard") { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateToHistory = {
                    navController.navigate("history") {
                        popUpTo("dashboard") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToSettings = {}
            )
        }
    }
}