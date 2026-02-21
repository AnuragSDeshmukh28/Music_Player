package com.example.my_music_player.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.my_music_player.R;
import com.example.my_music_player.model.MusicModel;
import java.util.List;

public class MusicAdapter extends RecyclerView.Adapter<MusicAdapter.ViewHolder> {

    private List<MusicModel> musicList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(MusicModel music);
    }

    public MusicAdapter(List<MusicModel> musicList, OnItemClickListener listener) {
        this.musicList = musicList;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.activity_music_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        MusicModel music = musicList.get(position);
        holder.songName.setText(music.getName());

        holder.itemView.setOnClickListener(v -> {
            listener.onItemClick(music);
        });
    }

    @Override
    public int getItemCount() {
        return musicList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView songName;

        public ViewHolder(View itemView) {
            super(itemView);
            songName = itemView.findViewById(R.id.songName);
        }
    }
}