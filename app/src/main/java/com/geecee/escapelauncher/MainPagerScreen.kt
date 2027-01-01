package com.geecee.escapelauncher

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Work
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.domain.managedprofiles.ManagedProfileType
import com.geecee.escapelauncher.core.model.InstalledApp
import com.geecee.escapelauncher.core.ui.DefaultSettingsUi
import com.geecee.escapelauncher.core.ui.composables.TabbedScreen
import com.geecee.escapelauncher.core.ui.utils.doHapticFeedBack
import com.geecee.escapelauncher.core.ui.viewmodels.AppLaunchViewModel
import com.geecee.escapelauncher.feature.appslist.AppsListViewModel
import com.geecee.escapelauncher.feature.homescreen.HomeScreen
import com.geecee.escapelauncher.feature.screentime.ScreenTimeDashboard
import com.geecee.escapelauncher.feature.screentime.ScreenTimeViewModel
import com.geecee.escapelauncher.feature.securefolder.SecureFolderButton
import com.geecee.escapelauncher.feature.workapps.WorkApps
import com.geecee.escapelauncher.privatespace.PrivateSpace
import com.geecee.escapelauncher.screens.AppOptionsBottomSheetViewModel
import com.geecee.escapelauncher.screens.AppsListTabScreen
import com.geecee.escapelauncher.screens.HomeWeatherImpl
import com.geecee.escapelauncher.screens.HomeWidgetSlot
import com.geecee.escapelauncher.screens.OpenChallengeOverlay
import com.geecee.escapelauncher.screens.ParentBottomSheetOverlay
import com.geecee.escapelauncher.core.ui.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * Main composable for home screen:
 * contains a pager with all the pages inside of it, contains bottom sheet, contains open challenge UI
 */
