package com.plixmoney.app.ui.earnings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.plixmoney.app.R
import com.plixmoney.app.ads.UnityAdsManager
import com.plixmoney.app.data.model.AdReward
import com.plixmoney.app.data.repository.UserRepository
import com.plixmoney.app.databinding.FragmentEarningsBinding
import kotlinx.coroutines.launch

class EarningsFragment : Fragment() {
    
    private var _binding: FragmentEarningsBinding? = null
    private val binding get() = _binding!!
    private lateinit var unityAdsManager: UnityAdsManager
    private val userRepository = UserRepository()
    private val auth = FirebaseAuth.getInstance()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEarningsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        unityAdsManager = UnityAdsManager(requireContext())
        setupViews()
        updateAdStatus()
    }
    
    private fun setupViews() {
        binding.btnVideoAd.setOnClickListener {
            showVideoAd()
        }
        
        binding.btnInterstitialAd.setOnClickListener {
            showInterstitialAd()
        }
    }
    
    private fun showVideoAd() {
        if (!unityAdsManager.isVideoAdReady()) {
            Toast.makeText(context, "Anúncio não está pronto. Aguarde um momento.", Toast.LENGTH_SHORT).show()
            return
        }
        
        binding.progressBar.visibility = View.VISIBLE
        binding.btnVideoAd.isEnabled = false
        
        lifecycleScope.launch {
            try {
                val pointsEarned = unityAdsManager.showVideoRewardedAd()
                pointsEarned.onSuccess { points ->
                    addPointsToUser(points)
                    Toast.makeText(context, "+$points pontos ganhos!", Toast.LENGTH_SHORT).show()
                    updateAdStatus()
                }.onFailure { error ->
                    Toast.makeText(context, "Erro ao assistir anúncio: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnVideoAd.isEnabled = true
            }
        }
    }
    
    private fun showInterstitialAd() {
        if (!unityAdsManager.isInterstitialAdReady()) {
            Toast.makeText(context, "Anúncio não está pronto. Aguarde um momento.", Toast.LENGTH_SHORT).show()
            return
        }
        
        binding.progressBar.visibility = View.VISIBLE
        binding.btnInterstitialAd.isEnabled = false
        
        lifecycleScope.launch {
            try {
                val pointsEarned = unityAdsManager.showInterstitialAd()
                pointsEarned.onSuccess { points ->
                    addPointsToUser(points)
                    Toast.makeText(context, "+$points pontos ganhos!", Toast.LENGTH_SHORT).show()
                    updateAdStatus()
                }.onFailure { error ->
                    Toast.makeText(context, "Erro ao assistir anúncio: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnInterstitialAd.isEnabled = true
            }
        }
    }
    
    private fun addPointsToUser(points: Int) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            lifecycleScope.launch {
                try {
                    userRepository.addPointsToUser(currentUser.uid, points)
                    // Atualizar o saldo no dashboard
                    (activity as? MainActivity)?.let { mainActivity ->
                        mainActivity.findViewById<View>(R.id.nav_dashboard).performClick()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Erro ao adicionar pontos: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun updateAdStatus() {
        binding.btnVideoAd.isEnabled = unityAdsManager.isVideoAdReady()
        binding.btnInterstitialAd.isEnabled = unityAdsManager.isInterstitialAdReady()
        
        if (!unityAdsManager.isVideoAdReady()) {
            binding.tvVideoStatus.text = "Carregando anúncio..."
            binding.tvVideoStatus.setTextColor(resources.getColor(R.color.warning_orange, null))
        } else {
            binding.tvVideoStatus.text = "Anúncio pronto!"
            binding.tvVideoStatus.setTextColor(resources.getColor(R.color.success_green, null))
        }
        
        if (!unityAdsManager.isInterstitialAdReady()) {
            binding.tvInterstitialStatus.text = "Carregando anúncio..."
            binding.tvInterstitialStatus.setTextColor(resources.getColor(R.color.warning_orange, null))
        } else {
            binding.tvInterstitialStatus.text = "Anúncio pronto!"
            binding.tvInterstitialStatus.setTextColor(resources.getColor(R.color.success_green, null))
        }
    }
    
    override fun onResume() {
        super.onResume()
        unityAdsManager.preloadAds()
        updateAdStatus()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}