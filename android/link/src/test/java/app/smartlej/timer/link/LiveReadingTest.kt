package app.smartlej.timer.link

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LiveReadingTest {

    @Test
    fun readsLittleEndianPayloadOfTheDevice() {
        val payload = byteArrayOf(1, 0xD4.toByte(), 0x12, 0, 0, 0xF4.toByte(), 0x01, 0x02, 0x01)

        assertEquals(LiveReading(RunPhase.FLOWING, 4820, 500, 0x0102), liveReadingOf(payload))
    }

    @Test
    fun rejectsShortPayloadAndUnknownPhase() {
        assertNull(liveReadingOf(ByteArray(8)))
        assertNull(liveReadingOf(byteArrayOf(3, 0, 0, 0, 0, 0, 0, 0, 0)))
    }

    @Test
    fun timeRunsBetweenReadingsWhileLiquidFlows() {
        val received = ReceivedReading(LiveReading(RunPhase.FLOWING, 1000, 100, 0), receivedAtMs = 50_000)

        assertEquals(1040, received.shownTimeMsAt(50_040))
    }

    @Test
    fun timeStopsWhenReadingsStopComing() {
        val received = ReceivedReading(LiveReading(RunPhase.FLOWING, 1000, 100, 0), receivedAtMs = 50_000)

        assertEquals(1500, received.shownTimeMsAt(59_000))
    }

    @Test
    fun timeStandsWhenFlowIsPausedOrRunIsOver() {
        val paused = ReceivedReading(LiveReading(RunPhase.PAUSED, 4820, 500, 0), receivedAtMs = 50_000)
        val ready = ReceivedReading(LiveReading(RunPhase.READY, 4820, 500, 1), receivedAtMs = 50_000)

        assertEquals(4820, paused.shownTimeMsAt(50_300))
        assertEquals(4820, ready.shownTimeMsAt(50_300))
    }
}
