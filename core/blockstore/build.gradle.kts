import com.android.build.api.dsl.LibraryExtension

plugins {
    alias(libs.plugins.kastik.library)
    alias(libs.plugins.kastik.library.testing)
    alias(libs.plugins.kastik.hilt)
}

configure<LibraryExtension> {
    namespace = "com.kastik.apps.core.blockstore"

    testFixtures {
        enable = true
    }
}

dependencies {
    implementation(project(":core:crashlytics"))
    implementation(libs.play.services.auth.blockstore)
    implementation(libs.kotlinx.coroutines.play.services)

    testImplementation(testFixtures(project(":core:crashlytics")))
}
