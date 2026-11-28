package com.temuunri.lostcampus.ui.chat

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.LocationServices
import com.temuunri.lostcampus.databinding.ActivityLocationPickerBinding
import com.temuunri.lostcampus.utils.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import java.util.Locale

class LocationPickerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLocationPickerBinding
    private var selectedLat: Double = Constants.DEFAULT_UNRI_LAT
    private var selectedLng: Double = Constants.DEFAULT_UNRI_LNG
    private var resolvedAddress: String = "Universitas Riau, Kampus Bina Widya"
    private var geocodeJob: Job? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            moveToCurrentLocation()
        } else {
            Toast.makeText(
                this,
                "Izin lokasi ditolak. Geser peta secara manual untuk memilih titik pertemuan.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMap()
        setupListeners()
        requestOrFetchCurrentLocation()
    }

    private fun setupMap() {
        val defaultPoint = GeoPoint(selectedLat, selectedLng)
        binding.osmMapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(16.5)
            controller.setCenter(defaultPoint)
            addMapListener(object : MapListener {
                override fun onScroll(event: ScrollEvent?): Boolean {
                    val center = mapCenter
                    updateSelectedCoords(center.latitude, center.longitude)
                    return true
                }

                override fun onZoom(event: ZoomEvent?): Boolean {
                    val center = mapCenter
                    updateSelectedCoords(center.latitude, center.longitude)
                    return true
                }
            })
        }
        updateSelectedCoords(selectedLat, selectedLng)
    }

    private fun setupListeners() {
        binding.btnBackPicker.setOnClickListener { finish() }

        binding.fabMyLocation.setOnClickListener {
            requestOrFetchCurrentLocation()
        }

        binding.btnConfirmLocation.setOnClickListener {
            val customLabel = binding.etLocationLabel.text?.toString()?.trim().orEmpty()
            val finalName = customLabel.ifBlank {
                resolvedAddress.substringBefore(",").take(60).ifBlank { "Titik Pertemuan" }
            }

            val resultIntent = Intent().apply {
                putExtra(Constants.EXTRA_LATITUDE, selectedLat)
                putExtra(Constants.EXTRA_LONGITUDE, selectedLng)
                putExtra(Constants.EXTRA_LOCATION_NAME, finalName)
                putExtra(Constants.EXTRA_LOCATION_ADDRESS, resolvedAddress)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestOrFetchCurrentLocation() {
        if (hasLocationPermission()) {
            moveToCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun moveToCurrentLocation() {
        if (!hasLocationPermission()) return

        try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(this)
            fusedClient.lastLocation
                .addOnSuccessListener { loc: Location? ->
                    if (loc != null) {
                        animateMapTo(loc.latitude, loc.longitude)
                    } else {
                        fallbackLocationManager()
                    }
                }
                .addOnFailureListener {
                    fallbackLocationManager()
                }
        } catch (_: Exception) {
            fallbackLocationManager()
        }
    }

    @SuppressLint("MissingPermission")
    private fun fallbackLocationManager() {
        try {
            val lm = getSystemService(LOCATION_SERVICE) as LocationManager
            val gps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val net = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val best = gps ?: net
            if (best != null) {
                animateMapTo(best.latitude, best.longitude)
            }
        } catch (_: Exception) {
            // Tetap di titik default UNRI
        }
    }

    private fun animateMapTo(lat: Double, lng: Double) {
        binding.osmMapView.controller.animateTo(GeoPoint(lat, lng), 17.5, 650L)
        updateSelectedCoords(lat, lng)
    }

    private fun updateSelectedCoords(lat: Double, lng: Double) {
        selectedLat = lat
        selectedLng = lng
        binding.tvPickedCoords.text = String.format(Locale.US, "%.6f, %.6f", lat, lng)

        geocodeJob?.cancel()
        geocodeJob = lifecycleScope.launch {
            delay(380)
            val addressText = withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(this@LocationPickerActivity, Locale("id", "ID"))
                    @Suppress("DEPRECATION")
                    val list = geocoder.getFromLocation(lat, lng, 1)
                    list?.firstOrNull()?.getAddressLine(0)
                } catch (_: Exception) {
                    null
                }
            }
            resolvedAddress = addressText?.takeIf { it.isNotBlank() }
                ?: String.format(Locale.US, "Titik Koordinat (%.5f, %.5f)", lat, lng)
            binding.tvPickedAddress.text = resolvedAddress
        }
    }

    override fun onResume() {
        super.onResume()
        binding.osmMapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.osmMapView.onPause()
    }
}
