plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val buildNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1

android {
    namespace = "com.fytchx.ialauncher"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.fytchx.ialauncher"
        minSdk = 28
        targetSdk = 34
        versionCode = buildNumber
        versionName = "0.1.$buildNumber"
    }

    // Fixed personal signing key (kept in this private repo) so every new build
    // installs over the old one without wiping your logins.
    signingConfigs {
        create("personal") {
            storeFile = file("release.jks")
            storePassword = "idlearc-launcher"
            keyAlias = "ial"
            keyPassword = "idlearc-launcher"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("personal")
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

dependencies {
    implementation("androidx.webkit:webkit:1.11.0")
    implementation("androidx.core:core-ktx:1.13.1")
}
