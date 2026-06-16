package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("EXTRA_TITLE") ?: "AIMOS Reminder"
        val message = intent.getStringExtra("EXTRA_MESSAGE") ?: "Time for your next study block!"

        val helper = NotificationHelper(context)
        helper.showNotification(title, message)
    }
}
