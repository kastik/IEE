package com.kastik.apps.core.data.repository

import com.kastik.apps.core.common.di.IoDispatcher
import com.kastik.apps.core.crashlytics.Crashlytics
import com.kastik.apps.core.data.mappers.toNetworkError
import com.kastik.apps.core.data.utils.safeCall
import com.kastik.apps.core.datastore.datasource.AuthenticationLocalDataSource
import com.kastik.apps.core.domain.repository.AuthenticationRepository
import com.kastik.apps.core.domain.repository.TokenBackupStore
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import com.kastik.apps.core.network.api.AboardApiClient
import com.kastik.apps.core.network.datasource.AuthenticationRemoteDataSource
import com.kastik.apps.core.network.di.AuthenticatorAboardClient
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import retrofit2.HttpException

@Singleton
internal class AuthenticationRepositoryImpl
@Inject
constructor(
    private val crashlytics: Crashlytics,
    private val authenticationLocalDataSource: AuthenticationLocalDataSource,
    private val authenticationRemoteDataSource: AuthenticationRemoteDataSource,
    private val tokenBackupStore: TokenBackupStore,
    @AuthenticatorAboardClient private val aboardApiClient: AboardApiClient,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AuthenticationRepository {

    override val isSignedIn: Flow<Boolean> = authenticationLocalDataSource.isSignedIn

    override suspend fun signIn(code: String) =
        withContext(NonCancellable + ioDispatcher) {
            safeCall(
                mapException = Exception::toNetworkError,
                recordException = crashlytics::recordException,
            ) {
                val response = authenticationRemoteDataSource.exchangeCodeForAboardToken(code)
                authenticationLocalDataSource.setAboardAccessToken(response.accessToken)
                tokenBackupStore.save(response.accessToken)
                authenticationLocalDataSource.setIsSignedIn(true)
            }
        }

    override suspend fun restoreSessionFromBackup(): Result<Boolean, NetworkError> =
        withContext(NonCancellable + ioDispatcher) {
            val restoredToken = tokenBackupStore.restore() ?: return@withContext Result.Success(false)
            authenticationLocalDataSource.setAboardAccessToken(restoredToken)

            try {
                aboardApiClient.getCurrentUser()
                authenticationLocalDataSource.setIsSignedIn(true)
                tokenBackupStore.save(restoredToken)
                Result.Success(true)
            } catch (e: HttpException) {
                if (e.code() == HttpURLConnection.HTTP_UNAUTHORIZED) {
                    authenticationLocalDataSource.clearAuthenticationData()
                    tokenBackupStore.clear()
                    Result.Success(false)
                } else {
                    crashlytics.recordException(e)
                    Result.Error(e.toNetworkError())
                }
            } catch (e: Exception) {
                crashlytics.recordException(e)
                Result.Error(e.toNetworkError())
            }
        }

    override suspend fun signOut() =
        withContext(NonCancellable + ioDispatcher) {
            authenticationLocalDataSource.clearAuthenticationData()
            tokenBackupStore.clear()
        }
}
