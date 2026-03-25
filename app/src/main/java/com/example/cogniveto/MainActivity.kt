package com.example.cogniveto

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val overlayBtn = findViewById<Button>(R.id.overlayBtn)
        val accessibilityBtn = findViewById<Button>(R.id.accessibilityBtn)
        val startBtn = findViewById<Button>(R.id.startBtn)
        val statsBtn = findViewById<Button>(R.id.statsBtn)

        overlayBtn.setOnClickListener {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        accessibilityBtn.setOnClickListener {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
        }

        startBtn.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
        }

        statsBtn.setOnClickListener {
            startActivity(Intent(this, StatsActivity::class.java))
        }
    }
}
