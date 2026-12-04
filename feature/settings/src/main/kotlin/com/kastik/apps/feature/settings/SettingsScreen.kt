package com.kastik.apps.feature.settings

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.kastik.apps.core.common.extensions.launchUrl
import com.kastik.apps.core.designsystem.component.IeeDialog
import com.kastik.apps.core.designsystem.component.IeeIconToolTip
import com.kastik.apps.core.designsystem.component.IeePreview
import com.kastik.apps.core.designsystem.component.IeeSliderThumbToolTip
import com.kastik.apps.core.designsystem.component.IeeSwitchRow
import com.kastik.apps.core.designsystem.extensions.LocalAnalytics
import com.kastik.apps.core.designsystem.extensions.TrackScreenViewEvent
import com.kastik.apps.core.model.aboard.SortType
import com.kastik.apps.core.model.user.SearchScope
import com.kastik.apps.core.model.user.Theme
import com.kastik.apps.core.ui.extensions.logButtonClick
import com.kastik.apps.core.ui.extensions.logCheckIntervalMinutesPreferenceChanged
import com.kastik.apps.core.ui.extensions.logDynamicColorPreferenceChanged
import com.kastik.apps.core.ui.extensions.logFabFiltersPreferenceChanged
import com.kastik.apps.core.ui.extensions.logForYouPreferenceChanged
import com.kastik.apps.core.ui.extensions.logSearchScopePreferenceChanged
import com.kastik.apps.core.ui.extensions.logSortTypePreferenceChanged
import com.kastik.apps.core.ui.extensions.logThemePreferenceChanged
import com.kastik.apps.core.ui.placeholder.LoadingContent
import kotlin.math.roundToInt
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Composable
internal fun SettingsRoute(
    navigateToLicenses: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {

    TrackScreenViewEvent(
        screenClass = "settings_route",
        screenName = "settings_screen",
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = uiState,
        contentKey = { state -> state::class },
    ) { state ->
        when (state) {
            is SettingsUiState.Loading -> {
                SettingsScreenLoading()
            }

            is SettingsUiState.Success -> {
                SettingsScreenSuccess(
                    theme = state.theme,
                    onThemeChange = viewModel::setTheme,
                    sortType = state.sortType,
                    onSortTypeChange = viewModel::setSortType,
                    searchScope = state.searchScope,
                    onSearchScopeChange = viewModel::setSearchScope,
                    dynamicColor = state.isDynamicColorEnabled,
                    onDynamicColorChange = viewModel::setDynamicColor,
                    forYouEnabled = state.isForYouEnabled,
                    isForYouAvailable = state.isForYouAvailable,
                    onForYouChange = viewModel::setEnableForYou,
                    fabFiltersDisabled = state.areFabFiltersEnabled,
                    onFabFiltersChange = viewModel::setFabFilters,
                    announcementCheckIntervalMinutes = state.announcementCheckIntervalMinutes,
                    isAnnouncementCheckIntervalAvailable =
                        state.isAnnouncementCheckIntervalAvailable,
                    setAnnouncementCheckIntervalMinutes =
                        viewModel::setAnnouncementCheckIntervalMinutes,
                    areNotificationsAllowed = state.areNotificationsAllowed,
                    bookmarksCount = state.bookmarksCount,
                    onClearBookmarks = viewModel::clearBookmarks,
                    navigateToLicenses = navigateToLicenses,
                )
            }
        }
    }
}

@Composable
private fun SettingsScreenLoading() {
    LoadingContent(modifier = Modifier.fillMaxSize())
}

@Composable
private fun SettingsScreenSuccess(
    theme: Theme,
    onThemeChange: (Theme) -> Unit = {},
    sortType: SortType,
    onSortTypeChange: (SortType) -> Unit = {},
    searchScope: SearchScope,
    onSearchScopeChange: (SearchScope) -> Unit = {},
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit = {},
    forYouEnabled: Boolean,
    isForYouAvailable: Boolean,
    onForYouChange: (Boolean) -> Unit = {},
    fabFiltersDisabled: Boolean,
    onFabFiltersChange: (Boolean) -> Unit = {},
    announcementCheckIntervalMinutes: Int,
    isAnnouncementCheckIntervalAvailable: Boolean,
    setAnnouncementCheckIntervalMinutes: (Int) -> Unit = {},
    areNotificationsAllowed: Boolean,
    bookmarksCount: Int,
    onClearBookmarks: () -> Unit = {},
    navigateToLicenses: () -> Unit = {},
) {

    val context = LocalContext.current
    val analytics = LocalAnalytics.current

    val versionName = remember {
        try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.versionName
        } catch (e: Exception) {
            Log.e("SettingsScreenSuccess", "Something went wrong getting packagename", e)
            "Unknown"
        }
    }

    var showClearBookmarksDialog by rememberSaveable { mutableStateOf(false) }

    if (showClearBookmarksDialog) {
        IeeDialog(
            icon = Icons.Default.DeleteSweep,
            title = stringResource(R.string.clear_bookmarks_dialog_title),
            text = stringResource(R.string.clear_bookmarks_dialog_body),
            confirmText = stringResource(R.string.clear_bookmarks_dialog_confirm),
            onConfirm = {
                analytics.logButtonClick("dialog_clear_bookmarks_confirm")
                onClearBookmarks()
                showClearBookmarksDialog = false
            },
            dismissText = stringResource(R.string.clear_bookmarks_dialog_dismiss),
            onDismiss = {
                analytics.logButtonClick("dialog_clear_bookmarks_dismiss")
                showClearBookmarksDialog = false
            },
        )
    }

    Scaffold(contentWindowInsets = WindowInsets()) { paddingValues ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
                    .testTag("settings:content"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Text(
                text = stringResource(R.string.title_feed_options),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(size = 20.dp),
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
            ) {
                Column {
                    Column(
                        modifier =
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.sort_by_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(8.dp))
                        SettingSegmentedButton(
                            selected = sortType,
                            options = SortType.entries.toImmutableList(),
                            label = {
                                when (it) {
                                    SortType.Priority ->
                                        stringResource(R.string.sort_by_priority_label)
                                    SortType.DESC ->
                                        stringResource(R.string.sort_by_descending_label)
                                    SortType.ASC -> stringResource(R.string.sort_by_ascending_label)
                                }
                            },
                            onSelected = { newSortType ->
                                onSortTypeChange(newSortType)
                                analytics.logSortTypePreferenceChanged(newSortType.name)
                            },
                        )
                    }
                    HorizontalDivider()
                    IeeSwitchRow(
                        title = stringResource(R.string.for_you_label),
                        subtitle =
                            if (isForYouAvailable)
                                stringResource(R.string.for_you_available_description)
                            else stringResource(R.string.for_you_unavailable_description),
                        enabled = isForYouAvailable,
                        checked = forYouEnabled,
                        onCheckedChange = { enabled ->
                            onForYouChange(enabled)
                            analytics.logForYouPreferenceChanged(enabled)
                        },
                    )
                    HorizontalDivider()
                    IeeSwitchRow(
                        title = stringResource(R.string.fab_filters_label),
                        subtitle = stringResource(R.string.fab_filters_description),
                        checked = fabFiltersDisabled,
                        onCheckedChange = { enabled ->
                            analytics.logFabFiltersPreferenceChanged(enabled)
                            onFabFiltersChange(enabled)
                        },
                    )
                }
            }

            Text(
                text = stringResource(R.string.title_search_options),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(size = 20.dp),
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.search_in_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        IeeIconToolTip(
                            tooltipTitle = {
                                Text(
                                    text = stringResource(R.string.search_in_warning_title),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            tooltipBody = {
                                Text(
                                    text = stringResource(R.string.search_in_warning_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                )
                            },
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    SettingSegmentedButton(
                        selected = searchScope,
                        options = SearchScope.entries.toImmutableList(),
                        label = {
                            when (it) {
                                SearchScope.Title -> stringResource(R.string.search_in_title_label)
                                SearchScope.Body -> stringResource(R.string.search_in_body_label)
                                SearchScope.TitleAndBody ->
                                    stringResource(R.string.search_in_both_label)
                            }
                        },
                        onSelected = { newSearchScope ->
                            onSearchScopeChange(newSearchScope)
                            analytics.logSearchScopePreferenceChanged(newSearchScope.name)
                        },
                    )
                }
            }

            Text(
                text = stringResource(R.string.title_bookmarks),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(size = 20.dp),
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
            ) {
                Column {
                    SettingActionRow(
                        title = stringResource(R.string.clear_bookmarks_label),
                        subtitle =
                            if (bookmarksCount > 0)
                                pluralStringResource(
                                    R.plurals.clear_bookmarks_description,
                                    bookmarksCount,
                                    bookmarksCount,
                                )
                            else stringResource(R.string.clear_bookmarks_empty_description),
                        enabled = bookmarksCount > 0,
                        onClick = {
                            analytics.logButtonClick("clear_bookmarks")
                            showClearBookmarksDialog = true
                        },
                    )
                }
            }

            Text(
                text = stringResource(R.string.title_appearance),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(size = 20.dp),
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
            ) {
                Column {
                    Column(
                        modifier =
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.theme_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(8.dp))
                        SettingSegmentedButton(
                            selected = theme,
                            options = Theme.entries.toImmutableList(),
                            label = {
                                when (it) {
                                    Theme.FOLLOW_SYSTEM ->
                                        stringResource(R.string.theme_system_label)
                                    Theme.LIGHT -> stringResource(R.string.theme_light_label)
                                    Theme.DARK -> stringResource(R.string.theme_dark_label)
                                }
                            },
                            onSelected = { newTheme ->
                                onThemeChange(newTheme)
                                analytics.logThemePreferenceChanged(newTheme.name)
                            },
                        )
                    }
                    HorizontalDivider()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        IeeSwitchRow(
                            title = stringResource(R.string.dynamic_color_label),
                            subtitle = stringResource(R.string.dynamic_color_description),
                            checked = dynamicColor,
                            onCheckedChange = { enabled ->
                                analytics.logDynamicColorPreferenceChanged(enabled)
                                onDynamicColorChange(enabled)
                            },
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.title_notifications),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
            ) {
                Column {
                    IeeSwitchRow(
                        title = stringResource(R.string.push_notifications_label),
                        subtitle = stringResource(R.string.push_notifications_description),
                        checked = areNotificationsAllowed,
                        onCheckedChange = {
                            analytics.logButtonClick("push_notifications_system_settings")
                            val intent =
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                            context.startActivity(intent)
                        },
                    )
                    HorizontalDivider()
                    SettingsSliderRow(
                        title = stringResource(R.string.announcement_check_interval_label),
                        steps = 46,
                        initialValue = announcementCheckIntervalMinutes.toFloat(),
                        valueRange = 15f..720f,
                        enabled = isAnnouncementCheckIntervalAvailable,
                        description =
                            if (!isAnnouncementCheckIntervalAvailable)
                                stringResource(
                                    R.string.announcement_check_interval_unavailable_description
                                )
                            else null,
                        tooltipEnabled = isAnnouncementCheckIntervalAvailable,
                        tooltipTitle =
                            stringResource(R.string.announcement_check_interval_warning_title),
                        tooltipBody =
                            stringResource(R.string.announcement_check_interval_warning_body),
                        valueFormatter = { formatInterval(it) },
                        onValueChangeFinished = { minutes ->
                            setAnnouncementCheckIntervalMinutes(minutes)
                            analytics.logCheckIntervalMinutesPreferenceChanged(minutes)
                        },
                    )
                }
            }

            Text(
                text = stringResource(R.string.title_about),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors =
                    CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
            ) {
                Column {
                    SettingNavigationRow(
                        title = stringResource(R.string.about_app_label),
                        subtitle = "${stringResource(R.string.about_app_description)} $versionName",
                        onClick = {
                            analytics.logButtonClick("about_app_github")
                            context.launchUrl("https://github.com/kastik/IEE")
                        },
                    )
                    HorizontalDivider()
                    SettingNavigationRow(
                        title = stringResource(R.string.open_source_label),
                        onClick = {
                            analytics.logButtonClick("open_source_licenses")
                            navigateToLicenses()
                        },
                    )
                    HorizontalDivider()
                    SettingNavigationRow(
                        title = stringResource(R.string.discord_label),
                        onClick = {
                            analytics.logButtonClick("discord_channel")
                            context.launchUrl(
                                "https://discord.com/channels/693584494862794822/1473065482058993765"
                            )
                        },
                    )
                }
            }
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SettingSegmentedButton(
    selected: T,
    options: ImmutableList<T>,
    label: @Composable (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val vibrator = LocalHapticFeedback.current

    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = selected == option,
                onClick = {
                    vibrator.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSelected(option)
                },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
            ) {
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.labelMedium,
                    color =
                        if (selected == option) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun formatInterval(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    val hoursString = pluralStringResource(R.plurals.announcement_check_interval_hours, hours)
    val minutesString = stringResource(R.string.announcement_check_interval_minutes)
    return "$hours $hoursString, $minutes $minutesString"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSliderRow(
    title: String,
    steps: Int,
    initialValue: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    description: String? = null,
    tooltipEnabled: Boolean = true,
    tooltipTitle: String,
    tooltipBody: String,
    valueFormatter: @Composable (Int) -> String,
    onValueChangeFinished: (Int) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    var lastVibratedValue by remember { mutableIntStateOf(initialValue.roundToInt()) }
    val vibrator = LocalHapticFeedback.current
    val sliderState =
        rememberSliderState(
            value = initialValue,
            steps = steps,
            trackRange = valueRange,
        )

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                description?.let {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            if (tooltipEnabled) {
                IeeIconToolTip(
                    tooltipTitle = {
                        Text(
                            text = tooltipTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    tooltipBody = {
                        Text(
                            text = tooltipBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                        )
                    },
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Slider(
                state = sliderState,
                enabled = enabled,
                interactionSource = interactionSource,
                onValueChange = { newValue ->
                    val newVibrationValue = newValue.roundToInt()
                    if (newVibrationValue != lastVibratedValue) {
                        vibrator.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                        lastVibratedValue = newVibrationValue
                    }
                    sliderState.value = newValue
                },
                onValueChangeFinished = {
                    onValueChangeFinished(sliderState.value.roundToInt())
                },
                thumb = { sliderState ->
                    IeeSliderThumbToolTip(
                        enabled = enabled,
                        interactionSource = interactionSource,
                        tooltipText = valueFormatter(sliderState.value.roundToInt()),
                    )
                },
            )
        }
    }
}

@Composable
internal fun SettingNavigationRow(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier.clickable(onClick = onClick)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null)
    }
}

@Composable
private fun SettingActionRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier.clickable(enabled = enabled, onClick = onClick)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color =
                    if (enabled) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            )
            subtitle?.let{
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        icon?.let {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint =
                    if (enabled) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            )
        }
    }
}

@Preview
@Composable
internal fun SettingsScreenSuccessPreview() {
    IeePreview {
        SettingsScreenSuccess(
            theme = Theme.FOLLOW_SYSTEM,
            onThemeChange = {},
            dynamicColor = true,
            onDynamicColorChange = {},
            sortType = SortType.Priority,
            onSortTypeChange = {},
            searchScope = SearchScope.Title,
            onSearchScopeChange = {},
            forYouEnabled = false,
            isForYouAvailable = true,
            onForYouChange = {},
            fabFiltersDisabled = false,
            onFabFiltersChange = {},
            announcementCheckIntervalMinutes = 1,
            isAnnouncementCheckIntervalAvailable = true,
            setAnnouncementCheckIntervalMinutes = {},
            areNotificationsAllowed = true,
            bookmarksCount = 3,
            navigateToLicenses = {},
        )
    }
}

@Preview
@Composable
internal fun SettingsScreenLoadingPreview() {
    IeePreview {
        SettingsScreenLoading()
    }
}
