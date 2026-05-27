package com.example.homestock.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.homestock.databinding.ItemHouseBinding
import com.example.homestock.models.HouseEntity
import com.example.homestock.models.HouseWithNotes
import com.example.homestock.models.NoteEntity

class HouseAdapter(
    private val onEditHouse: (HouseEntity) -> Unit,
    private val onDeleteHouse: (HouseEntity) -> Unit,
    private val onAddNote: (HouseEntity) -> Unit,
    private val onEditNote: (NoteEntity) -> Unit,
    private val onDeleteNote: (NoteEntity) -> Unit
) : ListAdapter<HouseWithNotes, HouseAdapter.HouseViewHolder>(HouseDiffCallback()) {

    private var expandedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HouseViewHolder {
        val binding = ItemHouseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HouseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HouseViewHolder, position: Int) {
        holder.bind(getItem(position), position == expandedPosition)
    }

    inner class HouseViewHolder(private val binding: ItemHouseBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(houseWithNotes: HouseWithNotes, isExpanded: Boolean) {
            val context = binding.root.context

            // 1. Gán dữ liệu House
            binding.tvHouseName.text = houseWithNotes.house.name
            binding.tvHouseAddress.text = houseWithNotes.house.address

            // 2. Sự kiện của House
            binding.btnEditHouse.setOnClickListener { onEditHouse(houseWithNotes.house) }
            binding.btnDeleteHouse.setOnClickListener { onDeleteHouse(houseWithNotes.house) }

            // Nút thêm Note nhanh (thay vì dùng LongClick khó bấm)
            binding.btnNotification.setOnClickListener { onAddNote(houseWithNotes.house) }

            // 3. Xử lý Ẩn/Hiện danh sách Note con khi click vào cả Item House
            binding.layoutNotesContainer.visibility = if (isExpanded) View.VISIBLE else View.GONE

            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val prevExpanded = expandedPosition
                    expandedPosition = if (isExpanded) -1 else position

                    // Chỉ làm mới lại các item thay đổi trạng thái để mượt mà hơn
                    notifyItemChanged(prevExpanded)
                    notifyItemChanged(position)
                }
            }

            // 4. Cấu hình RecyclerView con cho danh sách Note
            if (isExpanded && houseWithNotes.notes.isNotEmpty()) {
                val noteAdapter = NoteAdapter(
                    onEditNote = { note -> onEditNote(note) },
                    onDeleteNote = { note -> onDeleteNote(note) }
                )

                binding.rvNotes.apply {
                    layoutManager = LinearLayoutManager(context)
                    adapter = noteAdapter
                }

                // Đổ dữ liệu Note vào adapter con
                noteAdapter.submitList(houseWithNotes.notes)
            }
        }
    }

    class HouseDiffCallback : DiffUtil.ItemCallback<HouseWithNotes>() {
        override fun areItemsTheSame(oldItem: HouseWithNotes, newItem: HouseWithNotes) = oldItem.house.id == newItem.house.id
        override fun areContentsTheSame(oldItem: HouseWithNotes, newItem: HouseWithNotes) = oldItem == newItem
    }
}