package com.example.applicationa

import android.app.Application
import androidx.room.Room
import com.example.applicationa.data.ktor.AlbumAPI
import com.example.applicationa.data.room.AlbumDatabase
import com.example.applicationa.data.repository.AlbumRepository

class AlbumApplication : Application() {

    val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            AlbumDatabase::class.java,
            "album_database"
        ).fallbackToDestructiveMigration().build()
    }

    private val albumApi by lazy {
        AlbumAPI()
    }

    val albumRepo by lazy {
        AlbumRepository(
            db.albumDao(),
            albumApi
        )
    }
}

