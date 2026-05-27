package com.example.homestock

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.homestock.adapter.PaymentAdapter
import com.example.homestock.databinding.DialogPurchaseFormBinding
import com.example.homestock.databinding.FragmentPurchaseBinding
import com.example.homestock.models.PaymentWithItems
import com.example.homestock.viewmodels.PaymentViewModel
import kotlinx.coroutines.launch

class PurchaseFragment : Fragment(), SearchableFragment {

    private var _binding: FragmentPurchaseBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PaymentViewModel by viewModels()
    private lateinit var paymentAdapter: PaymentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPurchaseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        binding.btnCreatePurchase.setOnClickListener {
            showPurchaseDialog(null)
        }
    }
    override fun onSearchQueryChanged(query: String) {
        viewModel.setSearchQuery(query)
    }
    private fun setupRecyclerView() {
        // Khởi tạo adapter đồng bộ constructor mới
        paymentAdapter = PaymentAdapter(
            onEditPurchase = { wrapper -> showPurchaseDialog(wrapper) },
            onDeletePurchase = { wrapper -> showDeleteConfirmation(wrapper) }
        )
        binding.rvPayments.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = paymentAdapter
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.allPayments.collect { paymentList ->
                paymentAdapter.submitList(paymentList)
            }
        }
    }

    private fun showPurchaseDialog(existingData: PaymentWithItems?) {
        val builder = AlertDialog.Builder(requireContext())
        val dialogBinding = DialogPurchaseFormBinding.inflate(layoutInflater)
        builder.setView(dialogBinding.root)

        val localItemsList = mutableListOf<Triple<String, Double, Int>>()

        if (existingData != null) {
            dialogBinding.tvDialogTitle.text = "Cập nhật hóa đơn"
            dialogBinding.etPaymentName.setText(existingData.payment.name)
            dialogBinding.etPaymentDate.setText(existingData.payment.date)

            existingData.itemsPaid.forEach {
                localItemsList.add(Triple(it.name, it.price, it.amount))
            }
            updateItemsSummaryText(dialogBinding, localItemsList)
        }

        dialogBinding.btnAppendChildItem.setOnClickListener {
            val childName = dialogBinding.etChildName.text.toString().trim()
            val priceStr = dialogBinding.etChildPrice.text.toString().trim()
            val amountStr = dialogBinding.etChildAmount.text.toString().trim()

            if (childName.isEmpty() || priceStr.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập đủ thông tin đồ con", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            localItemsList.add(Triple(childName, priceStr.toDouble(), amountStr.toInt()))
            updateItemsSummaryText(dialogBinding, localItemsList)

            dialogBinding.etChildName.text.clear()
            dialogBinding.etChildPrice.text.clear()
            dialogBinding.etChildAmount.text.clear()
        }

        builder.setPositiveButton(if (existingData == null) "Thêm" else "Cập nhật") { dialog, _ ->
            val pName = dialogBinding.etPaymentName.text.toString().trim()
            val pDate = dialogBinding.etPaymentDate.text.toString().trim()

            if (pName.isEmpty() || pDate.isEmpty()) {
                Toast.makeText(requireContext(), "Tên hóa đơn và Ngày không được để trống", Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }

            if (existingData == null) {
                // Tạo mới hóa đơn
                viewModel.insertPurchase(pName, pDate, localItemsList)
            } else {
                // ĐÃ SỬA: Cập nhật thông tin mới thay đổi từ EditText vào entity trước khi sửa dữ liệu
                val updatedPayment = existingData.payment.copy(name = pName, date = pDate)
                viewModel.updatePurchase(updatedPayment, existingData.itemsPaid, localItemsList)
            }
            dialog.dismiss()
        }

        if (existingData != null) {
            builder.setNeutralButton("Xóa Hóa Đơn") { dialog, _ ->
                showDeleteConfirmation(existingData)
                dialog.dismiss()
            }
        }

        builder.setNegativeButton("Hủy") { dialog, _ -> dialog.dismiss() }
        builder.create().show()
    }

    private fun updateItemsSummaryText(dialogBinding: DialogPurchaseFormBinding, list: List<Triple<String, Double, Int>>) {
        if (list.isEmpty()) {
            dialogBinding.tvItemsSummary.text = "(Chưa có món đồ nào)"
            return
        }
        val sb = StringBuilder()
        list.forEachIndexed { index, triple ->
            sb.append("${index + 1}. ${triple.first} (${triple.third} cái) - Đơn giá: ${triple.second}đ\n")
        }
        dialogBinding.tvItemsSummary.text = sb.toString().trim()
    }

    private fun showDeleteConfirmation(wrapper: PaymentWithItems) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xóa hóa đơn")
            .setMessage("Bạn có chắc chắn muốn xóa hóa đơn '${wrapper.payment.name}' cùng toàn bộ danh sách đồ con bên trong không?")
            .setPositiveButton("Xóa") { dialog, _ ->
                viewModel.deletePurchase(wrapper.payment)
                Toast.makeText(requireContext(), "Đã xóa thành công", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Hủy") { dialog, _ -> dialog.dismiss() }
            .create().show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}