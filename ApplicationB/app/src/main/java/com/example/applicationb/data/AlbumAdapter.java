package com.example.applicationb.data;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.applicationb.R;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for displaying a list of albums.
 *
 * Handles displaying album titles and artists,
 * as well as providing buttons for editing and deleting albums.
 */
public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder> {

    /**
     * Interface for handling album-related actions.
     */
    public interface AlbumListener {
        /**
         * Called when the "Edit" button is clicked.
         * @param album - The album that was clicked.
         */
        void onEdit(Album album);

        /**
         * Called when the "Delete" button is clicked.
         * @param album - The album that was clicked.
         */
        void onDelete(Album album);
    }

    private final List<Album> albums = new ArrayList<>();
    private final AlbumListener listener;

    /**
     * Constructor for the AlbumAdapter with a listener for actions.
     * @param listener - handles edit and delete actions
     */
    public AlbumAdapter(AlbumListener listener) {
        this.listener = listener;
    }

    /**
     * Replaces the currently displayed albums with a new list.
     * @param newAlbums - The new list of albums to display.
     */
    public void setAlbums(List<Album> newAlbums) {
        albums.clear();
        albums.addAll(newAlbums);
        notifyDataSetChanged();
    }

    /**
     * Creates a new ViewHolder by inflating the album item layout.
     * @param parent   The ViewGroup into which the new View will be added after it is bound to
     *                 an adapter position.
     * @param viewType The view type of the new View.
     * @return a new AlbumViewHolder.
     */
    @NonNull
    @Override
    public AlbumViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.album_item, parent, false);

        return new AlbumViewHolder(view);
    }

    /**
     * Binds album information to the views of a ViewHolder.
     *
     * Sets the album title and artist and assigns click listeners
     * to the edit and delete buttons.
     *
     * @param holder   The ViewHolder containing the album views
     * @param position The position of the album within the list.
     */
    @Override
    public void onBindViewHolder(
            @NonNull AlbumViewHolder holder,
            int position) {

        Album album = albums.get(position);

        holder.txtTitle.setText(album.getTitle());
        holder.txtArtist.setText(album.getArtist());

        holder.btnEdit.setOnClickListener(v ->
                listener.onEdit(album)
        );

        holder.btnDelete.setOnClickListener(v ->
                listener.onDelete(album)
        );
    }

    /**
     * Returns the number of albums in the list.
     * @return - The number of albums in the list.
     */
    @Override
    public int getItemCount() {
        return albums.size();
    }

    /**
     * ViewHolder that stores references to the views
     * used to display an individual album.
     */
    static class AlbumViewHolder extends RecyclerView.ViewHolder {

        TextView txtTitle;
        TextView txtArtist;
        Button btnEdit;
        Button btnDelete;

        /**
         * Constructor for the AlbumViewHolder, initializing the album item views.
         * @param itemView - The View representing the album item.
         */
        public AlbumViewHolder(@NonNull View itemView) {
            super(itemView);

            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtArtist = itemView.findViewById(R.id.txtArtist);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
