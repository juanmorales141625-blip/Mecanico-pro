package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.ai.AiChatMessage
import com.example.data.catalog.DiagnosticCatalogData
import com.example.data.hardware.ObdHardwareManager
import com.example.data.hardware.PairedBtDeviceInfo
import com.example.data.hardware.UsbDeviceInfo
import com.example.data.local.VehicleProfileEntity
import com.example.data.model.ExperienceMode
import com.example.data.model.Obd2CodeSpec
import com.example.data.model.SymptomTree
import com.example.ui.HardwareUiState
import com.example.ui.components.ActiveVehicleBanner
import com.example.ui.components.SafetyWarningBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

@Composable
fun DiagnosticsScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    activeVehicle: VehicleProfileEntity?,
    experienceMode: ExperienceMode,
    manualEvaluations: List<DiagnosticCatalogData.MeasurementEvaluation>,
    aiMessages: List<AiChatMessage>,
    aiLoading: Boolean,
    aiOfflineNotice: String,
    hardwareState: HardwareUiState,
    pairedBtDevices: List<PairedBtDeviceInfo>,
    usbDevices: List<UsbDeviceInfo>,
    onOpenGarage: () -> Unit,
    onEvaluateManual: (DiagnosticCatalogData.ManualMeasurementInput) -> Unit,
    onCacheObdReport: (Obd2CodeSpec) -> Unit,
    onSendAiMessage: (String, Uri?) -> Unit,
    onRefreshBt: () -> Unit,
    onRefreshUsb: () -> Unit,
    onConnectBt: (String) -> Unit,
    onConnectWifi: (String, Int) -> Unit
) {
    val tabs = listOf("A. Código OBD2", "B. Lectura Manual", "C. Síntomas", "Mecánico AI", "Equipos OBD2")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { onSelectTab(idx) },
                    text = { Text(title) },
                    modifier = Modifier.testTag("diag_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> Obd2DiagnosticTab(activeVehicle, experienceMode, onOpenGarage, onCacheObdReport)
            1 -> ManualReadingsTab(activeVehicle, manualEvaluations, onOpenGarage, onEvaluateManual)
            2 -> SymptomTriageTab(activeVehicle, onOpenGarage, onSendAiMessage) { onSelectTab(3) }
            3 -> MecanicoAiTab(activeVehicle, aiMessages, aiLoading, aiOfflineNotice, onSendAiMessage)
            4 -> EquipmentHubTab(hardwareState, pairedBtDevices, usbDevices, onRefreshBt, onRefreshUsb, onConnectBt, onConnectWifi)
        }
    }
}

