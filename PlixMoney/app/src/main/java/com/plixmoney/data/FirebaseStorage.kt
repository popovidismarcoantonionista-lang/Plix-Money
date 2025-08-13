package com.plixmoney.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreRemoteStorage(context: Context) : RemoteStorage {
	private val app by lazy { FirebaseApp.initializeApp(context) }
	private val auth by lazy { FirebaseAuth.getInstance() }
	private val db by lazy { FirebaseFirestore.getInstance() }

	private suspend fun ensureAuth() {
		if (auth.currentUser == null) {
			auth.signInAnonymously().await()
		}
	}

	override suspend fun saveUser(user: UserProfile) {
		ensureAuth()
		val uid = currentUserId()
		db.collection("users").document(uid).set(
			mapOf(
				"id" to uid,
				"name" to user.name,
				"email" to user.email,
				"pixKey" to user.pixKey,
				"isLoggedIn" to true
			)
		).await()
	}

	override suspend fun loadUser(): UserProfile? {
		ensureAuth()
		val uid = currentUserId()
		val snap = db.collection("users").document(uid).get().await()
		return if (snap.exists()) {
			UserProfile(
				id = uid,
				name = snap.getString("name") ?: "",
				email = snap.getString("email") ?: "",
				pixKey = snap.getString("pixKey") ?: "",
				isLoggedIn = snap.getBoolean("isLoggedIn") ?: true
			)
		} else null
	}

	override fun currentUserId(): String = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"

	override suspend fun loadBalance(): PointsBalance {
		ensureAuth()
		val uid = currentUserId()
		val doc = db.collection("balances").document(uid).get().await()
		val points = doc.getLong("points") ?: 0L
		return PointsBalance(userId = uid, points = points)
	}

	override suspend fun incrementPoints(delta: Long): PointsBalance {
		ensureAuth()
		val uid = currentUserId()
		val ref = db.collection("balances").document(uid)
		db.runTransaction { tr ->
			val snap = tr.get(ref)
			val current = (snap.getLong("points") ?: 0L) + delta
			val fixed = if (current < 0) 0L else current
			tr.set(ref, mapOf("points" to fixed))
			null
		}.await()
		return loadBalance()
	}

	override suspend fun addTransaction(tx: Transaction) {
		ensureAuth()
		val uid = currentUserId()
		db.collection("transactions").document(uid).collection("txs").document(tx.id).set(
			mapOf(
				"id" to tx.id,
				"userId" to uid,
				"dateMillis" to tx.dateMillis,
				"valuePoints" to tx.valuePoints,
				"valueBRL" to tx.valueBRL,
				"status" to tx.status.name
			)
		).await()
	}

	override suspend fun listTransactions(): List<Transaction> {
		ensureAuth()
		val uid = currentUserId()
		val snap = db.collection("transactions").document(uid).collection("txs").orderBy("dateMillis", com.google.firebase.firestore.Query.Direction.DESCENDING).get().await()
		return snap.documents.map { d ->
			Transaction(
				id = d.getString("id") ?: "",
				userId = uid,
				dateMillis = d.getLong("dateMillis") ?: 0L,
				valuePoints = d.getLong("valuePoints") ?: 0L,
				valueBRL = (d.getDouble("valueBRL") ?: 0.0).toFloat(),
				status = runCatching { PaymentStatus.valueOf(d.getString("status") ?: "PENDING") }.getOrDefault(PaymentStatus.PENDING)
			)
		}
	}
}