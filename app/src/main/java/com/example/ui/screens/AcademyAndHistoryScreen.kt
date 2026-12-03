package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.AcademyAndSalvadorData
import com.example.data.local.AcademyProgressEntity
import com.example.data.local.CachedDiagnosticEntity
import com.example.data.local.RepairHistoryEntity
import com.example.data.local.VehicleProfileEntity
import com.example.data.model.AcademyLesson
import com.example.data.model.ExperienceMode
import com.example.ui.components.FreeOpenBadge
import com.example.ui.components.SafetyWarningBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AcademyAndHistoryScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    activeVehicle: VehicleProfileEntity?,
    experienceMode: ExperienceMode,
    currencyCode: String,
    academyProgress: List<AcademyProgressEntity>,
    repairHistory: List<RepairHistoryEntity>,
    cachedDiagnostics: List<CachedDiagnosticEntity>,
    onSaveQuizResult: (String, Boolean, Int) -> Unit,
    onSaveRepair: (RepairHistoryEntity) -> Unit,
    onDeleteRepair: (Long) -> Unit,
    onBuildReportText: (RepairHistoryEntity) -> String
) {
    val tabs = listOf("Academia Gratis", "Videoteca Mecánica", "Historial Vehículo", "Seguridad y Docs")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { onSelectTab(idx) },
                    text = { Text(title) },
                    modifier = Modifier.testTag("acad_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> FreeAcademyTab(experienceMode, academyProgress, onSaveQuizResult)
            1 -> VideotecaTab()
            2 -> VehicleHistoryTab(activeVehicle, currencyCode, repairHistory, onSaveRepair, onDeleteRepair, onBuildReportText)
            3 -> SafetyAndDocsTab(cachedDiagnostics)
        }
    }
}

