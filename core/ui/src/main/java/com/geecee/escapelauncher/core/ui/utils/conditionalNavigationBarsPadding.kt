package com.geecee.escapelauncher.core.ui.utils

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.Modifier

fun Modifier.conditionalNavigationBarsPadding(enabled: Boolean): Modifier {
    return if(enabled) {
        this.navigationBarsPadding()
    }
    else {
        this
    }
}