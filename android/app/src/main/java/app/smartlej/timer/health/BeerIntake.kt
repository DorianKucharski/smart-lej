package app.smartlej.timer.health

import app.smartlej.timer.data.Run
import java.time.Instant

const val KCAL_PER_100_ML = 43
const val ALCOHOL_PERCENT = 5

data class BeerIntake(val key: String, val start: Instant, val end: Instant, val volumeMl: Int) {
    val energyKcal: Double get() = volumeMl * KCAL_PER_100_ML / 100.0
}

fun beerIntakeOf(run: Run): BeerIntake {
    val end = Instant.ofEpochMilli(run.receivedAtEpochMs)
    return BeerIntake(healthKeyOf(run), end.minusMillis(run.durationMs), end, run.volumeMl)
}

fun healthKeyOf(run: Run): String = "run-${run.id}-${run.receivedAtEpochMs}"
