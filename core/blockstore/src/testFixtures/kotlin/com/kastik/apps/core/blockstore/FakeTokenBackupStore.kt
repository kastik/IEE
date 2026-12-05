package com.kastik.apps.core.blockstore

import com.kastik.apps.core.domain.repository.TokenBackupStore
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTokenBackupStore : TokenBackupStore {
    val backupToken = MutableStateFlow<String?>(null)
    var shouldFail: Boolean = false

    override suspend fun save(token: String) {
        if (!shouldFail) {
            backupToken.value = token
        }
    }

    override suspend fun restore(): String? {
        if (shouldFail) return null
        return backupToken.value
    }

    override suspend fun clear() {
        if (!shouldFail) {
            backupToken.value = null
        }
    }
}
