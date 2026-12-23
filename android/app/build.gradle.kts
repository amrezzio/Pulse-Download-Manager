plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

fun versionCodeFromName(name: String): Int {
    val parts = name.split(".").mapNotNull { it.toIntOrNull() }
    if (parts.size != 3) return 1
    return parts[0] * 10000 + parts[1] * 100 + parts[2]
}

val appVersionName: String = (findProperty("appVersion") as String?) ?: "1.0.75"

android {
    namespace = "com.pulse.downloadmanager"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.pulse.downloadmanager"
        minSdk = 26
        targetSdk = 37
        versionCode = versionCodeFromName(appVersionName)
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        ndk {
            // The bundled FFmpeg/yt-dlp and libtorrent natives are large;
            // ship the two ABIs real devices and emulators actually use.
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    // Stable release signing: CI decodes the keystore from GitHub Secrets
    // (ANDROID_KEYSTORE_BASE64 + passwords) so every published APK shares
    // one signature and installs as an update over previous versions.
    val releaseKeystore = file("pulse-release.keystore")
    if (releaseKeystore.exists()) {
        signingConfigs {
            create("release") {
                storeFile = releaseKeystore
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            if (releaseKeystore.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        // yt-dlp's Python and FFmpeg run as executables from the native lib dir,
        // so the libraries must be extracted to disk instead of read from the APK.
        jniLibs {
            useLegacyPackaging = true
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(platform(libs.androidx.compose.bom))

    implementation(libs.bundles.compose)

    implementation(libs.bundles.navigation3)
    implementation(libs.bundles.lifecycle)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    implementation(libs.kotlinx.serialization.core)

    implementation(libs.bundles.media3)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.documentfile)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.okhttp)
    implementation(libs.commons.net)
    implementation(libs.coil.compose)

    implementation(libs.androidx.media)

    implementation(libs.youtubedl.android)
    implementation(libs.youtubedl.ffmpeg)

    implementation(libs.libtorrent4j.arm64)
    implementation(libs.libtorrent4j.x8664)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    ksp(libs.kotlin.metadata.jvm)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
