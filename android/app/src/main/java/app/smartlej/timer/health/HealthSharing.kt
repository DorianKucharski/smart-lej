package app.smartlej.timer.health

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val PREFERENCES_NAME = "health-sharing"
private const val SHARED_PLAYER_KEY = "shared-player-id"
private const val NO_PLAYER_ID = 0L

class HealthSharing(context: Context) {

    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val playerId = MutableStateFlow(storedPlayerIdIn(preferences))

    val sharedPlayerId: StateFlow<Long?> = playerId.asStateFlow()

    fun sharePlayer(newPlayerId: Long?) {
        preferences.edit { putLong(SHARED_PLAYER_KEY, newPlayerId ?: NO_PLAYER_ID) }
        playerId.value = newPlayerId
    }
}

private fun storedPlayerIdIn(preferences: SharedPreferences): Long? =
    preferences.getLong(SHARED_PLAYER_KEY, NO_PLAYER_ID).takeIf { it != NO_PLAYER_ID }
