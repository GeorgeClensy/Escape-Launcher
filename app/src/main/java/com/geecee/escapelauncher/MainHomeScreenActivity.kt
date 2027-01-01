package com.geecee.escapelauncher

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.geecee.escapelauncher.core.analytics.AnalyticsProxy
import com.geecee.escapelauncher.core.cloudmessaging.MessagingInitializer
import com.geecee.escapelauncher.core.common.configureNavBar
import com.geecee.escapelauncher.core.common.configureStatusBar
import com.geecee.escapelauncher.core.data.worker.ClearOldDataWorker
import com.geecee.escapelauncher.core.navigation.AppNavKey
import com.geecee.escapelauncher.core.navigation.NavEvent
import com.geecee.escapelauncher.core.navigation.NavRouter
import com.geecee.escapelauncher.core.theme.EscapeTheme
import com.geecee.escapelauncher.core.theme.motion.enterTransition
import com.geecee.escapelauncher.core.theme.motion.exitTransition
import com.geecee.escapelauncher.feature.newwidgets.WidgetHostManager
import com.geecee.escapelauncher.feature.newwidgets.options.WidgetOptions
import com.geecee.escapelauncher.feature.onboarding.Onboarding
import com.geecee.escapelauncher.feature.screentime.ScreenTimeViewModel
import com.geecee.escapelauncher.feature.settings.devoptions.DevOptions
import com.geecee.escapelauncher.feature.settings.favourites.BulkFavouritesManager
import com.geecee.escapelauncher.feature.settings.font.ChooseFont
import com.geecee.escapelauncher.feature.settings.hiddenapps.BulkManageHiddenApps
import com.geecee.escapelauncher.feature.settings.legaltext.LegalTextPage
import com.geecee.escapelauncher.feature.settings.mainpage.MainSettingsPage
import com.geecee.escapelauncher.feature.settings.openchallenges.OpenChallengeSettings
import com.geecee.escapelauncher.feature.settings.theme.ThemeOptions
import com.geecee.escapelauncher.screens.ScreenSurface
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.compose.animation.EnterExitState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.theme.motion.TRANSITION_DURATION
import com.geecee.escapelauncher.core.ui.composables.StatusBarScrim
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class MainHomeScreenActivity : ComponentActivity() {
    private val globalViewModel: GlobalViewModel by viewModels()
    private val screenTimeViewModel: ScreenTimeViewModel by viewModels()

    @Inject
    lateinit var analyticsProxy: AnalyticsProxy
    @Inject
    lateinit var messagingInitializer: MessagingInitializer
    @Inject
    lateinit var widgetHostManager: WidgetHostManager
    @Inject
    lateinit var navRouter: NavRouter
    private var activeBackStack: List<NavKey>? = null

    override fun onStart() {
        super.onStart()

        // Start listening for widgets
        try {
            widgetHostManager.startListening()
        } catch (e: Exception) {
            Log.e("Widgets", "Error starting AppWidgetHost in onStart", e)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Setup Splashscreen
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Setup analytics
        lifecycleScope.launch {
            globalViewModel.allowAnalytics.collect { enabled ->
                analyticsProxy.configureAnalytics(this@MainHomeScreenActivity, enabled)
                Log.d("Analytics", "Analytics are $enabled")
            }
        }

        // Sort out the window
        enableEdgeToEdge()
        lifecycleScope.launch {
            globalViewModel.showStatusBar.collect { show ->
                window.configureStatusBar(hide = !show)
                window.configureNavBar(hide = false)
            }
        }

        // Set up the screen time tracking clean-up
        ClearOldDataWorker.scheduleDailyCleanup(this)

        // Determine start destination before hiding splash screen
        var startDestination by mutableStateOf<AppNavKey?>(null)
        lifecycleScope.launch {
            val isFirstTime = globalViewModel.firstTime.first()
            startDestination = if (isFirstTime) AppNavKey.Onboarding else AppNavKey.Home
        }

        // Keep splash screen visible until we know where to go and essential data is loaded
        splashScreen.setKeepOnScreenCondition {
            startDestination == null || !globalViewModel.initializationState.value.isAllLoaded
        }

        // Subscribe to notifications via flavour-specific initialiser
        messagingInitializer.initialize(this)

        // Set up the application content
        setContent {
            val destination = startDestination
            if (destination != null) {
                // Set haptic feedback
                val hapticEnabled by globalViewModel.hapticFeedBackEnabled.collectAsState(
                    initial = DefaultSettings.HAPTIC_FEEDBACK
                )
                val view = LocalView.current
                LaunchedEffect(hapticEnabled) {
                    // Also covers non-Compose View calls in the main window
                    view.isHapticFeedbackEnabled = hapticEnabled
                }

                val defaultHaptics = LocalHapticFeedback.current
                CompositionLocalProvider(
                    LocalHapticFeedback provides if (hapticEnabled) defaultHaptics else noOpHapticFeedback
                ) {
                    EscapeTheme {
                        SetupNavDisplay(destination)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        // Responsible for taking you to the favourites page when you press the home button
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            when (activeBackStack?.lastOrNull()) {
                null, AppNavKey.Onboarding -> return // Don't leave onboarding or navigate before composition
                AppNavKey.Home -> {
                    navRouter.scrollToMainPage(animated = true)
                }
                else -> {
                    navRouter.navigateTo(AppNavKey.Home, true)
                    navRouter.scrollToMainPage(animated = false)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        // Check if we need to update screen time when coming back from an app
        lifecycleScope.launch(Dispatchers.IO) {
            if (screenTimeViewModel.hasActiveSession()) {
                val packageName = screenTimeViewModel.getActiveSessionPackageName() ?: ""
                if (packageName.isNotEmpty()) {
                    screenTimeViewModel.onAppClosed(packageName)
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()

        // Stop listening for widgets
        try {
            widgetHostManager.stopListening()
        } catch (e: Exception) {
            Log.e("Widgets", "Error stopping AppWidgetHost in onStop", e)
        }
    }

    /**
     * Sets up main navigation display for the app
     *
     * @param startDestination Where to start
     */
    @Composable
    private fun SetupNavDisplay(startDestination: AppNavKey) {
        val backStack = rememberNavBackStack(startDestination)
        activeBackStack = backStack
        val showWallpaper by globalViewModel.showWallpaper.collectAsState(initial = false)

        // Listener for all nav events
        LaunchedEffect(Unit) {
            navRouter.navigationEvents.collect { event ->
                when (event) {
                    is NavEvent.NavigateTo -> {
                        if (event.clearBackStack) {
                            backStack.removeAll { it != event.key }
                            if (backStack.isEmpty() || backStack.last() != event.key) {
                                backStack.add(event.key)
                            }
                        } else if (backStack.lastOrNull() != event.key) {
                            backStack.add(event.key)
                        }
                    }

                    NavEvent.PopBackStack -> {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    }
                }
            }
        }

        var isWidgetCutoutActive by remember { mutableStateOf(false) }
        var isOpenChallengeVisible by remember { mutableStateOf(false) }
        val currentKey = backStack.lastOrNull()
        val previousKey = backStack.getOrNull(backStack.lastIndex - 1)
        val isInSettings = currentKey is AppNavKey.Settings
        val isOnWidgetOptions = currentKey == AppNavKey.Settings.Widget

        // Stays true inside sub-settings pages and for the duration of the pop back to MainSettingsPage
        var keepSettingsBackdrop by remember { mutableStateOf(false) }
        LaunchedEffect(currentKey, previousKey) {
            when {
                !isInSettings -> keepSettingsBackdrop = false
                previousKey is AppNavKey.Settings -> keepSettingsBackdrop = true
                else -> {
                    delay(TRANSITION_DURATION.toLong().milliseconds)
                    keepSettingsBackdrop = false
                }
            }
        }

        val showSettingsBackdrop = isInSettings &&
                (previousKey is AppNavKey.Settings || keepSettingsBackdrop) &&
                !(isOnWidgetOptions && isWidgetCutoutActive)

        if (!showWallpaper) {
            Box(Modifier.background(color = MaterialTheme.colorScheme.surface).fillMaxSize())
        } else if (showSettingsBackdrop) {
            Box(Modifier.background(color = MaterialTheme.colorScheme.background).fillMaxSize())
        }

        // Keep status bar icons readable against the themed background (dark icons on a light surface)
        val showWallpaperOnScreen = showWallpaper && currentKey == AppNavKey.Home && !isOpenChallengeVisible
        val useDarkStatusBarIcons = when {
            isOpenChallengeVisible -> MaterialTheme.colorScheme.primaryContainer.luminance() > 0.5f
            showWallpaperOnScreen -> false
            isInSettings -> MaterialTheme.colorScheme.background.luminance() > 0.5f
            else -> MaterialTheme.colorScheme.surface.luminance() > 0.5f
        }
        val configuration = LocalConfiguration.current
        DisposableEffect(useDarkStatusBarIcons, configuration) {
            val barStyle = if (useDarkStatusBarIcons) {
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                )
            } else {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            }
            enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle
            )
            onDispose {}
        }

        val showStatusBar by globalViewModel.showStatusBar.collectAsState(initial = DefaultSettings.SHOW_STATUS_BAR)

        StatusBarScrim(
            visible = showWallpaper && showStatusBar && currentKey == AppNavKey.Home
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize()
        ) {
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<AppNavKey.Home> { key ->
                        ScreenSurface(
                            key = key,
                            backStack = backStack,
                            backgroundColor = null
                        ) {
                            MainPagerScreen(
                                onOpenChallengeVisibleChange = { isOpenChallengeVisible = it }
                            )
                        }
                    }
                    entry<AppNavKey.Onboarding> { key ->
                        ScreenSurface(key = key, backStack = backStack) {
                            Onboarding()
                        }
                    }
                    entry<AppNavKey.Settings.MainSettingsPage> { key ->
                        ScreenSurface(key = key, backStack = backStack) {
                            MainSettingsPage(
                                goBack = {
                                    backStack.removeLastOrNull()
                                },
                                onNavigate = { key ->
                                    if (backStack.lastOrNull() != key) {
                                        backStack.add(key)
                                    }
                                }
                            )
                        }
                    }
                    entry<AppNavKey.Settings.HiddenApps> { key ->
                        ScreenSurface(key = key, backStack = backStack) {
                            BulkManageHiddenApps()
                        }
                    }
                    entry<AppNavKey.Settings.OpenChallenges> { key ->
                        ScreenSurface(key = key, backStack = backStack) {
                            OpenChallengeSettings()
                        }
                    }
                    entry<AppNavKey.Settings.ChooseFont> { key ->
                        ScreenSurface(key = key, backStack = backStack) {
                            ChooseFont { backStack.removeLastOrNull() }
                        }
                    }
                    entry<AppNavKey.Settings.DevOptions> { key ->
                        ScreenSurface(key = key, backStack = backStack) {
                            DevOptions { backStack.removeLastOrNull() }
                        }
                    }
                    entry<AppNavKey.Settings.Theme> { key ->
                        ScreenSurface(key = key, backStack = backStack) {
                            ThemeOptions(goBack = { backStack.removeLastOrNull() })
                        }
                    }
                    entry<AppNavKey.Settings.Widget> { key ->
                        ScreenSurface(
                            key = key,
                            backStack = backStack,
                            backgroundColor = null
                        ) {
                            // This is all to do with making the cutout and making it animate
                            val transition = LocalNavAnimatedContentScope.current.transition
                            val dispatcher = LocalNavigationEventDispatcherOwner.current?.navigationEventDispatcher
                            val gestureState = dispatcher?.transitionState?.collectAsState()?.value
                                ?: NavigationEventTransitionState.Idle
                            val isBackGestureInProgress = gestureState is NavigationEventTransitionState.InProgress
                            val backProgress = (gestureState as? NavigationEventTransitionState.InProgress)
                                ?.latestEvent?.progress ?: 0f

                            var hasEntered by remember { mutableStateOf(false) }
                            LaunchedEffect(transition.currentState, transition.targetState) {
                                if (transition.currentState == EnterExitState.Visible &&
                                    transition.targetState == EnterExitState.Visible
                                ) {
                                    hasEntered = true
                                }
                            }

                            val showCutout = hasEntered &&
                                    transition.targetState == EnterExitState.Visible &&
                                    !isBackGestureInProgress

                            LaunchedEffect(showCutout) {
                                isWidgetCutoutActive = showCutout
                            }
                            DisposableEffect(Unit) {
                                onDispose { isWidgetCutoutActive = false }
                            }

                            WidgetOptions(
                                onBackClick = { backStack.removeLastOrNull() },
                                showWallpaperCutout = showCutout,
                                backProgress = backProgress
                            )
                        }
                    }
                    entry<AppNavKey.Settings.BulkFavouriteApps> { key ->
                        ScreenSurface(key = key, backStack = backStack) {
                            BulkFavouritesManager()
                        }
                    }
                    entry<AppNavKey.Settings.LegalText> { key ->
                        ScreenSurface(key = key, backStack = backStack) {
                            LegalTextPage(
                                title = key.title,
                                text = key.text,
                                goBack = { backStack.removeLastOrNull() }
                            )
                        }
                    }
                },
                transitionSpec = {
                    enterTransition()
                },
                popTransitionSpec = {
                    exitTransition()
                },
                predictivePopTransitionSpec = {
                    exitTransition()
                }
            )
        }
    }

    private val noOpHapticFeedback = object : HapticFeedback {
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
    }
}