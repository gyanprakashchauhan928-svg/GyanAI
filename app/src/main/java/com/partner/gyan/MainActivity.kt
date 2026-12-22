package com.partner.gyan

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val l = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 80, 50, 50)
        }
        l.addView(TextView(this).apply { text = "🧸 Apna GYAN AI"; textSize = 30f })
        l.addView(TextView(this).apply {
            text = "1. Mic permission do\n2. Doll permission do\n3. Accessibility me Gyan ON karo\n4. Gyan Start dabao"
            textSize = 17f
        })
        fun btn(t: String, f: () -> Unit) {
            l.addView(Button(this).apply { text = t; setOnClickListener { f() } })
        }
        btn("1. Mic Permission Do") {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }
        btn("2. Doll Permission Do") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        btn("3. Accessibility ON Karo") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        btn("4. GYAN START KARO") {
            startForegroundService(Intent(this, VoiceService::class.java))
            Toast.makeText(this, "Gyan chalu ho gaya", Toast.LENGTH_LONG).show()
        }
        btn("Gyan Band Karo") {
            stopService(Intent(this, VoiceService::class.java))
        }
        setContentView(l)
    }
}
