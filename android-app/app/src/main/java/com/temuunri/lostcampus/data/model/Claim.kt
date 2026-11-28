package com.temuunri.lostcampus.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Claim(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("laporan_id")
    val laporanId: Int = 0,

    @SerializedName("user_id")
    val userId: Int = 0,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("status")
    val status: String? = null, // 'pending', 'accepted', 'rejected'

    @SerializedName("laporan")
    val laporan: Laporan? = null,

    @SerializedName("user")
    val user: User? = null,

    @SerializedName("is_claimant")
    val isClaimant: Boolean = false,

    @SerializedName("is_reporter")
    val isReporter: Boolean = false,

    @SerializedName("created_at")
    val createdAt: String? = null
) : Parcelable {
    val isPending: Boolean
        get() = status?.equals("pending", ignoreCase = true) == true

    val isAccepted: Boolean
        get() = status?.equals("accepted", ignoreCase = true) == true

    val isRejected: Boolean
        get() = status?.equals("rejected", ignoreCase = true) == true
}
