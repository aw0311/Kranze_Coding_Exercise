package com.example.applicationb;

import android.database.ContentObserver;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.applicationb.data.Album;
import com.example.applicationb.data.AlbumAdapter;
import com.example.applicationb.data.AlbumContentResolver;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private AlbumContentResolver albumResolver;
    private AlbumAdapter albumAdapter;
    private ContentObserver albumObserver;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        albumResolver = new AlbumContentResolver(getContentResolver());

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        Button btnAddAlbum = findViewById(R.id.btnAddAlbum);

        albumAdapter = new AlbumAdapter(new AlbumAdapter.AlbumListener() {
            @Override
            public void onEdit(Album album) {
                showAlbumDialog(album);
            }

            @Override
            public void onDelete(Album album) {
                deleteAlbum(album);
            }
        });

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerView.setAdapter(albumAdapter);

        btnAddAlbum.setOnClickListener(v ->
                showAlbumDialog(null)
        );

        loadAlbums();
    }

    private void loadAlbums() {
        executor.execute(() -> {
            List<Album> albums = albumResolver.getAlbums();

            runOnUiThread(() -> {
                albumAdapter.setAlbums(albums);
            });
        });
    }

    private void showAlbumDialog(Album existingAlbum) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 0);

        EditText titleInput = new EditText(this);
        titleInput.setHint("Album Title");

        EditText artistInput = new EditText(this);
        artistInput.setHint("Artist");

        layout.addView(titleInput);
        layout.addView(artistInput);

        // If editing, fill in existing information
        if (existingAlbum != null) {
            titleInput.setText(existingAlbum.getTitle());
            artistInput.setText(existingAlbum.getArtist());
        }

        String dialogTitle =
                existingAlbum == null ? "Add Album" : "Edit Album";

        new AlertDialog.Builder(this)
                .setTitle(dialogTitle)
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {

                    String title =
                            titleInput.getText().toString().trim();

                    String artist =
                            artistInput.getText().toString().trim();

                    if (title.isEmpty() || artist.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Enter both title and artist",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    executor.execute(() -> {

                        if (existingAlbum == null) {

                            Uri result = albumResolver.addAlbum(
                                    title,
                                    artist
                            );

                            runOnUiThread(() -> {

                                if (result == null) {
                                    Toast.makeText(
                                            this,
                                            "Album not found!",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                } else {
                                    Toast.makeText(
                                            this,
                                            "Album added successfully!",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            });

                        } else {

                            Album updatedAlbum = new Album(
                                    existingAlbum.getId(),
                                    title,
                                    artist
                            );

                            albumResolver.updateAlbum(updatedAlbum);
                        }

                        loadAlbums();
                    });
                })
                .show();
    }

    // Delete an album
    private void deleteAlbum(Album album) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Album")
                .setMessage(
                        "Delete " + album.getTitle() + "?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    executor.execute(() -> {

                        albumResolver.deleteAlbum(
                                album.getId()
                        );

                        loadAlbums();
                    });
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}