plugins {
    id("movauncher.android.library")
}

android {
    namespace = "org.w0rd3r.movauncher.model"
}

dependencies {
    // Plain JVM tests of the model's pure functions (DrawerSurface).
    testImplementation(libs.junit)
    testImplementation(libs.google.truth)
    // The icon shapes' outlines are android.graphics paths: drawn and read back under Robolectric.
    testImplementation(libs.robolectric)
}
