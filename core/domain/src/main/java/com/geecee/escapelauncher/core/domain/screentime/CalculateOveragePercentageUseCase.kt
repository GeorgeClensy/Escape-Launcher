package com.geecee.escapelauncher.core.domain.screentime

import javax.inject.Inject

class CalculateOveragePercentageUseCase @Inject constructor() {
    operator fun invoke(screenTime: Long): Int {
        val recommendedTime: Double = 0.5 * 60 * 60 * 1000 // 1 hour in milliseconds

        // If screen time is less than or equal to the recommended time, return 0%
        if (screenTime <= recommendedTime) {
            return 0
        }

        // Calculate the overage percentage
        val overage = screenTime - recommendedTime
        val percentage = (overage.toFloat() / recommendedTime) * 100

        return percentage.toInt()
    }
}