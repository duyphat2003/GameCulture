package com.example.homestock.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.homestock.databinding.ItemPaymentBinding
import com.example.homestock.models.PaymentWithItems
import java.text.DecimalFormat

class PaymentAdapter(
    private val onEditPurchase: (PaymentWithItems) -> Unit,
    private val onDeletePurchase: (PaymentWithItems) -> Unit
) : ListAdapter<PaymentWithItems, PaymentAdapter.PaymentViewHolder>(PaymentDiffCallback()) {

    private var expandedPosition = -1
    private val formatter = DecimalFormat("#,###đ")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
        val binding = ItemPaymentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PaymentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        holder.bind(getItem(position), position == expandedPosition, position)
    }

    inner class PaymentViewHolder(private val binding: ItemPaymentBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(wrapper: PaymentWithItems, isExpanded: Boolean, position: Int) {
            val payment = wrapper.payment
            binding.tvPaymentName.text = payment.name
            binding.tvPaymentDate.text = "Ngày mua: ${payment.date}"
            binding.tvPaymentTotal.text = formatter.format(payment.total)

            binding.layoutExpandable.visibility = if (isExpanded) View.VISIBLE else View.GONE
            binding.tvClickHint.text = if (isExpanded) "Thu gọn ▴" else "Xem chi tiết ▾"

            if (isExpanded) {
                binding.rvItemsPaid.layoutManager = LinearLayoutManager(binding.root.context)
                binding.rvItemsPaid.adapter = ItemPaidAdapter(wrapper.itemsPaid)
            }

            binding.root.setOnClickListener {
                val previousExpandedPosition = expandedPosition
                expandedPosition = if (isExpanded) -1 else position
                notifyItemChanged(position)
                if (previousExpandedPosition != -1) {
                    notifyItemChanged(previousExpandedPosition)
                }
            }

            // ĐÃ SỬA: Người dùng nhấn giữ vào hóa đơn để Sửa (Mở Dialog thay vì xóa trực tiếp)
            binding.root.setOnLongClickListener {
                onEditPurchase(wrapper)
                true
            }
        }
    }

    class PaymentDiffCallback : DiffUtil.ItemCallback<PaymentWithItems>() {
        override fun areItemsTheSame(oldItem: PaymentWithItems, newItem: PaymentWithItems) = oldItem.payment.id == newItem.payment.id
        override fun areContentsTheSame(oldItem: PaymentWithItems, newItem: PaymentWithItems) = oldItem == newItem
    }
}