package com.example.voltplay.ui.live

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.voltplay.data.api.RetrofitClient
import com.example.voltplay.data.model.LiveChannel
import com.example.voltplay.data.preferences.SessionManager
import com.example.voltplay.data.repository.LiveTvRepository
import com.example.voltplay.databinding.ActivityLiveTvBinding
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.google.android.exoplayer2.util.MimeTypes
import com.example.voltplay.R
import android.view.View // NUEVO
import android.widget.ImageButton // NUEVO
import android.content.pm.ActivityInfo // NUEVO
import android.os.Handler
import android.os.Looper
import com.example.voltplay.data.preferences.FavoritesManager
import com.example.voltplay.data.repository.ChannelsRepositorySingleton
import android.view.WindowManager



class LiveTvActivity : AppCompatActivity() {

    // 1. VARIABLES PARA EL TEMPORIZADOR (La forma de antes)
    private val hideHandler = Handler(Looper.getMainLooper())
    private val hideRunnable = Runnable {
        binding.btnFavorite.visibility = View.GONE
        binding.btnFullscreen.visibility = View.GONE
    }
    private fun showControls() {
        binding.btnFavorite.visibility = View.VISIBLE
        binding.btnFullscreen.visibility = View.VISIBLE

        // Reiniciamos el contador de 3 segundos
        hideHandler.removeCallbacks(hideRunnable)
        hideHandler.postDelayed(hideRunnable, 3000)
    }


    // Cambiamos esta función para que use el binding directo
    private fun setupCustomFullscreenButton() {
        // ACCESO DIRECTO: ya no buscamos "dentro" del player
        binding.btnFullscreen.setOnClickListener {
            if (isFullscreen) {
                exitFullscreen()
            } else {
                enterFullscreen()
            }
            isFullscreen = !isFullscreen
        }
    }


    private lateinit var favoritesManager: FavoritesManager
    private var currentChannel: LiveChannel? = null
    private val favoriteChannels = mutableSetOf<Int>() // stream_id

    private lateinit var binding: ActivityLiveTvBinding
    private lateinit var session: SessionManager
    private lateinit var viewModel: LiveTvViewModel

    private var player: ExoPlayer? = null
    private var allChannels: List<LiveChannel> = emptyList()

    private var isFullscreen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLiveTvBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 2. CONFIGURACIÓN DEL CLICK EN LA PANTALLA
        binding.playerView.setOnClickListener {
            showControls()
        }
        // 3. BOTÓN FULLSCREEN
        binding.btnFullscreen.setOnClickListener {
            showControls() // Para que no se oculten mientras pulsas
            if (isFullscreen) exitFullscreen() else enterFullscreen()
            isFullscreen = !isFullscreen
        }










        session = SessionManager(this)

        val api = RetrofitClient.getClient(session.getUrl())
        val repository = LiveTvRepository(api)
        viewModel = LiveTvViewModel(repository)

        binding.rvChannels.layoutManager = LinearLayoutManager(this)

        // 🔹 Usar los canales cargados previamente
        allChannels = ChannelsRepositorySingleton.getChannels()

        binding.rvChannels.adapter = LiveTvAdapter(allChannels) { channel ->
            playChannel(channel)
        }

        if (allChannels.isNotEmpty()) {
            playChannel(allChannels[0])
        }


        // BUSCADOR
        binding.searchView.setOnQueryTextListener(object :
            androidx.appcompat.widget.SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?) = false

            override fun onQueryTextChange(text: String?): Boolean {
                val filtered = if (text.isNullOrEmpty()) {
                    allChannels
                } else {
                    allChannels.filter {
                        it.name.contains(text, true)
                    }
                }
                setAdapter(filtered)
                return true
            }
        })
    }

    private fun setAdapter(channels: List<LiveChannel>) {
        binding.rvChannels.adapter = LiveTvAdapter(channels) { channel ->
            playChannel(channel)
        }
    }

    private fun playChannel(channel: LiveChannel) {
        // Evitar que la pantalla se apague mientras se reproduce
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        currentChannel = channel

        if (favoriteChannels.contains(channel.stream_id)) {
            binding.btnFavorite.setImageResource(R.drawable.ic_favorito_relleno)
        } else {
            binding.btnFavorite.setImageResource(R.drawable.ic_favorito)
        }

        val url =
            "${session.getUrl()}/live/${session.getUsername()}/${session.getPassword()}/${channel.stream_id}.ts"

        Log.d("LIVE_URL", url)

        if (player == null) {
            player = ExoPlayer.Builder(this).build()
            binding.playerView.player = player

        } else {
            player?.stop()
            player?.clearMediaItems()
        }

        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)

        val mediaSource = ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(
                MediaItem.Builder()
                    .setUri(url)
                    .setMimeType(MimeTypes.VIDEO_MP2T)
                    .build()
            )

        player?.setMediaSource(mediaSource)
        player?.prepare()
        player?.playWhenReady = true
    }

    private fun enterFullscreen() {

        // 1. Ocultamos el panel de la lista (el izquierdo)
        binding.layoutList.visibility = View.GONE
        binding.btnFavorite.visibility = View.GONE // Oculta el corazón en pantalla completa

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }



    private fun exitFullscreen() {

        // 2. Volvemos a mostrar el panel de la lista
        binding.layoutList.visibility = View.VISIBLE
        binding.btnFavorite.visibility = View.VISIBLE // Muestra el corazón al volver

        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE

    }






    override fun onDestroy() {
        super.onDestroy()
        player?.release()

        // Permitir que la pantalla se apague otra vez
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}