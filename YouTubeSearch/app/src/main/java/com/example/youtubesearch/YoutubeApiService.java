package com.example.youtubesearch;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface YoutubeApiService {

    @GET("youtube/v3/search")
    Call<YoutubeResponse> searchVideos(
            @Query("part") String part,
            @Query("q") String searchQuery,
            @Query("type") String type,
            @Query("maxResults") int maxResults,
            @Query("order") String order,
            @Query("key") String apiKey
    );
}