@Composable
private fun Obd2DiagnosticTab(
    activeVehicle: VehicleProfileEntity?,
    experienceMode: ExperienceMode,
    onOpenGarage: () -> Unit,
    onCacheObdReport: (Obd2CodeSpec) -> Unit
) {
    var codeQuery by remember { mutableStateOf("") }
    var selectedCode by remember { mutableStateOf<Obd2CodeSpec?>(DiagnosticCatalogData.obd2Codes.first()) }

    val filteredCodes = remember(codeQuery) {
        if (codeQuery.isBlank()) DiagnosticCatalogData.obd2Codes
        else DiagnosticCatalogData.obd2Codes.filter {
            it.code.contains(codeQuery, true) ||
                it.title.contains(codeQuery, true) ||
                it.system.contains(codeQuery, true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ActiveVehicleBanner(activeVehicle = activeVehicle, onSelectClick = onOpenGarage)
        }
        item {
            SectionHeader(
                title = "A. Diagnóstico por Código OBD2",
                subtitle = "Comprueba sensores y circuitos antes de reemplazar piezas"
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = codeQuery,
                onValueChange = { codeQuery = it.uppercase() },
                label = { Text("Escribe código OBD2 (ej. P0300, P0171, P0335, U0100)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("obd_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filteredCodes.forEach { item ->
                    FilterChip(
                        selected = selectedCode?.code == item.code,
                        onClick = {
                            selectedCode = item
                            onCacheObdReport(item)
                        },
                        label = { Text(item.code, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }

        if (filteredCodes.isEmpty() && codeQuery.isNotBlank()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Código $codeQuery no está precargado en el catálogo base", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "No inventaremos datos específicos de fabricante. Verifica si es código estándar P0/P2/U0, revisa alimentación/masa de los módulos involucrados y consulta en Mecánico AI para guía general de comprobación.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        selectedCode?.let { spec ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${spec.code} — ${spec.system}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            StatusPill("Guardado offline", MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.tertiaryContainer)
                        }
                        Text(spec.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (experienceMode == ExperienceMode.BEGINNER) spec.beginnerMeaning else spec.proMeaning,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        StatusPill(spec.severity, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.errorContainer)

                        spec.safetyWarning?.let { warn ->
                            SafetyWarningBanner(title = "Advertencia de seguridad", message = warn)
                        }

                        Text("Causas posibles (de más probable a menos probable):", style = MaterialTheme.typography.titleSmall)
                        spec.possibleCauses.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }

                        Text("Sensores relacionados: ${spec.relatedSensors.joinToString(", ")}", style = MaterialTheme.typography.labelLarge)
                        Text("Piezas sospechosas: ${spec.suspectParts.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                        Text("Ubicación típica: ${spec.componentLocation}", style = MaterialTheme.typography.bodySmall)
                        Text("Ruta eléctrica documentada: ${spec.wiringPathSummary}", style = MaterialTheme.typography.bodySmall)

                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Pruebas obligatorias para confirmar antes de cambiar piezas:", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                                spec.confirmationTests.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Valores técnicos de referencia:", style = MaterialTheme.typography.labelLarge)
                                Text(spec.technicalValues, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Text("Procedimiento de reparación:", style = MaterialTheme.typography.titleSmall)
                        spec.repairProcedure.forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Repuestos compatibles sugeridos: ${spec.compatibleParts.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualReadingsTab(
    activeVehicle: VehicleProfileEntity?,
    evaluations: List<DiagnosticCatalogData.MeasurementEvaluation>,
    onOpenGarage: () -> Unit,
    onEvaluateManual: (DiagnosticCatalogData.ManualMeasurementInput) -> Unit
) {
    var batRest by remember { mutableStateOf("12.5") }
    var batCrank by remember { mutableStateOf("10.4") }
    var altLoad by remember { mutableStateOf("14.1") }
    var ref5v by remember { mutableStateOf("5.01") }
    var gndMv by remember { mutableStateOf("45") }
    var parasiticMa by remember { mutableStateOf("35") }
    var fuelPsi by remember { mutableStateOf("48") }
    var ectC by remember { mutableStateOf("90") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ActiveVehicleBanner(activeVehicle, onOpenGarage) }
        item {
            SectionHeader(
                title = "B. Lectura Manual con Instrumentos",
                subtitle = "Introduce mediciones reales de multímetro, manómetro o escáner para compararlas con especificaciones"
            )
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = batRest, onValueChange = { batRest = it }, label = { Text("Batería reposo (V)") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = batCrank, onValueChange = { batCrank = it }, label = { Text("Arranque (V)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = altLoad, onValueChange = { altLoad = it }, label = { Text("Alternador (V)") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = ref5v, onValueChange = { ref5v = it }, label = { Text("Ref. 5V sensores (V)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = gndMv, onValueChange = { gndMv = it }, label = { Text("Caída masa (mV)") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = parasiticMa, onValueChange = { parasiticMa = it }, label = { Text("Consumo reposo (mA)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = fuelPsi, onValueChange = { fuelPsi = it }, label = { Text("Presión comb. (PSI)") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = ectC, onValueChange = { ectC = it }, label = { Text("Temp. ECT (°C)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Button(
                        onClick = {
                            onEvaluateManual(
                                DiagnosticCatalogData.ManualMeasurementInput(
                                    batteryRestV = batRest.toDoubleOrNull(),
                                    batteryCrankV = batCrank.toDoubleOrNull(),
                                    alternatorLoadV = altLoad.toDoubleOrNull(),
                                    ref5v = ref5v.toDoubleOrNull(),
                                    groundDropMv = gndMv.toDoubleOrNull(),
                                    parasiticMa = parasiticMa.toDoubleOrNull(),
                                    fuelPressurePsi = fuelPsi.toDoubleOrNull(),
                                    ectTempC = ectC.toDoubleOrNull()
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("evaluate_manual_button")
                    ) {
                        Text("Comparar mediciones con especificaciones")
                    }
                }
            }
        }

        items(evaluations) { eval ->
            val (color, bg) = when (eval.status) {
                "OK" -> MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.tertiaryContainer
                "ADVERTENCIA" -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.errorContainer
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, color.copy(alpha = 0.5f))) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(eval.parameter, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        StatusPill("${eval.status}: ${eval.measured}", color, bg)
                    }
                    Text("Especificación: ${eval.specRange}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(eval.recommendation, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun SymptomTriageTab(
    activeVehicle: VehicleProfileEntity?,
    onOpenGarage: () -> Unit,
    onAskAiForSymptom: (String, Uri?) -> Unit,
    onJumpToAiTab: () -> Unit
) {
    var selectedSymptom by remember { mutableStateOf<SymptomTree>(DiagnosticCatalogData.symptomTrees.first()) }
    var userNote by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ActiveVehicleBanner(activeVehicle, onOpenGarage) }
        item {
            SectionHeader(
                title = "C. Mi carro presenta este problema",
                subtitle = "Describe el síntoma real. Nunca cambiaremos piezas sin comprobar antes"
            )
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DiagnosticCatalogData.symptomTrees.forEach { tree ->
                    FilterChip(
                        selected = selectedSymptom.id == tree.id,
                        onClick = { selectedSymptom = tree },
                        label = { Text(tree.symptomTitle) }
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(selectedSymptom.symptomTitle, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Preguntas de diagnóstico inicial:", style = MaterialTheme.typography.titleSmall)
                    selectedSymptom.clarifyingQuestions.forEach { q ->
                        Text("? $q", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Orden de comprobación técnica:", style = MaterialTheme.typography.titleSmall)
                    selectedSymptom.orderedChecks.forEach { step ->
                        Text(step, style = MaterialTheme.typography.bodySmall)
                    }
                    SafetyWarningBanner("Regla contra cambios por suposición", selectedSymptom.criticalRule)

                    OutlinedTextField(
                        value = userNote,
                        onValueChange = { userNote = it },
                        label = { Text("Describe qué observaste (ej. solo hace clic, en caliente...)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val msg = "Síntoma: ${selectedSymptom.symptomTitle}. Detalles: ${userNote.ifBlank { "Quiero iniciar el paso 1 guiado" }}"
                            onAskAiForSymptom(msg, null)
                            onJumpToAiTab()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continuar diagnóstico guiado en Mecánico AI")
                    }
                }
            }
        }
    }
}

@Composable
private fun MecanicoAiTab(
    activeVehicle: VehicleProfileEntity?,
    messages: List<AiChatMessage>,
    isLoading: Boolean,
    offlineNotice: String,
    onSendMessage: (String, Uri?) -> Unit
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf<Uri?>(null) }
    var isListening by remember { mutableStateOf(false) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale("es", "SV")
            }
        }
        instance
    }
    DisposableEffect(Unit) {
        onDispose { tts.shutdown() }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) attachedUri = uri }
    )

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bmp ->
            if (bmp != null) {
                val file = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bmp.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, out)
                }
                attachedUri = Uri.fromFile(file)
            }
        }
    )

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> if (granted) cameraPreviewLauncher.launch(null) }
    )

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted && SpeechRecognizer.isRecognitionAvailable(context)) {
                isListening = true
                val sr = SpeechRecognizer.createSpeechRecognizer(context)
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-SV")
                }
                sr.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() { isListening = false }
                    override fun onError(error: Int) { isListening = false; sr.destroy() }
                    override fun onResults(results: Bundle?) {
                        val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!spoken.isNullOrBlank()) inputText = spoken
                        isListening = false
                        sr.destroy()
                    }
                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                sr.startListening(intent)
            }
        }
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Explicit notice required when Firebase is declined
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = offlineNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val bg = if (msg.isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = bg),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (msg.isUser) "Tú" else "Mecánico AI (${activeVehicle?.brand ?: "Multimarca"})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (msg.isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary
                            )
                            if (!msg.isUser) {
                                IconButton(
                                    onClick = { tts.speak(msg.text, TextToSpeech.QUEUE_FLUSH, null, msg.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Escuchar respuesta en voz", tint = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                        msg.attachedImageUri?.let { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = "Foto del componente",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(10.dp))
                            )
                        }
                        Text(msg.text, style = MaterialTheme.typography.bodySmall)
                        msg.stepConfirmationPrompt?.let { prompt ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { onSendMessage("Ya lo verifiqué, ¿cuál es el siguiente paso?", null) }
                            ) {
                                Text(
                                    text = "Confirmación progresiva: $prompt",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
            if (isLoading) {
                item { CircularProgressIndicator(modifier = Modifier.padding(8.dp)) }
            }
        }

        // Quick progressive prompts
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("¿Dónde está el sensor CKP?", "¿Qué llave necesito?", "Ya lo desmonté", "Tengo código P0171").forEach { quick ->
                FilterChip(
                    selected = false,
                    onClick = { onSendMessage(quick, null) },
                    label = { Text(quick) }
                )
            }
        }

        attachedUri?.let { uri ->
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(model = uri, contentDescription = "Adjunto", modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Imagen lista para analizar", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { attachedUri = null }) { Text("Quitar") }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = "Adjuntar foto de galería")
            }
            IconButton(onClick = {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                if (granted) cameraPreviewLauncher.launch(null) else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }) {
                Icon(Icons.Filled.CameraAlt, contentDescription = "Tomar foto con cámara")
            }
            IconButton(onClick = {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }) {
                Icon(
                    Icons.Filled.Mic,
                    contentDescription = "Dictar por voz",
                    tint = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Pregunta o describe la falla...") },
                modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
                singleLine = true
            )
            IconButton(
                onClick = {
                    onSendMessage(inputText, attachedUri)
                    inputText = ""
                    attachedUri = null
                },
                modifier = Modifier.testTag("ai_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun EquipmentHubTab(
    hardwareState: HardwareUiState,
    pairedBtDevices: List<PairedBtDeviceInfo>,
    usbDevices: List<UsbDeviceInfo>,
    onRefreshBt: () -> Unit,
    onRefreshUsb: () -> Unit,
    onConnectBt: (String) -> Unit,
    onConnectWifi: (String, Int) -> Unit
) {
    val context = LocalContext.current
    var wifiHost by remember { mutableStateOf("192.168.0.10") }
    var wifiPort by remember { mutableStateOf("35000") }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { onRefreshBt() }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Conexión Real de Equipos e Instrumentos",
                subtitle = "Sin simulaciones falsas: solo muestra dispositivos físicamente detectados o conectados"
            )
        }

        // Honest live status
        item {
            when (hardwareState) {
                is HardwareUiState.Idle -> StatusPill("Estado: Ningún escáner conectado actualmente (Modo Manual activo)", MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
                is HardwareUiState.Connecting -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Intentando comunicación real con ELM327...", style = MaterialTheme.typography.bodySmall)
                }
                is HardwareUiState.Result -> {
                    val r = hardwareState.data
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (r.isConnected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (r.isConnected) "Conectado: ${r.transportLabel}" else "Sin respuesta: ${r.transportLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (r.isConnected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                            )
                            r.errorDetail?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                            if (r.isConnected) {
                                Text("Voltaje OBD2: ${r.parsedVoltage ?: "N/D"} | RPM: ${r.parsedRpm ?: "N/D"} | ECT: ${r.parsedEct ?: "N/D"}", style = MaterialTheme.typography.labelMedium)
                                Text("Códigos DTC leídos: ${if (r.parsedDtcs.isEmpty()) "Ninguno" else r.parsedDtcs.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                                Text(r.rawResponse, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Bluetooth OBD2
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bluetooth, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Escáner OBD2 Bluetooth (ELM327 SPP)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val hasConnect = ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
                            if (hasConnect) onRefreshBt()
                            else btPermissionLauncher.launch(arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN))
                        } else {
                            onRefreshBt()
                        }
                    }) {
                        Text("Buscar dispositivos Bluetooth emparejados")
                    }
                    if (pairedBtDevices.isEmpty()) {
                        Text("No hay dispositivos Bluetooth emparejados detectados o falta permiso.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        pairedBtDevices.forEach { dev ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dev.name, style = MaterialTheme.typography.bodyMedium)
                                    Text(dev.address, style = MaterialTheme.typography.labelSmall)
                                }
                                Button(onClick = { onConnectBt(dev.address) }) { Text("Conectar") }
                            }
                        }
                    }
                }
            }
        }

        // Wi-Fi OBD2
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Wifi, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Escáner OBD2 Wi-Fi (TCP)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = wifiHost, onValueChange = { wifiHost = it }, label = { Text("IP Host") }, modifier = Modifier.weight(2f), singleLine = true)
                        OutlinedTextField(value = wifiPort, onValueChange = { wifiPort = it.filter(Char::isDigit) }, label = { Text("Puerto") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Button(onClick = { onConnectWifi(wifiHost.trim(), wifiPort.toIntOrNull() ?: 35000) }) {
                        Text("Probar conexión Wi-Fi ELM327")
                    }
                }
            }
        }

        // USB OTG Scanner
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Usb, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Puerto USB OTG (Adaptadores OBD2, Endoscopios, Osciloscopios)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onRefreshUsb) { Text("Escanear puerto USB OTG") }
                    if (usbDevices.isEmpty()) {
                        Text("Ningún dispositivo USB OTG conectado físicamente.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        usbDevices.forEach { u ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${u.productName} (VID:${u.vendorId} PID:${u.productId}) — ${u.categoryHint}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Lista oficial de equipos compatibles y requisitos", style = MaterialTheme.typography.titleMedium)
        }
        items(ObdHardwareManager.compatibleDevicesDirectory) { eq ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(eq.category, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text("Modelos sugeridos: ${eq.modelsExamples}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Interfaz: ${eq.protocolOrInterface}", style = MaterialTheme.typography.labelMedium)
                    Text("Requisitos: ${eq.requirements}", style = MaterialTheme.typography.bodySmall)
                    Text("Advertencia: ${eq.warningNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
