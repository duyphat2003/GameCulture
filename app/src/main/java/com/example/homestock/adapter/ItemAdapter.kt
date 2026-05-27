package com.example.homestock.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.homestock.databinding.ItemInventoryBinding
import com.example.homestock.models.ItemWithHouse

class ItemAdapter(
    private val onEditItem: (ItemWithHouse) -> Unit,
    private val onDeleteItem: (ItemWithHouse) -> Unit
) : ListAdapter<ItemWithHouse, ItemAdapter.ItemViewHolder>(ItemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemInventoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ItemViewHolder(private val binding: ItemInventoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(itemWithHouse: ItemWithHouse) {
            val item = itemWithHouse.item

            binding.tvItemName.text = item.name
            binding.tvItemCategory.text = "Khu vực: ${item.category}"
            binding.tvItemAmounts.text = "Đang dùng: ${item.amountInUsed}  |  Trong kho: ${item.amountStock}"
            binding.tvItemHouseBelong.text = "Thuộc nhà: ${itemWithHouse.houseName} (${itemWithHouse.houseAddress})"

            // Hiển thị trạng thái calculated tự động kèm màu sắc tương ứng
            binding.tvItemStatus.text = item.status
            when(item.status) {
                "Sử dụng nhiều" -> {
                    binding.tvItemStatus.setTextColor(Color.parseColor("#E53935")) // Red
                    binding.tvItemStatus.setBackgroundColor(Color.parseColor("#15E53935"))
                }
                "Sử dụng ít" -> {
                    binding.tvItemStatus.setTextColor(Color.parseColor("#FFB300")) // Orange
                    binding.tvItemStatus.setBackgroundColor(Color.parseColor("#15FFB300"))
                }
                else -> {
                    binding.tvItemStatus.setTextColor(Color.parseColor("#757575")) // Grey
                    binding.tvItemStatus.setBackgroundColor(Color.parseColor("#15757575"))
                }
            }

            // Sự kiện click nút Sửa / Xóa
            binding.btnEditItem.setOnClickListener { onEditItem(itemWithHouse) }
            binding.btnDeleteItem.setOnClickListener { onDeleteItem(itemWithHouse) }
        }
    }

    class ItemDiffCallback : DiffUtil.ItemCallback<ItemWithHouse>() {
        override fun areItemsTheSame(oldItem: ItemWithHouse, newItem: ItemWithHouse) = oldItem.item.id == newItem.item.id
        override fun areContentsTheSame(oldItem: ItemWithHouse, newItem: ItemWithHouse) = oldItem == newItem
    }
}