package com.example.simarropop.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.simarropop.R
import com.example.simarropop.databinding.ItemProductosBinding
import com.example.simarropop.listeners.ProductoFavoritoListener
import com.example.simarropop.listeners.ProductoListener
import com.example.simarropop.room.ArticuloEntity
import com.squareup.picasso.Picasso

class AdapterProductoFavorito(
    private var articulos: MutableList<ArticuloEntity>?,
    private val listener: ProductoFavoritoListener
) : RecyclerView.Adapter<AdapterProductoFavorito.ViewHolder>() {

    private lateinit var context: Context

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemProductosBinding.bind(view)
        fun setListener(art: ArticuloEntity) {
            binding.root.setOnClickListener {
                listener.onClick(art)
            }
        }
    }

    fun updateData(newArticulos: MutableList<ArticuloEntity>) {
        articulos?.clear()
        articulos?.addAll(newArticulos)
        notifyDataSetChanged()  // Notifica al RecyclerView que los datos han cambiado
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        context = parent.context
        val view = LayoutInflater.from(context).inflate(R.layout.item_productos, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return articulos?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val arti = articulos?.get(position)
        with(holder) {
            arti?.let {
                setListener(it)
                binding.productName.text = it.nombre
                binding.productPrice.text = it.precio.toString()
                it.imagen?.let { imageUrl ->
                    Picasso.get().load(imageUrl).into(binding.productImage)
                }
            }
        }
    }
}
