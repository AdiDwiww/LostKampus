package com.temuunri.lostcampus.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Conversation(
    @SerializedName("id")
    val id: Int,

    @SerializedName("laporan_id")
    val laporanId: Int,

    @SerializedName("laporan")
    val laporan: Laporan? = null,

    @SerializedName("unread_count")
    val unreadCount: Int = 0,

    @SerializedName("other_user")
    val otherUser: OtherUser? = null,

    @SerializedName("latest_message")
    val latestMessage: LatestMessage? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
) : Parcelable

@Parcelize
data class OtherUser(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("nim")
    val nim: String? = null,

    @SerializedName("foto_profil_url")
    val fotoProfilUrl: String? = null
) : Parcelable

@Parcelize
data class LatestMessage(
    @SerializedName("id")
    val id: Int,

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

    @SerializedName("is_me")
    val isMe: Boolean = false,

    @SerializedName("created_at")
    val createdAt: String? = null
) : Parcelable

data class UnreadSummary(
    @SerializedName("total_unread")
    val totalUnread: Int = 0,

    @SerializedName("unread_conversations")
    val unreadConversations: Int = 0,

    @SerializedName("latest_unread")
    val latestUnread: LatestUnread? = null
)

data class LatestUnread(
    @SerializedName("message_id")
    val messageId: Int,

    @SerializedName("conversation_id")
    val conversationId: Int,

    @SerializedName("sender_id")
    val senderId: Int,

    @SerializedName("sender_name")
    val senderName: String,

    @SerializedName("laporan_judul")
    val laporanJudul: String? = null,

    @SerializedName("type")
    val type: String = "text",

    @SerializedName("preview")
    val preview: String,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("timestamp")
    val timestamp: Long = 0L
)
