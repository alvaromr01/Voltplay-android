package com.example.voltplay.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import com.example.voltplay.data.repository.LoginRepository
import kotlinx.coroutines.Dispatchers


class LoginViewModel(private val repository: LoginRepository) : ViewModel() {

    fun login(username: String, password: String) = liveData(Dispatchers.IO) {
        try {
            val response = repository.login(username, password)
            if (response.isSuccessful && response.body()?.user_info?.status == "Active") {
                emit(Result.success(response.body()))
            } else {
                emit(Result.failure(Exception("Usuario o contraseña incorrectos")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}