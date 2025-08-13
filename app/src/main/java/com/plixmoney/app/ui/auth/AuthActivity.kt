package com.plixmoney.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.plixmoney.app.R
import com.plixmoney.app.data.model.User
import com.plixmoney.app.data.repository.UserRepository
import com.plixmoney.app.databinding.ActivityAuthBinding
import com.plixmoney.app.ui.main.MainActivity
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAuthBinding
    private val auth = FirebaseAuth.getInstance()
    private val userRepository = UserRepository()
    private var isLoginMode = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupViews()
        setupAuthStateListener()
    }
    
    private fun setupViews() {
        binding.btnAuth.setOnClickListener {
            if (isLoginMode) {
                performLogin()
            } else {
                performRegister()
            }
        }
        
        binding.btnSwitchMode.setOnClickListener {
            toggleAuthMode()
        }
        
        binding.btnQuickLogin.setOnClickListener {
            performQuickLogin()
        }
    }
    
    private fun setupAuthStateListener() {
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                // Usuário já está logado, ir para a tela principal
                startMainActivity()
            }
        }
    }
    
    private fun toggleAuthMode() {
        isLoginMode = !isLoginMode
        
        if (isLoginMode) {
            binding.tvTitle.text = getString(R.string.auth_login_title)
            binding.btnAuth.text = getString(R.string.auth_login_button)
            binding.btnSwitchMode.text = getString(R.string.auth_switch_to_register)
            binding.tilName.visibility = View.GONE
        } else {
            binding.tvTitle.text = getString(R.string.auth_title)
            binding.btnAuth.text = getString(R.string.auth_register_button)
            binding.btnSwitchMode.text = getString(R.string.auth_switch_to_login)
            binding.tilName.visibility = View.VISIBLE
        }
    }
    
    private fun performRegister() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val pixKey = binding.etPixKey.text.toString().trim()
        
        if (validateInputs(name, email, pixKey)) {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnAuth.isEnabled = false
            
            lifecycleScope.launch {
                try {
                    val result = auth.createUserWithEmailAndPassword(email, generatePassword(email))
                    result.user?.let { firebaseUser ->
                        val user = User(
                            id = firebaseUser.uid,
                            name = name,
                            email = email,
                            pixKey = pixKey,
                            points = 0
                        )
                        
                        userRepository.createUser(user)
                        Toast.makeText(this@AuthActivity, "Conta criada com sucesso!", Toast.LENGTH_SHORT).show()
                        startMainActivity()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@AuthActivity, "Erro ao criar conta: ${e.message}", Toast.LENGTH_SHORT).show()
                } finally {
                    binding.progressBar.visibility = View.GONE
                    binding.btnAuth.isEnabled = true
                }
            }
        }
    }
    
    private fun performLogin() {
        val email = binding.etEmail.text.toString().trim()
        val pixKey = binding.etPixKey.text.toString().trim()
        
        if (validateInputs("", email, pixKey)) {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnAuth.isEnabled = false
            
            lifecycleScope.launch {
                try {
                    val password = generatePassword(email)
                    val result = auth.signInWithEmailAndPassword(email, password)
                    result.user?.let {
                        Toast.makeText(this@AuthActivity, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show()
                        startMainActivity()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@AuthActivity, "Erro no login: ${e.message}", Toast.LENGTH_SHORT).show()
                } finally {
                    binding.progressBar.visibility = View.GONE
                    binding.btnAuth.isEnabled = true
                }
            }
        }
    }
    
    private fun performQuickLogin() {
        // Login rápido para teste - usar email padrão
        val email = "teste@plixmoney.com"
        val password = generatePassword(email)
        
        binding.progressBar.visibility = View.VISIBLE
        binding.btnAuth.isEnabled = false
        
        lifecycleScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, password)
                if (result.user != null) {
                    Toast.makeText(this@AuthActivity, "Login rápido realizado!", Toast.LENGTH_SHORT).show()
                    startMainActivity()
                } else {
                    // Se não existir, criar usuário de teste
                    performQuickRegister(email)
                }
            } catch (e: Exception) {
                // Usuário não existe, criar
                performQuickRegister(email)
            }
        }
    }
    
    private fun performQuickRegister(email: String) {
        lifecycleScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, generatePassword(email))
                result.user?.let { firebaseUser ->
                    val user = User(
                        id = firebaseUser.uid,
                        name = "Usuário Teste",
                        email = email,
                        pixKey = "teste@plixmoney.com",
                        points = 100 // Pontos iniciais para teste
                    )
                    
                    userRepository.createUser(user)
                    Toast.makeText(this@AuthActivity, "Conta de teste criada!", Toast.LENGTH_SHORT).show()
                    startMainActivity()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AuthActivity, "Erro ao criar conta de teste: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnAuth.isEnabled = true
            }
        }
    }
    
    private fun validateInputs(name: String, email: String, pixKey: String): Boolean {
        if (!isLoginMode && name.isEmpty()) {
            binding.tilName.error = "Nome é obrigatório"
            return false
        }
        
        if (email.isEmpty()) {
            binding.tilEmail.error = "E-mail é obrigatório"
            return false
        }
        
        if (pixKey.isEmpty()) {
            binding.tilPixKey.error = "Chave Pix é obrigatória"
            return false
        }
        
        return true
    }
    
    private fun generatePassword(email: String): String {
        // Gerar senha baseada no email para facilitar testes
        return "plix${email.hashCode().toString().replace("-", "")}"
    }
    
    private fun startMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}