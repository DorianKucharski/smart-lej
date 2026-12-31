package app.smartlej.timer.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.smartlej.timer.SmartLejApp
import app.smartlej.timer.data.Player
import app.smartlej.timer.data.Run
import app.smartlej.timer.domain.RankedRun
import app.smartlej.timer.domain.RankingRow
import app.smartlej.timer.domain.cleanedPlayerName
import app.smartlej.timer.domain.payloadNameOf
import app.smartlej.timer.domain.rankingOf
import app.smartlej.timer.health.HealthConnect
import app.smartlej.timer.health.healthKeyOf
import app.smartlej.timer.link.LinkState
import app.smartlej.timer.link.ReceivedReading
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShownRun(val run: Run, val playerName: String?)

private const val KEEP_FLOWS_AFTER_LAST_SCREEN_MS = 5000L

class SmartLejViewModel(application: Application) : AndroidViewModel(application) {

    private val smartLejApp = application as SmartLejApp
    private val smartLejDao = smartLejApp.smartLejDao
    private val whileScreenIsShown = SharingStarted.WhileSubscribed(KEEP_FLOWS_AFTER_LAST_SCREEN_MS)

    val linkState: StateFlow<LinkState> = smartLejApp.link.state
    val live: StateFlow<ReceivedReading?> = smartLejApp.link.live
    val choiceHasReachedDevice: StateFlow<Boolean> = smartLejApp.link.deviceHasWantedPlayer
    val selectedPlayerId: StateFlow<Long?> = smartLejApp.selectedPlayerId.asStateFlow()
    val healthConnect: HealthConnect = smartLejApp.healthConnect
    val sharedPlayerId: StateFlow<Long?> = smartLejApp.healthSharing.sharedPlayerId

    val players: StateFlow<List<Player>> =
        smartLejDao.players().stateIn(viewModelScope, whileScreenIsShown, emptyList())

    val runs: StateFlow<List<ShownRun>> =
        combine(smartLejDao.players(), smartLejDao.runsNewestFirst(), ::shownRunsOf)
            .stateIn(viewModelScope, whileScreenIsShown, emptyList())

    val ranking: StateFlow<List<RankingRow>> =
        runs.map { rankingOf(rankedRunsOf(it)) }.stateIn(viewModelScope, whileScreenIsShown, emptyList())

    fun selectPlayer(player: Player?) {
        smartLejApp.selectedPlayerId.value = player?.id
        val payloadName = player?.name?.let(::payloadNameOf).orEmpty()
        smartLejApp.link.showPlayerOnDevice(payloadName)
    }

    fun sharePlayerWithHealth(player: Player?) = smartLejApp.healthSharing.sharePlayer(player?.id)

    fun addPlayer(typedName: String) {
        viewModelScope.launch { smartLejDao.addPlayer(Player(name = cleanedPlayerName(typedName))) }
    }

    fun deletePlayer(player: Player) {
        val playerIsSelected = selectedPlayerId.value == player.id
        if (playerIsSelected) {
            selectPlayer(null)
        }
        val playerIsShared = sharedPlayerId.value == player.id
        if (playerIsShared) {
            sharePlayerWithHealth(null)
        }
        viewModelScope.launch {
            val deletedRuns = smartLejDao.runsOfPlayerNow(player.id)
            smartLejDao.deletePlayerWithRuns(player.id)
            healthConnect.remove(deletedRuns.map(::healthKeyOf))
        }
    }

    fun deleteRun(run: Run) {
        viewModelScope.launch {
            smartLejDao.deleteRun(run.id)
            healthConnect.remove(listOf(healthKeyOf(run)))
        }
    }
}

private fun shownRunsOf(players: List<Player>, runs: List<Run>): List<ShownRun> {
    val namesByPlayerId = players.associate { it.id to it.name }
    return runs.map { ShownRun(it, it.playerId?.let(namesByPlayerId::get)) }
}

private fun rankedRunsOf(shownRuns: List<ShownRun>): List<RankedRun> =
    shownRuns.mapNotNull { shown -> shown.playerName?.let { RankedRun(it, shown.run.durationMs, shown.run.volumeMl) } }
