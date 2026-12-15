package com.presyogas.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.presyogas.R
import com.presyogas.ui.MainActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PresyoGasFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send this token to your backend (user profile)
        // Example: userRepository.updateFcmToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title ?: message.data["title"] ?: "PresyoGas"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        val stationId = message.data["stationId"]
        val type = message.data["type"] ?: "price_change"

        showNotification(title, body, stationId, type)
    }

    private fun showNotification(
        title: String,
        body: String,
        stationId: String?,
        type: String
    ) {
        val channelId = when (type) {
            "price_drop", "price_change" -> CHANNEL_PRICE_ALERTS
            "nearby_cheaper" -> CHANNEL_NEARBY
            else -> CHANNEL_GENERAL
        }

        createNotificationChannels()

        // Deep link intent
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("stationId", stationId)
            putExtra("fromNotification", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

            val priceChannel = NotificationChannel(
                CHANNEL_PRICE_ALERTS,
                "Price Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications when fuel prices change"
            }

            val nearbyChannel = NotificationChannel(
                CHANNEL_NEARBY,
                "Nearby Stations",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts when a cheaper station is nearby"
            }

            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "General",
                NotificationManager.IMPORTANCE_LOW
            )

            manager.createNotificationChannel(priceChannel)
            manager.createNotificationChannel(nearbyChannel)
            manager.createNotificationChannel(generalChannel)
        }
    }

    companion object {
        const val CHANNEL_PRICE_ALERTS = "price_alerts"
        const val CHANNEL_NEARBY = "nearby_stations"
        const val CHANNEL_GENERAL = "general"
    }
}
