package com.example.papeleriacloud.network

import com.example.papeleriacloud.models.ApiPost
import retrofit2.Call
import retrofit2.http.GET

interface ApiService { @GET("posts") fun getPosts(): Call<List<ApiPost>> }
