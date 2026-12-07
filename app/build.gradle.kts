plugins {
    id("com.android.application")
}

android {
    namespace = "com.jerboahq.okclaude"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.jerboahq.okclaude"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    androidResources {
        // The Vosk model is unpacked from assets at first run; keep it uncompressed-friendly.
        noCompress += listOf("mdl", "fst", "int", "mat", "stats", "conf", "ie", "dubm")
    }
}

dependencies {
    implementation("com.alphacephei:vosk-android:0.3.47@aar")
    implementation("net.java.dev.jna:jna:5.13.0@aar")
    testImplementation("junit:junit:4.13.2")
}
