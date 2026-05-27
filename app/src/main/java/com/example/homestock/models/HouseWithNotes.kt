package com.example.homestock.models

import androidx.room.Embedded
import androidx.room.Relation

data class HouseWithNotes(
    @Embedded val house: HouseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "idHouse"
    )
    val notes: List<NoteEntity>
)