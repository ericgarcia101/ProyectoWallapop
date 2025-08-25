package com.example.simarropop.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.simarropop.api.RetrofitClient
import com.example.simarropop.api.User
import com.example.simarropop.databinding.FragmentActualizarDatosBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FragmentActualizarDatos : Fragment() {
    private lateinit var binding: FragmentActualizarDatosBinding
    private var user: User? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentActualizarDatosBinding.inflate(inflater, container, false)

        // Cargar datos del usuario en los hints
        user?.let { cargarDatosUsuario(it) }

        // Acción al presionar "Actualizar"
        binding.btnActualizar.setOnClickListener {
            actualizarUsuario()
        }

        // Acción al presionar "Cancelar"
        binding.btnCancelar.setOnClickListener {
            requireActivity().onBackPressed() // Volver atrás
        }

        return binding.root
    }


    private fun cargarDatosUsuario(usuario: User) {
        binding.etNombre.hint = usuario.nombre
        binding.etApellidos.hint = usuario.apellidos
        binding.etCorreo.setText(usuario.correo) // No se cambia, solo se muestra
        binding.etContrasenya.hint = "••••••••" // Para privacidad, se oculta la contraseña
        binding.etFechaNacimiento.hint = usuario.fechaNacimiento
        binding.etLocalidad.hint = usuario.localidad
    }


    private fun actualizarUsuario() {
        user?.let { usuario ->

            // Si el usuario no escribe nada, se mantiene el valor anterior
            val nombreNuevo = binding.etNombre.text.toString().ifBlank { usuario.nombre }
            val apellidosNuevo = binding.etApellidos.text.toString().ifBlank { usuario.apellidos }
            val contrasenyaNueva = binding.etContrasenya.text.toString().ifBlank { usuario.contrasenya }
            val fechaNacimientoNueva = binding.etFechaNacimiento.text.toString().ifBlank { usuario.fechaNacimiento }
            val localidadNueva = binding.etLocalidad.text.toString().ifBlank { usuario.localidad }

            // Asignar los valores actualizados al usuario
            usuario.nombre = nombreNuevo
            usuario.apellidos = apellidosNuevo
            usuario.contrasenya = contrasenyaNueva
            usuario.fechaNacimiento = fechaNacimientoNueva
            usuario.localidad = localidadNueva

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = RetrofitClient.api.updateUser(usuario)
                    withContext(Dispatchers.Main) {
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show()
                            requireActivity().onBackPressed() // Volver atrás después de actualizar
                        } else {
                            Toast.makeText(requireContext(), "Error al actualizar perfil: ${response.message()}", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } ?: run {
            Toast.makeText(requireContext(), "Error: No se ha encontrado el usuario", Toast.LENGTH_SHORT).show()
        }
    }


    fun setUser(user: User) {
        this.user = user
    }
}
