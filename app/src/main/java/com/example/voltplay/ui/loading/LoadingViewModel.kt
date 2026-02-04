package com.example.voltplay.ui.loading

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.voltplay.data.model.LiveChannel
import com.example.voltplay.data.repository.ChannelsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.voltplay.data.repository.ChannelsRepositorySingleton
import kotlinx.coroutines.delay

class LoadingViewModel(
    private val repository: ChannelsRepository
) : ViewModel() {

    private val _loadingState = MutableStateFlow("Cargando canales...")

    private val _fakeProgress = MutableStateFlow(0)
    val fakeProgress: StateFlow<Int> = _fakeProgress


    val loadingState: StateFlow<String> = _loadingState

    private val _loadingProgress = MutableStateFlow(0)
    val loadingProgress: StateFlow<Int> = _loadingProgress

    fun loadChannels(username: String, password: String) {
        viewModelScope.launch {

            _loadingState.value = "Iniciando..."
            startFakeProgress()

            try {
                _loadingState.value = "Conectando con el servidor..."
                _loadingProgress.value = 40

                val result = repository.loadChannels(username, password)

                result.onSuccess {

                    _loadingState.value = "Procesando canales..."
                    _loadingProgress.value = 70

                    ChannelsRepositorySingleton.setChannels(
                        repository.getCachedChannels()
                    )

                    _loadingState.value = "Finalizando..."
                    _loadingProgress.value = 90

                    kotlinx.coroutines.delay(400) // solo visual

                    _loadingState.value = "Completado"
                    _fakeProgress.value = 100
                    _loadingProgress.value = 100

                }.onFailure { e ->
                    throw e
                }

            } catch (e: Exception) {
                _loadingState.value = "Error: ${e.message}"
                _loadingProgress.value = -1 // ⚠️ señal de error
            }
        }
    }

    fun startFakeProgress() {
        viewModelScope.launch {
            while (_fakeProgress.value < 90) {
                delay(120)
                _fakeProgress.value += 1
                Log.d("LOADING_PROGRESS", "Fake progress: ${_fakeProgress.value}%")
            }
        }
    }





}
