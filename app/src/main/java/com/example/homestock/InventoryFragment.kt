package com.example.homestock

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.homestock.adapter.InventoryAdapter
import com.example.homestock.databinding.DialogItemFormBinding
import com.example.homestock.databinding.FragmentInventoryBinding
import com.example.homestock.models.HouseEntity
import com.example.homestock.models.ItemEntity
import com.example.homestock.models.ItemWithHouse
import com.example.homestock.models.ProductRequest
import com.example.homestock.viewmodels.InventoryViewModel
import kotlinx.coroutines.launch

class InventoryFragment : Fragment(), SearchableFragment {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!

    // ĐÃ SỬA: Chuyển hoàn toàn qua sử dụng ViewModel tập trung
    private val viewModel: InventoryViewModel by viewModels()
    private lateinit var inventoryAdapter: InventoryAdapter

    private val categories = arrayOf("Tủ lạnh", "Phòng vệ sinh", "Khu bếp", "Khu giặt", "Phòng kho", "Phòng cá nhân", "Phòng khách")
    private var houseList: List<HouseEntity> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers() // Kích hoạt bộ lắng nghe Reactive Streams

        binding.btnAddItem.setOnClickListener {
            showItemFormDialog(null)
        }
    }

    private fun setupRecyclerView() {
        inventoryAdapter = InventoryAdapter(
            onEdit = { itemWithHouse -> showItemFormDialog(itemWithHouse) },
            onDelete = { itemWithHouse -> showDeleteConfirmDialog(itemWithHouse.item) }
        )
        binding.rvInventory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = inventoryAdapter
        }
    }

    // ĐÃ SỬA CHÍNH XÁC: Lắng nghe dòng dữ liệu từ ViewModel thay vì lấy trực tiếp từ DB thô
    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // 1. Luôn cập nhật danh sách đồ vật ĐÃ QUA BỘ LỌC SEARCH lên giao diện
                launch {
                    viewModel.allItems.collect { items ->
                        inventoryAdapter.submitList(items)
                    }
                }

                // 2. Đồng bộ danh sách nhà phục vụ cho Spinner chọn nhà
                launch {
                    viewModel.allHousesSpinner.collect { houses ->
                        houseList = houses
                    }
                }
            }
        }
    }

    // ĐÃ SỬA: Thực thi hàm của interface SearchableFragment nhận từ khóa từ MainActivity đổ xuống
    override fun onSearchQueryChanged(query: String) {
        viewModel.setSearchQuery(query)
    }

    private fun showItemFormDialog(itemWithHouse: ItemWithHouse?) {
        // Kiểm tra danh sách nhà trước khi hiển thị form
        if (houseList.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng thêm ngôi nhà trước khi quản lý vật dụng!", Toast.LENGTH_LONG).show()
            return
        }
        // Khởi tạo binding cho dialog từ file dialog_item_form.xml
        val dialogBinding = DialogItemFormBinding.inflate(layoutInflater)

        dialogBinding.etItemName.addTextChangedListener(object : TextWatcher {
            private var searchJob: kotlinx.coroutines.Job? = null

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.length < 2) return // Chỉ tìm kiếm khi gõ từ 2 ký tự trở lên

                // Hủy job cũ (nếu có) để tránh gọi API quá nhiều lần khi người dùng đang gõ liên tục
                searchJob?.cancel()

                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        // Delay nhẹ 300ms để đợi người dùng ngừng gõ
                        kotlinx.coroutines.delay(300)

                        val response = RetrofitClient.instance.getProductsByTitle(query)
                        if (response.isSuccessful) {
                            val list = response.body() ?: emptyList()
                            val titles = list.map { it.title }

                            // Cập nhật adapter cho AutoCompleteTextView
                            val adapter = ArrayAdapter(requireContext(),
                                android.R.layout.simple_dropdown_item_1line, titles)
                            dialogBinding.etItemName.setAdapter(adapter)
                            adapter.notifyDataSetChanged()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        })


        val builder = AlertDialog.Builder(requireContext())
        builder.setView(dialogBinding.root)
        val alertDialog = builder.create()

        // Thiết lập bo góc trong suốt để hiển thị đúng thiết kế CardView
        alertDialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Cấu hình Adapter cho các Spinner
//        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)

        val categoryAdapter = object : ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                (view as? android.widget.TextView)?.setTextColor(Color.parseColor("#1A2E22")) // Màu chữ đậm
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                (view as? android.widget.TextView)?.apply {
                    setBackgroundColor(Color.WHITE)
                    setTextColor(Color.parseColor("#1A2E22")) // Màu chữ đậm khi sổ xuống
                    setPadding(24, 24, 24, 24) // Tăng khoảng cách cho dễ nhấn
                }
                return view
            }
        }
        dialogBinding.spinnerCategory.adapter = categoryAdapter

        val houseNames = houseList.map { it.name }
