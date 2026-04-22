package sivyy.androidcomponentspractice

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Message
import android.os.Messenger
import android.util.Log
import android.widget.Toast

class SquareService : Service() {

    companion object {
        const val MSG_SQUARE = 1
        const val KEY_NUMBER = "number"
        const val KEY_RESULT = "result"
    }

    private class IncomingHandler : Handler() {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                MSG_SQUARE -> {
                    val data = msg.data
                    val number = data.getDouble(KEY_NUMBER)
                    val result = number * number

                    Log.d("SquareService", "square($number) = $result")

                    val reply = Message.obtain(null, MSG_SQUARE)
                    reply.data = android.os.Bundle().apply {
                        putDouble(KEY_RESULT, result)
                    }

                    try {
                        msg.replyTo?.send(reply)
                    } catch (e: Exception) {
                        Log.e("SquareService", "Ошибка отправки результата", e)
                    }
                }

                else -> super.handleMessage(msg)
            }
        }
    }

    private val messenger = Messenger(IncomingHandler())

    override fun onBind(intent: Intent?): IBinder {
        Log.d("SquareService", "onBind")
        Toast.makeText(this, "SquareService connected", Toast.LENGTH_SHORT).show()
        return messenger.binder
    }
}