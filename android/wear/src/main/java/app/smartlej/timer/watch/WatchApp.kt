package app.smartlej.timer.watch

import android.app.Application
import app.smartlej.timer.link.LinkChannel
import app.smartlej.timer.link.SmartLejLink

class WatchApp : Application() {
    val link: SmartLejLink by lazy { SmartLejLink(this, requiredChannel = LinkChannel.LIVE) }
}
