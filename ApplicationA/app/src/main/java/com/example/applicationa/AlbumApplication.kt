package com.example.applicationa

import android.app.Application
import androidx.room.Room
import com.example.applicationa.data.ktor.AlbumAPI
import com.example.applicationa.data.room.AlbumDatabase
import com.example.applicationa.data.repository.AlbumRepository

/**
 * Custom Application class for the Application A.
 *
 * Initializes the Room database, AlbumAPI, and AlbumRepository.
 *
 * Uses lazy initialization to ensure they are only initialized when they are needed.
 */
class AlbumApplication : Application() {

    /**
     * Room database instance.
     *
     * Creates the database using the application context.
     */
    val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            AlbumDatabase::class.java,
            "album_database"
        ).fallbackToDestructiveMigration().build()
    }

    /**
     * AlbumAPI instance used to retrieve album information from TheAudioDB.
     */
    private val albumApi by lazy {
        AlbumAPI()
    }

    /**
     * AlbumRepository instance used to handle album storage and retrieval.
     */
    val albumRepo by lazy {
        AlbumRepository(
            db.albumDao(),
            albumApi
        )
    }
}

