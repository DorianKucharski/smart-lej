package app.smartlej.timer

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import app.smartlej.timer.ui.BluetoothPermissionScreen
import app.smartlej.timer.ui.SmartLejScreens

private val BLUETOOTH_PERMISSIONS = arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SmartLejTheme { SmartLejRoot(bluetoothIsAllowedNow = ::bluetoothIsAllowed) } }
    }

    private fun bluetoothIsAllowed(): Boolean =
        BLUETOOTH_PERMISSIONS.all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
}

@Composable
private fun SmartLejTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colorScheme = if (isSystemInDarkTheme()) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@Composable
private fun SmartLejRoot(bluetoothIsAllowedNow: () -> Boolean) {
    var bluetoothIsAllowed by remember { mutableStateOf(bluetoothIsAllowedNow()) }
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        bluetoothIsAllowed = bluetoothIsAllowedNow()
    }
    if (!bluetoothIsAllowed) {
        BluetoothPermissionScreen(onAllow = { permissionRequest.launch(BLUETOOTH_PERMISSIONS) })
        return
    }
    val link = (LocalContext.current.applicationContext as SmartLejApp).link
    val turnOnRequest = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        link.start()
    }
    LifecycleStartEffect(link) {
        link.start()
        onStopOrDispose { link.stop() }
    }
    SmartLejScreens(onTurnBluetoothOn = { turnOnRequest.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) })
}
