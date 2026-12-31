package app.smartlej.timer.link

import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val LIVE_PAYLOAD_BYTES = 9
private const val LONGEST_TIME_COUNTED_WITHOUT_READING_MS = 500L

enum class RunPhase { READY, FLOWING, PAUSED }

data class LiveReading(
    val phase: RunPhase,
    val timeMs: Long,
    val volumeMl: Int,
    val lastKeptRunNumber: Int,
) {
    val runIsOpen: Boolean get() = phase != RunPhase.READY
}

data class ReceivedReading(val reading: LiveReading, val receivedAtMs: Long) {

    fun shownTimeMsAt(nowMs: Long): Long {
        val timeStands = reading.phase != RunPhase.FLOWING
        if (timeStands) {
            return reading.timeMs
        }
        return reading.timeMs + (nowMs - receivedAtMs).coerceIn(0, LONGEST_TIME_COUNTED_WITHOUT_READING_MS)
    }
}

fun liveReadingOf(payload: ByteArray): LiveReading? {
    val payloadIsWhole = payload.size >= LIVE_PAYLOAD_BYTES
    if (!payloadIsWhole) {
        return null
    }
    val bytes = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
    val phase = RunPhase.entries.getOrNull(bytes.get().toInt()) ?: return null
    val timeMs = bytes.int.toLong() and 0xFFFFFFFFL
    val volumeMl = bytes.short.toInt() and 0xFFFF
    val lastKeptRunNumber = bytes.short.toInt() and 0xFFFF
    return LiveReading(phase, timeMs, volumeMl, lastKeptRunNumber)
}
