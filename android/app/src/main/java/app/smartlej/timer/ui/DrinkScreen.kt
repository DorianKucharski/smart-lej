package app.smartlej.timer.ui

import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.smartlej.timer.R
import app.smartlej.timer.data.Player
import app.smartlej.timer.data.Run
import app.smartlej.timer.domain.secondsTextOf
import app.smartlej.timer.link.LinkState

private const val MOST_RECENT_RUNS_SHOWN = 20

@Composable
fun DrinkScreen(
    linkState: LinkState,
    players: List<Player>,
    selectedPlayerId: Long?,
    runs: List<ShownRun>,
    onTurnBluetoothOn: () -> Unit,
    onSelectPlayer: (Player?) -> Unit,
    onDeleteRun: (Run) -> Unit,
) {
    KeepScreenOn()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { LinkStatus(linkState, onTurnBluetoothOn) }
        item { PlayerChoice(players, selectedPlayerId, onSelectPlayer) }
        item { LastRun(runs.firstOrNull()) }
        item { Text(stringResource(R.string.recent_runs), style = MaterialTheme.typography.titleMedium) }
        items(runs.take(MOST_RECENT_RUNS_SHOWN), key = { it.run.id }) { shownRun ->
            RecentRunRow(shownRun, onDelete = { onDeleteRun(shownRun.run) })
        }
    }
}

@Composable
private fun KeepScreenOn() {
    val window = LocalActivity.current?.window
    DisposableEffect(window) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

@Composable
private fun LinkStatus(linkState: LinkState, onTurnBluetoothOn: () -> Unit) {
    val statusText = when (linkState) {
        LinkState.BLUETOOTH_OFF -> R.string.link_bluetooth_off
        LinkState.SEARCHING -> R.string.link_searching
        LinkState.CONNECTED -> R.string.link_connected
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(statusText), style = MaterialTheme.typography.bodyLarge)
        if (linkState == LinkState.BLUETOOTH_OFF) {
            Button(onClick = onTurnBluetoothOn) { Text(stringResource(R.string.turn_bluetooth_on)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerChoice(players: List<Player>, selectedPlayerId: Long?, onSelectPlayer: (Player?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.who_drinks_now), style = MaterialTheme.typography.titleMedium)
        if (players.isEmpty()) {
            Text(stringResource(R.string.no_players_yet))
            return
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedPlayerId == null,
                onClick = { onSelectPlayer(null) },
                label = { Text(stringResource(R.string.nobody)) },
            )
            players.forEach { player ->
                FilterChip(
                    selected = selectedPlayerId == player.id,
                    onClick = { onSelectPlayer(player) },
                    label = { Text(player.name) },
                )
            }
        }
    }
}

@Composable
private fun LastRun(lastRun: ShownRun?) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.last_run), style = MaterialTheme.typography.titleMedium)
            if (lastRun == null) {
                Text(stringResource(R.string.no_runs_yet))
                return@Column
            }
            Text(
                stringResource(R.string.seconds, secondsTextOf(lastRun.run.durationMs)),
                style = MaterialTheme.typography.displayLarge,
            )
            Text(stringResource(R.string.millilitres, lastRun.run.volumeMl), style = MaterialTheme.typography.titleLarge)
            Text(lastRun.playerName ?: stringResource(R.string.run_without_player))
        }
    }
}

@Composable
private fun RecentRunRow(shownRun: ShownRun, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(shownRun.playerName ?: stringResource(R.string.run_without_player), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.seconds, secondsTextOf(shownRun.run.durationMs)) + "  " +
                    stringResource(R.string.millilitres, shownRun.run.volumeMl),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        TextButton(onClick = onDelete) { Text(stringResource(R.string.delete)) }
    }
}
