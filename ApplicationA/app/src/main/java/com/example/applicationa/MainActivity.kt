package com.example.applicationa

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        testAlbumRequest()
    }

    private fun testAlbumRequest() {
        val app = application as AlbumApplication

        lifecycleScope.launch {

            try {

                // Request an album from TheAudioDB
                val success = app.albumRepo.fetchAlbum(
                    artist = "pink floyd",
                    albumTitle = "wish you were here"
                )

                Log.d("ALBUM_TEST", "Fetch successful: $success")

                // Retrieve albums from Room
                val albums = withContext(Dispatchers.IO) {
                    app.albumRepo.getAlbums().first()
                }

                // Print every album stored in Room
                albums.forEach { album ->

                    Log.d(
                        "ALBUM_TEST",
                        "ID: ${album.id}, " +
                                "Title: ${album.title}, " +
                                "Artist: ${album.artist}"
                    )
                }

            } catch (e: Exception) {

                Log.e(
                    "ALBUM_TEST",
                    "Something went wrong",
                    e
                )
            }
        }
    }
}