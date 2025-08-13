package com.plixmoney.app.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.plixmoney.app.R
import com.plixmoney.app.data.repository.UserRepository
import com.plixmoney.app.databinding.FragmentDashboardBinding
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {
    
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val userRepository = UserRepository()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        loadUserData()
    }
    
    private fun setupViews() {
        binding.btnEarnPoints.setOnClickListener {
            // Navegar para a tela de ganhos
            (activity as? MainActivity)?.let { mainActivity ->
                mainActivity.findViewById<View>(R.id.nav_earnings).performClick()
            }
        }
        
        binding.btnWithdraw.setOnClickListener {
            // Navegar para a tela de saque
            (activity as? MainActivity)?.let { mainActivity ->
                mainActivity.findViewById<View>(R.id.nav_withdraw).performClick()
            }
        }
    }
    
    private fun loadUserData() {
        lifecycleScope.launch {
            try {
                val user = userRepository.getCurrentUser()
                user?.let { currentUser ->
                    binding.tvWelcome.text = getString(R.string.dashboard_welcome, currentUser.name)
                    binding.tvBalance.text = "${currentUser.points} pontos"
                    binding.tvBalanceInReais.text = "R$ ${String.format("%.2f", currentUser.points / 1000.0)}"
                }
            } catch (e: Exception) {
                // Tratar erro
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}