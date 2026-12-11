plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.armyreadygo.wear"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.armyreadygo"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0-MVP"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":gps-api"))
    implementation(project(":hr-api"))
    implementation(project(":coach-audio"))

    implementation(libs.health.services.client)
    implementation(libs.play.services.wearable)

    testImplementation(libs.junit)
}
