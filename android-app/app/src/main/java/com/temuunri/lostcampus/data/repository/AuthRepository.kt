package com.temuunri.lostcampus.data.repository

import com.temuunri.lostcampus.data.model.AuthData
import com.temuunri.lostcampus.data.model.User
import com.temuunri.lostcampus.data.network.ApiService
import com.temuunri.lostcampus.data.preferences.SessionManager
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.parseErrorMessage
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.IOException

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {

    suspend fun login(email: String, pass: String): Resource<AuthData> {
        return try {
            val response = apiService.login(mapOf("email" to email, "password" to pass))
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data!!
                sessionManager.saveAuthToken(data.token)
                sessionManager.saveUser(data.user)
                Resource.Success(data, response.body()?.message)
            } else {
                val msg = response.parseErrorMessage(response.body()?.message ?: "Login gagal. Periksa email dan password.")
                Resource.Error(msg)
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server: ${e.localizedMessage}")
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }

    suspend fun register(
        name: String,
        email: String,
        pass: String,
        passConf: String,
        nim: String,
        fakultas: String,
        prodi: String,
        noHp: String
    ): Resource<AuthData> {
        return try {
            val body = mapOf(
                "name" to name,
                "email" to email,
                "password" to pass,
                "password_confirmation" to passConf,
                "nim" to nim,
                "fakultas" to fakultas,
                "program_studi" to prodi,
                "no_hp" to noHp
            )
            val response = apiService.register(body)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data!!
                sessionManager.saveAuthToken(data.token)
                sessionManager.saveUser(data.user)
                Resource.Success(data, response.body()?.message)
            } else {
                val msg = response.parseErrorMessage(response.body()?.message ?: "Registrasi gagal.")
                Resource.Error(msg)
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server: ${e.localizedMessage}")
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }

    suspend fun logout(): Resource<Unit> {
        return try {
            apiService.logout()
            sessionManager.clearSession()
            Resource.Success(Unit, "Logout berhasil.")
        } catch (e: Exception) {
            sessionManager.clearSession()
            Resource.Success(Unit, "Sesi lokal telah dibersihkan.")
        }
    }

    suspend fun getProfile(): Resource<User> {
        return try {
            val response = apiService.getProfile()
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()!!.data!!
                sessionManager.saveUser(user)
                Resource.Success(user)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat profil.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun updateProfile(
        parts: Map<String, RequestBody>,
        foto: MultipartBody.Part?
    ): Resource<User> {
        return try {
            val response = apiService.updateProfile(parts, foto)
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()!!.data!!
                sessionManager.saveUser(user)
                Resource.Success(user, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memperbarui profil.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }
}

