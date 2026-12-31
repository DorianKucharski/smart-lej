package app.smartlej.timer

import android.app.Application
import androidx.room.Room
import app.smartlej.timer.data.Player
import app.smartlej.timer.data.Run
import app.smartlej.timer.data.SmartLejDao
import app.smartlej.timer.data.SmartLejDatabase
import app.smartlej.timer.domain.payloadNameOf
import app.smartlej.timer.link.LinkChannel
import app.smartlej.timer.link.SmartLejLink
import app.smartlej.timer.link.TimerResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private const val NAME_OF_NO_PLAYER = ""

class SmartLejApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val smartLejDao: SmartLejDao by lazy {
        Room.databaseBuilder(this, SmartLejDatabase::class.java, "smart-lej.db").build().smartLejDao()
    }
    val link: SmartLejLink by lazy {
        SmartLejLink(this, requiredChannel = LinkChannel.RESULTS, optionalChannel = LinkChannel.LIVE)
            .apply { showPlayerOnDevice(NAME_OF_NO_PLAYER) }
    }
    val selectedPlayerId = MutableStateFlow<Long?>(null)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            link.results.collect { result -> smartLejDao.addRun(runOf(result, smartLejDao.playersNow(), System.currentTimeMillis())) }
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
