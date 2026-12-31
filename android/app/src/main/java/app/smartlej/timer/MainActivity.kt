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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import app.smartlej.timer.ui.BluetoothPermissionScreen
import app.smartlej.timer.ui.SmartLejScreens
import app.smartlej.timer.ui.SmartLejTheme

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
