package com.example.applicationa.data.repository

import com.example.applicationa.data.ktor.AlbumAPI
import com.example.applicationa.data.room.AlbumDao
import com.example.applicationa.data.room.AlbumEntity
import kotlinx.coroutines.flow.Flow

// Repository which handles room storage and ktor
class AlbumRepository(
    private val albumDao: AlbumDao,
    private val albumApi: AlbumAPI
) {
    // Get all albums from room
    suspend fun getAlbums(): Flow<List<AlbumEntity>> {
        return albumDao.getAllAlbums()
    }

    suspend fun fetchAlbum(artist: String, albumTitle: String): AlbumEntity? {
        val albums = albumApi.getAlbums(artist, albumTitle)

        android.util.Log.d(
            "ALBUM_REPOSITORY",
            "Searching for: $albumTitle by $artist"
        )

        android.util.Log.d(
            "ALBUM_REPOSITORY",
            "Number of albums returned: ${albums.size}"
        )

        albums.forEach {
            android.util.Log.d(
                "ALBUM_REPOSITORY",
                "Found: ${it.title} by ${it.artist}"
            )
        }

        val requestedAlbum = albums.firstOrNull {
            it.title?.trim()?.equals(
                albumTitle.trim(),
                ignoreCase = true
            ) == true &&
                    it.artist?.trim()?.equals(
                        artist.trim(),
                        ignoreCase = true
                    ) == true
        } ?: return null

        val albumEntity = AlbumEntity(
            title = requestedAlbum.title!!,
            artist = requestedAlbum.artist!!
        )

        val id = albumDao.addAlbum(albumEntity)
        return albumEntity.copy(id = id.toInt())
    }

    // Get an album by id from room
    suspend fun getAlbumById(id: Int): AlbumEntity? {
        return albumDao.getAlbumById(id)
    }

    // Add an album to room
    suspend fun addAlbum(album: AlbumEntity): Long {
        return albumDao.addAlbum(album)
    }

    // Update an album in room
    suspend fun updateAlbum(album: AlbumEntity) {
        albumDao.updateAlbum(album)
    }

    // Delete an album from room
    suspend fun deleteAlbum(album: AlbumEntity) {
        albumDao.deleteAlbum(album)
    }
}