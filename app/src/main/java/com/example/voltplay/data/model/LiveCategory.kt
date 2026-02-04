package com.example.voltplay.data.model

data class LiveCategory(
    val category_id: Int,
    val name: String,
    val channels: List<LiveChannel>
)