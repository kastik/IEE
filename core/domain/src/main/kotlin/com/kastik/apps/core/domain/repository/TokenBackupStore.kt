package com.kastik.apps.core.domain.repository

interface TokenBackupStore {
    suspend fun save(token: String)

    suspend fun restore(): String?

    suspend fun clear()
}
