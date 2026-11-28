package com.temuunri.lostcampus.data.model

import com.google.gson.annotations.SerializedName

data class UserDashboardData(
    @SerializedName("user")
    val user: User,

    @SerializedName("pending_reports")
    val pendingReports: Int = 0,

    @SerializedName("process_reports")
    val processReports: Int = 0,

    @SerializedName("completed_reports")
    val completedReports: Int = 0,

    @SerializedName("rejected_reports")
    val rejectedReports: Int = 0,

    @SerializedName("total_reports")
    val totalReports: Int = 0,

    @SerializedName("incoming_pending_claims")
    val incomingPendingClaims: Int = 0,

    @SerializedName("my_claims_count")
    val myClaimsCount: Int = 0,

    @SerializedName("unread_messages_count")
    val unreadMessagesCount: Int = 0,

    @SerializedName("recent_reports")
    val recentReports: List<Laporan> = emptyList()
)

data class AdminDashboardData(
    @SerializedName("pending_reports")
    val pendingReports: Int = 0,

    @SerializedName("process_reports")
    val processReports: Int = 0,

    @SerializedName("completed_reports")
    val completedReports: Int = 0,

    @SerializedName("rejected_reports")
    val rejectedReports: Int = 0,

    @SerializedName("total_reports")
    val totalReports: Int = 0,

    @SerializedName("pending_claims")
    val pendingClaims: Int = 0,

    @SerializedName("total_users")
    val totalUsers: Int = 0,

    @SerializedName("recent_pending_reports")
    val recentPendingReports: List<Laporan> = emptyList(),

    @SerializedName("recent_pending_claims")
    val recentPendingClaims: List<Claim> = emptyList()
)

