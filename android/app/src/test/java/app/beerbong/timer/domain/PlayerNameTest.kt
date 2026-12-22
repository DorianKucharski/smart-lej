package app.beerbong.timer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerNameTest {

    @Test
    fun shortNameIsSentWhole() {
        assertEquals("Ola", payloadNameOf("Ola"))
    }

    @Test
    fun longNameIsCutToTwelveBytes() {
        assertEquals("A very long ", payloadNameOf("A very long player name"))
    }

    @Test
    fun nameIsCutBetweenCharactersLikeTheDeviceDoes() {
        assertEquals("Abcdefghijk", payloadNameOf("Abcdefghijk\u0142"))
    }

    @Test
    fun blankNameIsEmpty() {
        assertEquals(NameProblem.EMPTY, problemOfNewPlayerName("   ", emptyList()))
    }

    @Test
    fun nameEqualToAnotherAfterShorteningIsTaken() {
        val problem = problemOfNewPlayerName("Maksymilian Drugi", listOf("Maksymilian Pierwszy"))

        assertEquals(NameProblem.TAKEN_AFTER_SHORTENING, problem)
    }

    @Test
    fun newDistinctNameHasNoProblem() {
        assertNull(problemOfNewPlayerName("Ola", listOf("Ala")))
    }
}
