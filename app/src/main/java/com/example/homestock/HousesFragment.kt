package com.example.homestock

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.homestock.adapter.HouseAdapter
import com.example.homestock.databinding.FragmentHousesBinding
import com.example.homestock.models.HouseEntity
import com.example.homestock.models.HouseWithNotes
import com.example.homestock.models.NoteEntity
import com.example.homestock.viewmodels.HouseViewModel
import java.util.Calendar

class HousesFragment : Fragment(), SearchableFragment {

    private var _binding: FragmentHousesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HouseViewModel by viewModels()
    private lateinit var houseAdapter: HouseAdapter

    // Biến tạm để giữ danh sách gốc từ DB phục vụ cho việc lọc
    private var originalList: List<HouseWithNotes> = emptyList()
    private var currentQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHousesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, viewTheme: Bundle?) {
        super.onViewCreated(view, viewTheme)
        setupRecyclerView()
        setupObservers()

        binding.fabAddHouse.setOnClickListener {
            showHouseDialog(null)
        }
    }

    override fun onSearchQueryChanged(query: String) {
        viewModel.setSearchQuery(query)
    }

    // Chỉnh sửa lại phần Khởi tạo Adapter trong setupRecyclerView() để bắt đúng hành vi:
    private fun setupRecyclerView() {
        houseAdapter = HouseAdapter(
            onEditHouse = { house -> showHouseDialog(house) },
            onDeleteHouse = { house -> confirmDeleteHouse(house) },
            onAddNote = { house -> showNoteDialog(house.id, null) }, // Thêm mới thì note = null
            onEditNote = { note -> showNoteDialog(note.idHouse, note) }, // Sửa thì truyền note hiện tại
            onDeleteNote = { note -> confirmDeleteNote(note) } // Xác nhận trước khi xóa note
        )
        binding.rvHouses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = houseAdapter
        }
    }

    // Thêm hàm xác nhận xóa Note để tránh người dùng ấn nhầm
    private fun confirmDeleteNote(note: NoteEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xóa ghi chú")
            .setMessage("Bạn có chắc chắn muốn xóa ghi chú này không?")
            .setPositiveButton("Xóa") { _, _ ->
                viewModel.deleteNote(note)
                Toast.makeText(requireContext(), "Đã xóa ghi chú", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun setupObservers() {
        lifecycleScope.launchWhenStarted {
            viewModel.allHouses.collect { list ->
                houseAdapter.submitList(list)
            }
        }
    }

    // --- DIALOG HOUSE (INSERT / UPDATE) ---
    private fun showHouseDialog(house: HouseEntity?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_house_form, null)
        val etName = dialogView.findViewById<EditText>(R.id.etHouseNameForm)
        val etAddress = dialogView.findViewById<EditText>(R.id.etHouseAddressForm)

        // Nếu là Update, điền thông tin cũ vào form
        house?.let {
            etName.setText(it.name)
            etAddress.setText(it.address)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (house == null) "Thêm Nhà Mới" else "Cập Nhật Thông Tin Nhà")
            .setView(dialogView)
            .setPositiveButton("Lưu") { dialog, _ ->
                val name = etName.text.toString().trim()
                val address = etAddress.text.toString().trim()

                if (name.isEmpty() || address.isEmpty()) {
                    Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (house == null) {
                    viewModel.insertHouse(name, address)
                } else {
                    viewModel.updateHouse(house.copy(name = name, address = address))
                }
                dialog.dismiss()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun confirmDeleteHouse(house: HouseEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xóa nhà")
            .setMessage("Bạn có chắc chắn muốn xóa ${house.name}? Toàn bộ ghi chú liên quan cũng sẽ bị xóa.")
            .setPositiveButton("Xóa") { _, _ -> viewModel.deleteHouse(house) }
            .setNegativeButton("Hủy", null)
            .show()
    }

    // --- DIALOG NOTE (INSERT / UPDATE) ---
    private fun showNoteDialog(houseId: Int, note: NoteEntity?) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_note_form, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etNoteTitle)
        val etContent = dialogView.findViewById<EditText>(R.id.etNoteContent)
        val etMember = dialogView.findViewById<EditText>(R.id.etNoteMember)
        val etDate = dialogView.findViewById<EditText>(R.id.etNoteDate)
        val btnPickDate = dialogView.findViewById<ImageButton>(R.id.btnPickDate)

        // Thiết lập sự kiện chọn ngày từ Lịch bản xứ (DatePicker)
        val calendar = Calendar.getInstance()
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            val formattedDate = String.format("%02d/%02d/%d", dayOfMonth, month + 1, year)
            etDate.setText(formattedDate)
        }

        val openDatePicker = View.OnClickListener {
            DatePickerDialog(
                requireContext(), dateSetListener,
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        btnPickDate.setOnClickListener(openDatePicker)
        etDate.setOnClickListener(openDatePicker)

        // Nếu là Update Note, điền thông tin cũ vào form
        note?.let {
            etTitle.setText(it.title)
            etContent.setText(it.content)
            etMember.setText(it.nameMember)
            etDate.setText(it.date)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (note == null) "Thêm Ghi Chú Mới" else "Sửa Ghi Chú")
            .setView(dialogView)
            .setPositiveButton("Lưu") { dialog, _ ->
                val title = etTitle.text.toString().trim()
                val content = etContent.text.toString().trim()
                val member = etMember.text.toString().trim()
                val date = etDate.text.toString().trim()

                if (title.isEmpty() || content.isEmpty() || member.isEmpty() || date.isEmpty()) {
                    Toast.makeText(requireContext(), "Vui lòng nhập đầy đủ các trường dấu (*)", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (note == null) {
                    viewModel.insertNote(houseId, title, content, member, date)
                } else {
                    viewModel.updateNote(note.copy(title = title, content = content, nameMember = member, date = date))
                }
                dialog.dismiss()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}