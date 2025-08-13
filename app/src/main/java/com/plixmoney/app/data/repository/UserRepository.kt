package com.plixmoney.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.plixmoney.app.data.model.User
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val usersCollection = firestore.collection("users")
    
    suspend fun createUser(user: User): Result<User> = withContext(Dispatchers.IO) {
        try {
            val userDoc = usersCollection.document(user.id)
            userDoc.set(user).await()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserById(userId: String): Result<User?> = withContext(Dispatchers.IO) {
        try {
            val userDoc = usersCollection.document(userId).get().await()
            if (userDoc.exists()) {
                Result.success(userDoc.toObject(User::class.java))
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateUserPoints(userId: String, newPoints: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            usersCollection.document(userId).update("points", newPoints).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun addPointsToUser(userId: String, pointsToAdd: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val user = getUserById(userId).getOrNull()
            if (user != null) {
                val newPoints = user.points + pointsToAdd
                updateUserPoints(userId, newPoints)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Usuário não encontrado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getCurrentUser(): User? {
        val currentUser = auth.currentUser
        return if (currentUser != null) {
            getUserById(currentUser.uid).getOrNull()
        } else null
    }
}