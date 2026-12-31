package com.geecee.escapelauncher.feature.onboarding.accessibility

import androidx.lifecycle.ViewModel
import com.geecee.escapelauncher.core.domain.repository.android.SystemActionsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AccessibilityViewModel @Inject constructor(
    systemActionsRepository: SystemActionsRepository
) : ViewModel() {
    val isScreenLockAccessibilityEnabled = systemActionsRepository.isScreenLockAccessibilityEnabled
    val isScreenTimeAccessibilityEnabled = systemActionsRepository.isScreenTimeAccessibilityEnabled
}
