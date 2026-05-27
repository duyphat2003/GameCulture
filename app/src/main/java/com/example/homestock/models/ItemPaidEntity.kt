package com.example.homestock.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "items_paid",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["idPayment"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ItemPaidEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idPayment: Int,
    val name: String,
    val price: Double,
    val amount: Int,
    val total: Double
)