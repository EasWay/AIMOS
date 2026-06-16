package com.example

import android.content.Context
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New token: $token")
        val prefs = applicationContext.getSharedPreferences("aimos_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("fcm_token", token).apply()
        // The AppViewModel will handle uploading this token to Realtime Database
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM", "From: ${remoteMessage.from}")

        // Check if message contains a notification payload.
        remoteMessage.notification?.let {
            Log.d("FCM", "Message Notification Body: ${it.body}")
            val helper = NotificationHelper(applicationContext)
            helper.showNotification(it.title ?: "Notification", it.body ?: "")
        }

        // Check if message contains a data payload.
        if (remoteMessage.data.isNotEmpty()) {
            Log.d("FCM", "Message data payload: ${remoteMessage.data}")
            // Fallback for data messages if notification payload is missing
            if (remoteMessage.notification == null) {
                val title = remoteMessage.data["title"] ?: "New Update"
                val body = remoteMessage.data["body"] ?: ""
                val helper = NotificationHelper(applicationContext)
                helper.showNotification(title, body)
            }
        }
    }
}
