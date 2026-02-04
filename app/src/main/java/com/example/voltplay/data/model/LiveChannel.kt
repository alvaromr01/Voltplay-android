package com.example.voltplay.data.model

import com.google.gson.annotations.SerializedName

data class LiveChannel(
    val stream_id: Int,
    val name: String,
    val stream_icon: String,
    @SerializedName("categoryId")
    val category_id: Int

)



