package com.example.homestock.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.homestock.database.AppDatabase
import com.example.homestock.models.HouseEntity
import com.example.homestock.models.ItemEntity
import com.example.homestock.models.ItemWithHouse
import com.example.homestock.repository.InventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InventoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: InventoryRepository
    private val _searchQuery = MutableStateFlow("")
    private val _allItems = MutableStateFlow<List<ItemWithHouse>>(emptyList())
    var allItems: StateFlow<List<ItemWithHouse>> = _allItems.asStateFlow()

    private val _allHousesSpinner = MutableStateFlow<List<HouseEntity>>(emptyList())
    val allHousesSpinner: StateFlow<List<HouseEntity>> = _allHousesSpinner.asStateFlow()

    init {
        val inventoryDao = AppDatabase.getDatabase(application).inventoryDao()
        repository = InventoryRepository(inventoryDao)

        allItems = repository.allItemsWithHouse
            .combine(_searchQuery) { items, query ->
                if (query.isEmpty()) {
                    items
                } else {
                    items.filter { it.item.name.contains(query, ignoreCase = true) }
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        viewModelScope.launch {
            repository.allHousesSpinner.collect { _allHousesSpinner.value = it }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun insertItem(name: String, amountInUsed: Int, amountStock: Int, category: String, idHouse: Int) = viewModelScope.launch {
        repository.insertItem(ItemEntity(name = name, amountInUsed = amountInUsed, amountStock = amountStock, category = category, idHouse = idHouse))
    }

    fun updateItem(id: Int, name: String, amountInUsed: Int, amountStock: Int, category: String, idHouse: Int) = viewModelScope.launch {
        repository.updateItem(ItemEntity(id = id, name = name, amountInUsed = amountInUsed, amountStock = amountStock, category = category, idHouse = idHouse))
    }

    fun deleteItem(id: Int, name: String, amountInUsed: Int, amountStock: Int, category: String, idHouse: Int) = viewModelScope.launch {
        repository.deleteItem(ItemEntity(id = id, name = name, amountInUsed = amountInUsed, amountStock = amountStock, category = category, idHouse = idHouse))
    }
}