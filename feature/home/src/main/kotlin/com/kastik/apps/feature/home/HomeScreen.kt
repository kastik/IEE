package com.kastik.apps.feature.home

import android.Manifest
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.LoadingIndicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.kastik.apps.core.common.extensions.launchSignIn
import com.kastik.apps.core.common.extensions.shareAnnouncement
import com.kastik.apps.core.designsystem.component.IeeDialog
import com.kastik.apps.core.designsystem.component.IeeFloatingToolBar
import com.kastik.apps.core.designsystem.component.IeePreview
import com.kastik.apps.core.designsystem.component.IeeStatusBanner
import com.kastik.apps.core.designsystem.extensions.LocalAnalytics
import com.kastik.apps.core.designsystem.extensions.TrackScreenViewEvent
import com.kastik.apps.core.model.aboard.Announcement
import com.kastik.apps.core.ui.extensions.isScrollingUp
import com.kastik.apps.core.ui.extensions.logAnnouncementShared
import com.kastik.apps.core.ui.extensions.logButtonClick
import com.kastik.apps.core.ui.extensions.logFiltersApplied
import com.kastik.apps.core.ui.extensions.logItemSelection
import com.kastik.apps.core.ui.extensions.logNavigationAction
import com.kastik.apps.core.ui.extensions.logSearch
import com.kastik.apps.core.ui.extensions.logSheetOpened
import com.kastik.apps.core.ui.paging.AnnouncementFeed
import com.kastik.apps.core.ui.sheet.AuthorSheet
import com.kastik.apps.core.ui.sheet.TagSheet
import com.kastik.apps.core.ui.topbar.SearchBar
import com.kastik.apps.core.ui.topbar.SearchBarFilters
import com.kastik.apps.feature.home.navigation.HomeTab
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
internal fun HomeScreenRoute(
    initialTab: HomeTab,
    navigateToAnnouncement: (Int) -> Unit,
    navigateToSettings: () -> Unit,
    navigateToProfile: () -> Unit,
    navigateToSearch:
        (query: String, tagsId: ImmutableList<Int>, authorIds: ImmutableList<Int>) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    TrackScreenViewEvent(
        screenClass = "home_route",
        screenName = "home_screen",
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val homeFeedAnnouncements = viewModel.homeFeedAnnouncements.collectAsLazyPagingItems()
    val forYouAnnouncements = viewModel.forYouFeedAnnouncements.collectAsLazyPagingItems()
    val bookmarkAnnouncements = viewModel.bookmarkedAnnouncements.collectAsLazyPagingItems()
    val textFieldState = viewModel.searchBarTextFieldState

    HomeScreen(
        uiState = uiState,
        initialTab = initialTab,
        searchBarTextFieldState = textFieldState,
        homeFeedAnnouncements = homeFeedAnnouncements,
        forYouAnnouncements = forYouAnnouncements,
        bookmarkAnnouncements = bookmarkAnnouncements,
        navigateToSearch = navigateToSearch,
        navigateToProfile = navigateToProfile,
        navigateToSettings = navigateToSettings,
        navigateToAnnouncement = navigateToAnnouncement,
        onSignInNoticeDismissed = viewModel::onSignInNoticeDismiss,
        onBookmarksRefresh = viewModel::syncBookmarks,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HomeScreen(
    uiState: HomeUiState = HomeUiState(),
    initialTab: HomeTab = HomeTab.HOME,
    searchBarTextFieldState: TextFieldState = rememberTextFieldState(),
    homeFeedAnnouncements: LazyPagingItems<Announcement>,
    forYouAnnouncements: LazyPagingItems<Announcement>,
    bookmarkAnnouncements: LazyPagingItems<Announcement>,
    navigateToAnnouncement: (Int) -> Unit = {},
    navigateToSearch:
        (query: String, tagIds: ImmutableList<Int>, authorIds: ImmutableList<Int>) -> Unit =
        { _, _, _ ->
        },
    navigateToProfile: () -> Unit = {},
    navigateToSettings: () -> Unit = {},
    onSignInNoticeDismissed: () -> Unit = {},
    onBookmarksRefresh: () -> Unit = {},
) {
    val context = LocalContext.current
    val vibrator = LocalHapticFeedback.current
    val analytics = LocalAnalytics.current
    val scope = rememberCoroutineScope()
    val homeFeedLazyListState = rememberLazyListState()
    val forYouLazyListState = rememberLazyListState()
    val bookmarksLazyListState = rememberLazyListState()
    val searchScroll = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
    val showTagSheet = rememberSaveable { mutableStateOf(false) }
    val showAuthorSheet = rememberSaveable { mutableStateOf(false) }
    val searchBarState = rememberSearchBarState()

    val tabs =
        remember(uiState.enableForYou, uiState.enableBookmarks) {
            buildList {
                add(HomeTab.HOME)
                if (uiState.enableForYou) add(HomeTab.FOR_YOU)
                if (uiState.enableBookmarks) add(HomeTab.BOOKMARKS)
            }
                .toImmutableList()
        }
    val currentTabs by rememberUpdatedState(tabs)
    val pagerState = rememberPagerState(pageCount = { currentTabs.size })
    val currentTab = tabs.getOrElse(pagerState.currentPage) { HomeTab.HOME }

    fun feedFor(tab: HomeTab): LazyPagingItems<Announcement> =
        when (tab) {
            HomeTab.HOME -> homeFeedAnnouncements
            HomeTab.FOR_YOU -> forYouAnnouncements
            HomeTab.BOOKMARKS -> bookmarkAnnouncements
        }

    // Bookmarks are synced by the ViewModel rather than a RemoteMediator,
    // so their refresh/error state lives in uiState instead of the paging LoadState.
    fun isRefreshing(tab: HomeTab): Boolean =
        when (tab) {
            HomeTab.BOOKMARKS -> uiState.isSyncingBookmarks
            else -> feedFor(tab).loadState.refresh is LoadState.Loading
        }

    fun hasSyncFailed(tab: HomeTab): Boolean =
        when (tab) {
            HomeTab.BOOKMARKS -> uiState.bookmarksSyncFailed
            else -> feedFor(tab).loadState.refresh is LoadState.Error
        }

    fun refresh(tab: HomeTab) =
        when (tab) {
            HomeTab.BOOKMARKS -> onBookmarksRefresh()
            else -> feedFor(tab).refresh()
        }

    fun retry(tab: HomeTab) =
        when (tab) {
            HomeTab.BOOKMARKS -> onBookmarksRefresh()
            else -> feedFor(tab).retry()
        }

    // Apply initialTab only once, so returning to this screen keeps the restored pager page.
    // Waits until the tab actually exists, since optional tabs appear once uiState loads.
    var hasAppliedInitialTab by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(tabs) {
        if (hasAppliedInitialTab) return@LaunchedEffect
        val targetPage = tabs.indexOf(initialTab)
        if (targetPage >= 0 && targetPage < pagerState.pageCount) {
            pagerState.scrollToPage(targetPage)
            hasAppliedInitialTab = true
        }
    }

    LaunchedEffect(uiState.userId) {
        analytics.setUserId(uiState.userId)
    }

    AnimatedVisibility(uiState.showSignInNotice) {
        SignInDialog(
            onConfirm = {
                analytics.logButtonClick("dialog_sign_in_confirm")
                context.launchSignIn()
            },
            onDismiss = {
                analytics.logButtonClick("dialog_sign_in_dismiss")
                onSignInNoticeDismissed()
            },
        )
    }

    AnimatedVisibility(uiState.isSignedIn) {
        NotificationRationale()
    }

    LaunchedEffect(searchBarState.isAnimating) {
        if (searchBarState.targetValue == SearchBarValue.Collapsed) {
            searchBarTextFieldState.clearText()
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .drop(1)
            .collect { page ->
                val tab = currentTabs.getOrElse(page) { HomeTab.HOME }
                analytics.logNavigationAction("tab_switch", tab.analyticsName)
            }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        floatingActionButton = {
            AnimatedVisibility(
                visible = currentTab == HomeTab.HOME,
                enter = scaleIn(),
                exit = scaleOut(),
            ) {
                IeeFloatingToolBar(
                    expanded = (homeFeedLazyListState.isScrollingUp()),
                    expandedAction = {
                        analytics.logButtonClick("fab_scroll_up")
                        scope.launch {
                            searchScroll.scrollState.scrollOffset = 0f
                            homeFeedLazyListState.animateScrollToItem(0)
                        }
                    },
                    collapsedAction = {
                        analytics.logButtonClick("fab_search")
                        scope.launch { searchBarState.animateToExpanded() }
                    },
                    expandedIcon = { Icon(Icons.Filled.ArrowUpward, "Scroll to top") },
                    collapsedIcon = { Icon(Icons.Filled.Search, "Go to search") },
                    collapsedSecondaryIcons =
                        if (uiState.enableFabFilters) {
                            {
                                IconButton(
                                    onClick = {
                                        analytics.logButtonClick("toolbar_tags")
                                        analytics.logSheetOpened("tags_sheet")
                                        showTagSheet.value = true
                                    }
                                ) {
                                    Icon(Icons.Filled.Tag, "Filter")
                                }

                                IconButton(
                                    onClick = {
                                        analytics.logButtonClick("toolbar_authors")
                                        analytics.logSheetOpened("authors_sheet")
                                        showAuthorSheet.value = true
                                    }
                                ) {
                                    Icon(Icons.Filled.Person, "Filter")
                                }
                            }
                        } else null,
                )
            }
        },
        topBar = {
            SearchBar(
                scrollBehavior = searchScroll,
                quickResults = uiState.quickResults,
                searchBarState = searchBarState,
                searchHint = stringResource(R.string.search_bar_hint),
                textFieldState = searchBarTextFieldState,
                onSearch = { query ->
                    analytics.logSearch(query = query)
                    searchBarTextFieldState.clearText()
                    navigateToSearch(query, persistentListOf(), persistentListOf())
                },
                onAnnouncementQuickResultClick = { announcementId ->
                    analytics.logItemSelection(
                        announcementId.toString(),
                        "announcement_quick_result",
                    )
                    navigateToAnnouncement(announcementId)
                },
                onTagQuickResultClick = { tag ->
                    analytics.logItemSelection(tag.toString(), "tag_quick_result")
                    analytics.logSearch(tagIds = listOf(tag))
                    searchBarTextFieldState.clearText()
                    navigateToSearch("", persistentListOf(tag), persistentListOf())
                },
                onAuthorQuickResultClick = { author ->
                    analytics.logItemSelection(author.toString(), "author_quick_result")
                    analytics.logSearch(authorIds = listOf(author))
                    searchBarTextFieldState.clearText()
                    navigateToSearch("", persistentListOf(), persistentListOf(author))
                },
                expandedSecondaryActions = {
                    SearchBarFilters(
                        tagLabel = stringResource(R.string.search_bar_tag_label),
                        authorLabel = stringResource(R.string.search_bar_author_label),
                        selectedTagsCount = 0,
                        selectedAuthorsCount = 0,
                        openTagSheet = {
                            analytics.logSheetOpened("tags_sheet")
                            showTagSheet.value = true
                        },
                        openAuthorSheet = {
                            analytics.logSheetOpened("authors_sheet")
                            showAuthorSheet.value = true
                        },
                    )
                },
                collapsedSecondaryActions = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.animateContentSize(),
                    ) {
                        AnimatedVisibility(
                            visible = tabs.size > 1,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            SecondaryTabRow(
                                selectedTabIndex =
                                    pagerState.currentPage.coerceIn(0, tabs.lastIndex)
                            ) {
                                tabs.forEachIndexed { index, tab ->
                                    Tab(
                                        selected = pagerState.currentPage == index,
                                        selectedContentColor = MaterialTheme.colorScheme.primary,
                                        unselectedContentColor =
                                            MaterialTheme.colorScheme.onSurfaceVariant,
                                        onClick = {
                                            scope.launch { pagerState.animateScrollToPage(index) }
                                        },
                                        text = {
                                            Text(
                                                text = stringResource(tab.titleRes),
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                        },
                                    )
                                }
                            }
                        }

                        val currentFeed = feedFor(currentTab)
                        val showError =
                            hasSyncFailed(currentTab) && currentFeed.itemCount > 0

                        AnimatedVisibility(
                            visible = showError,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = {
                                    fadeIn() togetherWith
                                            fadeOut() using
                                            SizeTransform(clip = false)
                                },
                                label = "ErrorBannerTransition",
                            ) { tab ->
                                IeeStatusBanner(
                                    text = tab.syncErrorText,
                                    icon = Icons.Default.CloudOff,
                                    actionLabel = "Retry",
                                    onActionClick = { retry(tab) },
                                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (uiState.isSignedIn) {
                                analytics.logButtonClick("profile_icon")
                                navigateToProfile()
                            } else {
                                analytics.logButtonClick("sign_in_icon")
                                context.launchSignIn()
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = if (uiState.isSignedIn) "Profile" else "Sign in",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            analytics.logButtonClick("settings_icon")
                            navigateToSettings()
                        }
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding())) {
            HorizontalPager(
                state = pagerState,
                // Keyed by tab so page state follows the tab when tabs are added/removed.
                key = { page -> tabs.getOrElse(page) { HomeTab.HOME }.name },
            ) { page ->
                val tab = tabs.getOrElse(page) { HomeTab.HOME }
                val announcements = feedFor(tab)
                val lazyListState =
                    when (tab) {
                        HomeTab.HOME -> homeFeedLazyListState
                        HomeTab.FOR_YOU -> forYouLazyListState
                        HomeTab.BOOKMARKS -> bookmarksLazyListState
                    }
                val pullToRefreshState = rememberPullToRefreshState()
                val isRefreshing = isRefreshing(tab)

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    state = pullToRefreshState,
                    onRefresh = {
                        analytics.logNavigationAction("refresh_gesture", tab.analyticsName)
                        vibrator.performHapticFeedback(HapticFeedbackType.GestureEnd)
                        refresh(tab)
                    },
                    indicator = {
                        LoadingIndicator(
                            modifier = Modifier.align(Alignment.TopCenter),
                            state = pullToRefreshState,
                            isRefreshing = isRefreshing,
                        )
                    },
                ) {
                    AnnouncementFeed(
                        refreshEmptyText = stringResource(tab.emptyTextRes),
                        refreshLoadingText = stringResource(R.string.feed_placeholder),
                        refreshErrorText = stringResource(R.string.error_generic),
                        refreshRetryText = stringResource(R.string.action_retry),
                        appendLoadingText = stringResource(R.string.feed_footer_loading),
                        appendErrorText = stringResource(R.string.error_generic),
                        appendErrorRetryText = stringResource(R.string.action_retry),
                        endOfPaginationText = stringResource(R.string.feed_footer_finished),
                        announcements = announcements,
                        bookmarkedAnnouncements = uiState.bookmarkedIds,
                        lazyListState = lazyListState,
                        scrollBehavior = searchScroll,
                        onAnnouncementClick = { announcementId ->
                            analytics.logItemSelection(
                                announcementId.toString(),
                                "announcement",
                            )
                            navigateToAnnouncement(announcementId)
                        },
                        onAnnouncementLongClick = { announcementId ->
                            analytics.logAnnouncementShared(announcementId)
                            context.shareAnnouncement(announcementId)
                        },
                        contentPadding =
                            PaddingValues(bottom = paddingValues.calculateBottomPadding()),
                    )
                }
            }
        }
    }

    if (showTagSheet.value) {
        TagSheet(
            tags = uiState.availableFilters.tags,
            onApply = { newTagIds ->
                scope.launch {
                    analytics.logFiltersApplied("tags", newTagIds)
                    analytics.logSearch(tagIds = newTagIds)
                    showTagSheet.value = false
                    searchBarState.animateToCollapsed()
                    navigateToSearch("", newTagIds, persistentListOf())
                }
            },
            onDismiss = { showTagSheet.value = false },
        )
    }

    if (showAuthorSheet.value) {
        AuthorSheet(
            authors = uiState.availableFilters.authors,
            onApply = { newAuthorIds ->
                scope.launch {
                    analytics.logFiltersApplied("authors", newAuthorIds)
                    analytics.logSearch(authorIds = newAuthorIds)
                    showAuthorSheet.value = false
                    searchBarState.animateToCollapsed()
                    navigateToSearch("", persistentListOf(), newAuthorIds)
                }
            },
            onDismiss = { showAuthorSheet.value = false },
        )
    }
}

@get:StringRes
private val HomeTab.titleRes: Int
    get() =
        when (this) {
            HomeTab.HOME -> R.string.home_feed_label
            HomeTab.FOR_YOU -> R.string.for_you_feed_label
            HomeTab.BOOKMARKS -> R.string.bookmarks_feed_label
        }

@get:StringRes
private val HomeTab.emptyTextRes: Int
    get() =
        when (this) {
            HomeTab.HOME,
            HomeTab.FOR_YOU,
            HomeTab.BOOKMARKS -> R.string.feed_empty
        }

private val HomeTab.analyticsName: String
    get() =
        when (this) {
            HomeTab.HOME -> "home"
            HomeTab.FOR_YOU -> "for_you"
            HomeTab.BOOKMARKS -> "bookmarks"
        }

private val HomeTab.syncErrorText: String
    get() =
        when (this) {
            HomeTab.HOME -> "Home Feed Sync Failed."
            HomeTab.FOR_YOU -> "For You Feed Sync Failed."
            HomeTab.BOOKMARKS -> "Bookmarks Sync Failed."
        }

@Composable
private fun SignInDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    IeeDialog(
        icon = Icons.AutoMirrored.Default.Login,
        title = stringResource(R.string.login_dialog_title),
        text = stringResource(R.string.login_dialog_description),
        confirmText = stringResource(R.string.action_sign_in),
        onConfirm = onConfirm,
        dismissText = stringResource(R.string.action_dismiss),
        onDismiss = onDismiss,
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun NotificationRationale() {
    var showRationale by rememberSaveable { mutableStateOf(true) }
    val notificationPermissionState =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            null
        }

    notificationPermissionState?.let {
        if (!notificationPermissionState.status.isGranted && showRationale) {
            if (notificationPermissionState.status.shouldShowRationale) {
                IeeDialog(
                    icon = Icons.Default.NotificationsActive,
                    title = stringResource(R.string.notification_dialog_title),
                    text = stringResource(R.string.notification_dialog_description),
                    confirmText = stringResource(R.string.action_allow),
                    onConfirm = { notificationPermissionState.launchPermissionRequest() },
                    dismissText = stringResource(R.string.action_dismiss),
                    onDismiss = { showRationale = false },
                )
            } else {
                LaunchedEffect(Unit) {
                    delay(2000.milliseconds)
                    notificationPermissionState.launchPermissionRequest()
                }
            }
        }
    }
}

@Preview
@Composable
internal fun HomeScreenInitialLoadPreview() {
    val emptyFlow = flowOf(PagingData.empty<Announcement>())
    val lazyItems = emptyFlow.collectAsLazyPagingItems()
    IeePreview {
        HomeScreen(
            uiState = HomeUiState(enableForYou = true, enableBookmarks = true),
            homeFeedAnnouncements = lazyItems,
            forYouAnnouncements = lazyItems,
            bookmarkAnnouncements = lazyItems,
        )
    }
}