@Composable
fun MainPagerScreen(
    viewModel: MainPagerScreenViewModel = hiltViewModel(),
    appsListViewModel: AppsListViewModel = hiltViewModel(),
    screenTimeViewModel: ScreenTimeViewModel = hiltViewModel(LocalActivity.current as ComponentActivity),
    bottomSheetViewModel: AppOptionsBottomSheetViewModel = hiltViewModel(),
    appLaunchViewModel: AppLaunchViewModel = hiltViewModel(),
    onOpenChallengeVisibleChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.updateLauncherStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val appsListScrollState = rememberLazyListState()
    val screenTimeScrollState = rememberScrollState()
    val haptics = LocalHapticFeedback.current
    val hideScreenTimePage by viewModel.hideScreenTimePage.collectAsState()
    val doubleTapToLock by viewModel.doubleTapToLock.collectAsState(initial = DefaultSettings.DOUBLE_TAP_TO_LOCK)
    val hapticFeedbackEnabled by viewModel.hapticFeedBackEnabled.collectAsState(initial = DefaultSettings.HAPTIC_FEEDBACK)
    val hidePrivateSpace by viewModel.hidePrivateSpace.collectAsState(initial = DefaultSettings.HIDE_PRIVATE_SPACE)
    val openChallengeDuration by viewModel.openChallengeDuration.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val appsListItems by appsListViewModel.appListItems.collectAsState()
    val searchResult by appsListViewModel.searchResult.collectAsState()
    val searchExpanded by appsListViewModel.searchExpanded.collectAsState()
    val showSearchBox by appsListViewModel.showSearchBox.collectAsState(initial = DefaultSettings.SHOW_SEARCH_BOX)
    val appsAlignment by appsListViewModel.appsAlignment.collectAsState(initial = DefaultSettingsUi.APPS_ALIGNMENT)
    val showScreenTimeApp by appsListViewModel.showScreenTimeApp.collectAsState(initial = DefaultSettings.SHOW_SCREEN_TIME_APP)
    val showWallpaper by appsListViewModel.showWallpaper.collectAsState(initial = DefaultSettings.SHOW_WALLPAPER)
    val autoOpenAppsInSearch by appsListViewModel.automaticallyOpenAppsInSearch.collectAsState(
        initial = DefaultSettings.AUTOMATICALLY_OPEN_APPS_IN_SEARCH
    )
    val showBottomSheet by bottomSheetViewModel.showBottomSheet.collectAsState()
    val bottomSheetApp by bottomSheetViewModel.bottomSheetApp.collectAsState()
    val bottomSheetActions by bottomSheetViewModel.bottomSheetActions.collectAsState()
    val bottomSheetShortcutActions by bottomSheetViewModel.shortcutActions.collectAsState()
    val openChallengeVisible by appLaunchViewModel.showOpenChallenge
    LaunchedEffect(openChallengeVisible) {
        onOpenChallengeVisibleChange(openChallengeVisible)
    }
    DisposableEffect(Unit) {
        onDispose { onOpenChallengeVisibleChange(false) }
    }

    val interactionSource = remember { MutableInteractionSource() }

    val pagerState = rememberPagerState(
        initialPage = if (hideScreenTimePage) 0 else 1
    ) {
        if (hideScreenTimePage) 2 else 3
    }

    val getMainPageIndex = { if (hideScreenTimePage) 0 else 1 }

    // Global action callbacks
    val handleAppClick: (InstalledApp) -> Unit = { app ->
        appLaunchViewModel.openApp(app)
    }
    val handleAppLongClick: (InstalledApp) -> Unit = { app ->
        bottomSheetViewModel.openForApp(app)
        doHapticFeedBack(haptics, hapticFeedbackEnabled)
    }

    // Handle app launch events from AppLaunchViewModel
    LaunchedEffect(appLaunchViewModel) {
        appLaunchViewModel.appLaunchedEvents.collect { packageName ->
            screenTimeViewModel.onAppOpened(packageName)
            appsListViewModel.onSearchExpandedChanged(false)
            doHapticFeedBack(haptics, hapticFeedbackEnabled)
            delay(500.milliseconds)
            viewModel.snapToMainPage()
        }
    }

    // Make it that if you go back you go back to main page
    BackHandler(enabled = true) {
        coroutineScope.launch {
            val targetPage = getMainPageIndex()
            if (pagerState.currentPage != targetPage || pagerState.currentPageOffsetFraction != 0f) {
                pagerState.animateScrollToPage(
                    targetPage,
                    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.scrollToMainPageEvent.collect { animated ->
            val targetPage = getMainPageIndex()
            coroutineScope.launch {
                if (pagerState.currentPage != targetPage || pagerState.currentPageOffsetFraction != 0f) {
                    if (animated) {
                        pagerState.animateScrollToPage(
                            targetPage, animationSpec = tween(
                                durationMillis = 500, easing = FastOutSlowInEasing
                            )
                        )
                    } else {
                        pagerState.scrollToPage(targetPage)
                    }
                }
            }
        }
    }

    var previousHideScreenTimePage by rememberSaveable { mutableStateOf(hideScreenTimePage) }
    LaunchedEffect(hideScreenTimePage) {
        if (previousHideScreenTimePage != hideScreenTimePage) {
            previousHideScreenTimePage = hideScreenTimePage
            pagerState.scrollToPage(if (hideScreenTimePage) 0 else 1)
        }
    }

    // Generate Apps List tabs
    val isDefaultLauncher by viewModel.isDefaultLauncher.collectAsState()
    val canUseSecureFolder by appsListViewModel.canUseSecureFolder.collectAsStateWithLifecycle()
    val isPrivateSpaceAvailable = isDefaultLauncher &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM &&
        viewModel.managedProfileExists(ManagedProfileType.PrivateSpace)
    val effectiveHidePrivateSpace = hidePrivateSpace && showSearchBox

    val selectedTabIndex = remember { mutableIntStateOf(0) }
    var privateSpaceRevealed by remember { mutableStateOf(false) }

    val showPrivateSpaceTab =
        isPrivateSpaceAvailable && (!effectiveHidePrivateSpace || privateSpaceRevealed)

    val secureFolderTab = if (canUseSecureFolder) {
        TabbedScreen(
            title = stringResource(R.string.secure_folder), icon = Icons.Rounded.Lock, content = {
                SecureFolderButton(
                    modifier = Modifier.fillMaxSize(),
                    onWallpaper = showWallpaper
                ) {
                    appsListViewModel.launchSecureFolderUseCase(context)
                }
            })
    } else {
        null
    }
    val privateSpaceTab = if (showPrivateSpaceTab) {
        TabbedScreen(
            title = stringResource(R.string.private_), icon = Icons.Rounded.Lock, content = {
                PrivateSpace(
                    modifier = Modifier.fillMaxSize(),
                    onAppClick = { app -> handleAppClick(app) },
                    onAppLongClick = { app -> handleAppLongClick(app) },
                    onWallpaper = showWallpaper
                )
            })
    } else {
        null
    }
    val workTab = if (viewModel.isManagedProfileSupported(type = ManagedProfileType.WorkApps) && viewModel.managedProfileExists(
            type = ManagedProfileType.WorkApps
        )
    ) {
        TabbedScreen(
            title = stringResource(R.string.work), icon = Icons.Rounded.Work, content = {
                WorkApps(
                    modifier = Modifier.fillMaxSize(),
                    onWallpaper = showWallpaper,
                    onAppClick = { app -> handleAppClick(app) },
                    onAppLongClick = { app -> handleAppLongClick(app) })
            })
    } else {
        null
    }
    val appsListTabs = listOf(secureFolderTab, privateSpaceTab, workTab)
    val privateSpaceTabIndex = 1 + listOfNotNull(secureFolderTab).size

    // Reset reveal state when leaving Private Space or when hiding is no longer active
    LaunchedEffect(selectedTabIndex.intValue, effectiveHidePrivateSpace, isPrivateSpaceAvailable) {
        if (!effectiveHidePrivateSpace || !isPrivateSpaceAvailable) {
            privateSpaceRevealed = false
        } else if (privateSpaceRevealed && selectedTabIndex.intValue != privateSpaceTabIndex) {
            privateSpaceRevealed = false
        }
    }

    // Keep selectedTabIndex valid and preserving the active tab when Private Space is hidden
    var previousShowPrivateSpaceTab by remember { mutableStateOf(showPrivateSpaceTab) }
    var previousPrivateSpaceTabIndex by remember { mutableIntStateOf(privateSpaceTabIndex) }
    LaunchedEffect(showPrivateSpaceTab, privateSpaceTabIndex) {
        if (previousShowPrivateSpaceTab && !showPrivateSpaceTab) {
            if (selectedTabIndex.intValue == previousPrivateSpaceTabIndex) {
                selectedTabIndex.intValue = 0
            } else if (selectedTabIndex.intValue > previousPrivateSpaceTabIndex) {
                selectedTabIndex.intValue -= 1
            }
        }
        previousShowPrivateSpaceTab = showPrivateSpaceTab
        previousPrivateSpaceTabIndex = privateSpaceTabIndex
    }

    // Figure out where all the pages are
    val screenTimePageIndex = if (!hideScreenTimePage) 0 else -1
    val homePageIndex = if (hideScreenTimePage) 0 else 1
    val appsListPageIndex = if (hideScreenTimePage) 1 else 2

    // Scroll the screen time page back to the top once it is left
    val isScreenTimeSettledOff = pagerState.settledPage != screenTimePageIndex
    LaunchedEffect(isScreenTimeSettledOff) {
        if (isScreenTimeSettledOff) {
            screenTimeScrollState.scrollTo(0)
        }
    }

    // Some apps list stuff
    val isAppsListVisible = pagerState.currentPage == appsListPageIndex
    val isAppsListSettledOff = pagerState.settledPage != appsListPageIndex
    val autoOpenSearch by appsListViewModel.searchAutoOpen.collectAsState(initial = DefaultSettings.SEARCH_AUTO_OPEN)

    // Tidy up apps list when it closes or opens
    LaunchedEffect(isAppsListVisible) {
        if (!isAppsListVisible) {
            focusManager.clearFocus(force = true)
            appsListViewModel.onSearchExpandedChanged(false)
            appsListScrollState.scrollToItem(0)
            bottomSheetViewModel.dismiss()
        } else if (autoOpenSearch) {
            appsListViewModel.onSearchExpandedChanged(true)
        }
    }

    // Reset Private Space reveal and tab selection only after the outer pager settles off Apps List
    // so tab changes never flicker mid-animation or slide back when reopening Apps List.
    LaunchedEffect(isAppsListSettledOff) {
        if (isAppsListSettledOff) {
            privateSpaceRevealed = false
            selectedTabIndex.intValue = 0
        }
    }

    // Home Screen Pages
    HorizontalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .combinedClickable(onClick = {}, onLongClickLabel = "", onLongClick = {
                viewModel.openSettings()
                viewModel.setFirstTimeHelp(false)
            }, indication = null, interactionSource = interactionSource, onDoubleClick = {
                // Turn screen off
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    if (doubleTapToLock) {
                        viewModel.lockScreen()
                    }
                }
            })
    ) { page ->
        when (page) {
            screenTimePageIndex -> ScreenTimeDashboard(scrollState = screenTimeScrollState)

            homePageIndex -> HomeScreen(
                onAppClick = handleAppClick,
                onAppLongClick = handleAppLongClick,
                widget = {
                    HomeWidgetSlot()
                },
                glanceWidgets = {
                    HomeWeatherImpl()
                })

            appsListPageIndex -> AppsListTabScreen(
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                scrollState = appsListScrollState,
                selectedTabIndex = selectedTabIndex,
                appsListTabs = appsListTabs,
                handleAppClick = handleAppClick,
                handleAppLongClick = handleAppLongClick,
                hapticFeedbackEnabled = hapticFeedbackEnabled,
                appListItems = appsListItems,
                searchResult = searchResult,
                searchExpanded = searchExpanded,
                showSearchBox = showSearchBox,
                appsAlignment = appsAlignment,
                showScreenTimeApp = showScreenTimeApp,
                showWallpaper = showWallpaper,
                autoOpenAppInSearch = autoOpenAppsInSearch,
                isPrivateSpaceAvailable = isPrivateSpaceAvailable,
                effectiveHidePrivateSpace = effectiveHidePrivateSpace,
                onOpenPrivateSpace = {
                    appsListViewModel.onSearchExpandedChanged(false)
                    privateSpaceRevealed = true
                    selectedTabIndex.intValue = privateSpaceTabIndex
                },
                onSearchExpandedChanged = { value -> appsListViewModel.onSearchExpandedChanged(value) },
                onSearchTextChanged = { value -> appsListViewModel.onSearchTextChanged(value) })
        }
    }

    // Single Parent-level Bottom Sheet
    ParentBottomSheetOverlay(
        visible = showBottomSheet && bottomSheetApp != null,
        app = bottomSheetApp,
        actions = bottomSheetActions,
        shortcutActions = bottomSheetShortcutActions,
        useDarkStatusBarIcons = if (showWallpaper) false else null,
        onAppOpen = {
            handleAppClick(bottomSheetApp!!)
            coroutineScope.launch {
                delay(150.milliseconds)
                bottomSheetViewModel.dismiss()
            }
        },
        onDismiss = { bottomSheetViewModel.dismiss() }
    )

    // Open Challenge
    OpenChallengeOverlay(
        hapticFeedbackEnabled = hapticFeedbackEnabled,
        durationSeconds = openChallengeDuration,
        onChallengeOpened = {
            appsListViewModel.onSearchExpandedChanged(false)
        },
        visible = openChallengeVisible,
        onOpenApp = {
            appLaunchViewModel.openApp(
                app = appLaunchViewModel.pendingChallengeApp.value, overrideChallenge = true
            )
        },
        onDismiss = {
            appLaunchViewModel.dismissChallenge()
        }
    )
}
