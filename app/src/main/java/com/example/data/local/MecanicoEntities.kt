package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicle_profiles")
data class VehicleProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nickname: String,
    val country: String,
    val brand: String,
    val model: String,
    val year: Int,
    val generation: String,
    val trimVersion: String,
    val engineDisplacement: String,
    val engineCode: String,
    val fuelType: String,
    val transmission: String,
    val drivetrain: String,
    val vin: String,
    val mileageKm: Int,
    val isActive: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "repair_history")
data class RepairHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val vehicleLabel: String,
    val title: String,
    val category: String,
    val obdCodes: String,
    val measurements: String,
    val partsUsed: String,
    val oilAndFluids: String,
    val mileageKm: Int,
    val costUsd: Double,
    val currencyCode: String,
    val dateMillis: Long,
    val nextMaintenanceKm: Int?,
    val nextMaintenanceNote: String,
    val photoUri: String?,
    val notes: String
)

@Entity(tableName = "custom_catalog_vehicles")
data class CustomCatalogVehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val region: String,
    val country: String,
    val brand: String,
    val model: String,
    val yearFrom: Int,
    val yearTo: Int,
    val generation: String,
    val trimVersion: String,
    val engineCode: String,
    val displacement: String,
    val fuelType: String,
    val transmission: String,
    val drivetrain: String,
    val oilSpec: String,
    val notes: String
)

@Entity(tableName = "academy_progress")
data class AcademyProgressEntity(
    @PrimaryKey val lessonId: String,
    val completed: Boolean,
    val scorePercent: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_diagnostics")
data class CachedDiagnosticEntity(
    @PrimaryKey val cacheKey: String,
    val vehicleSummary: String,
    val queryType: String,
    val title: String,
    val reportBody: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)
