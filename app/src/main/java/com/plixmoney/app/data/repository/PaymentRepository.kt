package com.plixmoney.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.plixmoney.app.data.model.Payment
import com.plixmoney.app.data.model.PaymentStatus
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PaymentRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val paymentsCollection = firestore.collection("payments")
    
    suspend fun createPayment(payment: Payment): Result<Payment> = withContext(Dispatchers.IO) {
        try {
            val paymentDoc = paymentsCollection.document()
            val paymentWithId = payment.copy(id = paymentDoc.id)
            paymentDoc.set(paymentWithId).await()
            Result.success(paymentWithId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPaymentsByUserId(userId: String): Result<List<Payment>> = withContext(Dispatchers.IO) {
        try {
            val query = paymentsCollection
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            
            val payments = query.documents.mapNotNull { doc ->
                doc.toObject(Payment::class.java)
            }
            Result.success(payments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updatePaymentStatus(paymentId: String, status: PaymentStatus): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val updates = hashMapOf<String, Any>(
                "status" to status,
                "processedAt" to System.currentTimeMillis()
            )
            paymentsCollection.document(paymentId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getPaymentById(paymentId: String): Result<Payment?> = withContext(Dispatchers.IO) {
        try {
            val paymentDoc = paymentsCollection.document(paymentId).get().await()
            if (paymentDoc.exists()) {
                Result.success(paymentDoc.toObject(Payment::class.java))
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}