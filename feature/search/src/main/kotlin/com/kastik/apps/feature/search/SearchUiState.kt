package com.kastik.apps.feature.search

import com.kastik.apps.core.model.search.FilterOptions
import com.kastik.apps.core.model.search.QuickResults
import com.kastik.apps.core.ui.topbar.ActiveFilters
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

internal data class SearchUiState(
    val activeFilters: ActiveFilters = ActiveFilters(),
    val availableFilters: FilterOptions = FilterOptions(),
    val quickResults: QuickResults = QuickResults(),
    val bookmarkedIds: PersistentList<Int> = persistentListOf(),
)
