package com.example.simarropop.Fragments

import android.content.Context
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.simarropop.R
import com.example.simarropop.activity.SettingsActivity
import com.example.simarropop.api.RetrofitClient
import com.example.simarropop.api.User
import com.example.simarropop.databinding.FragmentMapsBinding
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.MapEventsOverlay
import java.util.Locale

class MapsFragment : Fragment() {
    private var user: User? = null
    private lateinit var binding: FragmentMapsBinding
    private lateinit var map: MapView
    private var selectedMarker: Marker? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMapsBinding.inflate(inflater, container, false)

        // Configuración de osmdroid
        Configuration.getInstance().load(requireContext(), requireContext().getSharedPreferences("osmdroid", 0))

        map = binding.map
        map.setMultiTouchControls(true)
        map.controller.setZoom(15.0)

        // Restaurar la última ubicación guardada
        val savedLocation = getSavedLocation()
        if (savedLocation != null) {
            map.controller.setCenter(savedLocation)
            addMarker(savedLocation, "Ubicación guardada")
        } else {
            val defaultLocation = GeoPoint(38.986, -0.532944) // Centro inicial: IES Simarro
            map.controller.setCenter(defaultLocation)
            addMarker(defaultLocation, "Ubicación por defecto")
        }

        // Detectar clics en el mapa
        val mapEventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(geoPoint: GeoPoint): Boolean {
                addMarker(geoPoint, "Nueva ubicación seleccionada")
                Toast.makeText(
                    requireContext(),
                    "Marcador colocado en: ${geoPoint.latitude}, ${geoPoint.longitude}",
                    Toast.LENGTH_SHORT
                ).show()
                return true
            }

            override fun longPressHelper(geoPoint: GeoPoint): Boolean {
                // Puedes agregar comportamiento para una pulsación larga si lo deseas
                return false
            }
        })

        map.overlays.add(mapEventsOverlay)

        // Configurar el botón de búsqueda
        binding.btnSearch.setOnClickListener {
            val query = binding.etSearchLocation.text.toString()
            if (query.isNotBlank()) {
                searchLocation(query)
            } else {
                Toast.makeText(requireContext(), "Por favor, ingresa una ubicación para buscar", Toast.LENGTH_SHORT).show()
            }
        }

        // Configurar el botón de guardar ubicación
        binding.btnSaveLocation.setOnClickListener {
            selectedMarker?.let { marker ->
                saveLocation(marker.position)
                loadFragmentSett(SettingsActivity.SettingsFragment())
            } ?: run {
                Toast.makeText(requireContext(), "Por favor, selecciona una ubicación en el mapa", Toast.LENGTH_SHORT).show()
            }
        }

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }

    // Buscar ubicación por nombre y agregar marcador
    private fun searchLocation(query: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val geocoder = Geocoder(requireContext(), Locale.getDefault())
            try {
                val addresses = geocoder.getFromLocationName(query, 1)  // Ahora en hilo de I/O
                if (addresses != null) {
                    if (addresses.isNotEmpty()) {
                        val geoPoint = GeoPoint(addresses[0].latitude, addresses[0].longitude)
                        withContext(Dispatchers.Main) {
                            // Actualiza el mapa en el hilo principal
                            map.controller.animateTo(geoPoint)
                            addMarker(geoPoint, query)
                            Toast.makeText(requireContext(), "Ubicación encontrada: $query", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "No se encontró la ubicación: $query", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    // Agregar o actualizar el marcador en el mapa
    private fun addMarker(geoPoint: GeoPoint, title: String) {
        selectedMarker?.remove(map) // Remover el marcador previo, si existe
        selectedMarker = Marker(map).apply {
            position = geoPoint
            this.title = title
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            map.overlays.add(this)
            showInfoWindow()
        }
    }

    // Guardar la ubicación seleccionada en SharedPreferences
    private fun saveLocation(geoPoint: GeoPoint) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val geocoder = Geocoder(requireContext(), Locale.getDefault())
                val addresses = geocoder.getFromLocation(geoPoint.latitude, geoPoint.longitude, 1)

                if (!addresses.isNullOrEmpty()) {
                    val locationName = addresses[0].locality ?: "Ubicación desconocida"

                    if (user == null) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "Error: Usuario no disponible", Toast.LENGTH_SHORT).show()
                        }
                        return@launch
                    }

                    // Actualizar la localidad del usuario
                    user?.let { usuario ->
                        usuario.localidad = locationName

                        // Verificar el JSON que se enviará
                        Log.d("MapsFragment", "JSON Enviado: ${Gson().toJson(usuario)}")

                        // Llamada a Retrofit para actualizar la localidad en la base de datos
                        val response = RetrofitClient.api.updateUser(usuario)

                        withContext(Dispatchers.Main) {
                            if (isAdded) {
                                if (response.isSuccessful && response.body() != null) {
                                    Toast.makeText(
                                        requireContext(),
                                        "Localidad actualizada: $locationName",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        requireContext(),
                                        "Error al actualizar la localidad. Código: ${response.code()}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    Log.e("MapsFragment", "Error al actualizar usuario: ${response.errorBody()?.string()}")
                                }
                            }
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        if (isAdded) {
                            Toast.makeText(requireContext(), "No se pudo obtener la localidad", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    if (isAdded) {
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        Log.e("MapsFragment", "Error en saveLocation()", e)
                    }
                }
            }
        }
    }





    // Obtener la última ubicación guardada desde SharedPreferences
    private fun getSavedLocation(): GeoPoint? {
        val sharedPreferences = requireContext().getSharedPreferences("MapPreferences", Context.MODE_PRIVATE)
        val latitude = sharedPreferences.getFloat("latitude", Float.NaN)
        val longitude = sharedPreferences.getFloat("longitude", Float.NaN)
        return if (!latitude.isNaN() && !longitude.isNaN()) GeoPoint(latitude.toDouble(), longitude.toDouble()) else null
    }

    private fun loadFragmentSett(fragment: Fragment) {
        val fragAccount = fragment as? SettingsActivity.SettingsFragment
        val transaction = parentFragmentManager.beginTransaction()  // Usamos parentFragmentManager en lugar de supportFragmentManager
        if (fragAccount != null) {
            transaction.replace(R.id.fragmentPrincipal, fragAccount)
        }
        transaction.addToBackStack(null)
        transaction.commit()
    }

    fun setUser(user: User) {
        this.user = user
    }

}
