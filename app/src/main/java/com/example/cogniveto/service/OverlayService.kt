package com.example.cogniveto.service

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.cogniveto.R

class OverlayService : Service() {

    companion object {
        var level = 1
    }

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showOverlay()
        return START_STICKY
    }

    private fun showOverlay() {
        if (overlayView != null) return

        val inflater = LayoutInflater.from(this)
        overlayView = inflater.inflate(R.layout.overlay_view, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        overlayView?.let { view ->
            val unlockBtn = view.findViewById<Button>(R.id.unlockBtn)
            val goalInput = view.findViewById<EditText>(R.id.goalInput)

            unlockBtn.setOnClickListener {
                if (goalInput.text.isNotEmpty()) {
                    stopSelf()
                } else {
                    Toast.makeText(this, "Please enter your goal to unlock", Toast.LENGTH_SHORT).show()
                }
            }

            windowManager.addView(view, params)
            applyIntervention(view)
        }
    }

    private fun applyIntervention(view: View) {
        when (level) {
            1 -> delayTouches(view)
            2 -> {
                // Add more logic for level 2 if needed
            }
            3 -> {
                // Full lock - handled by default in showOverlay (unlockBtn is visible)
            }
        }
    }

    private fun delayTouches(view: View) {
        view.setOnTouchListener { _, _ ->
            try {
                Thread.sleep(200)
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
            false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayView?.let {
            windowManager.removeView(it)
            overlayView = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
