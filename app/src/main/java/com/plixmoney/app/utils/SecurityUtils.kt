package com.plixmoney.app.utils

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.*
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec
import kotlin.random.Random

object SecurityUtils {
    
    private const val HASH_ALGORITHM = "SHA-256"
    private const val SALT_LENGTH = 16
    
    /**
     * Gera um salt aleatório para hash de senha
     */
    fun generateSalt(): String {
        val random = SecureRandom()
        val salt = ByteArray(SALT_LENGTH)
        random.nextBytes(salt)
        return Base64.getEncoder().encodeToString(salt)
    }
    
    /**
     * Cria hash da senha com salt
     */
    fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance(HASH_ALGORITHM)
        val saltedPassword = password + salt
        val hashedBytes = digest.digest(saltedPassword.toByteArray())
        return Base64.getEncoder().encodeToString(hashedBytes)
    }
    
    /**
     * Verifica se a senha corresponde ao hash
     */
    fun verifyPassword(password: String, hash: String, salt: String): Boolean {
        val computedHash = hashPassword(password, salt)
        return computedHash == hash
    }
    
    /**
     * Gera um ID único para o usuário
     */
    fun generateUserId(): String {
        return UUID.randomUUID().toString()
    }
    
    /**
     * Gera um ID de sessão único
     */
    fun generateSessionId(): String {
        return UUID.randomUUID().toString()
    }
    
    /**
     * Obtém ID único do dispositivo
     */
    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown_device"
    }
    
    /**
     * Valida formato de e-mail
     */
    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    /**
     * Valida força da senha
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6 // Mínimo 6 caracteres
    }
    
    /**
     * Valida chave PIX
     */
    fun isValidPixKey(pixKey: String): Boolean {
        return when {
            pixKey.isBlank() -> false
            isValidEmail(pixKey) -> true // E-mail
            isValidCPF(pixKey) -> true // CPF
            isValidCNPJ(pixKey) -> true // CNPJ
            isValidPhone(pixKey) -> true // Telefone
            pixKey.length == 32 && pixKey.all { it.isLetterOrDigit() || it == '-' } -> true // Chave aleatória
            else -> false
        }
    }
    
    /**
     * Valida CPF
     */
    private fun isValidCPF(cpf: String): Boolean {
        val cleanCpf = cpf.replace(Regex("[^0-9]"), "")
        if (cleanCpf.length != 11) return false
        
        // Verifica se todos os dígitos são iguais
        if (cleanCpf.all { it == cleanCpf[0] }) return false
        
        // Valida dígitos verificadores
        val digits = cleanCpf.map { it.toString().toInt() }
        
        // Primeiro dígito verificador
        val sum1 = (0..8).sumOf { digits[it] * (10 - it) }
        val digit1 = ((sum1 * 10) % 11).let { if (it == 10) 0 else it }
        
        // Segundo dígito verificador
        val sum2 = (0..9).sumOf { digits[it] * (11 - it) }
        val digit2 = ((sum2 * 10) % 11).let { if (it == 10) 0 else it }
        
        return digits[9] == digit1 && digits[10] == digit2
    }
    
    /**
     * Valida CNPJ
     */
    private fun isValidCNPJ(cnpj: String): Boolean {
        val cleanCnpj = cnpj.replace(Regex("[^0-9]"), "")
        if (cleanCnpj.length != 14) return false
        
        // Verifica se todos os dígitos são iguais
        if (cleanCnpj.all { it == cleanCnpj[0] }) return false
        
        val digits = cleanCnpj.map { it.toString().toInt() }
        
        // Primeiro dígito verificador
        val weights1 = intArrayOf(5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
        val sum1 = (0..11).sumOf { digits[it] * weights1[it] }
        val digit1 = ((sum1 % 11).let { if (it < 2) 0 else 11 - it })
        
        // Segundo dígito verificador
        val weights2 = intArrayOf(6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
        val sum2 = (0..12).sumOf { digits[it] * weights2[it] }
        val digit2 = ((sum2 % 11).let { if (it < 2) 0 else 11 - it })
        
        return digits[12] == digit1 && digits[13] == digit2
    }
    
    /**
     * Valida telefone brasileiro
     */
    private fun isValidPhone(phone: String): Boolean {
        val cleanPhone = phone.replace(Regex("[^0-9]"), "")
        return cleanPhone.length in 10..11 && cleanPhone.startsWith(Regex("[1-9]"))
    }
    
    /**
     * Sanitiza entrada do usuário
     */
    fun sanitizeInput(input: String): String {
        return input.trim()
            .replace(Regex("<[^>]*>"), "") // Remove HTML tags
            .replace(Regex("[\\r\\n\\t]"), " ") // Remove quebras de linha
            .replace(Regex("\\s+"), " ") // Remove espaços múltiplos
    }
    
    /**
     * Gera token temporário para validação
     */
    fun generateValidationToken(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..32)
            .map { chars[Random.nextInt(chars.length)] }
            .joinToString("")
    }
}