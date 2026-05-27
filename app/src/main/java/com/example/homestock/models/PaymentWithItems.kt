package com.example.homestock.models

import androidx.room.Embedded
import androidx.room.Relation

data class PaymentWithItems(
    @Embedded val payment: PaymentEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "idPayment"
    )
    val itemsPaid: List<ItemPaidEntity>
)