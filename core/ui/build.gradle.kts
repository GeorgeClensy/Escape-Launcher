plugins {
    alias(libs.plugins.escapelauncher.android.library)
    alias(libs.plugins.escapelauncher.android.compose)
    alias(libs.plugins.escapelauncher.android.composeui)
    alias(libs.plugins.escapelauncher.android.testing)
    alias(libs.plugins.escapelauncher.android.hilt)
}

android {
    namespace = "com.geecee.escapelauncher.core.ui"
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(project(":core:theme"))
    implementation(project(":core:model"))
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(libs.reorderable)
}
