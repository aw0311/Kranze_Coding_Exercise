package com.example.applicationa.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Represents the Room database for albums.
 */
@Database(entities = [AlbumEntity::class], version = 2, exportSchema = false)
abstract class AlbumDatabase : RoomDatabase() {
    /**
     * Retrieves the DAO for albums.
     */
    abstract fun albumDao(): AlbumDao

}