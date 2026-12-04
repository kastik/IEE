package com.kastik.apps.feature.home

import com.kastik.apps.core.model.search.FilterOptions
import com.kastik.apps.core.model.search.QuickResults
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

internal data class HomeUiState(
    val userId: String? = null,
    val isSignedIn: Boolean = false,
    val showSignInNotice: Boolean = false,
    val availableFilters: FilterOptions = FilterOptions(),
    val quickResults: QuickResults = QuickResults(),
    val enableForYou: Boolean = false,
    val enableBookmarks: Boolean = false,
    val enableFabFilters: Boolean = false,
    val bookmarkedIds: PersistentList<Int> = persistentListOf(),
    val isSyncingBookmarks: Boolean = false,
    val bookmarksSyncFailed: Boolean = false,
)
