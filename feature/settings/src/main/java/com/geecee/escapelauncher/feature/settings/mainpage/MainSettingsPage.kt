package com.geecee.escapelauncher.feature.settings.mainpage

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.common.configureStatusBar
import com.geecee.escapelauncher.core.common.loadTextFromAssets
import com.geecee.escapelauncher.core.navigation.AppNavKey
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.EscapeHeader
import com.geecee.escapelauncher.core.ui.composables.EscapeSubhead
import com.geecee.escapelauncher.core.ui.composables.FooterBox
import com.geecee.escapelauncher.core.ui.composables.settings.NotDefaultLauncher
import com.geecee.escapelauncher.core.ui.composables.settings.NotificationPermission
import com.geecee.escapelauncher.core.ui.composables.settings.ScreenTimeAccessibilityCard
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsNavigationItem
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSingleChoiceSegmentedButtons
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSlider
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSmallSpacer
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSpacer
import com.geecee.escapelauncher.core.ui.composables.settings.SettingsSwitch
import com.geecee.escapelauncher.core.ui.utils.rememberLocationPermissionController
import com.geecee.escapelauncher.core.ui.utils.rememberNotificationPermissionController
import com.geecee.escapelauncher.feature.settings.weather.WeatherAppPicker
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalLocale

private enum class SetupBanner {
    DefaultLauncher,
    NotificationPermission,
    ScreenTimeAccessibility,
    None
}

/**
 * Fist page of settings, contains navigation to all the other pages
 *
 * @param goBack When back button is pressed
 * @param onNavigate Callback to navigate to a settings sub-page
 *
 * @see Settings
 */
