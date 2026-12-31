package app.smartlej.timer.ui

import android.os.SystemClock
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.smartlej.timer.R
import app.smartlej.timer.data.Player
import app.smartlej.timer.data.Run
import app.smartlej.timer.link.LinkState
import app.smartlej.timer.link.ReceivedReading
import app.smartlej.timer.link.RunPhase
import app.smartlej.timer.link.secondsTextOf

private const val MOST_RECENT_RUNS_SHOWN = 20
private const val DIGITS_OF_EQUAL_WIDTH = "tnum"

@Composable
fun DrinkScreen(
    linkState: LinkState,
    live: ReceivedReading?,
    players: List<Player>,
    selectedPlayerId: Long?,
    choiceHasReachedDevice: Boolean,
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
        item { PlayerChoice(players, selectedPlayerId, choiceHasReachedDevice, onSelectPlayer) }
        item {
            val runIsOpen = live != null && live.reading.runIsOpen
            if (runIsOpen) {
                CurrentRun(live, playerName = players.firstOrNull { it.id == selectedPlayerId }?.name)
            } else {
                LastRun(runs.firstOrNull())
            }
        }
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
private fun PlayerChoice(
    players: List<Player>,
    selectedPlayerId: Long?,
    choiceHasReachedDevice: Boolean,
    onSelectPlayer: (Player?) -> Unit,
) {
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
        val deliveryText = if (choiceHasReachedDevice) R.string.choice_is_on_device else R.string.choice_is_not_on_device
        Text(stringResource(deliveryText), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CurrentRun(live: ReceivedReading, playerName: String?) {
    RunCard(stringResource(R.string.current_run)) {
        RunNumbers(runningTimeMsOf(live), live.reading.volumeMl, playerName)
    }
}

@Composable
private fun LastRun(lastRun: ShownRun?) {
    RunCard(stringResource(R.string.last_run)) {
        if (lastRun == null) {
            Text(stringResource(R.string.no_runs_yet))
        } else {
            RunNumbers(lastRun.run.durationMs, lastRun.run.volumeMl, lastRun.playerName)
        }
    }
}

@Composable
private fun RunCard(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun RunNumbers(durationMs: Long, volumeMl: Int, playerName: String?) {
    Text(
        stringResource(R.string.seconds, secondsTextOf(durationMs)),
        style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = DIGITS_OF_EQUAL_WIDTH),
    )
    Text(stringResource(R.string.millilitres, volumeMl), style = MaterialTheme.typography.titleLarge)
    Text(playerName ?: stringResource(R.string.run_without_player))
}

@Composable
private fun runningTimeMsOf(live: ReceivedReading): Long {
    val runningTimeMs by produceState(live.reading.timeMs, live) {
        value = live.shownTimeMsAt(SystemClock.elapsedRealtime())
        while (live.reading.phase == RunPhase.FLOWING) {
            withFrameMillis { value = live.shownTimeMsAt(SystemClock.elapsedRealtime()) }
        }
    }
    return runningTimeMs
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
