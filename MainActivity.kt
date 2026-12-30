package com.krish.maya

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Neon = Color(0xFF52F7D4)
private val Muted = Color(0xFF8AA6A2)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private var voiceReady = false
    private var listening by mutableStateOf(false)
    private var transcript by mutableStateOf("Tap the button and say: MAYA, what time is it?")
    private var reply by mutableStateOf("I’m online and ready when you are.")

    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startListening() else reply = "Microphone permission is needed for voice input."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        if (SpeechRecognizer.isRecognitionAvailable(this)) recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        setContent { MayaScreen(transcript, reply, listening, ::onMicTap) }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            voiceReady = true
            tts?.language = Locale("en", "IN")
            // Prefer a female voice if the installed speech engine offers one.
            tts?.voices?.firstOrNull { it.locale.language == "en" && (it.name.contains("female", true) || it.name.contains("woman", true)) }?.let { tts?.voice = it }
        }
    }

    private fun onMicTap() {
        if (listening) { recognizer?.stopListening(); listening = false; return }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startListening()
        else micPermission.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun startListening() {
        val sr = recognizer ?: run { reply = "Speech recognition is not available on this device."; return }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { listening = true; reply = "Listening…" }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false }
            override fun onError(error: Int) { listening = false; reply = "I didn’t catch that. Tap and try again." }
            override fun onResults(results: Bundle?) {
                listening = false
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                transcript = words
                handleCommand(words)
            }
            override fun onPartialResults(partialResults: Bundle?) {
                transcript = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: transcript
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        sr.startListening(intent)
    }

    private fun speak(text: String) { if (voiceReady) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "maya_reply") }

    private fun handleCommand(raw: String) {
        val q = raw.lowercase(Locale.ROOT)
        val answer = when {
            "time" in q -> "The time is ${SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())}."
            "date" in q || "today" in q -> "Today is ${SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())}."
            "open settings" in q || "phone settings" in q -> { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)); "Opening phone settings." }
            "open camera" in q || "camera kholo" in q -> { launchPackage("com.android.camera"); "Trying to open the camera." }
            "hello" in q || "hi maya" in q || q.trim() == "maya" -> "Hello. I’m MAYA. Tell me what you need."
            else -> "I heard: $raw. Offline command mode is active. Connect the online AI service to enable open-ended answers."
        }
        reply = answer
        speak(answer)
    }

    private fun launchPackage(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) startActivity(launch) else reply = "The camera app could not be found with the default package name."
    }

    override fun onDestroy() {
        recognizer?.destroy(); tts?.stop(); tts?.shutdown(); super.onDestroy()
    }
}

@Composable
private fun MayaScreen(transcript: String, reply: String, listening: Boolean, onMicTap: () -> Unit) {
    val bg = Color(0xFF050B12)
    MaterialTheme(colorScheme = darkColorScheme(background = bg, surface = Color(0xFF0B1720), primary = Neon)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0B1C27), bg, Color(0xFF020509)))).padding(22.dp)) {
            Column(Modifier.fillMaxWidth().align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(26.dp))
                Text("M A Y A", color = Neon, fontSize = 29.sp, fontWeight = FontWeight.Bold, letterSpacing = 7.sp)
                Text("PERSONAL AI SYSTEM  //  HYBRID MODE", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(42.dp))
                Box(Modifier.size(210.dp).border(1.dp, Neon.copy(alpha = .45f), CircleShape).padding(13.dp).border(1.dp, Neon.copy(alpha = .2f), CircleShape), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(150.dp).background(Brush.radialGradient(listOf(Neon.copy(alpha = .22f), Color(0xFF102A35), Color.Transparent)), CircleShape), contentAlignment = Alignment.Center) {
                        Text(if (listening) "◉" else "M", color = Neon, fontSize = 64.sp, fontWeight = FontWeight.Light)
                    }
                }
                Spacer(Modifier.height(22.dp))
                Text(if (listening) "LISTENING" else "SYSTEM READY", color = Neon, fontSize = 12.sp, letterSpacing = 3.sp)
                Spacer(Modifier.height(28.dp))
                InfoPanel("YOU SAID", transcript)
                Spacer(Modifier.height(12.dp))
                InfoPanel("MAYA", reply)
                Spacer(Modifier.height(28.dp))
                Button(onClick = onMicTap, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Color(0xFF03110F)), modifier = Modifier.height(56.dp).fillMaxWidth(.78f)) {
                    Text(if (listening) "STOP LISTENING" else "TALK TO MAYA", fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                }
                Spacer(Modifier.height(14.dp))
                Text("OFFLINE COMMANDS READY  •  ONLINE AI: NOT CONNECTED", color = Muted, fontSize = 9.sp, textAlign = TextAlign.Center, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun InfoPanel(label: String, value: String) {
    Column(Modifier.fillMaxWidth().background(Color(0xFF0A151D).copy(alpha = .9f), RoundedCornerShape(14.dp)).border(1.dp, Neon.copy(alpha = .12f), RoundedCornerShape(14.dp)).padding(15.dp)) {
        Text(label, color = Neon, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(7.dp))
        Text(value, color = Color(0xFFD9E8E5), fontSize = 14.sp, lineHeight = 20.sp)
    }
}
