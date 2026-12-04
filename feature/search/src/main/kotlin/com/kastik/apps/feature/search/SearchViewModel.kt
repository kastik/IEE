package com.kastik.apps.feature.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.cachedIn
import com.kastik.apps.core.domain.usecases.GetBookmarkUseCase
import com.kastik.apps.core.domain.usecases.GetFilterOptionsUseCase
import com.kastik.apps.core.domain.usecases.GetFilteredAnnouncementsUseCase
import com.kastik.apps.core.domain.usecases.GetQuickResultsUseCase
import com.kastik.apps.core.ui.topbar.ActiveFilters
import com.kastik.apps.feature.search.navigation.SearchRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@HiltViewModel
internal class SearchViewModel
@Inject
constructor(
    savedStateHandle: SavedStateHandle,
    getFilterOptionsUseCase: GetFilterOptionsUseCase,
    getBookmarkUseCase: GetBookmarkUseCase,
    private val getQuickResultsUseCase: GetQuickResultsUseCase,
    private val getFilteredAnnouncementsUseCase: GetFilteredAnnouncementsUseCase,
) : ViewModel() {

    private val args = savedStateHandle.toRoute<SearchRoute>()
    val searchBarTextFieldState = TextFieldState(initialText = args.query)

    private val _availableFilters = getFilterOptionsUseCase()

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private val _quickSearchResultsState =
        snapshotFlow { searchBarTextFieldState.text }
            .map { it.toString().trim() }
            .debounce(300L)
            .distinctUntilChanged()
            .flatMapLatest { query ->
                getQuickResultsUseCase(query)
            }

    private val _activeFeedFilters =
        MutableStateFlow(
            ActiveFilters(
                committedQuery = args.query,
                selectedTagIds = args.tags.toImmutableList(),
                selectedAuthorIds = args.authors.toImmutableList(),
            )
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchFeedAnnouncements =
        _activeFeedFilters
            .flatMapLatest { activeFilters ->
                getFilteredAnnouncementsUseCase(
                    activeFilters.committedQuery,
                    activeFilters.selectedAuthorIds,
                    activeFilters.selectedTagIds,
                )
            }
            .cachedIn(viewModelScope)

    val uiState =
        combine(
                _availableFilters,
                _activeFeedFilters,
                _quickSearchResultsState,
                getBookmarkUseCase(),
            ) { availableFilters, activeFilters, quickResults, bookmarkedIds ->
                SearchUiState(
                    availableFilters = availableFilters,
                    activeFilters = activeFilters,
                    quickResults = quickResults,
                    bookmarkedIds = bookmarkedIds.toPersistentList(),
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = SearchUiState(),
            )

    fun onSearch(
        query: String,
        tagIds: ImmutableList<Int>,
        authorIds: ImmutableList<Int>,
    ) {
        searchBarTextFieldState.edit {
            delete(0, length)
            append(query)
        }
        _activeFeedFilters.update { filters ->
            filters.copy(
                committedQuery = query,
                selectedTagIds = tagIds.distinct().toImmutableList(),
                selectedAuthorIds = authorIds.distinct().toImmutableList(),
            )
        }
    }
}
