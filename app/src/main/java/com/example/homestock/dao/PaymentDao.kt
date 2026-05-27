package com.example.homestock.dao

import androidx.room.*
import com.example.homestock.models.ItemPaidEntity
import com.example.homestock.models.PaymentEntity
import com.example.homestock.models.PaymentWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItemPaid(itemPaid: ItemPaidEntity)

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)

    // THÊM: Xóa các món đồ con cũ khi cập nhật hóa đơn
    @Delete
    suspend fun deleteItemsPaid(items: List<ItemPaidEntity>)

    @Transaction
    @Query("SELECT * FROM payments ORDER BY id DESC")
    fun getAllPaymentsWithItems(): Flow<List<PaymentWithItems>>
}