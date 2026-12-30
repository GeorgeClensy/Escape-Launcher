package com.geecee.escapelauncher.feature.settings.font

import android.content.Context
import com.geecee.escapelauncher.core.common.loadTextFromAssets

/**
 * Maps each font with a licence to its licence asset file
 */
val fontLicenceAssets: Map<String, String> = mapOf(
    "Jost" to "font_licences/Jost.txt",
    "IBM Plex Serif" to "font_licences/IBM Plex Serif.txt",
    "IBM Plex Sans" to "font_licences/IBM Plex Sans.txt",
    "Outfit" to "font_licences/Outfit.txt",
    "Lora" to "font_licences/Lora.txt",
    "Open Sans" to "font_licences/Open Sans.txt",
    "Roboto" to "font_licences/Roboto.txt",
    "Poppins" to "font_licences/Poppins.txt",
    "Work Sans" to "font_licences/Work Sans.txt",
    "Lexend" to "font_licences/Lexend.txt",
    "Inter" to "font_licences/Inter.txt",
    "Google Sans Flex" to "font_licences/Google Sans Flex.txt"
)

/**
 * Loads the licence text for a single font
 *
 * @param context Context
 * @param fontName Name of the font
 *
 * @return Returns the licence text, or null if the font has no licence
 */
fun loadFontLicence(context: Context, fontName: String): String? {
    val assetPath = fontLicenceAssets[fontName] ?: return null
    return loadTextFromAssets(context, assetPath)
}