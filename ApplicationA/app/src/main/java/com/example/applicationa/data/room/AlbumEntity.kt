package com.example.applicationa.data.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents an album stored in the Room database.
 *
 * @property id - unique identifier of the album.
 * @property title - title of the album.
 * @property artist - name of the artist.
 */
@Entity(tableName = "albums", indices = [
    Index(value = ["title", "artist"], unique = true)
])
data class AlbumEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val artist: String,
)
