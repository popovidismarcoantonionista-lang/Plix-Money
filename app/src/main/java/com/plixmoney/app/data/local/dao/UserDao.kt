package com.plixmoney.app.data.local.dao

import androidx.room.*
import com.plixmoney.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    
    @Query("SELECT * FROM users WHERE email = :email AND isActive = 1")
    suspend fun getUserByEmail(email: String): UserEntity?
    
    @Query("SELECT * FROM users WHERE id = :userId AND isActive = 1")
    suspend fun getUserById(userId: String): UserEntity?
    
    @Query("SELECT * FROM users WHERE id = :userId")
    fun observeUserById(userId: String): Flow<UserEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long
    
    @Update
    suspend fun updateUser(user: UserEntity)
    
    @Query("UPDATE users SET points = :points WHERE id = :userId")
    suspend fun updateUserPoints(userId: String, points: Long)
    
    @Query("UPDATE users SET lastLoginAt = :timestamp, loginAttempts = 0, lockedUntil = NULL WHERE id = :userId")
    suspend fun updateSuccessfulLogin(userId: String, timestamp: Long)
    
    @Query("UPDATE users SET loginAttempts = loginAttempts + 1 WHERE id = :userId")
    suspend fun incrementLoginAttempts(userId: String)
    
    @Query("UPDATE users SET loginAttempts = :attempts, lockedUntil = :lockUntil WHERE id = :userId")
    suspend fun lockUser(userId: String, attempts: Int, lockUntil: Long?)
    
    @Query("SELECT COUNT(*) FROM users WHERE email = :email")
    suspend fun countUsersByEmail(email: String): Int
    
    @Query("SELECT * FROM users WHERE isActive = 1 ORDER BY createdAt DESC")
    suspend fun getAllActiveUsers(): List<UserEntity>
    
    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUser(userId: String)
    
    @Query("UPDATE users SET isActive = 0 WHERE id = :userId")
    suspend fun deactivateUser(userId: String)
    
    @Query("UPDATE users SET isValidated = :validated WHERE id = :userId")
    suspend fun updateUserValidation(userId: String, validated: Boolean)
    
    @Query("SELECT * FROM users WHERE loginAttempts >= :maxAttempts AND lockedUntil > :currentTime")
    suspend fun getLockedUsers(maxAttempts: Int = UserEntity.MAX_LOGIN_ATTEMPTS, currentTime: Long = System.currentTimeMillis()): List<UserEntity>
    
    @Query("UPDATE users SET loginAttempts = 0, lockedUntil = NULL WHERE lockedUntil <= :currentTime")
    suspend fun unlockExpiredUsers(currentTime: Long = System.currentTimeMillis())
}