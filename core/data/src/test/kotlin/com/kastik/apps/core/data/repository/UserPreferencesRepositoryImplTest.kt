package com.kastik.apps.core.data.repository

import com.google.common.truth.Truth.assertThat
import com.kastik.apps.core.data.mappers.toSearchScopeProto
import com.kastik.apps.core.data.mappers.toSortTypeProto
import com.kastik.apps.core.data.mappers.toThemeProto
import com.kastik.apps.core.data.mappers.toTimestamp
import com.kastik.apps.core.data.mappers.toUserPreferences
import com.kastik.apps.core.datastore.datasource.FakePreferencesLocalDataSource
import com.kastik.apps.core.datastore.testdata.baseUserPreferencesProto
import com.kastik.apps.core.model.aboard.SortType
import com.kastik.apps.core.model.user.SearchScope
import com.kastik.apps.core.model.user.Theme
import kotlin.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class UserPreferencesRepositoryImplTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var preferencesRepositoryImpl: UserPreferencesRepositoryImpl
    private lateinit var fakePreferencesLocalDataSource: FakePreferencesLocalDataSource

    @Before
    fun setup() {
        fakePreferencesLocalDataSource = FakePreferencesLocalDataSource()
        preferencesRepositoryImpl =
            UserPreferencesRepositoryImpl(
                preferencesLocalDataSource = fakePreferencesLocalDataSource,
                ioDispatcher = testDispatcher,
            )
    }

    @Test
    fun userPreferencesFlowEmitsMappedDomainPreferences() =
        runTest(testDispatcher) {
            val result = preferencesRepositoryImpl.userPreferences.first()

            assertThat(result).isEqualTo(baseUserPreferencesProto.toUserPreferences())
        }

    @Test
    fun setSkippedSignInUpdatesLocalDataSource() =
        runTest(testDispatcher) {
            preferencesRepositoryImpl.setSkippedSignIn(true)

            val userPreferences = fakePreferencesLocalDataSource.userPreferences.value
            val result = userPreferences.hasSkippedSignIn
            assertThat(result).isTrue()
        }

    @Test
    fun setThemeUpdatesLocalDataSource() =
        runTest(testDispatcher) {
            val theme = Theme.DARK

            preferencesRepositoryImpl.setTheme(theme)

            val userPreferences = fakePreferencesLocalDataSource.userPreferences.value
            assertThat(userPreferences.theme).isEqualTo(theme.toThemeProto())
        }

    @Test
    fun setDynamicColorUpdatesLocalDataSource() =
        runTest(testDispatcher) {
            preferencesRepositoryImpl.setDynamicColor(true)

            val userPreferences = fakePreferencesLocalDataSource.userPreferences.value
            assertThat(userPreferences.isDynamicColorEnabled).isTrue()
        }

    @Test
    fun setSortTypeUpdatesLocalDataSource() =
        runTest(testDispatcher) {
            val sortType = SortType.Priority

            preferencesRepositoryImpl.setSortType(sortType)

            val userPreferences = fakePreferencesLocalDataSource.userPreferences.value
            assertThat(userPreferences.sortType).isEqualTo(sortType.toSortTypeProto())
        }

    @Test
    fun setSearchScopeUpdatesLocalDataSource() =
        runTest(testDispatcher) {
            val searchScope = SearchScope.TitleAndBody

            preferencesRepositoryImpl.setSearchScope(searchScope)

            val userPreferences = fakePreferencesLocalDataSource.userPreferences.value
            assertThat(userPreferences.searchScope).isEqualTo(searchScope.toSearchScopeProto())
        }

    @Test
    fun setForYouUpdatesLocalDataSource() =
        runTest(testDispatcher) {
            preferencesRepositoryImpl.setForYou(true)

            val userPreferences = fakePreferencesLocalDataSource.userPreferences.value
            assertThat(userPreferences.isForYouEnabled).isTrue()
        }

    @Test
    fun setFabFiltersUpdatesLocalDataSource() =
        runTest(testDispatcher) {
            preferencesRepositoryImpl.setFabFilters(true)

            val userPreferences = fakePreferencesLocalDataSource.userPreferences.value
            assertThat(userPreferences.areFabFiltersEnabled).isTrue()
        }

    @Test
    fun setLastCheckTimeWithValidInstantUpdatesLocalDataSource() =
        runTest(testDispatcher) {
            val now = Clock.System.now()

            preferencesRepositoryImpl.setLastCheckTime(now)

            val userPreferences = fakePreferencesLocalDataSource.userPreferences.value
            assertThat(userPreferences.lastCheckTime).isEqualTo(now.toTimestamp())
        }

    @Test
    fun setCheckIntervalMinutesUpdatesLocalDataSource() =
        runTest(testDispatcher) {
            val minutes = 15

            preferencesRepositoryImpl.setCheckIntervalMinutes(minutes)

            val userPreferences = fakePreferencesLocalDataSource.userPreferences.value
            assertThat(userPreferences.checkIntervalMinutes).isEqualTo(minutes)
        }

    @Test
    fun increaseImportantEventCountIncrementsLocalDataSourceCounter() =
        runTest(testDispatcher) {
            val initialCount =
                fakePreferencesLocalDataSource.userPreferences.value.importantEventCount
            assertThat(initialCount).isEqualTo(0)

            preferencesRepositoryImpl.increaseImportantEventCount()
            preferencesRepositoryImpl.increaseImportantEventCount()

            val updatedCount =
                fakePreferencesLocalDataSource.userPreferences.value.importantEventCount
            assertThat(updatedCount).isEqualTo(2)
        }

    @Test
    fun resetImportantEventCountResetsLocalDataSourceCounter() =
        runTest(testDispatcher) {
            preferencesRepositoryImpl.increaseImportantEventCount()
            assertThat(fakePreferencesLocalDataSource.userPreferences.value.importantEventCount)
                .isEqualTo(1)

            preferencesRepositoryImpl.resetImportantEventCount()

            val updatedCount =
                fakePreferencesLocalDataSource.userPreferences.value.importantEventCount
            assertThat(updatedCount).isEqualTo(0)
        }
}
