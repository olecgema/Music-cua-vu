package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class TrackAdapter extends RecyclerView.Adapter<TrackAdapter.ViewHolder> {
    private Context context;
    private List<Track> trackList;

    public TrackAdapter(Context context, List<Track> tracks) {
        this.context = context;
        this.trackList = tracks;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_track, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Track track = trackList.get(position);
        holder.textTrackName.setText(track.getName());
        holder.textArtistName.setText(track.getArtistName());
        Glide.with(context).load(track.getImage()).into(holder.imageTrack);

        holder.itemView.setOnClickListener(v -> {
            Context itemContext = holder.itemView.getContext(); // Lấy context từ view

            Intent i = new Intent(itemContext, PlayerActivity.class);
            i.putExtra("title", track.getName());
            i.putExtra("artist", track.getArtistName());
            i.putExtra("audio", track.getAudio());
            i.putExtra("image", track.getImage());

            // Bỏ dòng này đi:
            // i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            itemContext.startActivity(i); // OK vì context là Activity
        });
    }

    @Override
    public int getItemCount() {
        return trackList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageTrack;
        TextView textTrackName, textArtistName;

        public ViewHolder(View itemView) {
            super(itemView);
            imageTrack = itemView.findViewById(R.id.imageTrack);
            textTrackName = itemView.findViewById(R.id.textTrackName);
            textArtistName = itemView.findViewById(R.id.textArtistName);
        }
    }
}
