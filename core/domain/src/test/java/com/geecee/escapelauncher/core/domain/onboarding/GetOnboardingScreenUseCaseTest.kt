package com.geecee.escapelauncher.core.domain.onboarding

import com.geecee.escapelauncher.core.domain.repository.AppConfiguration
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetOnboardingScreenUseCaseTest {

    private val appConfiguration: AppConfiguration = mockk()
    private lateinit var useCase: GetOnboardingScreenUseCase

    @Before
    fun setup() {
        // Default setup
        every { appConfiguration.isFoss } returns false
        every { appConfiguration.sdkInt } returns 28
    }

    @Test
    fun `should show all screens when not FOSS and SDK is 33 or higher`() {
        every { appConfiguration.sdkInt } returns 33
        useCase = GetOnboardingScreenUseCase(appConfiguration)
        val screens = useCase()

        assertTrue(screens.contains(OnboardingScreen.WELCOME))
        assertTrue(screens.contains(OnboardingScreen.STATISTICS))
        assertTrue(screens.contains(OnboardingScreen.FAVORITES))
        assertTrue(screens.contains(OnboardingScreen.DEFAULT_LAUNCHER))
        assertTrue(screens.contains(OnboardingScreen.LOCATION))
        assertTrue(screens.contains(OnboardingScreen.NOTIFICATIONS))
        assertTrue(screens.contains(OnboardingScreen.ANALYTICS))
        assertTrue(screens.contains(OnboardingScreen.ACCESSIBILITY))
        assertTrue(screens.contains(OnboardingScreen.FINISHED))
    }

    @Test
    fun `should omit FOSS-sensitive screens when build is FOSS`() {
        every { appConfiguration.isFoss } returns true
        useCase = GetOnboardingScreenUseCase(appConfiguration)
        val screens = useCase()

        assertFalse(screens.contains(OnboardingScreen.LOCATION))
        assertFalse(screens.contains(OnboardingScreen.NOTIFICATIONS))
        assertFalse(screens.contains(OnboardingScreen.ANALYTICS))
        assertTrue(screens.contains(OnboardingScreen.ACCESSIBILITY))
    }

    @Test
    fun `should omit NOTIFICATIONS screen when SDK is lower than 33`() {
        every { appConfiguration.sdkInt } returns 32
        useCase = GetOnboardingScreenUseCase(appConfiguration)
        val screens = useCase()

        assertFalse(screens.contains(OnboardingScreen.NOTIFICATIONS))
        assertTrue(screens.contains(OnboardingScreen.LOCATION))
    }

    @Test
    fun `should omit ACCESSIBILITY screen when SDK is lower than P`() {
        every { appConfiguration.sdkInt } returns 26
        useCase = GetOnboardingScreenUseCase(appConfiguration)
        val screens = useCase()

        assertFalse(screens.contains(OnboardingScreen.ACCESSIBILITY))
        assertTrue(screens.contains(OnboardingScreen.ANALYTICS))
    }

    @Test
    fun `should omit ACCESSIBILITY screen on API 27`() {
        every { appConfiguration.sdkInt } returns 27
        useCase = GetOnboardingScreenUseCase(appConfiguration)
        val screens = useCase()

        assertFalse(screens.contains(OnboardingScreen.ACCESSIBILITY))
    }

    @Test
    fun `should omit ANALYTICS, LOCATION, NOTIFICATIONS and ACCESSIBILITY when FOSS and SDK is lower than P`() {
        every { appConfiguration.isFoss } returns true
        every { appConfiguration.sdkInt } returns 26
        useCase = GetOnboardingScreenUseCase(appConfiguration)
        val screens = useCase()

        assertFalse(screens.contains(OnboardingScreen.ANALYTICS))
        assertFalse(screens.contains(OnboardingScreen.LOCATION))
        assertFalse(screens.contains(OnboardingScreen.NOTIFICATIONS))
        assertFalse(screens.contains(OnboardingScreen.ACCESSIBILITY))
        
        // Verify mandatory screens still present
        assertTrue(screens.contains(OnboardingScreen.WELCOME))
        assertTrue(screens.contains(OnboardingScreen.FINISHED))
    }

    @Test
    fun `should always contain mandatory screens`() {
        useCase = GetOnboardingScreenUseCase(appConfiguration)
        val screens = useCase()

        val mandatoryScreens = listOf(
            OnboardingScreen.WELCOME,
            OnboardingScreen.STATISTICS,
            OnboardingScreen.FAVORITES,
            OnboardingScreen.DEFAULT_LAUNCHER,
            OnboardingScreen.FINISHED,
        )

        assertTrue(screens.containsAll(mandatoryScreens))
    }
}
