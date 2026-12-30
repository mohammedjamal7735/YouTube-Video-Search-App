package com.example.youtubesearch;

import com.google.gson.annotations.SerializedName;

public class VideoItem {
    public Id id;
    public Snippet snippet;

    public static class Id {
        public String videoId;
    }

    public static class Snippet {
        public String title;
        public String description;
        public String channelTitle;
        public String publishedAt;
        public Thumbnails thumbnails;

        public static class Thumbnails {
            @SerializedName("default")
            public Thumbnail defaultThumb;
            public Thumbnail medium;
            public Thumbnail high;
        }

        public static class Thumbnail {
            public String url;
        }
    }
}
