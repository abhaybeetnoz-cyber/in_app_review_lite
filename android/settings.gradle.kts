// Only used when this android/ folder is opened on its own (e.g. in Android Studio).
// When the plugin is used inside an app, the app's settings.gradle.kts is used instead.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

plugins {
    id("com.android.library") version "9.5.3" apply false
}

rootProject.name = "in_app_review_lite"
