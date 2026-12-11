// Java only: this plugin intentionally does not apply the Kotlin Gradle Plugin (KGP).
// No AGP version here: the host app's settings.gradle.kts decides it
// (e.g. id("com.android.application") version "9.5.3" apply false).
plugins {
    id("com.android.library")
}

group = "com.inappreviewlite"
version = "1.0-SNAPSHOT"

android {
    namespace = "com.inappreviewlite"
    compileSdk = 36

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        minSdk = 21
    }
}

dependencies {
    // Release notes: https://developer.android.com/reference/com/google/android/play/core/release-notes-in_app_reviews
    implementation("com.google.android.play:review:2.0.2")
    implementation("androidx.annotation:annotation:1.9.1")
}
