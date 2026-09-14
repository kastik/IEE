package di

import com.kastik.apps.core.datastore.datasource.AuthenticationLocalDataSource
import com.kastik.apps.core.datastore.datasource.FakeAuthenticationLocalDataSource
import com.kastik.apps.core.datastore.datasource.FakeOnboardLocalDatasource
import com.kastik.apps.core.datastore.datasource.FakePreferencesLocalDataSource
import com.kastik.apps.core.datastore.datasource.FakeProfileLocalDataSource
import com.kastik.apps.core.datastore.datasource.FakeTagsLocalDataSource
import com.kastik.apps.core.datastore.datasource.OnboardLocalDatasource
import com.kastik.apps.core.datastore.datasource.PreferencesLocalDataSource
import com.kastik.apps.core.datastore.datasource.ProfileLocalDataSource
import com.kastik.apps.core.datastore.datasource.TagsLocalDataSource
import com.kastik.apps.core.datastore.di.DatastoreModule
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton


@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DatastoreModule::class]
)
interface TestDataSourceModule {

    @Binds
    @Singleton
    fun bindUserPreferencesDataSource(
        fake: FakePreferencesLocalDataSource
    ): PreferencesLocalDataSource

    @Binds
    @Singleton
    fun bindAuthenticationLocalDataSource(
        fake: FakeAuthenticationLocalDataSource
    ): AuthenticationLocalDataSource

    @Binds
    @Singleton
    fun bindUserProfileLocalDataSource(
        fake: FakeProfileLocalDataSource
    ): ProfileLocalDataSource

    @Binds
    @Singleton
    fun bindSubscribableTagsDataSource(
        fake: FakeTagsLocalDataSource
    ): TagsLocalDataSource

    @Binds
    @Singleton
    fun bindOnboardLocalDatasource(
        fake: FakeOnboardLocalDatasource
    ): OnboardLocalDatasource
}