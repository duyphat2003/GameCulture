package com.example.homestock.repository

import com.example.homestock.dao.HouseDao
import com.example.homestock.models.HouseEntity
import com.example.homestock.models.HouseWithNotes
import com.example.homestock.models.NoteEntity
import kotlinx.coroutines.flow.Flow

class HouseRepository(private val houseDao: HouseDao) {
    val allHousesWithNotes: Flow<List<HouseWithNotes>> = houseDao.getAllHousesWithNotes()
    val allHousesDirect: Flow<List<HouseEntity>> = houseDao.getAllHousesDirect()

    suspend fun insertHouse(house: HouseEntity) = houseDao.insertHouse(house)
    suspend fun updateHouse(house: HouseEntity) = houseDao.updateHouse(house)
    suspend fun deleteHouse(house: HouseEntity) = houseDao.deleteHouse(house)

    suspend fun insertNote(note: NoteEntity) = houseDao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = houseDao.updateNote(note)
    suspend fun deleteNote(note: NoteEntity) = houseDao.deleteNote(note)
    fun getNotesByHouse(houseId: Int): Flow<List<NoteEntity>> = houseDao.getNotesByHouse(houseId)
}