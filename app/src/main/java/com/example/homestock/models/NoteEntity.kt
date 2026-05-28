package com.example.homestock.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = HouseEntity::class,
            parentColumns = ["id"],
            childColumns = ["idHouse"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idHouse"])]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val idHouse: Int,
    val title: String,
    val content: String,
    val nameMember: String,
    val date: String
)