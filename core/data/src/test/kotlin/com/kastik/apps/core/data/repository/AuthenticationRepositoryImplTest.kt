package com.kastik.apps.core.data.repository

import com.google.common.truth.Truth.assertThat
import com.kastik.apps.core.blockstore.FakeTokenBackupStore
import com.kastik.apps.core.crashlytics.FakeCrashlytics
import com.kastik.apps.core.datastore.datasource.FakeAuthenticationLocalDataSource
import com.kastik.apps.core.model.result.Result
import com.kastik.apps.core.network.api.FakeAboardApiClient
import com.kastik.apps.core.network.datasource.FakeAuthenticationRemoteDatasource
import com.kastik.apps.core.network.testdata.baseTokenDto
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
    private val fakeTokenBackupStore = FakeTokenBackupStore()
    private val fakeAboardApiClient = FakeAboardApiClient()
    private lateinit var authenticationRepositoryImpl: AuthenticationRepositoryImpl

    @Before
    fun setup() {
        authenticationRepositoryImpl =
            AuthenticationRepositoryImpl(
                crashlytics = fakeCrashlytics,
                authenticationLocalDataSource = fakeAuthenticationLocalDataSource,
                authenticationRemoteDataSource = fakeAuthenticationRemoteDataSource,
                tokenBackupStore = fakeTokenBackupStore,
                aboardApiClient = fakeAboardApiClient,
                ioDispatcher = testDispatcher,
            )
    }

    @Test
    fun exchangeCodeForAboardTokenSavesResponseLocallyAndInBlockStoreTest() =
        runTest(testDispatcher) {
            val response = baseTokenDto
            fakeAuthenticationRemoteDataSource.aboardAccessTokenResponse = response

            authenticationRepositoryImpl.signIn("code")

            val localResult = fakeAuthenticationLocalDataSource.aboardAccessToken.value
            val backupResult = fakeTokenBackupStore.backupToken.value

            assertThat(localResult).isEqualTo(response.accessToken)
            assertThat(backupResult).isEqualTo(response.accessToken)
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
    fun clearTokensClearsLocalDataAndBlockStoreTest() =
        runTest(testDispatcher) {
            val response = baseTokenDto
            fakeAuthenticationRemoteDataSource.aboardAccessTokenResponse = response

            authenticationRepositoryImpl.signIn("code")
            authenticationRepositoryImpl.signOut()

            val tokenResult = fakeAuthenticationLocalDataSource.aboardAccessToken.value
            val isSignedInResult = fakeAuthenticationLocalDataSource.isSignedIn.value
            val backupResult = fakeTokenBackupStore.backupToken.value

            assertThat(tokenResult).isNull()
            assertThat(isSignedInResult).isFalse()
            assertThat(backupResult).isNull()
        }

    @Test
    fun restoreSessionFromBackupSuccessRestoresTokenAndSetsIsSignedInTest() =
        runTest(testDispatcher) {
            fakeTokenBackupStore.save("restored_token")

            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isInstanceOf(Result.Success::class.java)
            assertThat((result as Result.Success).data).isTrue()
            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value).isEqualTo("restored_token")
            assertThat(fakeAuthenticationLocalDataSource.isSignedIn.value).isTrue()
        }

    @Test
    fun restoreSessionFromBackupNullTokenReturnsFalseTest() =
        runTest(testDispatcher) {
            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isInstanceOf(Result.Success::class.java)
            assertThat((result as Result.Success).data).isFalse()
            assertThat(fakeAuthenticationLocalDataSource.isSignedIn.value).isFalse()
        }

    @Test
    fun restoreSessionFromBackupUnauthorizedClearsBlockStoreAndLocalDataTest() =
        runTest(testDispatcher) {
            fakeTokenBackupStore.save("expired_token")
            val unauthorizedException = HttpException(
                Response.error<Any>(HttpURLConnection.HTTP_UNAUTHORIZED, "".toResponseBody(null))
            )
            fakeAboardApiClient.setThrowOnGetUserInfo(unauthorizedException)

            val result = authenticationRepositoryImpl.restoreSessionFromBackup()

            assertThat(result).isInstanceOf(Result.Success::class.java)
            assertThat((result as Result.Success).data).isFalse()
            assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value).isNull()
            assertThat(fakeAuthenticationLocalDataSource.isSignedIn.value).isFalse()
            assertThat(fakeTokenBackupStore.backupToken.value).isNull()
        }
}
