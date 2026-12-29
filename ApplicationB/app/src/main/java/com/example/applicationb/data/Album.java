package com.example.applicationb.data;

/**
 * Album class to represent an album with a title, artist, and ID.
 */
public class Album {
    private int id;
    private String title;
    private String artist;

    /**
     * Constructor for the Album class.
     * @param id - The unique identifier for the album.
     * @param title - The title of the album.
     * @param artist - The artist of the album.
     */
    public Album(int id, String title, String artist) {
        this.id = id;
        this.title = title;
        this.artist = artist;
    }

    /**
     * Get the unique identifier for the album.
     * @return - The unique identifier for the album.
     */
    public int getId() {
        return id;
    }

    /**
     * Get the title of the album.
     * @return - The title of the album.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Get the artist of the album.
     * @return - The artist of the album.
     */
    public String getArtist() {
        return artist;
    }

    /**
     * Set the unique identifier for the album.
     * @param id - The unique identifier for the album.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Set the title of the album.
     * @param title - The title of the album.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Set the artist of the album.
     * @param artist - The artist of the album.
     */
    public void setArtist(String artist) {
        this.artist = artist;
    }
}
