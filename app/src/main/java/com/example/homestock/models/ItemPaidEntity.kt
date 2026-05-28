package com.example.homestock.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "items_paid",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["idPayment"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idPayment"])]
)
data class ItemPaidEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idPayment: Int,
    val name: String,
    val price: Double,
    val amount: Int,
    val total: Double
)