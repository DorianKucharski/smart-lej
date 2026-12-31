import com.android.build.api.dsl.ApplicationExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}

val releaseKeystoreFile = providers.environmentVariable("SMART_LEJ_KEYSTORE_FILE")
val releaseKeystorePassword = providers.environmentVariable("SMART_LEJ_KEYSTORE_PASSWORD")
val releaseCanBeSigned = releaseKeystoreFile.isPresent && releaseKeystorePassword.isPresent

subprojects {
    plugins.withId("com.android.application") {
        extensions.configure<ApplicationExtension> {
            compileSdk {
                version = release(37) {
                    minorApiLevel = 2
                }
            }

            defaultConfig {
                applicationId = "app.smartlej.timer"
                minSdk = 33
                targetSdk = 37
                versionCode = 6
                versionName = "1.4.1"
            }

            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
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
        }
    }
}
