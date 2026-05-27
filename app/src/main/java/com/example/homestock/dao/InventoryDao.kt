package com.example.homestock.dao

import androidx.room.*
import com.example.homestock.models.HouseEntity
import com.example.homestock.models.ItemEntity
import com.example.homestock.models.ItemWithHouse
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity)

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Delete
    suspend fun deleteItem(item: ItemEntity)

    @Query("""
        SELECT 
            items.id AS id, 
            items.name AS name, 
            items.amountInUsed AS amountInUsed, 
            items.amountStock AS amountStock, 
            items.category AS category, 
            items.idHouse AS idHouse,
            houses.name AS houseName, 
            houses.address AS houseAddress 
        FROM items 
        INNER JOIN houses ON items.idHouse = houses.id 
        ORDER BY items.id DESC
    """)
    fun getAllItemsWithHouse(): Flow<List<ItemWithHouse>>

    @Query("SELECT * FROM houses ORDER BY name ASC")
    fun getAllHousesForSpinner(): Flow<List<HouseEntity>>
}