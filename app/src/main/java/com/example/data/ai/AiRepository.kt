package com.example.data.ai

import android.net.Uri
import com.example.data.catalog.DiagnosticCatalogData
import com.example.data.catalog.TechnicalLibraryData
import com.example.data.catalog.VehicleCatalogData
import com.example.data.local.VehicleProfileEntity
import com.example.data.model.ExperienceMode

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val attachedImageUri: Uri? = null,
    val stepConfirmationPrompt: String? = null,
    val isOfflineFallbackNotice: Boolean = false
)

interface AutomotiveAiRepository {
    val isCloudGeminiConnected: Boolean
    val statusNotice: String

    suspend fun sendDiagnosticTurn(
        userPrompt: String,
        activeVehicle: VehicleProfileEntity?,
        experienceMode: ExperienceMode,
        history: List<AiChatMessage>,
        attachedImageUri: Uri?
    ): AiChatMessage
}

/**
 * Implementación modular local / offline de Mecánico AI.
 * Cumple la arquitectura libre sin claves API incrustadas y se activa cuando Firebase AI Logic
 * no está habilitado. Puede conectarse en el futuro a Firebase AI Logic o modelos locales (LLM)
 * sin cambiar la capa de interfaz.
 */
class OfflineAutomotiveAiRepository : AutomotiveAiRepository {
    override val isCloudGeminiConnected: Boolean = false
    override val statusNotice: String =
        "Modo Local Offline (Firebase no habilitado): Las funciones de IA en la nube (Gemini) requieren habilitar Firebase. Actualmente estás usando el motor técnico local de Mecánico Pro AI con respuestas verificadas y ejemplos guiados."

