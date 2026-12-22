package app.beerbong.timer

import android.app.Application
import androidx.room.Room
import app.beerbong.timer.data.BongDao
import app.beerbong.timer.data.BongDatabase
import app.beerbong.timer.data.Player
import app.beerbong.timer.data.Run
import app.beerbong.timer.domain.TimerResult
import app.beerbong.timer.domain.payloadNameOf
import app.beerbong.timer.link.BongLink
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class BongApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val bongDao: BongDao by lazy {
        Room.databaseBuilder(this, BongDatabase::class.java, "beer-bong.db").build().bongDao()
    }
    val link: BongLink by lazy { BongLink(this) }
    val selectedPlayerId = MutableStateFlow<Long?>(null)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            link.results.collect { result -> bongDao.addRun(runOf(result, bongDao.playersNow(), System.currentTimeMillis())) }
        }
    }
}

fun runOf(result: TimerResult, players: List<Player>, receivedAtEpochMs: Long): Run {
    val playerOfRun = players.firstOrNull { payloadNameOf(it.name) == result.playerName }
    return Run(
        playerId = playerOfRun?.id,
        durationMs = result.durationMs,
        volumeMl = result.volumeMl,
        receivedAtEpochMs = receivedAtEpochMs,
    )
}
