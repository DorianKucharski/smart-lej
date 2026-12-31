package app.smartlej.timer.health

import android.health.connect.HealthPermissions
import android.health.connect.RecordIdFilter
import android.health.connect.datatypes.AlcoholConsumptionRecord
import android.health.connect.datatypes.Metadata
import android.health.connect.datatypes.NutritionRecord
import android.health.connect.datatypes.Record
import android.health.connect.datatypes.units.Energy
import android.health.connect.datatypes.units.Percentage
import android.health.connect.datatypes.units.Volume
import android.os.Build
import androidx.annotation.RequiresApi

private const val MEAL_NAME = "Beer"
private const val CALORIES_PER_KCAL = 1000
private const val ML_PER_LITRE = 1000.0

@RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
internal fun healthRecordsOf(intake: BeerIntake): List<Record> = listOf(mealOf(intake), alcoholOf(intake))

@RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
internal fun permissionsByRecordType(): Map<Class<out Record>, String> = mapOf(
    NutritionRecord::class.java to HealthPermissions.WRITE_NUTRITION,
    AlcoholConsumptionRecord::class.java to HealthPermissions.WRITE_ALCOHOL_CONSUMPTION,
)

@RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
internal fun recordFiltersOf(recordTypes: Set<Class<out Record>>, keys: List<String>): List<RecordIdFilter> =
    recordTypes.flatMap { recordType -> keys.map { RecordIdFilter.fromClientRecordId(recordType, it) } }

@RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
private fun mealOf(intake: BeerIntake): Record =
    NutritionRecord.Builder(metadataOf(intake), intake.start, intake.end)
        .setMealName(MEAL_NAME)
        .setEnergy(Energy.fromCalories(intake.energyKcal * CALORIES_PER_KCAL))
        .build()

@RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
private fun alcoholOf(intake: BeerIntake): Record =
    AlcoholConsumptionRecord.Builder(
        metadataOf(intake),
        intake.start,
        intake.end,
        AlcoholConsumptionRecord.ALCOHOL_CONSUMPTION_BEVERAGE_TYPE_BEER,
    )
        .setServingVolume(Volume.fromLiters(intake.volumeMl / ML_PER_LITRE))
        .setAlcoholByVolume(Percentage.fromValue(ALCOHOL_PERCENT.toDouble()))
        .build()

@RequiresApi(Build.VERSION_CODES.CINNAMON_BUN)
private fun metadataOf(intake: BeerIntake): Metadata =
    Metadata.Builder()
        .setClientRecordId(intake.key)
        .setRecordingMethod(Metadata.RECORDING_METHOD_AUTOMATICALLY_RECORDED)
        .build()
