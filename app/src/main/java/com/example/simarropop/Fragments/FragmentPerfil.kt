package com.example.simarropop.Fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.GridLayoutManager
import com.example.simarropop.activity.ProductActivity
import com.example.simarropop.adapters.AdapterProducto
import com.example.simarropop.api.Articulo
import com.example.simarropop.api.RetrofitArticulo
import com.example.simarropop.api.User
import com.example.simarropop.databinding.FragmentPerfilBinding
import com.example.simarropop.listeners.ProductoListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FragmentPerfil : Fragment(), ProductoListener {
    private var user: User? = null

    private lateinit var adapterProducto: AdapterProducto
    private lateinit var gridLayoutManager: GridLayoutManager
    private lateinit var itemDecoration: DividerItemDecoration

    private lateinit var binding: FragmentPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Cargar los datos del usuario en los TextView
        user?.let {
            binding.tvNombreUsuario.text = it.nombre
            binding.tvVentas.text = "Fecha de nacimiento: ${it.fechaNacimiento}"
            binding.tvDireccion.text = "Dirección: ${it.localidad}"
        } ?: Log.e("FragmentPerfil", "Error: No se encontró el usuario.")

        val articulos: ArrayList<Articulo> = ArrayList()
        articulos.clear()

        adapterProducto = AdapterProducto(arrayListOf(), this)
        gridLayoutManager = GridLayoutManager(context, 2)
        itemDecoration = DividerItemDecoration(context, DividerItemDecoration.VERTICAL)

        binding.rvProductos.apply {
            layoutManager = gridLayoutManager
            adapter = adapterProducto
            addItemDecoration(itemDecoration)
        }


    }

    override fun onResume() {
        super.onResume()
        cargarArticulosUsuario() // 🔄 Se ejecuta automáticamente al entrar al perfil
    }

    /**
     * Cargar los artículos del usuario desde la API
     */
    private fun cargarArticulosUsuario() {
        if (user?.correo.isNullOrEmpty()) {
            Log.e("FragmentPerfil", "Error: Usuario sin correo válido.")
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitArticulo.api.listarArticulosUsuario(
                    "http://98.66.180.204:8080/ProyectoABP/articulos/listarArticuloPorCorreo/${user?.correo}"
                )

                withContext(Dispatchers.Main) {
                    if (isAdded && response.isSuccessful) {
                        val articulos = response.body()
                        if (!articulos.isNullOrEmpty()) {
                            adapterProducto.updateData(articulos.map {
                                it.toArticulo().copy(image = it.image ?: "https://static.vecteezy.com/system/resources/previews/004/141/669/non_2x/no-photo-or-blank-image-icon-loading-images-or-missing-image-mark-image-not-available-or-image-coming-soon-sign-simple-nature-silhouette-in-frame-isolated-illustration-vector.jpg")
                            } as ArrayList<Articulo>)
                            binding.rvProductos.visibility = View.VISIBLE
                        } else {
                            binding.rvProductos.visibility = View.GONE

                            Log.e("FragmentPerfil", "No hay artículos disponibles.")
                        }
                    } else {
                        Log.e("FragmentPerfil", "Error en la respuesta: ${response.code()}")
                    }
                }
            } catch (e: Exception) {
                Log.e("FragmentPerfil", "Error al cargar artículos: ${e.message}")
            }
        }
    }

    override fun onClick(art: Articulo) {
        val fragmentDetalle = FragmentProductoDetail()
        fragmentDetalle.setArticulo(art)
        (requireActivity() as ProductActivity).loadFragmentDetalle(fragmentDetalle, art)
    }

    fun setUser(user: User) {
        this.user = user
    }

}
