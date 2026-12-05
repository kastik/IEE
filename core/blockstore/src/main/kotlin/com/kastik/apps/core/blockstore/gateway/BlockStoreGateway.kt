package com.kastik.apps.core.blockstore.gateway

import com.google.android.gms.auth.blockstore.BlockstoreClient
import com.google.android.gms.auth.blockstore.DeleteBytesRequest
import com.google.android.gms.auth.blockstore.RetrieveBytesRequest
import com.google.android.gms.auth.blockstore.StoreBytesData
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

internal interface BlockStoreGateway {
    suspend fun isEndToEndEncryptionAvailable(): Boolean

    suspend fun store(key: String, bytes: ByteArray, backupToCloud: Boolean)

    suspend fun retrieve(key: String): ByteArray?

    suspend fun delete(key: String)
}

@Singleton
internal class BlockStoreGatewayImpl
@Inject
constructor(private val blockstoreClient: Lazy<BlockstoreClient>) : BlockStoreGateway {

    override suspend fun isEndToEndEncryptionAvailable(): Boolean =
        blockstoreClient.get().isEndToEndEncryptionAvailable().await()

    override suspend fun store(key: String, bytes: ByteArray, backupToCloud: Boolean) {
        val storeBytesData =
            StoreBytesData.Builder()
                .setKey(key)
                .setBytes(bytes)
                .setShouldBackupToCloud(backupToCloud)
                .build()

        blockstoreClient.get().storeBytes(storeBytesData).await()
    }

    override suspend fun retrieve(key: String): ByteArray? {
        val retrieveBytesRequest = RetrieveBytesRequest.Builder().setKeys(listOf(key)).build()

        return blockstoreClient
            .get()
            .retrieveBytes(retrieveBytesRequest)
            .await()
            .blockstoreDataMap[key]
            ?.bytes
    }

    override suspend fun delete(key: String) {
        val deleteBytesRequest = DeleteBytesRequest.Builder().setKeys(listOf(key)).build()

        blockstoreClient.get().deleteBytes(deleteBytesRequest).await()
    }
}
