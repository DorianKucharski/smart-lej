package app.smartlej.timer.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.smartlej.timer.R
import app.smartlej.timer.data.Player
import app.smartlej.timer.health.ALCOHOL_PERCENT
import app.smartlej.timer.health.HealthConnect
import app.smartlej.timer.health.KCAL_PER_100_ML

@RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
@Composable
fun HealthSection(
    healthConnect: HealthConnect,
    players: List<Player>,
    sharedPlayerId: Long?,
    onSharePlayer: (Player?) -> Unit,
) {
    val context = LocalContext.current
    var writingIsAllowed by remember { mutableStateOf(healthConnect.writingIsAllowed()) }
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        writingIsAllowed = healthConnect.writingIsAllowed()
    }
    LifecycleResumeEffect(healthConnect) {
        writingIsAllowed = healthConnect.writingIsAllowed()
        onPauseOrDispose { }
    }

    Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.google_health), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.health_explanation, ALCOHOL_PERCENT, KCAL_PER_100_ML))
        SharedPlayerChoice(players, sharedPlayerId) { player ->
            onSharePlayer(player)
            val permissionIsMissing = player != null && !writingIsAllowed
            if (permissionIsMissing) {
                permissionRequest.launch(healthConnect.permissionsToWrite())
            }
        }
        val sharingIsBlocked = sharedPlayerId != null && !writingIsAllowed
        if (sharingIsBlocked) {
            Text(stringResource(R.string.health_is_not_allowed), color = MaterialTheme.colorScheme.error)
            Button(onClick = { context.startActivity(settingsOfApp(context.packageName)) }) {
                Text(stringResource(R.string.open_app_settings))
            }
        }
    }
}

@Composable
private fun SharedPlayerChoice(players: List<Player>, sharedPlayerId: Long?, onSharePlayer: (Player?) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = sharedPlayerId == null,
            onClick = { onSharePlayer(null) },
            label = { Text(stringResource(R.string.nobody)) },
        )
        players.forEach { player ->
            FilterChip(
                selected = sharedPlayerId == player.id,
                onClick = { onSharePlayer(player) },
                label = { Text(player.name) },
            )
        }
    }
}

@Composable
fun HealthPrivacyScreen() {
    Scaffold { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.health_privacy_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.health_privacy_text))
        }
    }
}

private fun settingsOfApp(packageName: String): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
