package com.example.atmosalert.data.remote

import android.os.Build
import android.util.Log

internal object AuthLog {
    fun d(tag: String, message: String) {
        try {
            Log.d(tag, message)
        } catch (_: Throwable) {
            // No-op en pruebas unitarias JVM donde android.util.Log no está mockeado.
        }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        try {
            if (throwable != null) {
                Log.e(tag, message, throwable)
            } else {
                Log.e(tag, message)
            }
        } catch (_: Throwable) {
            // No-op en pruebas unitarias JVM donde android.util.Log no está mockeado.
        }
    }
}

object AuthApiConfig {
    private const val TAG = "AuthApiConfig"

    const val LOCALHOST_BASE_URL = "http://localhost:5080"
    const val EMULATOR_BASE_URL = "http://10.0.2.2:5080"

    @Volatile
    var customBaseUrl: String? = null

    fun resolveBaseUrl(): String {
        val configured = customBaseUrl?.trim()?.trimEnd('/')
        if (!configured.isNullOrEmpty()) {
            AuthLog.d(TAG, "resolveBaseUrl() -> customBaseUrl=$configured")
            return configured
        }
        val emulator = isAndroidEmulator()
        val resolved = if (emulator) EMULATOR_BASE_URL else LOCALHOST_BASE_URL
        AuthLog.d(
            TAG,
            "resolveBaseUrl() -> $resolved (isEmulator=$emulator, model=${Build.MODEL}, " +
                "device=${Build.DEVICE}, product=${Build.PRODUCT}, hardware=${Build.HARDWARE})",
        )
        return resolved
    }

    fun buildUrl(endpoint: String, baseUrl: String = resolveBaseUrl()): String {
        val cleanBase = baseUrl.trim().trimEnd('/')
        val cleanEndpoint = endpoint.trim().trimStart('/')
        return "$cleanBase/$cleanEndpoint"
    }

    internal fun isAndroidEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT.orEmpty().lowercase()
        val model = Build.MODEL.orEmpty().lowercase()
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase()
        val brand = Build.BRAND.orEmpty().lowercase()
        val device = Build.DEVICE.orEmpty().lowercase()
        val product = Build.PRODUCT.orEmpty().lowercase()
        val hardware = Build.HARDWARE.orEmpty().lowercase()

        return fingerprint.startsWith("generic") ||
            fingerprint.startsWith("unknown") ||
            fingerprint.contains("emulator") ||
            fingerprint.contains("sdk_gphone") ||
            model.contains("google_sdk") ||
            model.contains("emulator") ||
            model.contains("android sdk built for x86") ||
            model.contains("sdk_gphone") ||
            model.contains("emu64") ||
            manufacturer.contains("genymotion") ||
            (brand.startsWith("generic") && device.startsWith("generic")) ||
            device.startsWith("emu64") ||
            device.startsWith("generic") ||
            product == "google_sdk" ||
            product.contains("sdk_gphone") ||
            product.contains("emulator") ||
            product.contains("emu64") ||
            product.contains("vbox86") ||
            hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            hardware.contains("vbox86")
    }
}
