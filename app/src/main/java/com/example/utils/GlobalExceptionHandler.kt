package com.example.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

class GlobalExceptionHandler(
    private val context: Context,
    private val defaultHandler: Thread.UncaughtExceptionHandler?
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(t: Thread, e: Throwable) {
        val prefs: SharedPreferences = context.getSharedPreferences("crash_prefs", Context.MODE_PRIVATE)
        val stackTrace = android.util.Log.getStackTraceString(e)
        val errorMsg = "CRASH OCCURRED:\n${e.message}\n$stackTrace"
        Log.e("CrashHandler", "App crashed!", e)
        prefs.edit().putString("last_crash", errorMsg).commit() // synchronous
        
        defaultHandler?.uncaughtException(t, e)
    }

    companion object {
        fun setup(context: Context) {
            val currentHandler = Thread.getDefaultUncaughtExceptionHandler()
            if (currentHandler !is GlobalExceptionHandler) {
                Thread.setDefaultUncaughtExceptionHandler(GlobalExceptionHandler(context, currentHandler))
            }
        }

        fun getLastCrashInfo(context: Context): String? {
            val prefs = context.getSharedPreferences("crash_prefs", Context.MODE_PRIVATE)
            return prefs.getString("last_crash", null)
        }

        fun clearCrashInfo(context: Context) {
            val prefs = context.getSharedPreferences("crash_prefs", Context.MODE_PRIVATE)
            prefs.edit().remove("last_crash").apply()
        }
    }
}
