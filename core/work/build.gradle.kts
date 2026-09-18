@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import com.android.build.api.dsl.LibraryExtension
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    alias(libs.plugins.kastik.library)
    alias(libs.plugins.kastik.library.testing)
    alias(libs.plugins.kastik.hilt)
}

configure<LibraryExtension> {
    namespace = "com.kastik.apps.core.work"

    testFixtures {
        enable = true
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:model"))
    implementation(project(":core:crashlytics"))
    implementation(project(":core:notifications"))
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.work.runtime.ktx)

    testFixturesImplementation(project(":core:domain"))
    testFixturesImplementation(libs.hilt.android.testing)
    kspTestFixtures(libs.hilt.android.compiler)
}
