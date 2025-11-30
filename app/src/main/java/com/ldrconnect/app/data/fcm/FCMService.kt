package com.ldrconnect.app.data.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.ldrconnect.app.MainActivity
import com.ldrconnect.app.R
import com.ldrconnect.app.utils.Constants
import com.ldrconnect.app.widgets.LatestPhotoWidgetProvider

class FCMService : FirebaseMessagingService() {
    
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        
        val data = message.data
        val type = data["type"]
        
        when (type) {
            Constants.FCM_TOPIC_WIDGET_UPDATE -> {
                // Trigger widget update
                LatestPhotoWidgetProvider.updateWidgets(applicationContext)
            }
            "NEW_MESSAGE" -> {
                // Show notification for new message
                showNotification(
                    title = data["title"] ?: "New Message",
                    body = data["body"] ?: "You have a new message",
                    screen = "chat"
                )
            }
            "NEW_MOMENT" -> {
                // Show notification for new moment
                showNotification(
                    title = data["title"] ?: "New Moment",
                    body = data["body"] ?: "Your partner shared a new photo",
                    screen = "moments"
                )
                // Also trigger widget update
                LatestPhotoWidgetProvider.updateWidgets(applicationContext)
            }
            "AFFECTION" -> {
                // Show notification for affection
                val affectionType = data["affectionType"] ?: "❤️"
                showNotification(
                    title = "Your partner sent you $affectionType",
                    body = data["body"] ?: "",
                    screen = "chat"
                )
            }
        }
    }
    
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // TODO: Send token to server if needed
        // For peer-to-peer notifications via Cloud Functions, 
        // store this token in the user's Firestore document
    }
    
    private fun showNotification(title: String, body: String, screen: String) {
        val channelId = "ldr_connect_channel"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "LDR Connect Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications from your partner"
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        // Create intent to open app
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("openScreen", screen)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
