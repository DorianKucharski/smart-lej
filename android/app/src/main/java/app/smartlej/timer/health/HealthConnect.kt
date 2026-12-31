package app.smartlej.timer.health

import android.content.Context
import android.content.pm.PackageManager
import android.health.connect.HealthConnectException
import android.health.connect.HealthConnectManager
import android.os.Build
import android.os.OutcomeReceiver
import android.util.Log
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.RequiresApi

private const val LOG_TAG = "SmartLejHealth"

class HealthConnect(private val context: Context) {

    @get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.CINNAMON_BUN)
    val storesBeers: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN

    @RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
    fun permissionsToWrite(): Array<String> = permissionsByRecordType().values.toTypedArray()

    fun writingIsAllowed(): Boolean =
        storesBeers && permissionsToWrite().all(::isGranted)

    fun add(intake: BeerIntake) {
        if (storesBeers && writingIsAllowed()) {
            manager().insertRecords(healthRecordsOf(intake), context.mainExecutor, logFailureOf("add"))
        }
    }

    fun remove(keys: List<String>) {
        if (!storesBeers) {
            return
        }
        val removableRecords = recordFiltersOf(permissionsByRecordType().filterValues(::isGranted).keys, keys)
        if (removableRecords.isNotEmpty()) {
            manager().deleteRecords(removableRecords, context.mainExecutor, logFailureOf("remove"))
        }
    }

    private fun isGranted(permission: String): Boolean =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    @RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
    private fun manager(): HealthConnectManager = context.getSystemService(HealthConnectManager::class.java)

    @RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
    private fun <T> logFailureOf(action: String) = object : OutcomeReceiver<T, HealthConnectException> {
        override fun onResult(result: T) = Unit

        override fun onError(error: HealthConnectException) {
            Log.w(LOG_TAG, "health connect refused: action=$action code=${error.errorCode}", error)
        }
    }
}
