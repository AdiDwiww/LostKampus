package com.temuunri.lostcampus.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import kotlin.math.*

object MapUtils {

    /**
     * Membuka Google Maps langsung dalam mode rute/navigasi ke titik koordinat.
     * Fallback ke URL Google Maps Directions jika aplikasi Google Maps tidak terpasang.
     */
    fun openGoogleMapsRoute(context: Context, latitude: Double, longitude: Double, label: String? = null) {
        val navUri = Uri.parse("google.navigation:q=$latitude,$longitude")
        val mapsIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        try {
            context.startActivity(mapsIntent)
        } catch (_: ActivityNotFoundException) {
            val encodedLabel = Uri.encode(label ?: "Titik Pertemuan")
            val webUri = Uri.parse(
                "https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude&destination_place_id=$encodedLabel"
            )
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
            } catch (_: Exception) {
                Toast.makeText(context, "Tidak dapat membuka aplikasi peta.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Menghasilkan GlideUrl tile OpenStreetMap (gratis, tanpa API key) dengan header User-Agent standar OSM.
     */
    fun buildOsmTileGlideUrl(latitude: Double, longitude: Double, zoom: Int = 16): GlideUrl {
        val n = 1 shl zoom
        val x = floor((longitude + 180.0) / 360.0 * n).toInt().coerceIn(0, n - 1)
        val latRad = Math.toRadians(latitude)
        val y = floor((1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n)
            .toInt()
            .coerceIn(0, n - 1)

        val url = "https://tile.openstreetmap.org/$zoom/$x/$y.png"
        val headers = LazyHeaders.Builder()
            .addHeader("User-Agent", "LOSTCAMPUS-TemuUNRI-Android/2.0 (com.temuunri.lostcampus)")
            .build()
        return GlideUrl(url, headers)
    }
}
