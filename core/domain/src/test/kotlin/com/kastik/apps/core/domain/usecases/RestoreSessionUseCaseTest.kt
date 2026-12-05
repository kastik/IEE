package com.kastik.apps.core.domain.usecases

import com.kastik.apps.core.domain.repository.AuthenticationRepository
import com.kastik.apps.core.domain.repository.ProfileRepository
import com.kastik.apps.core.domain.repository.TagsRepository
import com.kastik.apps.core.domain.repository.UserPreferencesRepository
import com.kastik.apps.core.domain.service.WorkScheduler
import com.kastik.apps.core.model.aboard.SortType
import com.kastik.apps.core.model.error.NetworkError
import com.kastik.apps.core.model.result.Result
import com.kastik.apps.core.model.user.SearchScope
import com.kastik.apps.core.model.user.Theme
import com.kastik.apps.core.model.user.UserPreferences
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class RestoreSessionUseCaseTest {
    private val workScheduler: WorkScheduler = mockk(relaxed = true)
    private val tagsRepository: TagsRepository = mockk(relaxed = true)
    private val profileRepository: ProfileRepository = mockk(relaxed = true)
    private val authenticationRepository: AuthenticationRepository = mockk(relaxed = true)
    private val userPreferencesRepository: UserPreferencesRepository = mockk(relaxed = true)

    private val testUserPreferences = UserPreferences(
        theme = Theme.FOLLOW_SYSTEM,
        isDynamicColorEnabled = false,
        sortType = SortType.DESC,
        searchScope = SearchScope.TitleAndBody,
        isForYouEnabled = true,
        areFabFiltersEnabled = true,
        checkIntervalMinutes = 15,
        hasSkippedSignedIn = false,
        importantEventCount = 0,
        lastNotificationCheckTime = null,
    )

    private lateinit var restoreSessionUseCase: RestoreSessionUseCase

    @Before
    fun setup() {
        restoreSessionUseCase =
            RestoreSessionUseCase(
                workScheduler = workScheduler,
                tagsRepository = tagsRepository,
                profileRepository = profileRepository,
                authenticationRepository = authenticationRepository,
                userPreferencesRepository = userPreferencesRepository,
            )
    }

    @Test
    fun whenUserIsAlreadySignedInRestoreSessionIsNoOp() = runTest {
        coEvery { authenticationRepository.isSignedIn } returns flowOf(true)

        val result = restoreSessionUseCase()

        assertTrue(result is Result.Success)
        assertEquals(false, (result as Result.Success).data)
        coVerify(exactly = 0) { authenticationRepository.restoreSessionFromBackup() }
    }

    @Test
    fun whenRestoreSessionFromBackupSucceedsSyncsUserDataAndSchedulesAlerts() = runTest {
        coEvery { authenticationRepository.isSignedIn } returns flowOf(false)
        coEvery { authenticationRepository.restoreSessionFromBackup() } returns Result.Success(true)
        coEvery { userPreferencesRepository.userPreferences } returns flowOf(testUserPreferences)

        val result = restoreSessionUseCase()

        assertTrue(result is Result.Success)
        assertEquals(true, (result as Result.Success).data)
        coVerify(exactly = 1) { profileRepository.syncProfile() }
        coVerify(exactly = 1) { tagsRepository.syncSubscribedTags() }
        coVerify(exactly = 1) { workScheduler.scheduleAnnouncementAlerts(any()) }
    }

    @Test
    fun whenRestoreSessionReturnsFalseDoesNotSyncProfile() = runTest {
        coEvery { authenticationRepository.isSignedIn } returns flowOf(false)
        coEvery { authenticationRepository.restoreSessionFromBackup() } returns Result.Success(false)

        val result = restoreSessionUseCase()

        assertTrue(result is Result.Success)
        assertEquals(false, (result as Result.Success).data)
        coVerify(exactly = 0) { profileRepository.syncProfile() }
    }

    @Test
    fun whenRestoreSessionReturnsErrorReturnsNetworkError() = runTest {
        coEvery { authenticationRepository.isSignedIn } returns flowOf(false)
        coEvery { authenticationRepository.restoreSessionFromBackup() } returns Result.Error(NetworkError.Connection)

        val result = restoreSessionUseCase()

        assertTrue(result is Result.Error)
        assertEquals(NetworkError.Connection, (result as Result.Error).error)
        coVerify(exactly = 0) { profileRepository.syncProfile() }
    }
}
