plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.asap3210.autosms"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.asap3210.autosms"
        minSdk = 26
        targetSdk = 35
        // Cada compilación de GitHub sube el número de versión para poder actualizar encima.
        val build = System.getenv("VERSION_CODE")?.toIntOrNull() ?: 1
        versionCode = build
        versionName = "1.$build"
    }

    // Clave fija guardada en el repositorio: así cada APK que sale de GitHub lleva la misma firma
    // y una versión nueva se instala encima de la anterior sin tener que desinstalar.
    // Es una app de uso personal fuera de Play Store; no uses esta clave para nada más.
    signingConfigs {
        create("release") {
            storeFile = file("firma.keystore")
            storePassword = "respuestasms"
            keyAlias = "respuestasms"
            keyPassword = "respuestasms"
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.work:work-runtime-ktx:2.10.1")
}
