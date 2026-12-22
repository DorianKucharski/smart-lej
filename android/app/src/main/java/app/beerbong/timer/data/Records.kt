package app.beerbong.timer.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "player", indices = [Index(value = ["name"], unique = true)])
data class Player(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
)

@Entity(
    tableName = "run",
    foreignKeys = [
        ForeignKey(
            entity = Player::class,
            parentColumns = ["id"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("playerId")],
)
data class Run(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerId: Long?,
    val durationMs: Long,
    val volumeMl: Int,
    val receivedAtEpochMs: Long,
)
