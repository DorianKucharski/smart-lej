package app.smartlej.timer.link

fun secondsTextOf(durationMs: Long): String {
    val wholeSeconds = durationMs / 1000
    val hundredths = durationMs % 1000 / 10
    return "$wholeSeconds.${hundredths.toString().padStart(2, '0')}"
}
