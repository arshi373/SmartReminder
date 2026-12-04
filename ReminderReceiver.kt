package com.example.smartreminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "smart_reminders"
        if (Build.VERSION.SDK_INT >= 26)
            manager.createNotificationChannel(NotificationChannel(channelId, "یادآوری‌ها", NotificationManager.IMPORTANCE_HIGH))
        val title = intent.getStringExtra("title") ?: "یادآوری"
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, channelId) else Notification.Builder(context)
        val notification = builder.setContentTitle(title).setContentText("زمان یادآوری فرا رسیده است.")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setAutoCancel(true).build()
        manager.notify(intent.getIntExtra("id", 1), notification)
    }
}
