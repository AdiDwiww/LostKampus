package com.temuunri.lostcampus.data.repository

import com.temuunri.lostcampus.data.model.AdminDashboardData
import com.temuunri.lostcampus.data.model.Claim
import com.temuunri.lostcampus.data.model.Laporan
import com.temuunri.lostcampus.data.network.ApiService
import com.temuunri.lostcampus.utils.Resource
import java.io.IOException

class AdminRepository(private val apiService: ApiService) {

    suspend fun getDashboard(): Resource<AdminDashboardData> {
        return try {
            val response = apiService.getAdminDashboard()
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat dashboard admin.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getReports(
        search: String? = null,
        status: String? = null,
        page: Int? = 1
    ): Resource<List<Laporan>> {
        return try {
            val response = apiService.getAdminReports(search, status, page)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat daftar laporan admin.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun approveReport(id: Int): Resource<Laporan> {
        return try {
            val response = apiService.approveAdminReport(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal menyetujui laporan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun rejectReport(id: Int): Resource<Laporan> {
        return try {
            val response = apiService.rejectAdminReport(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal menolak laporan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun takedownReport(id: Int): Resource<Laporan> {
        return try {
            val response = apiService.takedownAdminReport(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal men-takedown laporan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun deleteReport(id: Int): Resource<Unit> {
        return try {
            val response = apiService.deleteAdminReport(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(Unit, response.body()?.message ?: "Laporan berhasil dihapus.")
            } else {
                Resource.Error(response.body()?.message ?: "Gagal menghapus laporan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getClaims(status: String? = "pending", page: Int? = 1): Resource<List<Claim>> {
        return try {
            val response = apiService.getAdminClaims(status, page)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat klaim admin.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun approveClaim(id: Int): Resource<Claim> {
        return try {
            val response = apiService.approveAdminClaim(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal menyetujui klaim.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun rejectClaim(id: Int): Resource<Claim> {
        return try {
            val response = apiService.rejectAdminClaim(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal menolak klaim.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }
}

