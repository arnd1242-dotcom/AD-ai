
package com.adai.assistant

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*
import android.graphics.Color
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var input: EditText
    private lateinit var output: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(30, 40, 30, 30)
        layout.setBackgroundColor(Color.rgb(10, 15, 30))

        val title = TextView(this)
        title.text = "AD AI"
        title.textSize = 34f
        title.setTextColor(Color.CYAN)
        title.gravity = 17

        val subtitle = TextView(this)
        subtitle.text = "Your Personal AI Assistant"
        subtitle.textSize = 16f
        subtitle.setTextColor(Color.WHITE)
        subtitle.gravity = 17

        input = EditText(this)
        input.hint = "Ask AD AI anything..."
        input.setTextColor(Color.WHITE)
        input.setHintTextColor(Color.LTGRAY)

        output = TextView(this)
        output.text = "Hello! I am AD AI. How can I help you?"
        output.textSize = 18f
        output.setTextColor(Color.WHITE)

        val speakButton = Button(this)
        speakButton.text = "🎤 Speak"

        speakButton.setOnClickListener {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                "hi-IN"
            )

            try {
                startActivityForResult(intent, 100)
            } catch (e: Exception) {
                output.text = "Voice recognition unavailable"
            }
        }

        val sendButton = Button(this)
        sendButton.text = "Send"

        sendButton.setOnClickListener {
            val message = input.text.toString().trim()

            if (message.isNotEmpty()) {
                output.text = "You: $message"
                tts.speak(
                    "Hello! I am AD AI",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "ADAI"
                )
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(input)
        layout.addView(speakButton)
        layout.addView(sendButton)
        layout.addView(output)

        setContentView(layout)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("en", "IN")
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            if (!result.isNullOrEmpty()) {
                input.setText(result[0])
            }
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
