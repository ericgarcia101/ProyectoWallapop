package com.example.simarropop.Fragments

import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.simarropop.R
import com.example.simarropop.activity.ProductActivity
import com.example.simarropop.api.Articulo
import com.example.simarropop.api.RetrofitArticulo
import com.example.simarropop.api.RetrofitClient
import com.example.simarropop.api.User
import com.example.simarropop.databinding.FragmentProductoDetailBinding
import com.example.simarropop.room.ArticuloDatabase
import com.example.simarropop.room.ArticuloEntity
import com.squareup.picasso.Picasso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import java.util.Locale

class FragmentProductoDetail : Fragment() {
    private var articulo: Articulo? = null
    private var user: User? = null

    private var esFavorito: Boolean = false
    private lateinit var binding: FragmentProductoDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentProductoDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        comprobarSiEsFavorito()
        cargarDetallesArticulo()

        binding.ivFavoritos.setOnClickListener {
            esFavorito = !esFavorito
            if (esFavorito) {
                binding.ivFavoritos.setImageResource(R.drawable.ic_favorite)
                anadirAFavoritos()
            } else {
                binding.ivFavoritos.setImageResource(R.drawable.ic_favorite_empty)
                eliminarDeFavoritos()
            }
        }

        binding.lyVendedor.setOnClickListener {
            val fragmentPerfil = FragmentPerfil()
            (requireActivity() as ProductActivity).loadFragmentPerfil(fragmentPerfil, user)
        }
        binding.Btncomprar.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                verificarYEliminarFavorito(articulo?.nombre ?: "")
                eliminarArticuloPorNombre(articulo?.nombre ?: "")
            }
            val fragmentReview = FragmentReview()
            (requireActivity() as ProductActivity).loadFragmentReview(fragmentReview, articulo)
        }
    }
    private suspend fun verificarYEliminarFavorito(nombreArticulo: String) {
        withContext(Dispatchers.IO) {
            try {
                val articuloDao = ArticuloDatabase.getInstance(requireContext()).articuloDao()
                val favorito = articuloDao.getArticuloPorNombre(nombreArticulo)
                if (favorito != null) {
                    articuloDao.deleteArticuloPorNombre(nombreArticulo);
                }else{

                }
            } catch (e: Exception) {
                Log.e("FragmentProductoDetail", "Error al eliminar de favoritos: ${e.message}")
            }
        }
    }

    private suspend fun eliminarArticuloPorNombre(nombreArticulo: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitArticulo.api.elimarArticulo(
                    "http://98.66.180.204:8080/ProyectoABP/articulos/eliminarArticuloPorNombre/$nombreArticulo"
                )

                withContext(Dispatchers.Main) {
                    if (isAdded && response.isSuccessful) {
                        Toast.makeText(requireContext(), "Artículo eliminado correctamente", Toast.LENGTH_SHORT).show()
                        val fragmentReview = FragmentReview()
                        (requireActivity() as ProductActivity).loadFragmentReview(fragmentReview, articulo)
                    }
                    Toast.makeText(requireContext(), "Artículo comprado correctamente", Toast.LENGTH_SHORT).show()

                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("FragmentProductoDetail", " eliminar artículo: ${e.message}")
                }
            }
        }
    }

    private fun comprobarSiEsFavorito() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val articuloDao = ArticuloDatabase.getInstance(requireContext()).articuloDao()
                val favorito = articuloDao.getArticuloPorNombre(articulo?.nombre ?: "")
                withContext(Dispatchers.Main) {
                    esFavorito = favorito != null
                    if (esFavorito) {
                        binding.ivFavoritos.setImageResource(R.drawable.ic_favorite)
                    } else {
                        binding.ivFavoritos.setImageResource(R.drawable.ic_favorite_empty)
                    }
                }
            } catch (e: Exception) {
                Log.e("FragmentProductoDetail", "Error al comprobar favorito: ${e.message}")
            }
        }
    }

    private fun cargarDetallesArticulo() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val us = RetrofitClient.api.listarUsuarioID("http://98.66.180.204:8080/ProyectoABP/usuarios/listarUsuarioPorId/${articulo?.idUsuario}")
                withContext(Dispatchers.Main) {
                    if (isAdded && us.isSuccessful) {
                        user = us.body()
                        binding.tvNombreProducto.text = "Nombre :" + articulo?.nombre
                        binding.tvPrecioProducto.text = "Precio :" + articulo?.precio.toString() + " €"
                        binding.tvVendedor.text = user?.nombre
                        binding.tvApellidos.text = user?.apellidos
                        binding.tvFechaSubida.text = "Subido el :${articulo?.antiguetatProducto}"
                        Picasso.get().load(articulo?.image).into(binding.ivProducto)
                        Configuration.getInstance().load(requireContext(), requireContext().getSharedPreferences("osmdroid", 0))
                        binding.mapPequeno.setMultiTouchControls(true)
                        binding.mapPequeno.controller.setZoom(15.0)
                        user?.localidad?.let { buscarYMostrarLocalidad(it) }
                    }
                }
            } catch (e: Exception) {
                Log.e("FragmentProductoDetail", "Error al cargar artículo: ${e.message}")
            }
        }
    }

    private fun anadirAFavoritos() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val articuloEntity = articulo?.let {
                    ArticuloEntity(
                        nombre = it.nombre,
                        descripcion = it.descricion,
                        ubicacion = it.ubicacion,
                        etiquetas = it.etiquetas,
                        imagen = it.image,
                        precio = it.precio,
                        antiguedadProducto = it.antiguetatProducto,
                        idCategoria = it.idCategoria,
                        idUsuario = it.idUsuario
                    )
                }
                articuloEntity?.let {
                    ArticuloDatabase.getInstance(requireContext()).articuloDao().addArticulo(it)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(requireContext(), "Añadido a favoritos", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("FragmentProductoDetail", "Error al añadir a favoritos: ${e.message}")
            }
        }
    }

    private fun eliminarDeFavoritos() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                articulo?.nombre?.let { nombreArticulo ->
                    ArticuloDatabase.getInstance(requireContext()).articuloDao().deleteArticuloPorNombre(nombreArticulo)
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Eliminado de favoritos", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("FragmentProductoDetail", "Error al eliminar de favoritos: ${e.message}")
            }
        }
    }


    private fun buscarYMostrarLocalidad(localidad: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val geocoder = Geocoder(requireContext(), Locale.getDefault())
            try {
                val addresses = geocoder.getFromLocationName(localidad, 1)
                if (!addresses.isNullOrEmpty()) {
                    val address = addresses.first()
                    val geoPoint = GeoPoint(address.latitude, address.longitude)
                    withContext(Dispatchers.Main) {
                        binding.mapPequeno.controller.setCenter(geoPoint)
                        agregarMarcador(geoPoint, "Ubicación del vendedor: $localidad")
                    }
                }
            } catch (e: Exception) {
                Log.e("FragmentProductoDetail", "Error al buscar la ubicación: ${e.message}")
            }
        }
    }

    private fun agregarMarcador(geoPoint: GeoPoint, titulo: String) {
        val marcador = Marker(binding.mapPequeno)
        marcador.position = geoPoint
        marcador.title = titulo
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        binding.mapPequeno.overlays.add(marcador)
        marcador.showInfoWindow()
    }

    override fun onResume() {
        super.onResume()
        binding.mapPequeno.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapPequeno.onPause()
    }

    fun setArticulo(articulo: Articulo) {
        this.articulo = articulo
    }
}