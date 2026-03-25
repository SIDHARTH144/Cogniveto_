package com.example.cogniveto.utils

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

object FocusManager {
    private const val PREFS_NAME = "cogniveto_prefs"
    private const val KEY_SCROLL_THRESHOLD = "scrolling_threshold"
    private const val KEY_APP_USAGE_LIMIT = "app_usage_limit"
    private const val KEY_INTENTIONS = "daily_intentions"
    private const val KEY_DAILY_USAGE_MILLIS = "daily_usage_millis"
    private const val KEY_LAST_USAGE_DATE = "last_usage_date"
    private const val KEY_POINTS = "user_points"
    private const val KEY_DETAILED_USAGE = "detailed_app_usage" // JSON string: {pkg: millis}

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    val scrollThresholdSeconds: Int
        get() = if (::prefs.isInitialized) prefs.getInt(KEY_SCROLL_THRESHOLD, 5) else 5

    val appUsageLimitSeconds: Int
        get() = if (::prefs.isInitialized) prefs.getInt(KEY_APP_USAGE_LIMIT, 60) else 60

    fun saveScrollThreshold(context: Context, seconds: Int) {
        init(context)
        prefs.edit().putInt(KEY_SCROLL_THRESHOLD, seconds).apply()
    }

    fun saveAppUsageLimit(context: Context, seconds: Int) {
        init(context)
        prefs.edit().putInt(KEY_APP_USAGE_LIMIT, seconds).apply()
    }

    /**
     * Accumulates usage time in milliseconds for high accuracy per app.
     */
    fun addUsageMillis(context: Context, packageName: String, millis: Long) {
        init(context)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val lastDate = prefs.getString(KEY_LAST_USAGE_DATE, "")
        
        if (today != lastDate) {
            // New day, reset daily trackers but keep points
            prefs.edit()
                .putLong(KEY_DAILY_USAGE_MILLIS, 0L)
                .putString(KEY_DETAILED_USAGE, "{}")
                .putString(KEY_LAST_USAGE_DATE, today)
                .apply()
        }
        
        val totalUsage = prefs.getLong(KEY_DAILY_USAGE_MILLIS, 0L) + millis
        
        val detailedJson = prefs.getString(KEY_DETAILED_USAGE, "{}") ?: "{}"
        val json = JSONObject(detailedJson)
        val currentAppUsage = json.optLong(packageName, 0L) + millis
        json.put(packageName, currentAppUsage)
        
        prefs.edit()
            .putLong(KEY_DAILY_USAGE_MILLIS, totalUsage)
            .putString(KEY_DETAILED_USAGE, json.toString())
            .apply()
    }

    fun getDailyUsageMillis(context: Context): Long {
        init(context)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val lastDate = prefs.getString(KEY_LAST_USAGE_DATE, "")
        return if (today == lastDate) prefs.getLong(KEY_DAILY_USAGE_MILLIS, 0L) else 0L
    }

    fun getDetailedUsage(context: Context): Map<String, Long> {
        init(context)
        val detailedJson = prefs.getString(KEY_DETAILED_USAGE, "{}") ?: "{}"
        val json = JSONObject(detailedJson)
        val map = mutableMapOf<String, Long>()
        json.keys().forEach {
            map[it] = json.getLong(it)
        }
        return map
    }

    fun resetDailyUsage(context: Context) {
        init(context)
        prefs.edit().putLong(KEY_DAILY_USAGE_MILLIS, 0L).putString(KEY_DETAILED_USAGE, "{}").apply()
    }

    // --- Points System ---
    
    fun getPoints(context: Context): Int {
        init(context)
        return prefs.getInt(KEY_POINTS, 100) // Start with 100 points
    }

    fun addPoints(context: Context, amount: Int) {
        init(context)
        val current = getPoints(context)
        prefs.edit().putInt(KEY_POINTS, current + amount).apply()
    }

    fun subtractPoints(context: Context, amount: Int) {
        init(context)
        val current = getPoints(context)
        prefs.edit().putInt(KEY_POINTS, (current - amount).coerceAtLeast(0)).apply()
    }

    // --- Intentions ---

    fun saveIntention(context: Context, intention: String) {
        init(context)
        val currentIntentions = prefs.getStringSet(KEY_INTENTIONS, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val timestampedIntention = "${sdf.format(Date())}: $intention"
        currentIntentions.add(timestampedIntention)
        prefs.edit().putStringSet(KEY_INTENTIONS, currentIntentions).apply()
    }

    fun getIntentions(context: Context): List<String> {
        init(context)
        return prefs.getStringSet(KEY_INTENTIONS, setOf())?.toList()?.sortedDescending() ?: listOf()
    }

    val targetPackages = listOf(
        "com.instagram.android",
        "com.google.android.youtube",
        "com.zhiliaoapp.musically",
        "com.facebook.katana"
    )
}
