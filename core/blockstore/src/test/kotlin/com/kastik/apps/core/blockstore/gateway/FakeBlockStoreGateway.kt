package com.kastik.apps.core.blockstore.gateway

import kotlinx.coroutines.awaitCancellation

internal class FakeBlockStoreGateway : BlockStoreGateway {

    val storedBytes = mutableMapOf<String, ByteArray>()
    val backupToCloudFlags = mutableMapOf<String, Boolean>()

    var endToEndEncryptionAvailable = true
    var endToEndEncryptionCheckException: Exception? = null
    var exceptionToThrow: Exception? = null
    var shouldHang = false

    override suspend fun isEndToEndEncryptionAvailable(): Boolean {
        endToEndEncryptionCheckException?.let { throw it }
        return endToEndEncryptionAvailable
    }

    override suspend fun store(key: String, bytes: ByteArray, backupToCloud: Boolean) {
        simulateFailures()
        storedBytes[key] = bytes
        backupToCloudFlags[key] = backupToCloud
    }

    override suspend fun retrieve(key: String): ByteArray? {
        simulateFailures()
        return storedBytes[key]
    }

    override suspend fun delete(key: String) {
        simulateFailures()
        storedBytes.remove(key)
        backupToCloudFlags.remove(key)
    }

    private suspend fun simulateFailures() {
        if (shouldHang) awaitCancellation()
        exceptionToThrow?.let { throw it }
    }
}
