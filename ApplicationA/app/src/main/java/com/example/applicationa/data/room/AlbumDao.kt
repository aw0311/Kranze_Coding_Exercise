package com.example.applicationa.data.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the AlbumEntity.
 *
 * Defines the database operations used to retrieve, add, update, and delete albums.
 */
@Dao
interface AlbumDao {

    @Query("SELECT * FROM albums")
    fun getAllAlbums(): Flow<List<AlbumEntity>>

    @Query("SELECT * FROM albums WHERE id = :id")
    suspend fun getAlbumById(id: Int): AlbumEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addAlbum(newAlbum: AlbumEntity): Long

    @Delete
    suspend fun deleteAlbum(album: AlbumEntity)

    @Update
    suspend fun updateAlbum(album: AlbumEntity)
}