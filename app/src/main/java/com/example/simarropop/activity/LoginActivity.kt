package com.example.simarropop.activity

import android.content.Intent
import android.net.http.HttpException
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresExtension
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.simarropop.R
import com.example.simarropop.api.RetrofitClient
import com.example.simarropop.databinding.ActivityLoginBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnEntrar.setOnClickListener{
            var correo = binding.etCorreo.text.toString().trim()
            var pass = binding.etPassword.text.toString().trim()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val apiService = RetrofitClient.api
                    val response = apiService.login(correo, pass)
                    Log.d("API", "Respuesta: ${response.toString()}")

                    val usuario = response.body()
                    withContext(Dispatchers.Main) {
                        Log.d("API", "Respuesta: ${usuario?.correo}")
                        Toast.makeText(this@LoginActivity, "Bienvenido ${usuario?.correo}", Toast.LENGTH_LONG).show()
                        val intent = Intent(this@LoginActivity, ProductActivity::class.java)
                        if (usuario != null) {
                            intent.putExtra("usuario", usuario)
                        }  // Ejemplo de cómo pasar datos a la siguiente actividad
                        startActivity(intent)
                    }
                } catch (e: HttpException) {
                    Log.e("API", "Error: ${e.message}")
                } catch (e: Exception) {
                    Log.e("API", "Error: ${e.message}")
                }
            }
        }

    }
}