package com.plixmoney.app.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.plixmoney.app.R
import com.plixmoney.app.ui.auth.AuthActivity
import com.plixmoney.app.ui.main.MainActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    
    private val auth = FirebaseAuth.getInstance()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        
        // Aguardar 2 segundos e verificar se o usuário está logado
        Handler(Looper.getMainLooper()).postDelayed({
            checkUserAuth()
        }, 2000)
    }
    
    private fun checkUserAuth() {
        val currentUser = auth.currentUser
        val intent = if (currentUser != null) {
            // Usuário já está logado, ir para a tela principal
            Intent(this, MainActivity::class.java)
        } else {
            // Usuário não está logado, ir para a tela de autenticação
            Intent(this, AuthActivity::class.java)
        }
        
        startActivity(intent)
        finish()
    }
}