plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp") version "1.9.24-1.0.20"
}

// The built APK is named BaromPlus-debug.apk (instead of app-debug.apk)
base.archivesName.set("BaromPlus")

android {
    namespace = "com.example.baromplus"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.baromplus"
        minSdk = 24
        targetSdk = 34
        // Semantic Versioning: MAJOR.MINOR.PATCH
        //   MAJOR: changes that break compatibility (e.g. saved data can no longer be read)
        //   MINOR: new features that keep everything working as before
        //   PATCH: bug fixes only
        // versionCode must always go up; it is MAJOR*10000 + MINOR*100 + PATCH (1.3.0 -> 10300).
        versionCode = 11000
        versionName = "1.10.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.room:room-runtime:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
}
