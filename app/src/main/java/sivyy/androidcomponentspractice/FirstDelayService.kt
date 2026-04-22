package sivyy.androidcomponentspractice

import android.content.Intent
import android.app.Service
import android.os.IBinder
import android.util.Log
import kotlin.concurrent.thread

class FirstDelayService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val useNotification = intent?.getBooleanExtra("use_notification", true) ?: true

        thread(name = "FirstDelayServiceThread") {
            Log.d("FirstDelayService", "Старт первого сервиса, ждем 5 секунд")
            Thread.sleep(5_000)

            val secondIntent = Intent(this, SecondDelayService::class.java).apply {
                putExtra("use_notification", useNotification)
            }

            if (useNotification) {
                startForegroundService(secondIntent)
            } else {
                startService(secondIntent)
            }

            Log.d("FirstDelayService", "Запущен второй сервис")
            stopSelf(startId)
        }

        return START_NOT_STICKY
    }
}