package com.example.myapplication;

import com.example.myapplication.Track;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {
    @GET("tracks/")
    Call<ApiResponse> searchTracks(
            @Query("client_id") String clientId,
            @Query("format") String format,
            @Query("limit") int limit,
            @Query("search") String query
    );

    class ApiResponse {
        public List<Track> results;
    }

}
