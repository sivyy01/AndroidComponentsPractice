package sivyy.androidcomponentspractice

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import kotlin.concurrent.thread

class SecondDelayService : Service() {

    companion object {
        private const val CHANNEL_ID = "delayed_service_channel"
        private const val NOTIFICATION_ID = 1001
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val useNotification = intent?.getBooleanExtra("use_notification", true) ?: true

        if (useNotification) {
            val notification = buildNotification("SecondDelayService работает 40 секунд")
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
                else 0
            )
            Log.d("SecondDelayService", "Сервис поднят как foreground")
        } else {
            Log.d("SecondDelayService", "Сервис запущен без notification")
        }

        thread(name = "SecondDelayServiceThread") {
            try {
                Log.d("SecondDelayService", "Ждем 40 секунд")
                Thread.sleep(40_000)

                val openIntent = Intent(this, BoundServiceActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }

                Log.d("SecondDelayService", "Пытаюсь открыть BoundServiceActivity")
                startActivity(openIntent)
            } catch (e: Exception) {
                Log.e("SecondDelayService", "Не удалось открыть Activity", e)
            } finally {
                stopSelf(startId)
            }
        }

        return START_NOT_STICKY
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Foreground Service")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Delayed Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}