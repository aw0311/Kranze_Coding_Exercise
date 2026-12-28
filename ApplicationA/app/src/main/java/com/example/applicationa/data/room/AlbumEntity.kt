package com.example.applicationa.data.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Table for our album entity
@Entity(tableName = "albums", indices = [
    Index(value = ["title", "artist"], unique = true)
])
data class AlbumEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val artist: String,
)
