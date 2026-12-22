package app.beerbong.timer.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.beerbong.timer.BongApp
import app.beerbong.timer.data.Player
import app.beerbong.timer.data.Run
import app.beerbong.timer.domain.RankedRun
import app.beerbong.timer.domain.RankingRow
import app.beerbong.timer.domain.cleanedPlayerName
import app.beerbong.timer.domain.payloadNameOf
import app.beerbong.timer.domain.rankingOf
import app.beerbong.timer.link.LinkState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShownRun(val run: Run, val playerName: String?)

private const val KEEP_FLOWS_AFTER_LAST_SCREEN_MS = 5000L

class BongViewModel(application: Application) : AndroidViewModel(application) {

    private val bongApp = application as BongApp
    private val bongDao = bongApp.bongDao
    private val whileScreenIsShown = SharingStarted.WhileSubscribed(KEEP_FLOWS_AFTER_LAST_SCREEN_MS)

    val linkState: StateFlow<LinkState> = bongApp.link.state
    val selectedPlayerId: StateFlow<Long?> = bongApp.selectedPlayerId.asStateFlow()

    val players: StateFlow<List<Player>> =
        bongDao.players().stateIn(viewModelScope, whileScreenIsShown, emptyList())

    val runs: StateFlow<List<ShownRun>> =
        combine(bongDao.players(), bongDao.runsNewestFirst(), ::shownRunsOf)
            .stateIn(viewModelScope, whileScreenIsShown, emptyList())

    val ranking: StateFlow<List<RankingRow>> =
        runs.map { rankingOf(rankedRunsOf(it)) }.stateIn(viewModelScope, whileScreenIsShown, emptyList())

    fun selectPlayer(player: Player?) {
        bongApp.selectedPlayerId.value = player?.id
        val payloadName = player?.name?.let(::payloadNameOf).orEmpty()
        bongApp.link.showPlayerOnDevice(payloadName)
    }

    fun addPlayer(typedName: String) {
        viewModelScope.launch { bongDao.addPlayer(Player(name = cleanedPlayerName(typedName))) }
    }

    fun deletePlayer(player: Player) {
        val playerIsSelected = selectedPlayerId.value == player.id
        if (playerIsSelected) {
            selectPlayer(null)
        }
        viewModelScope.launch { bongDao.deletePlayerWithRuns(player.id) }
    }

    fun deleteRun(run: Run) {
        viewModelScope.launch { bongDao.deleteRun(run.id) }
    }
}

private fun shownRunsOf(players: List<Player>, runs: List<Run>): List<ShownRun> {
    val namesByPlayerId = players.associate { it.id to it.name }
    return runs.map { ShownRun(it, it.playerId?.let(namesByPlayerId::get)) }
}

private fun rankedRunsOf(shownRuns: List<ShownRun>): List<RankedRun> =
    shownRuns.mapNotNull { shown -> shown.playerName?.let { RankedRun(it, shown.run.durationMs, shown.run.volumeMl) } }
