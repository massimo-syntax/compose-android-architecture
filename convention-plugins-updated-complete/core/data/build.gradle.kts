plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.hilt)
    alias(libs.plugins.convention.room)
}

android {
    namespace = "com.example.data"
}

dependencies {
    implementation(projects.core.domain)
}
