package app.smartlej.timer.watch

import android.os.VibrationEffect
import app.smartlej.timer.link.LiveReading

private const val START_VIBRATION_MS = 200L
private val KEPT_RUN_VIBRATION_MS = longArrayOf(0, 120, 120, 120)
private const val DO_NOT_REPEAT = -1

enum class WatchSignal { RUN_STARTED, RUN_WAS_KEPT }

fun signalBetween(previous: LiveReading?, current: LiveReading?): WatchSignal? {
    if (previous == null || current == null) {
        return null
    }
    val runStarted = !previous.runIsOpen && current.runIsOpen
    val runWasKept = previous.lastKeptRunNumber != current.lastKeptRunNumber
    return when {
        runStarted -> WatchSignal.RUN_STARTED
        runWasKept -> WatchSignal.RUN_WAS_KEPT
        else -> null
    }
}

fun vibrationOf(signal: WatchSignal): VibrationEffect =
    when (signal) {
        WatchSignal.RUN_STARTED -> VibrationEffect.createOneShot(START_VIBRATION_MS, VibrationEffect.DEFAULT_AMPLITUDE)
        WatchSignal.RUN_WAS_KEPT -> VibrationEffect.createWaveform(KEPT_RUN_VIBRATION_MS, DO_NOT_REPEAT)
    }
