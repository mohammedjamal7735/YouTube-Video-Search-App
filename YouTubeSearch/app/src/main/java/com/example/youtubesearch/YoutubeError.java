package com.example.youtubesearch;

import java.util.List;

public class YoutubeError {
    public ErrorDetails error;

    public static class ErrorDetails {
        public String message;
        public List<ErrorItem> errors;
    }

    public static class ErrorItem {
        public String reason;
    }
}
