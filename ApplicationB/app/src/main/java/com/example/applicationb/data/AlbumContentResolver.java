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

public class AlbumContentResolver {

    private static final String AUTHORITY =
            "com.example.applicationa.provider";

    private static final String PATH_ALBUMS = "albums";

    public static final Uri ALBUM_URI =
            Uri.parse("content://" + AUTHORITY + "/" + PATH_ALBUMS);

    private final ContentResolver contentResolver;

    public AlbumContentResolver(ContentResolver contentResolver) {
        this.contentResolver = contentResolver;
    }

    // Retrieve all albums from Application A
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

    // Add an album
    public Uri addAlbum(String title, String artist) {

        ContentValues values = new ContentValues();

        values.put("title", title);
        values.put("artist", artist);

        return contentResolver.insert(ALBUM_URI, values);
    }

    // Update an album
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

    // Delete an album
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

    // Listen for album changes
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

    // Stop listening for changes
    public void unregisterAlbumObserver(ContentObserver observer) {

        contentResolver.unregisterContentObserver(observer);
    }
}

