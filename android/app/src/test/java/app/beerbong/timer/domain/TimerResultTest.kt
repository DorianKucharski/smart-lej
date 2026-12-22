package app.beerbong.timer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimerResultTest {

    @Test
    fun readsLittleEndianHeaderAndPlayerName() {
        val payload = byteArrayOf(0x02, 0x01, 0xD4.toByte(), 0x12, 0x00, 0x00, 0xF4.toByte(), 0x01) + "Ola".toByteArray()

        assertEquals(TimerResult(0x0102, 4820, 500, "Ola"), timerResultOf(payload))
    }

    @Test
    fun readsResultWithoutPlayer() {
        val payload = byteArrayOf(1, 0, 10, 0, 0, 0, 100, 0)

        assertEquals(TimerResult(1, 10, 100, ""), timerResultOf(payload))
    }

    @Test
    fun readsNumbersAboveSignedRangeAsPositive() {
        val payload = byteArrayOf(-1, -1, 0, 0, 0, 0, -1, -1)

        assertEquals(TimerResult(65535, 0, 65535, ""), timerResultOf(payload))
    }

    @Test
    fun rejectsPayloadShorterThanHeader() {
        assertNull(timerResultOf(byteArrayOf(1, 2, 3, 4, 5, 6, 7)))
    }
}
