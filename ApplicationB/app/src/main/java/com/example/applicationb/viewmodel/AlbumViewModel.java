
package com.example.applicationb.viewmodel;

import android.content.ContentResolver;
import android.database.ContentObserver;
import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.applicationb.data.Album;
import com.example.applicationb.data.AlbumContentResolver;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ViewModel responsible for managing album data in Application B.
 *
 * Communicates with Application A through AlbumContentResolver,
 * manages album operations and observes changes to the album database.
 */
public class AlbumViewModel extends ViewModel {

    private final AlbumContentResolver albumResolver;

    private final MutableLiveData<List<Album>> albums =
            new MutableLiveData<>();

    private final MutableLiveData<String> message =
            new MutableLiveData<>();

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private ContentObserver albumObserver;

    /**
     * Creates the ViewModel and registers an observer
     * for changes to Application A's album database.
     *
     * @param contentResolver - resolver used to communicate with Application A.
     */
    public AlbumViewModel(ContentResolver contentResolver) {

        albumResolver = new AlbumContentResolver(contentResolver);

        registerAlbumObserver();

        loadAlbums();
    }

    /**
     * Returns observable album data.
     *
     * @return LiveData containing the current album list
     */
    public LiveData<List<Album>> getAlbums() {
        return albums;
    }

    /**
     * Returns observable status messages.
     *
     * @return LiveData containing messages about album changes
     */
    public LiveData<String> getMessage() {
        return message;
    }

    /**
     * Retrieves albums from Application A and updates the album list.
     */
    public void loadAlbums() {

        executor.execute(() -> {
            List<Album> albumList = albumResolver.getAlbums();

            albums.postValue(albumList);
        });
    }

    /**
     * Registers a ContentObserver to detect changes
     * made to albums in Application A.
     */
    private void registerAlbumObserver() {

        albumObserver = albumResolver.registerAlbumObserver(() -> {

            loadAlbums();

            message.setValue("Albums have been updated!");

        });
    }

    /**
     * Adds a new album through Application A's ContentProvider.
     *
     * @param title - the album title.
     * @param artist - the album artist.
     */
    public void addAlbum(String title, String artist) {

        executor.execute(() -> {

            Uri result = albumResolver.addAlbum(title, artist);

            if (result == null) {
                message.postValue("Album not found!");
            } else {
                message.postValue("Album added successfully!");
            }

            loadAlbums();
        });
    }

    /**
     * Updates an existing album through Application A.
     *
     * @param album - the album containing the updated information.
     */
    public void updateAlbum(Album album) {

        executor.execute(() -> {

            int result = albumResolver.updateAlbum(album);

            if (result > 0) {
                message.postValue("Album updated successfully!");
            } else {
                message.postValue("Unable to update album!");
            }

            loadAlbums();
        });
    }

    /**
     * Deletes an album through Application A.
     *
     * @param albumId - the ID of the album to delete.
     */
    public void deleteAlbum(int albumId) {

        executor.execute(() -> {

            int result = albumResolver.deleteAlbum(albumId);

            if (result > 0) {
                message.postValue("Album deleted successfully!");
            } else {
                message.postValue("Unable to delete album!");
            }

            loadAlbums();
        });
    }

    /**
     * Unregisters the ContentObserver and shuts down
     * the background executor when the ViewModel is destroyed.
     */
    @Override
    protected void onCleared() {
        super.onCleared();

        if (albumObserver != null) {
            albumResolver.unregisterAlbumObserver(albumObserver);
        }

        executor.shutdown();
    }

    /**
     * Factory used to create AlbumViewModel with a ContentResolver.
     */
    public static class Factory implements ViewModelProvider.Factory {

        private final ContentResolver contentResolver;

        public Factory(ContentResolver contentResolver) {
            this.contentResolver = contentResolver;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(
                Class<T> modelClass) {

            if (modelClass.isAssignableFrom(AlbumViewModel.class)) {
                return (T) new AlbumViewModel(contentResolver);
            }

            throw new IllegalArgumentException(
                    "Unknown ViewModel class"
            );
        }
    }
}

