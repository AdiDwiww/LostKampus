package com.temuunri.lostcampus.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import kotlin.math.max

object ImageUtils {

    /**
     * Hitung inSampleSize untuk mencegah java.lang.OutOfMemoryError pada gambar resolusi tinggi.
     */
    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2

            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return max(1, inSampleSize)
    }

    /**
     * Potong bitmap ke rasio aspek 4:5 (portrait) sesuai ketentuan proyek TemuUNRI.
     */
    fun cropTo4by5(original: Bitmap): Bitmap {
        val originalWidth = original.width
        val originalHeight = original.height

        val targetRatio = 4.0 / 5.0 // 0.8
        val currentRatio = originalWidth.toDouble() / originalHeight.toDouble()

        return try {
            if (currentRatio > targetRatio) {
                // Gambar terlalu lebar, potong sisi kiri dan kanan
                val newWidth = (originalHeight * targetRatio).toInt()
                val xOffset = (originalWidth - newWidth) / 2
                Bitmap.createBitmap(original, xOffset, 0, newWidth, originalHeight)
            } else if (currentRatio < targetRatio) {
                // Gambar terlalu tinggi, potong sisi atas dan bawah
                val newHeight = (originalWidth / targetRatio).toInt()
                val yOffset = (originalHeight - newHeight) / 2
                Bitmap.createBitmap(original, 0, yOffset, originalWidth, newHeight)
            } else {
                original
            }
        } catch (e: OutOfMemoryError) {
            original
        }
    }

    /**
     * Konversi URI galeri menjadi File temporary umum / persegi untuk foto profil.
     */
    fun uriToFile(context: Context, imageUri: Uri): File? {
        return try {
            var input: InputStream? = context.contentResolver.openInputStream(imageUri)
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(input, null, options)
            input?.close()

            val sampleOptions = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(options, 800, 800)
                inJustDecodeBounds = false
            }

            input = context.contentResolver.openInputStream(imageUri)
            val sampledBitmap = BitmapFactory.decodeStream(input, null, sampleOptions)
            input?.close()

            if (sampledBitmap == null) return null

            val size = kotlin.math.min(sampledBitmap.width, sampledBitmap.height)
            val xOffset = (sampledBitmap.width - size) / 2
            val yOffset = (sampledBitmap.height - size) / 2
            val squareBitmap = Bitmap.createBitmap(sampledBitmap, xOffset, yOffset, size, size)

            val tempFile = File.createTempFile("lostcampus_avatar_", ".jpg", context.cacheDir)
            val outputStream = FileOutputStream(tempFile)
            squareBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            outputStream.flush()
            outputStream.close()

            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Konversi URI galeri menjadi File temporary yang sudah di-downsample, di-crop ke 4:5, dan dikompresi.
     * Dilengkapi perlindungan OutOfMemoryError agar aplikasi stabil saat demo.
     */
    fun uriToFileWith4by5Crop(context: Context, imageUri: Uri): File? {
        return try {
            // 1. Cek dimensi asli terlebih dahulu
            var input: InputStream? = context.contentResolver.openInputStream(imageUri)
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(input, null, options)
            input?.close()

            // 2. Tentukan ukuran sample maksimal 1400px (sangat tajam & ringan memori)
            val sampleOptions = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(options, 1400, 1750)
                inJustDecodeBounds = false
            }

            // 3. Decode bitmap yang sudah di-sample
            input = context.contentResolver.openInputStream(imageUri)
            val sampledBitmap = BitmapFactory.decodeStream(input, null, sampleOptions)
            input?.close()

            if (sampledBitmap == null) return null

            // 4. Crop ke rasio 4:5
            val croppedBitmap = cropTo4by5(sampledBitmap)

            // 5. Simpan ke cache directory
            val tempFile = File.createTempFile("lostcampus_upload_", ".jpg", context.cacheDir)
            val outputStream = FileOutputStream(tempFile)

            croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            outputStream.flush()
            outputStream.close()

            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } catch (oom: OutOfMemoryError) {
            oom.printStackTrace()
            null
        }
    }

    /**
     * Siapkan MultipartBody.Part untuk dikirimkan melalui Retrofit.
     */
    fun fileToMultipart(file: File, paramName: String = "foto"): MultipartBody.Part {
        val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(paramName, file.name, requestBody)
    }
}
