package com.example.adalah.alarm

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val channelId = "case_reminders"
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(channelId, "تنبيهات الجلسات", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "تذكير بمواعيد جلسات القضايا"
                enableVibration(true)
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), null)
            })
        }
        val full = Intent(context, AlarmActivity::class.java).apply {
            putExtras(intent); flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val fullPi = PendingIntent.getActivity(context, intent.getLongExtra("sessionId", 0).toInt(), full, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("تذكير بموعد جلسة")
            .setContentText("لديك جلسة قادمة غداً. افتح التطبيق لمراجعة التفاصيل.")
            .setCategory(Notification.CATEGORY_ALARM).setPriority(Notification.PRIORITY_MAX)
            .setFullScreenIntent(fullPi, true).setAutoCancel(true).build()
        manager.notify(intent.getLongExtra("sessionId", 0).toInt(), notification)
    }
}
