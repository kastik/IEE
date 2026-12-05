import com.android.build.api.dsl.LibraryExtension

plugins {
    alias(libs.plugins.kastik.library)
    alias(libs.plugins.kastik.hilt)
}

configure<LibraryExtension> {
    namespace = "com.kastik.apps.core.domain"
}

dependencies {
    implementation(libs.paging.common)
    implementation(project(":core:model"))
    implementation(project(":core:common"))

    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.io.mockk)
    testImplementation(libs.androidx.test.core.ktx)
    testImplementation(libs.androidx.junit)
}
