import com.android.build.api.dsl.LibraryExtension

plugins {
    alias(libs.plugins.kastik.library)
    alias(libs.plugins.kastik.library.testing)
    alias(libs.plugins.kastik.hilt)
}

configure<LibraryExtension> {
    namespace = "com.kastik.apps.core.domain"

    testFixtures {
        enable = true
    }
}

dependencies {
    implementation(libs.paging.common)
    implementation(project(":core:model"))
    implementation(project(":core:common"))

    testFixturesImplementation(project(":core:model"))
    testFixturesImplementation(libs.kotlinx.coroutines.core)
}
