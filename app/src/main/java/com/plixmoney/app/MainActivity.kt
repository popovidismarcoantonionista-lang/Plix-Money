package com.plixmoney.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.plixmoney.app.data.repository.LocalUserRepository
import com.plixmoney.app.ui.screens.auth.AuthScreen
import com.plixmoney.app.ui.screens.dashboard.DashboardScreen
import com.plixmoney.app.ui.screens.earnings.EarningsScreen
import com.plixmoney.app.ui.screens.history.HistoryScreen
import com.plixmoney.app.ui.screens.welcome.WelcomeScreen
import com.plixmoney.app.ui.screens.withdrawal.WithdrawalScreen
import com.plixmoney.app.ui.theme.PlixMoneyTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var localUserRepository: LocalUserRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Limpeza de sessões expiradas na inicialização
        lifecycleScope.launch {
            localUserRepository.cleanupExpiredSessions()
        }
        
        setContent {
            PlixMoneyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PlixMoneyApp(localUserRepository = localUserRepository)
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Atualizar última atividade da sessão
        lifecycleScope.launch {
            if (localUserRepository.isUserLoggedIn()) {
                // A própria verificação já atualiza a última atividade
            }
        }
    }
}

@Composable
fun PlixMoneyApp(
    localUserRepository: LocalUserRepository,
    navController: NavHostController = rememberNavController()
) {
    // Estado para controlar se o usuário está logado
    var isUserLoggedIn by remember { mutableStateOf(false) }
    var isCheckingLogin by remember { mutableStateOf(true) }
    
    // Verificar login na inicialização
    LaunchedEffect(Unit) {
        isUserLoggedIn = localUserRepository.isUserLoggedIn()
        isCheckingLogin = false
    }
    
    if (isCheckingLogin) {
        // Mostrar tela de loading enquanto verifica o login
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            // Pode adicionar um loading spinner aqui se desejar
        }
        return
    }
    
    NavHost(
        navController = navController,
        startDestination = if (isUserLoggedIn) "dashboard" else "welcome"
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
                    isUserLoggedIn = true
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