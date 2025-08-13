package com.plixmoney.app.data.repository

import android.content.Context
import com.plixmoney.app.data.local.dao.LoginSessionDao
import com.plixmoney.app.data.local.dao.UserDao
import com.plixmoney.app.data.local.entity.LoginSessionEntity
import com.plixmoney.app.data.local.entity.UserEntity
import com.plixmoney.app.data.model.User
import com.plixmoney.app.utils.SecurityUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalUserRepository @Inject constructor(
    private val userDao: UserDao,
    private val loginSessionDao: LoginSessionDao,
    @ApplicationContext private val context: Context
) {
    
    // Cache da sessão atual
    private var currentSession: LoginSessionEntity? = null
    private var currentUser: UserEntity? = null
    
    /**
     * Registra um novo usuário
     */
    suspend fun registerUser(
        name: String,
        email: String,
        password: String,
        pixKey: String
    ): Result<User> {
        return try {
            // Validações
            val sanitizedName = SecurityUtils.sanitizeInput(name)
            val sanitizedEmail = SecurityUtils.sanitizeInput(email).lowercase()
            val sanitizedPixKey = SecurityUtils.sanitizeInput(pixKey)
            
            when {
                sanitizedName.isBlank() -> throw Exception("Nome é obrigatório")
                !SecurityUtils.isValidEmail(sanitizedEmail) -> throw Exception("E-mail inválido")
                !SecurityUtils.isValidPassword(password) -> throw Exception("Senha deve ter pelo menos 6 caracteres")
                !SecurityUtils.isValidPixKey(sanitizedPixKey) -> throw Exception("Chave PIX inválida")
                userDao.countUsersByEmail(sanitizedEmail) > 0 -> throw Exception("E-mail já cadastrado")
            }
            
            // Gerar salt e hash da senha
            val salt = SecurityUtils.generateSalt()
            val passwordHash = SecurityUtils.hashPassword(password, salt)
            val fullPasswordHash = "$salt:$passwordHash" // Armazena salt:hash
            
            // Criar usuário
            val userId = SecurityUtils.generateUserId()
            val userEntity = UserEntity(
                id = userId,
                name = sanitizedName,
                email = sanitizedEmail,
                passwordHash = fullPasswordHash,
                pixKey = sanitizedPixKey,
                points = 0,
                totalEarned = 0.0,
                totalWithdrawn = 0.0,
                isActive = true,
                isValidated = true, // Auto-validado para simplificar
                createdAt = System.currentTimeMillis(),
                lastLoginAt = null,
                loginAttempts = 0,
                lockedUntil = null
            )
            
            userDao.insertUser(userEntity)
            
            // Criar sessão inicial
            val session = createSession(userEntity)
            currentSession = session
            currentUser = userEntity
            
            Result.success(userEntity.toUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Realiza login do usuário
     */
    suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            val sanitizedEmail = SecurityUtils.sanitizeInput(email).lowercase()
            
            // Buscar usuário
            val userEntity = userDao.getUserByEmail(sanitizedEmail)
                ?: throw Exception("E-mail ou senha incorretos")
            
            // Verificar se pode tentar login
            if (!userEntity.canAttemptLogin()) {
                if (userEntity.isLocked()) {
                    val remainingTime = (userEntity.lockedUntil!! - System.currentTimeMillis()) / 1000 / 60
                    throw Exception("Conta bloqueada. Tente novamente em $remainingTime minutos.")
                }
                throw Exception("Conta desativada")
            }
            
            // Verificar senha
            val (salt, hash) = userEntity.passwordHash.split(":")
            if (!SecurityUtils.verifyPassword(password, hash, salt)) {
                // Incrementar tentativas de login
                userDao.incrementLoginAttempts(userEntity.id)
                
                val newAttempts = userEntity.loginAttempts + 1
                if (newAttempts >= UserEntity.MAX_LOGIN_ATTEMPTS) {
                    val lockUntil = System.currentTimeMillis() + 
                            TimeUnit.MINUTES.toMillis(UserEntity.LOCK_DURATION_MINUTES.toLong())
                    userDao.lockUser(userEntity.id, newAttempts, lockUntil)
                    throw Exception("Muitas tentativas incorretas. Conta bloqueada por ${UserEntity.LOCK_DURATION_MINUTES} minutos.")
                }
                
                throw Exception("E-mail ou senha incorretos")
            }
            
            // Login bem-sucedido
            userDao.updateSuccessfulLogin(userEntity.id, System.currentTimeMillis())
            
            // Criar nova sessão
            val updatedUser = userEntity.copy(
                lastLoginAt = System.currentTimeMillis(),
                loginAttempts = 0,
                lockedUntil = null
            )
            
            val session = createSession(updatedUser)
            currentSession = session
            currentUser = updatedUser
            
            Result.success(updatedUser.toUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Cria uma nova sessão de login
     */
    private suspend fun createSession(user: UserEntity): LoginSessionEntity {
        val deviceId = SecurityUtils.getDeviceId(context)
        
        // Desativar sessões antigas do mesmo dispositivo
        loginSessionDao.deactivateOtherUserSessions(user.id, deviceId)
        
        val session = LoginSessionEntity(
            sessionId = SecurityUtils.generateSessionId(),
            userId = user.id,
            deviceId = deviceId,
            loginTime = System.currentTimeMillis(),
            lastActiveTime = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + 
                    TimeUnit.HOURS.toMillis(LoginSessionEntity.SESSION_DURATION_HOURS.toLong()),
            isActive = true,
            deviceInfo = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"
        )
        
        loginSessionDao.insertSession(session)
        return session
    }
    
    /**
     * Verifica se há uma sessão válida
     */
    suspend fun isUserLoggedIn(): Boolean {
        cleanupExpiredSessions()
        
        currentSession?.let { session ->
            if (session.isValid()) {
                // Atualizar última atividade
                loginSessionDao.updateLastActiveTime(session.sessionId, System.currentTimeMillis())
                return true
            }
        }
        
        // Tentar encontrar sessão válida no banco
        val deviceId = SecurityUtils.getDeviceId(context)
        val activeSessions = loginSessionDao.getActiveSessionsForUser(currentUser?.id ?: "")
        
        activeSessions.forEach { session ->
            if (session.deviceId == deviceId && session.isValid()) {
                currentSession = session
                currentUser = userDao.getUserById(session.userId)
                loginSessionDao.updateLastActiveTime(session.sessionId, System.currentTimeMillis())
                return true
            }
        }
        
        return false
    }
    
    /**
     * Obtém o usuário atual
     */
    suspend fun getCurrentUser(): User? {
        if (!isUserLoggedIn()) return null
        
        currentUser?.let { user ->
            // Atualizar dados do usuário do banco
            val updatedUser = userDao.getUserById(user.id)
            currentUser = updatedUser
            return updatedUser?.toUser()
        }
        
        return null
    }
    
    /**
     * Observa mudanças no usuário atual
     */
    fun observeCurrentUser(): Flow<User?> {
        val userId = currentUser?.id ?: return kotlinx.coroutines.flow.flowOf(null)
        return userDao.observeUserById(userId).map { it?.toUser() }
    }
    
    /**
     * Atualiza pontos do usuário
     */
    suspend fun updateUserPoints(userId: String, pointsToAdd: Long): Result<User> {
        return try {
            val user = userDao.getUserById(userId)
                ?: throw Exception("Usuário não encontrado")
            
            val newPoints = user.points + pointsToAdd
            userDao.updateUserPoints(userId, newPoints)
            
            val updatedUser = userDao.getUserById(userId)!!
            currentUser = updatedUser
            
            Result.success(updatedUser.toUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Realiza saque de pontos
     */
    suspend fun withdrawPoints(userId: String, pointsToWithdraw: Long): Result<User> {
        return try {
            val user = userDao.getUserById(userId)
                ?: throw Exception("Usuário não encontrado")
            
            if (!user.canWithdraw(pointsToWithdraw)) {
                throw Exception("Saldo insuficiente ou valor mínimo não atingido")
            }
            
            val newPoints = user.points - pointsToWithdraw
            val amountWithdrawn = pointsToWithdraw / User.POINTS_TO_REAL_RATE
            val newTotalWithdrawn = user.totalWithdrawn + amountWithdrawn
            
            val updatedUser = user.copy(
                points = newPoints,
                totalWithdrawn = newTotalWithdrawn
            )
            
            userDao.updateUser(updatedUser)
            currentUser = updatedUser
            
            Result.success(updatedUser.toUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Faz logout do usuário
     */
    suspend fun logout() {
        currentSession?.let { session ->
            loginSessionDao.deactivateSession(session.sessionId)
        }
        currentSession = null
        currentUser = null
    }
    
    /**
     * Desativa todas as sessões do usuário
     */
    suspend fun logoutAllDevices() {
        currentUser?.let { user ->
            loginSessionDao.deactivateAllUserSessions(user.id)
        }
        currentSession = null
        currentUser = null
    }
    
    /**
     * Limpa sessões expiradas
     */
    suspend fun cleanupExpiredSessions() {
        loginSessionDao.cleanupExpiredSessions()
        userDao.unlockExpiredUsers()
    }
    
    /**
     * Obtém ID do usuário atual
     */
    fun getCurrentUserId(): String? {
        return currentUser?.id
    }
    
    /**
     * Valida se um usuário existe e está ativo
     */
    suspend fun validateUser(userId: String): Boolean {
        val user = userDao.getUserById(userId)
        return user != null && user.isActive && user.isValidated
    }
    
    /**
     * Obtém estatísticas de sessões ativas
     */
    suspend fun getActiveSessionsCount(): Int {
        val userId = currentUser?.id ?: return 0
        return loginSessionDao.countActiveSessionsForUser(userId)
    }
}

/**
 * Extensão para converter UserEntity em User
 */
private fun UserEntity.toUser(): User {
    return User(
        id = this.id,
        name = this.name,
        email = this.email,
        pixKey = this.pixKey,
        points = this.points,
        totalEarned = this.totalEarned,
        totalWithdrawn = this.totalWithdrawn,
        createdAt = if (this.createdAt > 0) Instant.fromEpochMilliseconds(this.createdAt) else null,
        lastLoginAt = this.lastLoginAt?.let { Instant.fromEpochMilliseconds(it) }
    )
}

/**
 * Extensão para verificar se pode sacar
 */
private fun UserEntity.canWithdraw(pointsToWithdraw: Long): Boolean {
    return points >= pointsToWithdraw && pointsToWithdraw >= 1000
}