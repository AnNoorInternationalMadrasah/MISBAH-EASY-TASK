package com.misbah.easytask

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val pickAudioRequest = 4401

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()
        requestNotificationPermission()
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(AppBridge(this), "AndroidApp")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2001)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            val normal = android.app.NotificationChannel("task_reminders", "Task reminders", android.app.NotificationManager.IMPORTANCE_HIGH)
            normal.description = "MISBAH EASY TASK reminders"
            manager.createNotificationChannel(normal)
        }
    }

    inner class AppBridge(private val ctx: Context) {
        @JavascriptInterface fun scheduleTask(taskId: String, title: String, detail: String, timeMillis: Long, ringtone: String) {
            ReminderScheduler.schedule(ctx, taskId, title, detail, timeMillis, ringtone)
        }
        @JavascriptInterface fun cancelTask(taskId: String) { ReminderScheduler.cancel(ctx, taskId) }
        @JavascriptInterface fun chooseRingtone() {
            runOnUiThread {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "audio/*"
                }
                startActivityForResult(intent, pickAudioRequest)
            }
        }
        @JavascriptInterface fun shareInstalledApk() {
            runOnUiThread { shareApk() }
        }
        @JavascriptInterface fun appVersion(): String = "1.0"
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickAudioRequest && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            val safe = JSONObject.quote(uri.toString())
            web.evaluateJavascript("window.onRingtonePicked && window.onRingtonePicked($safe)", null)
        }
    }

    private fun shareApk() {
        try {
            val source = File(applicationInfo.sourceDir)
            val dir = File(cacheDir, "shared").apply { mkdirs() }
            val out = File(dir, "MISBAH_EASY_TASK_v1.0.apk")
            source.inputStream().use { input -> FileOutputStream(out).use { output -> input.copyTo(output) } }
            val uri = FileProvider.getUriForFile(this, "$packageName.provider", out)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "MISBAH EASY TASK")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(send, "Share MISBAH EASY TASK APK"))
        } catch (e: Exception) {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "MISBAH EASY TASK — DEVELOPER WITH 💝 HM Abu Sayed Misbah")
            }
            startActivity(Intent.createChooser(send, "Share app"))
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
