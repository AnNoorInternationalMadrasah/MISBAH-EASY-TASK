package com.misbah.easytask

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject

object ReminderScheduler {
    private const val PREF = "misbah_reminders"
    private const val KEY = "items"

    fun schedule(ctx: Context, taskId: String, title: String, detail: String, time: Long, ringtone: String) {
        cancel(ctx, taskId)
        val now = System.currentTimeMillis()
        val offsets = longArrayOf(
            24 * 60 * 60 * 1000L,
            60 * 60 * 1000L,
            30 * 60 * 1000L,
            10 * 60 * 1000L,
            0L
        )
        val labels = arrayOf(
            "১ দিন আগে",
            "১ ঘণ্টা আগে",
            "৩০ মিনিট আগে",
            "১০ মিনিট আগে",
            "এখনই কাজের সময়"
        )
        val list = JSONArray()
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        for (i in offsets.indices) {
            val trigger = time - offsets[i]
            if (trigger <= now) continue
            val request = ("$taskId-$i").hashCode()
            val intent = Intent(ctx, AlarmReceiver::class.java).apply {
                putExtra("taskId", taskId)
                putExtra("title", title)
                putExtra("detail", detail)
                putExtra("label", labels[i])
                putExtra("ringtone", ringtone)
                putExtra("stage", i)
            }
            val pi = PendingIntent.getBroadcast(
                ctx, request, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleOne(am, trigger, pi)
            list.put(
                JSONObject()
                    .put("request", request)
                    .put("at", trigger)
                    .put("title", title)
                    .put("detail", detail)
                    .put("taskId", taskId)
                    .put("label", labels[i])
                    .put("ringtone", ringtone)
                    .put("stage", i)
            )
        }
        val prefs = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val all = readAll(ctx).put(JSONObject().put("taskId", taskId).put("alarms", list))
        prefs.edit().putString(KEY, all.toString()).apply()
    }

    private fun scheduleOne(am: AlarmManager, trigger: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, trigger, pi)
            }
        } catch (_: SecurityException) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            } else {
                am.set(AlarmManager.RTC_WAKEUP, trigger, pi)
            }
        }
    }

    fun cancel(ctx: Context, taskId: String) {
        val all = readAll(ctx)
        val kept = JSONArray()
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (i in 0 until all.length()) {
            val item = all.optJSONObject(i) ?: continue
            if (item.optString("taskId") == taskId) {
                val alarms = item.optJSONArray("alarms") ?: JSONArray()
                for (j in 0 until alarms.length()) {
                    val req = alarms.optJSONObject(j)?.optInt("request") ?: continue
                    val pi = PendingIntent.getBroadcast(
                        ctx, req, Intent(ctx, AlarmReceiver::class.java),
                        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                    )
                    if (pi != null) am.cancel(pi)
                }
            } else {
                kept.put(item)
            }
        }
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY, kept.toString()).apply()
    }

    fun rescheduleAll(ctx: Context) {
        val all = readAll(ctx)
        val now = System.currentTimeMillis()
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (i in 0 until all.length()) {
            val item = all.optJSONObject(i) ?: continue
            val id = item.optString("taskId")
            val alarms = item.optJSONArray("alarms") ?: JSONArray()
            for (j in 0 until alarms.length()) {
                val a = alarms.optJSONObject(j) ?: continue
                val at = a.optLong("at")
                if (at <= now) continue
                val req = a.optInt("request")
                val intent = Intent(ctx, AlarmReceiver::class.java).apply {
                    putExtra("taskId", id)
                    putExtra("title", a.optString("title"))
                    putExtra("detail", a.optString("detail"))
                    putExtra("label", a.optString("label"))
                    putExtra("ringtone", a.optString("ringtone"))
                    putExtra("stage", a.optInt("stage"))
                }
                val pi = PendingIntent.getBroadcast(
                    ctx, req, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleOne(am, at, pi)
            }
        }
    }

    private fun readAll(ctx: Context): JSONArray {
        val raw = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        return try { JSONArray(raw) } catch (_: Exception) { JSONArray() }
    }
}
