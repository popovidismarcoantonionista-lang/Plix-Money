package com.plixmoney.app.ui.history.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.plixmoney.app.databinding.ItemPaymentBinding

class PaymentAdapter : ListAdapter<PaymentItem, PaymentAdapter.PaymentViewHolder>(PaymentDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
        val binding = ItemPaymentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PaymentViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class PaymentViewHolder(private val binding: ItemPaymentBinding) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(item: PaymentItem) {
            binding.tvDate.text = item.date
            binding.tvAmount.text = item.amount
            binding.tvAmountInReais.text = item.amountInReais
            binding.tvStatus.text = item.status
            binding.tvStatus.setTextColor(itemView.context.getColor(item.statusColor))
        }
    }
}

class PaymentDiffCallback : DiffUtil.ItemCallback<PaymentItem>() {
    override fun areItemsTheSame(oldItem: PaymentItem, newItem: PaymentItem): Boolean {
        return oldItem.id == newItem.id
    }
    
    override fun areContentsTheSame(oldItem: PaymentItem, newItem: PaymentItem): Boolean {
        return oldItem == newItem
    }
}