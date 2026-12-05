package com.kastik.apps.core.model.auth

sealed interface SessionRestoreResult {
    data object Restored : SessionRestoreResult

    data object NoBackup : SessionRestoreResult

    data object AlreadySignedIn : SessionRestoreResult
}
