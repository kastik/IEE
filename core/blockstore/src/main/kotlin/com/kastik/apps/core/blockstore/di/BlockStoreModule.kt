package com.kastik.apps.core.blockstore.di

import android.content.Context
import com.google.android.gms.auth.blockstore.Blockstore
import com.google.android.gms.auth.blockstore.BlockstoreClient
import com.kastik.apps.core.blockstore.datasource.AuthenticationBackupDataSource
import com.kastik.apps.core.blockstore.datasource.AuthenticationBackupDataSourceImpl
import com.kastik.apps.core.blockstore.gateway.BlockStoreGateway
import com.kastik.apps.core.blockstore.gateway.BlockStoreGatewayImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface BlockStoreModule {

    companion object {
        @Provides
        @Singleton
        fun provideBlockstoreClient(@ApplicationContext context: Context): BlockstoreClient =
            Blockstore.getClient(context)
    }

    @Binds
    @Singleton
    fun bindAuthenticationBackupDataSource(
        impl: AuthenticationBackupDataSourceImpl,
    ): AuthenticationBackupDataSource

    @Binds @Singleton fun bindBlockStoreGateway(impl: BlockStoreGatewayImpl): BlockStoreGateway
}
