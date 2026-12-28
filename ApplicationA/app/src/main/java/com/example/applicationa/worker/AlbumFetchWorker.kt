
package com.example.applicationa.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.Data
import com.example.applicationa.AlbumApplication
import com.example.applicationa.provider.AlbumContentProvider

class AlbumFetchWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val artist = inputData.getString(KEY_ARTIST)
            ?: return Result.failure()

        val albumTitle = inputData.getString(KEY_ALBUM_TITLE)
            ?: return Result.failure()

        return try {

            val app = applicationContext as AlbumApplication

            val album = app.albumRepo.fetchAlbum(
                artist,
                albumTitle
            )

            if (album != null) {

                applicationContext.contentResolver.notifyChange(
                    AlbumContentProvider.ALBUMS_URI,
                    null
                )

                Result.success(
                    Data.Builder()
                        .putInt(KEY_ALBUM_ID, album.id)
                        .build()
                )

            } else {
                Result.failure(
                    Data.Builder()
                        .putString(KEY_ERROR, "Album not found")
                        .build()
                )
            }

        } catch (e: Exception) {

            Result.retry()
        }
    }

    companion object {
        const val KEY_ARTIST = "artist"
        const val KEY_ALBUM_TITLE = "albumTitle"
        const val KEY_ALBUM_ID = "albumId"
        const val KEY_ERROR = "error"
    }
}


