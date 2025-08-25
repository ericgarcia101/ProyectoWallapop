package com.example.simarropop.Fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.simarropop.activity.ProductActivity
import com.example.simarropop.api.Articulo
import com.example.simarropop.databinding.FragmentReviewBinding
import com.squareup.picasso.Picasso

class FragmentReview : Fragment() {
    private var articulo: Articulo? = null

    private lateinit var binding: FragmentReviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentReviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        actualizarVistaConArticulo()

        binding.btnEnviar.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
            requireActivity().supportFragmentManager.popBackStack()
        }
    }

    private fun actualizarVistaConArticulo() {
        articulo?.let { art ->
            binding.tvPrecio.text = "${art.precio} €"
            Picasso.get().load(art.image).into(binding.ivProducto)
        }
    }

    fun setArticulo(articulo: Articulo) {
        this.articulo = articulo
    }
}