    override suspend fun sendDiagnosticTurn(
        userPrompt: String,
        activeVehicle: VehicleProfileEntity?,
        experienceMode: ExperienceMode,
        history: List<AiChatMessage>,
        attachedImageUri: Uri?
    ): AiChatMessage {
        val q = userPrompt.trim()
        val lower = q.lowercase()
        val vehicleLabel = activeVehicle?.let {
            "${it.brand} ${it.model} ${it.year} (${it.engineDisplacement} ${it.engineCode})"
        } ?: "Vehículo no seleccionado (recomendado elegir tu vehículo en Mi Taller)"

        val template = activeVehicle?.let { v ->
            VehicleCatalogData.detailedTemplates.firstOrNull {
                it.brand.equals(v.brand, true) && v.model.contains(it.model, true)
            }
        }

        // Check if continuing a step confirmation
        val lastBot = history.lastOrNull { !it.isUser }
        val isConfirmation = lower.contains("ya") || lower.contains("listo") ||
            lower.contains("desmont") || lower.contains("medí") || lower.contains("hice") ||
            lower.contains("confirm")

        val responseBuilder = StringBuilder()
        responseBuilder.appendLine("[Respuesta de Motor Técnico Local — Requiere Firebase para Gemini en la nube]")
        responseBuilder.appendLine("Vehículo en contexto: $vehicleLabel")
        responseBuilder.appendLine()

        if (attachedImageUri != null) {
            responseBuilder.appendLine("Imagen adjunta detectada: El análisis visual por cámara con IA generativa en la nube requiere habilitar Firebase AI Logic. Mientras tanto, verifica visualmente en la pieza:")
            responseBuilder.appendLine("• Busca grietas en mangueras/conectores, sulfatación verde/blanca en pines o fugas de aceite.")
            responseBuilder.appendLine("• Cuenta el número de pines del conector (2 = inductivo/termistor, 3 = Hall/MAP, 4-5 = MAF/O2/COP) y compáralo en la sección Sensores.")
            responseBuilder.appendLine()
        }

        // Match OBD2 code in prompt
        val obdRegex = Regex("\\b[pbcuvPBCUV][0-9]{4}\\b")
        val matchedCode = obdRegex.find(q)?.value?.uppercase()
        val obdSpec = matchedCode?.let { code ->
            DiagnosticCatalogData.obd2Codes.firstOrNull { it.code.equals(code, true) }
        }

        // Match sensor keyword
        val matchedSensor = TechnicalLibraryData.sensorsAndParts.firstOrNull { s ->
            lower.contains(s.shortCode.lowercase()) ||
                lower.contains(s.name.lowercase()) ||
                (s.id == "ckp" && (lower.contains("cigüeñal") || lower.contains("ciguenal"))) ||
                (s.id == "cmp" && (lower.contains("levas") || lower.contains("árbol"))) ||
                (s.id == "ect" && (lower.contains("temperatura") || lower.contains("refrigerante"))) ||
                (s.id == "o2_afr" && (lower.contains("oxígeno") || lower.contains("oxigeno") || lower.contains("lambda")))
        }

        var nextConfirmation: String? = null

        when {
            obdSpec != null -> {
                responseBuilder.appendLine("Código ${obdSpec.code} — ${obdSpec.title} (${obdSpec.system}):")
                responseBuilder.appendLine(if (experienceMode == ExperienceMode.BEGINNER) obdSpec.beginnerMeaning else obdSpec.proMeaning)
                responseBuilder.appendLine()
                responseBuilder.appendLine("Regla de oro: NO cambies piezas por suposición. Realiza estas pruebas primero:")
                obdSpec.confirmationTests.forEach { responseBuilder.appendLine("• $it") }
                responseBuilder.appendLine()
                responseBuilder.appendLine("Valores esperados: ${obdSpec.technicalValues}")
                nextConfirmation = "Confirma cuando hayas completado la primera prueba o dime qué voltaje/lectura obtuviste."
            }

            matchedSensor != null && (lower.contains("llave") || lower.contains("herramienta") || lower.contains("dado")) -> {
                responseBuilder.appendLine("Herramientas documentadas para ${matchedSensor.name}:")
                matchedSensor.toolsRequired.forEach { responseBuilder.appendLine("• $it") }
                responseBuilder.appendLine()
                responseBuilder.appendLine("Nota de precisión: Si la medida de tornillo exacta varía por subversión de año/motor, verifica visualmente antes de forzar el dado (usa siempre dado de 6 puntas).")
                nextConfirmation = "Avísame cuando hayas desconectado el arnés o desmontado la pieza para guiarte en la comprobación."
            }

            matchedSensor != null && isConfirmation && (lower.contains("desmont") || lower.contains("saqué") || lower.contains("listo")) -> {
                responseBuilder.appendLine("Excelente, ahora comprobaremos ${matchedSensor.name} antes de comprar nada:")
                matchedSensor.testProcedure.forEachIndexed { idx, step ->
                    responseBuilder.appendLine("${idx + 1}. $step")
                }
                responseBuilder.appendLine()
                responseBuilder.appendLine("Para instalar el repuesto correcto (${matchedSensor.alternativeBrands.joinToString("/")}):")
                matchedSensor.installationSteps.forEach { responseBuilder.appendLine("• $it") }
                nextConfirmation = "¿Qué valor te marcó el multímetro o ya quedó instalado?"
            }

            matchedSensor != null -> {
                responseBuilder.appendLine("${matchedSensor.name} (${matchedSensor.shortCode}):")
                responseBuilder.appendLine("Ubicación típica: ${matchedSensor.typicalLocation}")
                responseBuilder.appendLine("Conector: ${matchedSensor.connectorType}")
                responseBuilder.appendLine("Alimentación: ${matchedSensor.powerSupply} | Tierra: ${matchedSensor.groundSpec}")
                responseBuilder.appendLine()
                if (experienceMode == ExperienceMode.BEGINNER) {
                    responseBuilder.appendLine("Explicación sencilla: ${matchedSensor.functionBeginner}")
                } else {
                    responseBuilder.appendLine("Detalle técnico: ${matchedSensor.functionPro}")
                }
                responseBuilder.appendLine()
                responseBuilder.appendLine("Paso 1 recomendado: Localiza el conector y revisa que no haya cables rotos ni aceite antes de desmontar.")
                nextConfirmation = "¿Ya ubicaste el ${matchedSensor.shortCode} en tu $vehicleLabel o necesitas saber qué herramienta usar?"
            }

            lower.contains("aceite") || lower.contains("mantenimiento") || lower.contains("transmisi") -> {
                if (template != null) {
                    responseBuilder.appendLine("Especificaciones documentadas para ${template.brand} ${template.model} (${template.engineCode}):")
                    responseBuilder.appendLine("• Aceite de motor: ${template.oilViscosity} (${template.oilSpec})")
                    responseBuilder.appendLine("• Capacidad: ${template.oilCapacity} | Filtro ref: ${template.oilFilterRef}")
                    responseBuilder.appendLine("• Fluido de transmisión: ${template.transFluidSpec}")
                    responseBuilder.appendLine("• Método de nivel: ${template.transLevelMethod}")
                } else {
                    responseBuilder.appendLine("Regla de mantenimiento seguro:")
                    responseBuilder.appendLine("• Nunca uses un aceite 'universal' sin confirmar viscosidad (0W-20, 5W-30, etc.) y norma (API SP, ACEA C2/C3, VW 508).")
                    responseBuilder.appendLine("• En cajas CVT o DCT es obligatorio usar el fluido OEM exacto (ej. Toyota CVT FE, Honda HCF-2, Nissan NS-3).")
                }
                nextConfirmation = "¿Deseas registrar este cambio en el Historial del Vehículo cuando termines?"
            }

            lower.contains("no enciende") || lower.contains("arranca") || lower.contains("tiembla") || lower.contains("calienta") -> {
                val tree = DiagnosticCatalogData.symptomTrees.firstOrNull {
                    (lower.contains("enciende") || lower.contains("arranca")) && it.id == "no_start" ||
                        lower.contains("tiembla") && it.id == "rough_idle" ||
                        lower.contains("calienta") && it.id == "overheating"
                } ?: DiagnosticCatalogData.symptomTrees.first()
                responseBuilder.appendLine("Protocolo guiado para '${tree.symptomTitle}':")
                responseBuilder.appendLine("Preguntas clave para acotar la falla:")
                tree.clarifyingQuestions.forEach { responseBuilder.appendLine("? $it") }
                responseBuilder.appendLine()
                responseBuilder.appendLine("Orden de comprobación sin adivinar:")
                tree.orderedChecks.forEach { responseBuilder.appendLine(it) }
                responseBuilder.appendLine()
                responseBuilder.appendLine("Advertencia: ${tree.criticalRule}")
                nextConfirmation = "Respóndeme las preguntas anteriores para darte el siguiente paso exacto."
            }

            isConfirmation && lastBot != null -> {
                responseBuilder.appendLine("Perfecto, avanzamos al siguiente paso de verificación en tu $vehicleLabel:")
                responseBuilder.appendLine("1. Verifica en modo Voltaje DC que la alimentación (+B o 5V) y la masa (<0.05V de caída) lleguen firmes al conector.")
                responseBuilder.appendLine("2. Si tienes lectura del multímetro o código OBD2, escríbeme el número exacto (ej. '11.8V' o 'P0171') para interpretarlo.")
                nextConfirmation = "Dime qué medición obtuviste en pantalla."
            }

            else -> {
                responseBuilder.appendLine("Puedo guiarte paso a paso en tu $vehicleLabel con:")
                responseBuilder.appendLine("• Códigos OBD2 exactos (ej. 'Tengo código P0300' o 'P0171').")
                responseBuilder.appendLine("• Ubicación, pines y pruebas de sensores (ej. '¿Dónde está el sensor CKP?').")
                responseBuilder.appendLine("• Herramientas necesarias y pasos de desmontaje/instalación.")
                responseBuilder.appendLine("• Síntomas reales ('No enciende', 'Tiembla', 'Se calienta').")
                responseBuilder.appendLine("• Aceite y fluido de transmisión exactos.")
                nextConfirmation = "¿Cuál es el síntoma, sensor o código OBD2 que quieres revisar ahora?"
            }
        }

        return AiChatMessage(
            id = "ai_${System.currentTimeMillis()}",
            isUser = false,
            text = responseBuilder.toString().trim(),
            stepConfirmationPrompt = nextConfirmation,
            isOfflineFallbackNotice = true
        )
    }
}
