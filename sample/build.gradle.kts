// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Demo app: usage examples and the developer catalogue. Never published.
android {
    namespace = "io.github.bruno0416.fluent.icons.sample"
    compileSdk = 37
    defaultConfig {
        applicationId = "io.github.bruno0416.fluent.icons.sample"
        // material3 1.5 requires 24; the library itself supports 23.
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = providers.gradleProperty("VERSION_NAME").get()
    }
    buildFeatures { compose = true }
}

dependencies {
    implementation(project(":fluent-icons"))
    implementation(libs.activity.compose)
    implementation(libs.material3)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
}
