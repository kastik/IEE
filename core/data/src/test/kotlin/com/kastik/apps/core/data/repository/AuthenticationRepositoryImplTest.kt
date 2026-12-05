package com.kastik.apps.core.data.repository

import com.google.common.truth.Truth.assertThat
import com.kastik.apps.core.blockstore.datasource.FakeAuthenticationBackupDataSource
import com.kastik.apps.core.crashlytics.FakeCrashlytics
import com.kastik.apps.core.data.provider.AboardTokenManagerImpl
import com.kastik.apps.core.datastore.datasource.FakeAuthenticationLocalDataSource
import com.kastik.apps.core.model.auth.SessionRestoreResult
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import com.kastik.apps.core.network.datasource.FakeAuthenticationRemoteDatasource
import com.kastik.apps.core.network.datasource.FakeProfileRemoteDataSource
import com.kastik.apps.core.network.testdata.baseTokenDto
import java.io.IOException
import java.net.HttpURLConnection
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class AuthenticationRepositoryImplTest {
    private val testDispatcher = StandardTestDispatcher()
    private val fakeCrashlytics: FakeCrashlytics = FakeCrashlytics()
    private val fakeAuthenticationLocalDataSource = FakeAuthenticationLocalDataSource()
    private val fakeAuthenticationRemoteDataSource = FakeAuthenticationRemoteDatasource()
    private val fakeAuthenticationBackupDataSource = FakeAuthenticationBackupDataSource()
    private val fakeProfileRemoteDataSource = FakeProfileRemoteDataSource()
    private val tokenManager =
        AboardTokenManagerImpl(
            authenticationLocalDataSource = fakeAuthenticationLocalDataSource,
            authenticationBackupDataSource = fakeAuthenticationBackupDataSource,
        )
    private lateinit var authenticationRepositoryImpl: AuthenticationRepositoryImpl

    @Before
    fun setup() {
        authenticationRepositoryImpl =
            AuthenticationRepositoryImpl(
                crashlytics = fakeCrashlytics,
                authenticationLocalDataSource = fakeAuthenticationLocalDataSource,
                authenticationRemoteDataSource = fakeAuthenticationRemoteDataSource,
                authenticationBackupDataSource = fakeAuthenticationBackupDataSource,
                profileRemoteDataSource = fakeProfileRemoteDataSource,
                ioDispatcher = testDispatcher,
            )
    }

    @Test
    fun exchangeCodeForAboardTokenSavesResponseLocallyAndInBackupTest() =
        runTest(testDispatcher) {
            val response = baseTokenDto
            fakeAuthenticationRemoteDataSource.aboardAccessTokenResponse = response

            authenticationRepositoryImpl.signIn("code")

            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value)
                .isEqualTo(response.accessToken)
            assertThat(fakeAuthenticationBackupDataSource.backupToken)
                .isEqualTo(response.accessToken)
        }

    @Test
    fun exchangeCodeForAboardUpdatesIsSignInTest() =
        runTest(testDispatcher) {
            val response = baseTokenDto
            fakeAuthenticationRemoteDataSource.aboardAccessTokenResponse = response

            authenticationRepositoryImpl.signIn("code")

            val result = fakeAuthenticationLocalDataSource.isSignedIn.value
            assertThat(result).isTrue()
        }

    @Test
    fun clearTokensClearsLocalDataAndBackupTest() =
        runTest(testDispatcher) {
            val response = baseTokenDto
            fakeAuthenticationRemoteDataSource.aboardAccessTokenResponse = response
            authenticationRepositoryImpl.signIn("code")

            authenticationRepositoryImpl.signOut()

            val tokenResult = fakeAuthenticationLocalDataSource.aboardAccessToken.value
            val isSignedInResult = fakeAuthenticationLocalDataSource.isSignedIn.value

            assertThat(tokenResult).isNull()
            assertThat(isSignedInResult).isFalse()
            assertThat(fakeAuthenticationBackupDataSource.backupToken).isNull()
        }

    @Test
    fun restoreSessionFromBackupRestoresTokenAndSetsIsSignedInTest() =
        runTest(testDispatcher) {
            fakeAuthenticationBackupDataSource.backupToken = "restored_token"

            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isEqualTo(Result.Success(SessionRestoreResult.Restored))
            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value)
                .isEqualTo("restored_token")
            assertThat(fakeAuthenticationLocalDataSource.isSignedIn.value).isTrue()
            assertThat(fakeAuthenticationBackupDataSource.backupToken).isEqualTo("restored_token")
            assertThat(fakeAuthenticationBackupDataSource.setCount).isEqualTo(0)
        }

    @Test
    fun restoreSessionFromBackupKeepsTokenRefreshedDuringValidationTest() =
        runTest(testDispatcher) {
            fakeAuthenticationBackupDataSource.backupToken = "expired_token"
            fakeProfileRemoteDataSource.onGetProfile = {
                tokenManager.updateToken("refreshed_token")
            }

            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isEqualTo(Result.Success(SessionRestoreResult.Restored))
            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value)
                .isEqualTo("refreshed_token")
            assertThat(fakeAuthenticationBackupDataSource.backupToken).isEqualTo("refreshed_token")
        }

    @Test
    fun restoreSessionFromBackupUnauthorizedRollsBackLocalDataAndKeepsBackupTest() =
        runTest(testDispatcher) {
            fakeAuthenticationBackupDataSource.backupToken = "backup_token"
            fakeProfileRemoteDataSource.exceptionToThrow = unauthorizedException()

            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isEqualTo(Result.Error(NetworkError.Authentication))
            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value).isNull()
            assertThat(fakeAuthenticationLocalDataSource.isSignedIn.value).isFalse()
            assertThat(fakeAuthenticationBackupDataSource.backupToken).isEqualTo("backup_token")
            assertThat(fakeCrashlytics.recordedExceptions).isEmpty()
        }

    @Test
    fun restoreSessionFromBackupWithRejectedRefreshClearsBackupThroughTokenManagerTest() =
        runTest(testDispatcher) {
            fakeAuthenticationBackupDataSource.backupToken = "revoked_token"
            fakeProfileRemoteDataSource.onGetProfile = { tokenManager.tokenExpired() }
            fakeProfileRemoteDataSource.exceptionToThrow = unauthorizedException()

            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isEqualTo(Result.Error(NetworkError.Authentication))
            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value).isNull()
            assertThat(fakeAuthenticationBackupDataSource.backupToken).isNull()
        }

    @Test
    fun restoreSessionFromBackupNetworkFailureRollsBackLocalDataAndKeepsBackupTest() =
        runTest(testDispatcher) {
            fakeAuthenticationBackupDataSource.backupToken = "backup_token"
            fakeProfileRemoteDataSource.exceptionToThrow = IOException("offline")

            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isEqualTo(Result.Error(NetworkError.Connection))
            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value).isNull()
            assertThat(fakeAuthenticationLocalDataSource.isSignedIn.value).isFalse()
            assertThat(fakeAuthenticationBackupDataSource.backupToken).isEqualTo("backup_token")
            assertThat(fakeCrashlytics.recordedExceptions).hasSize(1)
        }

    @Test
    fun restoreSessionFromBackupWithoutBackupReturnsNoBackupTest() =
        runTest(testDispatcher) {
            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isEqualTo(Result.Success(SessionRestoreResult.NoBackup))
            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value).isNull()
            assertThat(fakeAuthenticationLocalDataSource.isSignedIn.value).isFalse()
        }

    @Test
    fun restoreSessionFromBackupWhenSignedInDoesNotTouchBackupTest() =
        runTest(testDispatcher) {
            fakeAuthenticationLocalDataSource.setAboardAccessToken("current_token")
            fakeAuthenticationLocalDataSource.setIsSignedIn(true)
            fakeAuthenticationBackupDataSource.backupToken = "backup_token"

            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isEqualTo(Result.Success(SessionRestoreResult.AlreadySignedIn))
            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value)
                .isEqualTo("current_token")
            assertThat(fakeAuthenticationBackupDataSource.getCount).isEqualTo(0)
        }

    private fun unauthorizedException() =
        HttpException(
            Response.error<Any>(HttpURLConnection.HTTP_UNAUTHORIZED, "".toResponseBody(null)),
        )
}
