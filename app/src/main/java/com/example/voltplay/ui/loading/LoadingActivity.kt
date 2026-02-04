package com.example.voltplay.ui.loading

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.voltplay.data.api.RetrofitClient
import com.example.voltplay.data.api.XtreamApi
import com.example.voltplay.data.preferences.SessionManager
import com.example.voltplay.data.repository.ChannelsRepository
import com.example.voltplay.data.repository.ChannelsRepositorySingleton
import com.example.voltplay.databinding.ActivityLoadingBinding
import com.example.voltplay.ui.login.LoginActivity
import com.example.voltplay.ui.main.MainActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class LoadingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoadingBinding
    private lateinit var session: SessionManager
    private val viewModel: LoadingViewModel by viewModels {
        // Proveedor de VM con repositorio
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val api: XtreamApi = RetrofitClient.getClient(session.getUrl())

                val repository = ChannelsRepository(api)
                return LoadingViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoadingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        // 🔁 BOTÓN REINTENTAR ← AQUÍ VA
        binding.btnRetry.setOnClickListener {
            binding.btnRetry.visibility = View.GONE
            binding.btnChangeUser.visibility = View.GONE

            // Reiniciamos UI
            binding.progressBar.progress = 0
            binding.tvLoading.text = "Reintentando..."

            // Volvemos a cargar
            loadChannels()
        }

        // 🔹 BOTÓN CAMBIAR USUARIO
        binding.btnChangeUser.setOnClickListener {
            session.clearSession()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // ⚠️ Lógica mejorada con Caché
        if (session.isLogged()) {

            // 1. Inicializamos el repositorio
            ChannelsRepositorySingleton.init(
                RetrofitClient.getClient(session.getUrl())
            )

            // 2. ¿La caché sigue siendo válida?
            if (ChannelsRepositorySingleton.isCacheValid()) {
                // SI → directo al Main
                irAlMain()
            } else {
                // NO → cargar canales
                loadChannels()
            }

        } else {
            // No está logeado → Login
            startActivity(
                Intent(this, LoginActivity::class.java)
            )
            finish()
        }

        observeState()
    }

    // Función auxiliar para no repetir código
    private fun irAlMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun loadChannels() {
        val username = session.getUsername()
        val password = session.getPassword()
        viewModel.loadChannels(username, password)
    }

    private fun observeState() {
        // 1️⃣ Barra fake
        lifecycleScope.launch {
            viewModel.fakeProgress.collectLatest { progress ->
                binding.progressBar.progress = progress

                binding.tvLoading.text = when {
                    progress < 30 -> "Conectando al servidor..."
                    progress < 70 -> "Descargando canales..."
                    progress < 90 -> "Procesando información..."
                    progress < 100 -> "Finalizando..."
                    else -> "Listo"
                }
            }
        }

        // 2️⃣ Carga real
        lifecycleScope.launch {
            viewModel.loadingProgress.collectLatest { progress ->
                if (progress == 100) {
                    // La carga real terminó → barra completa
                    binding.progressBar.progress = 100
                    binding.tvLoading.text = "Listo"
                    irAlMain()
                }
            }
        }

        // 3️⃣ Estado de mensajes / errores
        lifecycleScope.launch {
            viewModel.loadingState.collectLatest { state ->
                if (state.startsWith("Error")) {
                    binding.btnRetry.visibility = View.VISIBLE
                    binding.btnChangeUser.visibility = View.VISIBLE
                    binding.tvLoading.text = state
                }
            }
        }
    }

}


