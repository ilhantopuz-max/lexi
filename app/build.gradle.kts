plugins {
    id("com.android.application")
}

val configuredBaseUrl = (project.findProperty("baseUrl") as String?)
    ?.trim()
    ?.ifBlank { null }
    ?: "https://YOUR-DOMAIN.example/isn-lexi/"

android {
    namespace = "com.isnbildungsakademie.isnlexi"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.isnbildungsakademie.isnlexi"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0-debug"

        buildConfigField("String", "BASE_URL", "\"${configuredBaseUrl.replace("\\", "\\\\").replace("\"", "\\\"")}\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
        }
    }
}
