package com.temuunri.lostcampus.data.model

import com.google.gson.annotations.SerializedName

data class AuthData(
    @SerializedName("user")
    val user: User,

    @SerializedName("token")
    val token: String
)

