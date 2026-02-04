package com.example.voltplay.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.voltplay.data.api.RetrofitClient
import com.example.voltplay.data.repository.LoginRepository
import com.example.voltplay.databinding.ActivityLoginBinding
import com.example.voltplay.ui.main.MainActivity
import com.example.voltplay.data.preferences.SessionManager





class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {



        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)


        val sessionManager = SessionManager(this)

        if (sessionManager.isLogged()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }


        binding.btnLogin.setOnClickListener {
            val user = binding.etUser.text.toString()
            val pass = binding.etPassword.text.toString()
            val url = binding.etUrl.text.toString()
            val inputName = binding.nameEditText.text.toString() // 👈 nombre libre

            if (user.isEmpty() || pass.isEmpty() || url.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Creamos el ViewModel con el repositorio
            val api = RetrofitClient.getClient(url)
            val repository = LoginRepository(api)
            viewModel = LoginViewModel(repository)

            // Llamamos al login y observamos el resultado
            viewModel.login(user, pass).observe(this) { result ->
                result.onSuccess { data ->
                    if (data != null) {

                        val finalName =
                            if (inputName.isNotEmpty()) {
                                inputName
                            } else {
                                data.user_info.name ?: ""
                            }

                        sessionManager.saveSession(
                            username = user,
                            password = pass,
                            url = url,
                            name = finalName
                        )

                        Toast.makeText(
                            this,
                            "Login correcto: ${data.user_info.username}",
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        finish()

                    } else {
                        Toast.makeText(this, "Login fallido: respuesta vacía", Toast.LENGTH_SHORT).show()
                    }
                }
                result.onFailure { error ->
                    Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}