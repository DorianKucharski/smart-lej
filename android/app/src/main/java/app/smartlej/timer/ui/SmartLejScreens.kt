package app.smartlej.timer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.smartlej.timer.R

private val TAB_TITLES = listOf(R.string.tab_drink, R.string.tab_players, R.string.tab_ranking, R.string.tab_about)
private const val DRINK_TAB = 0
private const val PLAYERS_TAB = 1
private const val RANKING_TAB = 2

@Composable
fun SmartLejScreens(onTurnBluetoothOn: () -> Unit, viewModel: SmartLejViewModel = viewModel()) {
    var shownTab by rememberSaveable { mutableIntStateOf(DRINK_TAB) }
    val linkState by viewModel.linkState.collectAsStateWithLifecycle()
    val live by viewModel.live.collectAsStateWithLifecycle()
    val players by viewModel.players.collectAsStateWithLifecycle()
    val choiceHasReachedDevice by viewModel.choiceHasReachedDevice.collectAsStateWithLifecycle()
    val runs by viewModel.runs.collectAsStateWithLifecycle()
    val ranking by viewModel.ranking.collectAsStateWithLifecycle()
    val sharedPlayerId by viewModel.sharedPlayerId.collectAsStateWithLifecycle()
    val selectedPlayerId by viewModel.selectedPlayerId.collectAsStateWithLifecycle()

    Scaffold { insets ->
        Column(Modifier.fillMaxSize().padding(insets)) {
            PrimaryTabRow(selectedTabIndex = shownTab) {
                TAB_TITLES.forEachIndexed { tab, title ->
                    Tab(selected = shownTab == tab, onClick = { shownTab = tab }, text = { Text(stringResource(title)) })
                }
            }
            when (shownTab) {
                DRINK_TAB -> DrinkScreen(
                    linkState = linkState,
                    live = live,
                    players = players,
                    selectedPlayerId = selectedPlayerId,
                    choiceHasReachedDevice = choiceHasReachedDevice,
                    runs = runs,
                    onTurnBluetoothOn = onTurnBluetoothOn,
                    onSelectPlayer = viewModel::selectPlayer,
                    onDeleteRun = viewModel::deleteRun,
                )
                PLAYERS_TAB -> PlayersScreen(
                    players = players,
                    onAddPlayer = viewModel::addPlayer,
                    onDeletePlayer = viewModel::deletePlayer,
                ) {
                    if (viewModel.healthConnect.storesBeers) {
                        HealthSection(viewModel.healthConnect, players, sharedPlayerId, viewModel::sharePlayerWithHealth)
                    }
                }
                RANKING_TAB -> RankingScreen(ranking)
                else -> AboutScreen()
            }
        }
    }
}

@Composable
fun BluetoothPermissionScreen(onAllow: () -> Unit) {
    Scaffold { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.permission_explanation), textAlign = TextAlign.Center)
            Button(onClick = onAllow) { Text(stringResource(R.string.allow_bluetooth)) }
        }
    }
}
