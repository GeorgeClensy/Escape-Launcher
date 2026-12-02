package com.geecee.escapelauncher.core.navigation

import kotlinx.coroutines.flow.Flow

interface NavRouter {
    val navigationEvents: Flow<NavEvent>
    val scrollToMainPageEvents: Flow<Boolean>

    fun navigateTo(key: AppNavKey, clearBackStack: Boolean = false)
    fun popBackStack()
    fun scrollToMainPage(animated: Boolean)
}