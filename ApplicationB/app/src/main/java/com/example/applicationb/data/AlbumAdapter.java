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

public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder> {

    public interface AlbumListener {
        void onEdit(Album album);
        void onDelete(Album album);
    }

    private final List<Album> albums = new ArrayList<>();
    private final AlbumListener listener;

    public AlbumAdapter(AlbumListener listener) {
        this.listener = listener;
    }

    // Replace the displayed albums
    public void setAlbums(List<Album> newAlbums) {
        albums.clear();
        albums.addAll(newAlbums);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AlbumViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.album_item, parent, false);

        return new AlbumViewHolder(view);
    }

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

    @Override
    public int getItemCount() {
        return albums.size();
    }

    static class AlbumViewHolder extends RecyclerView.ViewHolder {

        TextView txtTitle;
        TextView txtArtist;
        Button btnEdit;
        Button btnDelete;

        public AlbumViewHolder(@NonNull View itemView) {
            super(itemView);

            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtArtist = itemView.findViewById(R.id.txtArtist);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
