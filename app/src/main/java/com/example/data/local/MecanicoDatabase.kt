package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        VehicleProfileEntity::class,
        RepairHistoryEntity::class,
        CustomCatalogVehicleEntity::class,
        AcademyProgressEntity::class,
        CachedDiagnosticEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MecanicoDatabase : RoomDatabase() {
    abstract fun mecanicoDao(): MecanicoDao

    companion object {
        @Volatile
        private var INSTANCE: MecanicoDatabase? = null

        fun getInstance(context: Context): MecanicoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MecanicoDatabase::class.java,
                    "mecanico_pro_ai.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
