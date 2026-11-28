package com.temuunri.lostcampus.data.model

import com.google.gson.annotations.SerializedName

data class Message(
    @SerializedName("id")
    val id: Int,

    @SerializedName("sender_id")
    val senderId: Int,

    @SerializedName("type")
    val type: String = "text",

    @SerializedName("body")
    val body: String,

    @SerializedName("latitude")
    val latitude: Double? = null,

    @SerializedName("longitude")
    val longitude: Double? = null,

    @SerializedName("location_name")
    val locationName: String? = null,

    @SerializedName("location_address")
    val locationAddress: String? = null,

    @SerializedName("maps_url")
    val mapsUrl: String? = null,

    @SerializedName("is_me")
    val isMe: Boolean = false,

    @SerializedName("read_at")
    val readAt: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("timestamp")
    val timestamp: Long = 0L
) {
    val isLocation: Boolean
        get() = type == "location" && latitude != null && longitude != null
}
