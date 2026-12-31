package app.smartlej.timer.domain

import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val RESULT_HEADER_BYTES = 8

data class TimerResult(
    val measurementNumber: Int,
    val durationMs: Long,
    val volumeMl: Int,
    val playerName: String,
)

fun timerResultOf(payload: ByteArray): TimerResult? {
    val payloadHoldsWholeHeader = payload.size >= RESULT_HEADER_BYTES
    if (!payloadHoldsWholeHeader) {
        return null
    }
    val header = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
    val measurementNumber = header.short.toInt() and 0xFFFF
    val durationMs = header.int.toLong() and 0xFFFFFFFFL
    val volumeMl = header.short.toInt() and 0xFFFF
    val playerName = String(payload, RESULT_HEADER_BYTES, payload.size - RESULT_HEADER_BYTES, Charsets.UTF_8)
    return TimerResult(measurementNumber, durationMs, volumeMl, playerName)
}
