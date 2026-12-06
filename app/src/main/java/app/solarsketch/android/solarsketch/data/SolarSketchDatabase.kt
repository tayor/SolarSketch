package app.solarsketch.android.solarsketch.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProjectEntity::class,
        ProjectApplianceEntity::class,
        SystemAssumptionsEntity::class,
        AppliancePresetEntity::class,
        SolarPanelEntity::class,
        BatteryEntity::class,
        InverterEntity::class,
        ChargeControllerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SolarSketchDatabase : RoomDatabase() {
    abstract fun dao(): SolarSketchDao

    companion object {
        @Volatile
        private var INSTANCE: SolarSketchDatabase? = null

        fun getInstance(context: Context): SolarSketchDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SolarSketchDatabase::class.java,
                    "solarsketch.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
