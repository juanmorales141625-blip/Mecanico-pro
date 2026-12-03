package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MecanicoDatabase
import com.example.data.local.RepairHistoryEntity
import com.example.data.local.VehicleProfileEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Mecanico Pro AI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Mecánico Pro AI", appName)
    }

    @Test
    fun `room database persists vehicles and repair history`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, MecanicoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.mecanicoDao()
            val vId = dao.insertVehicle(
                VehicleProfileEntity(
                    nickname = "Diario",
                    country = "Japón",
                    brand = "Toyota",
                    model = "Corolla",
                    year = 2018,
                    generation = "E170",
                    trimVersion = "LE",
                    engineDisplacement = "1.8L",
                    engineCode = "2ZR-FE",
                    fuelType = "Gasolina",
                    transmission = "CVT",
                    drivetrain = "FWD",
                    vin = "2T1BURHE0JC000001",
                    mileageKm = 92000,
                    isActive = true
                )
            )
            dao.insertRepair(
                RepairHistoryEntity(
                    vehicleId = vId,
                    vehicleLabel = "Toyota Corolla 2018",
                    title = "Cambio de aceite 0W-20",
                    category = "Mantenimiento",
                    obdCodes = "",
                    measurements = "Batería 12.6V",
                    partsUsed = "Filtro 04152-YZZA6",
                    oilAndFluids = "0W-20 API SP 4.2L",
                    mileageKm = 92000,
                    costUsd = 42.5,
                    currencyCode = "USD",
                    dateMillis = 1700000000000L,
                    nextMaintenanceKm = 97000,
                    nextMaintenanceNote = "Rotar llantas",
                    photoUri = null,
                    notes = "Sin fugas"
                )
            )

            val vehicles = dao.observeVehicles().first()
            val repairs = dao.observeAllRepairs().first()
            assertEquals(1, vehicles.size)
            assertEquals("Toyota", vehicles.first().brand)
            assertEquals(1, repairs.size)
            assertTrue(repairs.first().title.contains("0W-20"))
        } finally {
            db.close()
        }
    }
}
