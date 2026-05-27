package com.example.homestock.repository

import com.example.homestock.dao.PaymentDao
import com.example.homestock.models.ItemPaidEntity
import com.example.homestock.models.PaymentEntity
import com.example.homestock.models.PaymentWithItems
import kotlinx.coroutines.flow.Flow

class PaymentRepository(private val paymentDao: PaymentDao) {
    val allPaymentsWithItems: Flow<List<PaymentWithItems>> = paymentDao.getAllPaymentsWithItems()

    suspend fun insertPayment(payment: PaymentEntity): Long = paymentDao.insertPayment(payment)
    suspend fun insertItemPaid(itemPaid: ItemPaidEntity) = paymentDao.insertItemPaid(itemPaid)

    suspend fun deletePayment(payment: PaymentEntity) = paymentDao.deletePayment(payment)

    // THÊM: Phương thức xóa đồ con vào Repository
    suspend fun deleteItemsPaid(items: List<ItemPaidEntity>) = paymentDao.deleteItemsPaid(items)
}