plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.iabusarhdroid.launcher"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.iabusarhdroid.launcher"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    // Keep Java bytecode compatible with Kotlin (JVM 17).
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Match the Kotlin compiler target to Java 17.
    kotlinOptions {
        jvmTarget = "17"
    }
}
