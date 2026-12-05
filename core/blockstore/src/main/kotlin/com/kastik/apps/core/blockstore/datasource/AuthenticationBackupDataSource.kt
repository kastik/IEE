package com.kastik.apps.core.blockstore.datasource

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.kastik.apps.core.blockstore.constants.BLOCK_STORE_TIMEOUT_SECONDS
import com.kastik.apps.core.blockstore.gateway.BlockStoreGateway
import com.kastik.apps.core.crashlytics.Crashlytics
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeoutOrNull

interface AuthenticationBackupDataSource {
    suspend fun getAboardAccessToken(): String?

    suspend fun setAboardAccessToken(accessToken: String)

    suspend fun clearAuthenticationData()
}

@Singleton
internal class AuthenticationBackupDataSourceImpl
@Inject
constructor(
    private val blockStoreGateway: BlockStoreGateway,
    private val crashlytics: Crashlytics,
) : AuthenticationBackupDataSource {

    companion object {
        private const val ABOARD_ACCESS_TOKEN_KEY = "aboard_access_token"
    }

    override suspend fun getAboardAccessToken(): String? =
        runBlockStoreCall(operation = "retrieve", fallback = null) {
            blockStoreGateway
                .retrieve(ABOARD_ACCESS_TOKEN_KEY)
                ?.takeIf { bytes -> bytes.isNotEmpty() }
                ?.toString(Charsets.UTF_8)
        }

    override suspend fun setAboardAccessToken(accessToken: String) =
        runBlockStoreCall(operation = "store", fallback = Unit) {
            blockStoreGateway.store(
                key = ABOARD_ACCESS_TOKEN_KEY,
                bytes = accessToken.toByteArray(Charsets.UTF_8),
                backupToCloud = isEndToEndEncryptionAvailable(),
            )
        }

    override suspend fun clearAuthenticationData() =
        runBlockStoreCall(operation = "delete", fallback = Unit) {
            blockStoreGateway.delete(ABOARD_ACCESS_TOKEN_KEY)
        }

    // Tokens only leave the device end-to-end encrypted, so any failure means no cloud backup.
    private suspend fun isEndToEndEncryptionAvailable(): Boolean =
        try {
            blockStoreGateway.isEndToEndEncryptionAvailable()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            crashlytics.log("Block Store E2EE availability check failed: ${e.javaClass.simpleName}")
            false
        }

    // Block Store is a best-effort backup: failures must never break the authentication flows, and
    // calls are bounded because they also run on the token refresh path inside AboardAuthenticator.
    private suspend fun <T> runBlockStoreCall(
        operation: String,
        fallback: T,
        block: suspend () -> T,
    ): T =
        try {
            val completed =
                withTimeoutOrNull(BLOCK_STORE_TIMEOUT_SECONDS.seconds) { Completed(block()) }

            if (completed != null) {
                completed.value
            } else {
                crashlytics.log("Block Store $operation timed out")
                fallback
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: ApiException) {
            if (e.statusCode == CommonStatusCodes.API_NOT_CONNECTED) {
                crashlytics.log("Block Store $operation skipped: Google Play services unavailable")
            } else {
                crashlytics.recordException(e)
            }
            fallback
        } catch (e: Exception) {
            crashlytics.recordException(e)
            fallback
        }

    private class Completed<T>(val value: T)
}
