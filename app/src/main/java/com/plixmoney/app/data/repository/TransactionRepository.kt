package com.plixmoney.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.plixmoney.app.data.model.Transaction
import com.plixmoney.app.data.model.TransactionStatus
import com.plixmoney.app.data.model.TransactionType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.datetime.Clock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    
    companion object {
        private const val TRANSACTIONS_COLLECTION = "transactions"
    }
    
    suspend fun createWithdrawalTransaction(
        userId: String,
        points: Long,
        amount: Double,
        pixKey: String
    ): Result<Transaction> {
        return try {
            val transaction = Transaction(
                id = firestore.collection(TRANSACTIONS_COLLECTION).document().id,
                userId = userId,
                type = TransactionType.WITHDRAWAL,
                points = points,
                amount = amount,
                status = TransactionStatus.PENDING,
                pixKey = pixKey,
                createdAt = Clock.System.now(),
                description = "Saque via PIX - R$ ${"%.2f".format(amount)}"
            )
            
            firestore.collection(TRANSACTIONS_COLLECTION)
                .document(transaction.id)
                .set(transaction)
                .await()
            
            Result.success(transaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun createEarningTransaction(
        userId: String,
        type: TransactionType,
        points: Long
    ): Result<Transaction> {
        return try {
            val description = when (type) {
                TransactionType.EARNING_REWARDED_VIDEO -> "Vídeo recompensado - $points pontos"
                TransactionType.EARNING_INTERSTITIAL -> "Anúncio intersticial - $points pontos"
                else -> "Ganho de pontos - $points pontos"
            }
            
            val transaction = Transaction(
                id = firestore.collection(TRANSACTIONS_COLLECTION).document().id,
                userId = userId,
                type = type,
                points = points,
                amount = 0.0,
                status = TransactionStatus.COMPLETED,
                pixKey = "",
                createdAt = Clock.System.now(),
                completedAt = Clock.System.now(),
                description = description
            )
            
            firestore.collection(TRANSACTIONS_COLLECTION)
                .document(transaction.id)
                .set(transaction)
                .await()
            
            Result.success(transaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateTransactionStatus(
        transactionId: String,
        status: TransactionStatus
    ): Result<Transaction> {
        return try {
            val updates = mutableMapOf<String, Any>("status" to status)
            
            if (status == TransactionStatus.COMPLETED) {
                updates["completedAt"] = Clock.System.now()
            }
            
            firestore.collection(TRANSACTIONS_COLLECTION)
                .document(transactionId)
                .update(updates)
                .await()
            
            val updatedDoc = firestore.collection(TRANSACTIONS_COLLECTION)
                .document(transactionId)
                .get()
                .await()
            
            val transaction = updatedDoc.toObject(Transaction::class.java)
                ?: throw Exception("Transaction not found")
            
            Result.success(transaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun observeUserTransactions(userId: String): Flow<List<Transaction>> = callbackFlow {
        val listener = firestore.collection(TRANSACTIONS_COLLECTION)
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val transactions = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Transaction::class.java)
                } ?: emptyList()
                
                trySend(transactions)
            }
        
        awaitClose { listener.remove() }
    }
    
    suspend fun getUserTransactions(userId: String): Result<List<Transaction>> {
        return try {
            val querySnapshot = firestore.collection(TRANSACTIONS_COLLECTION)
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val transactions = querySnapshot.documents.mapNotNull { doc ->
                doc.toObject(Transaction::class.java)
            }
            
            Result.success(transactions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPendingWithdrawals(userId: String): Result<List<Transaction>> {
        return try {
            val querySnapshot = firestore.collection(TRANSACTIONS_COLLECTION)
                .whereEqualTo("userId", userId)
                .whereEqualTo("type", TransactionType.WITHDRAWAL)
                .whereEqualTo("status", TransactionStatus.PENDING)
                .get()
                .await()
            
            val transactions = querySnapshot.documents.mapNotNull { doc ->
                doc.toObject(Transaction::class.java)
            }
            
            Result.success(transactions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}