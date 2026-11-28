package com.temuunri.lostcampus.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.data.model.LatestUnread
import com.temuunri.lostcampus.ui.chat.ChatActivity

object ChatNotificationHelper {

    const val CHANNEL_ID = "lostcampus_chat_channel"

    @Volatile
    var activeConversationId: Int = -1

    @Volatile
    var lastNotifiedMessageId: Int = -1

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_chat_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_chat_desc)
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showIncomingMessageNotification(context: Context, latest: LatestUnread) {
        if (latest.conversationId == activeConversationId) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, ChatActivity::class.java).apply {
            putExtra(Constants.EXTRA_CONVERSATION_ID, latest.conversationId)
            putExtra(Constants.EXTRA_OTHER_USER_NAME, latest.senderName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            latest.conversationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_chat)
            .setContentTitle(latest.senderName)
            .setContentText(latest.preview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(latest.preview))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(
            1000 + latest.conversationId,
            notification
        )
    }
}
