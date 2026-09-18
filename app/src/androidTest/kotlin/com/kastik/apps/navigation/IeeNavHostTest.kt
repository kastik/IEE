package com.kastik.apps.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import androidx.work.testing.WorkManagerTestInitHelper
import com.kastik.apps.IeeTestActivity
import com.kastik.apps.core.analytics.NoOpAnalytics
import com.kastik.apps.core.datastore.datasource.OnboardLocalDatasource
import com.kastik.apps.core.designsystem.extensions.LocalAnalytics
import com.kastik.apps.core.domain.repository.OnboardRepository
import com.kastik.apps.feature.home.navigation.HomeRoute
import com.kastik.apps.feature.onboarding.navigation.OnboardRoute
import com.kastik.apps.feature.search.navigation.SearchRoute
import com.kastik.apps.feature.search.navigation.navigateToSearch
import com.kastik.apps.feature.settings.navigation.SettingsRoute
import com.kastik.apps.feature.settings.navigation.navigateToSettings
import com.kastik.apps.feature.profile.navigation.ProfileRoute
import com.kastik.apps.feature.profile.navigation.navigateToProfile
import com.kastik.apps.feature.announcement.navigation.AnnouncementRoute
import com.kastik.apps.feature.announcement.navigation.navigateToAnnouncement
import com.kastik.apps.feature.licenses.navigation.LicensesRoute
import com.kastik.apps.feature.licenses.navigation.navigateToLicences
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.inject.Inject

@HiltAndroidTest
class IeeNavHostTest {


    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<IeeTestActivity>(ComposeUiTestConfig())

    lateinit var navController: TestNavHostController

    @Before
    fun setup() {
        WorkManagerTestInitHelper.initializeTestWorkManager(
            ApplicationProvider.getApplicationContext()
        )
        hiltRule.inject()

        composeTestRule.setContent {
            val context = LocalContext.current
            navController = TestNavHostController(context)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            CompositionLocalProvider(LocalAnalytics provides NoOpAnalytics) {
                IeeNavHost(hasFinishedOnboarding = true, navController = navController)
            }
        }
    }

    @Test
    fun appNavHost_verifyStartDestination_whenFinishedOnboarding_isHome() {
        val currentDestination = navController.currentBackStackEntry?.destination
        assertTrue(currentDestination?.hasRoute<HomeRoute>() == true)
    }

    @Test
    fun appNavHost_verifyStartDestination_whenNotFinishedOnboarding_isOnboard() {
        val currentDestination = navController.currentBackStackEntry?.destination
        assertTrue(currentDestination?.hasRoute<OnboardRoute>() == true)
    }

    @Test
    fun appNavHost_verifyNavigateToSearch_fromHome() {
        navController.navigateToSearch(query = "test query")
        val currentDestination = navController.currentBackStackEntry?.destination
        assertTrue(currentDestination?.hasRoute<SearchRoute>() == true)
    }

    @Test
    fun appNavHost_verifyNavigateToSettings_fromHome() {
        val initDestination = navController.currentBackStackEntry?.destination
        println(" initDestination is $initDestination")
        composeTestRule
            .onNodeWithContentDescription("Settings")
            .performClick()

        val currentDestination = navController.currentBackStackEntry?.destination
        println(" currentDestination is $currentDestination")
        assertTrue(currentDestination!!.hasRoute<SettingsRoute>())
    }

    @Test
    fun appNavHost_verifyNavigateToProfile_fromHome() {
        composeTestRule
            .onNodeWithContentDescription("Profile")
            .performClick()

        val currentDestination = navController.currentBackStackEntry?.destination
        assertTrue(currentDestination?.hasRoute<ProfileRoute>() == true)
    }

    @Test
    fun appNavHost_verifyNavigateToAnnouncement_fromHome() {
        navController.navigateToAnnouncement(announcementId = 123)
        val currentDestination = navController.currentBackStackEntry?.destination
        assertTrue(currentDestination?.hasRoute<AnnouncementRoute>() == true)
    }

    @Test
    fun appNavHost_verifyNavigateToLicenses_fromSettings() {
        navController.navigateToSettings()
        navController.navigateToLicences()
        val currentDestination = navController.currentBackStackEntry?.destination
        assertTrue(currentDestination?.hasRoute<LicensesRoute>() == true)
    }

}