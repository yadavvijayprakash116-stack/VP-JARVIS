package com.vijay.jarvis

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var output: TextView
    private lateinit var commandBox: EditText
    private lateinit var tts: TextToSpeech
    private val termuxPackage = "com.termux"
    private val runPermission = "com.termux.permission.RUN_COMMAND"
    private val speechRequest = 101
    private val dangerous = Regex(
        """(?i)(rm\s+-rf|mkfs|dd\s+if=|fdisk|parted|wipefs|:(){:|shutdown|reboot|su\b|chmod\s+-R\s+777|curl.+\|\s*(sh|bash)|wget.+\|\s*(sh|bash))"""
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUi()
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
        }
        show("नमस्ते! मैं V.P. JARVIS हूँ। बोलिए या Command लिखिए।")
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(0xFF071321.toInt())
        }
        val title = TextView(this).apply {
            text = "V.P. JARVIS"
            textSize = 30f
            setTextColor(0xFF42BFFF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "PERSONAL VOICE • LINUX • PYTHON"
            textSize = 12f
            setTextColor(0xFFB5C8D8.toInt())
            gravity = Gravity.CENTER
        }
        commandBox = EditText(this).apply {
            hint = "Command likhein… jaise python --version"
            setHintTextColor(0xFF8CA3B8.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
            setSingleLine(false)
            minLines = 2
        }
        val voice = makeButton("🎙  VOICE COMMAND") { listen() }
        val run = makeButton("▶  RUN IN TERMUX") { handleCommand(commandBox.text.toString()) }
        val openTermux = makeButton("OPEN TERMUX") { launchTermux() }
        output = TextView(this).apply {
            textSize = 15f
            setTextColor(0xFFE5F1FA.toInt())
            setPadding(8, 18, 8, 8)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(commandBox, LinearLayout.LayoutParams(-1, 120).apply { topMargin = 28 })
        root.addView(voice, LinearLayout.LayoutParams(-1, 54).apply { topMargin = 12 })
        root.addView(run, LinearLayout.LayoutParams(-1, 54).apply { topMargin = 10 })
        root.addView(openTermux, LinearLayout.LayoutParams(-1, 54).apply { topMargin = 10 })
        root.addView(output, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 18 })
        setContentView(root)
    }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply { text = label; setOnClickListener { action() } }

    private fun listen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS ko command boliye")
        }
        try { startActivityForResult(intent, speechRequest) }
        catch (_: ActivityNotFoundException) { show("इस फोन में Speech Recognition उपलब्ध नहीं है।") }
    }

    @Deprecated("Legacy activity result API for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == speechRequest && resultCode == RESULT_OK) {
            val spoken = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            commandBox.setText(spoken)
            handleCommand(spoken)
        }
    }

    private fun handleCommand(raw: String) {
        val command = raw.trim()
        if (command.isBlank()) { show("पहले कोई command बोलें या लिखें।"); return }

        // Simple natural-language shortcuts
        val normalized = command.lowercase(Locale.ROOT)
        if (normalized.contains("termux kholo") || normalized.contains("open termux") ||
            normalized.contains("टर्मक्स खोलो") || normalized.contains("termux खोलो")) {
            launchTermux(); return
        }
        if (normalized.contains("python chalao") || normalized.contains("python चलाओ")) {
            executeTermux("python --version"); return
        }
        if (normalized.contains("linux chalao") || normalized.contains("linux चलाओ")) {
            executeTermux("uname -a"); return
        }

        if (dangerous.containsMatchIn(command)) {
            AlertDialog.Builder(this)
                .setTitle("खतरनाक Command")
                .setMessage("यह command डेटा या फोन को नुकसान पहुँचा सकती है:\n\n$command\n\nक्या आप सच में इसे Termux में चलाना चाहते हैं?")
                .setNegativeButton("रद्द करें", null)
                .setPositiveButton("चलाएँ") { _, _ -> executeTermux(command) }
                .show()
        } else {
            executeTermux(command)
        }
    }

    private fun executeTermux(command: String) {
        if (!packageInstalled(termuxPackage)) {
            show("पहले Termux install करें। फिर Termux खोलकर allow-external-apps को true करें।")
            return
        }
        if (checkSelfPermission(runPermission) != PackageManager.PERMISSION_GRANTED) {
            show("Termux RUN_COMMAND permission नहीं मिली। Termux settings और setup निर्देश देखें।")
            return
        }
        val intent = Intent("com.termux.RUN_COMMAND").apply {
            setClassName(termuxPackage, "com.termux.app.RunCommandService")
            putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash")
            putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("-lc", command))
            putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home")
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)
        }
        try {
            startService(intent)
            show("Termux को command भेजी गई:\n$command\n\nOutput देखने के लिए Termux खोलें।")
            speak("Command Termux को भेज दी गई।")
        } catch (e: Exception) {
            show("Command नहीं चल पाई: ${e.message}\nTermux configuration जाँचें।")
        }
    }

    private fun launchTermux() {
        val launch = packageManager.getLaunchIntentForPackage(termuxPackage)
        if (launch == null) show("Termux install नहीं है।")
        else startActivity(launch)
    }

    private fun packageInstalled(pkg: String): Boolean =
        try { packageManager.getPackageInfo(pkg, 0); true } catch (_: Exception) { false }

    private fun show(message: String) { output.text = message }
    private fun speak(message: String) {
        if (::tts.isInitialized) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts.language = Locale("hi", "IN")
    }
    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
