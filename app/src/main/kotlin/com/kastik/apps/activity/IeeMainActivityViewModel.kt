package com.kastik.apps.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kastik.apps.core.domain.usecases.GetHasFinishedOnboardUseCase
import com.kastik.apps.core.domain.usecases.GetUserPreferencesUseCase
import com.kastik.apps.core.domain.usecases.RestoreSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class IeeMainActivityViewModel
@Inject
constructor(
    getUserPreferencesUseCase: GetUserPreferencesUseCase,
    getHasFinishedOnboardUseCase: GetHasFinishedOnboardUseCase,
    private val restoreSessionUseCase: RestoreSessionUseCase,
) : ViewModel() {

    init {
        viewModelScope.launch {
            restoreSessionUseCase()
        }
    }

    val mainActivityState: StateFlow<IeeMainActivityUiState> =
        combine(
                getUserPreferencesUseCase(),
                getHasFinishedOnboardUseCase(),
            ) { userPreferences, hasFinishedOnboarding ->
                IeeMainActivityUiState.Loaded(
                    theme = userPreferences.theme,
                    dynamicColor = userPreferences.isDynamicColorEnabled,
                    hasFinishedOnboarding = hasFinishedOnboarding,
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = IeeMainActivityUiState.Loading,
            )
}
