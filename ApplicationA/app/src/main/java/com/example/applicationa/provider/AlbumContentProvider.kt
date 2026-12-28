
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
import com.example.applicationa.worker.AlbumFetchWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class AlbumContentProvider : ContentProvider() {

    private lateinit var repository:
            com.example.applicationa.data.repository.AlbumRepository

    override fun onCreate(): Boolean {

        val app = context?.applicationContext as? AlbumApplication
            ?: return false

        repository = app.albumRepo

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

        val columns = projection ?: DEFAULT_COLUMNS

        require(columns.all { it in DEFAULT_COLUMNS }) {
            "Invalid projection"
        }

        return runBlocking(Dispatchers.IO) {

            val cursor = MatrixCursor(columns)

            when (uriMatcher.match(uri)) {

                ALBUMS -> {

                    val albums = repository.getAlbums().first()

                    albums.forEach { album ->
                        cursor.addRow(
                            columns.map { column ->
                                when (column) {
                                    "id" -> album.id
                                    "title" -> album.title
                                    "artist" -> album.artist
                                    else -> null
                                }
                            }
                        )
                    }
                }

                ALBUM_ID -> {

                    val id = ContentUris.parseId(uri).toInt()

                    val album = repository.getAlbumById(id)

                    album?.let {
                        cursor.addRow(
                            columns.map { column ->
                                when (column) {
                                    "id" -> it.id
                                    "title" -> it.title
                                    "artist" -> it.artist
                                    else -> null
                                }
                            }
                        )
                    }
                }

                else -> throw IllegalArgumentException(
                    "Unknown URI: $uri"
                )
            }

            cursor.setNotificationUri(
                context?.contentResolver,
                ALBUMS_URI
            )

            cursor
        }
    }

    // Identify returned data
    override fun getType(uri: Uri): String? {

        return when (uriMatcher.match(uri)) {

            ALBUMS ->
                "vnd.android.cursor.dir/vnd.com.example.applicationa.album"

            ALBUM_ID ->
                "vnd.android.cursor.item/vnd.com.example.applicationa.album"

            else -> null
        }
    }

    // Insert album
    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri {

        if (uriMatcher.match(uri) != ALBUMS) {
            throw IllegalArgumentException("Invalid URI")
        }

        val contentValues = values
            ?: throw IllegalArgumentException("Values required")

        val title = contentValues.getAsString("title")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: throw IllegalArgumentException("Title required")

        val artist = contentValues.getAsString("artist")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: throw IllegalArgumentException("Artist required")

        val id = runBlocking(Dispatchers.IO) {

            repository.addAlbum(
                AlbumEntity(
                    title = title,
                    artist = artist
                )
            )
        }

        val newUri = ContentUris.withAppendedId(
            ALBUMS_URI,
            id
        )

        notifyAlbumsChanged()

        return newUri
    }

    // Update album
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {

        if (uriMatcher.match(uri) != ALBUM_ID) {
            throw IllegalArgumentException("Invalid album URI")
        }

        val id = ContentUris.parseId(uri).toInt()

        val updated = runBlocking(Dispatchers.IO) {

            val album = repository.getAlbumById(id)
                ?: return@runBlocking 0

            val contentValues = values
                ?: return@runBlocking 0

            val updatedAlbum = album.copy(
                title = contentValues.getAsString("title")
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?: album.title,

                artist = contentValues.getAsString("artist")
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?: album.artist
            )

            repository.updateAlbum(updatedAlbum)

            1
        }

        if (updated > 0) {
            notifyAlbumsChanged()
        }

        return updated
    }

    // Delete album
    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {

        if (uriMatcher.match(uri) != ALBUM_ID) {
            throw IllegalArgumentException("Invalid album URI")
        }

        val id = ContentUris.parseId(uri).toInt()

        val deleted = runBlocking(Dispatchers.IO) {

            val album = repository.getAlbumById(id)
                ?: return@runBlocking 0

            repository.deleteAlbum(album)

            1
        }

        if (deleted > 0) {
            notifyAlbumsChanged()
        }

        return deleted
    }

    // Request an album from TheAudioDB
    override fun call(
        method: String,
        arg: String?,
        extras: Bundle?
    ): Bundle? {

        if (method != METHOD_REQUEST_ALBUM) {
            return super.call(method, arg, extras)
        }

        val requestExtras = extras
            ?: throw IllegalArgumentException("Request data required")

        val artist = requestExtras.getString("artist")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: throw IllegalArgumentException("Artist required")

        val albumTitle = requestExtras.getString("albumTitle")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: throw IllegalArgumentException("Album title required")

        val input = Data.Builder()
            .putString(AlbumFetchWorker.KEY_ARTIST, artist)
            .putString(AlbumFetchWorker.KEY_ALBUM_TITLE, albumTitle)
            .build()

        val request = OneTimeWorkRequestBuilder<AlbumFetchWorker>()
            .setInputData(input)
            .build()

        WorkManager.getInstance(context!!)
            .enqueue(request)

        return Bundle().apply {
            putBoolean("accepted", true)
            putString("message", "Album request queued")
        }
    }

    // Notify other applications
    private fun notifyAlbumsChanged() {

        context?.contentResolver?.notifyChange(
            ALBUMS_URI,
            null
        )
    }


    companion object {

        const val AUTHORITY =
            "com.example.applicationa.provider"

        const val METHOD_REQUEST_ALBUM =
            "requestAlbum"

        val ALBUMS_URI: Uri =
            Uri.parse("content://$AUTHORITY/albums")

        private const val ALBUMS = 1
        private const val ALBUM_ID = 2

        private val DEFAULT_COLUMNS =
            arrayOf("id", "title", "artist")

        private val uriMatcher = UriMatcher(
            UriMatcher.NO_MATCH
        ).apply {

            addURI(AUTHORITY, "albums", ALBUMS)
            addURI(AUTHORITY, "albums/#", ALBUM_ID)
        }
    }
}
