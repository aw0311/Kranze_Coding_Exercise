package com.example.applicationb.data;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles communication between Application B and Application A's ContentProvider.
 *
 * Allows Application B to retrieve, insert, update, and delete albums, as well as
 * listen for changes to the album database.
 */
public class AlbumContentResolver {

    private static final String AUTHORITY =
            "com.example.applicationa.provider";

    private static final String PATH_ALBUMS = "albums";

    /**
     * URI used to access the albums stored in Application A.
     */
    public static final Uri ALBUM_URI =
            Uri.parse("content://" + AUTHORITY + "/" + PATH_ALBUMS);

    private final ContentResolver contentResolver;

    /**
     * Constructor for the AlbumContentResolver.
     * @param contentResolver - The ContentResolver used to access Application A's content provider.
     */
    public AlbumContentResolver(ContentResolver contentResolver) {
        this.contentResolver = contentResolver;
    }

    /**
     * Retrieves a list of albums from Application A.
     * @return - A list of albums containing their IDs, titles, and artists.
     */
    public List<Album> getAlbums() {

        List<Album> albums = new ArrayList<>();

        Cursor cursor = contentResolver.query(
                ALBUM_URI,
                null,
                null,
                null,
                null
        );

        if (cursor != null) {

            try {
                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    String title = cursor.getString(
                            cursor.getColumnIndexOrThrow("title")
                    );

                    String artist = cursor.getString(
                            cursor.getColumnIndexOrThrow("artist")
                    );

                    albums.add(new Album(id, title, artist));
                }
            } finally {
                cursor.close();
            }
        }

        return albums;
    }

    /**
     * Adds a new album to Application A.
     * @param title - The title of the album.
     * @param artist - The artist of the album.
     * @return - The URI of the newly added album, or null if insertion fails.
     */
    public Uri addAlbum(String title, String artist) {

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("artist", artist);

        return contentResolver.insert(ALBUM_URI, values);
    }

    /**
     * Updates an existing album in Application A.
     * @param album - The album to update.
     * @return - The number albums updated.
     */
    public int updateAlbum(Album album) {

        ContentValues values = new ContentValues();

        values.put("title", album.getTitle());
        values.put("artist", album.getArtist());

        Uri albumUri = ContentUris.withAppendedId(
                ALBUM_URI,
                album.getId()
        );

        return contentResolver.update(
                albumUri,
                values,
                null,
                null
        );
    }

    /**
     * Deletes an album from Application A.
     * @param albumId - The ID of the album to delete.
     * @return - The number of albums deleted.
     */
    public int deleteAlbum(int albumId) {

        Uri albumUri = ContentUris.withAppendedId(
                ALBUM_URI,
                albumId
        );

        return contentResolver.delete(
                albumUri,
                null,
                null
        );
    }

    /**
     * Registers a listener for changes to the album database.
     *
     * When Application A changes an album, the supplied callback
     * is executed on the main thread.
     *
     * @param onAlbumsChanged - Callback to be executed when albums change.
     * @return - The registered ContentObserver.
     */
    public ContentObserver registerAlbumObserver(
            Runnable onAlbumsChanged) {

        ContentObserver observer = new ContentObserver(
                new Handler(Looper.getMainLooper())) {

            @Override
            public void onChange(boolean selfChange) {
                super.onChange(selfChange);

                onAlbumsChanged.run();
            }
        };

        contentResolver.registerContentObserver(
                ALBUM_URI,
                true,
                observer
        );

        return observer;
    }

    /**
     * Unregisters a previously registered ContentObserver.
     * @param observer - The ContentObserver to unregister.
     */
    public void unregisterAlbumObserver(ContentObserver observer) {

        contentResolver.unregisterContentObserver(observer);
    }
}

