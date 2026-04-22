package sivyy.androidcomponentspractice

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val openContactsButton = findViewById<Button>(R.id.openContactsButton)
        val openBroadcastButton = findViewById<Button>(R.id.openBroadcastButton)
        val openBoundServiceButton = findViewById<Button>(R.id.openBoundServiceButton)
        val openStartServiceDemoButton = findViewById<Button>(R.id.openStartServiceDemoButton)

        openStartServiceDemoButton.setOnClickListener {
            startActivity(Intent(this, StartServiceDemoActivity::class.java))
        }

        openContactsButton.setOnClickListener {
            startActivity(Intent(this, ContactsActivity::class.java))
        }

        openBroadcastButton.setOnClickListener {
            startActivity(Intent(this, BroadcastActivity::class.java))
        }

        openBoundServiceButton.setOnClickListener {
            startActivity(Intent(this, BoundServiceActivity::class.java))
        }

    }
}