package com.kastik.apps.core.data.provider

import com.google.common.truth.Truth.assertThat
import com.kastik.apps.core.blockstore.datasource.FakeAuthenticationBackupDataSource
import com.kastik.apps.core.datastore.datasource.FakeAuthenticationLocalDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AboardTokenManagerImplTest {
    private val fakeAuthenticationLocalDataSource = FakeAuthenticationLocalDataSource()
    private val fakeAuthenticationBackupDataSource = FakeAuthenticationBackupDataSource()
    private val aboardTokenManager =
        AboardTokenManagerImpl(
            authenticationLocalDataSource = fakeAuthenticationLocalDataSource,
            authenticationBackupDataSource = fakeAuthenticationBackupDataSource,
        )

    @Test
    fun getTokenReturnsLocalTokenTest() = runTest {
        fakeAuthenticationLocalDataSource.setAboardAccessToken("token")

        assertThat(aboardTokenManager.getToken()).isEqualTo("token")
    }

    @Test
    fun updateTokenSavesTokenLocallyAndInBackupTest() = runTest {
        aboardTokenManager.updateToken("refreshed_token")

        assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value)
            .isEqualTo("refreshed_token")
        assertThat(fakeAuthenticationBackupDataSource.backupToken).isEqualTo("refreshed_token")
    }

    @Test
    fun tokenExpiredClearsLocalDataAndBackupTest() = runTest {
        fakeAuthenticationLocalDataSource.setAboardAccessToken("token")
        fakeAuthenticationLocalDataSource.setIsSignedIn(true)
        fakeAuthenticationBackupDataSource.backupToken = "token"

        aboardTokenManager.tokenExpired()

        assertThat(fakeAuthenticationLocalDataSource.aboardAccessToken.value).isNull()
        assertThat(fakeAuthenticationLocalDataSource.isSignedIn.value).isFalse()
        assertThat(fakeAuthenticationBackupDataSource.backupToken).isNull()
    }
}
