package app.smartlej.timer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.smartlej.timer.R
import app.smartlej.timer.data.Player
import app.smartlej.timer.domain.NameProblem
import app.smartlej.timer.domain.problemOfNewPlayerName

@Composable
fun PlayersScreen(
    players: List<Player>,
    onAddPlayer: (String) -> Unit,
    onDeletePlayer: (Player) -> Unit,
    sectionBelowPlayers: @Composable () -> Unit,
) {
    var playerToDelete by remember { mutableStateOf<Player?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { NewPlayerForm(existingNames = players.map { it.name }, onAddPlayer = onAddPlayer) }
        items(players, key = { it.id }) { player ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(player.name, style = MaterialTheme.typography.bodyLarge)
                TextButton(onClick = { playerToDelete = player }) { Text(stringResource(R.string.delete)) }
            }
        }
        item { sectionBelowPlayers() }
    }

    playerToDelete?.let { player ->
        DeletePlayerDialog(
            player = player,
            onConfirm = {
                onDeletePlayer(player)
                playerToDelete = null
            },
            onDismiss = { playerToDelete = null },
        )
    }
}

@Composable
private fun NewPlayerForm(existingNames: List<String>, onAddPlayer: (String) -> Unit) {
    var typedName by rememberSaveable { mutableStateOf("") }
    val nameProblem = problemOfNewPlayerName(typedName, existingNames)
    val nameIsTaken = nameProblem == NameProblem.TAKEN_AFTER_SHORTENING

    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        OutlinedTextField(
            value = typedName,
            onValueChange = { typedName = it },
            modifier = Modifier.weight(1f),
            singleLine = true,
            label = { Text(stringResource(R.string.new_player_name)) },
            isError = nameIsTaken,
            supportingText = {
                if (nameIsTaken) {
                    Text(stringResource(R.string.name_is_taken))
                }
            },
        )
        Button(
            onClick = {
                onAddPlayer(typedName)
                typedName = ""
            },
            enabled = nameProblem == null,
            modifier = Modifier.padding(top = 8.dp),
        ) {
            Text(stringResource(R.string.add_player))
        }
    }
}

@Composable
private fun DeletePlayerDialog(player: Player, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_player_title, player.name)) },
        text = { Text(stringResource(R.string.delete_player_text)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.delete)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
