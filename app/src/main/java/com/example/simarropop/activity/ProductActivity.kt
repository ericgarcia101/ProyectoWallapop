package com.example.simarropop.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.simarropop.Fragments.FragmentFavorito
import com.example.simarropop.Fragments.FragmentInicio
import com.example.simarropop.Fragments.FragmentPerfil
import com.example.simarropop.Fragments.FragmentReview
import com.example.simarropop.Fragments.FragmentVender
import com.example.simarropop.R
import com.example.simarropop.api.Articulo
import com.example.simarropop.api.User
import com.example.simarropop.databinding.ActivityProductBinding

class ProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductBinding
    private var usuario: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        usuario = intent.getParcelableExtra("usuario")
        loadFragmentHome(FragmentInicio(),usuario)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        binding.bottomNavigationView.setOnItemSelectedListener{
            it.isChecked = true

            when(it.itemId){
                R.id.nav_perfil -> {
                    loadFragmentSettings(SettingsActivity.SettingsFragment(),usuario)
                }
                R.id.nav_inicio->{
                    loadFragmentHome(FragmentInicio(),usuario)

                }
                R.id.nav_add->{
                    loadFragmentPublicar(FragmentVender(),usuario)
                }
                R.id.nav_notificaciones->{
                    loadFragmentNoti(FragmentFavorito(),usuario)
                }
            }
            false
        }
    }
    private fun loadFragmentSettings(fragment: Fragment, user: User?){
        val fragAccount = fragment as? SettingsActivity.SettingsFragment
        if (user != null) {
            fragAccount?.setUser(user)
        }
        val transaction=supportFragmentManager.beginTransaction()
        if (fragAccount != null) {
            transaction.replace(R.id.fragmentPrincipal, fragAccount)
        }
        transaction.addToBackStack(null)
        transaction.commit()
    }
     fun loadFragmentHome(fragment: Fragment,user: User?){
        val fragAccount = fragment as? FragmentInicio
        if (user != null) {
            fragAccount?.setUser(user)
        }
        val transaction=supportFragmentManager.beginTransaction()
        if (fragAccount != null) {
            transaction.replace(R.id.fragmentPrincipal, fragAccount)
        }
        transaction.addToBackStack(null)
        transaction.commit()
    }
    private fun loadFragmentPublicar(fragment: Fragment, user: User?){
        val fragAccount = fragment as? FragmentVender
        if (user != null) {
            fragAccount?.setUser(user)
        }

        val transaction=supportFragmentManager.beginTransaction()
        if (fragAccount != null) {
            transaction.replace(R.id.fragmentPrincipal, fragAccount)
        }
        transaction.addToBackStack(null)
        transaction.commit()
    }
    private fun loadFragmentNoti(fragment: Fragment, user: User?){
        val fragAccount = fragment as? FragmentFavorito


        val transaction=supportFragmentManager.beginTransaction()
        if (fragAccount != null) {
            transaction.replace(R.id.fragmentPrincipal, fragAccount)
        }
        transaction.addToBackStack(null)
        transaction.commit()
    }
    fun loadFragmentDetalle(fragment: Fragment, articulo: Articulo) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentPrincipal, fragment)
            .addToBackStack(null)
            .commit()
    }


    fun loadFragmentPerfil(fragment: Fragment, user: User?) {
        val fragPerfil = fragment as? FragmentPerfil

        if (user != null) {
            fragPerfil?.setUser(user) // Asegurar que el usuario se pasa correctamente
        }

        val transaction = supportFragmentManager.beginTransaction()
        if (fragPerfil != null) {
            transaction.replace(R.id.fragmentPrincipal, fragPerfil)
        }
        transaction.addToBackStack(null)
        transaction.commit()
    }
    fun loadFragmentReview(fragment: Fragment, articulo: Articulo?) {
        val fragPerfil = fragment as? FragmentReview

        if (articulo != null) {
            fragPerfil?.setArticulo(articulo) // Asegurar que el usuario se pasa correctamente
        }


        val transaction = supportFragmentManager.beginTransaction()
        if (fragPerfil != null) {
            transaction.replace(R.id.fragmentPrincipal, fragPerfil)
        }
        transaction.addToBackStack(null)
        transaction.commit()
    }


}