// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
}

// Maven-style coordinates `io.github.bruno0416:fluent-icons`: an `includeBuild` consumer gets this
// project substituted automatically. No publication is configured yet (docs/release.md).
group = "io.github.bruno0416"
version = providers.gradleProperty("VERSION_NAME").get()

android {
    namespace = "io.github.bruno0416.fluent.icons"
    compileSdk = 37
    defaultConfig {
        minSdk = 23
        consumerProguardFiles("consumer-rules.pro")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    testOptions { unitTests.isReturnDefaultValues = true }
    lint {
        abortOnError = true
        checkDependencies = false
    }
}

kotlin {
    explicitApi()
}

// API compatibility gate. Under AGP 9 built-in Kotlin, binary-compatibility-validator 0.18.1
// registers no tasks and Kotlin's built-in abiValidation wires no Android compilation (empty
// dump), so the release AAR is checked with `javap -public` instead
// (scripts/api_dump.py, docs/testing.md#api-compatibility).
val apiDumpFile = layout.projectDirectory.file("api/fluent-icons.api")
val releaseAar = layout.buildDirectory.file("outputs/aar/fluent-icons-release.aar")
val javap = File(System.getProperty("java.home"), "bin/javap").path
val apiScript = rootProject.layout.projectDirectory.file("scripts/api_dump.py").asFile.path

fun Exec.apiDumpCommand(vararg extra: String) {
    group = "verification"
    dependsOn("bundleReleaseAar")
    inputs.file(releaseAar)
    doFirst {
        commandLine(
            listOf("python3", "-I", apiScript, "--aar", releaseAar.get().asFile.path, "--javap", javap,
                "--dump", apiDumpFile.asFile.path) + extra,
        )
    }
}

tasks.register<Exec>("apiDump") {
    description = "Writes the JVM-visible API of the release AAR to api/fluent-icons.api."
    apiDumpCommand()
}

val apiCheck = tasks.register<Exec>("apiCheck") {
    description = "Fails when the release AAR API differs from api/fluent-icons.api."
    inputs.file(apiDumpFile)
    outputs.upToDateWhen { false }
    apiDumpCommand("--check")
}

tasks.named("check") { dependsOn(apiCheck) }

dependencies {
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
