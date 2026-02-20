package com.example.jarvis

import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.jarvis.network.BrainClient
import com.example.jarvis.network.ChatRequest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        val input = EditText(this).apply {
            hint = "Type your message to Jarvis"
        }

        val sendBtn = Button(this).apply {
            text = "Send"
        }

        val output = TextView(this).apply {
            text = "Jarvis ready ✅\n"
            textSize = 16f
        }

        layout.addView(input)
        layout.addView(sendBtn)
        layout.addView(output)

        setContentView(layout)

        sendBtn.setOnClickListener {
            val userText = input.text.toString().trim()
            if (userText.isEmpty()) return@setOnClickListener
            input.setText("")
            sendToBrain(userText, output)
        }
    }

    private fun sendToBrain(text: String, output: TextView) {
        output.text = "You: $text\n\nJarvis:\n⏳ thinking...\n"

        lifecycleScope.launch {
            try {
                val service = BrainClient.getService(this@MainActivity)

                val response = service.chat(
                    ChatRequest(
                        text = text,
                        user_id = "android"
                    )
                )

                output.text = "You: $text\n\nJarvis:\n${response.response}"

            } catch (e: Exception) {
                output.text = "❌ Error talking to brain\n${e.message}"
            }
        }
    }
}