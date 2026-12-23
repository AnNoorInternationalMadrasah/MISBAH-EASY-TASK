package com.misbah.easytask

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "MISBAH EASY TASK"
        val detail = intent.getStringExtra("detail") ?: ""
        val label = intent.getStringExtra("label") ?: "কাজের রিমাইন্ডার"
        val ringtone = intent.getStringExtra("ringtone") ?: ""
        val stage = intent.getIntExtra("stage", 0)
        val id = (intent.getStringExtra("taskId") ?: title).hashCode() + stage

        val open = PendingIntent.getActivity(
            context, id, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, "task_reminders")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("$label: $title")
            .setContentText(detail.ifBlank { "নির্ধারিত কাজের সময় ঘনিয়ে এসেছে" })
            .setStyle(NotificationCompat.BigTextStyle().bigText("$label\n$title\n$detail"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(open)

        if (stage >= 3 && ringtone.isNotBlank()) {
            try {
                val uri = Uri.parse(ringtone)
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                    builder.setSound(uri)
                }
                val r = RingtoneManager.getRingtone(context, uri)
                r?.play()
            } catch (_: Exception) {
                builder.setDefaults(Notification.DEFAULT_SOUND)
            }
        } else {
            builder.setDefaults(Notification.DEFAULT_SOUND)
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(id, builder.build())
    }
}
