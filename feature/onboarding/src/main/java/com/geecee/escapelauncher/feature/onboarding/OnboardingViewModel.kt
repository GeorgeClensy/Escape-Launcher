package com.geecee.escapelauncher.feature.onboarding

import android.content.Intent
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geecee.escapelauncher.core.domain.launcher.GetIsDefaultLauncherUseCase
import com.geecee.escapelauncher.core.domain.launcher.SetDefaultLauncherUseCase
import com.geecee.escapelauncher.core.domain.onboarding.GetOnboardingScreenUseCase
import com.geecee.escapelauncher.core.domain.repository.settings.LauncherBehaviorRepository
import com.geecee.escapelauncher.core.domain.repository.settings.OnboardingRepository
import com.geecee.escapelauncher.core.navigation.AppNavKey
import com.geecee.escapelauncher.core.navigation.NavRouter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val onboardingRepository: OnboardingRepository,
    launcherBehaviorRepository: LauncherBehaviorRepository,
    getOnboardingScreensUseCase: GetOnboardingScreenUseCase,
    private val getIsDefaultLauncherUseCase: GetIsDefaultLauncherUseCase,
    private val setDefaultLauncherUseCase: SetDefaultLauncherUseCase,
    private val savedStateHandle: SavedStateHandle,
    val navRouter: NavRouter
) : ViewModel() {
    val screens = getOnboardingScreensUseCase()

    private val _isDefaultLauncher = MutableStateFlow(false)
    val isDefaultLauncher: StateFlow<Boolean> = _isDefaultLauncher.asStateFlow()

    fun updateLauncherStatus() {
        _isDefaultLauncher.value = getIsDefaultLauncherUseCase()
    }

    fun getPromptDefaultLauncherIntent(): Intent {
        return setDefaultLauncherUseCase()
    }

    init {
        updateLauncherStatus()
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            // The caller immediately pops this nav entry, which clears this ViewModel and cancels
            // viewModelScope. Make sure the DataStore writes still complete or the user would be
            // shown onboarding again on the next launch.
            withContext(NonCancellable) {
                onboardingRepository.setFirstTime(false)
                onboardingRepository.setCurrentOnboardingPage(0)
            }
            navRouter.navigateTo(AppNavKey.Home, true)
        }
    }

    /**
     * Index of the onboarding page to show. `null` until the persisted page has been loaded on
     * a fresh activity (for example when Android relaunches us in the home task after the
     * default launcher changes).
     */
    val currentPageIndex: StateFlow<Int?> = onboardingRepository.currentOnboardingPage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = savedStateHandle[KEY_CURRENT_PAGE_INDEX]
        )

    val hapticFeedBackEnabled = launcherBehaviorRepository.hapticFeedBackEnabled

    fun onPageSettled(pageIndex: Int) {
        savedStateHandle[KEY_CURRENT_PAGE_INDEX] = pageIndex
        viewModelScope.launch {
            onboardingRepository.setCurrentOnboardingPage(pageIndex)
        }
    }

    companion object {
        private const val KEY_CURRENT_PAGE_INDEX = "current_page_index"
    }
}
