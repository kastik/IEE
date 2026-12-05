package com.kastik.apps.core.domain.repository

import com.kastik.apps.core.model.aboard.Profile
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeProfileRepository : ProfileRepository {

    private val _profile = MutableStateFlow<Profile?>(null)
    override val profile = _profile.asStateFlow()

    var syncProfileResult: Result<Unit, NetworkError> = Result.Success(Unit)

    var syncProfileCalls = 0
        private set

    var clearProfileCalls = 0
        private set

    fun setProfile(profile: Profile?) {
        _profile.value = profile
    }

    override suspend fun syncProfile(): Result<Unit, NetworkError> {
        syncProfileCalls++
        return syncProfileResult
    }

    override suspend fun clearProfile() {
        clearProfileCalls++
        _profile.value = null
    }
}
