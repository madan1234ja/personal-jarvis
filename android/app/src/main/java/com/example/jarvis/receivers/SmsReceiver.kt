package com.example.jarvis.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.example.jarvis.network.BrainClient
import com.example.jarvis.network.ChatRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        for (sms in messages) {
            val body = sms.messageBody ?: ""

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val service = BrainClient.getService(context)

                    val response = service.chat(
                        ChatRequest(
                            text = "Analyze this SMS for spam or fraud:\n$body",
                            user_id = "sms"
                        )
                    )

                    Log.i("JarvisSMS", response.response)

                } catch (e: Exception) {
                    Log.e("JarvisSMS", "Brain unreachable", e)
                }
            }
        }
    }
}
