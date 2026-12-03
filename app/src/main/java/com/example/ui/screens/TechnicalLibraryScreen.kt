package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.TechnicalLibraryData
import com.example.data.local.VehicleProfileEntity
import com.example.data.model.ExperienceMode
import com.example.data.model.ExplodedPartCallout
import com.example.data.model.VehicleSpecTemplate
import com.example.data.model.WiringNode
import com.example.ui.components.SafetyWarningBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import kotlin.math.roundToInt

@Composable
fun TechnicalLibraryScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    activeVehicle: VehicleProfileEntity?,
    activeTemplate: VehicleSpecTemplate?,
    experienceMode: ExperienceMode,
    importedWaveform: List<Float>,
    importedWaveformLabel: String?,
    onImportOscCsv: (Uri) -> Unit,
    onClearOscCsv: () -> Unit
) {
    val tabs = listOf(
        "Sensores y Piezas",
        "Lab. Multímetro",
        "Osciloscopio",
        "Diagramas Eléctricos",
        "Piezas Explotadas",
        "Aceites y Mantenimiento",
        "Herramientas"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { onSelectTab(index) },
                    text = { Text(title) },
                    modifier = Modifier.testTag("lib_tab_$index")
                )
            }
        }

        when (selectedTab) {
            0 -> SensorsLibraryTab(experienceMode)
            1 -> MultimeterLabTab()
            2 -> OscilloscopeLabTab(importedWaveform, importedWaveformLabel, onImportOscCsv, onClearOscCsv)
            3 -> WiringDiagramsTab()
            4 -> ExplodedMechanicalTab()
            5 -> MaintenanceGuideTab(activeVehicle, activeTemplate)
            6 -> ToolsCatalogTab()
        }
    }
}

