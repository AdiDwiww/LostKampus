package com.temuunri.lostcampus.data.repository

import com.temuunri.lostcampus.data.model.Claim
import com.temuunri.lostcampus.data.network.ApiService
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.parseErrorMessage
import java.io.IOException

class ClaimRepository(private val apiService: ApiService) {

    suspend fun getMyClaims(page: Int? = 1): Resource<List<Claim>> {
        return try {
            val response = apiService.getMyClaims(page)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat klaim Anda.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getIncomingClaims(page: Int? = 1): Resource<List<Claim>> {
        return try {
            val response = apiService.getIncomingClaims(page)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat klaim masuk.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun submitClaim(reportId: Int, description: String): Resource<Claim> {
        return try {
            val response = apiService.submitClaim(reportId, mapOf("description" to description))
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.parseErrorMessage(response.body()?.message ?: "Gagal mengajukan klaim."))
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getClaimDetail(id: Int): Resource<Claim> {
        return try {
            val response = apiService.getClaimDetail(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat detail klaim.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun decideClaim(id: Int, decision: String): Resource<Claim> {
        return try {
            val response = apiService.decideClaim(id, mapOf("decision" to decision))
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memproses keputusan klaim.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }
}

