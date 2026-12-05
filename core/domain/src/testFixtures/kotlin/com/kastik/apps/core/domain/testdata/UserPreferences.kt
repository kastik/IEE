package com.kastik.apps.core.domain.testdata

import com.kastik.apps.core.model.aboard.SortType
import com.kastik.apps.core.model.user.SearchScope
import com.kastik.apps.core.model.user.Theme
import com.kastik.apps.core.model.user.UserPreferences

val baseUserPreferences =
    UserPreferences(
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
