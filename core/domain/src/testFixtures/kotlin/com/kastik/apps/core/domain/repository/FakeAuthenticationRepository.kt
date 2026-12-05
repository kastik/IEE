package com.kastik.apps.core.domain.repository

import com.kastik.apps.core.model.auth.SessionRestoreResult
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAuthenticationRepository : AuthenticationRepository {

    private val _isSignedIn = MutableStateFlow(false)
    override val isSignedIn = _isSignedIn.asStateFlow()

    var signInResult: Result<Unit, NetworkError> = Result.Success(Unit)
    var restoreSessionResult: Result<SessionRestoreResult, NetworkError> =
        Result.Success(SessionRestoreResult.NoBackup)

    val signInCodes = mutableListOf<String>()

    var restoreSessionCalls = 0
        private set

    var signOutCalls = 0
        private set

    fun setIsSignedIn(isSignedIn: Boolean) {
        _isSignedIn.value = isSignedIn
    }

    override suspend fun signIn(code: String): Result<Unit, NetworkError> {
        signInCodes += code
        if (signInResult is Result.Success) {
            _isSignedIn.value = true
        }
        return signInResult
    }

    override suspend fun restoreSessionFromBackup(): Result<SessionRestoreResult, NetworkError> {
        restoreSessionCalls++
        if (restoreSessionResult == Result.Success(SessionRestoreResult.Restored)) {
            _isSignedIn.value = true
        }
        return restoreSessionResult
    }

    override suspend fun signOut() {
        signOutCalls++
        _isSignedIn.value = false
    }
}
