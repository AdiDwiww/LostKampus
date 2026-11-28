package com.temuunri.lostcampus.data.network

import com.temuunri.lostcampus.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- AUTENTIKASI ---
    @POST("api/auth/login")
    suspend fun login(
        @Body body: Map<String, String>
    ): Response<ApiResponse<AuthData>>

    @POST("api/auth/register")
    suspend fun register(
        @Body body: Map<String, String>
    ): Response<ApiResponse<AuthData>>

    @POST("api/auth/logout")
    suspend fun logout(): Response<ApiResponse<Any>>

    @GET("api/auth/me")
    suspend fun getProfile(): Response<ApiResponse<User>>

    @Multipart
    @POST("api/auth/profile")
    suspend fun updateProfile(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part fotoProfil: MultipartBody.Part? = null
    ): Response<ApiResponse<User>>

    @DELETE("api/auth/profile/foto")
    suspend fun deleteProfilePhoto(): Response<ApiResponse<User>>


    // --- LAPORAN ---
    @GET("api/reports")
    suspend fun getReports(
        @Query("search") search: String? = null,
        @Query("tipe") tipe: String? = null,
        @Query("kategori") kategori: String? = null,
        @Query("status") status: String? = "proses",
        @Query("page") page: Int? = 1
    ): Response<ApiResponse<List<Laporan>>>

    @GET("api/reports/{id}")
    suspend fun getReportDetail(
        @Path("id") id: Int
    ): Response<ApiResponse<Laporan>>

    @Multipart
    @POST("api/reports")
    suspend fun createReport(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part foto: MultipartBody.Part? = null
    ): Response<ApiResponse<Laporan>>

    @Multipart
    @POST("api/reports/{id}")
    suspend fun updateReport(
        @Path("id") id: Int,
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part foto: MultipartBody.Part? = null
    ): Response<ApiResponse<Laporan>>

    @DELETE("api/reports/{id}")
    suspend fun deleteReport(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>

    @PATCH("api/reports/{id}/mark-as-found")
    suspend fun markAsFound(
        @Path("id") id: Int
    ): Response<ApiResponse<Laporan>>

    @GET("api/categories")
    suspend fun getCategories(): Response<ApiResponse<List<Category>>>


    // --- KLAIM ---
    @GET("api/claims")
    suspend fun getMyClaims(
        @Query("page") page: Int? = 1
    ): Response<ApiResponse<List<Claim>>>

    @GET("api/claims/incoming")
    suspend fun getIncomingClaims(
        @Query("page") page: Int? = 1
    ): Response<ApiResponse<List<Claim>>>

    @POST("api/reports/{reportId}/claims")
    suspend fun submitClaim(
        @Path("reportId") reportId: Int,
        @Body body: Map<String, String>
    ): Response<ApiResponse<Claim>>

    @GET("api/claims/{id}")
    suspend fun getClaimDetail(
        @Path("id") id: Int
    ): Response<ApiResponse<Claim>>

    @PATCH("api/claims/{id}/decision")
    suspend fun decideClaim(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): Response<ApiResponse<Claim>>


    // --- RIWAYAT & USER DASHBOARD ---
    @GET("api/history/reports")
    suspend fun getUserHistoryReports(
        @Query("status") status: String? = null,
        @Query("tipe") tipe: String? = null,
        @Query("page") page: Int? = 1
    ): Response<ApiResponse<List<Laporan>>>

    @GET("api/history/claims")
    suspend fun getUserHistoryClaims(
        @Query("status") status: String? = null,
        @Query("page") page: Int? = 1
    ): Response<ApiResponse<List<Claim>>>

    @GET("api/user/dashboard")
    suspend fun getUserDashboard(): Response<ApiResponse<UserDashboardData>>


    // --- CHAT ---
    @GET("api/conversations")
    suspend fun getConversations(
        @Query("page") page: Int? = 1
    ): Response<ApiResponse<List<Conversation>>>

    @GET("api/conversations/unread-summary")
    suspend fun getUnreadSummary(): Response<ApiResponse<UnreadSummary>>

    @POST("api/reports/{reportId}/conversations")
    suspend fun startConversation(
        @Path("reportId") reportId: Int
    ): Response<ApiResponse<Conversation>>

    @GET("api/conversations/{id}")
    suspend fun getConversationDetail(
        @Path("id") id: Int
    ): Response<ApiResponse<Conversation>>

    @GET("api/conversations/{id}/messages")
    suspend fun getMessages(
        @Path("id") id: Int,
        @Query("after") after: Int? = 0
    ): Response<ApiResponse<List<Message>>>

    @POST("api/conversations/{id}/messages")
    suspend fun sendMessage(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<ApiResponse<Message>>


    // --- ADMIN ---
    @GET("api/admin/dashboard")
    suspend fun getAdminDashboard(): Response<ApiResponse<AdminDashboardData>>

    @GET("api/admin/reports")
    suspend fun getAdminReports(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int? = 1
    ): Response<ApiResponse<List<Laporan>>>

    @POST("api/admin/reports/{id}/approve")
    suspend fun approveAdminReport(
        @Path("id") id: Int
    ): Response<ApiResponse<Laporan>>

    @POST("api/admin/reports/{id}/reject")
    suspend fun rejectAdminReport(
        @Path("id") id: Int
    ): Response<ApiResponse<Laporan>>

    @POST("api/admin/reports/{id}/takedown")
    suspend fun takedownAdminReport(
        @Path("id") id: Int
    ): Response<ApiResponse<Laporan>>

    @DELETE("api/admin/reports/{id}")
    suspend fun deleteAdminReport(
        @Path("id") id: Int
    ): Response<ApiResponse<Any>>

    @GET("api/admin/claims")
    suspend fun getAdminClaims(
        @Query("status") status: String? = "pending",
        @Query("page") page: Int? = 1
    ): Response<ApiResponse<List<Claim>>>

    @POST("api/admin/claims/{id}/approve")
    suspend fun approveAdminClaim(
        @Path("id") id: Int
    ): Response<ApiResponse<Claim>>

    @POST("api/admin/claims/{id}/reject")
    suspend fun rejectAdminClaim(
        @Path("id") id: Int
    ): Response<ApiResponse<Claim>>
}

