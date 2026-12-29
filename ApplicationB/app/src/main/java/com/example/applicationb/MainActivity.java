
package com.example.applicationb;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.applicationb.data.Album;
import com.example.applicationb.data.AlbumAdapter;
import com.example.applicationb.viewmodel.AlbumViewModel;

/**
 * Main activity of Application B.
 *
 * Displays albums retrieved from Application A and allows users
 * to add, edit and delete albums.
 *
 * Uses AlbumViewModel to manage album data and observe changes
 * from Application A.
 */
public class MainActivity extends AppCompatActivity {

    private AlbumViewModel albumViewModel;
    private AlbumAdapter albumAdapter;

    /**
     * Initialises the activity, creates the ViewModel,
     * sets up the RecyclerView and observes album data.
     *
     * @param savedInstanceState - previously saved activity state.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        albumViewModel = new ViewModelProvider(
                this,
                new AlbumViewModel.Factory(getContentResolver())
        ).get(AlbumViewModel.class);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        Button btnAddAlbum = findViewById(R.id.btnAddAlbum);

        albumAdapter = new AlbumAdapter(
                new AlbumAdapter.AlbumListener() {

                    @Override
                    public void onEdit(Album album) {
                        showAlbumDialog(album);
                    }

                    @Override
                    public void onDelete(Album album) {
                        deleteAlbum(album);
                    }
                }
        );

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerView.setAdapter(albumAdapter);

        albumViewModel.getAlbums().observe(this, albums -> {
            albumAdapter.setAlbums(albums);
        });

        albumViewModel.getMessage().observe(this, message -> {

            if (message != null) {
                Toast.makeText(
                        this,
                        message,
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        btnAddAlbum.setOnClickListener(v ->
                showAlbumDialog(null)
        );
    }

    /**
     * Displays a dialog allowing the user to add a new album
     * or edit an existing album.
     *
     * @param existingAlbum - the album to edit, or null when adding.
     */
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

                    if (existingAlbum == null) {

                        albumViewModel.addAlbum(title, artist);

                    } else {

                        Album updatedAlbum = new Album(
                                existingAlbum.getId(),
                                title,
                                artist
                        );

                        albumViewModel.updateAlbum(updatedAlbum);
                    }
                })
                .show();
    }

    /**
     * Displays a confirmation dialog before deleting an album.
     *
     * @param album - the album selected for deletion.
     */
    private void deleteAlbum(Album album) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Album")
                .setMessage(
                        "Delete " + album.getTitle() + "?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    albumViewModel.deleteAlbum(album.getId());

                })
                .show();
    }
}
