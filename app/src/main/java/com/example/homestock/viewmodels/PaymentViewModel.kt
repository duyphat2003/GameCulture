package com.example.homestock.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.homestock.database.AppDatabase
import com.example.homestock.models.ItemPaidEntity
import com.example.homestock.models.PaymentEntity
import com.example.homestock.models.PaymentWithItems
import com.example.homestock.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PaymentViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PaymentRepository
    private val _searchQuery = MutableStateFlow("")
    private val _allPayments = MutableStateFlow<List<PaymentWithItems>>(emptyList())
    var allPayments: StateFlow<List<PaymentWithItems>> = _allPayments.asStateFlow()

    init {
        val paymentDao = AppDatabase.getDatabase(application).paymentDao()
        repository = PaymentRepository(paymentDao)

        allPayments = repository.allPaymentsWithItems
            .combine(_searchQuery) { payments, query ->
                if (query.isEmpty()) {
                    payments
                } else {
                    payments.filter { it.payment.name.contains(query, ignoreCase = true) }
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // ĐÃ SỬA: Tác vụ thêm mới hóa đơn tự động tính tổng tiền từ Triple(Tên, Giá, Số lượng)
    fun insertPurchase(paymentName: String, date: String, itemsPaidList: List<Triple<String, Double, Int>>) = viewModelScope.launch {
        val total = itemsPaidList.sumOf { it.second * it.third }
        val paymentId = repository.insertPayment(PaymentEntity(name = paymentName, total = total, date = date)).toInt()

        for (item in itemsPaidList) {
            val itemName = item.first
            val price = item.second
            val amount = item.third
            val itemTotal = price * amount
            repository.insertItemPaid(
                ItemPaidEntity(idPayment = paymentId, name = itemName, price = price, amount = amount, total = itemTotal)
            )
        }
    }

    // THÊM: Tác vụ cập nhật hóa đơn (Master-Detail) toàn diện
    fun updatePurchase(
        payment: PaymentEntity,
        oldItems: List<ItemPaidEntity>,
        newItemsList: List<Triple<String, Double, Int>>
    ) = viewModelScope.launch {
        // 1. Xóa toàn bộ món đồ cũ của hóa đơn này
        repository.deleteItemsPaid(oldItems)

        // 2. Tính toán lại tổng tiền dựa trên danh sách đồ mới
        val newTotal = newItemsList.sumOf { it.second * it.third }
        val paymentToUpdate = payment.copy(total = newTotal)

        // 3. Ghi đè cập nhật hóa đơn cha
        repository.insertPayment(paymentToUpdate)

        // 4. Thêm các món đồ mới vào database
        for (item in newItemsList) {
            val itemName = item.first
            val price = item.second
            val amount = item.third
            val itemTotal = price * amount
            repository.insertItemPaid(
                ItemPaidEntity(idPayment = paymentToUpdate.id, name = itemName, price = price, amount = amount, total = itemTotal)
            )
        }
    }

    // ĐÃ SỬA: Đổi tên thành deletePurchase để đồng bộ với Fragment
    fun deletePurchase(payment: PaymentEntity) = viewModelScope.launch {
        repository.deletePayment(payment)
    }
}