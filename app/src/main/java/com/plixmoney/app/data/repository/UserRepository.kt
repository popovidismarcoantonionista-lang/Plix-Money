package com.plixmoney.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.plixmoney.app.data.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.datetime.Clock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    
    companion object {
        private const val USERS_COLLECTION = "users"
    }
    
    suspend fun createUser(name: String, email: String, pixKey: String): Result<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, "defaultPassword123").await()
            val userId = authResult.user?.uid ?: throw Exception("Failed to create user")
            
            val user = User(
                id = userId,
                name = name,
                email = email,
                pixKey = pixKey,
                points = 0,
                createdAt = Clock.System.now(),
                lastLoginAt = Clock.System.now()
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .set(user)
                .await()
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun loginUser(email: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, "defaultPassword123").await()
            val userId = authResult.user?.uid ?: throw Exception("Login failed")
            
            val userDoc = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .await()
            
            val user = userDoc.toObject(User::class.java) ?: throw Exception("User not found")
            
            // Update last login
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update("lastLoginAt", Clock.System.now())
                .await()
            
            Result.success(user.copy(lastLoginAt = Clock.System.now()))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateUserPoints(userId: String, pointsToAdd: Long): Result<User> {
        return try {
            val userRef = firestore.collection(USERS_COLLECTION).document(userId)
            
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                val currentUser = snapshot.toObject(User::class.java) ?: throw Exception("User not found")
                val newPoints = currentUser.points + pointsToAdd
                
                transaction.update(userRef, "points", newPoints)
                currentUser.copy(points = newPoints)
            }.await()
            
            val updatedUser = getUserById(userId).getOrThrow()
            Result.success(updatedUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun withdrawPoints(userId: String, pointsToWithdraw: Long): Result<User> {
        return try {
            val userRef = firestore.collection(USERS_COLLECTION).document(userId)
            
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                val currentUser = snapshot.toObject(User::class.java) ?: throw Exception("User not found")
                
                if (!currentUser.canWithdraw(pointsToWithdraw)) {
                    throw Exception("Insufficient points or minimum withdrawal not met")
                }
                
                val newPoints = currentUser.points - pointsToWithdraw
                val amountWithdrawn = pointsToWithdraw / User.POINTS_TO_REAL_RATE
                val newTotalWithdrawn = currentUser.totalWithdrawn + amountWithdrawn
                
                transaction.update(userRef, mapOf(
                    "points" to newPoints,
                    "totalWithdrawn" to newTotalWithdrawn
                ))
                
                currentUser.copy(
                    points = newPoints,
                    totalWithdrawn = newTotalWithdrawn
                )
            }.await()
            
            val updatedUser = getUserById(userId).getOrThrow()
            Result.success(updatedUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getUserById(userId: String): Result<User> {
        return try {
            val userDoc = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .await()
            
            val user = userDoc.toObject(User::class.java) ?: throw Exception("User not found")
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun observeUser(userId: String): Flow<User?> = callbackFlow {
        val listener = firestore.collection(USERS_COLLECTION)
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val user = snapshot?.toObject(User::class.java)
                trySend(user)
            }
        
        awaitClose { listener.remove() }
    }
    
    fun getCurrentUserId(): String? {
        return firebaseAuth.currentUser?.uid
    }
    
    fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }
    
    fun signOut() {
        firebaseAuth.signOut()
    }
}