# YouTube Video Search App

An Android application written in Java that searches YouTube videos using YouTube Data API v3 and displays the results in a RecyclerView.

## Features

- Search YouTube videos using a search field or the keyboard Search action.
- Display video title, description, publish time, channel title, and thumbnail.
- Load thumbnails with Glide.
- Show a loading indicator while the request is running.
- Handle empty search input, network failures, empty results, invalid API configuration, and quota errors.
- Sort results by view count using the YouTube API `order=viewCount` parameter.

## Technologies

- Java and Android XML layouts
- YouTube Data API v3
- Retrofit 2 and Gson
- RecyclerView
- Glide
- AndroidX CardView

## Setup

1. Open the project folder `YouTubeSearch` in Android Studio.
2. Allow Gradle to sync and download the required dependencies.
3. In Google Cloud Console, enable **YouTube Data API v3** for a Google Cloud project.
4. Create an API key and replace the `API_KEY` value in `MainActivity.java` with your key if the instructor-provided key is unavailable or restricted.
5. Run the app on an Android device or emulator with internet access.

## API request

The app calls:

`https://www.googleapis.com/youtube/v3/search`

with `part=snippet`, `type=video`, `maxResults=10`, and `order=viewCount`.

## Notes

- The API key supplied with the assignment is included in `MainActivity.java` as requested by the assignment. For a public production app, do not commit an unrestricted API key; restrict it in Google Cloud Console and consider moving it out of source control.
- YouTube API quota and key restrictions are controlled by Google Cloud project settings.
