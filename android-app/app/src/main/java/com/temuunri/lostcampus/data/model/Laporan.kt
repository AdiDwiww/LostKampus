package com.temuunri.lostcampus.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Laporan(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("user_id")
    val userId: Int = 0,

    @SerializedName("judul")
    val judul: String? = null,

    @SerializedName("tipe")
    val tipe: String? = null, // 'hilang' atau 'penemuan'

    @SerializedName("kategori")
    val kategori: String? = null,

    @SerializedName("deskripsi")
    val deskripsi: String? = null,

    @SerializedName("lokasi")
    val lokasi: String? = null,

    @SerializedName("tanggal_kejadian")
    val tanggalKejadian: String? = null,

    @SerializedName("foto")
    val foto: String? = null,

    @SerializedName("foto_url")
    val fotoUrl: String? = null,

    @SerializedName("status")
    val status: String? = null, // 'pending', 'proses', 'selesai', 'Ditolak'

    @SerializedName("user")
    val user: User? = null,

    @SerializedName("is_owner")
    val isOwner: Boolean = false,

    @SerializedName("has_claimed")
    val hasClaimed: Boolean = false,

    @SerializedName("claim_status")
    val claimStatus: String? = null,

    @SerializedName("claim_id")
    val claimId: Int? = null,

    @SerializedName("conversation_id")
    val conversationId: Int? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
) : Parcelable {
    val isHilang: Boolean
        get() = tipe?.equals("hilang", ignoreCase = true) == true

    val isPenemuan: Boolean
        get() = tipe?.equals("penemuan", ignoreCase = true) == true

    val isPending: Boolean
        get() = status?.equals("pending", ignoreCase = true) == true

    val isProses: Boolean
        get() = status?.equals("proses", ignoreCase = true) == true

    val isSelesai: Boolean
        get() = status?.equals("selesai", ignoreCase = true) == true

    val isDitolak: Boolean
        get() = status?.equals("Ditolak", ignoreCase = true) == true
}
