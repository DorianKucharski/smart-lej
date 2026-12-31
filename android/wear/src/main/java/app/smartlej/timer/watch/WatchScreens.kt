package app.smartlej.timer.watch

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import app.smartlej.timer.link.LinkState
import app.smartlej.timer.link.LiveReading
import app.smartlej.timer.link.ReceivedReading
import app.smartlej.timer.link.RunPhase
import app.smartlej.timer.link.secondsTextOf

private const val DIGITS_OF_EQUAL_WIDTH = "tnum"

@Composable
fun LiveScreen(linkState: LinkState, live: ReceivedReading?) {
    CentredColumn {
        if (live == null) {
            Text(stringResource(waitingTextOf(linkState)), textAlign = TextAlign.Center)
            return@CentredColumn
        }
        val runIsOpen = live.reading.runIsOpen
        val numbersColor = if (runIsOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
        Text(stringResource(titleOf(live.reading)), style = MaterialTheme.typography.titleMedium)
        Text(
            secondsTextOf(runningTimeMsOf(live)),
            style = MaterialTheme.typography.numeralLarge.copy(fontFeatureSettings = DIGITS_OF_EQUAL_WIDTH),
            color = numbersColor,
            maxLines = 1,
        )
        Text(
            stringResource(R.string.millilitres, live.reading.volumeMl),
            style = MaterialTheme.typography.numeralSmall.copy(fontFeatureSettings = DIGITS_OF_EQUAL_WIDTH),
            color = numbersColor,
        )
    }
}

@Composable
fun PermissionScreen(onAllow: () -> Unit) {
    CentredColumn {
        Text(
            stringResource(R.string.permission_explanation),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onAllow) { Text(stringResource(R.string.allow_bluetooth)) }
    }
}

@Composable
private fun CentredColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
private fun runningTimeMsOf(live: ReceivedReading): Long {
    val runningTimeMs by produceState(live.reading.timeMs, live) {
        value = live.shownTimeMsAt(SystemClock.elapsedRealtime())
        while (live.reading.phase == RunPhase.FLOWING) {
            withFrameMillis { value = live.shownTimeMsAt(SystemClock.elapsedRealtime()) }
        }
    }
    return runningTimeMs
}

private fun waitingTextOf(linkState: LinkState): Int =
    when (linkState) {
        LinkState.BLUETOOTH_OFF -> R.string.link_bluetooth_off
        LinkState.SEARCHING -> R.string.link_searching
        LinkState.CONNECTED -> R.string.link_connected
    }

private fun titleOf(reading: LiveReading): Int {
    val nothingWasMeasuredYet = reading.lastKeptRunNumber == 0
    return when {
        reading.runIsOpen -> R.string.current_run
        nothingWasMeasuredYet -> R.string.ready
        else -> R.string.last_run
    }
}
