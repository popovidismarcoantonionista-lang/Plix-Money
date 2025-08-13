package com.plixmoney.app.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.plixmoney.app.R
import com.plixmoney.app.data.repository.PaymentRepository
import com.plixmoney.app.databinding.FragmentHistoryBinding
import com.plixmoney.app.ui.history.adapter.PaymentAdapter
import com.plixmoney.app.ui.history.adapter.PaymentItem
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {
    
    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val paymentRepository = PaymentRepository()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var paymentAdapter: PaymentAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadPayments()
    }
    
    private fun setupRecyclerView() {
        paymentAdapter = PaymentAdapter()
        binding.recyclerViewPayments.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = paymentAdapter
        }
    }
    
    private fun loadPayments() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            showEmptyState()
            return
        }
        
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                val result = paymentRepository.getPaymentsByUserId(currentUser.uid)
                result.onSuccess { payments ->
                    if (payments.isEmpty()) {
                        showEmptyState()
                    } else {
                        showPayments(payments)
                    }
                }.onFailure { error ->
                    showEmptyState()
                }
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
    
    private fun showPayments(payments: List<com.plixmoney.app.data.model.Payment>) {
        binding.recyclerViewPayments.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE
        
        val paymentItems = payments.map { payment ->
            PaymentItem(
                id = payment.id,
                date = formatDate(payment.createdAt),
                amount = "${payment.amount} pontos",
                amountInReais = "R$ ${String.format("%.2f", payment.amountInReais)}",
                status = getStatusText(payment.status),
                statusColor = getStatusColor(payment.status)
            )
        }
        
        paymentAdapter.submitList(paymentItems)
    }
    
    private fun showEmptyState() {
        binding.recyclerViewPayments.visibility = View.GONE
        binding.tvEmpty.visibility = View.VISIBLE
    }
    
    private fun formatDate(timestamp: Long): String {
        val date = Date(timestamp)
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
        return formatter.format(date)
    }
    
    private fun getStatusText(status: com.plixmoney.app.data.model.PaymentStatus): String {
        return when (status) {
            com.plixmoney.app.data.model.PaymentStatus.PENDING -> getString(R.string.history_status_pending)
            com.plixmoney.app.data.model.PaymentStatus.COMPLETED -> getString(R.string.history_status_completed)
            com.plixmoney.app.data.model.PaymentStatus.FAILED -> getString(R.string.history_status_failed)
        }
    }
    
    private fun getStatusColor(status: com.plixmoney.app.data.model.PaymentStatus): Int {
        return when (status) {
            com.plixmoney.app.data.model.PaymentStatus.PENDING -> R.color.warning_orange
            com.plixmoney.app.data.model.PaymentStatus.COMPLETED -> R.color.success_green
            com.plixmoney.app.data.model.PaymentStatus.FAILED -> R.color.error_red
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}