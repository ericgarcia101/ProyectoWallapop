package com.example.simarropop.activity

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.example.simarropop.Fragments.FragmentActualizarDatos
import com.example.simarropop.Fragments.MapsFragment
import com.example.simarropop.R
import com.example.simarropop.api.RetrofitClient
import com.example.simarropop.api.User
import com.example.simarropop.databinding.SettingsActivityBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: SettingsActivityBinding



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = SettingsActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Ajustes"

        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings, SettingsFragment())
                .commit()
        }
    }

    class SettingsFragment : PreferenceFragmentCompat() {
        private var user: User? = null

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.root_preferences, rootKey)


            // Listener común para múltiples preferencias
            val listener = Preference.OnPreferenceClickListener { preference ->
                when (preference.key) {
                    "actualizar_datos" -> {
                        loadFragmentActualizar(FragmentActualizarDatos(),user)
                    }
                    "hazte_premium" -> {
                        user?.let {
                            hacerPremium(it.correo)
                        } ?: Toast.makeText(context, "Usuario no encontrado", Toast.LENGTH_SHORT).show()

                    }
                    "cerrar_sesion" -> {
                        val intent= Intent(context, WelcomeActivity::class.java).apply{}
                        startActivity(intent);
                    }
                    "location_preference"->{
                        loadFragmentMaps(MapsFragment(),user)
                    }

                }
                true
            }

            // Asignar el listener a cada Preference
            findPreference<Preference>("actualizar_datos")?.onPreferenceClickListener = listener
            findPreference<Preference>("hazte_premium")?.onPreferenceClickListener = listener
            findPreference<Preference>("cerrar_sesion")?.onPreferenceClickListener = listener
            findPreference<Preference>("location_preference")?.onPreferenceClickListener = listener
            val languagePreference = findPreference<ListPreference>("language_preference")
            languagePreference?.setOnPreferenceChangeListener { _, newValue ->
                val selectedLanguage = newValue as String
                changeLanguage(selectedLanguage)
                true
            }


        }
        private fun hacerPremium(correo: String) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = RetrofitClient.api.hacerPremium(correo)
                    withContext(Dispatchers.Main) {
                        if (response.isSuccessful && response.body() != null) {
                            Toast.makeText(requireContext(), "¡Usuario actualizado a Premium!", Toast.LENGTH_SHORT).show()
                        }

                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            requireContext(),
                            "¡Usuario actualizado a Premium!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        private fun loadFragmentActualizar(fragment: Fragment, user: User?) {
            val fragAccount = fragment as? FragmentActualizarDatos
            if (user != null) {
                fragAccount?.setUser(user)
            }
            val transaction = activity?.supportFragmentManager?.beginTransaction()
            if (fragAccount != null && transaction != null) {
                transaction.replace(R.id.fragmentPrincipal, fragAccount)
                transaction.addToBackStack(null)
                transaction.commit()
            }
        }
        private fun loadFragmentMaps(fragment: Fragment,user: User?) {
            val fragAccount = fragment as? MapsFragment
            if (user != null) {
                fragAccount?.setUser(user)
            }
            val transaction = activity?.supportFragmentManager?.beginTransaction()
            if (fragAccount != null && transaction != null) {
                transaction.replace(R.id.fragmentPrincipal, fragAccount)
                transaction.addToBackStack(null)
                transaction.commit()
            }
        }

        fun setUser(user: User) {
            this.user = user
        }
        private fun changeLanguage(languageCode: String) {
            val locale = Locale(languageCode)
            Locale.setDefault(locale)
            val config = Configuration()
            config.setLocale(locale)
            requireActivity().resources.updateConfiguration(config, requireActivity().resources.displayMetrics)

            // Guardamos la preferencia del usuario
            val sharedPreferences = requireActivity().getSharedPreferences("Settings", MODE_PRIVATE)
            sharedPreferences.edit().putString("language", languageCode).apply()

            // Reiniciamos la actividad para aplicar los cambios
            requireActivity().finish()
            startActivity(Intent(requireActivity(), SplashActivity::class.java))

            Toast.makeText(requireActivity(), "Idioma cambiado a $languageCode", Toast.LENGTH_SHORT).show()
        }


    }
}

