
package com.vijay.jarvis

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.content.pm.PackageManager
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var speech: SpeechRecognizer? = null
    private lateinit var status: TextView
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 30, 30, 30)
            setBackgroundColor(0xFF101820.toInt())
        }

        val title = TextView(this).apply {
            text = "V.P. JARVIS"
            textSize = 32f
            setTextColor(0xFF00E5FF.toInt())
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "Hello! I am JARVIS."
            textSize = 18f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        result = TextView(this).apply {
            text = "Your assistant is ready."
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        val listen = Button(this).apply {
            text = "🎤 TALK TO JARVIS"
            setOnClickListener { startListening() }
        }

        val termux = Button(this).apply {
            text = "OPEN TERMUX"
            setOnClickListener {
                val intent = packageManager
                    .getLaunchIntentForPackage("com.termux")

                if (intent != null) {
                    startActivity(intent)
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Please install Termux first",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(result)
        layout.addView(listen)
        layout.addView(termux)

        setContentView(layout)

        if (checkSelfPermission(
                android.Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(android.Manifest.permission.RECORD_AUDIO),
                100
            )
        }
    }

    override fun onInit(code: Int) {
        if (code == TextToSpeech.SUCCESS) {
            tts?.language = Locale("en", "IN")
            speak("Hello! I am V.P. Jarvis.")
        }
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition unavailable"
            return
        }

        speech?.destroy()
        speech = SpeechRecognizer.createSpeechRecognizer(this)

        speech?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                status.text = "Listening..."
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                status.text = "Processing..."
            }

            override fun onError(error: Int) {
                status.text = "Please try again"
            }

            override fun onResults(data: Bundle?) {
                val words = data?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )

                val command = words?.firstOrNull() ?: ""
                result.text = "You: $command"

                val reply = when {
                    command.contains("hello", true) ->
                        "Hello! How can I help you?"

                    command.contains("your name", true) ->
                        "I am V.P. Jarvis."

                    command.contains("time", true) ->
                        "The time is " +
                        java.text.SimpleDateFormat(
                            "hh:mm a",
                            Locale.getDefault()
                        ).format(java.util.Date())

                    command.contains("open termux", true) -> {
                        packageManager.getLaunchIntentForPackage(
                            "com.termux"
                        )?.let { startActivity(it) }
                        "Opening Termux."
                    }

                    else -> "Sorry, I don't understand that command yet."
                }

                status.text = reply
                speak(reply)
            }

            override fun onPartialResults(data: Bundle?) {}
            override fun onEvent(type: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            "en-IN"
        )

        speech?.startListening(intent)
    }

    private fun speak(message: String) {
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
    }

    override fun onDestroy() {
        speech?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
