package app.beerbong.timer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class RankingTest {

    @Test
    fun playersAreOrderedByTheirBestTime() {
        val runs = listOf(
            RankedRun("Ola", 5200, 500),
            RankedRun("Ala", 4800, 500),
            RankedRun("Ola", 4100, 480),
        )

        val expected = listOf(RankingRow("Ola", 4100, 480, 2), RankingRow("Ala", 4800, 500, 1))
        assertEquals(expected, rankingOf(runs))
    }

    @Test
    fun runsBelowFourHundredMillilitresAreNotRanked() {
        val runs = listOf(RankedRun("Ola", 900, 399), RankedRun("Ala", 4800, 400))

        assertEquals(listOf(RankingRow("Ala", 4800, 400, 1)), rankingOf(runs))
    }

    @Test
    fun timeIsShownWithHundredthsCutLikeOnTheDevice() {
        assertEquals("4.82", secondsTextOf(4829))
        assertEquals("12.05", secondsTextOf(12050))
    }
}
