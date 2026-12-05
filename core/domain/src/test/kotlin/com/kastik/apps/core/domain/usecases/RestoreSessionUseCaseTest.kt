package com.kastik.apps.core.domain.usecases

import com.google.common.truth.Truth.assertThat
import com.kastik.apps.core.domain.repository.FakeAuthenticationRepository
import com.kastik.apps.core.domain.repository.FakeProfileRepository
import com.kastik.apps.core.domain.repository.FakeTagsRepository
import com.kastik.apps.core.domain.repository.FakeUserPreferencesRepository
import com.kastik.apps.core.domain.service.FakeWorkScheduler
import com.kastik.apps.core.domain.testdata.baseUserPreferences
import com.kastik.apps.core.model.auth.SessionRestoreResult
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class RestoreSessionUseCaseTest {
    private val fakeWorkScheduler = FakeWorkScheduler()
    private val fakeTagsRepository = FakeTagsRepository()
    private val fakeProfileRepository = FakeProfileRepository()
    private val fakeAuthenticationRepository = FakeAuthenticationRepository()
    private val fakeUserPreferencesRepository = FakeUserPreferencesRepository()
    private lateinit var restoreSessionUseCase: RestoreSessionUseCase

    @Before
    fun setup() {
        restoreSessionUseCase =
            RestoreSessionUseCase(
                authenticationRepository = fakeAuthenticationRepository,
                syncSignedInUserDataUseCase =
                    SyncSignedInUserDataUseCase(
                        workScheduler = fakeWorkScheduler,
                        tagsRepository = fakeTagsRepository,
                        profileRepository = fakeProfileRepository,
                        userPreferencesRepository = fakeUserPreferencesRepository,
                    ),
            )
    }

    @Test
    fun restoredSessionSyncsUserDataAndSchedulesAlertsTest() = runTest {
        fakeAuthenticationRepository.restoreSessionResult =
            Result.Success(SessionRestoreResult.Restored)

        val result = restoreSessionUseCase()

        assertThat(result).isEqualTo(Result.Success(SessionRestoreResult.Restored))
        assertThat(fakeProfileRepository.syncProfileCalls).isEqualTo(1)
        assertThat(fakeTagsRepository.syncSubscribedTagsCalls).isEqualTo(1)
        assertThat(fakeTagsRepository.syncAnnouncementTagsCalls).isEqualTo(1)
        assertThat(fakeTagsRepository.syncSubscribableTagsCalls).isEqualTo(1)
        assertThat(fakeWorkScheduler.scheduledAnnouncementAlertIntervals)
            .containsExactly(baseUserPreferences.checkIntervalMinutes)
    }

    @Test
    fun noBackupDoesNotSyncUserDataTest() = runTest {
        fakeAuthenticationRepository.restoreSessionResult =
            Result.Success(SessionRestoreResult.NoBackup)

        val result = restoreSessionUseCase()

        assertThat(result).isEqualTo(Result.Success(SessionRestoreResult.NoBackup))
        assertNoUserDataSynced()
    }

    @Test
    fun alreadySignedInDoesNotSyncUserDataTest() = runTest {
        fakeAuthenticationRepository.restoreSessionResult =
            Result.Success(SessionRestoreResult.AlreadySignedIn)

        val result = restoreSessionUseCase()

        assertThat(result).isEqualTo(Result.Success(SessionRestoreResult.AlreadySignedIn))
        assertNoUserDataSynced()
    }

    @Test
    fun restoreErrorIsReturnedWithoutSyncingUserDataTest() = runTest {
        fakeAuthenticationRepository.restoreSessionResult = Result.Error(NetworkError.Connection)

        val result = restoreSessionUseCase()

        assertThat(result).isEqualTo(Result.Error(NetworkError.Connection))
        assertNoUserDataSynced()
    }

    private fun assertNoUserDataSynced() {
        assertThat(fakeProfileRepository.syncProfileCalls).isEqualTo(0)
        assertThat(fakeTagsRepository.syncSubscribedTagsCalls).isEqualTo(0)
        assertThat(fakeTagsRepository.syncAnnouncementTagsCalls).isEqualTo(0)
        assertThat(fakeTagsRepository.syncSubscribableTagsCalls).isEqualTo(0)
        assertThat(fakeWorkScheduler.scheduledAnnouncementAlertIntervals).isEmpty()
    }
}