//        val houseAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, houseNames)
        val houseAdapter = object : ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_dropdown_item, houseNames) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                (view as? android.widget.TextView)?.setTextColor(Color.parseColor("#1A2E22")) // Màu chữ đậm
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                (view as? android.widget.TextView)?.apply {
                    setBackgroundColor(Color.WHITE)
                    setTextColor(Color.parseColor("#1A2E22")) // Màu chữ đậm khi sổ xuống
                    setPadding(24, 24, 24, 24) // Tăng khoảng cách cho dễ nhấn
                }
                return view
            }
        }
        dialogBinding.spinnerHouse.adapter = houseAdapter

        // Thiết lập dữ liệu nếu là chế độ Cập Nhật
        if (itemWithHouse != null) {
            dialogBinding.dialogTitle.text = "Cập Nhật Vật Dụng"
            dialogBinding.etItemName.setText(itemWithHouse.item.name)
            dialogBinding.etAmountInUsed.setText(itemWithHouse.item.amountInUsed.toString())
            dialogBinding.etAmountStock.setText(itemWithHouse.item.amountStock.toString())

            val catIndex = categories.indexOf(itemWithHouse.item.category)
            if (catIndex >= 0) dialogBinding.spinnerCategory.setSelection(catIndex)

            val houseIndex = houseList.indexOfFirst { it.id == itemWithHouse.item.idHouse }
            if (houseIndex >= 0) dialogBinding.spinnerHouse.setSelection(houseIndex)
        }

        // Thiết lập text cho nút lưu dựa trên hành động
        dialogBinding.btnSaveForm.text = if (itemWithHouse == null) "THÊM" else "CẬP NHẬT"

        // Xử lý sự kiện nhấn nút Hủy
        dialogBinding.btnCancelForm.setOnClickListener {
            alertDialog.dismiss()
        }

        // Xử lý sự kiện nhấn nút Lưu/Thêm
        dialogBinding.btnSaveForm.setOnClickListener {
            val name = dialogBinding.etItemName.text.toString().trim()
            val usedStr = dialogBinding.etAmountInUsed.text.toString()
            val stockStr = dialogBinding.etAmountStock.text.toString()
            val category = dialogBinding.spinnerCategory.selectedItem.toString()
            val selectedHouse = houseList[dialogBinding.spinnerHouse.selectedItemPosition]

            // Kiểm tra dữ liệu đầu vào
            if (name.isEmpty() || usedStr.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Gọi ViewModel để xử lý logic dữ liệu
            if (itemWithHouse == null) {
                // Place to post insert api
                val request = ProductRequest(title = name)
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        RetrofitClient.instance.createProduct(request)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
                viewModel.insertItem(name, usedStr.toInt(), stockStr.toInt(), category, selectedHouse.id)
            } else {
                viewModel.updateItem(itemWithHouse.item.id, name, usedStr.toInt(), stockStr.toInt(), category, selectedHouse.id)
            }

            alertDialog.dismiss() // Đóng dialog sau khi hoàn tất
        }

        alertDialog.show()
    }

    private fun showDeleteConfirmDialog(item: ItemEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa vật dụng '${item.name}' này không?")
            .setPositiveButton("XÓA") { _, _ ->
                // ĐÃ SỬA: Đẩy lệnh xóa qua ViewModel
                viewModel.deleteItem(item.id, item.name, item.amountInUsed, item.amountStock, item.category, item.idHouse)
            }
            .setNegativeButton("HỦY", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}