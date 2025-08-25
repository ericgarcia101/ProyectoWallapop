package com.example.simarropop.Fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.GridLayoutManager
import com.example.simarropop.activity.ProductActivity
import com.example.simarropop.adapters.AdapterProducto
import com.example.simarropop.api.Articulo
import com.example.simarropop.api.RetrofitArticulo
import com.example.simarropop.api.User
import com.example.simarropop.databinding.FragmentInicioBinding
import com.example.simarropop.listeners.ProductoListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FragmentInicio : Fragment(), ProductoListener {
    private var user: User? = null
    private lateinit var adapterProducto: AdapterProducto
    private lateinit var gridLayoutManager: GridLayoutManager
    private lateinit var itemDecoration: DividerItemDecoration
    private lateinit var binding: FragmentInicioBinding

    private var listaArticulos: ArrayList<Articulo> = arrayListOf() // Lista original de productos
    private var listaOriginal: ArrayList<Articulo> = arrayListOf()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentInicioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapterProducto = AdapterProducto(arrayListOf(), this)
        gridLayoutManager = GridLayoutManager(context, 2)
        itemDecoration = DividerItemDecoration(context, DividerItemDecoration.VERTICAL)



        binding.recyclerProductor.apply {
            layoutManager = gridLayoutManager
            adapter = adapterProducto
            addItemDecoration(itemDecoration)
            setHasFixedSize(true)
        }

        // Configurar la barra de búsqueda
        setupSearchView()

        // Configurar el Spinner de ordenar
        setupOrdenarSpinner()
        setupCategoriaSpinner()

        // Cargar los productos desde la API
        cargarProductos()
    }
    private fun setupOrdenarSpinner() {
        binding.spinnerOrdenar.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> restaurarRelevancia()  // "Relevancia"
                    1 -> ordenarProductos(precioMenorAMayor = true)  // "Precio: Menor a Mayor"
                    2 -> ordenarProductos(precioMenorAMayor = false) // "Precio: Mayor a Menor"
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
    private fun restaurarRelevancia() {
        adapterProducto.updateData(ArrayList(listaOriginal)) // Restaurar la lista original
    }


    private fun ordenarProductos(precioMenorAMayor: Boolean) {
        val listaOrdenada = if (precioMenorAMayor) {
            listaArticulos.sortedBy { it.precio }  // Orden ascendente
        } else {
            listaArticulos.sortedByDescending { it.precio }  // Orden descendente
        }

        adapterProducto.updateData(ArrayList(listaOrdenada))
    }
    private fun setupCategoriaSpinner() {
        binding.spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                when (position) {
                    0 -> filtrarPorCategoria(null) // "Todos" (mostrar todos los productos)
                    1 -> filtrarPorCategoria(1)    // "Ropa" (ID = 1)
                    2 -> filtrarPorCategoria(2)    // "Entretenimiento" (ID = 2)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
    private fun filtrarPorCategoria(categoriaId: Int?) {
        val productosFiltrados = if (categoriaId == null) {
            listaArticulos // Si selecciona "Todos", mostrar todos los productos
        } else {
            listaArticulos.filter { it.idCategoria == categoriaId }
        }

        adapterProducto.updateData(ArrayList(productosFiltrados))
    }





    private fun cargarProductos() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitArticulo.api.listarArticulos()
                withContext(Dispatchers.Main) {
                    if (isAdded && response.isSuccessful) {
                        listaArticulos = response.body()?.map {
                            it.copy(image = it.image ?: "https://static.vecteezy.com/system/resources/previews/004/141/669/non_2x/no-photo-or-blank-image-icon-loading-images-or-missing-image-mark-image-not-available-or-image-coming-soon-sign-simple-nature-silhouette-in-frame-isolated-illustration-vector.jpg") // Imagen por defecto
                        } as ArrayList<Articulo>? ?: arrayListOf()

                        // Guardamos una copia de la lista original con la imagen corregida
                        listaOriginal = ArrayList(listaArticulos)

                        // LOG para verificar si los productos tienen categorías
                        for (articulo in listaArticulos) {
                            Log.d("DEBUG", "Producto: ${articulo.nombre}, idCategoria: ${articulo.idCategoria}, image: ${articulo.image}")
                        }

                        adapterProducto.updateData(listaArticulos)
                    } else {
                        Log.e("FragmentInicio", "Error en la respuesta: ${response.code()}")
                    }
                }
            } catch (e: Exception) {
                Log.e("FragmentInicio", "Error al cargar artículos: ${e.message}")
            }
        }
    }




    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                // No hacemos nada en el submit, se filtra en tiempo real
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filtrarProductos(newText)
                return true
            }
        })
    }

    private fun filtrarProductos(query: String?) {
        val productosFiltrados = if (!query.isNullOrEmpty()) {
            listaArticulos.filter { it.nombre.contains(query, ignoreCase = true) }
        } else {
            listaArticulos // Si la búsqueda está vacía, mostramos todos los productos
        }
        adapterProducto.updateData(ArrayList(productosFiltrados))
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
