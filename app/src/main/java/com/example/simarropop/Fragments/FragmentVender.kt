package com.example.simarropop.Fragments

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.simarropop.R
import com.example.simarropop.api.ArticuloRequestDto
import com.example.simarropop.api.RetrofitArticulo
import com.example.simarropop.api.RetrofitClient
import com.example.simarropop.api.User
import com.example.simarropop.api.UsuarioResponseDto
import com.example.simarropop.databinding.FragmentVenderBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FragmentVender : Fragment() {
    private var user: User? = null
    private var usuRes: UsuarioResponseDto? = null
    private var categoriaSeleccionada: Int = 1
    private var imageUri: Uri? = null

    private var _binding: FragmentVenderBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVenderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpinner()
        binding.btnPublicar.setOnClickListener { verificarUsuarioYRegistrar() }
        binding.btnCancelar.setOnClickListener { limpiarCampos() }

        binding.ivProducto.apply {
            isClickable = true
            setOnClickListener { abrirGestorArchivos() }
        }
    }

    private val seleccionarArchivoLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            imageUri = data?.data
            imageUri?.let {
                Glide.with(this).load(it).into(binding.ivProducto)
            }
        }
    }

    private fun abrirGestorArchivos() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
        }
        seleccionarArchivoLauncher.launch(Intent.createChooser(intent, "Selecciona una imagen"))
    }

    private fun setupSpinner() {
        binding.spinnerEstado.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                categoriaSeleccionada = when (position) {
                    0 -> 1
                    1 -> 2
                    else -> 1
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun verificarUsuarioYRegistrar() {
        if (user?.correo.isNullOrEmpty() || user?.contrasenya.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Faltan datos del usuario", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.login(user!!.correo, user!!.contrasenya)
                val response2 = RetrofitClient.api.login2(user!!.correo, user!!.contrasenya)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        usuRes = response2.body()
                        user = response.body()
                        registrarArticulo()
                    } else {
                        Toast.makeText(requireContext(), "Error al obtener usuario", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun registrarArticulo() {
        val nombre = binding.etNombre.text.toString().trim()
        val descripcion = binding.etDescripcion.text.toString().trim()
        val precio = binding.etPrecio.text.toString().toIntOrNull() ?: 0
        val etiquetas = binding.etEtiquetas.text.toString().trim()
        val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val ubicacionUsuario = user?.localidad ?: "Ubicación desconocida"

        if (nombre.isEmpty() || descripcion.isEmpty() || precio == 0) {
            Toast.makeText(requireContext(), "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        // ✅ Asignar imagen por defecto si el usuario no seleccionó una



        val idUsuario = usuRes?.id ?: run {
            Toast.makeText(requireContext(), "No se puede obtener el ID del usuario", Toast.LENGTH_SHORT).show()
            return
        }

        val imagePath = imageUri?.let { guardarImagenEnInterno(it) }
        val articulo = ArticuloRequestDto(
            nombre = nombre,
            descripcion = descripcion,
            ubicacion = ubicacionUsuario,
            etiquetas = etiquetas,
            image = imagePath ?: "", // Guardamos la ruta absoluta
            precio = precio,
            antiguetatProducto = fechaActual,
            idCategoria = categoriaSeleccionada,
            idUsuario = idUsuario
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitArticulo.api.registrarArticulo(articulo)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Artículo publicado con éxito", Toast.LENGTH_SHORT).show()
                        val fragmentInicio = FragmentInicio()
                        user?.let { fragmentInicio.setUser(it) }
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragmentPrincipal, fragmentInicio)
                            .addToBackStack(null)
                            .commit()
                    } else {
                        println("❌ Error al registrar artículo: ${response.errorBody()?.string()}")
                        Toast.makeText(requireContext(), "Error al registrar artículo: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    private fun guardarImagenEnInterno(uri: Uri): String? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val nombreArchivo = "${System.currentTimeMillis()}.jpg"
            val file = File(requireContext().filesDir, nombreArchivo)
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun limpiarCampos() {
        binding.etNombre.text.clear()
        binding.etDescripcion.text.clear()
        binding.etPrecio.text.clear()
        binding.etEtiquetas.text.clear()
        binding.spinnerEstado.setSelection(0)
        binding.ivProducto.setImageResource(R.drawable.main_icon)
        imageUri = null
    }

    fun setUser(user: User) {
        this.user = user
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}