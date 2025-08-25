package com.example.simarropop.Fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.GridLayoutManager
import com.example.simarropop.activity.ProductActivity
import com.example.simarropop.adapters.AdapterProductoFavorito
import com.example.simarropop.api.Articulo
import com.example.simarropop.databinding.FragmentFavoritoBinding
import com.example.simarropop.listeners.ProductoFavoritoListener
import com.example.simarropop.room.ArticuloEntity
import com.example.simarropop.room.ArticuloDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FragmentFavorito : Fragment(), ProductoFavoritoListener {

    private lateinit var adapterProductoFavorito: AdapterProductoFavorito
    private lateinit var gridLayoutManager: GridLayoutManager
    private lateinit var itemDecoration: DividerItemDecoration
    private lateinit var binding: FragmentFavoritoBinding

    private var listaArticulos: MutableList<ArticuloEntity> = mutableListOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFavoritoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapterProductoFavorito = AdapterProductoFavorito(mutableListOf(), this)
        gridLayoutManager = GridLayoutManager(context, 2)
        itemDecoration = DividerItemDecoration(context, DividerItemDecoration.VERTICAL)

        binding.recyclerProductorFav.apply {
            layoutManager = gridLayoutManager
            adapter = adapterProductoFavorito
            addItemDecoration(itemDecoration)
            setHasFixedSize(true)
        }

        cargarArticulosFavoritos()
    }

    private fun cargarArticulosFavoritos() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val articuloDao = ArticuloDatabase.getInstance(requireContext()).articuloDao()
                listaArticulos = articuloDao.getAllArticulos()

                withContext(Dispatchers.Main) {
                    adapterProductoFavorito.updateData(listaArticulos)
                }
            } catch (e: Exception) {
                Log.e("FragmentFavorito", "Error al cargar artículos favoritos: ${e.message}")
            }
        }
    }

    override fun onClick(art: ArticuloEntity) {
        // Casting de ArticuloEntity a Articulo para reutilizar FragmentProductoDetail
        val articuloConvertido = Articulo(
            nombre = art.nombre,
            descricion = art.descripcion,
            ubicacion = art.ubicacion,
            etiquetas = art.etiquetas,
            image = art.imagen,
            precio = art.precio,
            antiguetatProducto = art.antiguedadProducto,
            idCategoria = art.idCategoria,
            idUsuario = art.idUsuario
        )

        val fragmentDetalle = FragmentProductoDetail()
        fragmentDetalle.setArticulo(articuloConvertido)
        (requireActivity() as ProductActivity).loadFragmentDetalle(fragmentDetalle, articuloConvertido)
    }

    companion object {
        @JvmStatic
        fun newInstance() = FragmentFavorito()
    }
}