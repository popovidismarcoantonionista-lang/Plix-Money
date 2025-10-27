package com.plixmoney.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.plixmoney.app.data.repository.UserRepository
import com.plixmoney.app.ui.screens.auth.AuthScreen
import com.plixmoney.app.ui.screens.dashboard.DashboardScreen
import com.plixmoney.app.ui.screens.earnings.EarningsScreen
import com.plixmoney.app.ui.screens.history.HistoryScreen
import com.plixmoney.app.ui.screens.welcome.WelcomeScreen
import com.plixmoney.app.ui.screens.withdrawal.WithdrawalScreen
import com.plixmoney.app.ui.theme.PlixMoneyTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var userRepository: UserRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlixMoneyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PlixMoneyApp(userRepository = userRepository)
                }
            }
        }
    }
}

@Composable
fun PlixMoneyApp(
    userRepository: UserRepository,
    navController: NavHostController = rememberNavController()
) {
    val isUserLoggedIn = remember { mutableStateOf(userRepository.isUserLoggedIn()) }
    
    NavHost(
        navController = navController,
        startDestination = if (isUserLoggedIn.value) "dashboard" else "welcome"
    ) {
        composable("welcome") {
            WelcomeScreen(
                onStartClick = {
                    navController.navigate("auth") {
                        popUpTo("welcome") { inclusive = true }
                    }
                }
            )
        }
        
        composable("auth") {
            AuthScreen(
                onAuthSuccess = {
                    isUserLoggedIn.value = true
                    navController.navigate("dashboard") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }
        
        composable("dashboard") {
            DashboardScreen(
                onEarnPointsClick = {
                    navController.navigate("earnings")
                },
                onWithdrawClick = {
                    navController.navigate("withdrawal")
                },
                onHistoryClick = {
                    navController.navigate("history")
                }
            )
        }
        
        composable("earnings") {
            EarningsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("withdrawal") {
            WithdrawalScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("history") {
            HistoryScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}