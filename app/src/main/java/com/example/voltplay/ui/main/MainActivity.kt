package com.example.voltplay.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import com.example.voltplay.R
import com.example.voltplay.data.preferences.FavoritesManager
import com.example.voltplay.ui.live.LiveTvActivity
import com.example.voltplay.ui.login.LoginActivity
import  com.example.voltplay.data.preferences.SessionManager



class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)
        //favoritesManager = FavoritesManager(this)

        val sessionManager = SessionManager(this)
        val name = sessionManager.getName()

        val welcomeText = findViewById<TextView>(R.id.tvUsername)
        welcomeText.text = "¡Bienvenido, $name!"

        val btnTV = findViewById<Button>(R.id.btnTvEnVivo)
        val btnMovies = findViewById<Button>(R.id.btnSeries)
        val btnSeries = findViewById<Button>(R.id.btnPeliculas)
        val btnSettings = findViewById<Button>(R.id.btnAjustes)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        btnTV.setOnClickListener {
            Toast.makeText(this, "TV en vivo seleccionado", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LiveTvActivity::class.java))
        }

        btnMovies.setOnClickListener {
            Toast.makeText(this, "Películas seleccionado", Toast.LENGTH_SHORT).show()
        }

        btnSeries.setOnClickListener {
            Toast.makeText(this, "Series seleccionado", Toast.LENGTH_SHORT).show()
        }

        btnSettings.setOnClickListener {
            Toast.makeText(this, "Ajustes seleccionado", Toast.LENGTH_SHORT).show()
        }

        btnLogout.setOnClickListener {
            val sessionManager = SessionManager(this)
            sessionManager.clearSession()  // limpia la sesión

            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }




    }
}
