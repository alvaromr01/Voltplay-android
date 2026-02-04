package com.example.voltplay.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    fun getClient(baseUrl: String): XtreamApi {

        val fixedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        val retrofit = Retrofit.Builder()
            .baseUrl(fixedUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(XtreamApi::class.java)
    }
}
