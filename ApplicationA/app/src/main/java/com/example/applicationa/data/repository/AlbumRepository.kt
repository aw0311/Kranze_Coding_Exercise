package com.example.applicationa.data.repository

import com.example.applicationa.data.ktor.AlbumAPI
import com.example.applicationa.data.room.AlbumDao
import com.example.applicationa.data.room.AlbumEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository class for handling album-related operations.
 */
class AlbumRepository(
    private val albumDao: AlbumDao,
    private val albumApi: AlbumAPI
) {

    /**
     * Retrieves all albums from the database.
     *
     * @return Flow of a list of AlbumEntity objects.
     */
    fun getAlbums(): Flow<List<AlbumEntity>> {
        return albumDao.getAllAlbums()
    }

    /**
     * Fetches an album from the API and adds it to the database.
     *
     * @param artist - Name of the artist.
     * @param albumTitle - Title of the album.
     * @return AlbumEntity object representing the fetched album, or null if no match.
     */
    suspend fun fetchAlbum(artist: String, albumTitle: String): AlbumEntity? {
        val albums = albumApi.getAlbums(artist, albumTitle)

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

    /**
     * Retrieves an album by its ID from the database.
     *
     * @param id - ID of the album.
     * @return AlbumEntity object representing the retrieved album, or null if not found.
     */
    suspend fun getAlbumById(id: Int): AlbumEntity? {
        return albumDao.getAlbumById(id)
    }

    /**
     * Updates an existing album in the database.
     *
     * @param album - AlbumEntity object representing the updated album.
     */
    suspend fun updateAlbum(album: AlbumEntity) {
        albumDao.updateAlbum(album)
    }

    /**
     * Deletes an album from the database.
     *
     * @param album - AlbumEntity object representing the album to be deleted.
     */
    suspend fun deleteAlbum(album: AlbumEntity) {
        albumDao.deleteAlbum(album)
    }
}