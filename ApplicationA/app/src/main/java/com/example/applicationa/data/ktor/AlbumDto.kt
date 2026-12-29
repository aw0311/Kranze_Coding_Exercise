package com.example.applicationa.data.ktor

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents an album returned by TheAudioDB API.
 *
 * @property id - unique identifier of the album.
 * @property title - title of the album.
 * @property artist - name of the artist.
 * @property albumThumb - URL to the album thumbnail image.
 * @property yearReleased - year the album was released.
 */
@Serializable
data class AlbumDto(
    @SerialName("idAlbum")
    val id: String? = null,

    @SerialName("strAlbum")
    val title: String? = null,

    @SerialName("strArtist")
    val artist: String? = null,

    @SerialName("strAlbumThumb")
    val albumThumb: String? = null,

    @SerialName("intYearReleased")
    val yearReleased: String? = null
)

/**
 * Represents the response from TheAudioDB API.
 *
 * @property albums - list of AlbumDto objects representing the search results.
 */
@Serializable
data class AlbumResponse(
    @SerialName("album")
    val albums: List<AlbumDto>? = null
)