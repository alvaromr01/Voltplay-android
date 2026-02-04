package com.example.voltplay.data.model

data class LoginResponse(
    val user_info: UserInfo,
    val server_info: ServerInfo
)

data class UserInfo(
    val name: String? = null,
    val username: String,
    val status: String,
    val exp_date: String
)

data class ServerInfo(
    val url: String
)