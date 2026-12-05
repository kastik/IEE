package com.kastik.apps.core.data.repository

import com.kastik.apps.core.blockstore.datasource.AuthenticationBackupDataSource
import com.kastik.apps.core.common.di.IoDispatcher
import com.kastik.apps.core.crashlytics.Crashlytics
import com.kastik.apps.core.data.mappers.toNetworkError
import com.kastik.apps.core.data.utils.safeCall
import com.kastik.apps.core.datastore.datasource.AuthenticationLocalDataSource
import com.kastik.apps.core.domain.repository.AuthenticationRepository
import com.kastik.apps.core.model.auth.SessionRestoreResult
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import com.kastik.apps.core.network.datasource.AuthenticationRemoteDataSource
import com.kastik.apps.core.network.datasource.ProfileRemoteDataSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
internal class AuthenticationRepositoryImpl
@Inject
constructor(
    private val crashlytics: Crashlytics,
    private val authenticationLocalDataSource: AuthenticationLocalDataSource,
    private val authenticationRemoteDataSource: AuthenticationRemoteDataSource,
    private val authenticationBackupDataSource: AuthenticationBackupDataSource,
    private val profileRemoteDataSource: ProfileRemoteDataSource,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AuthenticationRepository {

    // Serializes sign-in, restore and sign-out so a failed restore can't roll back a concurrent
    // sign-in. TokenManager callbacks run inside restoreSessionFromBackup through the OkHttp
    // authenticator, so they must never take this lock: Mutex is not reentrant.
    private val authMutex = Mutex()

    override val isSignedIn: Flow<Boolean> = authenticationLocalDataSource.isSignedIn

    override suspend fun signIn(code: String) =
        withContext(NonCancellable + ioDispatcher) {
            authMutex.withLock {
                safeCall(
                    mapException = Exception::toNetworkError,
                    recordException = crashlytics::recordException,
                ) {
                    val response = authenticationRemoteDataSource.exchangeCodeForAboardToken(code)
                    authenticationLocalDataSource.setAboardAccessToken(response.accessToken)
                    authenticationLocalDataSource.setIsSignedIn(true)
                    authenticationBackupDataSource.setAboardAccessToken(response.accessToken)
                }
            }
        }

    override suspend fun restoreSessionFromBackup(): Result<SessionRestoreResult, NetworkError> =
        withContext(NonCancellable + ioDispatcher) {
            authMutex.withLock {
                if (authenticationLocalDataSource.isSignedIn.first()) {
                    return@withLock Result.Success(SessionRestoreResult.AlreadySignedIn)
                }

                val backupToken =
                    authenticationBackupDataSource.getAboardAccessToken()
                        ?: return@withLock Result.Success(SessionRestoreResult.NoBackup)

                // TokenInterceptor and AboardAuthenticator read the token from the local store.
                authenticationLocalDataSource.setAboardAccessToken(backupToken)

                val validation =
                    safeCall(
                        mapException = Exception::toNetworkError,
                        recordException = ::recordUnlessUnauthorized,
                    ) {
                        profileRemoteDataSource.getProfile()
                    }

                when (validation) {
                    is Result.Success -> {
                        authenticationLocalDataSource.setIsSignedIn(true)
                        Result.Success(SessionRestoreResult.Restored)
                    }

                    is Result.Error -> {
                        // The backup is kept on purpose: AboardAuthenticator already deletes it
                        // through TokenManager.tokenExpired() when the server rejects the token.
                        authenticationLocalDataSource.clearAuthenticationData()
                        Result.Error(validation.error)
                    }
                }
            }
        }

    override suspend fun signOut() =
        withContext(NonCancellable + ioDispatcher) {
            authMutex.withLock {
                authenticationLocalDataSource.clearAuthenticationData()
                authenticationBackupDataSource.clearAuthenticationData()
            }
        }

    private fun recordUnlessUnauthorized(exception: Exception) {
        if (exception.toNetworkError() != NetworkError.Authentication) {
            crashlytics.recordException(exception)
        }
    }
}
