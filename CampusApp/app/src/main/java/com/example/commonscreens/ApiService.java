package com.example.commonscreens;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

// REST endpoints (test these in Postman first)
public interface ApiService {

    @GET("posts?_limit=15")
    Call<List<Post>> getPosts();

    @POST("posts")
    Call<Post> createPost(@Body Post post);
}
