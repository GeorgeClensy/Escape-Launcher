package com.geecee.escapelauncher.feature.settings.font

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geecee.escapelauncher.core.domain.repository.settings.AppearanceRepository
import com.geecee.escapelauncher.core.navigation.AppNavKey
import com.geecee.escapelauncher.core.navigation.NavRouter
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class FontChooserViewModel @Inject constructor(
    private val appearanceRepository: AppearanceRepository,
    private val navRouter: NavRouter
) : ViewModel() {
    val font = appearanceRepository.font

    fun setFont(value: String) {
        viewModelScope.launch {
            appearanceRepository.setFont(value)
        }
    }

    fun navigateToLegalText(title: String, text: String) {
        navRouter.navigateTo(
            AppNavKey.Settings.LegalText(title = title, text = text)
        )
    }
}
