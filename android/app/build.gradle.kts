plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val releaseKeystoreFile = providers.environmentVariable("SMART_LEJ_KEYSTORE_FILE")
val releaseKeystorePassword = providers.environmentVariable("SMART_LEJ_KEYSTORE_PASSWORD")
val releaseCanBeSigned = releaseKeystoreFile.isPresent && releaseKeystorePassword.isPresent

android {
    namespace = "app.smartlej.timer"

    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "app.smartlej.timer"
        minSdk = 33
        targetSdk = 37
        versionCode = 2
        versionName = "1.1"
    }

    if (releaseCanBeSigned) {
        val smartLejSigning = signingConfigs.create("release") {
            storeFile = file(releaseKeystoreFile.get())
            storePassword = releaseKeystorePassword.get()
            keyAlias = "smart-lej"
            keyPassword = releaseKeystorePassword.get()
        }
        buildTypes.getByName("release").signingConfig = smartLejSigning
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.kotlinx.coroutines.android)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
}
