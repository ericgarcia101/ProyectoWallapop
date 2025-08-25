package com.example.simarropop.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.simarropop.R
import com.example.simarropop.api.Articulo
import com.example.simarropop.databinding.ItemProductosBinding
import com.example.simarropop.listeners.ProductoListener
import com.squareup.picasso.Picasso

class AdapterProducto(private var articulos: ArrayList<Articulo>?, private val listener: ProductoListener) : RecyclerView.Adapter<AdapterProducto.ViewHolder>() {

    private lateinit var context: Context

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding = ItemProductosBinding.bind(view)
        fun setListener(art: Articulo) {
            binding.root.setOnClickListener {
                listener.onClick(art)
            }
        }

    }
    fun updateData(newArticulos: java.util.ArrayList<Articulo>) {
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
            if (arti != null) {
                setListener(arti)
            }
            if (arti != null) {
                binding.productName.text=arti.nombre
                binding.productPrice.text=arti.precio.toString()
                Picasso.get().load(arti.image).into(binding.productImage);


            }

        }
    }
}
