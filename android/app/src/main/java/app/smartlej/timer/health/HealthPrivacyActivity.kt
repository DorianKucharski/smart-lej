package app.smartlej.timer.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.smartlej.timer.ui.HealthPrivacyScreen
import app.smartlej.timer.ui.SmartLejTheme

class HealthPrivacyActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SmartLejTheme { HealthPrivacyScreen() } }
    }
}
