package com.kastik.apps.core.data.provider

import com.kastik.apps.core.datastore.datasource.AuthenticationLocalDataSource
import com.kastik.apps.core.domain.repository.TokenBackupStore
import com.kastik.apps.core.network.interceptor.TokenManager
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class AboardTokenManagerImpl
@Inject
constructor(
    private val tokenBackupStore: TokenBackupStore,
    private val authenticationLocalDataSource: AuthenticationLocalDataSource,
) : TokenManager {

    override suspend fun getToken(): String? =
        authenticationLocalDataSource.aboardAccessToken.first()

    override suspend fun updateToken(newToken: String) {
        authenticationLocalDataSource.setAboardAccessToken(newToken)
        tokenBackupStore.save(newToken)
    }

    override suspend fun tokenExpired() {
        authenticationLocalDataSource.clearAuthenticationData()
        tokenBackupStore.clear()
    }
}
