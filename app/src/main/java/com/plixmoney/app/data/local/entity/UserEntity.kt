package com.plixmoney.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val passwordHash: String, // Hash da senha para segurança
    val pixKey: String,
    val points: Long = 0,
    val totalEarned: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    val isActive: Boolean = true,
    val isValidated: Boolean = false, // Validação adicional
    val createdAt: Long, // Timestamp
    val lastLoginAt: Long? = null,
    val loginAttempts: Int = 0, // Controle de tentativas de login
    val lockedUntil: Long? = null // Bloqueio temporário após muitas tentativas
) {
    companion object {
        const val MAX_LOGIN_ATTEMPTS = 5
        const val LOCK_DURATION_MINUTES = 30
    }
    
    fun isLocked(): Boolean {
        return lockedUntil != null && lockedUntil > System.currentTimeMillis()
    }
    
    fun canAttemptLogin(): Boolean {
        return isActive && !isLocked()
    }
}