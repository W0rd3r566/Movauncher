plugins {
    id("movauncher.android.library")
    id("movauncher.android.compose")
}

android {
    namespace = "org.w0rd3r.movauncher.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)

    testImplementation(libs.junit)
    testImplementation(libs.google.truth)
}
