package sivyy.androidcomponentspractice

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class StartServiceDemoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_start_service_demo)

        findViewById<Button>(R.id.backButton).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.startWithNotificationButton).setOnClickListener {
            val intent = Intent(this, FirstDelayService::class.java).apply {
                putExtra("use_notification", true)
            }
            startService(intent)
        }

        findViewById<Button>(R.id.startWithoutNotificationButton).setOnClickListener {
            val intent = Intent(this, FirstDelayService::class.java).apply {
                putExtra("use_notification", false)
            }
            startService(intent)
        }
    }
}