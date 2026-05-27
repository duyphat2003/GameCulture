package com.example.homestock.models

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = HouseEntity::class,
            parentColumns = ["id"],
            childColumns = ["idHouse"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idHouse"])] // Khắc phục cảnh báo full table scans
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val amountInUsed: Int,
    val amountStock: Int,
    val category: String, // Tủ lạnh, phòng vệ sinh, khu bếp, Khu giặt, Phòng kho, Phòng cá nhân, phòng khách
    val idHouse: Int
) {
    val status: String
        get() {
            val total = amountInUsed + amountStock
            return when {
                total == 0 || amountInUsed == 0 -> "Không sử dụng"
                (amountInUsed.toDouble() / total) <= 0.3 -> "Sử dụng ít"
                else -> "Sử dụng nhiều"
            }
        }
}

// CẬP NHẬT LẠI LỚP NÀY ĐỂ ROOM HIỂU CÁCH MAPPING
data class ItemWithHouse(
    @Embedded val item: ItemEntity, // Tự động map các thuộc tính phẳng từ query vào đối tượng ItemEntity
    val houseName: String,
    val houseAddress: String
)