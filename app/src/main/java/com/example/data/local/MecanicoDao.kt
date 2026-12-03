package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MecanicoDao {
    // Vehicles
    @Query("SELECT * FROM vehicle_profiles ORDER BY isActive DESC, createdAtMillis DESC")
    fun observeVehicles(): Flow<List<VehicleProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleProfileEntity): Long

    @Query("UPDATE vehicle_profiles SET isActive = CASE WHEN id = :vehicleId THEN 1 ELSE 0 END")
    suspend fun setActiveVehicle(vehicleId: Long)

    @Query("DELETE FROM vehicle_profiles WHERE id = :vehicleId")
    suspend fun deleteVehicle(vehicleId: Long)

    // Repair History
    @Query("SELECT * FROM repair_history ORDER BY dateMillis DESC")
    fun observeAllRepairs(): Flow<List<RepairHistoryEntity>>

    @Query("SELECT * FROM repair_history WHERE vehicleId = :vehicleId ORDER BY dateMillis DESC")
    fun observeRepairsForVehicle(vehicleId: Long): Flow<List<RepairHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepair(repair: RepairHistoryEntity): Long

    @Query("DELETE FROM repair_history WHERE id = :repairId")
    suspend fun deleteRepair(repairId: Long)

    // Extensible Custom Vehicle Catalog
    @Query("SELECT * FROM custom_catalog_vehicles ORDER BY brand ASC, model ASC")
    fun observeCustomCatalogVehicles(): Flow<List<CustomCatalogVehicleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomCatalogVehicle(item: CustomCatalogVehicleEntity): Long

    // Academy Progress
    @Query("SELECT * FROM academy_progress")
    fun observeAcademyProgress(): Flow<List<AcademyProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAcademyProgress(progress: AcademyProgressEntity)

    // Offline Diagnostic Cache
    @Query("SELECT * FROM cached_diagnostics ORDER BY savedAtMillis DESC")
    fun observeCachedDiagnostics(): Flow<List<CachedDiagnosticEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCachedDiagnostic(entry: CachedDiagnosticEntity)
}
