plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.armyreadygo"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.armyreadygo"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0-MVP"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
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

    implementation(libs.appcompat)
    implementation(libs.play.services.wearable)
    implementation(libs.play.services.maps)

    testImplementation(libs.junit)
}
