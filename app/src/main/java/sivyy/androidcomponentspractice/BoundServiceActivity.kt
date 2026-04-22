package sivyy.androidcomponentspractice

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class BoundServiceActivity : AppCompatActivity() {

    private var serviceMessenger: Messenger? = null
    private var isBound = false



    private val replyMessenger = Messenger(
        object : Handler(android.os.Looper.getMainLooper()) {
            override fun handleMessage(msg: Message) {
                when (msg.what) {
                    SquareService.MSG_SQUARE -> {
                        val result = msg.data.getDouble(SquareService.KEY_RESULT)
                        val resultTextView = findViewById<TextView>(R.id.resultTextView)
                        resultTextView.text = "Результат: $result"
                    }

                    else -> super.handleMessage(msg)
                }
            }
        }
    )

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            serviceMessenger = Messenger(service)
            isBound = true
            Toast.makeText(this@BoundServiceActivity, "Сервис подключен", Toast.LENGTH_SHORT).show()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            serviceMessenger = null
            isBound = false
            Toast.makeText(this@BoundServiceActivity, "Сервис отключен", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bound_service)

        val inputEditText = findViewById<EditText>(R.id.numberEditText)
        val squareButton = findViewById<Button>(R.id.squareButton)
        val backButton = findViewById<Button>(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }
        squareButton.setOnClickListener {
            val inputText = inputEditText.text.toString()

            if (inputText.isBlank()) {
                Toast.makeText(this, "Введите число", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val number = inputText.toDoubleOrNull()
            if (number == null) {
                Toast.makeText(this, "Введите корректное число", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!isBound || serviceMessenger == null) {
                Toast.makeText(this, "Сервис не подключен", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val message = Message.obtain(null, SquareService.MSG_SQUARE)
            message.data = Bundle().apply {
                putDouble(SquareService.KEY_NUMBER, number)
            }
            message.replyTo = replyMessenger

            try {
                serviceMessenger?.send(message)
            } catch (e: Exception) {
                Toast.makeText(this, "Ошибка отправки в сервис", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val intent = Intent(this, SquareService::class.java)
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
    }
}