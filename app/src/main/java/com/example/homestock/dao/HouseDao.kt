package com.example.homestock.dao

import androidx.room.*
import com.example.homestock.models.HouseEntity
import com.example.homestock.models.HouseWithNotes
import com.example.homestock.models.NoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HouseDao {
    // --- Houses ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHouse(house: HouseEntity)

    @Update
    suspend fun updateHouse(house: HouseEntity)

    @Delete
    suspend fun deleteHouse(house: HouseEntity)

    @Query("SELECT * FROM houses ORDER BY name ASC")
    fun getAllHousesDirect(): Flow<List<HouseEntity>>

    @Transaction
    @Query("SELECT * FROM houses ORDER BY id DESC")
    fun getAllHousesWithNotes(): Flow<List<HouseWithNotes>>

    // --- Notes ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("SELECT * FROM notes WHERE idHouse = :houseId ORDER BY id DESC")
    fun getNotesByHouse(houseId: Int): Flow<List<NoteEntity>>
}