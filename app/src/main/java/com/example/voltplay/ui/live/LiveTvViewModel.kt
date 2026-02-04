package com.example.voltplay.ui.live

import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import com.example.voltplay.data.model.LiveCategory
import com.example.voltplay.data.repository.LiveTvRepository

class LiveTvViewModel(private val repository: LiveTvRepository) : ViewModel() {

    // Devuelve LiveData de categorías
    fun loadCategories(username: String, password: String) = liveData<List<LiveCategory>> {
        val categories = repository.getLiveCategories(username, password)
        emit(categories)
    }
}
