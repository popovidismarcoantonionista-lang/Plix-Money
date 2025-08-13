package com.plixmoney.data

import android.app.Activity
import android.content.Context
import com.plixmoney.BuildConfig
import com.unity3d.ads.UnityAds
import com.unity3d.ads.adplayer.InterstitialAdPlayer
import com.unity3d.ads.adplayer.RewardedAdPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

interface UserRepository {
	val userState: MutableStateFlow<UserProfile?>
	suspend fun quickLogin(name: String, email: String, pixKey: String)
	suspend fun loadUser()
}

interface PointsRepository {
	val balanceState: MutableStateFlow<PointsBalance>
	suspend fun addPoints(amount: Long)
	suspend fun getBalance(userId: String): PointsBalance
	suspend fun withdraw(userId: String, valuePoints: Long): Transaction
}

interface TransactionRepository {
	val transactionsState: MutableStateFlow<List<Transaction>>
	suspend fun loadTransactions(userId: String)
	suspend fun addTransaction(tx: Transaction)
}

interface AdsRepository {
	fun preloadAds()
	fun showRewarded(activity: Activity, onReward: () -> Unit, onError: (String) -> Unit)
	fun showInterstitial(activity: Activity, onShown: () -> Unit, onError: (String) -> Unit)
}

class MockUserRepository(private val storage: RemoteStorage) : UserRepository {
	override val userState = MutableStateFlow<UserProfile?>(null)
	private val scope = CoroutineScope(Dispatchers.IO)

	override suspend fun quickLogin(name: String, email: String, pixKey: String) {
		val user = (storage.loadUser() ?: UserProfile()).copy(name = name, email = email, pixKey = pixKey, isLoggedIn = true)
		storage.saveUser(user)
		userState.emit(user)
	}

	override suspend fun loadUser() {
		val user = storage.loadUser()
		userState.emit(user)
	}
}

class MockPointsRepository(private val storage: RemoteStorage) : PointsRepository {
	override val balanceState = MutableStateFlow(PointsBalance(userId = storage.currentUserId(), points = 0))
	private val scope = CoroutineScope(Dispatchers.IO)

	init {
		scope.launch { refresh() }
	}

	private suspend fun refresh() {
		val bal = storage.loadBalance()
		balanceState.emit(bal)
	}

	override suspend fun addPoints(amount: Long) {
		val updated = storage.incrementPoints(amount)
		balanceState.emit(updated)
	}

	override suspend fun getBalance(userId: String): PointsBalance {
		return storage.loadBalance()
	}

	override suspend fun withdraw(userId: String, valuePoints: Long): Transaction {
		val bal = storage.loadBalance()
		require(valuePoints >= POINTS_PER_REAL) { "Valor mínimo de saque: 1000 pontos" }
		require(bal.points >= valuePoints) { "Saldo insuficiente" }
		val newBal = storage.incrementPoints(-valuePoints)
		balanceState.emit(newBal)
		val tx = Transaction(
			userId = userId,
			valuePoints = valuePoints,
			valueBRL = (valuePoints.toFloat() / POINTS_PER_REAL) * PAYOUT_FACTOR
		)
		storage.addTransaction(tx)
		return tx
	}
}

class MockTransactionRepository(private val storage: RemoteStorage) : TransactionRepository {
	override val transactionsState = MutableStateFlow<List<Transaction>>(emptyList())

	override suspend fun loadTransactions(userId: String) {
		transactionsState.emit(storage.listTransactions())
	}

	override suspend fun addTransaction(tx: Transaction) {
		storage.addTransaction(tx)
		transactionsState.emit(storage.listTransactions())
	}
}

// Simple remote storage abstraction (can map to Firestore in prod)
interface RemoteStorage {
	suspend fun saveUser(user: UserProfile)
	suspend fun loadUser(): UserProfile?
	fun currentUserId(): String
	suspend fun loadBalance(): PointsBalance
	suspend fun incrementPoints(delta: Long): PointsBalance
	suspend fun addTransaction(tx: Transaction)
	suspend fun listTransactions(): List<Transaction>
}

class InMemoryRemoteStorage : RemoteStorage {
	private var user: UserProfile? = null
	private var points: Long = 0
	private val transactions = mutableListOf<Transaction>()

	override suspend fun saveUser(user: UserProfile) { this.user = user }
	override suspend fun loadUser(): UserProfile? = user
	override fun currentUserId(): String = user?.id ?: "guest"
	override suspend fun loadBalance(): PointsBalance = PointsBalance(currentUserId(), points)
	override suspend fun incrementPoints(delta: Long): PointsBalance {
		points += delta
		if (points < 0) points = 0
		return PointsBalance(currentUserId(), points)
	}
	override suspend fun addTransaction(tx: Transaction) { transactions.add(tx) }
	override suspend fun listTransactions(): List<Transaction> = transactions.sortedByDescending { it.dateMillis }
}

class AppContainer(
	val userRepository: UserRepository,
	val pointsRepository: PointsRepository,
	val transactionRepository: TransactionRepository,
	val adsRepository: AdsRepository
)

fun createAppContainer(context: Context): AppContainer {
	val storage: RemoteStorage = if (BuildConfig.USE_FIREBASE) FirestoreRemoteStorage(context) else InMemoryRemoteStorage()
	val userRepo = MockUserRepository(storage)
	val pointsRepo = MockPointsRepository(storage)
	val txRepo = MockTransactionRepository(storage)
	val adsRepo = UnityAdsRepository(context)
	return AppContainer(userRepo, pointsRepo, txRepo, adsRepo)
}