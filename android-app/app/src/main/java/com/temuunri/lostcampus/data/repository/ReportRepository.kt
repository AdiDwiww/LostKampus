package com.temuunri.lostcampus.data.repository

import com.temuunri.lostcampus.data.model.Category
import com.temuunri.lostcampus.data.model.Laporan
import com.temuunri.lostcampus.data.model.UserDashboardData
import com.temuunri.lostcampus.data.network.ApiService
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.parseErrorMessage
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.IOException

class ReportRepository(private val apiService: ApiService) {

    suspend fun getReports(
        search: String? = null,
        tipe: String? = null,
        kategori: String? = null,
        status: String? = "proses",
        page: Int? = 1
    ): Resource<List<Laporan>> {
        return try {
            val response = apiService.getReports(search, tipe, kategori, status, page)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat daftar laporan.")
            }
        } catch (e: IOException) {
            Resource.Error("Koneksi gagal: ${e.localizedMessage}")
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }

    suspend fun getReportDetail(id: Int): Resource<Laporan> {
        return try {
            val response = apiService.getReportDetail(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat detail laporan.")
            }
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }

    suspend fun createReport(
        parts: Map<String, RequestBody>,
        foto: MultipartBody.Part?
    ): Resource<Laporan> {
        return try {
            val response = apiService.createReport(parts, foto)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.parseErrorMessage(response.body()?.message ?: "Gagal membuat laporan."))
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun updateReport(
        id: Int,
        parts: Map<String, RequestBody>,
        foto: MultipartBody.Part?
    ): Resource<Laporan> {
        return try {
            val response = apiService.updateReport(id, parts, foto)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.parseErrorMessage(response.body()?.message ?: "Gagal memperbarui laporan."))
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun deleteReport(id: Int): Resource<Unit> {
        return try {
            val response = apiService.deleteReport(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(Unit, response.body()?.message ?: "Laporan berhasil dihapus.")
            } else {
                Resource.Error(response.body()?.message ?: "Gagal menghapus laporan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun markAsFound(id: Int): Resource<Laporan> {
        return try {
            val response = apiService.markAsFound(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal menandai barang ditemukan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getCategories(): Resource<List<Category>> {
        return try {
            val response = apiService.getCategories()
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error("Gagal memuat kategori.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getUserDashboard(): Resource<UserDashboardData> {
        return try {
            val response = apiService.getUserDashboard()
            if (response.isSuccessful && response.body()?.success == true && response.body()!!.data != null) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat dashboard.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getUserHistoryReports(
        status: String? = null,
        tipe: String? = null,
        page: Int? = 1
    ): Resource<List<Laporan>> {
        return try {
            val response = apiService.getUserHistoryReports(status, tipe, page)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat riwayat laporan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }
}

