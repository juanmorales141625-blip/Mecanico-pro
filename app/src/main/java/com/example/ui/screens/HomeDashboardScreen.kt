package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OilBarrel
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.VehicleProfileEntity
import com.example.data.model.ExperienceMode
import com.example.ui.components.ActiveVehicleBanner
import com.example.ui.components.ExperienceModeToggleCard
import com.example.ui.components.FreeOpenBadge
import com.example.ui.components.SafetyWarningBanner
import com.example.ui.components.SectionHeader

@Composable
fun HomeDashboardScreen(
    activeVehicle: VehicleProfileEntity?,
    savedVehiclesCount: Int,
    repairsCount: Int,
    experienceMode: ExperienceMode,
    isDarkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onModeChange: (ExperienceMode) -> Unit,
    onOpenGarage: () -> Unit,
    onOpenDiagnosticTab: (Int) -> Unit,
    onOpenLibraryTab: (Int) -> Unit,
    onOpenPartsSv: () -> Unit,
    onOpenAcademyTab: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MECÁNICO PRO AI",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Taller Automotriz Digital Multimarca (2000–2026)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onToggleTheme(!isDarkTheme) },
                    modifier = Modifier.testTag("toggle_theme_button")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Cambiar tema claro/oscuro",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_workshop),
                    contentDescription = "Taller de diagnóstico automotriz",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color(0xFF0B1120).copy(alpha = 0.90f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    FreeOpenBadge()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Diagnostica, mide y repara sin adivinar piezas",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "90+ marcas mundiales • $savedVehiclesCount vehículos guardados • $repairsCount reparaciones",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        item {
            ActiveVehicleBanner(
                activeVehicle = activeVehicle,
                onSelectClick = onOpenGarage
            )
        }

        item {
            SectionHeader(
                title = "Nivel de lectura e interfaz",
                subtitle = "Cambia en cualquier momento entre explicación paso a paso o datos de taller profesional"
            )
            Spacer(modifier = Modifier.height(8.dp))
            ExperienceModeToggleCard(
                currentMode = experienceMode,
                onModeSelected = onModeChange
            )
        }

        item {
            SectionHeader(
                title = "Tres sistemas de diagnóstico",
                subtitle = "Elige cómo iniciar la revisión de tu vehículo"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DiagnosticEntryCard(
                    title = "A. Tengo un código de error OBD2",
                    subtitle = "Ingresa códigos como P0300, P0171, P0335 o U0100 para ver pruebas y circuito.",
                    icon = Icons.Filled.QrCodeScanner,
                    accentColor = MaterialTheme.colorScheme.primary,
                    tag = "entry_obd2",
                    onClick = { onOpenDiagnosticTab(0) }
                )
                DiagnosticEntryCard(
                    title = "B. Voy a realizar una lectura manual",
                    subtitle = "Compara voltaje de batería, alternador, 5V, presión y masas con especificaciones.",
                    icon = Icons.Filled.Speed,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    tag = "entry_manual",
                    onClick = { onOpenDiagnosticTab(1) }
                )
                DiagnosticEntryCard(
                    title = "C. Mi carro presenta este problema",
                    subtitle = "No enciende, tiembla, se apaga, se calienta, pierde fuerza o gasta mucha gasolina.",
                    icon = Icons.Filled.ErrorOutline,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    tag = "entry_symptom",
                    onClick = { onOpenDiagnosticTab(2) }
                )
            }
        }

        item {
            SectionHeader(
                title = "Herramientas interactivas y biblioteca técnica",
                subtitle = "Acceso libre a todo el contenido técnico"
            )
            Spacer(modifier = Modifier.height(8.dp))
            val shortcuts = listOf(
                ShortcutItem("Mecánico AI", "Voz y foto", Icons.Filled.Mic, "sc_ai") { onOpenDiagnosticTab(3) },
                ShortcutItem("Equipos OBD2", "BT / Wi-Fi / USB", Icons.Filled.Cable, "sc_hw") { onOpenDiagnosticTab(4) },
                ShortcutItem("Sensores", "Pines y pruebas", Icons.Filled.Sensors, "sc_sensors") { onOpenLibraryTab(0) },
                ShortcutItem("Multímetro", "Lab + Simulador", Icons.Filled.ElectricBolt, "sc_multi") { onOpenLibraryTab(1) },
                ShortcutItem("Osciloscopio", "Onda + CSV", Icons.Filled.ShowChart, "sc_osc") { onOpenLibraryTab(2) },
                ShortcutItem("Diagramas", "Rutas eléctricas", Icons.Filled.AccountTree, "sc_wiring") { onOpenLibraryTab(3) },
                ShortcutItem("Explotados", "Motor y frenos", Icons.Filled.PrecisionManufacturing, "sc_exp") { onOpenLibraryTab(4) },
                ShortcutItem("Aceites", "CVT / ATF / Motor", Icons.Filled.OilBarrel, "sc_oil") { onOpenLibraryTab(5) },
                ShortcutItem("Herramientas", "Guía de uso", Icons.Filled.Build, "sc_tools") { onOpenLibraryTab(6) },
                ShortcutItem("Repuestos SV", "El Salvador", Icons.Filled.Storefront, "sc_sv") { onOpenPartsSv() },
                ShortcutItem("Costos", "DIY vs Taller", Icons.Filled.Calculate, "sc_cost") { onOpenPartsSv() },
                ShortcutItem("Videoteca", "Videos gratis", Icons.Filled.PlayCircle, "sc_vid") { onOpenAcademyTab(1) },
                ShortcutItem("Historial", "Informes", Icons.Filled.History, "sc_hist") { onOpenAcademyTab(2) }
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shortcuts.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            ShortcutTile(item = item, modifier = Modifier.weight(1f))
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            SafetyWarningBanner(
                title = "Protocolo de Seguridad Obligatorio",
                message = "Nunca trabajes debajo de un auto sostenido solo por el gato hidráulico. No abras el radiador en caliente ni manipules cables naranjas de alta tensión (híbridos/eléctricos) o conectores amarillos SRS sin equipo certificado."
            )
        }
    }
}

private data class ShortcutItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun ShortcutTile(item: ShortcutItem, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.testTag),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DiagnosticEntryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accentColor)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Abrir",
                tint = accentColor
            )
        }
    }
}
