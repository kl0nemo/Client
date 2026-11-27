plugins {
    id("com.android.application")
}

android {
    namespace = "com.pommemc.client"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pommemc.client"
        // Android 10, the first with a Vulkan 1.1 loader everywhere.
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "0.1"
        ndk {
            abiFilters += "arm64-v8a"
        }
    }
    // Pomme patch: one fixed debug key, so updates install over each other.
    System.getenv("POMME_KEYSTORE")?.let { ks ->
        signingConfigs {
            getByName("debug") {
                storeFile = file(ks)
                storeType = "pkcs12"
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }
    // Pomme patch: extract libpumpkin.so so it can be executed.
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}