@Composable
private fun FreeAcademyTab(
    experienceMode: ExperienceMode,
    progressList: List<AcademyProgressEntity>,
    onSaveQuizResult: (String, Boolean, Int) -> Unit
) {
    var selectedLevel by remember { mutableStateOf("Todos") }
    var activeQuizLesson by remember { mutableStateOf<AcademyLesson?>(null) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var quizFeedback by remember { mutableStateOf<String?>(null) }

    val levels = listOf("Todos", "Principiante", "Intermedio", "Profesional")
    val lessons = remember(selectedLevel) {
        if (selectedLevel == "Todos") AcademyAndSalvadorData.academyLessons
        else AcademyAndSalvadorData.academyLessons.filter { it.level == selectedLevel }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Image(
                painter = painterResource(id = R.drawable.img_academy_banner),
                contentDescription = "Academia gratuita de mecánica automotriz",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
            FreeOpenBadge()
            Spacer(modifier = Modifier.height(8.dp))
            SectionHeader("Academia Gratuita de Mecánica", "Cursos completos sin membresías ni contenido bloqueado")
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                levels.forEach { lvl ->
                    FilterChip(selected = selectedLevel == lvl, onClick = { selectedLevel = lvl }, label = { Text(lvl) })
                }
            }
        }

        items(lessons, key = { it.id }) { lesson ->
            val prog = progressList.firstOrNull { it.lessonId == lesson.id }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        StatusPill("${lesson.level} • ${lesson.durationMinutes} min", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                        if (prog?.completed == true) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aprobada (${prog.scorePercent}%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                    }
                    Text(lesson.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Objetivos: ${lesson.objectives.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = if (experienceMode == ExperienceMode.BEGINNER) lesson.contentBeginner else lesson.contentPro,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Ejercicio práctico: ${lesson.practicalExercise}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    Button(onClick = {
                        activeQuizLesson = lesson
                        selectedOption = -1
                        quizFeedback = null
                    }) {
                        Text("Realizar evaluación gratuita")
                    }
                }
            }
        }
    }

    activeQuizLesson?.let { lesson ->
        AlertDialog(
            onDismissRequest = { activeQuizLesson = null },
            title = { Text("Evaluación: ${lesson.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(lesson.quiz.question, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    lesson.quiz.options.forEachIndexed { idx, opt ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedOption == idx, onClick = { selectedOption = idx })
                            Text(opt, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    quizFeedback?.let { fb ->
                        Text(fb, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = selectedOption >= 0,
                    onClick = {
                        val ok = selectedOption == lesson.quiz.correctIndex
                        quizFeedback = (if (ok) "¡Correcto! " else "Revisa el concepto: ") + lesson.quiz.explanation
                        onSaveQuizResult(lesson.id, ok, if (ok) 100 else 0)
                    }
                ) { Text("Verificar respuesta") }
            },
            dismissButton = {
                TextButton(onClick = { activeQuizLesson = null }) { Text("Cerrar") }
            }
        )
    }
}

@Composable
private fun VideotecaTab() {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var difficultyFilter by remember { mutableStateOf("Todas") }

    val filtered = remember(search, difficultyFilter) {
        AcademyAndSalvadorData.videoTutorials.filter { v ->
            (difficultyFilter == "Todas" || v.difficulty == difficultyFilter) &&
                (search.isBlank() || v.title.contains(search, true) || v.brandTag.contains(search, true) ||
                    v.obdTag.contains(search, true) || v.repairType.contains(search, true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("VIDEOTECA MECÁNICA", "Videos educativos gratuitos organizados por marca, motor, código y nivel (prioridad en español)")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                label = { Text("Filtrar por marca, código OBD2 (P0300) o sistema...") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Todas", "Principiante", "Intermedio", "Profesional").forEach { d ->
                    FilterChip(selected = difficultyFilter == d, onClick = { difficultyFilter = d }, label = { Text(d) })
                }
            }
        }

        items(filtered, key = { it.id }) { vid ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusPill("${vid.language} • ${vid.difficulty}", MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondaryContainer)
                        Text(vid.duration, style = MaterialTheme.typography.labelSmall)
                    }
                    Text(vid.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Autor / Fuente: ${vid.channel}", style = MaterialTheme.typography.labelMedium)
                    Text("Vehículo: ${vid.vehicleTag} (${vid.yearTag}) • Motor: ${vid.engineTag} • Código: ${vid.obdTag}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Text(vid.description, style = MaterialTheme.typography.bodySmall)
                    Text("Herramientas: ${vid.toolsNeeded.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Notas en español: ${vid.spanishNotes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                    Button(
                        onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(vid.externalUrl))) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Abrir video gratuito en YouTube")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleHistoryTab(
    activeVehicle: VehicleProfileEntity?,
    currencyCode: String,
    repairs: List<RepairHistoryEntity>,
    onSaveRepair: (RepairHistoryEntity) -> Unit,
    onDeleteRepair: (Long) -> Unit,
    onBuildReportText: (RepairHistoryEntity) -> String
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionHeader("Historial del Vehículo", "Registro local de reparaciones, mediciones, fotos e informes")
                }
                Button(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_repair_button")) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Registrar")
                }
            }
        }

        if (repairs.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Aún no hay reparaciones registradas", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Registra cambios de aceite, códigos OBD2, mediciones de multímetro, repuestos usados y fotos para generar informes exportables.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        items(repairs, key = { it.id }) { rep ->
            val df = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(rep.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text("${rep.currencyCode} ${String.format(Locale.US, "%.2f", rep.costUsd)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Text("${rep.vehicleLabel} • ${df.format(Date(rep.dateMillis))} • ${rep.mileageKm} km", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (rep.obdCodes.isNotBlank()) Text("Códigos: ${rep.obdCodes}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    if (rep.measurements.isNotBlank()) Text("Mediciones: ${rep.measurements}", style = MaterialTheme.typography.bodySmall)
                    if (rep.partsUsed.isNotBlank()) Text("Repuestos: ${rep.partsUsed}", style = MaterialTheme.typography.bodySmall)
                    if (rep.oilAndFluids.isNotBlank()) Text("Fluidos: ${rep.oilAndFluids}", style = MaterialTheme.typography.bodySmall)
                    if (rep.nextMaintenanceNote.isNotBlank() || rep.nextMaintenanceKm != null) {
                        Text("Próximo servicio: ${rep.nextMaintenanceKm?.let { "$it km " } ?: ""}${rep.nextMaintenanceNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                    rep.photoUri?.let { u ->
                        AsyncImage(
                            model = Uri.parse(u),
                            contentDescription = "Foto de reparación",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(10.dp))
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val report = onBuildReportText(rep)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Informe Mecánico Pro AI: ${rep.title}")
                                putExtra(Intent.EXTRA_TEXT, report)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Compartir informe de reparación"))
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Exportar informe")
                        }
                        IconButton(onClick = { onDeleteRepair(rep.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar registro", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Mantenimiento") }
        var obdCodes by remember { mutableStateOf("") }
        var measurements by remember { mutableStateOf("") }
        var partsUsed by remember { mutableStateOf("") }
        var oilUsed by remember { mutableStateOf("") }
        var mileage by remember { mutableStateOf((activeVehicle?.mileageKm ?: 0).toString()) }
        var cost by remember { mutableStateOf("45.00") }
        var nextKm by remember { mutableStateOf("") }
        var nextNote by remember { mutableStateOf("Cambio de aceite en 5,000 km") }
        var photoUri by remember { mutableStateOf<String?>(null) }

        val picker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
            onResult = { uri -> if (uri != null) photoUri = uri.toString() }
        )

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nueva reparación / mantenimiento") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título (ej. Cambio de aceite + bujías)") }, singleLine = true)
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Categoría") }, singleLine = true)
                        OutlinedTextField(value = obdCodes, onValueChange = { obdCodes = it.uppercase() }, label = { Text("Códigos OBD2 (opcional)") }, singleLine = true)
                        OutlinedTextField(value = measurements, onValueChange = { measurements = it }, label = { Text("Mediciones (ej. 12.6V / 14.1V)") }, singleLine = true)
                        OutlinedTextField(value = partsUsed, onValueChange = { partsUsed = it }, label = { Text("Repuestos usados") }, singleLine = true)
                        OutlinedTextField(value = oilUsed, onValueChange = { oilUsed = it }, label = { Text("Aceite / Fluidos") }, singleLine = true)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = mileage, onValueChange = { mileage = it.filter(Char::isDigit) }, label = { Text("Km") }, modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Gasto ($currencyCode)") }, modifier = Modifier.weight(1f), singleLine = true)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = nextKm, onValueChange = { nextKm = it.filter(Char::isDigit) }, label = { Text("Próx. km") }, modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = nextNote, onValueChange = { nextNote = it }, label = { Text("Recordatorio") }, modifier = Modifier.weight(1f), singleLine = true)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (photoUri == null) "Adjuntar fotografía" else "Foto adjunta ✓")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        val vLabel = activeVehicle?.let { "${it.brand} ${it.model} ${it.year}" } ?: "Vehículo general"
                        onSaveRepair(
                            RepairHistoryEntity(
                                vehicleId = activeVehicle?.id ?: 0L,
                                vehicleLabel = vLabel,
                                title = title.trim(),
                                category = category.trim(),
                                obdCodes = obdCodes.trim(),
                                measurements = measurements.trim(),
                                partsUsed = partsUsed.trim(),
                                oilAndFluids = oilUsed.trim(),
                                mileageKm = mileage.toIntOrNull() ?: 0,
                                costUsd = cost.toDoubleOrNull() ?: 0.0,
                                currencyCode = currencyCode,
                                dateMillis = System.currentTimeMillis(),
                                nextMaintenanceKm = nextKm.toIntOrNull(),
                                nextMaintenanceNote = nextNote.trim(),
                                photoUri = photoUri,
                                notes = ""
                            )
                        )
                        showAddDialog = false
                    }
                }) { Text("Guardar registro") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun SafetyAndDocsTab(cachedDiagnostics: List<CachedDiagnosticEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Centro de Seguridad Automotriz", "Protocolos obligatorios para sistemas de alto riesgo")
        }
        items(AcademyAndSalvadorData.safetyProtocols, key = { it.id }) { prot ->
            SafetyWarningBanner(
                title = "${prot.systemName} [${prot.severity}]",
                message = "Riesgos: ${prot.risks}\nPrecauciones:\n" +
                    prot.mandatoryPrecautions.joinToString("\n") { "• $it" } +
                    "\nPROHIBIDO: ${prot.neverDo}\nTécnico capacitado: ${prot.whenCallPro}"
            )
        }
        item {
            SectionHeader("Caché Offline y Documentación", "Consultas guardadas localmente (${cachedDiagnostics.size})")
        }
        items(cachedDiagnostics, key = { it.cacheKey }) { c ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${c.queryType}: ${c.title}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text("Vehículo: ${c.vehicleSummary}", style = MaterialTheme.typography.labelSmall)
                    Text(c.reportBody, style = MaterialTheme.typography.bodySmall, maxLines = 4)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Licencias, Gratuidad y Arquitectura Abierta", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "• Sin suscripciones, membresías ni funciones de pago.\n" +
                            "• Persistencia local gratuita con Room SQLite + DataStore.\n" +
                            "• Decodificación VIN mediante API pública gratuita NHTSA vPIC (EE.UU.) con respaldo local WMI.\n" +
                            "• Información OEM propietaria: cuando un diagrama o torque específico requiere suscripción oficial del fabricante, la app lo indica claramente y no usa material pirateado.\n" +
                            "• Consulta la documentación técnica completa del proyecto en README.md y docs/MANTENIMIENTO_BASE_DATOS.md.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
