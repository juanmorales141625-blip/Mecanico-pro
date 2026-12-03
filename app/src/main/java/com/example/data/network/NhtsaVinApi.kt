package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class NhtsaVinResponse(
    @Json(name = "Count") val count: Int? = null,
    @Json(name = "Message") val message: String? = null,
    @Json(name = "Results") val results: List<NhtsaVinResult> = emptyList()
)

data class NhtsaVinResult(
    @Json(name = "Make") val make: String? = null,
    @Json(name = "Model") val model: String? = null,
    @Json(name = "ModelYear") val modelYear: String? = null,
    @Json(name = "Trim") val trim: String? = null,
    @Json(name = "DisplacementL") val displacementL: String? = null,
    @Json(name = "EngineCylinders") val engineCylinders: String? = null,
    @Json(name = "EngineModel") val engineModel: String? = null,
    @Json(name = "FuelTypePrimary") val fuelTypePrimary: String? = null,
    @Json(name = "TransmissionStyle") val transmissionStyle: String? = null,
    @Json(name = "DriveType") val driveType: String? = null,
    @Json(name = "PlantCountry") val plantCountry: String? = null,
    @Json(name = "BodyClass") val bodyClass: String? = null,
    @Json(name = "ErrorText") val errorText: String? = null
)

interface NhtsaVinService {
    @GET("vehicles/DecodeVinValuesExtended/{vin}?format=json")
    suspend fun decodeVin(@Path("vin") vin: String): NhtsaVinResponse
}

data class DecodedVinInfo(
    val vin: String,
    val make: String,
    val model: String,
    val year: Int?,
    val trim: String,
    val displacement: String,
    val engineCode: String,
    val fuelType: String,
    val transmission: String,
    val drivetrain: String,
    val country: String,
    val sourceNote: String
)

object VinDecoderClient {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val service: NhtsaVinService by lazy {
        Retrofit.Builder()
            .baseUrl("https://vpic.nhtsa.dot.gov/api/")
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(NhtsaVinService::class.java)
    }

    suspend fun decodeVin(rawVin: String): DecodedVinInfo {
        val vin = rawVin.trim().uppercase()
        require(vin.length == 17) { "El VIN debe tener exactamente 17 caracteres alfanuméricos." }
        return try {
            val response = service.decodeVin(vin)
            val r = response.results.firstOrNull()
            if (r != null && !r.make.isNullOrBlank()) {
                DecodedVinInfo(
                    vin = vin,
                    make = r.make.trim(),
                    model = r.model?.takeIf { it.isNotBlank() } ?: "Modelo no especificado",
                    year = r.modelYear?.toIntOrNull(),
                    trim = r.trim?.takeIf { it.isNotBlank() } ?: (r.bodyClass ?: "Estándar"),
                    displacement = r.displacementL?.takeIf { it.isNotBlank() }?.let { "${it}L" } ?: "Por verificar",
                    engineCode = r.engineModel?.takeIf { it.isNotBlank() } ?: "Por verificar en placa",
                    fuelType = r.fuelTypePrimary?.takeIf { it.isNotBlank() } ?: "Gasolina",
                    transmission = r.transmissionStyle?.takeIf { it.isNotBlank() } ?: "Por verificar",
                    drivetrain = r.driveType?.takeIf { it.isNotBlank() } ?: "Por verificar",
                    country = r.plantCountry?.takeIf { it.isNotBlank() } ?: decodeWmiCountry(vin),
                    sourceNote = "Decodificado en vivo vía API pública gratuita NHTSA vPIC (DOT EE.UU.)."
                )
            } else {
                decodeOfflineWmi(vin, "NHTSA sin registro completo para este VIN regional; usando tabla WMI local.")
            }
        } catch (e: Exception) {
            decodeOfflineWmi(vin, "Sin conexión a internet (${e.localizedMessage ?: "modo offline"}). Decodificación parcial WMI local.")
        }
    }

    private fun decodeOfflineWmi(vin: String, note: String): DecodedVinInfo {
        val wmi = vin.take(3)
        val makeGuess = when {
            wmi.startsWith("JT") || wmi.startsWith("2T") || wmi.startsWith("4T") || wmi.startsWith("5T") -> "Toyota"
            wmi.startsWith("JH") || wmi.startsWith("1HG") || wmi.startsWith("2HG") || wmi.startsWith("5FN") -> "Honda"
            wmi.startsWith("JN") || wmi.startsWith("1N4") || wmi.startsWith("3N1") -> "Nissan"
            wmi.startsWith("KM") -> "Hyundai"
            wmi.startsWith("KN") -> "Kia"
            wmi.startsWith("1FA") || wmi.startsWith("1FT") || wmi.startsWith("3FA") -> "Ford"
            wmi.startsWith("1G1") || wmi.startsWith("1GC") || wmi.startsWith("3GN") -> "Chevrolet"
            wmi.startsWith("WVW") || wmi.startsWith("3VW") -> "Volkswagen"
            wmi.startsWith("WBA") || wmi.startsWith("WBS") -> "BMW"
            wmi.startsWith("WDB") || wmi.startsWith("WDD") -> "Mercedes-Benz"
            wmi.startsWith("LBV") || wmi.startsWith("LC0") || wmi.startsWith("LGX") -> "BYD"
            wmi.startsWith("LVV") -> "Chery"
            else -> "Fabricante WMI $wmi"
        }
        val yearGuess = decodeVinYearChar(vin[9])
        return DecodedVinInfo(
            vin = vin,
            make = makeGuess,
            model = "Confirmar modelo exacto",
            year = yearGuess,
            trim = "Por verificar",
            displacement = "Por verificar",
            engineCode = "Ver etiqueta de motor",
            fuelType = "Por verificar",
            transmission = "Por verificar",
            drivetrain = "Por verificar",
            country = decodeWmiCountry(vin),
            sourceNote = note
        )
    }

    private fun decodeWmiCountry(vin: String): String = when (vin.firstOrNull()) {
        '1', '4', '5' -> "Estados Unidos"
        '2' -> "Canadá"
        '3' -> "México"
        'J' -> "Japón"
        'K' -> "Corea del Sur"
        'L' -> "China"
        'S' -> "Reino Unido"
        'V' -> "Francia / España"
        'W' -> "Alemania"
        'Z' -> "Italia"
        else -> "Región internacional"
    }

    private fun decodeVinYearChar(c: Char): Int? {
        val codes = "Y123456789ABCDEFGHJKLMNPRSTVWXY"
        val idx = codes.indexOf(c)
        return if (idx >= 0) 2000 + idx else null
    }
}
