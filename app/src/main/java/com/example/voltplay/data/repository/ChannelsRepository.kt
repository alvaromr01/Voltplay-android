package com.example.voltplay.data.repository

import android.util.Log
import com.example.voltplay.data.api.XtreamApi
import com.example.voltplay.data.model.LiveChannel

class ChannelsRepository(
    private val api: XtreamApi
) {

    private var cachedChannels: List<LiveChannel> = emptyList()

    suspend fun loadChannels(username: String, password: String): Result<Unit> {
        return try {
            Log.d("CHANNELS", "Cargando canales desde API")

            val response = api.getLiveStreams(username, password)

            if (!response.isSuccessful) {
                throw Exception("Error HTTP ${response.code()}")
            }

            val channels = response.body() ?: emptyList()

            if (channels.isEmpty()) {
                throw Exception("No se encontraron canales")
            }

            cachedChannels = channels
            Log.d("CHANNELS", "Canales cargados: ${channels.size}")

            Result.success(Unit)

        } catch (e: Exception) {
            Log.e("CHANNELS", "Error cargando canales", e)
            Result.failure(e)
        }
    }

    fun getCachedChannels(): List<LiveChannel> = cachedChannels
}
