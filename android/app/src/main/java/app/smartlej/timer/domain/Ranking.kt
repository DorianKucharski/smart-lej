package app.smartlej.timer.domain

const val SMALLEST_RANKED_VOLUME_ML = 400

data class RankedRun(val playerName: String, val durationMs: Long, val volumeMl: Int)

data class RankingRow(
    val playerName: String,
    val bestDurationMs: Long,
    val bestRunVolumeMl: Int,
    val rankedRunCount: Int,
)

fun rankingOf(runs: List<RankedRun>): List<RankingRow> =
    runs
        .filter { it.volumeMl >= SMALLEST_RANKED_VOLUME_ML }
        .groupBy { it.playerName }
        .map { (playerName, runsOfPlayer) ->
            val bestRun = runsOfPlayer.minBy { it.durationMs }
            RankingRow(playerName, bestRun.durationMs, bestRun.volumeMl, runsOfPlayer.size)
        }
        .sortedBy { it.bestDurationMs }

fun secondsTextOf(durationMs: Long): String {
    val wholeSeconds = durationMs / 1000
    val hundredths = durationMs % 1000 / 10
    return "$wholeSeconds.${hundredths.toString().padStart(2, '0')}"
}