@Composable
private fun SensorsLibraryTab(experienceMode: ExperienceMode) {
    var query by remember { mutableStateOf("") }
    var selectedSensor by remember { mutableStateOf(TechnicalLibraryData.sensorsAndParts.first()) }
    val filtered = remember(query) {
        if (query.isBlank()) TechnicalLibraryData.sensorsAndParts
        else TechnicalLibraryData.sensorsAndParts.filter {
            it.name.contains(query, true) || it.shortCode.contains(query, true) || it.category.contains(query, true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Fichas Técnicas de Sensores y Piezas", "Pines, alimentación, tierra, señal, pruebas y reemplazo")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Buscar CKP, CMP, MAF, MAP, TPS, ECT, O2, ABS...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                filtered.forEach { s ->
                    FilterChip(
                        selected = selectedSensor.id == s.id,
                        onClick = { selectedSensor = s },
                        label = { Text(s.shortCode) }
                    )
                }
            }
        }
        item {
            val s = selectedSensor
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    StatusPill("${s.category} • ${s.connectorType}", MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondaryContainer)
                    Text(if (experienceMode == ExperienceMode.BEGINNER) s.functionBeginner else s.functionPro, style = MaterialTheme.typography.bodyMedium)
                    Text("Ubicación típica: ${s.typicalLocation}", style = MaterialTheme.typography.bodySmall)
                    Text("Alimentación: ${s.powerSupply} | Tierra: ${s.groundSpec}", style = MaterialTheme.typography.labelMedium)
                    Text("Tipo de señal: ${s.signalType}", style = MaterialTheme.typography.bodySmall)

                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Conector y pines (${s.pinCount} pines):", style = MaterialTheme.typography.titleSmall)
                            s.pins.forEach { p ->
                                Text("• ${p.pinNumber} (${p.functionName}): ${p.expectedReading} [${p.wireColorNote}]", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Text("Procedimiento de prueba:", style = MaterialTheme.typography.titleSmall)
                    s.testProcedure.forEachIndexed { idx, step -> Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall) }

                    Text("Herramientas necesarias: ${s.toolsRequired.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Desmontaje:", style = MaterialTheme.typography.titleSmall)
                    s.removalSteps.forEachIndexed { idx, step -> Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall) }
                    Text("Instalación:", style = MaterialTheme.typography.titleSmall)
                    s.installationSteps.forEachIndexed { idx, step -> Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall) }

                    Text("Referencia OEM: ${s.oemReferenceNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Marcas alternativas confiables: ${s.alternativeBrands.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                    Text("Compatibilidad: ${s.compatibilityNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun MultimeterLabTab() {
    var selectedGuide by remember { mutableStateOf(TechnicalLibraryData.multimeterGuides.first()) }
    var simProbesConnected by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Laboratorio Interactivo de Multímetro", "Aprende puntas roja/negra, escala correcta y practica sin riesgos")
        }
        item {
            Image(
                painter = painterResource(id = R.drawable.img_multimeter_guide),
                contentDescription = "Guía visual de multímetro automotriz",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(165.dp).clip(RoundedCornerShape(16.dp))
            )
        }
        item {
            // Interactive Multimeter Simulator
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("SIMULADOR DIGITAL DE MULTÍMETRO", style = MaterialTheme.typography.labelLarge, color = Color(0xFFF59E0B))
                        FilterChip(
                            selected = simProbesConnected,
                            onClick = { simProbesConnected = !simProbesConnected },
                            label = { Text(if (simProbesConnected) "Puntas conectadas" else "Puntas al aire") }
                        )
                    }

                    // LCD Screen
                    Surface(
                        color = Color(0xFF94A383),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "FUNCIÓN: ${selectedGuide.dialFunction}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1F2937)
                            )
                            Text(
                                text = if (simProbesConnected) "${selectedGuide.simVoltageOrValue} ${selectedGuide.simUnit}" else "0.00 / OL",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (!simProbesConnected) "Conecta puntas roja y negra según esquema"
                                else if (selectedGuide.simStatusOk) "ESTADO SIMULADO: DENTRO DE RANGO NORMAL"
                                else "ESTADO SIMULADO: FALLA DETECTADA EN CIRCUITO",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!simProbesConnected) Color(0xFF334155) else if (selectedGuide.simStatusOk) Color(0xFF064E3B) else Color(0xFF991B1B)
                            )
                        }
                    }

                    Text("Roja: ${selectedGuide.redProbe}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFCA5A5))
                    Text("Negra: ${selectedGuide.blackProbe}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                }
            }
        }

        item {
            Text("Selecciona una de las 15 pruebas eléctricas:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TechnicalLibraryData.multimeterGuides.forEach { g ->
                    FilterChip(
                        selected = selectedGuide.id == g.id,
                        onClick = { selectedGuide = g },
                        label = { Text(g.title.substringBefore("(").trim()) }
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(selectedGuide.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Selector del multímetro: ${selectedGuide.dialFunction}", style = MaterialTheme.typography.labelLarge)
                    Text("Valor esperado: ${selectedGuide.expectedValue}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                    selectedGuide.beginnerSteps.forEachIndexed { idx, s ->
                        Text("${idx + 1}. $s", style = MaterialTheme.typography.bodySmall)
                    }
                    SafetyWarningBanner("Advertencia de instrumento / seguridad", selectedGuide.dangerWarning)
                }
            }
        }
    }
}

