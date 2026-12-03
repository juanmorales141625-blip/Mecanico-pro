package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.VehicleCatalogData
import com.example.data.local.CustomCatalogVehicleEntity
import com.example.data.local.VehicleProfileEntity
import com.example.ui.VinDecodeUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill

@Composable
fun VehicleGarageScreen(
    savedVehicles: List<VehicleProfileEntity>,
    customCatalogVehicles: List<CustomCatalogVehicleEntity>,
    vinState: VinDecodeUiState,
    onDecodeVin: (String) -> Unit,
    onSaveVehicle: (VehicleProfileEntity) -> Unit,
    onActivateVehicle: (Long) -> Unit,
    onDeleteVehicle: (Long) -> Unit,
    onAddCustomCatalog: (CustomCatalogVehicleEntity) -> Unit,
    onDoneNavigateBack: () -> Unit
) {
    var selectedRegion by remember { mutableStateOf("Japonesas") }
    var brandSearch by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf("Toyota") }
    var selectedModel by remember { mutableStateOf("Corolla") }
    var selectedYear by remember { mutableIntStateOf(2018) }
    var selectedGeneration by remember { mutableStateOf("E170 (11.ª Gen)") }
    var selectedTrim by remember { mutableStateOf("LE / SE") }
    var selectedDisplacement by remember { mutableStateOf("1.8L") }
    var selectedEngineCode by remember { mutableStateOf("2ZR-FE") }
    var selectedFuel by remember { mutableStateOf("Gasolina") }
    var selectedTransmission by remember { mutableStateOf("CVT") }
    var selectedDrivetrain by remember { mutableStateOf("FWD") }
    var vinInput by remember { mutableStateOf("") }
    var mileageInput by remember { mutableStateOf("85000") }
    var nicknameInput by remember { mutableStateOf("") }
    var showAddCatalogDialog by remember { mutableStateOf(false) }

    val brandsInRegion = remember(selectedRegion, brandSearch, customCatalogVehicles) {
        val base = if (brandSearch.isNotBlank()) {
            VehicleCatalogData.allBrands.filter {
                it.name.contains(brandSearch, true) || it.country.contains(brandSearch, true)
            }
        } else {
            VehicleCatalogData.brandsForRegion(selectedRegion)
        }
        val customBrandNames = customCatalogVehicles.map { it.brand }.distinct()
            .filter { cb -> base.none { it.name.equals(cb, true) } }
            .map { cb ->
                val sample = customCatalogVehicles.first { it.brand == cb }
                com.example.data.model.BrandInfo(cb, sample.region, sample.country, listOf(sample.model), true)
            }
        base + customBrandNames
    }

    val activeBrandInfo = remember(selectedBrand) {
        VehicleCatalogData.allBrands.firstOrNull { it.name.equals(selectedBrand, true) }
    }
    val matchingTemplates = remember(selectedBrand) {
        VehicleCatalogData.templatesForBrand(selectedBrand)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Mi Garaje y Selección del Vehículo",
                subtitle = "Cobertura mundial 2000–2026: automóviles, SUVs, pickups, comerciales, híbridos y eléctricos"
            )
        }

        // Saved garage vehicles
        if (savedVehicles.isNotEmpty()) {
            item {
                Text("Vehículos guardados localmente (${savedVehicles.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(savedVehicles, key = { it.id }) { v ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onActivateVehicle(v.id) }
                        .testTag("garage_vehicle_${v.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (v.isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (v.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (v.isActive) Icons.Filled.CheckCircle else Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = if (v.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${v.brand} ${v.model} ${v.year}" + (if (v.nickname.isNotBlank()) " — ${v.nickname}" else ""),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${v.generation} • ${v.engineDisplacement} (${v.engineCode}) • ${v.fuelType} • ${v.transmission}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (v.vin.isNotBlank()) {
                                Text("VIN: ${v.vin}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        IconButton(onClick = { onDeleteVehicle(v.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar vehículo", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // VIN Decoder Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Decodificador VIN gratuito (17 dígitos)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Consulta la API pública gratuita NHTSA vPIC (sin llave ni pago) o decodificación WMI offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = vinInput,
                            onValueChange = { vinInput = it.uppercase().take(17) },
                            label = { Text("VIN (17 caracteres)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("vin_input")
                        )
                        Button(
                            onClick = { onDecodeVin(vinInput) },
                            enabled = vinInput.length == 17,
                            modifier = Modifier.testTag("decode_vin_button")
                        ) {
                            Text("Decodificar")
                        }
                    }
                    when (vinState) {
                        is VinDecodeUiState.Loading -> CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                        is VinDecodeUiState.Error -> Text(vinState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        is VinDecodeUiState.Success -> {
                            val d = vinState.info
                            Text(
                                "${d.make} ${d.model} ${d.year ?: ""} • Motor: ${d.displacement} (${d.engineCode}) • ${d.fuelType} • País: ${d.country}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(d.sourceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedButton(onClick = {
                                selectedBrand = d.make
                                selectedModel = d.model
                                d.year?.let { if (it in 2000..2026) selectedYear = it }
                                selectedDisplacement = d.displacement
                                selectedEngineCode = d.engineCode
                                selectedFuel = d.fuelType
                                selectedTransmission = d.transmission
                                selectedDrivetrain = d.drivetrain
                            }) {
                                Text("Aplicar datos del VIN al formulario")
                            }
                        }
                        VinDecodeUiState.Idle -> Unit
                    }
                }
            }
        }

        // Brand & Region selector
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("1. País, Región y Fabricante", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { showAddCatalogDialog = true }) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Agregar marca")
                        }
                    }

                    OutlinedTextField(
                        value = brandSearch,
                        onValueChange = { brandSearch = it },
                        label = { Text("Buscar marca o país (Toyota, BYD, BMW, Ford...)") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VehicleCatalogData.regions.forEach { region ->
                            FilterChip(
                                selected = selectedRegion == region && brandSearch.isBlank(),
                                onClick = {
                                    brandSearch = ""
                                    selectedRegion = region
                                    VehicleCatalogData.brandsForRegion(region).firstOrNull()?.let { first ->
                                        selectedBrand = first.name
                                        selectedModel = first.flagshipModels.firstOrNull() ?: "Modelo"
                                    }
                                },
                                label = { Text(region) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        brandsInRegion.forEach { b ->
                            FilterChip(
                                selected = selectedBrand.equals(b.name, true),
                                onClick = {
                                    selectedBrand = b.name
                                    val customModels = customCatalogVehicles.filter { it.brand.equals(b.name, true) }.map { it.model }
                                    selectedModel = (b.flagshipModels + customModels).firstOrNull() ?: ""
                                    VehicleCatalogData.templatesForBrand(b.name).firstOrNull()?.let { t ->
                                        selectedModel = t.model
                                        selectedGeneration = t.generation
                                        selectedTrim = t.trimVersion
                                        selectedDisplacement = t.displacement
                                        selectedEngineCode = t.engineCode
                                        selectedFuel = t.fuelType
                                        selectedTransmission = t.transmission
                                        selectedDrivetrain = t.drivetrain
                                    }
                                },
                                label = { Text(b.name) }
                            )
                        }
                    }

                    // Honest coverage badge
                    val hasRichSpecs = activeBrandInfo?.hasDetailedSpecs == true || matchingTemplates.isNotEmpty()
                    StatusPill(
                        text = if (hasRichSpecs) "Con fichas técnicas verificadas en plataforma"
                        else "Catálogo base activo — confirmar código de motor y manual OEM del vehículo",
                        color = if (hasRichSpecs) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        containerColor = if (hasRichSpecs) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer
                    )

                    // Quick template selector if brand has detailed models
                    if (matchingTemplates.isNotEmpty()) {
                        Text("Plataformas verificadas de $selectedBrand:", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            matchingTemplates.forEach { t ->
                                FilterChip(
                                    selected = selectedModel == t.model && selectedEngineCode == t.engineCode,
                                    onClick = {
                                        selectedModel = t.model
                                        selectedGeneration = t.generation
                                        selectedTrim = t.trimVersion
                                        selectedDisplacement = t.displacement
                                        selectedEngineCode = t.engineCode
                                        selectedFuel = t.fuelType
                                        selectedTransmission = t.transmission
                                        selectedDrivetrain = t.drivetrain
                                    },
                                    label = { Text("${t.model} (${t.yearFrom}-${t.yearTo})") }
                                )
                            }
                        }

                        val activeTpl = matchingTemplates.firstOrNull { it.model == selectedModel }
                        if (activeTpl != null) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Diferencias entre versiones:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text(activeTpl.versionDifferences, style = MaterialTheme.typography.bodySmall)
                                    Text("Nota técnica: ${activeTpl.dataCoverageNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    Text("2. Año (2000–2026) y Especificación exacta", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (2026 downTo 2000).forEach { y ->
                            FilterChip(
                                selected = selectedYear == y,
                                onClick = { selectedYear = y },
                                label = { Text(y.toString()) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = selectedModel, onValueChange = { selectedModel = it }, label = { Text("Modelo") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = selectedGeneration, onValueChange = { selectedGeneration = it }, label = { Text("Generación") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = selectedTrim, onValueChange = { selectedTrim = it }, label = { Text("Versión / Trim") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = selectedDisplacement, onValueChange = { selectedDisplacement = it }, label = { Text("Cilindrada / Motor") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = selectedEngineCode, onValueChange = { selectedEngineCode = it }, label = { Text("Código de motor") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = selectedFuel, onValueChange = { selectedFuel = it }, label = { Text("Combustible") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = selectedTransmission, onValueChange = { selectedTransmission = it }, label = { Text("Transmisión") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = selectedDrivetrain, onValueChange = { selectedDrivetrain = it }, label = { Text("Tracción") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = mileageInput, onValueChange = { mileageInput = it.filter(Char::isDigit) }, label = { Text("Kilometraje actual") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = nicknameInput, onValueChange = { nicknameInput = it }, label = { Text("Apodo (ej. Mi Pickup)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }

                    Button(
                        onClick = {
                            onSaveVehicle(
                                VehicleProfileEntity(
                                    nickname = nicknameInput.trim(),
                                    country = activeBrandInfo?.country ?: selectedRegion,
                                    brand = selectedBrand.trim(),
                                    model = selectedModel.trim().ifBlank { "Modelo" },
                                    year = selectedYear,
                                    generation = selectedGeneration.trim(),
                                    trimVersion = selectedTrim.trim(),
                                    engineDisplacement = selectedDisplacement.trim(),
                                    engineCode = selectedEngineCode.trim(),
                                    fuelType = selectedFuel.trim(),
                                    transmission = selectedTransmission.trim(),
                                    drivetrain = selectedDrivetrain.trim(),
                                    vin = vinInput.trim(),
                                    mileageKm = mileageInput.toIntOrNull() ?: 0,
                                    isActive = true
                                )
                            )
                            onDoneNavigateBack()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_vehicle_button")
                    ) {
                        Text("Guardar y activar vehículo en Mi Garaje")
                    }
                }
            }
        }
    }

    if (showAddCatalogDialog) {
        var cBrand by remember { mutableStateOf("") }
        var cModel by remember { mutableStateOf("") }
        var cCountry by remember { mutableStateOf("") }
        var cEngine by remember { mutableStateOf("") }
        var cOil by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddCatalogDialog = false },
            title = { Text("Ampliar base de datos local") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Agrega cualquier nueva marca o modelo sin reconstruir la aplicación.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = cBrand, onValueChange = { cBrand = it }, label = { Text("Marca / Fabricante") }, singleLine = true)
                    OutlinedTextField(value = cModel, onValueChange = { cModel = it }, label = { Text("Modelo") }, singleLine = true)
                    OutlinedTextField(value = cCountry, onValueChange = { cCountry = it }, label = { Text("País de origen") }, singleLine = true)
                    OutlinedTextField(value = cEngine, onValueChange = { cEngine = it }, label = { Text("Código y cilindrada motor") }, singleLine = true)
                    OutlinedTextField(value = cOil, onValueChange = { cOil = it }, label = { Text("Aceite recomendado (manual)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (cBrand.isNotBlank() && cModel.isNotBlank()) {
                            onAddCustomCatalog(
                                CustomCatalogVehicleEntity(
                                    region = "Personalizada",
                                    country = cCountry.ifBlank { "Personalizado" },
                                    brand = cBrand.trim(),
                                    model = cModel.trim(),
                                    yearFrom = 2000,
                                    yearTo = 2026,
                                    generation = "Personalizada",
                                    trimVersion = "Estándar",
                                    engineCode = cEngine.ifBlank { "Por confirmar" },
                                    displacement = cEngine.ifBlank { "Por confirmar" },
                                    fuelType = "Gasolina",
                                    transmission = "Manual / Automática",
                                    drivetrain = "FWD/AWD",
                                    oilSpec = cOil.ifBlank { "Consultar manual" },
                                    notes = "Agregado por el usuario en base local Room"
                                )
                            )
                            selectedBrand = cBrand.trim()
                            selectedModel = cModel.trim()
                            showAddCatalogDialog = false
                        }
                    }
                ) { Text("Guardar en catálogo") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCatalogDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
