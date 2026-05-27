package com.example.homestock.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.homestock.R
import com.example.homestock.databinding.ItemInventoryBinding
import com.example.homestock.models.ItemWithHouse

class InventoryAdapter(
    private val onEdit: (ItemWithHouse) -> Unit,
    private val onDelete: (ItemWithHouse) -> Unit
) : ListAdapter<ItemWithHouse, InventoryAdapter.InventoryViewHolder>(InventoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventoryViewHolder {
        val binding = ItemInventoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InventoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class InventoryViewHolder(private val binding: ItemInventoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(wrapper: ItemWithHouse) {
            val item = wrapper.item
            binding.tvItemName.text = item.name
            binding.tvItemCategory.text = "Khu vực: ${item.category}"
            binding.tvItemAmounts.text = "Đang dùng: ${item.amountInUsed}  •  Trong kho: ${item.amountStock}"
            binding.tvItemHouseBelong.text = "Thuộc nhà: ${wrapper.houseName} (${wrapper.houseAddress})"

            // Xử lý trực quan hóa Màu sắc dựa vào logic trạng thái của Model
            val statusStr = item.status
            binding.tvItemStatus.text = statusStr

            val context = binding.root.context
            when(statusStr) {
                "Sử dụng nhiều" -> {
                    binding.tvItemStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark))
                    binding.tvItemStatus.setBackgroundResource(R.drawable.bg_badge_gray) // Có thể thay bằng badge đỏ nhạt nếu muốn
                }
                "Sử dụng ít" -> {
                    binding.tvItemStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_orange_dark))
                    binding.tvItemStatus.setBackgroundResource(R.drawable.bg_badge_gray)
                }
                else -> {
                    binding.tvItemStatus.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark))
                    binding.tvItemStatus.setBackgroundResource(R.drawable.bg_badge_green)
                }
            }

            binding.btnEditItem.setOnClickListener { onEdit(wrapper) }
            binding.btnDeleteItem.setOnClickListener { onDelete(wrapper) }
        }
    }

    class InventoryDiffCallback : DiffUtil.ItemCallback<ItemWithHouse>() {
        override fun areItemsTheSame(oldItem: ItemWithHouse, newItem: ItemWithHouse) = oldItem.item.id == newItem.item.id
        override fun areContentsTheSame(oldItem: ItemWithHouse, newItem: ItemWithHouse) = oldItem == newItem
    }
}