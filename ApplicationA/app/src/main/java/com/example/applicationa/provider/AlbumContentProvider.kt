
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

class AlbumContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.example.applicationa.provider"

        const val PATH_ALBUMS = "albums"

        val ALBUM_URI: Uri =
            Uri.parse("content://$AUTHORITY/$PATH_ALBUMS")
    }

    private val albumRepository by lazy {
        (context!!.applicationContext as AlbumApplication).albumRepo
    }

    override fun onCreate(): Boolean {
        return true
    }

    // Retrieve albums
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

    // Insert album
    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri? {

        val title = values?.getAsString("title")
            ?: return null

        val artist = values?.getAsString("artist")
            ?: return null

        val id = runBlocking {

            albumRepository.addAlbum(
                AlbumEntity(
                    title = title,
                    artist = artist
                )
            )
        }

        if (id == -1L) return null

        val newUri = ContentUris.withAppendedId(
            ALBUM_URI,
            id
        )

        context!!.contentResolver.notifyChange(
            ALBUM_URI,
            null
        )

        return newUri
    }

    // Update album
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

    // Delete album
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

    // Return the MIME type
    override fun getType(uri: Uri): String {

        return if (uri.lastPathSegment == PATH_ALBUMS) {
            "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_ALBUMS"
        } else {
            "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH_ALBUMS"
        }
    }
}
