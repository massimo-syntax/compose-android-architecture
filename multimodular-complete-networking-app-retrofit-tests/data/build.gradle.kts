plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.hilt.android)
    // junit 5
    alias(libs.plugins.android.junit5)
}

android {
    namespace = "com.example.data"
    compileSdk {
        version = release(libs.versions.compileSkd.get().toInt()) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // kotest:
    // class EmailRepositoryImplTest : -FunSpec()- {
    // -test-("getEmailDetails should return mapped data on success") {
    // result -shouldBe- NetworkResult.Success(emptyList())
    testOptions {
        unitTests.all {
            it.useJUnitPlatform()
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit)
//    testImplementation(libs.mockk)
//    testImplementation(libs.mockwebserver)
//    testImplementation(libs.kotlinx.coroutines.test)
//    androidTestImplementation(libs.androidx.espresso.core)
//    androidTestImplementation(libs.androidx.junit)

    // retrofit 3
    implementation(libs.retrofit)
    implementation(libs.retrofit2.kotlinx.serialization.converter)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.logging.interceptor)
    // hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    // modules
    implementation(project(":core"))
    implementation(project(":domain"))

    // test bundle
    testImplementation(libs.bundles.unittest)
}


