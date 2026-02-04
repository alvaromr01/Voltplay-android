package com.example.voltplay.data.preferences

import android.content.Context

class FavoritesManager(context: Context) {
    private val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun getFavorites(): Set<Int> =
        prefs.getStringSet("favorites", emptySet())?.map { it.toInt() }?.toSet() ?: emptySet()

    fun addFavorite(streamId: Int) {
        val favs = getFavorites().toMutableSet()
        favs.add(streamId)
        prefs.edit().putStringSet("favorites", favs.map { it.toString() }.toSet()).apply()
    }

    fun removeFavorite(streamId: Int) {
        val favs = getFavorites().toMutableSet()
        favs.remove(streamId)
        prefs.edit().putStringSet("favorites", favs.map { it.toString() }.toSet()).apply()
    }

    fun isFavorite(streamId: Int): Boolean = getFavorites().contains(streamId)
}
