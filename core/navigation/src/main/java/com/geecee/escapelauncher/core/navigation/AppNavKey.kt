package com.geecee.escapelauncher.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Top-level application destinations for Navigation 3.
 */
sealed interface AppNavKey : NavKey {
    @Serializable
    data object Home : AppNavKey

    @Serializable
    data object Onboarding : AppNavKey

    sealed interface Settings : AppNavKey {
        @Serializable
        data object MainSettingsPage : Settings

        @Serializable
        data object HiddenApps : Settings

        @Serializable
        data object OpenChallenges : Settings

        @Serializable
        data object ChooseFont : Settings

        @Serializable
        data object DevOptions : Settings

        @Serializable
        data object Theme : Settings

        @Serializable
        data object Widget : Settings

        @Serializable
        data object BulkHiddenApps : Settings

        @Serializable
        data object BulkFavouriteApps : Settings

        @Serializable
        data object FontLicences : Settings

        @Serializable
        data object PrivacyPolicy : Settings
    }
}