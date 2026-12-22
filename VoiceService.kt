package com.partner.gyan

import android.app.*
import android.content.*
import android.graphics.PixelFormat
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.*
import android.speech.*
import android.speech.tts.TextToSpeech
import android.view.*
import android.widget.TextView
import java.util.*

class VoiceService : Service(), TextToSpeech.OnInitListener {
    private lateinit var sr: SpeechRecognizer
    private lateinit var tts: TextToSpeech
    private var doll: TextView? = null
    private var torch = false
    override fun onBind(i: Intent?) = null

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this, this)
        val ch = NotificationChannel("g", "Gyan", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        startForeground(1, Notification.Builder(this, "g")
            .setContentTitle("Gyan sun raha hai")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now).build())
        showDoll()
        listen()
    }

    fun showDoll() {
        if (!android.provider.Settings.canDrawOverlays(this)) return
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        doll = TextView(this).apply {
            text = "🧸\nGyan"; textSize = 18f
            setPadding(24, 16, 24, 16)
            setBackgroundColor(0xCC000000.toInt())
            setTextColor(0xFFFFFFFF.toInt())
        }
        val p = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 20; y = 180 }
        wm.addView(doll, p)
    }

    fun listen() {
        sr = SpeechRecognizer.createSpeechRecognizer(this)
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onResults(b: Bundle?) {
                val t = b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()?.lowercase() ?: ""
                doll?.text = "🧸\n$t"
                command(t)
                Handler(Looper.getMainLooper()).postDelayed({ listen() }, 1200)
            }
            override fun onError(e: Int) {
                Handler(Looper.getMainLooper()).postDelayed({ try { listen() } catch (_: Exception) {} }, 1000)
            }
            override fun onReadyForSpeech(p: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(r: Float) {}
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(p: Bundle?) {}
            override fun onEvent(t: Int, p: Bundle?) {}
        })
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
        }
        sr.startListening(i)
    }

    fun say(s: String) {
        doll?.text = "🧸\n$s"
        tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "g")
    }

    fun openApp(pkg: String, name: String) {
        val i = packageManager.getLaunchIntentForPackage(pkg)
        if (i != null) {
            say("$name khol rahi hu")
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(i)
        } else say("$name nahi mila")
    }

    fun command(q: String) {
        val a = GyanAccessibility.instance
        when {
            "youtube" in q -> openApp("com.google.android.youtube", "YouTube")
            "whatsapp" in q -> openApp("com.whatsapp", "WhatsApp")
            "instagram" in q -> openApp("com.instagram.android", "Instagram")
            "chrome" in q -> openApp("com.android.chrome", "Chrome")
            "lock" in q -> {
                say("Phone lock kar rahi hu")
                Handler(Looper.getMainLooper()).postDelayed({ a?.lock() }, 900)
            }
            "peeche" in q || "back" in q -> { say("Peeche ja rahi hu"); a?.back() }
            "ghar" in q || "home" in q -> { say("Home ja rahi hu"); a?.home() }
            "neeche" in q || "scroll" in q -> a?.swipe(true)
            "upar" in q -> a?.swipe(false)
            "screenshot" in q -> { say("Screenshot le liya"); a?.screenshot() }
            "torch" in q -> {
                torch = !torch
                try {
                    val cm = getSystemService(CAMERA_SERVICE) as CameraManager
                    cm.setTorchMode(cm.cameraIdList[0], torch)
                    say(if (torch) "Torch on" else "Torch off")
                } catch (e: Exception) { say("Torch nahi chala") }
            }
            "volume" in q -> {
                val am = getSystemService(AUDIO_SERVICE) as AudioManager
                am.adjustVolume(
                    if ("kam" in q) AudioManager.ADJUST_LOWER else AudioManager.ADJUST_RAISE,
                    AudioManager.FLAG_SHOW_UI
                )
                say("Volume kar diya")
            }
            "time" in q || "samay" in q ->
                say("Abhi time hai " + java.text.SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date()))
            "hello" in q || "gyan" in q -> say("Haan Gyan, bolo kya kaam hai")
            else -> say("Ye samajh nahi aaya, phir se bolo")
        }
    }

    override fun onInit(s: Int) {
        tts.language = Locale("hi", "IN")
        say("Hello Gyan, main aa gayi. Bolo kya kaam hai")
    }

    override fun onDestroy() {
        try { sr.destroy() } catch (_: Exception) {}
        try { (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(doll) } catch (_: Exception) {}
        super.onDestroy()
    }
}
