// Copyright 2026 Bruno0416
// SPDX-License-Identifier: Apache-2.0

buildscript {
    // Locks the plugin classpath (AGP, Kotlin) in buildscript-gradle.lockfile.
    configurations.classpath { resolutionStrategy.activateDependencyLocking() }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// Every resolvable configuration of every project is locked (gradle.lockfile per project).
// Refresh deliberately: ./gradlew resolveAndLockAll --write-locks (see docs/ci-cd.md).
// Verify (CI and preflight): ./gradlew resolveAndLockAll fails if a resolution leaves the lock.
allprojects {
    dependencyLocking { lockAllConfigurations() }

    tasks.register("resolveAndLockAll") {
        description = "Resolves every resolvable configuration against the lockfiles " +
            "(add --write-locks to refresh them)."
        notCompatibleWithConfigurationCache("Resolves configurations at execution time")
        val container = configurations
        // Graph resolution only (no artifact selection): that is what the lock state records.
        // Graph failures (including lock violations) do not throw, so they are collected here.
        doLast {
            val failures = container.filter { it.isCanBeResolved }.flatMap { cfg ->
                cfg.incoming.resolutionResult.allDependencies
                    .filterIsInstance<org.gradle.api.artifacts.result.UnresolvedDependencyResult>()
                    .map { "${cfg.name}: ${it.attempted.displayName}: ${it.failure.message}" }
            }
            if (failures.isNotEmpty()) {
                throw GradleException("Dependency resolution failed:\n" + failures.joinToString("\n"))
            }
        }
    }
}
