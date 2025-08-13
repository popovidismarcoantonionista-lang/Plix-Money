package com.plixmoney.app.data.local.dao

import androidx.room.*
import com.plixmoney.app.data.local.entity.LoginSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LoginSessionDao {
    
    @Query("SELECT * FROM login_sessions WHERE userId = :userId AND isActive = 1 ORDER BY lastActiveTime DESC")
    suspend fun getActiveSessionsForUser(userId: String): List<LoginSessionEntity>
    
    @Query("SELECT * FROM login_sessions WHERE sessionId = :sessionId")
    suspend fun getSessionById(sessionId: String): LoginSessionEntity?
    
    @Query("SELECT * FROM login_sessions WHERE userId = :userId AND deviceId = :deviceId AND isActive = 1")
    suspend fun getActiveSessionForDevice(userId: String, deviceId: String): LoginSessionEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: LoginSessionEntity)
    
    @Update
    suspend fun updateSession(session: LoginSessionEntity)
    
    @Query("UPDATE login_sessions SET lastActiveTime = :timestamp WHERE sessionId = :sessionId")
    suspend fun updateLastActiveTime(sessionId: String, timestamp: Long)
    
    @Query("UPDATE login_sessions SET isActive = 0 WHERE sessionId = :sessionId")
    suspend fun deactivateSession(sessionId: String)
    
    @Query("UPDATE login_sessions SET isActive = 0 WHERE userId = :userId")
    suspend fun deactivateAllUserSessions(userId: String)
    
    @Query("UPDATE login_sessions SET isActive = 0 WHERE userId = :userId AND deviceId != :currentDeviceId")
    suspend fun deactivateOtherUserSessions(userId: String, currentDeviceId: String)
    
    @Query("DELETE FROM login_sessions WHERE expiresAt < :currentTime OR isActive = 0")
    suspend fun cleanupExpiredSessions(currentTime: Long = System.currentTimeMillis())
    
    @Query("SELECT COUNT(*) FROM login_sessions WHERE userId = :userId AND isActive = 1")
    suspend fun countActiveSessionsForUser(userId: String): Int
    
    @Query("SELECT * FROM login_sessions WHERE isActive = 1 AND expiresAt > :currentTime")
    fun observeActiveSessions(currentTime: Long = System.currentTimeMillis()): Flow<List<LoginSessionEntity>>
}