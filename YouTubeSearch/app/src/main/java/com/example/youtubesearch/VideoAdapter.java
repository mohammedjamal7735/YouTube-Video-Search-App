package com.example.youtubesearch;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private final List<VideoItem> videoList;

    public VideoAdapter(List<VideoItem> videoList) {
        this.videoList = videoList;
    }

    public void setVideos(List<VideoItem> videos) {
        videoList.clear();
        if (videos != null) {
            videoList.addAll(videos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        VideoItem video = videoList.get(position);

        String title = "";
        String channel = "";
        String description = "";
        String publishedAt = "";
        String thumbnailUrl = null;

        if (video != null && video.snippet != null) {
            title = safe(video.snippet.title);
            channel = safe(video.snippet.channelTitle);
            description = safe(video.snippet.description);
            publishedAt = formatPublishTime(video.snippet.publishedAt);

            if (video.snippet.thumbnails != null) {
                if (video.snippet.thumbnails.medium != null) {
                    thumbnailUrl = video.snippet.thumbnails.medium.url;
                } else if (video.snippet.thumbnails.high != null) {
                    thumbnailUrl = video.snippet.thumbnails.high.url;
                } else if (video.snippet.thumbnails.defaultThumb != null) {
                    thumbnailUrl = video.snippet.thumbnails.defaultThumb.url;
                }
            }
        }

        holder.videoTitle.setText(title);
        holder.channelTitle.setText("Channel: " + channel);
        holder.publishTime.setText("Published: " + publishedAt);
        holder.videoDescription.setText(description);

        Glide.with(holder.itemView.getContext())
                .load(thumbnailUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(holder.videoThumbnail);
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "Not available" : value;
    }

    private String formatPublishTime(String value) {
        if (value == null || value.isEmpty()) return "Not available";

        SimpleDateFormat input = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        input.setTimeZone(TimeZone.getTimeZone("UTC"));

        try {
            Date date = input.parse(value);
            SimpleDateFormat output = new SimpleDateFormat(
                    "dd MMM yyyy, hh:mm a", Locale.getDefault());
            return date == null ? value : output.format(date);
        } catch (ParseException e) {
            return value;
        }
    }

    @Override
    public int getItemCount() {
        return videoList == null ? 0 : videoList.size();
    }

    static class VideoViewHolder extends RecyclerView.ViewHolder {
        final ImageView videoThumbnail;
        final TextView videoTitle;
        final TextView channelTitle;
        final TextView publishTime;
        final TextView videoDescription;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            videoThumbnail = itemView.findViewById(R.id.videoThumbnail);
            videoTitle = itemView.findViewById(R.id.videoTitle);
            channelTitle = itemView.findViewById(R.id.channelTitle);
            publishTime = itemView.findViewById(R.id.publishTime);
            videoDescription = itemView.findViewById(R.id.videoDescription);
        }
    }
}
