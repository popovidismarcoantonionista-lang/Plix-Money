package com.plixmoney.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "login_sessions")
data class LoginSessionEntity(
    @PrimaryKey
    val sessionId: String,
    val userId: String,
    val deviceId: String,
    val loginTime: Long,
    val lastActiveTime: Long,
    val expiresAt: Long,
    val isActive: Boolean = true,
    val ipAddress: String? = null,
    val deviceInfo: String? = null
) {
    companion object {
        const val SESSION_DURATION_HOURS = 24 * 7 // 7 dias
    }
    
    fun isExpired(): Boolean {
        return System.currentTimeMillis() > expiresAt
    }
    
    fun isValid(): Boolean {
        return isActive && !isExpired()
    }
}