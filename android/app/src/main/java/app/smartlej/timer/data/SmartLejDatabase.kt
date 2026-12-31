package app.smartlej.timer.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface SmartLejDao {

    @Query("SELECT * FROM player ORDER BY name COLLATE NOCASE")
    fun players(): Flow<List<Player>>

    @Query("SELECT * FROM player")
    suspend fun playersNow(): List<Player>

    @Query("SELECT * FROM run ORDER BY receivedAtEpochMs DESC, id DESC")
    fun runsNewestFirst(): Flow<List<Run>>

    @Query("SELECT * FROM run WHERE playerId = :playerId")
    suspend fun runsOfPlayerNow(playerId: Long): List<Run>

    @Insert
    suspend fun addPlayer(player: Player)

    @Query("DELETE FROM player WHERE id = :playerId")
    suspend fun deletePlayerWithRuns(playerId: Long)

    @Insert
    suspend fun addRun(run: Run): Long

    @Query("DELETE FROM run WHERE id = :runId")
    suspend fun deleteRun(runId: Long)
}

@Database(entities = [Player::class, Run::class], version = 1, exportSchema = false)
abstract class SmartLejDatabase : RoomDatabase() {
    abstract fun smartLejDao(): SmartLejDao
}