@Composable
private fun OscilloscopeLabTab(
    importedWaveform: List<Float>,
    importedLabel: String?,
    onImportCsv: (Uri) -> Unit,
    onClearCsv: () -> Unit
) {
    var selectedWave by remember { mutableStateOf(TechnicalLibraryData.oscilloscopeWaveforms.first()) }
    var zoomCycles by remember { mutableFloatStateOf(1.0f) }

    val csvPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> if (uri != null) onImportCsv(uri) }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Osciloscopio y Diagnóstico Avanzado", "Señales de referencia CKP, CMP, bobinas, inyectores, MAF, CAN y LIN")
        }
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TechnicalLibraryData.oscilloscopeWaveforms.forEach { w ->
                    FilterChip(
                        selected = selectedWave.id == w.id,
                        onClick = { selectedWave = w },
                        label = { Text(w.targetComponent) }
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1424)), border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(selectedWave.title, style = MaterialTheme.typography.titleSmall, color = Color(0xFF22D3EE))
                        Text("${selectedWave.timebase} | ${selectedWave.voltageScale}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF59E0B))
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(170.dp).background(Color(0xFF050A14), RoundedCornerShape(10.dp))) {
                        val cols = 8
                        val rows = 4
                        for (c in 1 until cols) {
                            val x = size.width * c / cols
                            drawLine(Color(0xFF1E293B), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        }
                        for (r in 1 until rows) {
                            val y = size.height * r / rows
                            drawLine(Color(0xFF1E293B), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        }

                        // Reference waveform
                        val pts = selectedWave.waveformPoints
                        if (pts.size > 1) {
                            val visibleCount = (pts.size / zoomCycles).toInt().coerceIn(8, pts.size)
                            val path = Path()
                            for (i in 0 until visibleCount) {
                                val x = size.width * i / (visibleCount - 1).coerceAtLeast(1)
                                val normalized = ((pts[i] + 1.4f) / 2.8f).coerceIn(0.05f, 0.95f)
                                val y = size.height * (1f - normalized)
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(path, color = Color(0xFF22D3EE), style = Stroke(width = 4f, cap = StrokeCap.Round))
                        }

                        // Imported CSV overlay
                        if (importedWaveform.size > 1) {
                            val impPath = Path()
                            for (i in importedWaveform.indices) {
                                val x = size.width * i / (importedWaveform.size - 1).coerceAtLeast(1)
                                val y = size.height * (1f - importedWaveform[i].coerceIn(0.05f, 0.95f))
                                if (i == 0) impPath.moveTo(x, y) else impPath.lineTo(x, y)
                            }
                            drawPath(impPath, color = Color(0xFFF59E0B), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                        }
                    }

                    Text("Zoom horizontal (${String.format("%.1fx", zoomCycles)})", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    Slider(value = zoomCycles, onValueChange = { zoomCycles = it }, valueRange = 1.0f..2.5f)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { csvPicker.launch(arrayOf("text/*", "text/csv", "text/plain")) }) {
                            Icon(Icons.Filled.UploadFile, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Importar captura CSV/TXT")
                        }
                        if (importedWaveform.isNotEmpty()) {
                            OutlinedButton(onClick = onClearCsv) { Text("Limpiar") }
                        }
                    }
                    importedLabel?.let {
                        Text("Superposición naranja: $it", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF59E0B))
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Trigger sugerido: ${selectedWave.triggerSetup}", style = MaterialTheme.typography.labelLarge)
                    Text("Comportamiento normal: ${selectedWave.normalSignature}", style = MaterialTheme.typography.bodySmall)
                    Text("Signos de falla: ${selectedWave.faultIndicators}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun WiringDiagramsTab() {
    var selectedCircuit by remember { mutableStateOf(TechnicalLibraryData.wiringCircuits.first()) }
    var selectedNode by remember { mutableStateOf<WiringNode?>(selectedCircuit.nodes.firstOrNull()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Diagramas Eléctricos Interactivos", "Toca un componente para seguir el circuito desde origen hasta destino")
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TechnicalLibraryData.wiringCircuits.forEach { c ->
                    FilterChip(
                        selected = selectedCircuit.id == c.id,
                        onClick = {
                            selectedCircuit = c
                            selectedNode = c.nodes.firstOrNull()
                        },
                        label = { Text(c.category) }
                    )
                }
            }
        }

        item {
            selectedCircuit.safetyWarning?.let {
                SafetyWarningBanner("Advertencia Crítica de Diagrama", it)
                Spacer(modifier = Modifier.height(8.dp))
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(selectedCircuit.title, style = MaterialTheme.typography.titleMedium, color = Color(0xFFF59E0B))
                    Text(selectedCircuit.documentedLevel, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))

                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth().height(230.dp).background(Color(0xFF070D19), RoundedCornerShape(12.dp))
                    ) {
                        val boxW = constraints.maxWidth.toFloat()
                        val boxH = constraints.maxHeight.toFloat()

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            selectedCircuit.edges.forEach { edge ->
                                val from = selectedCircuit.nodes.firstOrNull { it.id == edge.fromId }
                                val to = selectedCircuit.nodes.firstOrNull { it.id == edge.toId }
                                if (from != null && to != null) {
                                    val activeEdge = selectedNode?.id == from.id || selectedNode?.id == to.id
                                    drawLine(
                                        color = if (activeEdge) Color(0xFFF59E0B) else Color(0xFF38BDF8).copy(alpha = 0.45f),
                                        start = Offset(from.xFraction * size.width, from.yFraction * size.height),
                                        end = Offset(to.xFraction * size.width, to.yFraction * size.height),
                                        strokeWidth = if (activeEdge) 6f else 3f
                                    )
                                }
                            }
                        }

                        selectedCircuit.nodes.forEach { node ->
                            val isSelected = selectedNode?.id == node.id
                            val nodeColor = when (node.type) {
                                "BATTERY" -> Color(0xFFEF4444)
                                "GROUND" -> Color(0xFF10B981)
                                "ECU" -> Color(0xFF06B6D4)
                                else -> Color(0xFFF59E0B)
                            }
                            Surface(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (node.xFraction * boxW - 110f).roundToInt().coerceAtLeast(8),
                                            (node.yFraction * boxH - 40f).roundToInt().coerceAtLeast(8)
                                        )
                                    }
                                    .clickable { selectedNode = node },
                                color = if (isSelected) nodeColor else Color(0xFF1E293B),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.5.dp, nodeColor)
                            ) {
                                Text(
                                    text = node.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    selectedNode?.let { n ->
                        val connectedEdges = selectedCircuit.edges.filter { it.fromId == n.id || it.toId == n.id }
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Nodo seleccionado: ${n.label} (${n.pinInfo})", style = MaterialTheme.typography.titleSmall)
                                connectedEdges.forEach { e ->
                                    Text("• ${e.circuitName}: ${e.voltageNote} — ${e.colorNote}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    Text("Tip de diagnóstico: ${selectedCircuit.diagnosticTip}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6EE7B7))
                }
            }
        }
    }
}

@Composable
private fun ExplodedMechanicalTab() {
    var selectedSystem by remember { mutableStateOf(TechnicalLibraryData.explodedSystems.first()) }
    var selectedCallout by remember { mutableStateOf<ExplodedPartCallout?>(selectedSystem.callouts.firstOrNull()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Diagramas Mecánicos y Piezas Explotadas", "Selecciona un sistema y toca los marcadores numerados")
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TechnicalLibraryData.explodedSystems.forEach { sys ->
                    FilterChip(
                        selected = selectedSystem.id == sys.id,
                        onClick = {
                            selectedSystem = sys
                            selectedCallout = sys.callouts.firstOrNull()
                        },
                        label = { Text(sys.title.substringBefore(",")) }
                    )
                }
            }
        }
        item {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth().height(235.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF0F172A))
            ) {
                val w = constraints.maxWidth.toFloat()
                val h = constraints.maxHeight.toFloat()
                Image(
                    painter = painterResource(id = R.drawable.img_engine_exploded),
                    contentDescription = "Diagrama mecánico explotado",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                selectedSystem.callouts.forEach { c ->
                    val active = selectedCallout?.number == c.number
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset((c.xFraction * w - 24f).roundToInt(), (c.yFraction * h - 24f).roundToInt())
                            }
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (active) Color(0xFFF59E0B) else Color(0xFF06B6D4))
                            .clickable { selectedCallout = c },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(c.number.toString(), color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        selectedCallout?.let { part ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("#${part.number} — ${part.name}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Referencia técnica: ${part.referenceCode} • Herramienta/Torque: ${part.torqueOrToolNote}", style = MaterialTheme.typography.labelMedium)
                        Text("Función: ${part.functionDesc}", style = MaterialTheme.typography.bodySmall)
                        Text("Síntomas de desgaste: ${part.wearSymptoms}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        Text("Procedimiento de servicio / reparación:", style = MaterialTheme.typography.titleSmall)
                        part.repairSteps.forEachIndexed { idx, s -> Text("${idx + 1}. $s", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaintenanceGuideTab(
    activeVehicle: VehicleProfileEntity?,
    template: VehicleSpecTemplate?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Aceites, Fluidos y Mantenimiento",
                subtitle = activeVehicle?.let { "Aplicado a: ${it.brand} ${it.model} ${it.year} (${it.engineCode})" }
                    ?: "Selecciona tu vehículo en Mi Garaje para ver viscosidad y fluido exacto"
            )
        }
        item {
            SafetyWarningBanner(
                title = "Regla de Fluidos y Transmisiones (CVT / ATF / DCT)",
                message = "Nunca uses 'aceite universal' en transmisiones CVT, DCT ni automáticas modernas sin verificar la norma exacta del fabricante (ej. Toyota WS / CVT FE, Honda HCF-2, Hyundai SP-IV, Mercon ULV)."
            )
        }
        if (template != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Especificaciones Verificadas (${template.brand} ${template.model})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text("• Aceite de motor: ${template.oilViscosity}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("• Norma aprobada: ${template.oilSpec} | Capacidad: ${template.oilCapacity}", style = MaterialTheme.typography.bodySmall)
                        Text("• Filtro de aceite ref.: ${template.oilFilterRef}", style = MaterialTheme.typography.labelMedium)
                        Text("• Fluido transmisión: ${template.transFluidSpec}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("• Método de nivel: ${template.transLevelMethod}", style = MaterialTheme.typography.bodySmall)
                        Text("• Refrigerante: ${template.coolantSpec}", style = MaterialTheme.typography.bodySmall)
                        Text("• Líquido de frenos: ${template.brakeFluidSpec}", style = MaterialTheme.typography.bodySmall)
                        Text("• Bujías: ${template.sparkPlugNote}", style = MaterialTheme.typography.bodySmall)
                        Text("• Batería: ${template.batterySpec}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        val maintenanceItems = listOf(
            "Aceite y Filtro de Motor" to "1. Calentar motor 5 min y apagar. 2. Asegurar en torres. 3. Retirar tapón superior primero, drenar cárter y cambiar arandela de cobre/aluminio. 4. Lubricar sello del filtro nuevo y apretar a mano + 3/4 vuelta. 5. Llenar capacidad exacta y revisar varilla en suelo nivelado.",
            "Filtro de Aire y Combustible" to "Filtro de aire cada 10,000–15,000 km (antes en caminos polvorientos). Filtro de combustible: aliviar presión antes de soltar acoples rápidos.",
            "Refrigerante y Termostato" to "Solo abrir en FRÍO. Drenar, usar refrigerante OAT/HOAT correcto (50/50) y purgar aire con calefacción en máximo.",
            "Líquido de Frenos (DOT 3 / DOT 4 / LV)" to "Cambiar cada 2 años (absorbe humedad). Purgar desde la rueda más lejana a la bomba (RR -> RL -> FR -> FL) vigilando no vaciar el depósito.",
            "Bujías y Correas" to "Cambiar bujías con motor frío para no dañar roscas de aluminio en culata. Verificar grietas en costillas de correa serpentina y holgura de tensor.",
            "Batería (Estándar / EFB / AGM)" to "Al desconectar: SIEMPRE negativo (-) primero. Al conectar: positivo (+) primero. Vehículos Start-Stop/BMW/Ford requieren reinicio BMS con escáner.",
            "Transmisión (AT / CVT / DCT / Manual) y Diferencial" to "Confirmar fluido exacto y medir nivel en la ventana de temperatura indicada con escáner (típicamente 35°C–50°C). En diferenciales/caja manual, aflojar el tapón de llenado ANTES que el de drenaje."
        )
        items(maintenanceItems) { (title, steps) ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(steps, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ToolsCatalogTab() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("Catálogo de Herramientas para Principiantes", "Medidas esenciales, cómo usarlas y seguridad")
        }
        items(TechnicalLibraryData.toolsCatalog) { tool ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(tool.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        StatusPill(tool.category, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                    }
                    Text("Medidas: ${tool.typicalSizes}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Text("Uso: ${tool.whenUsed}", style = MaterialTheme.typography.bodySmall)
                    Text("Consejo principiante: ${tool.howToUseBeginner}", style = MaterialTheme.typography.bodySmall)
                    Text("Seguridad: ${tool.safetyNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
