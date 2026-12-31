plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "app.smartlej.timer.watch"

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":link"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.wear.compose.material3)
    testImplementation(libs.junit)
}
