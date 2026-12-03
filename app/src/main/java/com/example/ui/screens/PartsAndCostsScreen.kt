package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.AcademyAndSalvadorData
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import java.util.Locale

@Composable
fun PartsAndCostsScreen(
    currencyCode: String,
    onCurrencyChange: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Repuestos El Salvador", "Calculadora de Costos")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = tabIndex == idx, onClick = { tabIndex = idx }, text = { Text(label) })
            }
        }
        when (tabIndex) {
            0 -> SalvadorPartsTab()
            1 -> CostCalculatorTab(currencyCode, onCurrencyChange)
        }
    }
}

@Composable
private fun SalvadorPartsTab() {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todas") }

    val categories = listOf("Todas", "Sensores", "Aceites y Filtros", "Bobinas y Encendido", "Frenos", "Bombas", "Transmisiones", "Componentes Eléctricos", "Herramientas")
    val filteredParts = remember(query, selectedCategory) {
        AcademyAndSalvadorData.partsCatalog.filter { p ->
            (selectedCategory == "Todas" || p.category == selectedCategory) &&
                (query.isBlank() || p.name.contains(query, true) || p.compatibilityExample.contains(query, true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Repuestos y Compras en El Salvador",
                subtitle = "País inicial: El Salvador (USD). Compara calidad Original OEM, Equivalente y Alternativo"
            )
            Spacer(modifier = Modifier.height(6.dp))
            StatusPill(
                text = "Sin precios inventados ni stock ficticio: verifica existencia y cotización por VIN directo con el proveedor",
                color = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                label = { Text("Buscar sensores, filtros, aceites, frenos, bombas...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true, modifier = Modifier.fillMaxWidth().testTag("sv_parts_search")
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.forEach { cat ->
                    FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                }
            }
        }

        items(filteredParts, key = { it.id }) { part ->
            val providers = AcademyAndSalvadorData.salvadorSuppliers.filter { it.id in part.supplierIds }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(part.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Compatibilidad ejemplo: ${part.compatibilityExample}", style = MaterialTheme.typography.bodySmall)
                    Text("• Original (OEM): ${part.oemBrandNote}", style = MaterialTheme.typography.bodySmall)
                    Text("• Equivalente (Tier-1): ${part.equivalentBrands}", style = MaterialTheme.typography.bodySmall)
                    Text("• Alternativo: ${part.alternativeBrands}", style = MaterialTheme.typography.bodySmall)
                    Text("Garantía típica: ${part.warrantyTypical}", style = MaterialTheme.typography.labelSmall)
                    Text("Rango referencial: ${part.referencePriceRangeUsd}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Text("Consultar en: ${providers.joinToString(", ") { it.name }}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            Text("Directorio de Proveedores en El Salvador", style = MaterialTheme.typography.titleLarge)
        }
        items(AcademyAndSalvadorData.salvadorSuppliers, key = { it.id }) { sup ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(sup.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${sup.city} — ${sup.addressSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("Especialidades: ${sup.specialties.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Calidades: ${sup.gradesOffered.joinToString(" | ")}", style = MaterialTheme.typography.labelSmall)
                    Text(sup.verificationNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${sup.phone}")))
                        }) {
                            Icon(Icons.Filled.Call, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(sup.phone)
                        }
                        OutlinedButton(onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(sup.websiteUrl)))
                        }) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sitio web")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CostCalculatorTab(
    currencyCode: String,
    onCurrencyChange: (String) -> Unit
) {
    val currencies = mapOf(
        "USD" to "$ (El Salvador / EE.UU.)",
        "GTQ" to "Q (Guatemala)",
        "HNL" to "L (Honduras)",
        "NIO" to "C$ (Nicaragua)",
        "CRC" to "₡ (Costa Rica)",
        "MXN" to "MX$ (México)",
        "COP" to "COP$ (Colombia)",
        "EUR" to "€ (Europa)"
    )

    var partsCost by remember { mutableStateOf("65.00") }
    var toolsCost by remember { mutableStateOf("25.00") }
    var consumablesCost by remember { mutableStateOf("10.00") }
    var shopLaborCost by remember { mutableStateOf("75.00") }
    var shopPartsMarkup by remember { mutableStateOf("85.00") }

    val p = partsCost.toDoubleOrNull() ?: 0.0
    val t = toolsCost.toDoubleOrNull() ?: 0.0
    val c = consumablesCost.toDoubleOrNull() ?: 0.0
    val labor = shopLaborCost.toDoubleOrNull() ?: 0.0
    val shopParts = shopPartsMarkup.toDoubleOrNull() ?: p

    val diyTotal = p + t + c
    val shopTotal = shopParts + labor
    val savings = (shopTotal - diyTotal)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Calculadora de Costos y Ahorro", "Compara reparación por cuenta propia (DIY) frente a taller externo")
        }
        item {
            Text("Moneda del país:", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                currencies.forEach { (code, label) ->
                    FilterChip(
                        selected = currencyCode == code,
                        onClick = { onCurrencyChange(code) },
                        label = { Text("$code — $label") }
                    )
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = partsCost, onValueChange = { partsCost = it }, label = { Text("Precio de piezas ($currencyCode)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = toolsCost, onValueChange = { toolsCost = it }, label = { Text("Herramientas necesarias ($currencyCode)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = consumablesCost, onValueChange = { consumablesCost = it }, label = { Text("Consumibles / líquidos ($currencyCode)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = shopPartsMarkup, onValueChange = { shopPartsMarkup = it }, label = { Text("Piezas cotizadas en taller ($currencyCode)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = shopLaborCost, onValueChange = { shopLaborCost = it }, label = { Text("Mano de obra en taller ($currencyCode)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Por cuenta propia (DIY):", style = MaterialTheme.typography.titleSmall)
                        Text("$currencyCode ${String.format(Locale.US, "%.2f", diyTotal)}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Reparación en taller:", style = MaterialTheme.typography.titleSmall)
                        Text("$currencyCode ${String.format(Locale.US, "%.2f", shopTotal)}", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Ahorro estimado:", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "$currencyCode ${String.format(Locale.US, "%.2f", savings)}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (savings >= 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        "Nota: Las herramientas compradas permanecen en tu taller para futuras reparaciones, aumentando el ahorro real en próximos mantenimientos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
