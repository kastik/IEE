package com.kastik.apps.core.blockstore.di

import com.kastik.apps.core.blockstore.BlockStoreTokenBackupStoreImpl
import com.kastik.apps.core.domain.repository.TokenBackupStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BlockStoreModule {

    @Binds
    @Singleton
    abstract fun bindTokenBackupStore(
        impl: BlockStoreTokenBackupStoreImpl,
    ): TokenBackupStore
}
