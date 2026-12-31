package app.smartlej.timer.watch

import android.os.VibrationAttributes
import android.os.Vibrator
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import app.smartlej.timer.link.LiveReading
import app.smartlej.timer.link.ReceivedReading
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.runningFold

private val SCREEN_ON_WITHOUT_RUN = 5.minutes

private val VIBRATION_OF_MEDIA = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA)

private data class NeighbouringReadings(val previous: LiveReading?, val current: LiveReading?)

@Composable
fun VibrateOnRunChanges(live: Flow<ReceivedReading?>) {
    val vibrator = LocalContext.current.getSystemService(Vibrator::class.java)
    LaunchedEffect(live, vibrator) {
        live
            .runningFold(NeighbouringReadings(null, null)) { last, received ->
                NeighbouringReadings(last.current, received?.reading)
            }
            .collect { readings ->
                signalBetween(readings.previous, readings.current)
                    ?.let { vibrator.vibrate(vibrationOf(it), VIBRATION_OF_MEDIA) }
            }
    }
}

@Composable
fun KeepScreenOnAfterRunChange(reading: LiveReading?) {
    val window = LocalActivity.current?.window
    LaunchedEffect(window, reading?.runIsOpen, reading?.lastKeptRunNumber) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        delay(SCREEN_ON_WITHOUT_RUN)
        window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
