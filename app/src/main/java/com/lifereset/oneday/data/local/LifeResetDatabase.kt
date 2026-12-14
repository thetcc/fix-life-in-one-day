package com.lifereset.oneday.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ResetSessionEntity::class,
        LifeGameEntity::class,
        DailyLeverEntity::class,
        ConstraintCheckEntity::class,
        AutopilotLogEntity::class,
        CalibrationLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LifeResetDatabase : RoomDatabase() {
    abstract fun dao(): LifeResetDao
}

object DatabaseProvider {
    @Volatile
    private var INSTANCE: LifeResetDatabase? = null

    fun getDatabase(context: Context): LifeResetDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                LifeResetDatabase::class.java,
                "life_reset_database.db"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}
