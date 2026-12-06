package app.solarsketch.android.solarsketch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solarsketch.android.solarsketch.core.BatteryChemistry
import app.solarsketch.android.solarsketch.core.ControllerType
import app.solarsketch.android.solarsketch.core.LoadCategory
import app.solarsketch.android.solarsketch.core.PowerType
import app.solarsketch.android.solarsketch.core.SolarSketchEngine
import app.solarsketch.android.solarsketch.data.AppliancePresetEntity
import app.solarsketch.android.solarsketch.data.BatteryEntity
import app.solarsketch.android.solarsketch.data.ChargeControllerEntity
import app.solarsketch.android.solarsketch.data.InverterEntity
import app.solarsketch.android.solarsketch.data.SolarPanelEntity
import app.solarsketch.android.solarsketch.io.DuplicateStrategy
import app.solarsketch.android.solarsketch.io.EquipmentCatalogType
import app.solarsketch.android.solarsketch.io.ImportPreviewResult
import app.solarsketch.android.ui.theme.DangerRed
import app.solarsketch.android.ui.theme.ForestDark
import app.solarsketch.android.ui.theme.ForestPrimary
import app.solarsketch.android.ui.theme.SolarAmberDark
import app.solarsketch.android.ui.theme.TabularNumeralStyle
import java.util.UUID

