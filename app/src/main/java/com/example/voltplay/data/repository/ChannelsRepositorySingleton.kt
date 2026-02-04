package com.example.voltplay.data.repository

import com.example.voltplay.data.api.XtreamApi
import com.example.voltplay.data.model.LiveChannel

/**
 * Singleton para mantener los canales en memoria y evitar
 * recargas innecesarias desde el servidor.
 */
object ChannelsRepositorySingleton {

    private var api: XtreamApi? = null
    private var channels: List<LiveChannel> = emptyList()
    private var lastFetch: Long = 0

    // Inicializar con la API (hazlo en tu LoadingActivity o Login)
    fun init(apiClient: XtreamApi) {
        this.api = apiClient
    }

    // Guarda los canales y marca el tiempo actual
    fun setChannels(list: List<LiveChannel>) {
        this.channels = list
        this.lastFetch = System.currentTimeMillis()
    }

    // Obtener los canales guardados
    fun getChannels(): List<LiveChannel> = channels

    // Verifica si han pasado menos de 10 minutos desde la última carga
    fun isCacheValid(): Boolean {
        if (channels.isEmpty()) return false
        val tenMinutesInMillis = 10 * 60 * 1000
        return System.currentTimeMillis() - lastFetch < tenMinutesInMillis
    }

    // Acceso a la API para realizar peticiones
    fun getApi(): XtreamApi {
        return api ?: throw IllegalStateException("ChannelsRepositorySingleton no ha sido inicializado con la API")
    }

    // Función opcional para limpiar la caché (útil para un botón de 'Refrescar')
    fun clearCache() {
        channels = emptyList()
        lastFetch = 0
    }
}