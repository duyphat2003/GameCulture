package com.example.homestock.repository

import com.example.homestock.dao.InventoryDao
import com.example.homestock.models.HouseEntity
import com.example.homestock.models.ItemEntity
import com.example.homestock.models.ItemWithHouse
import kotlinx.coroutines.flow.Flow

class InventoryRepository(private val inventoryDao: InventoryDao) {

    val allItemsWithHouse: Flow<List<ItemWithHouse>> = inventoryDao.getAllItemsWithHouse()
    val allHousesSpinner: Flow<List<HouseEntity>> = inventoryDao.getAllHousesForSpinner()

    suspend fun insertItem(item: ItemEntity) = inventoryDao.insertItem(item)
    suspend fun updateItem(item: ItemEntity) = inventoryDao.updateItem(item)
    suspend fun deleteItem(item: ItemEntity) = inventoryDao.deleteItem(item)
}