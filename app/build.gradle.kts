plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.alexandrokiriatos.donluiskeyboard"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.alexandrokiriatos.donluiskeyboard"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "1.0.1"
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
    }
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("DONLUIS_KEYSTORE_PATH") ?: "donluis-release.jks")
            storePassword = System.getenv("DONLUIS_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("DONLUIS_KEY_ALIAS")
            keyPassword = System.getenv("DONLUIS_KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("com.google.mlkit:translate:17.0.3")
    implementation("com.google.mlkit:language-id:17.0.6")
}
