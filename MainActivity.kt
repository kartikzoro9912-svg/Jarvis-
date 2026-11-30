package com.example.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var reply: TextView
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private val requestAudio = 41

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildInterface()
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
        }
        status.text = "SYSTEM ONLINE • HINDI + ENGLISH"
        reply.text = "Hello! I am JARVIS. Tap the microphone and speak."
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 44, 28, 28)
            setBackgroundColor(0xFF05070D.toInt())
        }
        fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(8, 12, 8, 12)
            }

        root.addView(label("J.A.R.V.I.S", 30f, 0xFFFFB547.toInt(), true))
        status = label("INITIALIZING...", 12f, 0xFF77DDFB.toInt())
        root.addView(status)
        val orb = label("◉", 112f, 0xFFFFB547.toInt(), true)
        root.addView(orb)
        root.addView(label("PERSONAL AI ASSISTANT", 13f, 0xFFB8C5D8.toInt()))
        transcript = label("You: —", 16f, 0xFFFFFFFF.toInt())
        root.addView(transcript)
        reply = label("JARVIS: Ready.", 17f, 0xFFFFD38A.toInt())
        root.addView(reply)
        val mic = Button(this).apply {
            text = "🎙  TALK TO JARVIS"
            textSize = 17f
            setOnClickListener { startListening() }
        }
        root.addView(mic, LinearLayout.LayoutParams(-1, 60).apply { topMargin = 24 })
        val settings = Button(this).apply {
            text = "OPEN PHONE SETTINGS"
            setOnClickListener {
                try { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }
                catch (_: Exception) { say("I could not open settings.") }
            }
        }
        root.addView(settings, LinearLayout.LayoutParams(-1, 52).apply { topMargin = 12 })
        root.addView(label("Prototype • Commands run on your device with Android permission.", 11f, 0xFF8390A5.toInt()))
        setContentView(root)
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            say("Speech recognition is not available on this phone.")
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
            return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.text = "LISTENING..." }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { status.text = "PROCESSING..." }
            override fun onError(error: Int) {
                status.text = "READY"
                reply.text = "JARVIS: I didn't catch that. Please try again."
            }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = words?.firstOrNull().orEmpty()
                transcript.text = "You: $spoken"
                handleCommand(spoken)
                status.text = "SYSTEM ONLINE • HINDI + ENGLISH"
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak Hindi or English")
        }
        speechRecognizer?.startListening(intent)
    }

    private fun handleCommand(raw: String) {
        val s = raw.lowercase(Locale.ROOT)
        when {
            s.contains("time") || s.contains("समय") || s.contains("बजे") -> {
                val now = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                say("The time is $now. समय $now है।")
            }
            s.contains("open youtube") || s.contains("यूट्यूब") -> launch("com.google.android.youtube", "Opening YouTube.")
            s.contains("open whatsapp") || s.contains("व्हाट्सएप") -> launch("com.whatsapp", "Opening WhatsApp.")
            s.contains("open camera") || s.contains("कैमरा") -> {
                try { startActivity(Intent("android.media.action.IMAGE_CAPTURE")); say("Opening camera.") }
                catch (_: Exception) { say("Camera app could not be opened.") }
            }
            s.contains("settings") || s.contains("सेटिंग") -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)); say("Opening settings.")
            }
            s.contains("search") || s.contains("खोज") || s.contains("google") -> {
                val query = raw.replace(Regex("(?i)search|google|खोज"), "").trim()
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query))))
                say("Searching the web.")
            }
            s.contains("hello") || s.contains("नमस्ते") || s.contains("हेलो") -> say("Hello! कैसे मदद करूँ?")
            else -> say("I heard: $raw. अभी मेरे पास basic phone commands हैं। AI chat जोड़ने के लिए secure API backend configure करना होगा.")
        }
    }

    private fun launch(packageName: String, message: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) { startActivity(intent); say(message) }
        else say("That app is not installed.")
    }

    private fun say(message: String) {
        reply.text = "JARVIS: $message"
        val lang = if (message.any { it in '\u0900'..'\u097F' }) Locale("hi", "IN") else Locale("en", "IN")
        tts?.language = lang
        tts?.setSpeechRate(0.88f)
        tts?.setPitch(0.82f)
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts?.language = Locale("en", "IN")
            tts?.setSpeechRate(0.88f)
            tts?.setPitch(0.82f)
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
