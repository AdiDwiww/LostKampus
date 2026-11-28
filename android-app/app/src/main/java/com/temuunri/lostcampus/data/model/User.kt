package com.temuunri.lostcampus.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    @SerializedName("id")
    val id: Int = 0,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("role")
    val role: String? = "user",

    @SerializedName("nim")
    val nim: String? = null,

    @SerializedName("fakultas")
    val fakultas: String? = null,

    @SerializedName("program_studi")
    val programStudi: String? = null,

    @SerializedName("no_hp")
    val noHp: String? = null,

    @SerializedName("foto_profil")
    val fotoProfil: String? = null,

    @SerializedName("foto_profil_url")
    val fotoProfilUrl: String? = null
) : Parcelable {
    val isAdmin: Boolean
        get() = role?.equals("admin", ignoreCase = true) == true
}
