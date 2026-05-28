package com.example.homestock.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.homestock.dao.ChatDao
import com.example.homestock.dao.HouseDao
import com.example.homestock.dao.InventoryDao
import com.example.homestock.dao.PaymentDao
import com.example.homestock.models.*

@Database(
    entities = [
        HouseEntity::class,
        NoteEntity::class,
        ItemEntity::class,
        PaymentEntity::class,
        ItemPaidEntity::class,
        ChatMessage::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    // Trả về các Dao riêng biệt
    abstract fun houseDao(): HouseDao
    abstract fun chatDao(): ChatDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "house_management_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}