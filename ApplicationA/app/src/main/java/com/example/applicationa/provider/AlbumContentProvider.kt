
package com.example.applicationa.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.applicationa.AlbumApplication
import com.example.applicationa.data.room.AlbumEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * ContentProvider that allows other applications to access
 * and manage albums stored in Application A's Room database.
 */
class AlbumContentProvider : ContentProvider() {

    /**
     * Contains the authority, path and URI used to access albums.
     */
    companion object {
        const val AUTHORITY = "com.example.applicationa.provider"

        const val PATH_ALBUMS = "albums"

        val ALBUM_URI: Uri =
            Uri.parse("content://$AUTHORITY/$PATH_ALBUMS")
    }

    /**
     * Initializes the AlbumRepository instance.
     */
    private val albumRepository by lazy {
        (context!!.applicationContext as AlbumApplication).albumRepo
    }

    /**
     * Initializes the ContentProvider.
     *
     * @return true if the provider is successfully initialized, false otherwise.
     */
    override fun onCreate(): Boolean {
        return true
    }

    /**
     * Retrieves albums from the Room database.
     *
     * @param uri - The URI identifying the requested album or collection.
     * @param projection - The columns to include in the result set.
     * @param selection - The selection criteria for the query.
     * @param selectionArgs - The arguments for the selection criteria.
     * @param sortOrder - The sort order for the result set.
     * @return A Cursor containing the requested albums.
     */
    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {

        val cursor = MatrixCursor(
            arrayOf("id", "title", "artist")
        )

        val albums = runBlocking {
            if (uri.lastPathSegment != PATH_ALBUMS) {
                val id = ContentUris.parseId(uri).toInt()

                albumRepository.getAlbumById(id)
                    ?.let { listOf(it) }
                    ?: emptyList()
            } else {
                albumRepository.getAlbums().first()
            }
        }

        albums.forEach { album ->
            cursor.addRow(
                arrayOf(
                    album.id,
                    album.title,
                    album.artist
                )
            )
        }

        cursor.setNotificationUri(
            context!!.contentResolver,
            ALBUM_URI
        )

        return cursor
    }

    /**
     * Inserts a new album into the Room database.
     *
     * @param uri - The URI identifying the album collection.
     * @param values - The title and artist for the new album, given by the requesting application.
     * @return The URI for the newly inserted album, or null if insertion fails.
     */
    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri? {

        val title = values?.getAsString("title")
            ?: return null

        val artist = values?.getAsString("artist")
            ?: return null

        val album = runBlocking {

            albumRepository.fetchAlbum(
                    artist = artist,
                    albumTitle = title
            )
        }

        if (album == null) return null

        val newUri = ContentUris.withAppendedId(
            ALBUM_URI,
            album.id.toLong()
        )

        context!!.contentResolver.notifyChange(
            ALBUM_URI,
            null
        )

        return newUri
    }

    /**
     * Updates an existing album in the Room database.
     *
     * @param uri - The URI identifying the album to be updated.
     * @param values - The new title and artist for the album, given by the requesting application.
     * @param selection - The selection criteria for the update.
     * @param selectionArgs - The arguments for the selection criteria.
     * @return The number of albums updated, or 0 if the update fails.
     */
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {

        val id = ContentUris.parseId(uri).toInt()

        val title = values?.getAsString("title")
            ?: return 0

        val artist = values?.getAsString("artist")
            ?: return 0

        val updated = runBlocking {
            val existingAlbum = albumRepository.getAlbumById(id)
                ?: return@runBlocking false

            albumRepository.updateAlbum(
                existingAlbum.copy(
                    title = title,
                    artist = artist
                )
            )

            true
        }

        if (updated) {
            context!!.contentResolver.notifyChange(
                ALBUM_URI,
                null
            )

            return 1
        }

        return 0
    }

    /**
     * Deletes an album from the Room database.
     *
     * @param uri - The URI identifying the album to be deleted.
     * @param selection - The selection criteria for the deletion.
     * @param selectionArgs - The arguments for the selection criteria.
     * @return The number of albums deleted, or 0 if the deletion fails.
     */
    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {

        val id = ContentUris.parseId(uri).toInt()

        val deleted = runBlocking {

            val existingAlbum = albumRepository.getAlbumById(id)
                ?: return@runBlocking false

            albumRepository.deleteAlbum(existingAlbum)

            true
        }

        if (deleted) {
            context!!.contentResolver.notifyChange(
                ALBUM_URI,
                null
            )

            return 1
        }

        return 0
    }

    override fun getType(p0: Uri): String? {
        TODO("Not yet implemented")
    }

}
