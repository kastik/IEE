package com.kastik.apps.core.blockstore.datasource

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import com.google.common.truth.Truth.assertThat
import com.kastik.apps.core.blockstore.gateway.FakeBlockStoreGateway
import com.kastik.apps.core.crashlytics.FakeCrashlytics
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class AuthenticationBackupDataSourceImplTest {
    private val fakeCrashlytics = FakeCrashlytics()
    private val fakeBlockStoreGateway = FakeBlockStoreGateway()
    private lateinit var authenticationBackupDataSource: AuthenticationBackupDataSourceImpl

    @Before
    fun setup() {
        authenticationBackupDataSource =
            AuthenticationBackupDataSourceImpl(
                blockStoreGateway = fakeBlockStoreGateway,
                crashlytics = fakeCrashlytics,
            )
    }

    @Test
    fun setAboardAccessTokenBacksUpToCloudWhenEndToEndEncryptionIsAvailableTest() = runTest {
        fakeBlockStoreGateway.endToEndEncryptionAvailable = true

        authenticationBackupDataSource.setAboardAccessToken("token")

        assertThat(fakeBlockStoreGateway.backupToCloudFlags.values).containsExactly(true)
    }

    @Test
    fun setAboardAccessTokenSkipsCloudBackupWhenEndToEndEncryptionIsUnavailableTest() = runTest {
        fakeBlockStoreGateway.endToEndEncryptionAvailable = false

        authenticationBackupDataSource.setAboardAccessToken("token")

        assertThat(fakeBlockStoreGateway.backupToCloudFlags.values).containsExactly(false)
        assertThat(authenticationBackupDataSource.getAboardAccessToken()).isEqualTo("token")
    }

    @Test
    fun setAboardAccessTokenSkipsCloudBackupWhenEncryptionCheckFailsTest() = runTest {
        fakeBlockStoreGateway.endToEndEncryptionCheckException = IllegalStateException("boom")

        authenticationBackupDataSource.setAboardAccessToken("token")

        assertThat(fakeBlockStoreGateway.backupToCloudFlags.values).containsExactly(false)
        assertThat(authenticationBackupDataSource.getAboardAccessToken()).isEqualTo("token")
    }

    @Test
    fun getAboardAccessTokenReturnsStoredTokenTest() = runTest {
        val token = "header.παράδειγμα.signature"

        authenticationBackupDataSource.setAboardAccessToken(token)

        assertThat(authenticationBackupDataSource.getAboardAccessToken()).isEqualTo(token)
    }

    @Test
    fun getAboardAccessTokenReturnsNullWhenNothingIsStoredTest() = runTest {
        assertThat(authenticationBackupDataSource.getAboardAccessToken()).isNull()
    }

    @Test
    fun getAboardAccessTokenReturnsNullForEmptyBytesTest() = runTest {
        authenticationBackupDataSource.setAboardAccessToken("")

        assertThat(authenticationBackupDataSource.getAboardAccessToken()).isNull()
    }

    @Test
    fun clearAuthenticationDataDeletesStoredTokenTest() = runTest {
        authenticationBackupDataSource.setAboardAccessToken("token")

        authenticationBackupDataSource.clearAuthenticationData()

        assertThat(authenticationBackupDataSource.getAboardAccessToken()).isNull()
        assertThat(fakeBlockStoreGateway.storedBytes).isEmpty()
    }

    @Test
    fun failuresAreRecordedAndSwallowedTest() = runTest {
        fakeBlockStoreGateway.exceptionToThrow = IllegalStateException("boom")

        authenticationBackupDataSource.setAboardAccessToken("token")
        authenticationBackupDataSource.clearAuthenticationData()
        val result = authenticationBackupDataSource.getAboardAccessToken()

        assertThat(result).isNull()
        assertThat(fakeCrashlytics.recordedExceptions.map { it.javaClass to it.message })
            .containsExactly(
                IllegalStateException::class.java to "boom",
                IllegalStateException::class.java to "boom",
                IllegalStateException::class.java to "boom",
            )
    }

    @Test
    fun playServicesUnavailableIsLoggedInsteadOfRecordedTest() = runTest {
        fakeBlockStoreGateway.exceptionToThrow =
            ApiException(Status(CommonStatusCodes.API_NOT_CONNECTED))

        val result = authenticationBackupDataSource.getAboardAccessToken()

        assertThat(result).isNull()
        assertThat(fakeCrashlytics.recordedExceptions).isEmpty()
        assertThat(fakeCrashlytics.logs).hasSize(1)
    }

    @Test
    fun otherApiExceptionsAreRecordedTest() = runTest {
        fakeBlockStoreGateway.exceptionToThrow =
            ApiException(Status(CommonStatusCodes.INTERNAL_ERROR))

        authenticationBackupDataSource.clearAuthenticationData()

        assertThat(fakeCrashlytics.recordedExceptions.map { (it as ApiException).statusCode })
            .containsExactly(CommonStatusCodes.INTERNAL_ERROR)
    }

    @Test
    fun cancellationIsPropagatedAndNotRecordedTest() = runTest {
        fakeBlockStoreGateway.exceptionToThrow = CancellationException("cancelled")

        assertFailsWith<CancellationException> {
            authenticationBackupDataSource.getAboardAccessToken()
        }
        assertThat(fakeCrashlytics.recordedExceptions).isEmpty()
    }

    @Test
    fun hangingCallsTimeOutAndFallBackTest() = runTest {
        fakeBlockStoreGateway.shouldHang = true

        authenticationBackupDataSource.setAboardAccessToken("token")
        val result = authenticationBackupDataSource.getAboardAccessToken()

        assertThat(result).isNull()
        assertThat(fakeBlockStoreGateway.storedBytes).isEmpty()
        assertThat(fakeCrashlytics.logs).hasSize(2)
        assertThat(fakeCrashlytics.recordedExceptions).isEmpty()
    }
}
