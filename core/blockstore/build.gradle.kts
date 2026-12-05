import com.android.build.api.dsl.LibraryExtension

plugins {
    alias(libs.plugins.kastik.library)
    alias(libs.plugins.kastik.hilt)
}

configure<LibraryExtension> {
    namespace = "com.kastik.apps.core.blockstore"

    testFixtures {
        enable = true
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:crashlytics"))
    implementation(libs.play.services.auth.blockstore)
    implementation(libs.kotlinx.coroutines.play.services)

    testFixturesImplementation(project(":core:domain"))
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project(":core:crashlytics")))
    testImplementation(libs.androidx.test.core.ktx)
    testImplementation(libs.io.mockk)
    testImplementation(libs.robolectric)
}
