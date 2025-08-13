package com.plixmoney

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.plixmoney.data.AppContainer
import com.plixmoney.data.createAppContainer
import com.plixmoney.ui.screens.DashboardScreen
import com.plixmoney.ui.screens.EarningsScreen
import com.plixmoney.ui.screens.HistoryScreen
import com.plixmoney.ui.screens.LoginScreen
import com.plixmoney.ui.screens.WithdrawScreen
import com.plixmoney.ui.screens.WelcomeScreen
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.UnityAds

class MainActivity : ComponentActivity() {
	private lateinit var appContainer: AppContainer

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()

		appContainer = createAppContainer(applicationContext)

		initializeUnityAds()

		setContent {
			MaterialTheme {
				Surface(color = MaterialTheme.colorScheme.background) {
					PlixApp(appContainer)
				}
			}
		}
	}

	private fun initializeUnityAds() {
		val gameId = BuildConfig.UNITY_GAME_ID
		UnityAds.initialize(
			this,
			gameId,
			BuildConfig.UNITY_TEST_MODE,
			object : IUnityAdsInitializationListener {
				override fun onInitializationComplete() {
					appContainer.adsRepository.preloadAds()
				}
				override fun onInitializationFailed(error: UnityAds.UnityAdsInitializationError?, message: String?) {}
			}
		)
	}
}

@Composable
fun PlixApp(appContainer: AppContainer) {
	val navController: NavHostController = rememberNavController()
	val userState by appContainer.userRepository.userState.collectAsState()

	LaunchedEffect(Unit) {
		appContainer.userRepository.loadUser()
	}

	NavHost(
		navController = navController,
		startDestination = if (userState?.isLoggedIn == true) Routes.Dashboard else Routes.Welcome
	) {
		composable(Routes.Welcome) {
			WelcomeScreen(
				onStart = { navController.navigate(Routes.Auth) }
			)
		}
		composable(Routes.Auth) {
			LoginScreen(
				repository = appContainer.userRepository,
				onContinue = { navController.navigate(Routes.Dashboard) }
			)
		}
		composable(Routes.Dashboard) {
			DashboardScreen(
				repository = appContainer.pointsRepository,
				onEarn = { navController.navigate(Routes.Earnings) },
				onWithdraw = { navController.navigate(Routes.Withdraw) },
				onHistory = { navController.navigate(Routes.History) }
			)
		}
		composable(Routes.Earnings) {
			EarningsScreen(
				repository = appContainer.pointsRepository,
				adsRepository = appContainer.adsRepository,
				onBack = { navController.popBackStack() }
			)
		}
		composable(Routes.Withdraw) {
			WithdrawScreen(
				repository = appContainer.pointsRepository,
				userRepository = appContainer.userRepository,
				onBack = { navController.popBackStack() }
			)
		}
		composable(Routes.History) {
			HistoryScreen(
				repository = appContainer.transactionRepository,
				onBack = { navController.popBackStack() }
			)
		}
	}
}

object Routes {
	const val Welcome = "welcome"
	const val Auth = "auth"
	const val Dashboard = "dashboard"
	const val Earnings = "earnings"
	const val Withdraw = "withdraw"
	const val History = "history"
}