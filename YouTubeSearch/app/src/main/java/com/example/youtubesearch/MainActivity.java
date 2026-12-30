package com.example.youtubesearch;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private EditText searchEditText;
    private Button searchButton;
    private ProgressBar progressBar;
    private TextView statusText;
    private RecyclerView recyclerView;
    private VideoAdapter videoAdapter;
    private YoutubeApiService apiService;
    private Call<YoutubeResponse> currentCall;

    // The API key supplied in the assignment.
    private static final String API_KEY = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";
    private static final int MAX_RESULTS = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        recyclerView = findViewById(R.id.recyclerView);

        videoAdapter = new VideoAdapter(new ArrayList<>());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(videoAdapter);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://www.googleapis.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(YoutubeApiService.class);

        searchButton.setOnClickListener(v -> startSearch());

        // Allow the user to start a search using the keyboard Search/Enter key.
        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            boolean enterPressed = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;

            if (actionId == EditorInfo.IME_ACTION_SEARCH || enterPressed) {
                startSearch();
                return true;
            }
            return false;
        });
    }

    private void startSearch() {
        String query = searchEditText.getText().toString().trim();

        if (query.isEmpty()) {
            searchEditText.setError("Please enter a search term");
            searchEditText.requestFocus();
            Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show();
            return;
        }

        performSearch(query);
    }

    private void performSearch(String query) {
        if (currentCall != null) {
            currentCall.cancel();
        }

        setLoading(true);
        videoAdapter.setVideos(new ArrayList<>());
        recyclerView.setVisibility(View.GONE);
        statusText.setVisibility(View.GONE);

        // The optional order parameter sorts results by view count.
        currentCall = apiService.searchVideos(
                "snippet", query, "video", MAX_RESULTS, "viewCount", API_KEY
        );

        currentCall.enqueue(new Callback<YoutubeResponse>() {
            @Override
            public void onResponse(Call<YoutubeResponse> call, Response<YoutubeResponse> response) {
                if (isFinishing() || isDestroyed()) return;

                setLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().items == null || response.body().items.isEmpty()) {
                        showStatus("No videos found. Try a different search term.");
                    } else {
                        videoAdapter.setVideos(response.body().items);
                        recyclerView.setVisibility(View.VISIBLE);
                        statusText.setVisibility(View.GONE);
                    }
                } else {
                    showStatus(getApiErrorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<YoutubeResponse> call, Throwable t) {
                if (isFinishing() || isDestroyed() || call.isCanceled()) return;

                setLoading(false);
                showStatus("Network error. Check your internet connection and try again.");
            }
        });
    }

    private String getApiErrorMessage(Response<YoutubeResponse> response) {
        String reason = "";
        String message = "";

        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                YoutubeError error = new Gson().fromJson(errorJson, YoutubeError.class);
                if (error != null && error.error != null) {
                    message = error.error.message == null ? "" : error.error.message;
                    if (error.error.errors != null && !error.error.errors.isEmpty()) {
                        reason = error.error.errors.get(0).reason == null
                                ? "" : error.error.errors.get(0).reason;
                    }
                }
            }
        } catch (IOException ignored) {
            // Use the HTTP status fallback below.
        } catch (Exception ignored) {
            // Malformed error response; use the HTTP status fallback below.
        }

        if ("keyInvalid".equalsIgnoreCase(reason)
                || "accessNotConfigured".equalsIgnoreCase(reason)) {
            return "Invalid API key or YouTube Data API v3 is not enabled for this key.";
        }

        if ("quotaExceeded".equalsIgnoreCase(reason)
                || "dailyLimitExceeded".equalsIgnoreCase(reason)) {
            return "YouTube API quota exceeded. Please try again later.";
        }

        if (response.code() == 400 || response.code() == 403) {
            return message.isEmpty()
                    ? "The API rejected the request. Check the API key and API settings."
                    : "YouTube API error: " + message;
        }

        return "Search failed (HTTP " + response.code() + "). Please try again.";
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        searchButton.setEnabled(!loading);
        searchEditText.setEnabled(!loading);
    }

    private void showStatus(String message) {
        recyclerView.setVisibility(View.GONE);
        statusText.setText(message);
        statusText.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        if (currentCall != null) {
            currentCall.cancel();
        }
        super.onDestroy();
    }
}
