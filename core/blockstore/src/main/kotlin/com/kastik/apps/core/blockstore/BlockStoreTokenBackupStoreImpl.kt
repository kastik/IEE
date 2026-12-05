package com.kastik.apps.core.blockstore

import android.content.Context
import com.google.android.gms.auth.blockstore.Blockstore
import com.google.android.gms.auth.blockstore.DeleteBytesRequest
import com.google.android.gms.auth.blockstore.RetrieveBytesRequest
import com.google.android.gms.auth.blockstore.RetrieveBytesResponse
import com.google.android.gms.auth.blockstore.StoreBytesData
import com.kastik.apps.core.crashlytics.Crashlytics
import com.kastik.apps.core.domain.repository.TokenBackupStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class BlockStoreTokenBackupStoreImpl
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val crashlytics: Crashlytics,
) : TokenBackupStore {

    private val client by lazy { Blockstore.getClient(context) }

    companion object {
        private const val REFRESH_TOKEN_KEY = "aboard_refresh_token"
    }

    override suspend fun save(token: String) {
        try {
            val storeBytesData =
                StoreBytesData.Builder()
                    .setBytes(token.toByteArray(Charsets.UTF_8))
                    .setKey(REFRESH_TOKEN_KEY)
                    .setShouldBackupToCloud(true)
                    .build()

            client.storeBytes(storeBytesData).await()
        } catch (e: Exception) {
            crashlytics.recordException(e)
        }
    }

    override suspend fun restore(): String? {
        return try {
            val retrieveRequest =
                RetrieveBytesRequest.Builder()
                    .setKeys(listOf(REFRESH_TOKEN_KEY))
                    .build()

            val response: RetrieveBytesResponse = client.retrieveBytes(retrieveRequest).await()
            val blockDataMap = response.blockstoreDataMap
            val blockData = blockDataMap[REFRESH_TOKEN_KEY]
            val bytes = blockData?.bytes

            if (bytes != null && bytes.isNotEmpty()) {
                String(bytes, Charsets.UTF_8)
            } else {
                null
            }
        } catch (e: Exception) {
            crashlytics.recordException(e)
            null
        }
    }

    override suspend fun clear() {
        try {
            val deleteRequest =
                DeleteBytesRequest.Builder()
                    .setKeys(listOf(REFRESH_TOKEN_KEY))
                    .build()

            client.deleteBytes(deleteRequest).await()
        } catch (e: Exception) {
            crashlytics.recordException(e)
        }
    }
}
