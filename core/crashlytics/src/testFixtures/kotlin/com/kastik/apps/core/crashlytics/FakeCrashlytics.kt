package com.kastik.apps.core.crashlytics

class FakeCrashlytics : Crashlytics {

    val logs = mutableListOf<String>()
    val recordedExceptions = mutableListOf<Throwable>()
    val customKeys = mutableMapOf<String, String>()

    override fun log(message: String) {
        logs += message
    }

    override fun recordException(throwable: Throwable) {
        recordedExceptions += throwable
    }

    override fun setCustomKey(key: String, value: String) {
        customKeys[key] = value
    }
}
