package com.geecee.escapelauncher.core.data.system

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenTimePackageAliasesTest {

    private val geminiInstalled = { pkg: String -> pkg == "com.google.android.apps.bard" }

    @Test
    fun `gemini activity in google app package resolves to gemini`() {
        val result = ScreenTimePackageAliases.resolve(
            packageName = "com.google.android.googlequicksearchbox",
            className = "com.google.android.apps.search.assistant.surfaces.voice.robin.main.MainActivity",
            isInstalled = geminiInstalled
        )

        assertEquals("com.google.android.apps.bard", result)
    }

    @Test
    fun `google app activity stays google app`() {
        val result = ScreenTimePackageAliases.resolve(
            packageName = "com.google.android.googlequicksearchbox",
            className = "com.google.android.googlequicksearchbox.SearchActivity",
            isInstalled = geminiInstalled
        )

        assertEquals("com.google.android.googlequicksearchbox", result)
    }

    @Test
    fun `google app event without class name stays google app`() {
        val result = ScreenTimePackageAliases.resolve(
            packageName = "com.google.android.googlequicksearchbox",
            className = null,
            isInstalled = geminiInstalled
        )

        assertEquals("com.google.android.googlequicksearchbox", result)
    }

    @Test
    fun `gemini activity stays google app when gemini is not installed`() {
        val result = ScreenTimePackageAliases.resolve(
            packageName = "com.google.android.googlequicksearchbox",
            className = "com.google.android.apps.search.assistant.surfaces.voice.robin.main.MainActivity",
            isInstalled = { false }
        )

        assertEquals("com.google.android.googlequicksearchbox", result)
    }

    @Test
    fun `unrelated package stays unchanged without checking installed apps`() {
        val result = ScreenTimePackageAliases.resolve(
            packageName = "com.example.app",
            className = "com.google.android.apps.search.assistant.surfaces.voice.robin.main.MainActivity",
            isInstalled = { error("Should not check installed apps for unrelated packages") }
        )

        assertEquals("com.example.app", result)
    }
}
