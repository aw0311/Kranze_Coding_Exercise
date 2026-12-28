package com.example.applicationa.data.ktor;

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class AlbumAPI {
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15000
            connectTimeoutMillis = 15000
            socketTimeoutMillis = 15000
        }
    }

    suspend fun getAlbums(artist: String, title: String):List<AlbumDto> {
        val response: AlbumResponse = client.get(ALBUMS_URL) {
            parameter("s", artist)
            parameter("a", title)
        }.body()

        android.util.Log.d(
            "ALBUM_API",
            "Albums returned: ${response.albums}"
        )

        return response.albums ?: emptyList()
    }

    companion object {
        private const val ALBUMS_URL = "https://www.theaudiodb.com/api/v1/json/123/searchalbum.php"
    }

}