package com.example.cogniveto.ai

object AIEngine {

    fun getInterventionLevel(
        scrollCount: Int,
        timeSpent: Int,
        failures: Int
    ): Int {
        return when {
            timeSpent > 60 && scrollCount > 30 -> 3 // EXTREME
            timeSpent > 30 && scrollCount > 15 -> 2 // MEDIUM
            timeSpent > 15 -> 1 // LIGHT
            else -> 0
        }
    }

    fun getMessage(level: Int): String {
        return when (level) {
            3 -> "You are losing control ⚠️"
            2 -> "Stay focused!"
            1 -> "Back to work!"
            else -> ""
        }
    }
}
