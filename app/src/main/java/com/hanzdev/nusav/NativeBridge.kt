package com.hanzdev.nusav

object NativeBridge {
    private var loaded = false

    init {
        try {
            System.loadLibrary("nusav_native")
            loaded = true
        } catch (_: UnsatisfiedLinkError) {
            loaded = false
        }
    }

    fun isAvailable(): Boolean = loaded

    external fun getNativeEngineInfo(): String
    external fun detectOAuthStateNative(url: String?): String
    external fun escapeJsStringNative(input: String?): String

    fun safeEngineInfo(): String =
        if (loaded) getNativeEngineInfo() else "Native C++ engine unavailable"

    fun safeDetectOAuthState(url: String?): String =
        if (loaded) detectOAuthStateNative(url) else "NONE"

    fun safeEscapeJs(input: String): String =
        if (loaded) escapeJsStringNative(input) else input
            .replace("\\", "\\\\")
            .replace("'", "\\'")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
}
