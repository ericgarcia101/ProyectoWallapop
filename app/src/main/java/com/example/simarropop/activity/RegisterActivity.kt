package com.example.simarropop.activity

import android.app.DatePickerDialog
import android.content.Intent
import android.net.http.HttpException
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresExtension
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.simarropop.R
import com.example.simarropop.activity.LoginActivity
import com.example.simarropop.api.RetrofitClient
import com.example.simarropop.api.User
import com.example.simarropop.databinding.ActivityLoginBinding
import com.example.simarropop.databinding.ActivityRegisterBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.etFecha.setOnClickListener {
            showDatePickerDialog()
        }

        binding.btnEntrar.setOnClickListener{
            val usuarioRequest = User(
                nombre = binding.etNombre.text.toString().trim(),
                apellidos = binding.etApellidos.text.toString().trim(),
                localidad = binding.etUbicacion.text.toString().trim(),
                correo = binding.etCorreo.text.toString().trim(),
                contrasenya = binding.etPassword.text.toString().trim(),
                fechaNacimiento = binding.etFecha.text.toString().trim()
            )

            CoroutineScope(Dispatchers.IO).launch{
                try {
                    val apiService = RetrofitClient.api
                    val response = apiService.register(usuarioRequest)

                    if (response.isSuccessful) {
                        // Maneja la respuesta exitosa
                        val usuario = response.body()
                        Log.d("API", "Usuario registrado: ${usuario?.correo}")
                        withContext(Dispatchers.Main) { // Cambiar al hilo principal
                            Toast.makeText(baseContext, "Registrado correctamente", Toast.LENGTH_SHORT).show()
                            val intent= Intent(baseContext, LoginActivity::class.java).apply{}
                            startActivity(intent);
                        }
                    } else {
                        // Maneja el error en la respuesta
                        Log.e("API", "Error al registrar usuario: ${response.code()}}")
                    }
                } catch (e: HttpException) {
                    Log.e("API", "Error en la llamada: ${e.message}")
                } catch (e: Exception) {
                    Log.e("API", "Error desconocido: ${e.message}")
                }
            }
        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                // Formatear la fecha seleccionada en formato "dd/MM/yyyy"
                val selectedDate = formatDate(selectedDay, selectedMonth + 1, selectedYear)
                binding.etFecha.setText(selectedDate)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    private fun formatDate(day: Int, month: Int, year: Int): String {
        // Usamos SimpleDateFormat para formatear la fecha en "dd/MM/yyyy"
        val calendar = Calendar.getInstance()
        calendar.set(year, month - 1, day)  // Month is 0-based in Calendar, so we subtract 1

        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }
}