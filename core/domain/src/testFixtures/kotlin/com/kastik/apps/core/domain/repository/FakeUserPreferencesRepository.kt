package com.kastik.apps.core.domain.repository

import com.kastik.apps.core.domain.testdata.baseUserPreferences
import com.kastik.apps.core.model.aboard.SortType
import com.kastik.apps.core.model.user.SearchScope
import com.kastik.apps.core.model.user.Theme
import com.kastik.apps.core.model.user.UserPreferences
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeUserPreferencesRepository(initialPreferences: UserPreferences = baseUserPreferences) :
    UserPreferencesRepository {

    private val _userPreferences = MutableStateFlow(initialPreferences)
    override val userPreferences = _userPreferences.asStateFlow()

    override suspend fun setSkippedSignIn(isSkipped: Boolean) {
        _userPreferences.update { it.copy(hasSkippedSignedIn = isSkipped) }
    }

    override suspend fun setTheme(theme: Theme) {
        _userPreferences.update { it.copy(theme = theme) }
    }

    override suspend fun setDynamicColor(isEnabled: Boolean) {
        _userPreferences.update { it.copy(isDynamicColorEnabled = isEnabled) }
    }

    override suspend fun setSortType(sortType: SortType) {
        _userPreferences.update { it.copy(sortType = sortType) }
    }

    override suspend fun setSearchScope(searchScope: SearchScope) {
        _userPreferences.update { it.copy(searchScope = searchScope) }
    }

    override suspend fun setForYou(isEnabled: Boolean) {
        _userPreferences.update { it.copy(isForYouEnabled = isEnabled) }
    }

    override suspend fun setFabFilters(areEnabled: Boolean) {
        _userPreferences.update { it.copy(areFabFiltersEnabled = areEnabled) }
    }

    override suspend fun setLastCheckTime(time: Instant?) {
        _userPreferences.update { it.copy(lastNotificationCheckTime = time) }
    }

    override suspend fun setCheckIntervalMinutes(minutes: Int) {
        _userPreferences.update { it.copy(checkIntervalMinutes = minutes) }
    }

    override suspend fun increaseImportantEventCount() {
        _userPreferences.update { it.copy(importantEventCount = it.importantEventCount + 1) }
    }

    override suspend fun resetImportantEventCount() {
        _userPreferences.update { it.copy(importantEventCount = 0) }
    }
}
