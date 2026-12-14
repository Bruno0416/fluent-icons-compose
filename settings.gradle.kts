// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "fluent-icons-compose"

// Gradle path `:fluent-icons` + group `io.github.bruno0416` (library/build.gradle.kts) make a
// consumer's `includeBuild(...)` substitute `io.github.bruno0416:fluent-icons` automatically.
include(":fluent-icons")
project(":fluent-icons").projectDir = file("library")

include(":sample")
