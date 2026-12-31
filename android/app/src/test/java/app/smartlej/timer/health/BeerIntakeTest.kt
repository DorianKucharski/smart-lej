package app.smartlej.timer.health

import app.smartlej.timer.data.Run
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class BeerIntakeTest {

    private val run = Run(id = 7, playerId = 1, durationMs = 4040, volumeMl = 500, receivedAtEpochMs = 1_798_700_000_000)

    @Test
    fun halfLitreHasTwoHundredFifteenKilocalories() {
        assertEquals(215.0, beerIntakeOf(run).energyKcal, 0.001)
    }

    @Test
    fun intakeEndsWhenRunWasReceivedAndLastsAsLongAsTheRun() {
        val intake = beerIntakeOf(run)

        assertEquals(Instant.ofEpochMilli(1_798_700_000_000), intake.end)
        assertEquals(Instant.ofEpochMilli(1_798_699_995_960), intake.start)
    }

    @Test
    fun runWithReusedIdAfterReinstallHasAnotherKey() {
        val runAfterReinstall = run.copy(receivedAtEpochMs = run.receivedAtEpochMs + 60_000)

        assertNotEquals(healthKeyOf(run), healthKeyOf(runAfterReinstall))
    }
}
