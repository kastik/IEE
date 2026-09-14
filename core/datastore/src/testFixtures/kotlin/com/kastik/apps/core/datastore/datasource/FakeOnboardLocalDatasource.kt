package com.kastik.apps.core.datastore.datasource

import com.kastik.apps.core.datastore.proto.OnboardStageProto
import com.kastik.apps.core.datastore.proto.StageProto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class FakeOnboardLocalDatasource @Inject constructor(

) : OnboardLocalDatasource {

    private val _currentState =
        MutableStateFlow<OnboardStageProto>(OnboardStageProto.getDefaultInstance())

    override val currentState: Flow<OnboardStageProto> = _currentState.asStateFlow()

    override suspend fun setOnboardStage(stage: StageProto) {
        _currentState.update {
            it.toBuilder().setCurrentStage(stage).build()
        }
    }

    override suspend fun setHasOnboarded(hasOnboarded: Boolean) {
        _currentState.update {
            it.toBuilder().setHasFinishedOnboard(hasOnboarded).build()
        }
    }
}