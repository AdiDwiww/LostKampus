package com.temuunri.lostcampus.utils

import android.content.Intent
import android.os.Build
import android.os.Parcelable
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import org.json.JSONObject
import retrofit2.Response

/**
 * Ekstensi aman untuk mengambil Parcelable dari Intent tanpa khawatir versi Android SDK (API 33+ vs legacy).
 * Dilengkapi try-catch agar aplikasi tidak pernah mengalami force close / BadParcelableException.
 */
inline fun <reified T : Parcelable> Intent.getParcelableExtraCompat(key: String): T? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(key, T::class.java)
        } else {
            @Suppress("DEPRECATION")
            getParcelableExtra(key) as? T
        }
    } catch (e: Exception) {
        null
    }
}

/**
 * Ekstrak pesan kesalahan spesifik dari Retrofit errorBody (JSON Laravel)
 */
fun <T> Response<T>.parseErrorMessage(fallback: String = "Terjadi kesalahan pada server."): String {
    return try {
        val errorJson = errorBody()?.string()
        if (!errorJson.isNullOrBlank()) {
            val jsonObject = JSONObject(errorJson)
            val errorsObj = jsonObject.optJSONObject("errors")
            if (errorsObj != null && errorsObj.length() > 0) {
                val firstKey = errorsObj.keys().next()
                val firstArr = errorsObj.optJSONArray(firstKey)
                if (firstArr != null && firstArr.length() > 0) {
                    return firstArr.getString(0)
                }
            }
            val message = jsonObject.optString("message")
            if (message.isNotBlank()) {
                return message
            }
        }
        fallback
    } catch (e: Exception) {
        fallback
    }
}

/**
 * Normalisasi URL gambar agar selalu dapat diakses dari HP fisik maupun emulator.
 * Mengubah host internal seperti 127.0.0.1:8000 atau localhost:8000 menjadi BASE_URL aktif.
 */
fun String?.resolveFullImageUrl(): String? {
    if (this.isNullOrBlank()) return null
    if (this.startsWith("https://ui-avatars.com")) return this
    if (this.startsWith("/")) {
        return Constants.BASE_URL.trimEnd('/') + this
    }
    val localPrefixes = listOf(
        "http://127.0.0.1:8000",
        "http://localhost:8000",
        "http://10.0.2.2:8000",
        "https://127.0.0.1:8000",
        "https://localhost:8000"
    )
    for (prefix in localPrefixes) {
        if (this.startsWith(prefix)) {
            val relativePath = this.removePrefix(prefix)
            return Constants.BASE_URL.trimEnd('/') + relativePath
        }
    }
    return this
}

/**
 * Mengubah URL gambar menjadi model Glide dengan header bypass browser-warning ngrok.
 */
fun String?.toGlideImageModel(): Any? {
    val resolvedUrl = resolveFullImageUrl() ?: return null
    val baseHost = Constants.BASE_URL.trimEnd('/')
    return if (resolvedUrl.startsWith(baseHost, ignoreCase = true) || resolvedUrl.contains(".ngrok", ignoreCase = true)) {
        GlideUrl(
            resolvedUrl,
            LazyHeaders.Builder()
                .addHeader("ngrok-skip-browser-warning", "true")
                .build()
        )
    } else {
        resolvedUrl
    }
}
