plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.nexus.mobile"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.nexus.mobile"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
dependencies {
    implementation(libs.androidx.core.ktx)
}
