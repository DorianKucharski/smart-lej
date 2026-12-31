package app.smartlej.timer.watch

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.MaterialTheme

private val BLUETOOTH_PERMISSIONS = arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { WatchRoot(bluetoothIsAllowedNow = ::bluetoothIsAllowed) } }
    }

    private fun bluetoothIsAllowed(): Boolean =
        BLUETOOTH_PERMISSIONS.all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
}

@Composable
private fun WatchRoot(bluetoothIsAllowedNow: () -> Boolean) {
    var bluetoothIsAllowed by remember { mutableStateOf(bluetoothIsAllowedNow()) }
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        bluetoothIsAllowed = bluetoothIsAllowedNow()
    }
    if (!bluetoothIsAllowed) {
        PermissionScreen(onAllow = { permissionRequest.launch(BLUETOOTH_PERMISSIONS) })
        return
    }
    val link = (LocalContext.current.applicationContext as WatchApp).link
    LifecycleStartEffect(link) {
        link.start()
        onStopOrDispose { link.stop() }
    }
    val linkState by link.state.collectAsStateWithLifecycle()
    val live by link.live.collectAsStateWithLifecycle()
    VibrateOnRunChanges(link.live)
    KeepScreenOnAfterRunChange(live?.reading)
    LiveScreen(linkState, live)
}
