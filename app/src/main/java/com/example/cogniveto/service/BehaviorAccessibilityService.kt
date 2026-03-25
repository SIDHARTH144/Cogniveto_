package com.example.cogniveto.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.example.cogniveto.utils.FocusManager

/**
 * Highly Efficient Accessibility Service that monitors scrolling behavior and total app usage.
 * Triggers mindful check-ins or a hard exit when limits are reached.
 */
class BehaviorAccessibilityService : AccessibilityService() {

    private val eventTimestamps = mutableListOf<Long>()
    private val TIME_WINDOW_MS = 15000L 
    private val DEBOUNCE_MS = 300L 
    private val SCROLL_THRESHOLD = 7 // Hardcoded threshold
    
    private var lastEventTime = 0L
    private var activePackage: String? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val TAG = "CognivetoService"

    private var currentInterventionOverlay: View? = null
    
    // Timer state for high accuracy
    private var lastCheckMillis = 0L
    private val timerHandler = Handler(Looper.getMainLooper())
    private var isTimeLimitOverlayShowing = false

    private val timeChecker = object : Runnable {
        override fun run() {
            if (activePackage != null && FocusManager.targetPackages.contains(activePackage)) {
                val currentMillis = System.currentTimeMillis()
                if (lastCheckMillis > 0) {
                    val elapsedMillis = currentMillis - lastCheckMillis
                    if (elapsedMillis > 0) {
                        FocusManager.addUsageMillis(this@BehaviorAccessibilityService, activePackage!!, elapsedMillis)
                        lastCheckMillis = currentMillis
                        checkAppUsageLimit()
                    }
                } else {
                    lastCheckMillis = currentMillis
                }
            } else {
                lastCheckMillis = 0
            }
            timerHandler.postDelayed(this, 500)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        FocusManager.init(this)
        showSleekToast("Cogniveto Active 🛡️")
        timerHandler.post(timeChecker)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val e = event ?: return
        val currentPackage = e.packageName?.toString() ?: ""

        if (currentPackage == packageName || isKeyboardPackage(currentPackage)) {
            return
        }

        if (currentPackage.isNotEmpty() && currentPackage != activePackage) {
            handlePackageChange(currentPackage)
        }

        if (!FocusManager.targetPackages.contains(currentPackage)) {
            return
        }

        val eventType = e.eventType
        val isScroll = eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED
        val isContentChanged = eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        
        if (isScroll || (isContentChanged && e.source?.isScrollable == true)) {
            val currentTime = System.currentTimeMillis()
            
            if (currentTime - lastEventTime > DEBOUNCE_MS) {
                lastEventTime = currentTime
                eventTimestamps.add(currentTime)
                eventTimestamps.removeAll { it < currentTime - TIME_WINDOW_MS }

                if (eventTimestamps.size >= SCROLL_THRESHOLD && currentInterventionOverlay == null && !isTimeLimitOverlayShowing) {
                    showMindfulIntervention()
                    eventTimestamps.clear()
                }
            }
        }
    }

    private fun checkAppUsageLimit() {
        if (isTimeLimitOverlayShowing) return

        val limitMillis = FocusManager.appUsageLimitSeconds * 1000L
        val dailyUsageMillis = FocusManager.getDailyUsageMillis(this)

        if (dailyUsageMillis >= limitMillis && limitMillis > 0) {
            mainHandler.post {
                removeInterventionOverlay()
                showTimeLimitIntervention()
            }
        }
    }

    private fun handlePackageChange(newPackage: String) {
        val isTarget = FocusManager.targetPackages.contains(newPackage)
        val stayPackages = listOf("com.android.systemui", "launcher", "android")
        val isStay = stayPackages.any { newPackage.contains(it) } || isKeyboardPackage(newPackage)

        if (!isTarget && !isStay) {
            removeInterventionOverlay()
            isTimeLimitOverlayShowing = false
        }
        
        if (isTarget && newPackage != activePackage) {
            lastCheckMillis = System.currentTimeMillis()
        }
        
        activePackage = newPackage
        eventTimestamps.clear()
    }

    private fun isKeyboardPackage(pkg: String): Boolean {
        val p = pkg.lowercase()
        return p.contains("inputmethod") || p.contains("keyboard") || p.contains("honeyboard") || p.contains("gboard")
    }

    private fun showSleekToast(message: String) {
        mainHandler.post {
            val windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
            val textView = TextView(this).apply {
                text = message
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#EE212121"))
                    cornerRadius = 80f
                }
                setTextColor(Color.WHITE)
                setPadding(40, 20, 40, 20)
                textSize = 14f
                gravity = Gravity.CENTER
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = 120
                windowAnimations = android.R.style.Animation_Toast
            }
            try {
                windowManager.addView(textView, params)
                mainHandler.postDelayed({
                    try { windowManager.removeView(textView) } catch (e: Exception) {}
                }, 3000)
            } catch (e: Exception) {}
        }
    }

