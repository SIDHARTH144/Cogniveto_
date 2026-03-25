package com.example.cogniveto

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.cogniveto.utils.FocusManager
import java.util.*

class StatsActivity : AppCompatActivity() {

    private lateinit var pointsText: TextView
    private lateinit var totalScreenTimeScoreCard: TextView
    private lateinit var totalScreenTimeStats: TextView
    private lateinit var statsContainer: LinearLayout
    
    private val mainHandler = Handler(Looper.getMainLooper())
    private val refreshRunnable = object : Runnable {
        override fun run() {
            updateUI()
            mainHandler.postDelayed(this, 2000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        FocusManager.init(this)

        pointsText = findViewById(R.id.pointsText)
        totalScreenTimeScoreCard = findViewById(R.id.totalScreenTimeScoreCard)
        totalScreenTimeStats = findViewById(R.id.totalScreenTimeStats)
        statsContainer = findViewById(R.id.statsContainer)

        updateUI()
    }

    override fun onResume() {
        super.onResume()
        mainHandler.post(refreshRunnable)
    }

    override fun onPause() {
        super.onPause()
        mainHandler.removeCallbacks(refreshRunnable)
    }

    private fun updateUI() {
        pointsText.text = FocusManager.getPoints(this).toString()
        
        val dailyUsageMillis = FocusManager.getDailyUsageMillis(this)
        val hours = (dailyUsageMillis / 3600000)
        val minutes = (dailyUsageMillis % 3600000) / 60000
        val seconds = (dailyUsageMillis % 60000) / 1000
        val timeString = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
        
        totalScreenTimeScoreCard.text = "Screen Time: $timeString"
        totalScreenTimeStats.text = "Today's Screen Time: $timeString"
        
        loadStats()
    }

    private fun loadStats() {
        statsContainer.removeAllViews()
        val usageMap = FocusManager.getDetailedUsage(this)
        
        if (usageMap.isEmpty()) {
            val emptyText = TextView(this).apply {
                text = "No app usage recorded yet today."
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
                setPadding(0, 40, 0, 0)
            }
            statsContainer.addView(emptyText)
            return
        }

        // Find max usage for "graph" scaling
        val maxUsage = usageMap.values.maxOrNull() ?: 1L

        usageMap.entries.sortedByDescending { it.value }.forEach { entry ->
            val appName = entry.key.substringAfterLast(".")
            val totalSeconds = entry.value / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 0, 0, 32)
            }

            val labelLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            val nameView = TextView(this).apply {
                text = appName.replaceFirstChar { it.uppercase() }
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                setTextColor(Color.BLACK)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }

            val timeView = TextView(this).apply {
                text = String.format(Locale.getDefault(), "%dm %ds", minutes, seconds)
                setTextColor(Color.parseColor("#1A73E8"))
            }

            labelLayout.addView(nameView)
            labelLayout.addView(timeView)

            // Simple "Bar Graph"
            val barContainer = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(-1, 24).apply { topMargin = 12 }
                background = null // Or a light grey background if desired
            }

            val bar = View(this).apply {
                val widthPercent = (entry.value.toFloat() / maxUsage.toFloat()).coerceIn(0.05f, 1f)
                layoutParams = LinearLayout.LayoutParams(0, 24).apply {
                    weight = widthPercent
                }
                setBackgroundColor(Color.parseColor("#1A73E8"))
            }
            
            val emptySpace = View(this).apply {
                val spacePercent = 1f - (entry.value.toFloat() / maxUsage.toFloat()).coerceIn(0.05f, 1f)
                layoutParams = LinearLayout.LayoutParams(0, 24).apply {
                    weight = if (spacePercent > 0) spacePercent else 0.0001f
                }
            }

            barContainer.addView(bar)
            barContainer.addView(emptySpace)

            itemLayout.addView(labelLayout)
            itemLayout.addView(barContainer)
            statsContainer.addView(itemLayout)
        }
    }
}
