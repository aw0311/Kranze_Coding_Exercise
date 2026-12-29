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

/**
 * Main activity for Application A.
 *
 * Tests the retrieval of albums stored in the Room database
 * through the AlbumRepository and logs the retrieved information.
 */
class MainActivity : AppCompatActivity() {

    /**
     * Initializes the activity and starts the album retrieval test.
     *
     * @param savedInstanceState - previously saved activity state.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        testAlbumRequest()
    }

    /**
     * Retrieves all albums from the Room database using AlbumRepository.
     */
    private fun testAlbumRequest() {
        val app = application as AlbumApplication

        lifecycleScope.launch {

            try {

                val albums = withContext(Dispatchers.IO) {
                    app.albumRepo.getAlbums().first()
                }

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