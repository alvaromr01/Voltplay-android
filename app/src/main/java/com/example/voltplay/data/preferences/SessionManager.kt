package com.example.voltplay.data.preferences

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("voltplay_session", Context.MODE_PRIVATE)

    fun saveSession(
        username: String,
        password: String,
        url: String,
        name: String
    ) {
        prefs.edit()
            .putBoolean("logged", true)
            .putString("username", username)
            .putString("password", password)
            .putString("url", url)
            .putString("name", name)
            .apply()
    }

    fun isLogged(): Boolean =
        prefs.getBoolean("logged", false)

    fun getName(): String =
        prefs.getString("name", "") ?: ""

    fun getUsername(): String =
        prefs.getString("username", "") ?: ""

    fun getPassword(): String =
        prefs.getString("password", "") ?: ""

    fun getUrl(): String =
        prefs.getString("url", "") ?: ""

    // 🔹 Nuevo método para cerrar sesión
    fun clearSession() {
        prefs.edit()
            .clear()  // borra todos los datos
            .putBoolean("logged", false)  // asegurar que logged = false
            .commit()  // commit para escribir al instante
    }
}
