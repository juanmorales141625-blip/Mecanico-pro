package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiChatMessage
import com.example.data.ai.AutomotiveAiRepository
import com.example.data.ai.OfflineAutomotiveAiRepository
import com.example.data.catalog.DiagnosticCatalogData
import com.example.data.catalog.VehicleCatalogData
import com.example.data.hardware.ObdConnectionResult
import com.example.data.hardware.ObdHardwareManager
import com.example.data.hardware.PairedBtDeviceInfo
import com.example.data.hardware.UsbDeviceInfo
import com.example.data.local.AcademyProgressEntity
import com.example.data.local.CachedDiagnosticEntity
import com.example.data.local.CustomCatalogVehicleEntity
import com.example.data.local.MecanicoDatabase
import com.example.data.local.RepairHistoryEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.VehicleProfileEntity
import com.example.data.model.ExperienceMode
import com.example.data.network.DecodedVinInfo
import com.example.data.network.VinDecoderClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface VinDecodeUiState {
    data object Idle : VinDecodeUiState
    data object Loading : VinDecodeUiState
    data class Success(val info: DecodedVinInfo) : VinDecodeUiState
    data class Error(val message: String) : VinDecodeUiState
}

sealed interface HardwareUiState {
    data object Idle : HardwareUiState
    data object Connecting : HardwareUiState
    data class Result(val data: ObdConnectionResult) : HardwareUiState
}

class MecanicoViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = MecanicoDatabase.getInstance(application).mecanicoDao()
    private val prefs = UserPreferencesRepository(application)
    val aiRepository: AutomotiveAiRepository = OfflineAutomotiveAiRepository()

    val experienceMode: StateFlow<ExperienceMode> = prefs.experienceMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExperienceMode.BEGINNER)

    val isDarkTheme: StateFlow<Boolean> = prefs.isDarkTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val currencyCode: StateFlow<String> = prefs.currencyCode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    val savedVehicles: StateFlow<List<VehicleProfileEntity>> = dao.observeVehicles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val repairHistory: StateFlow<List<RepairHistoryEntity>> = dao.observeAllRepairs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customCatalogVehicles: StateFlow<List<CustomCatalogVehicleEntity>> = dao.observeCustomCatalogVehicles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val academyProgress: StateFlow<List<AcademyProgressEntity>> = dao.observeAcademyProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cachedDiagnostics: StateFlow<List<CachedDiagnosticEntity>> = dao.observeCachedDiagnostics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _vinState = MutableStateFlow<VinDecodeUiState>(VinDecodeUiState.Idle)
    val vinState: StateFlow<VinDecodeUiState> = _vinState.asStateFlow()

    private val _hardwareState = MutableStateFlow<HardwareUiState>(HardwareUiState.Idle)
    val hardwareState: StateFlow<HardwareUiState> = _hardwareState.asStateFlow()

    private val _pairedBtDevices = MutableStateFlow<List<PairedBtDeviceInfo>>(emptyList())
    val pairedBtDevices: StateFlow<List<PairedBtDeviceInfo>> = _pairedBtDevices.asStateFlow()

    private val _usbDevices = MutableStateFlow<List<UsbDeviceInfo>>(emptyList())
    val usbDevices: StateFlow<List<UsbDeviceInfo>> = _usbDevices.asStateFlow()

    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(
        listOf(
            AiChatMessage(
                id = "welcome",
                isUser = false,
                text = "Bienvenido a Mecánico AI. Recuerdo tu vehículo seleccionado y te guío paso a paso sin cambiar piezas al azar.\n\nNota: Las funciones de IA en la nube (Gemini) requieren habilitar Firebase. Actualmente operas en Modo Local Offline con el motor técnico verificado.",
                stepConfirmationPrompt = "Prueba preguntar: '¿Dónde está el sensor CKP?', 'Tengo código P0300' o 'No enciende'.",
                isOfflineFallbackNotice = true
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _importedWaveformPoints = MutableStateFlow<List<Float>>(emptyList())
    val importedWaveformPoints: StateFlow<List<Float>> = _importedWaveformPoints.asStateFlow()

    private val _importedWaveformLabel = MutableStateFlow<String?>(null)
    val importedWaveformLabel: StateFlow<String?> = _importedWaveformLabel.asStateFlow()

    private val _manualEvaluations = MutableStateFlow<List<DiagnosticCatalogData.MeasurementEvaluation>>(emptyList())
    val manualEvaluations: StateFlow<List<DiagnosticCatalogData.MeasurementEvaluation>> = _manualEvaluations.asStateFlow()

    private val _selectedLibraryTab = MutableStateFlow(0)
    val selectedLibraryTab: StateFlow<Int> = _selectedLibraryTab.asStateFlow()

    private val _selectedDiagnosticTab = MutableStateFlow(0)
    val selectedDiagnosticTab: StateFlow<Int> = _selectedDiagnosticTab.asStateFlow()

    fun setLibraryTab(index: Int) {
        _selectedLibraryTab.value = index
    }

    fun setDiagnosticTab(index: Int) {
        _selectedDiagnosticTab.value = index
    }

    fun setExperienceMode(mode: ExperienceMode) {
        viewModelScope.launch { prefs.setExperienceMode(mode) }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { prefs.setDarkTheme(dark) }
    }

    fun setCurrencyCode(code: String) {
        viewModelScope.launch { prefs.setCurrencyCode(code) }
    }

    fun saveVehicle(vehicle: VehicleProfileEntity) {
        viewModelScope.launch {
            val id = dao.insertVehicle(vehicle.copy(isActive = true))
            dao.setActiveVehicle(id)
        }
    }

    fun activateVehicle(vehicleId: Long) {
        viewModelScope.launch { dao.setActiveVehicle(vehicleId) }
    }

    fun deleteVehicle(vehicleId: Long) {
        viewModelScope.launch { dao.deleteVehicle(vehicleId) }
    }

    fun addCustomCatalogVehicle(item: CustomCatalogVehicleEntity) {
        viewModelScope.launch { dao.insertCustomCatalogVehicle(item) }
    }

    fun saveRepairHistory(entry: RepairHistoryEntity) {
        viewModelScope.launch { dao.insertRepair(entry) }
    }

    fun deleteRepairHistory(repairId: Long) {
        viewModelScope.launch { dao.deleteRepair(repairId) }
    }

    fun saveAcademyQuizResult(lessonId: String, passed: Boolean, scorePercent: Int) {
        viewModelScope.launch {
            dao.saveAcademyProgress(
                AcademyProgressEntity(
                    lessonId = lessonId,
                    completed = passed,
                    scorePercent = scorePercent
                )
            )
        }
    }

    fun cacheDiagnosticReport(cacheKey: String, queryType: String, title: String, reportBody: String) {
        viewModelScope.launch {
            val active = savedVehicles.value.firstOrNull { it.isActive } ?: savedVehicles.value.firstOrNull()
            val vLabel = active?.let { "${it.brand} ${it.model} ${it.year}" } ?: "Multimarca"
            dao.saveCachedDiagnostic(
                CachedDiagnosticEntity(
                    cacheKey = cacheKey,
                    vehicleSummary = vLabel,
                    queryType = queryType,
                    title = title,
                    reportBody = reportBody
                )
            )
        }
    }

    fun decodeVin(vin: String) {
        viewModelScope.launch {
            _vinState.value = VinDecodeUiState.Loading
            try {
                val info = VinDecoderClient.decodeVin(vin)
                _vinState.value = VinDecodeUiState.Success(info)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _vinState.value = VinDecodeUiState.Error(e.localizedMessage ?: "Error al decodificar VIN")
            }
        }
    }

    fun evaluateManualMeasurements(input: DiagnosticCatalogData.ManualMeasurementInput) {
        val active = savedVehicles.value.firstOrNull { it.isActive } ?: savedVehicles.value.firstOrNull()
        val fuel = active?.fuelType ?: "Gasolina"
        val results = DiagnosticCatalogData.evaluateManualReadings(input, fuel)
        _manualEvaluations.value = results
        if (results.isNotEmpty()) {
            val summary = results.joinToString("\n") { "• ${it.parameter}: ${it.measured} -> ${it.status} (${it.recommendation})" }
            cacheDiagnosticReport(
                cacheKey = "manual_${System.currentTimeMillis()}",
                queryType = "Lectura Manual",
                title = "Evaluación eléctrica / mecánica (${results.size} parámetros)",
                reportBody = summary
            )
        }
    }

    fun sendAiMessage(prompt: String, imageUri: Uri? = null) {
        if (prompt.isBlank() && imageUri == null) return
        val effectivePrompt = prompt.ifBlank { "Analiza esta fotografía del componente automotriz." }
        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = effectivePrompt,
            attachedImageUri = imageUri
        )
        val updated = _aiMessages.value + userMsg
        _aiMessages.value = updated

        viewModelScope.launch {
            _aiLoading.value = true
            try {
                val active = savedVehicles.value.firstOrNull { it.isActive } ?: savedVehicles.value.firstOrNull()
                val reply = aiRepository.sendDiagnosticTurn(
                    userPrompt = effectivePrompt,
                    activeVehicle = active,
                    experienceMode = experienceMode.value,
                    history = updated,
                    attachedImageUri = imageUri
                )
                _aiMessages.value = _aiMessages.value + reply
            } catch (e: CancellationException) {
                throw e
            } finally {
                _aiLoading.value = false
            }
        }
    }

    fun refreshPairedBluetooth() {
        _pairedBtDevices.value = ObdHardwareManager.listPairedBluetoothDevices(getApplication())
    }

    fun refreshUsbDevices() {
        _usbDevices.value = ObdHardwareManager.scanUsbDevices(getApplication())
    }

    fun connectBluetoothObd(macAddress: String) {
        viewModelScope.launch {
            _hardwareState.value = HardwareUiState.Connecting
            val res = ObdHardwareManager.queryBluetoothElm327(getApplication(), macAddress)
            _hardwareState.value = HardwareUiState.Result(res)
        }
    }

    fun connectWifiObd(host: String, port: Int) {
        viewModelScope.launch {
            _hardwareState.value = HardwareUiState.Connecting
            val res = ObdHardwareManager.queryWifiElm327(host, port)
            _hardwareState.value = HardwareUiState.Result(res)
        }
    }

    fun importOscilloscopeCsv(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val content = getApplication<Application>().contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() } ?: ""
                val numbers = content
                    .split(',', ';', '\n', '\r', '\t', ' ')
                    .mapNotNull { it.trim().toFloatOrNull() }
                    .take(120)
                if (numbers.size >= 4) {
                    val min = numbers.minOrNull() ?: 0f
                    val max = numbers.maxOrNull() ?: 1f
                    val span = (max - min).takeIf { it > 0.0001f } ?: 1f
                    val normalized = numbers.map { (it - min) / span }
                    _importedWaveformPoints.value = normalized
                    _importedWaveformLabel.value = "Captura importada (${numbers.size} muestras)"
                } else {
                    _importedWaveformLabel.value = "Archivo sin suficientes valores numéricos (CSV/TXT)"
                }
            } catch (e: Exception) {
                _importedWaveformLabel.value = "Error leyendo captura: ${e.localizedMessage}"
            }
        }
    }

    fun clearImportedWaveform() {
        _importedWaveformPoints.value = emptyList()
        _importedWaveformLabel.value = null
    }

    fun buildRepairReportText(repair: RepairHistoryEntity): String {
        val df = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return buildString {
            appendLine("============================================")
            appendLine("INFORME DE REPARACIÓN — MECÁNICO PRO AI")
            appendLine("Plataforma Automotriz Gratuita Multimarca")
            appendLine("============================================")
            appendLine("Fecha: ${df.format(Date(repair.dateMillis))}")
            appendLine("Vehículo: ${repair.vehicleLabel}")
            appendLine("Kilometraje: ${repair.mileageKm} km")
            appendLine("Servicio / Falla: ${repair.title} (${repair.category})")
            if (repair.obdCodes.isNotBlank()) appendLine("Códigos OBD2: ${repair.obdCodes}")
            if (repair.measurements.isNotBlank()) appendLine("Mediciones registradas: ${repair.measurements}")
            if (repair.partsUsed.isNotBlank()) appendLine("Repuestos utilizados: ${repair.partsUsed}")
            if (repair.oilAndFluids.isNotBlank()) appendLine("Aceites y fluidos: ${repair.oilAndFluids}")
            appendLine("Costo registrado: ${repair.currencyCode} ${String.format(Locale.US, "%.2f", repair.costUsd)}")
            if (repair.nextMaintenanceKm != null || repair.nextMaintenanceNote.isNotBlank()) {
                appendLine("Próximo mantenimiento: ${repair.nextMaintenanceKm?.let { "$it km" } ?: ""} ${repair.nextMaintenanceNote}")
            }
            if (repair.notes.isNotBlank()) appendLine("Notas técnicas: ${repair.notes}")
            appendLine("============================================")
        }
    }

    fun findTemplateForVehicle(vehicle: VehicleProfileEntity?): com.example.data.model.VehicleSpecTemplate? {
        vehicle ?: return null
        return VehicleCatalogData.detailedTemplates.firstOrNull {
            it.brand.equals(vehicle.brand, true) && vehicle.model.contains(it.model, true)
        }
    }
}
