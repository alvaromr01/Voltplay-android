package com.example.voltplay.data.repository

import com.example.voltplay.data.api.XtreamApi
import com.example.voltplay.data.model.LoginResponse
import retrofit2.Response


class LoginRepository(private val api: XtreamApi) {

    suspend fun login(username: String, password: String): Response<LoginResponse> {
        return api.login(username, password)
    }
}