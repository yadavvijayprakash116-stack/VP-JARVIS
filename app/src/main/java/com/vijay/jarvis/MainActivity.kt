
package com.vijay.jarvis

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.graphics.*
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Locale
import kotlin.math.*

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var speech: SpeechRecognizer? = null

    private lateinit var status: TextView
    private lateinit var result: TextView
    private lateinit var terminal: TextView
    private lateinit var hud: JarvisHUD

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(16, 12, 16, 12)
            setBackgroundColor(Color.rgb(2, 7, 17))
        }

        val title = TextView(this).apply {
            text = "V.P. JARVIS"
            textSize = 29f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
            typeface = Typeface.create("sans-serif-light", Typeface.BOLD)
        }

        val subtitle = TextView(this).apply {
            text = "ADVANCED PERSONAL AI SYSTEM"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
        }

        hud = JarvisHUD(this)

        status = TextView(this).apply {
            text = "SYSTEM ONLINE"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
            setPadding(5, 8, 5, 8)
        }

        result = TextView(this).apply {
            text = "Hello! I am V.P. JARVIS."
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(8, 8, 8, 8)
        }

        val terminalTitle = TextView(this).apply {
            text = "◈ TERMINAL / SYSTEM OUTPUT"
            textSize = 12f
            setTextColor(Color.CYAN)
            setPadding(8, 8, 8, 4)
        }

        terminal = TextView(this).apply {
            text = "V.P. JARVIS SYSTEM READY\nWaiting for command..."
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(0, 255, 130))
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.rgb(0, 12, 15))
        }

        val listen = Button(this).apply {
            text = "🎤 TALK TO JARVIS"
            setOnClickListener { startListening() }
        }

        val termux = Button(this).apply {
            text = "OPEN TERMUX"
            setOnClickListener { openTermux() }
        }

        root.addView(title)
        root.addView(subtitle)

        root.addView(
            hud,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(status)
        root.addView(result)
        root.addView(terminalTitle)

        root.addView(
            terminal,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                90
            )
        )

        root.addView(
            listen,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52
            )
        )

        root.addView(
            termux,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                48
            )
        )

        setContentView(root)

        if (checkSelfPermission(
                android.Manifest.permission.RECORD_AUDIO
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(android.Manifest.permission.RECORD_AUDIO),
                100
            )
        }
    }

    override fun onInit(code: Int) {
        if (code == TextToSpeech.SUCCESS) {
            val hindi = tts?.setLanguage(Locale("hi", "IN"))
            if (hindi == TextToSpeech.LANG_MISSING_DATA ||
                hindi == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale("en", "IN")
            }
            speak("Hello! I am V.P. Jarvis.")
        }
    }

    private fun startListening() {

        if (checkSelfPermission(
                android.Manifest.permission.RECORD_AUDIO
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(android.Manifest.permission.RECORD_AUDIO),
                100
            )
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition unavailable"
            return
        }

        speech?.destroy()
        speech = SpeechRecognizer.createSpeechRecognizer(this)

        hud.mode = "LISTENING"
        status.text = "LISTENING..."

        speech?.setRecognitionListener(object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
                status.text = "I AM LISTENING"
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {
                hud.level = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                hud.mode = "THINKING"
                status.text = "PROCESSING..."
            }

            override fun onError(error: Int) {
                hud.mode = "IDLE"
                status.text = "SYSTEM ONLINE"
                result.text = "Please try again."
            }

            override fun onResults(data: Bundle?) {

                val words = data?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )

                val command = words?.firstOrNull() ?: ""

                result.text = "YOU: $command"
                terminal.text = "COMMAND RECEIVED:\n$command"

                val reply = when {

                    command.contains("hello", true) ||
                    command.contains("नमस्ते") ||
                    command.contains("हेलो") ->
                        "Hello! How can I help you?"

                    command.contains("your name", true) ||
                    command.contains("नाम") ->
                        "I am V.P. Jarvis."

                    command.contains("time", true) ||
                    command.contains("समय") ->
                        "The time is " +
                        java.text.SimpleDateFormat(
                            "hh:mm a",
                            Locale.getDefault()
                        ).format(java.util.Date())

                    command.contains("open termux", true) ||
                    command.contains("termux kholo", true) ||
                    command.contains("टर्मक्स खोलो") -> {
                        openTermux()
                        "Opening Termux."
                    }

                    command.contains("battery", true) ||
                    command.contains("बैटरी") -> {
                        val battery = android.content.IntentFilter(
                            Intent.ACTION_BATTERY_CHANGED
                        )
                        val info = registerReceiver(null, battery)
                        val level = info?.getIntExtra(
                            android.os.BatteryManager.EXTRA_LEVEL, -1
                        ) ?: -1
                        "Your battery is $level percent."
                    }

                    else ->
                        "I have received your command. Online AI connection is not configured yet."
                }

                status.text = "JARVIS SPEAKING"
                hud.mode = "SPEAKING"
                terminal.append("\n\nRESPONSE:\n$reply")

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
            "hi-IN"
        )

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
            "hi-IN"
        )

        intent.putExtra(
            RecognizerIntent.EXTRA_MAX_RESULTS,
            3
        )

        speech?.startListening(intent)
    }

    private fun openTermux() {
        val app = packageManager.getLaunchIntentForPackage("com.termux")

        if (app != null) {
            startActivity(app)
        } else {
            Toast.makeText(
                this,
                "Please install Termux first",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun speak(message: String) {
        tts?.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "jarvis"
        )
    }

    override fun onDestroy() {
        speech?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

class JarvisHUD(context: android.content.Context) : View(context) {

    var mode = "IDLE"
        set(value) {
            field = value
            invalidate()
        }

    var level = 0f
    private var angle = 0f

    private val cyan = Color.rgb(0, 225, 255)
    private val blue = Color.rgb(0, 90, 255)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.BLACK)

        val cx = width / 2f
        val cy = height / 2f
        val r = min(width, height) * 0.34f

        angle += if (mode == "LISTENING") 5f else 2f

        // Main HUD rings
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = cyan
        paint.alpha = 190

        canvas.drawCircle(cx, cy, r, paint)
        canvas.drawCircle(cx, cy, r * 0.85f, paint)
        canvas.drawCircle(cx, cy, r * 0.65f, paint)
        canvas.drawCircle(cx, cy, r * 0.45f, paint)

        // Rotating arcs
        val rect = RectF(cx-r, cy-r, cx+r, cy+r)

        canvas.save()
        canvas.rotate(angle, cx, cy)

        paint.strokeWidth = 8f
        paint.color = cyan
        canvas.drawArc(rect, 0f, 100f, false, paint)
        canvas.drawArc(rect, 180f, 80f, false, paint)

        canvas.restore()

        // Inner rotating arcs
        val inner = RectF(
            cx-r*0.75f, cy-r*0.75f,
            cx+r*0.75f, cy+r*0.75f
        )

        canvas.save()
        canvas.rotate(-angle*1.5f, cx, cy)
        paint.strokeWidth = 4f
        paint.color = blue
        canvas.drawArc(inner, 40f, 90f, false, paint)
        canvas.drawArc(inner, 220f, 90f, false, paint)
        canvas.restore()

        // Tick marks
        for (i in 0 until 60) {
            val a = Math.toRadians(i * 6.0)
            val r1 = r * 1.06f
            val r2 = if (i % 5 == 0) r * 1.20f else r * 1.12f

            paint.color = cyan
            paint.strokeWidth = if (i % 5 == 0) 3f else 1f

            canvas.drawLine(
                cx + cos(a).toFloat() * r1,
                cy + sin(a).toFloat() * r1,
                cx + cos(a).toFloat() * r2,
                cy + sin(a).toFloat() * r2,
                paint
            )
        }

        // Glowing core
        val pulse = if (mode == "LISTENING") {
            1f + level * 0.20f
        } else {
            1f + sin(angle * 0.05f) * 0.05f
        }

        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(
            cx, cy, r * 0.65f,
            intArrayOf(
                Color.rgb(0, 160, 255),
                Color.rgb(0, 35, 100),
                Color.BLACK
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawCircle(cx, cy, r*0.43f*pulse, paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = cyan
        canvas.drawCircle(cx, cy, r*0.43f*pulse, paint)

        // Core text
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.WHITE
        paint.textSize = r * 0.20f
        paint.typeface = Typeface.DEFAULT_BOLD

        canvas.drawText("JARVIS", cx, cy + 5f, paint)

        paint.textSize = r * 0.09f
        paint.color = cyan

        val label = when (mode) {
            "LISTENING" -> "LISTENING"
            "THINKING" -> "THINKING"
            "SPEAKING" -> "SPEAKING"
            else -> "ONLINE"
        }

        canvas.drawText(label, cx, cy + r*0.25f, paint)

        // Earth hologram
        val ex = width * 0.13f
        val ey = height * 0.20f
        val er = min(width, height) * 0.075f

        paint.color = blue
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawCircle(ex, ey, er, paint)
        canvas.drawOval(
            RectF(ex-er*0.45f, ey-er, ex+er*0.45f, ey+er),
            paint
        )
        canvas.drawOval(
            RectF(ex-er, ey-er*0.40f, ex+er, ey+er*0.40f),
            paint
        )

        // Satellite
        canvas.save()
        canvas.rotate(angle*2f, ex, ey)

        paint.color = cyan
        paint.strokeWidth = 2f
        canvas.drawLine(
            ex-er*1.6f, ey-er*1.4f,
            ex+er*1.6f, ey+er*1.4f, paint
        )

        paint.style = Paint.Style.FILL
        canvas.drawCircle(
            ex+er*1.1f,
            ey-er*1.1f,
            er*0.15f,
            paint
        )

        canvas.restore()

        paint.style = Paint.Style.FILL
        paint.textSize = er*0.38f
        paint.color = cyan
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("EARTH", ex, ey+er*1.8f, paint)

        postInvalidateDelayed(35)
    }
}
