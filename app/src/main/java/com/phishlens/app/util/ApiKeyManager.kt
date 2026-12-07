package com.phishlens.app.util

import android.content.Context
import com.phishlens.app.BuildConfig

object ApiKeyManager {
    private const val PREFS_NAME = "phishlens_api_key_prefs"
    private const val KEY_CUSTOM_GEMINI_KEY = "custom_gemini_api_key"

    fun getApiKey(context: Context? = null): String {
        // 1. Check user custom stored key in SharedPreferences
        context?.let { ctx ->
            val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val customKey = prefs.getString(KEY_CUSTOM_GEMINI_KEY, null)?.trim()
            if (!customKey.isNullOrBlank()) {
                return customKey
            }
        }

        // 2. Check BuildConfig (Injected via AI Studio Secrets Panel or .env)
        val buildConfigKey = BuildConfig.GEMINI_API_KEY.trim()
        if (buildConfigKey.isNotBlank() && buildConfigKey != "MY_GEMINI_API_KEY") {
            return buildConfigKey
        }

        // 3. No valid key configured
        return ""
    }

    fun isApiKeyConfigured(context: Context? = null): Boolean {
        return getApiKey(context).isNotBlank()
    }

    fun setCustomApiKey(context: Context, key: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CUSTOM_GEMINI_KEY, key.trim()).apply()
    }

    fun clearCustomApiKey(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_CUSTOM_GEMINI_KEY).apply()
    }

    fun getCustomApiKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CUSTOM_GEMINI_KEY, "") ?: ""
    }

    fun getKeySourceDescription(context: Context): String {
        val custom = getCustomApiKey(context)
        if (custom.isNotBlank()) {
            return "User Configured Key (App Settings)"
        }
        val buildConfigKey = BuildConfig.GEMINI_API_KEY.trim()
        if (buildConfigKey.isNotBlank() && buildConfigKey != "MY_GEMINI_API_KEY") {
            return "AI Studio Secrets Panel (BuildConfig)"
        }
        return "No API Key Configured — Using Offline Heuristics"
    }

    fun isCustomKeySet(context: Context): Boolean {
        return getCustomApiKey(context).isNotBlank()
    }
}