    private fun showTimeLimitIntervention() {
        if (isTimeLimitOverlayShowing) return
        isTimeLimitOverlayShowing = true

        val windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val displayMetrics = resources.displayMetrics
        
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#F2000000")) 
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 60f
            }
            setPadding(60, 80, 60, 80)
            layoutParams = LinearLayout.LayoutParams((displayMetrics.widthPixels * 0.88).toInt(), -2)
        }

        val title = TextView(this).apply {
            text = "Time Limit Reached ⌛"
            textSize = 24f
            setTextColor(Color.parseColor("#D32F2F"))
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }

        val message = TextView(this).apply {
            text = "You've used up your daily limit.\n\nTime to step away and return to Cogniveto."
            textSize = 16f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 48)
            setLineSpacing(0f, 1.2f)
        }

        val exitBtn = Button(this).apply {
            text = "Exit & Reset Timer"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1A73E8"))
                cornerRadius = 30f
            }
            setPadding(60, 0, 60, 0)
            setOnClickListener {
                FocusManager.resetDailyUsage(this@BehaviorAccessibilityService)
                removeInterventionOverlay()
                isTimeLimitOverlayShowing = false
                val intent = packageManager.getLaunchIntentForPackage(packageName)
                intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }

        card.addView(title)
        card.addView(message)
        card.addView(exitBtn)
        container.addView(card)

        val params = WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, 
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, PixelFormat.TRANSLUCENT)

        try {
            currentInterventionOverlay = container
            windowManager.addView(container, params)
        } catch (e: Exception) {}
    }

    private fun showMindfulIntervention() {
        if (currentInterventionOverlay != null) return

        val windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val displayMetrics = resources.displayMetrics
        
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#E6000000")) 
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 60f
            }
            setPadding(60, 80, 60, 80)
            layoutParams = LinearLayout.LayoutParams((displayMetrics.widthPixels * 0.88).toInt(), -2)
        }

        val title = TextView(this).apply {
            text = "Mindful Check-in 🧘‍♂️"
            textSize = 22f
            setTextColor(Color.BLACK)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }

        val message = TextView(this).apply {
            text = "Mindful Exit: +10 pts\nContinue Scrolling: -20 pts"
            textSize = 16f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 40)
        }

        val goalInput = EditText(this).apply {
            hint = "Type your intention..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.BLACK)
            background = GradientDrawable().apply {
                setStroke(2, Color.parseColor("#EEEEEE"))
                cornerRadius = 16f
                setColor(Color.parseColor("#F9F9F9"))
            }
            setPadding(40, 40, 40, 40)
            isSingleLine = true
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 48) }
        }

        val buttonsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val exitBtn = Button(this, null, android.R.attr.borderlessButtonStyle).apply {
            text = "Mindful Exit"
            setTextColor(Color.RED)
            setOnClickListener {
                FocusManager.addPoints(this@BehaviorAccessibilityService, 10)
                removeInterventionOverlay()
                val intent = packageManager.getLaunchIntentForPackage(packageName)
                intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            }
        }

        val continueBtn = Button(this).apply {
            text = "Continue"
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 30f
            }
            setPadding(60, 0, 60, 0)
            setOnClickListener {
                val goal = goalInput.text.toString().trim()
                if (goal.length >= 3) {
                    FocusManager.subtractPoints(this@BehaviorAccessibilityService, 20)
                    FocusManager.saveIntention(this@BehaviorAccessibilityService, goal)
                    removeInterventionOverlay()
                    showSleekToast("Intention saved! (-20 pts)")
                } else {
                    Toast.makeText(this@BehaviorAccessibilityService, "Please type a valid intention", Toast.LENGTH_SHORT).show()
                }
            }
        }

        buttonsLayout.addView(exitBtn)
        buttonsLayout.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(40, 1) })
        buttonsLayout.addView(continueBtn)

        card.addView(title)
        card.addView(message)
        card.addView(goalInput)
        card.addView(buttonsLayout)
        container.addView(card)

        val params = WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT).apply {
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
            gravity = Gravity.CENTER
        }

        try {
            currentInterventionOverlay = container
            windowManager.addView(container, params)
            mainHandler.postDelayed({ goalInput.requestFocus() }, 300)
        } catch (e: Exception) {}
    }

    private fun removeInterventionOverlay() {
        currentInterventionOverlay?.let {
            try {
                val windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
                windowManager.removeView(it)
            } catch (e: Exception) {}
            currentInterventionOverlay = null
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        removeInterventionOverlay()
        timerHandler.removeCallbacks(timeChecker)
    }
}
