package com.example.cogniveto

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cogniveto.utils.FocusManager

class DashboardActivity : AppCompatActivity() {

    private lateinit var intentionsListText: TextView
    private lateinit var screenTimeText: TextView
    private lateinit var usageLimitStatus: TextView

    private val mainHandler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            updateScreenTime()
            mainHandler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        FocusManager.init(this)

        screenTimeText = findViewById(R.id.screenTimeText)
        usageLimitStatus = findViewById(R.id.usageLimitStatus)
        val thresholdInput = findViewById<EditText>(R.id.thresholdInput)
        val saveBtn = findViewById<Button>(R.id.saveBtn)
        
        val usageLimitInput = findViewById<EditText>(R.id.usageLimitInput)
        val saveLimitBtn = findViewById<Button>(R.id.saveLimitBtn)
        
        intentionsListText = findViewById(R.id.intentionsList)

        // Load current values
        thresholdInput.setText(FocusManager.scrollThresholdSeconds.toString())
        usageLimitInput.setText(FocusManager.appUsageLimitSeconds.toString())

        // Save Mindful Scrolling Sensitivity
        saveBtn.setOnClickListener {
            val input = thresholdInput.text.toString()
            if (input.isNotEmpty()) {
                val seconds = input.toInt()
                FocusManager.saveScrollThreshold(this, seconds)
                Toast.makeText(this, "Sensitivity updated: $seconds", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Save App Usage Timer
        saveLimitBtn.setOnClickListener {
            val input = usageLimitInput.text.toString()
            if (input.isNotEmpty()) {
                val seconds = input.toInt()
                FocusManager.saveAppUsageLimit(this, seconds)
                updateScreenTime()
                Toast.makeText(this, "Usage limit set: $seconds seconds", Toast.LENGTH_SHORT).show()
            }
        }
        
        loadIntentions()
    }

    override fun onResume() {
        super.onResume()
        loadIntentions()
        mainHandler.post(updateRunnable)
    }

    override fun onPause() {
        super.onPause()
        mainHandler.removeCallbacks(updateRunnable)
    }

    private fun updateScreenTime() {
        val dailyUsageMillis = FocusManager.getDailyUsageMillis(this)
        val limitSeconds = FocusManager.appUsageLimitSeconds

        val hours = (dailyUsageMillis / 3600000)
        val minutes = (dailyUsageMillis % 3600000) / 60000
        val seconds = (dailyUsageMillis % 60000) / 1000

        screenTimeText.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)

        val limitHours = limitSeconds / 3600
        val limitMinutes = (limitSeconds % 3600) / 60
        val limitSecs = limitSeconds % 60

        usageLimitStatus.text = if (limitSeconds > 3600) {
            String.format("Limit: %02d:%02d:%02d", limitHours, limitMinutes, limitSecs)
        } else {
            String.format("Limit: %02d:%02d", limitMinutes, limitSecs)
        }
    }

    private fun loadIntentions() {
        val intentions = FocusManager.getIntentions(this)
        if (intentions.isNotEmpty()) {
            val formattedText = intentions.joinToString("\n\n")
            intentionsListText.text = formattedText
        } else {
            intentionsListText.text = "No intentions recorded yet today."
        }
    }
}
