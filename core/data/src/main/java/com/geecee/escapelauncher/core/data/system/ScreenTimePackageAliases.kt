package com.geecee.escapelauncher.core.data.system

/**
 * Package-name exceptions for apps whose foreground events are reported under a different
 * package than the app the user actually opened.
 */
internal object ScreenTimePackageAliases {
    private const val GOOGLE_APP_PACKAGE = "com.google.android.googlequicksearchbox"
    private const val GEMINI_PACKAGE = "com.google.android.apps.bard"
    private const val GEMINI_ACTIVITY_MARKER =
        "com.google.android.apps.search.assistant.surfaces.voice.robin."

    /**
     * The standalone Gemini app is a shell that opens Gemini activities hosted by the Google app
     * package, so the activity class is needed to tell Gemini apart from the Google app itself.
     * Known issue: Opening Gemini and then switching directly to google app will keep tracking on Gemini
     */
    fun resolve(
        packageName: String,
        className: String?,
        isInstalled: (String) -> Boolean
    ): String {
        val isGeminiActivity = packageName == GOOGLE_APP_PACKAGE &&
            className?.contains(GEMINI_ACTIVITY_MARKER) == true

        return if (isGeminiActivity && isInstalled(GEMINI_PACKAGE)) {
            GEMINI_PACKAGE
        } else {
            packageName
        }
    }
}
