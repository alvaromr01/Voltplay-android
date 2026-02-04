package com.example.voltplay.data.repository

import android.util.Log
import com.example.voltplay.data.api.XtreamApi
import com.example.voltplay.data.model.LiveCategory
import com.example.voltplay.data.model.LiveChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LiveTvRepository(private val api: XtreamApi) {

    // Obtenemos categorías con sus canales
    suspend fun getLiveCategories(username: String, password: String): List<LiveCategory> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getLiveStreams(username, password)
                if (response.isSuccessful) {
                    val channels = response.body() ?: emptyList<LiveChannel>()
                    Log.d("XTREAM_JSON", channels.toString())

                    // Agrupamos por category_id
                    val grouped = channels.groupBy { it.category_id }

                    // Creamos LiveCategory usando el nombre real de la categoría que viene en cada canal
                    val categories = grouped.map { (categoryId, channelsInCategory) ->
                        LiveCategory(
                            category_id = categoryId,
                            name = if (categoryId == 1) "España" else "Sin nombre",
                            channels = channelsInCategory
                        )
                    }

                    categories
                } else {
                    Log.e("XTREAM_JSON", "Error API: ${response.code()}")
                    emptyList()
                }
            } catch (e: Exception) {
                Log.e("XTREAM_JSON", "Excepción: ${e.message}")
                emptyList()
            }
        }
}
