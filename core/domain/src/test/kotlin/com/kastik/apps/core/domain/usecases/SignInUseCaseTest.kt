package com.kastik.apps.core.domain.usecases

import com.google.common.truth.Truth.assertThat
import com.kastik.apps.core.domain.repository.FakeAuthenticationRepository
import com.kastik.apps.core.domain.repository.FakeProfileRepository
import com.kastik.apps.core.domain.repository.FakeTagsRepository
import com.kastik.apps.core.domain.repository.FakeUserPreferencesRepository
import com.kastik.apps.core.domain.service.FakeWorkScheduler
import com.kastik.apps.core.domain.testdata.baseUserPreferences
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SignInUseCaseTest {
    private val fakeWorkScheduler = FakeWorkScheduler()
    private val fakeTagsRepository = FakeTagsRepository()
    private val fakeProfileRepository = FakeProfileRepository()
    private val fakeAuthenticationRepository = FakeAuthenticationRepository()
    private val fakeUserPreferencesRepository =
        FakeUserPreferencesRepository(baseUserPreferences.copy(checkIntervalMinutes = 30))
    private lateinit var signInUseCase: SignInUseCase

    @Before
    fun setup() {
        signInUseCase =
            SignInUseCase(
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
    fun successfulSignInSyncsUserDataAndSchedulesAlertsTest() = runTest {
        val result = signInUseCase("code")

        assertThat(result).isEqualTo(Result.Success(Unit))
        assertThat(fakeAuthenticationRepository.signInCodes).containsExactly("code")
        assertThat(fakeProfileRepository.syncProfileCalls).isEqualTo(1)
        assertThat(fakeTagsRepository.syncSubscribedTagsCalls).isEqualTo(1)
        assertThat(fakeTagsRepository.syncAnnouncementTagsCalls).isEqualTo(1)
        assertThat(fakeTagsRepository.syncSubscribableTagsCalls).isEqualTo(1)
        assertThat(fakeWorkScheduler.scheduledAnnouncementAlertIntervals).containsExactly(30)
    }

    @Test
    fun failedSignInReturnsErrorWithoutSyncingUserDataTest() = runTest {
        fakeAuthenticationRepository.signInResult = Result.Error(NetworkError.Authentication)

        val result = signInUseCase("code")

        assertThat(result).isEqualTo(Result.Error(NetworkError.Authentication))
        assertThat(fakeProfileRepository.syncProfileCalls).isEqualTo(0)
        assertThat(fakeTagsRepository.syncSubscribedTagsCalls).isEqualTo(0)
        assertThat(fakeWorkScheduler.scheduledAnnouncementAlertIntervals).isEmpty()
    }
}
