package com.example.voltplay.data.api

import com.example.voltplay.data.model.LoginResponse
import com.example.voltplay.data.model.LiveChannel
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface XtreamApi {

    // 🔐 LOGIN
    @GET("player_api.php")
    suspend fun login(
        @Query("username") username: String,
        @Query("password") password: String
    ): Response<LoginResponse>

    // 📺 LIVE TV
    @GET("player_api.php")
    suspend fun getLiveStreams(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("action") action: String = "get_live_streams"
    ): Response<List<LiveChannel>>
}
