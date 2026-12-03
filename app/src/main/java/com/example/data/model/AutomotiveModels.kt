package com.example.data.model

enum class ExperienceMode(val label: String, val subtitle: String) {
    BEGINNER("Modo Principiante", "Lenguaje sencillo, herramientas básicas y pasos guiados"),
    PROFESSIONAL("Modo Profesional", "Datos OEM, osciloscopio, redes CAN/LIN y pinouts")
}

enum class VehicleCategory(val label: String) {
    SEDAN("Automóvil"),
    SUV("SUV"),
    PICKUP("Pickup"),
    LIGHT_COMMERCIAL("Comercial ligero"),
    HYBRID("Híbrido"),
    ELECTRIC("Eléctrico")
}

data class BrandInfo(
    val name: String,
    val region: String,
    val country: String,
    val flagshipModels: List<String>,
    val hasDetailedSpecs: Boolean = true
)

data class VehicleSpecTemplate(
    val id: String,
    val country: String,
    val region: String,
    val brand: String,
    val model: String,
    val category: VehicleCategory,
    val yearFrom: Int,
    val yearTo: Int,
    val generation: String,
    val trimVersion: String,
    val engineCode: String,
    val displacement: String,
    val fuelType: String,
    val transmission: String,
    val drivetrain: String,
    val oilViscosity: String,
    val oilSpec: String,
    val oilCapacity: String,
    val oilFilterRef: String,
    val transFluidSpec: String,
    val transLevelMethod: String,
    val coolantSpec: String,
    val brakeFluidSpec: String,
    val sparkPlugNote: String,
    val batterySpec: String,
    val versionDifferences: String,
    val dataCoverageNote: String
)

data class Obd2CodeSpec(
    val code: String,
    val system: String,
    val title: String,
    val beginnerMeaning: String,
    val proMeaning: String,
    val severity: String,
    val possibleCauses: List<String>,
    val relatedSensors: List<String>,
    val suspectParts: List<String>,
    val componentLocation: String,
    val wiringPathSummary: String,
    val confirmationTests: List<String>,
    val technicalValues: String,
    val repairProcedure: List<String>,
    val compatibleParts: List<String>,
    val safetyWarning: String? = null
)

data class SensorPinSpec(
    val pinNumber: String,
    val functionName: String,
    val expectedReading: String,
    val wireColorNote: String
)

data class SensorPartSpec(
    val id: String,
    val name: String,
    val shortCode: String,
    val category: String,
    val functionBeginner: String,
    val functionPro: String,
    val typicalLocation: String,
    val connectorType: String,
    val pinCount: Int,
    val pins: List<SensorPinSpec>,
    val powerSupply: String,
    val groundSpec: String,
    val signalType: String,
    val testProcedure: List<String>,
    val toolsRequired: List<String>,
    val removalSteps: List<String>,
    val installationSteps: List<String>,
    val oemReferenceNote: String,
    val alternativeBrands: List<String>,
    val compatibilityNote: String
)

data class WiringNode(
    val id: String,
    val label: String,
    val type: String, // BATTERY, FUSE, RELAY, ECU, SENSOR, GROUND
    val xFraction: Float,
    val yFraction: Float,
    val pinInfo: String
)

data class WiringEdge(
    val fromId: String,
    val toId: String,
    val circuitName: String,
    val colorNote: String,
    val voltageNote: String
)

data class WiringCircuitSpec(
    val id: String,
    val title: String,
    val category: String,
    val documentedLevel: String,
    val nodes: List<WiringNode>,
    val edges: List<WiringEdge>,
    val diagnosticTip: String,
    val safetyWarning: String? = null
)

data class ExplodedPartCallout(
    val number: Int,
    val name: String,
    val xFraction: Float,
    val yFraction: Float,
    val referenceCode: String,
    val functionDesc: String,
    val wearSymptoms: String,
    val repairSteps: List<String>,
    val torqueOrToolNote: String
)

data class ExplodedSystemSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val callouts: List<ExplodedPartCallout>
)

data class MultimeterTestGuide(
    val id: String,
    val title: String,
    val category: String,
    val dialFunction: String,
    val redProbe: String,
    val blackProbe: String,
    val expectedValue: String,
    val beginnerSteps: List<String>,
    val dangerWarning: String,
    val simVoltageOrValue: String,
    val simUnit: String,
    val simStatusOk: Boolean
)

data class OscilloscopeWaveformSpec(
    val id: String,
    val title: String,
    val targetComponent: String,
    val timebase: String,
    val voltageScale: String,
    val triggerSetup: String,
    val normalSignature: String,
    val faultIndicators: String,
    val waveformPoints: List<Float>
)

data class ToolGuideItem(
    val id: String,
    val name: String,
    val category: String,
    val typicalSizes: String,
    val whenUsed: String,
    val howToUseBeginner: String,
    val safetyNote: String
)

data class ElSalvadorSupplier(
    val id: String,
    val name: String,
    val department: String,
    val city: String,
    val addressSummary: String,
    val phone: String,
    val websiteUrl: String,
    val specialties: List<String>,
    val gradesOffered: List<String>,
    val verificationNote: String
)

data class PartCatalogItem(
    val id: String,
    val name: String,
    val category: String,
    val compatibilityExample: String,
    val oemBrandNote: String,
    val equivalentBrands: String,
    val alternativeBrands: String,
    val warrantyTypical: String,
    val referencePriceRangeUsd: String,
    val supplierIds: List<String>
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AcademyLesson(
    val id: String,
    val level: String, // Principiante, Intermedio, Profesional
    val title: String,
    val durationMinutes: Int,
    val objectives: List<String>,
    val contentBeginner: String,
    val contentPro: String,
    val practicalExercise: String,
    val quiz: QuizQuestion
)

data class VideoTutorialItem(
    val id: String,
    val title: String,
    val channel: String,
    val language: String,
    val duration: String,
    val description: String,
    val toolsNeeded: List<String>,
    val vehicleTag: String,
    val brandTag: String,
    val yearTag: String,
    val engineTag: String,
    val obdTag: String,
    val repairType: String,
    val difficulty: String,
    val externalUrl: String,
    val spanishNotes: String
)

data class SafetyProtocolItem(
    val id: String,
    val systemName: String,
    val severity: String,
    val risks: String,
    val mandatoryPrecautions: List<String>,
    val neverDo: String,
    val whenCallPro: String
)

data class SymptomTree(
    val id: String,
    val symptomTitle: String,
    val iconHint: String,
    val clarifyingQuestions: List<String>,
    val orderedChecks: List<String>,
    val criticalRule: String
)
