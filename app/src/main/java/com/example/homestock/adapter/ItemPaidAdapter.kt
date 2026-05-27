package com.example.homestock.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.homestock.databinding.ItemPaidChildBinding
import com.example.homestock.models.ItemPaidEntity
import java.text.DecimalFormat

class ItemPaidAdapter(private val items: List<ItemPaidEntity>) :
    RecyclerView.Adapter<ItemPaidAdapter.ChildViewHolder>() {

    private val formatter = DecimalFormat("#,###đ")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChildViewHolder {
        val binding = ItemPaidChildBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChildViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChildViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ChildViewHolder(private val binding: ItemPaidChildBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ItemPaidEntity) {
            binding.tvChildName.text = item.name
            binding.tvChildDetails.text = "Đơn giá: ${formatter.format(item.price)}  ×  Số lượng: ${item.amount}"
            binding.tvChildTotal.text = formatter.format(item.total)
        }
    }
}