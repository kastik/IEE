package com.kastik.apps.feature.home.navigation

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class HomeTab {
    HOME,
    FOR_YOU,
    BOOKMARKS,
}
