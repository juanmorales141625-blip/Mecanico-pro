package com.example

import com.example.data.ai.OfflineAutomotiveAiRepository
import com.example.data.catalog.AcademyAndSalvadorData
import com.example.data.catalog.DiagnosticCatalogData
import com.example.data.catalog.TechnicalLibraryData
import com.example.data.catalog.VehicleCatalogData
import com.example.data.model.ExperienceMode
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun vehicleCatalog_coversRequestedGlobalBrands() {
        val brandNames = VehicleCatalogData.allBrands.map { it.name }.toSet()
        val requiredSample = listOf(
            "Toyota", "Lexus", "Honda", "Nissan", "Subaru", "Suzuki", "Isuzu", "Daihatsu",
            "Hyundai", "Kia", "Genesis", "KGM",
            "Ford", "Chevrolet", "RAM", "Tesla", "Rivian", "Lucid",
            "Volkswagen", "BMW", "Mercedes-Benz", "Porsche", "MINI",
            "SEAT", "CUPRA", "Volvo", "Renault", "Peugeot", "Fiat", "Land Rover",
            "BYD", "Chery", "JAC", "Geely", "Haval", "MG", "Changan", "Zeekr", "NIO", "Tank",
            "Tata", "Mahindra", "Proton", "Perodua", "VinFast", "Lada", "UAZ", "Tofas"
        )
        requiredSample.forEach { expected ->
            assertTrue("Missing brand $expected", expected in brandNames)
        }
    }

    @Test
    fun manualMeasurementEvaluator_flagsLowBatteryAnd5vDrop() {
        val evals = DiagnosticCatalogData.evaluateManualReadings(
            DiagnosticCatalogData.ManualMeasurementInput(
                batteryRestV = 11.7,
                batteryCrankV = 8.9,
                alternatorLoadV = 14.2,
                ref5v = 3.1,
                groundDropMv = 40.0,
                parasiticMa = 180.0,
                fuelPressurePsi = 50.0,
                ectTempC = 90.0
            ),
            fuelType = "Gasolina"
        )
        assertEquals(8, evals.size)
        assertEquals("FALLA", evals.first { it.parameter.contains("Batería", ignoreCase = true) }.status)
        assertEquals("OK", evals.first { it.parameter.contains("Alternador", ignoreCase = true) }.status)
        assertEquals("FALLA", evals.first { it.parameter.contains("5V", ignoreCase = true) }.status)
        assertEquals("FALLA", evals.first { it.parameter.contains("parasitario", ignoreCase = true) }.status)
    }

    @Test
    fun technicalLibraryAndSalvadorData_arePopulated() {
        assertTrue(TechnicalLibraryData.multimeterGuides.size >= 15)
        assertTrue(TechnicalLibraryData.sensorsAndParts.size >= 12)
        assertTrue(AcademyAndSalvadorData.salvadorSuppliers.isNotEmpty())
        assertTrue(AcademyAndSalvadorData.academyLessons.size >= 6)
    }

    @Test
    fun offlineAiRepository_returnsLabeledFallbackResponse() = runTest {
        val repo = OfflineAutomotiveAiRepository()
        val msg = repo.sendDiagnosticTurn(
            userPrompt = "Tengo código P0300",
            activeVehicle = null,
            experienceMode = ExperienceMode.BEGINNER,
            history = emptyList(),
            attachedImageUri = null
        )
        assertTrue(msg.isOfflineFallbackNotice)
        assertTrue(msg.text.contains("P0300"))
        assertTrue(msg.text.contains("Firebase"))
    }
}
