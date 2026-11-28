package com.temuunri.lostcampus.data.repository

import com.temuunri.lostcampus.data.model.Conversation
import com.temuunri.lostcampus.data.model.Message
import com.temuunri.lostcampus.data.model.UnreadSummary
import com.temuunri.lostcampus.data.network.ApiService
import com.temuunri.lostcampus.utils.Resource

class ChatRepository(private val apiService: ApiService) {

    suspend fun getConversations(page: Int? = 1): Resource<List<Conversation>> {
        return try {
            val response = apiService.getConversations(page)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat pesan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getUnreadSummary(): Resource<UnreadSummary> {
        return try {
            val response = apiService.getUnreadSummary()
            if (response.isSuccessful && response.body()?.success == true && response.body()?.data != null) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memeriksa pesan belum dibaca.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun startConversation(reportId: Int): Resource<Conversation> {
        return try {
            val response = apiService.startConversation(reportId)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memulai chat.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getConversationDetail(id: Int): Resource<Conversation> {
        return try {
            val response = apiService.getConversationDetail(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat percakapan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun getMessages(id: Int, after: Int? = 0): Resource<List<Message>> {
        return try {
            val response = apiService.getMessages(id, after)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error(response.body()?.message ?: "Gagal memuat pesan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun sendMessage(id: Int, body: String): Resource<Message> {
        return try {
            val payload = mapOf<String, Any>(
                "type" to "text",
                "body" to body
            )
            val response = apiService.sendMessage(id, payload)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal mengirim pesan.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun sendLocationMessage(
        id: Int,
        latitude: Double,
        longitude: Double,
        locationName: String?,
        locationAddress: String?
    ): Resource<Message> {
        return try {
            val payload = mutableMapOf<String, Any>(
                "type" to "location",
                "latitude" to latitude,
                "longitude" to longitude
            )
            if (!locationName.isNullOrBlank()) {
                payload["location_name"] = locationName
                payload["body"] = "Lokasi: $locationName"
            }
            if (!locationAddress.isNullOrBlank()) {
                payload["location_address"] = locationAddress
            }
            val response = apiService.sendMessage(id, payload)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!, response.body()?.message)
            } else {
                Resource.Error(response.body()?.message ?: "Gagal membagikan lokasi.")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.localizedMessage}")
        }
    }
}
