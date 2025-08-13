package com.plixmoney.app.ui.withdraw

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.plixmoney.app.R
import com.plixmoney.app.data.model.Payment
import com.plixmoney.app.data.repository.PaymentRepository
import com.plixmoney.app.data.repository.UserRepository
import com.plixmoney.app.databinding.FragmentWithdrawBinding
import kotlinx.coroutines.launch

class WithdrawFragment : Fragment() {
    
    private var _binding: FragmentWithdrawBinding? = null
    private val binding get() = _binding!!
    private val paymentRepository = PaymentRepository()
    private val userRepository = UserRepository()
    private val auth = FirebaseAuth.getInstance()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWithdrawBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        loadUserData()
    }
    
    private fun setupViews() {
        binding.btnConfirmWithdraw.setOnClickListener {
            processWithdraw()
        }
    }
    
    private fun loadUserData() {
        lifecycleScope.launch {
            try {
                val user = userRepository.getCurrentUser()
                user?.let { currentUser ->
                    binding.tvCurrentBalance.text = "${currentUser.points} pontos"
                    binding.tvCurrentBalanceInReais.text = "R$ ${String.format("%.2f", currentUser.points / 1000.0)}"
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Erro ao carregar dados: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun processWithdraw() {
        val pointsText = binding.etPoints.text.toString().trim()
        
        if (pointsText.isEmpty()) {
            binding.tilPoints.error = "Digite a quantidade de pontos"
            return
        }
        
        val points = pointsText.toIntOrNull()
        if (points == null || points <= 0) {
            binding.tilPoints.error = "Quantidade inválida"
            return
        }
        
        if (points < 1000) {
            binding.tilPoints.error = "Mínimo de 1000 pontos para saque"
            return
        }
        
        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(context, "Usuário não autenticado", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            try {
                val user = userRepository.getCurrentUser()
                if (user == null) {
                    Toast.makeText(context, "Usuário não encontrado", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                if (user.points < points) {
                    binding.tilPoints.error = "Saldo insuficiente"
                    return@launch
                }
                
                // Criar pagamento
                val payment = Payment(
                    userId = currentUser.uid,
                    amount = points,
                    amountInReais = points / 1000.0,
                    pixKey = user.pixKey
                )
                
                val result = paymentRepository.createPayment(payment)
                result.onSuccess { createdPayment ->
                    // Deduzir pontos do usuário
                    val newPoints = user.points - points
                    userRepository.updateUserPoints(currentUser.uid, newPoints)
                    
                    Toast.makeText(context, "Saque solicitado com sucesso! Pagamento em até 24h.", Toast.LENGTH_LONG).show()
                    
                    // Limpar campo e atualizar saldo
                    binding.etPoints.text?.clear()
                    loadUserData()
                    
                    // Navegar para histórico
                    (activity as? MainActivity)?.let { mainActivity ->
                        mainActivity.findViewById<View>(R.id.nav_history).performClick()
                    }
                }.onFailure { error ->
                    Toast.makeText(context, "Erro ao processar saque: ${error.message}", Toast.LENGTH_SHORT).show()
                }
                
            } catch (e: Exception) {
                Toast.makeText(context, "Erro ao processar saque: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}