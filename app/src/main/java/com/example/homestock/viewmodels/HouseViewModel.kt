package com.example.homestock.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.homestock.database.AppDatabase
import com.example.homestock.models.HouseEntity
import com.example.homestock.models.HouseWithNotes
import com.example.homestock.models.NoteEntity
import com.example.homestock.repository.HouseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HouseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HouseRepository
    // StateFlow quản lý từ khóa tìm kiếm riêng cho màn hình này
    private val _searchQuery = MutableStateFlow("")

    // Dòng dữ liệu sau khi lọc tự động
    var allHouses: StateFlow<List<HouseWithNotes>>

    private val _currentNotes = MutableStateFlow<List<NoteEntity>>(emptyList())
    val currentNotes: StateFlow<List<NoteEntity>> = _currentNotes.asStateFlow()

    init {
        val houseDao = AppDatabase.getDatabase(application).houseDao()
        repository = HouseRepository(houseDao)

        val housesFlow = MutableStateFlow<List<HouseWithNotes>>(emptyList())
        allHouses = repository.allHousesWithNotes
            .combine(_searchQuery) { houses, query ->
                if (query.isEmpty()) {
                    houses
                } else {
                    houses.filter { it.house.name.contains(query, ignoreCase = true) }
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun insertHouse(name: String, address: String) = viewModelScope.launch {
        repository.insertHouse(HouseEntity(name = name, address = address))
    }

    fun updateHouse(house: HouseEntity) = viewModelScope.launch {
        repository.updateHouse(house)
    }

    fun deleteHouse(house: HouseEntity) = viewModelScope.launch {
        repository.deleteHouse(house)
    }

    fun loadNotesByHouse(houseId: Int) = viewModelScope.launch {
        repository.getNotesByHouse(houseId).collect { _currentNotes.value = it }
    }

    fun insertNote(idHouse: Int, title: String, content: String, nameMember: String, date: String) = viewModelScope.launch {
        repository.insertNote(NoteEntity(idHouse = idHouse, title = title, content = content, nameMember = nameMember, date = date))
    }

    fun updateNote(note: NoteEntity) = viewModelScope.launch {
        repository.updateNote(note)
    }

    fun deleteNote(note: NoteEntity) = viewModelScope.launch {
        repository.deleteNote(note)
    }
}