@Composable
fun EquipmentLibraryScreen(
    appliances: List<AppliancePresetEntity>,
    panels: List<SolarPanelEntity>,
    batteries: List<BatteryEntity>,
    inverters: List<InverterEntity>,
    controllers: List<ChargeControllerEntity>,
    currencySymbol: String,
    onSaveAppliance: (AppliancePresetEntity) -> Unit,
    onDeleteAppliance: (String) -> Unit,
    onSavePanel: (SolarPanelEntity) -> Unit,
    onDeletePanel: (String) -> Unit,
    onSaveBattery: (BatteryEntity) -> Unit,
    onDeleteBattery: (String) -> Unit,
    onSaveInverter: (InverterEntity) -> Unit,
    onDeleteInverter: (String) -> Unit,
    onSaveController: (ChargeControllerEntity) -> Unit,
    onDeleteController: (String) -> Unit,
    onRequestImportJsonOrCsv: (EquipmentCatalogType) -> Unit,
    onRequestExportJson: () -> Unit,
    onRequestSampleCsv: (EquipmentCatalogType) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableStateOf(EquipmentCatalogType.PANELS) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Equipment Library",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Import custom JSON / CSV specs offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("equipment_io_menu_button")
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Import and Export options")
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Import JSON / ${activeTab.label} CSV") },
                            leadingIcon = { Icon(Icons.Default.FileUpload, null) },
                            onClick = {
                                menuExpanded = false
                                onRequestImportJsonOrCsv(activeTab)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Export Full Catalog (JSON)") },
                            leadingIcon = { Icon(Icons.Default.FileDownload, null) },
                            onClick = {
                                menuExpanded = false
                                onRequestExportJson()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Save Sample ${activeTab.label} CSV Template") },
                            leadingIcon = { Icon(Icons.Default.Download, null) },
                            onClick = {
                                menuExpanded = false
                                onRequestSampleCsv(activeTab)
                            }
                        )
                    }
                }
            }

            // Segmented Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EquipmentCatalogType.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { activeTab = tab }
                            .testTag("equipment_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeTab) {
                    EquipmentCatalogType.APPLIANCES -> {
                        items(appliances, key = { it.id }) { a ->
                            EquipmentSpecCard(
                                title = a.name,
                                subtitle = "${a.powerType} · ${a.category} · ${SolarSketchEngine.fmt0(a.watts)}W (surge ${SolarSketchEngine.fmt0(a.surgeWatts)}W) · ${SolarSketchEngine.fmt1(a.defaultHoursPerDay)}h @ ${(a.defaultDutyCycle * 100).toInt()}%",
                                badge = "${SolarSketchEngine.fmt0(a.watts)}W",
                                onDelete = { onDeleteAppliance(a.id) }
                            )
                        }
                    }
                    EquipmentCatalogType.PANELS -> {
                        items(panels, key = { it.id }) { p ->
                            val cost = p.unitCost?.let { " · $currencySymbol${SolarSketchEngine.fmt0(it)}" } ?: ""
                            EquipmentSpecCard(
                                title = "${p.manufacturer} ${p.model}",
                                subtitle = "Vmp ${p.vmp}V · Imp ${p.imp}A · Voc ${p.voc}V · Isc ${p.isc}A · β ${p.vocTempCoeffPctPerC}%/°C$cost",
                                badge = "${SolarSketchEngine.fmt0(p.ratedWatts)}W",
                                onDelete = { onDeletePanel(p.id) }
                            )
                        }
                    }
                    EquipmentCatalogType.BATTERIES -> {
                        items(batteries, key = { it.id }) { b ->
                            val cost = b.unitCost?.let { " · $currencySymbol${SolarSketchEngine.fmt0(it)}" } ?: ""
                            EquipmentSpecCard(
                                title = "${b.manufacturer} ${b.model}",
                                subtitle = "${b.chemistry} · ${b.nominalVoltage}V · DoD ${(b.recommendedMaxDoD * 100).toInt()}% · Eff ${(b.roundTripEfficiency * 100).toInt()}%$cost",
                                badge = "${SolarSketchEngine.fmt0(b.capacityAh)}Ah",
                                onDelete = { onDeleteBattery(b.id) }
                            )
                        }
                    }
                    EquipmentCatalogType.INVERTERS -> {
                        items(inverters, key = { it.id }) { inv ->
                            val cost = inv.unitCost?.let { " · $currencySymbol${SolarSketchEngine.fmt0(it)}" } ?: ""
                            EquipmentSpecCard(
                                title = "${inv.manufacturer} ${inv.model}",
                                subtitle = "${inv.dcInputVoltageTier}V DC · Surge ${SolarSketchEngine.fmt0(inv.surgeWatts)}W · Eff ${(inv.efficiency * 100).toInt()}% · Idle ${SolarSketchEngine.fmt0(inv.idleDrawWatts)}W$cost",
                                badge = "${SolarSketchEngine.fmt0(inv.continuousWatts)}W",
                                onDelete = { onDeleteInverter(inv.id) }
                            )
                        }
                    }
                    EquipmentCatalogType.CONTROLLERS -> {
                        items(controllers, key = { it.id }) { cc ->
                            val cost = cc.unitCost?.let { " · $currencySymbol${SolarSketchEngine.fmt0(it)}" } ?: ""
                            EquipmentSpecCard(
                                title = "${cc.manufacturer} ${cc.model}",
                                subtitle = "${cc.type} · Max Voc ${SolarSketchEngine.fmt0(cc.maxPvVoc)}V · Bus ${cc.supportedVoltageTiersCsv}V · Eff ${(cc.efficiency * 100).toInt()}%$cost",
                                badge = "${SolarSketchEngine.fmt0(cc.maxChargeAmps)}A",
                                onDelete = { onDeleteController(cc.id) }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_equipment_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add custom ${activeTab.label}")
        }
    }

    if (showAddDialog) {
        AddEquipmentItemDialog(
            type = activeTab,
            onDismiss = { showAddDialog = false },
            onSaveAppliance = { onSaveAppliance(it); showAddDialog = false },
            onSavePanel = { onSavePanel(it); showAddDialog = false },
            onSaveBattery = { onSaveBattery(it); showAddDialog = false },
            onSaveInverter = { onSaveInverter(it); showAddDialog = false },
            onSaveController = { onSaveController(it); showAddDialog = false }
        )
    }
}

@Composable
private fun EquipmentSpecCard(
    title: String,
    subtitle: String,
    badge: String,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = badge,
                    style = TabularNumeralStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = TabularNumeralStyle.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete item", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/**
 * Interactive Pre-Import Validation & Preview Dialog (PRD FR-09.2).
 */
@Composable
fun ImportValidationPreviewDialog(
    preview: ImportPreviewResult,
    onDismiss: () -> Unit,
    onConfirmImport: (DuplicateStrategy) -> Unit
) {
    var strategy by remember { mutableStateOf(DuplicateStrategy.OVERWRITE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import Preview (${preview.sourceFormat})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Catalog: ${preview.catalogName}",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Valid records found: ${preview.totalValidRecords} " +
                        "(Appliances: ${preview.appliances.size}, Panels: ${preview.panels.size}, Batteries: ${preview.batteries.size}, Inverters: ${preview.inverters.size}, Controllers: ${preview.controllers.size}, Projects: ${preview.projects.size})",
                    style = MaterialTheme.typography.bodySmall
                )

                if (preview.issues.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        text = "Validation Issues (${preview.errorCount} errors, ${preview.warningCount} warnings):",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (preview.errorCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                    )
                    LazyColumn(modifier = Modifier.height(110.dp)) {
                        items(preview.issues) { issue ->
                            Text(
                                text = "• ${issue.message}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (issue.isWarning) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                if (preview.totalValidRecords > 0) {
                    HorizontalDivider()
                    Text("If duplicate ID exists:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DuplicateStrategy.entries.forEach { s ->
                            FilterChip(
                                selected = strategy == s,
                                onClick = { strategy = s },
                                label = { Text(s.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmImport(strategy) },
                enabled = preview.totalValidRecords > 0,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) { Text("Import ${preview.totalValidRecords}") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddEquipmentItemDialog(
    type: EquipmentCatalogType,
    onDismiss: () -> Unit,
    onSaveAppliance: (AppliancePresetEntity) -> Unit,
    onSavePanel: (SolarPanelEntity) -> Unit,
    onSaveBattery: (BatteryEntity) -> Unit,
    onSaveInverter: (InverterEntity) -> Unit,
    onSaveController: (ChargeControllerEntity) -> Unit
) {
    var field1 by remember { mutableStateOf("") } // Name or Manufacturer
    var field2 by remember { mutableStateOf("") } // Model
    var num1 by remember { mutableStateOf("200") } // Watts / Ah / ContW / MaxVoc
    var num2 by remember { mutableStateOf("24") } // Voc / VoltageTier / SurgeW / MaxAmps
    var num3 by remember { mutableStateOf("") } // Optional unitCost

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom ${type.label.dropLast(1)}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = field1,
                    onValueChange = { field1 = it },
                    label = { Text(if (type == EquipmentCatalogType.APPLIANCES) "Appliance Name" else "Manufacturer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (type != EquipmentCatalogType.APPLIANCES) {
                    OutlinedTextField(
                        value = field2,
                        onValueChange = { field2 = it },
                        label = { Text("Model Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = num1,
                    onValueChange = { num1 = it },
                    label = {
                        Text(
                            when (type) {
                                EquipmentCatalogType.APPLIANCES -> "Running Watts (W)"
                                EquipmentCatalogType.PANELS -> "Rated Power (W)"
                                EquipmentCatalogType.BATTERIES -> "Capacity (Ah)"
                                EquipmentCatalogType.INVERTERS -> "Continuous Watts (W)"
                                EquipmentCatalogType.CONTROLLERS -> "Max PV Voc (V)"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = num2,
                    onValueChange = { num2 = it },
                    label = {
                        Text(
                            when (type) {
                                EquipmentCatalogType.APPLIANCES -> "Surge Watts (W)"
                                EquipmentCatalogType.PANELS -> "Open-Circuit Voltage Voc (V)"
                                EquipmentCatalogType.BATTERIES -> "Voltage Tier (12 / 24 / 48)"
                                EquipmentCatalogType.INVERTERS -> "DC Input Voltage (12 / 24 / 48)"
                                EquipmentCatalogType.CONTROLLERS -> "Max Charge Current (A)"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (type != EquipmentCatalogType.APPLIANCES) {
                    OutlinedTextField(
                        value = num3,
                        onValueChange = { num3 = it },
                        label = { Text("Unit Cost (Optional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v1 = num1.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0
                    val v2 = num2.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 24.0
                    val cost = num3.toDoubleOrNull()
                    when (type) {
                        EquipmentCatalogType.APPLIANCES -> onSaveAppliance(
                            AppliancePresetEntity(
                                id = "app-${UUID.randomUUID()}",
                                name = field1.trim().ifBlank { "Custom Appliance" },
                                category = LoadCategory.OTHER.name,
                                powerType = PowerType.DC.name,
                                watts = v1,
                                surgeWatts = v2.coerceAtLeast(v1),
                                defaultHoursPerDay = 2.0,
                                defaultDutyCycle = 1.0,
                                isBuiltIn = false
                            )
                        )
                        EquipmentCatalogType.PANELS -> onSavePanel(
                            SolarPanelEntity(
                                id = "panel-${UUID.randomUUID()}",
                                manufacturer = field1.trim().ifBlank { "Custom" },
                                model = field2.trim().ifBlank { "${v1.toInt()}W Panel" },
                                ratedWatts = v1,
                                vmp = v2 * 0.82,
                                imp = v1 / (v2 * 0.82),
                                voc = v2,
                                isc = (v1 / (v2 * 0.82)) * 1.06,
                                vocTempCoeffPctPerC = -0.30,
                                unitCost = cost
                            )
                        )
                        EquipmentCatalogType.BATTERIES -> {
                            val tier = v2.toInt().takeIf { it in listOf(12, 24, 48) } ?: 12
                            onSaveBattery(
                                BatteryEntity(
                                    id = "batt-${UUID.randomUUID()}",
                                    manufacturer = field1.trim().ifBlank { "Custom" },
                                    model = field2.trim().ifBlank { "${tier}V ${v1.toInt()}Ah LiFePO4" },
                                    chemistry = BatteryChemistry.LIFEPO4.name,
                                    nominalVoltage = BatteryChemistry.LIFEPO4.nominalVoltageForTier(tier, true),
                                    voltageTier = tier,
                                    capacityAh = v1,
                                    recommendedMaxDoD = 0.80,
                                    roundTripEfficiency = 0.95,
                                    unitCost = cost
                                )
                            )
                        }
                        EquipmentCatalogType.INVERTERS -> {
                            val tier = v2.toInt().takeIf { it in listOf(12, 24, 48) } ?: 12
                            onSaveInverter(
                                InverterEntity(
                                    id = "inv-${UUID.randomUUID()}",
                                    manufacturer = field1.trim().ifBlank { "Custom" },
                                    model = field2.trim().ifBlank { "${tier}V ${v1.toInt()}W Pure Sine" },
                                    dcInputVoltageTier = tier,
                                    continuousWatts = v1,
                                    continuousVA = v1 * 1.1,
                                    surgeWatts = v1 * 2.0,
                                    efficiency = 0.91,
                                    idleDrawWatts = 15.0,
                                    unitCost = cost
                                )
                            )
                        }
                        EquipmentCatalogType.CONTROLLERS -> onSaveController(
                            ChargeControllerEntity(
                                id = "cc-${UUID.randomUUID()}",
                                manufacturer = field1.trim().ifBlank { "Custom" },
                                model = field2.trim().ifBlank { "MPPT ${v1.toInt()}V/${v2.toInt()}A" },
                                type = ControllerType.MPPT.name,
                                maxPvVoc = v1,
                                maxChargeAmps = v2,
                                supportedVoltageTiersCsv = "12,24,48",
                                efficiency = 0.96,
                                unitCost = cost
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
