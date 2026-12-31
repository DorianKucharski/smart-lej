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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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

    var choiceIsOpen by remember { mutableStateOf(false) }
    val sharedPlayer = players.firstOrNull { it.id == sharedPlayerId }

    Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.google_health), style = MaterialTheme.typography.titleMedium)
        Text(sharedPlayer?.let { stringResource(R.string.health_is_on, it.name) } ?: stringResource(R.string.health_is_off))
        OutlinedButton(onClick = { choiceIsOpen = true }) { Text(stringResource(R.string.set_up_health)) }
        val sharingIsBlocked = sharedPlayer != null && !writingIsAllowed
        if (sharingIsBlocked) {
            Text(stringResource(R.string.health_is_not_allowed), color = MaterialTheme.colorScheme.error)
            Button(onClick = { context.startActivity(settingsOfApp(context.packageName)) }) {
                Text(stringResource(R.string.open_app_settings))
            }
        }
    }
    if (choiceIsOpen) {
        SharedPlayerDialog(
            players = players,
            sharedPlayer = sharedPlayer,
            onSharePlayer = { player ->
                choiceIsOpen = false
                onSharePlayer(player)
                val permissionIsMissing = player != null && !writingIsAllowed
                if (permissionIsMissing) {
                    permissionRequest.launch(healthConnect.permissionsToWrite())
                }
            },
            onDismiss = { choiceIsOpen = false },
        )
    }
}

@Composable
private fun SharedPlayerDialog(
    players: List<Player>,
    sharedPlayer: Player?,
    onSharePlayer: (Player?) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.health_choice_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                Text(stringResource(R.string.health_explanation, ALCOHOL_PERCENT, KCAL_PER_100_ML))
                PlayerOption(stringResource(R.string.health_nobody), sharedPlayer == null) { onSharePlayer(null) }
                players.forEach { player ->
                    PlayerOption(player.name, sharedPlayer == player) { onSharePlayer(player) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun PlayerOption(name: String, isSelected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = isSelected, onClick = null)
        Text(name, style = MaterialTheme.typography.bodyLarge)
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
