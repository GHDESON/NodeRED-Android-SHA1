plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "de.ghdeson.nodered"
    compileSdk = 35

    defaultConfig {
        applicationId = "de.ghdeson.nodered"
        minSdk = 23
        targetSdk = 35
        versionCode = 4
        versionName = "1.3"
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
                ?: error("ANDROID_KEYSTORE_PATH is not configured")
            val storePasswordValue = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                ?: error("ANDROID_KEYSTORE_PASSWORD is not configured")

            storeFile = file(keystorePath)
            storeType = "PKCS12"
            storePassword = storePasswordValue
            // PKCS12 keystores use the store password for the private key as well.
            keyPassword = storePasswordValue
            keyAlias = "nodered-release"
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