@Composable
fun MainSettingsPage(
    goBack: () -> Unit,
    onNavigate: (AppNavKey) -> Unit,
    mainSettingsPageViewModel: MainSettingsPageViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val resources = LocalResources.current

    val installedApps by mainSettingsPageViewModel.installedApps.collectAsState()
    val uiState by mainSettingsPageViewModel.uiState.collectAsState()
    var showWeatherAppPicker by remember { mutableStateOf(false) }
    val locationPermissionController = rememberLocationPermissionController()
    val notificationPermissionController = rememberNotificationPermissionController()
    val isLocationGranted = locationPermissionController.isGranted
    val isNotificationPermissionGranted = notificationPermissionController.isGranted

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                mainSettingsPageViewModel.updateLauncherStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // To show the default launcher prompt, the activity must be started for a result so this is required instead of Context.startActivity
    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        mainSettingsPageViewModel.updateLauncherStatus()
    }

    val isDefaultLauncher by mainSettingsPageViewModel.isDefaultLauncher.collectAsState()
    val isPrivateSpaceAvailable =
        isDefaultLauncher && Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM && mainSettingsPageViewModel.isPrivateSpaceSupported() && mainSettingsPageViewModel.privateSpaceExists()

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            item(key = "header") {
                EscapeHeader(
                    goBack = goBack, title = stringResource(R.string.settings)
                )
            }

            val activeBanner = when {
                !isDefaultLauncher -> SetupBanner.DefaultLauncher
                !mainSettingsPageViewModel.appConfiguration.isFoss &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !isNotificationPermissionGranted -> SetupBanner.NotificationPermission
                !uiState.isScreenTimeAccessibilityEnabled -> SetupBanner.ScreenTimeAccessibility
                else -> SetupBanner.None
            }

            item(key = "setup_banner_slot") {
                AnimatedContent(
                    targetState = activeBanner,
                    transitionSpec = {
                        val exitDuration = 300
                        val enterDuration = 400

                        (fadeIn(animationSpec = tween(durationMillis = enterDuration, delayMillis = exitDuration))
                            .togetherWith(fadeOut(animationSpec = tween(durationMillis = exitDuration))))
                            .using(SizeTransform(clip = false))
                    },
                    label = "SetupBannerTransition"
                ) { banner ->
                    if (banner != SetupBanner.None) {
                        Column {
                            when (banner) {
                                SetupBanner.DefaultLauncher -> {
                                    NotDefaultLauncher {
                                        val intent = mainSettingsPageViewModel.getPromptDefaultLauncherIntent()
                                        roleLauncher.launch(intent)
                                    }
                                }
                                SetupBanner.NotificationPermission -> {
                                    NotificationPermission {
                                        notificationPermissionController.requestOrOpenSettings()
                                    }
                                }
                                SetupBanner.ScreenTimeAccessibility -> {
                                    ScreenTimeAccessibilityCard {
                                        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                            addFlags(FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }


            //General
            item(key = "general_subhead") {
                EscapeSubhead(
                    title = stringResource(id = R.string.general), topPadding = 0.dp
                )
            }

            item(key = "theme") {
                SettingsNavigationItem(
                    label = stringResource(id = R.string.theme),
                    diagonalArrow = false,
                    isTopOfGroup = true,
                    onClick = { onNavigate(AppNavKey.Settings.Theme) })
            }

            item(key = "font") {
                SettingsNavigationItem(
                    label = stringResource(id = R.string.choose_font),
                    diagonalArrow = false,
                    onClick = { onNavigate(AppNavKey.Settings.ChooseFont) })
            }

            item(key = "show_status_bar") {
                SettingsSwitch(
                    label = stringResource(id = R.string.show_status_bar),
                    checked = uiState.showStatusBar,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setShowStatusBar(it)
                        activity?.window?.configureStatusBar(hide = !it)
                    })
            }

            item(key = "haptic") {
                SettingsSwitch(
                    label = stringResource(id = R.string.haptic_feedback),
                    isBottomOfGroup = true,
                    checked = uiState.hapticFeedBackEnabled,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setHapticFeedback(it)
                    })
            }

            // Home options
            item(key = "home_options_subhead") { EscapeSubhead(title = stringResource(R.string.home)) }

            item(key = "show_clock") {
                SettingsSwitch(
                    label = stringResource(id = R.string.show_clock),
                    checked = uiState.showClock,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setShowClock(it)
                    },
                    isTopOfGroup = true
                )
            }

            item(key = "12h_clock") {
                SettingsSwitch(
                    label = stringResource(id = R.string.twelve_hour_clock_setting),
                    checked = uiState.twelveHourClock,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setTwelveHourClock(it)
                    })
            }

            item(key = "big_clock") {
                SettingsSwitch(
                    label = stringResource(id = R.string.big_clock),
                    checked = uiState.bigClock,
                    isBottomOfGroup = true,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setBigClock(it)
                    })
            }

            item(key = "clock_group_spacer") {
                SettingsSmallSpacer()
            }

            item(key = "show_date") {
                SettingsSwitch(
                    label = stringResource(id = R.string.date),
                    checked = uiState.showDate,
                    isTopOfGroup = true,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setShowDate(it)
                    })
            }

            item(key = "screen_time_home") {
                SettingsSwitch(
                    label = stringResource(id = R.string.screen_time_on_home_screen),
                    checked = uiState.showScreenTimeHome,
                    isBottomOfGroup = true,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setShowScreenTimeHome(it)
                    })
            }

            item(key = "date_group_spacer") {
                SettingsSmallSpacer()
            }

            if (!mainSettingsPageViewModel.appConfiguration.isFoss) {
                item(key = "weather") {
                    AnimatedVisibility(
                        isLocationGranted, enter = fadeIn(), exit = fadeOut()
                    ) {
                        Column {
                            SettingsSwitch(
                                label = stringResource(id = R.string.show_weather),
                                checked = uiState.showWeather,
                                isTopOfGroup = true,
                                onCheckedChange = {
                                    mainSettingsPageViewModel.setShowWeather(it)
                                })

                            SettingsSwitch(
                                label = stringResource(id = R.string.use_fahrenheit),
                                checked = uiState.useFahrenheit,
                                onCheckedChange = {
                                    mainSettingsPageViewModel.setUseFahrenheit(it)
                                })

                            SettingsNavigationItem(
                                label = stringResource(id = R.string.choose_weather_app),
                                diagonalArrow = false,
                                isBottomOfGroup = true,
                                onClick = { showWeatherAppPicker = true },
                                subtitle = stringResource(R.string.choose_weather_app_description)
                            )
                        }
                    }
                }

                item(key = "grant_location_permission") {
                    if (!isLocationGranted) {
                        SettingsNavigationItem(
                            label = stringResource(R.string.grant_location_permission),
                            diagonalArrow = true,
                            isTopOfGroup = true,
                            isBottomOfGroup = true,
                            onClick = {
                                locationPermissionController.requestOrOpenSettings()
                            })
                    }
                }

                item(key = "weather_group_spacer") {
                    SettingsSmallSpacer()
                }
            }

            item(key = "widget") {
                SettingsNavigationItem(
                    label = stringResource(id = R.string.widget),
                    diagonalArrow = false,
                    isTopOfGroup = true,
                    isBottomOfGroup = true,
                    onClick = { onNavigate(AppNavKey.Settings.Widget) })
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                item(key = "double_tap_to_lock_top_spacer") {
                    SettingsSmallSpacer()
                }

                item(key = "double_tap_to_lock") {
                    SettingsSwitch(
                        label = stringResource(id = R.string.double_tap_to_lock),
                        checked = uiState.doubleTapToLock && uiState.isScreenLockAccessibilityEnabled,
                        onCheckedChange = {
                            mainSettingsPageViewModel.setDoubleTapToLock(it)
                        },
                        isTopOfGroup = true,
                        isBottomOfGroup = uiState.isScreenLockAccessibilityEnabled,
                        enabled = uiState.isScreenLockAccessibilityEnabled
                    )
                }

                if (!uiState.isScreenLockAccessibilityEnabled) {
                    item(key = "enable_accessibility") {
                        SettingsNavigationItem(
                            label = stringResource(R.string.enable_accessibility),
                            isBottomOfGroup = true,
                            diagonalArrow = true,
                            onClick = {
                                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                intent.addFlags(FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            })
                    }
                }
            }


            //Alignment Options
            item(key = "alignment_subhead") { EscapeSubhead(title = stringResource(R.string.alignments)) }

            item(key = "home_alignment") {
                val homeHorizontalOptions = listOf(
                    stringResource(R.string.left),
                    stringResource(R.string.centre),
                    stringResource(R.string.right)
                )

                SettingsSingleChoiceSegmentedButtons(
                    label = stringResource(id = R.string.home),
                    options = homeHorizontalOptions,
                    selectedIndex = uiState.homeAlignment,
                    onSelectedIndexChange = { newIndex ->
                        mainSettingsPageViewModel.setHomeAlignment(newIndex)
                    },
                    isTopOfGroup = true
                )
            }

            item(key = "home_v_alignment") {
                val homeVerticalOptions = listOf(
                    stringResource(R.string.top),
                    stringResource(R.string.centre),
                    stringResource(R.string.bottom)
                )

                SettingsSingleChoiceSegmentedButtons(
                    label = " ",
                    options = homeVerticalOptions,
                    selectedIndex = uiState.homeVAlignment,
                    onSelectedIndexChange = { newIndex ->
                        mainSettingsPageViewModel.setHomeVAlignment(newIndex)
                    },
                    isBottomOfGroup = true
                )
            }

            item(key = "alignments_spacer") {
                SettingsSmallSpacer()
            }

            item(key = "apps_alignment") {
                val appsAlignmentOptions = listOf(
                    stringResource(R.string.left),
                    stringResource(R.string.centre),
                    stringResource(R.string.right)
                )

                SettingsSingleChoiceSegmentedButtons(
                    label = stringResource(id = R.string.apps),
                    options = appsAlignmentOptions,
                    selectedIndex = uiState.appsAlignment,
                    onSelectedIndexChange = { newIndex ->
                        mainSettingsPageViewModel.setAppsAlignment(newIndex)
                    },
                    isTopOfGroup = true,
                    isBottomOfGroup = true
                )
            }

            // Search settings
            item(key = "search_subhead") { EscapeSubhead(title = stringResource(R.string.search)) }

            item(key = "show_search_box") {
                SettingsSwitch(
                    label = stringResource(id = R.string.search_box),
                    checked = uiState.showSearchBox,
                    isTopOfGroup = true,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setShowSearchBox(it)
                    })
            }

            item(key = "quick_search") {
                SettingsSwitch(
                    label = stringResource(id = R.string.auto_open),
                    checked = uiState.automaticallyOpenAppsInSearch && uiState.showSearchBox,
                    isBottomOfGroup = false,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setAutomaticallyOpenAppsInSearch(it)
                    },
                    subtitle = stringResource(R.string.quick_search_description),
                    enabled = uiState.showSearchBox
                )
            }

            item(key = "search_hidden_items") {
                SettingsSwitch(
                    label = stringResource(R.string.show_hidden_apps_in_search),
                    checked = uiState.showHiddenAppsInSearch && uiState.showSearchBox,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setShowHiddenAppsInSearch(it)
                    },
                    enabled = uiState.showSearchBox
                )
            }

            item(key = "apps_list_auto_search") {
                SettingsSwitch(
                    label = stringResource(id = R.string.apps_list_auto_search),
                    checked = uiState.searchAutoOpen && uiState.showSearchBox,
                    isBottomOfGroup = true,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setSearchAutoOpen(it)
                    },
                    enabled = uiState.showSearchBox
                )
            }

            //Screen time
            item(key = "screen_time_subhead") { EscapeSubhead(title = stringResource(R.string.screen_time)) }

            item(key = "screen_time_app") {
                SettingsSwitch(
                    label = stringResource(id = R.string.screen_time_on_app),
                    checked = uiState.showScreenTimeApp,
                    isTopOfGroup = true,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setShowScreenTimeApp(it)
                    })
            }

            item(key = "day_start_hour") {
                SettingsSlider(
                    label = stringResource(R.string.day_start_time),
                    subtitle = String.format(LocalLocale.current.platformLocale, "%02d:00", uiState.dayStartHour),
                    value = uiState.dayStartHour.coerceIn(0, 6).toFloat(),
                    onValueChange = { newValue ->
                        val rounded = newValue.roundToInt()
                        if (rounded != uiState.dayStartHour) {
                            mainSettingsPageViewModel.setDayStartHour(rounded)
                        }
                    },
                    valueRange = 0f..6f,
                    steps = 5, // 00:00, 01:00, 02:00, 03:00, 04:00, 05:00, 06:00
                    onReset = {
                        mainSettingsPageViewModel.setDayStartHour(DefaultSettings.DAY_START_HOUR)
                    },
                    resetButtonContentDescription = stringResource(R.string.reset_to_default)
                )
            }

            item(key = "enhanced_screen_time") {
                SettingsNavigationItem(
                    label = stringResource(R.string.enhanced_screen_time),
                    subtitle = stringResource(
                        if (uiState.isScreenTimeAccessibilityEnabled) {
                            R.string.enhanced_screen_time_enabled
                        } else {
                            R.string.enhanced_screen_time_description
                        }
                    ),
                    diagonalArrow = !uiState.isScreenTimeAccessibilityEnabled,
                    replaceIconWhichCheck = uiState.isScreenTimeAccessibilityEnabled,
                    onClick = {
                        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                        intent.addFlags(FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    })
            }

            item(key = "hide_screen_time_page") {
                SettingsSwitch(
                    label = stringResource(id = R.string.hide_screen_time_page),
                    checked = uiState.hideScreenTimePage,
                    isBottomOfGroup = true,
                    onCheckedChange = {
                        mainSettingsPageViewModel.setHideScreenTimePage(it)
                    })
            }

            //Apps
            item(key = "apps_subhead") {
                EscapeSubhead(
                    title = stringResource(R.string.apps)
                )
            }

            item(key = "manage_fav_apps") {
                SettingsNavigationItem(
                    label = stringResource(R.string.manage_favourite_apps),
                    diagonalArrow = false,
                    isTopOfGroup = true,
                    onClick = {
                        onNavigate(AppNavKey.Settings.BulkFavouriteApps)
                    })
            }

            item(key = "manage_hidden_apps") {
                SettingsNavigationItem(
                    label = stringResource(id = R.string.manage_hidden_apps),
                    diagonalArrow = false,
                    onClick = { onNavigate(AppNavKey.Settings.HiddenApps) })
            }

            item(key = "manage_open_challenges") {
                SettingsNavigationItem(
                    label = stringResource(id = R.string.manage_open_challenges),
                    diagonalArrow = false,
                    onClick = { onNavigate(AppNavKey.Settings.OpenChallenges) })
            }

            item(key = "open_challenge_length") {
                SettingsSlider(
                    label = stringResource(R.string.countdown_duration),
                    subtitle = "${uiState.openChallengeDuration}s",
                    value = uiState.openChallengeDuration.coerceIn(
                            DefaultSettings.OPEN_CHALLENGE_DURATION,
                            60
                        ).toFloat(),
                    onValueChange = { newValue ->
                        val rounded = newValue.roundToInt()
                        if (rounded != uiState.openChallengeDuration) {
                            mainSettingsPageViewModel.setOpenChallengeDuration(rounded)
                        }
                    },
                    valueRange = DefaultSettings.OPEN_CHALLENGE_DURATION.toFloat()..60f,
                    steps = 7, // 20, 25, 30, 35, 40, 45, 50, 55, 60s
                    onReset = {
                        mainSettingsPageViewModel.setOpenChallengeDuration(
                            DefaultSettings.OPEN_CHALLENGE_DURATION
                        )
                    },
                    isBottomOfGroup = !isPrivateSpaceAvailable,
                    resetButtonContentDescription = stringResource(R.string.reset_to_default),
                    resetButtonEnabled = false
                )
            }

            if (isPrivateSpaceAvailable) {
                item(key = "hide_private_space") {
                    SettingsSwitch(
                        label = stringResource(R.string.hide_private_space),
                        subtitle = stringResource(R.string.type_private_space_to_show),
                        checked = uiState.hidePrivateSpace && uiState.showSearchBox,
                        enabled = uiState.showSearchBox,
                        isBottomOfGroup = true,
                        onCheckedChange = {
                            mainSettingsPageViewModel.setHidePrivateSpace(it)
                        })
                }
            }

            //Other
            item(key = "other_subhead") { EscapeSubhead(title = stringResource(id = R.string.other)) }

            item(key = "make_default_launcher") {
                SettingsNavigationItem(
                    label = stringResource(id = R.string.make_default_launcher),
                    diagonalArrow = true,
                    isTopOfGroup = true,
                    isBottomOfGroup = mainSettingsPageViewModel.appConfiguration.isFoss,
                    onClick = {
                        val intent = mainSettingsPageViewModel.getPromptDefaultLauncherIntent()
                        roleLauncher.launch(intent)
                    })
            }

            if (!mainSettingsPageViewModel.appConfiguration.isFoss) {
                item(key = "analytics") {
                    SettingsSwitch(
                        label = stringResource(id = R.string.analytics),
                        checked = uiState.allowAnalytics,
                        onCheckedChange = {
                            mainSettingsPageViewModel.setAllowAnalytics(it)
                        })
                }
            }

            if (!mainSettingsPageViewModel.appConfiguration.isFoss) {
                item(key = "privacy_policy") {
                    SettingsNavigationItem(
                        label = stringResource(id = R.string.read_privacy_policy),
                        diagonalArrow = false,
                        isBottomOfGroup = true,
                        onClick = {
                            onNavigate(
                                AppNavKey.Settings.LegalText(
                                    title = resources.getString(R.string.read_privacy_policy),
                                    text = loadTextFromAssets(
                                        context, "Privacy Policy.txt"
                                    ).orEmpty()
                                )
                            )
                        })
                }
            }

            item(key = "spacer1") { SettingsSpacer() }

            item(key = "footer") {
                FooterBox(
                    text = mainSettingsPageViewModel.appConfiguration.appName + " " + mainSettingsPageViewModel.appConfiguration.appVersion,
                    secondText = mainSettingsPageViewModel.appConfiguration.appFlavour,
                    onSponsorClick = {
                        val url = "https://github.com/sponsors/GeorgeClensy"
                        val i = Intent(Intent.ACTION_VIEW)
                        i.data = url.toUri()
                        i.addFlags(FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(i)
                    },
                    icon = painterResource(R.drawable.outlineicon),
                    sponsorButtonText = stringResource(R.string.sponsor),
                    onBackgroundClick = {
                        onNavigate(AppNavKey.Settings.DevOptions)
                    })
            }

            item(key = "spacer2") { SettingsSpacer() }
            item(key = "spacer3") { SettingsSpacer() }
        }

        if (showWeatherAppPicker) {
            WeatherAppPicker(apps = installedApps, onAppSelected = { app ->
                mainSettingsPageViewModel.setWeatherAppPackage(app.packageName)
                showWeatherAppPicker = false
            }, onDismiss = { showWeatherAppPicker = false })
        }
    }
}