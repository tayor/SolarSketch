package app.solarsketch.android.solarsketch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solarsketch.android.solarsketch.core.BatteryChemistry
import app.solarsketch.android.solarsketch.core.CalculationReport
import app.solarsketch.android.solarsketch.core.ControllerType
import app.solarsketch.android.solarsketch.core.FormulaStep
import app.solarsketch.android.solarsketch.core.SolarSketchEngine
import app.solarsketch.android.solarsketch.core.VoltageAdvisory
import app.solarsketch.android.solarsketch.core.VoltageTierReport
import app.solarsketch.android.solarsketch.data.AppSettings
import app.solarsketch.android.solarsketch.data.BatteryEntity
import app.solarsketch.android.solarsketch.data.ChargeControllerEntity
import app.solarsketch.android.solarsketch.data.ProjectEntity
import app.solarsketch.android.solarsketch.data.SeedCatalogs
import app.solarsketch.android.solarsketch.data.SolarPanelEntity
import app.solarsketch.android.solarsketch.data.SystemAssumptionsEntity
import app.solarsketch.android.solarsketch.data.TemperatureUnit
import app.solarsketch.android.solarsketch.ui.components.BatteryCellRowGraphic
import app.solarsketch.android.solarsketch.ui.components.FormulaTriggerCard
import app.solarsketch.android.solarsketch.ui.components.PreliminaryDisclaimerBanner
import app.solarsketch.android.solarsketch.ui.components.SolarPanelArrayGraphic
import app.solarsketch.android.ui.theme.DangerRed
import app.solarsketch.android.ui.theme.ForestDark
import app.solarsketch.android.ui.theme.ForestPrimary
import app.solarsketch.android.ui.theme.InfoBlue
import app.solarsketch.android.ui.theme.InfoBlueContainer
import app.solarsketch.android.ui.theme.OnInfoBlueContainer
import app.solarsketch.android.ui.theme.SageMuted
import app.solarsketch.android.ui.theme.SolarAmber
import app.solarsketch.android.ui.theme.SolarAmberDark
import app.solarsketch.android.ui.theme.TabularNumeralStyle
import kotlin.math.roundToInt

// =============================================================================
// TAB 2: BATTERY SIZING (Matches Mockup #3)
// =============================================================================
@Composable
fun BatteryTab(
    project: ProjectEntity,
    assumptions: SystemAssumptionsEntity,
    report: CalculationReport,
    batteries: List<BatteryEntity>,
    settings: AppSettings,
    onChangeChemistry: (BatteryChemistry) -> Unit,
    onUpdateAssumptions: ((SystemAssumptionsEntity) -> SystemAssumptionsEntity) -> Unit,
    onSelectBattery: (String?) -> Unit,
    onOpenFormula: (FormulaStep?) -> Unit
) {
    val chem = runCatching { BatteryChemistry.valueOf(assumptions.batteryChemistry) }
        .getOrDefault(BatteryChemistry.LIFEPO4)
    val batt = report.battery
    var chemMenuExpanded by remember { mutableStateOf(false) }
    var showAdjustParams by remember { mutableStateOf(false) }
    var showBatteryPicker by remember { mutableStateOf(false) }

    val displayTemp = if (settings.temperatureUnit == TemperatureUnit.FAHRENHEIT) {
        "${(assumptions.minAmbientTempC * 9.0 / 5.0 + 32.0).roundToInt()} °F"
    } else {
        "${assumptions.minAmbientTempC.roundToInt()} °C"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Chemistry Dropdown Pill matching Mockup #3
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { chemMenuExpanded = true }
                        .testTag("battery_chemistry_dropdown")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = chem.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Icon(Icons.Default.ExpandMore, contentDescription = "Select chemistry")
                    }
                }
                DropdownMenu(expanded = chemMenuExpanded, onDismissRequest = { chemMenuExpanded = false }) {
                    BatteryChemistry.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text("${option.displayName} (DoD ${(option.defaultDoD * 100).toInt()}%)") },
                            onClick = {
                                chemMenuExpanded = false
                                onChangeChemistry(option)
                            }
                        )
                    }
                }
            }
        }

        // 3-Column Autonomy / DoD / Temp Metric Strip matching Mockup #3
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showAdjustParams = !showAdjustParams },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Autonomy", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = SolarSketchEngine.fmt1(assumptions.daysOfAutonomy),
                                style = TabularNumeralStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            )
                            Text("days", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Box(Modifier.width(1.dp).height(44.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)))
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("DoD", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${(assumptions.maxDoD * 100).roundToInt()}%",
                                style = TabularNumeralStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            )
                            Text("max", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Box(Modifier.width(1.dp).height(44.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)))
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Temp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = displayTemp,
                                style = TabularNumeralStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            )
                            Text("k=${SolarSketchEngine.fmt2(assumptions.tempCapacityFactor)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Expandable Sliders right underneath for instant <16ms tuning!
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    Spacer(Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Autonomy: ${SolarSketchEngine.fmt1(assumptions.daysOfAutonomy)} days", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = assumptions.daysOfAutonomy.toFloat().coerceIn(0.5f, 10.0f),
                            onValueChange = { v ->
                                onUpdateAssumptions { it.copy(daysOfAutonomy = (v * 2f).roundToInt() / 2.0) }
                            },
                            valueRange = 0.5f..10.0f
                        )
                        Text("Max Depth of Discharge (DoD): ${(assumptions.maxDoD * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = assumptions.maxDoD.toFloat().coerceIn(0.20f, 0.95f),
                            onValueChange = { v ->
                                onUpdateAssumptions { it.copy(maxDoD = (v * 20f).roundToInt() / 20.0) }
                            },
                            valueRange = 0.20f..0.95f
                        )
                        Text("Min Operating Temp: $displayTemp (Derate factor ${SolarSketchEngine.fmt2(assumptions.tempCapacityFactor)})", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = assumptions.minAmbientTempC.toFloat().coerceIn(-20f, 40f),
                            onValueChange = { cVal ->
                                val roundedC = cVal.roundToInt().toDouble()
                                val kTemp = SolarSketchEngine.suggestedTempCapacityFactor(chem, roundedC)
                                onUpdateAssumptions { it.copy(minAmbientTempC = roundedC, tempCapacityFactor = kTemp) }
                            },
                            valueRange = -20f..40f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Use LiFePO4 cell nominal (${SolarSketchEngine.fmtV(chem.nominalVoltageForTier(project.activeVoltageTier, true))})",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Switch(
                                checked = assumptions.useChemistryNominalVoltage,
                                onCheckedChange = { useChem -> onUpdateAssumptions { it.copy(useChemistryNominalVoltage = useChem) } },
                                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }

        // Cold-Charging Safety Notice for LiFePO4 < 0°C (FR-04.3)
        if (batt.coldChargingWarning) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = "Cold charging warning", tint = MaterialTheme.colorScheme.error)
                        Text(
                            text = "LiFePO4 cells must NOT be charged below 0°C (32°F) without low-temperature BMS cutoff or self-heating batteries.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Hero Gross Battery Capacity Sage Card matching Mockup #3
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_BATTERY_GROSS]) }
                    .testTag("battery_hero_kpi_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BatteryChargingFull,
                        contentDescription = "Battery bank",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(52.dp)
                    )
                    Column {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = SolarSketchEngine.fmt0(batt.grossWh),
                                style = TabularNumeralStyle.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Wh",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        Text(
                            text = "= ${SolarSketchEngine.fmt0(batt.requiredAh)} Ah @ ${SolarSketchEngine.fmtV(batt.nominalVoltage)}",
                            style = TabularNumeralStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "Usable: ${SolarSketchEngine.fmt0(batt.usableWh)} Wh",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }

        // Configuration Ns × Np Visual Battery Bank Card matching Mockup #3
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Configuration", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "${batt.seriesCount}S × ${batt.parallelCount}P  (${batt.totalUnits} × ${SolarSketchEngine.fmt0(batt.unitCapacityAh)}Ah)",
                                style = TabularNumeralStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        OutlinedButton(
                            onClick = { showBatteryPicker = true },
                            modifier = Modifier.testTag("select_battery_model_button")
                        ) {
                            Text(if (batt.selectedBattery != null) "Change Unit" else "Pick Unit")
                        }
                    }

                    if (!batt.voltageCompatible) {
                        Text(
                            text = "Selected battery module (${batt.selectedBattery?.voltageTier}V) cannot be configured for a ${project.activeVoltageTier}V bus. Choose a compatible unit.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (batt.totalUnits > 0) {
                        BatteryCellRowGraphic(count = batt.totalUnits)
                        Text(
                            text = buildString {
                                append("Actual Bank: ${SolarSketchEngine.fmt0(batt.actualGrossWh)} Wh gross")
                                batt.actualAutonomyDays?.let {
                                    append(" · ${SolarSketchEngine.fmt1(it)} days actual autonomy")
                                }
                            },
                            style = TabularNumeralStyle.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        batt.selectedBattery?.let { spec ->
                            Text(
                                text = "Selected: ${spec.manufacturer} ${spec.model}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (batt.dischargeCurrentWarning) {
                            Text(
                                text = "Warning: Peak DC load current exceeds bank continuous discharge rating!",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        // Glass-Box Formula Trigger Card matching Mockup #3
        item {
            FormulaTriggerCard(
                label = "Assumptions & Formula",
                onClick = { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_BATTERY_GROSS]) }
            )
        }

        item {
            PreliminaryDisclaimerBanner()
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showBatteryPicker) {
        AlertDialog(
            onDismissRequest = { showBatteryPicker = false },
            title = { Text("Select Battery Module") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OutlinedButton(
                            onClick = {
                                onSelectBattery(null)
                                showBatteryPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Generic 12V 100Ah Unit") }
                    }
                    items(batteries, key = { it.id }) { spec ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (spec.id == project.selectedBatteryId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectBattery(spec.id)
                                    showBatteryPicker = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${spec.manufacturer} ${spec.model}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${spec.nominalVoltage}V (${spec.voltageTier}V tier) · ${SolarSketchEngine.fmt0(spec.capacityAh)}Ah · ${spec.chemistry}",
                                    style = TabularNumeralStyle.copy(fontSize = 11.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBatteryPicker = false }) { Text("Close") } }
        )
    }
}

// =============================================================================
// TAB 3: SOLAR ARRAY & CHARGE CONTROLLER SIZING (Matches Mockup #4)
// =============================================================================
@Composable
fun SolarTab(
    project: ProjectEntity,
    assumptions: SystemAssumptionsEntity,
    report: CalculationReport,
    panels: List<SolarPanelEntity>,
    controllers: List<ChargeControllerEntity>,
    settings: AppSettings,
    onUpdateAssumptions: ((SystemAssumptionsEntity) -> SystemAssumptionsEntity) -> Unit,
    onChangeControllerType: (ControllerType) -> Unit,
    onSelectPanel: (String?) -> Unit,
    onSelectController: (String?) -> Unit,
    onOpenFormula: (FormulaStep?) -> Unit
) {
    val solar = report.solar
    val ccType = runCatching { ControllerType.valueOf(assumptions.controllerType) }.getOrDefault(ControllerType.MPPT)
    val displayArrayW = solar.actualArrayWatts.coerceAtLeast(solar.minArrayWatts)

    var showPshGuide by remember { mutableStateOf(false) }
    var showPanelPicker by remember { mutableStateOf(false) }
    var showControllerPicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Top Split matching Mockup #4: Solar Array Wattage + Panel Canvas LEFT, PSH / Derate / MPPT RIGHT
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Hero Column
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_SOLAR_ARRAY]) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${SolarSketchEngine.fmt0(displayArrayW)} W",
                            style = TabularNumeralStyle.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Solar Array",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        SolarPanelArrayGraphic(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                        )
                        if (solar.selectedPanel != null) {
                            Text(
                                text = "${solar.panelCount} × ${SolarSketchEngine.fmt0(solar.selectedPanel.ratedWatts)}W (${solar.effectiveSeriesCount}S × ${solar.effectiveParallelCount}P)",
                                style = TabularNumeralStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Right Metrics Column matching Mockup #4
                    Column(
                        modifier = Modifier.weight(0.95f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showPshGuide = true }
                        ) {
                            Icon(Icons.Default.WbSunny, null, tint = SolarAmber, modifier = Modifier.size(22.dp))
                            Column {
                                Text("Peak Sun Hours", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${SolarSketchEngine.fmt1(assumptions.peakSunHours)} h/day",
                                    style = TabularNumeralStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Verified, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(22.dp))
                            Column {
                                Text("PV Derate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${(assumptions.toDomain(project.activeVoltageTier).effectivePvDerate * 100).roundToInt()}%",
                                    style = TabularNumeralStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Bolt, null, tint = SolarAmber, modifier = Modifier.size(22.dp))
                            Column {
                                Text("${ccType.label} Efficiency", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${(assumptions.controllerEff * 100).roundToInt()}%",
                                    style = TabularNumeralStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Energy Balance Card matching Mockup #4
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Daily Energy Balance", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

                    val loadKwh = report.loads.totalDailyKwh
                    val genKwh = solar.estimatedDailyHarvestWh / 1000.0
                    val deltaKwh = solar.dailySurplusOrDeficitWh / 1000.0
                    val maxKwh = maxOf(loadKwh, genKwh, 0.1)
                    val loadRatio = (loadKwh / maxKwh).toFloat().coerceIn(0f, 1f)
                    val reserveRatio = (deltaKwh.coerceAtLeast(0.0) / maxKwh).toFloat().coerceIn(0f, 1f - loadRatio)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    if (loadRatio > 0.01f) {
                                        Box(
                                            Modifier
                                                .weight(loadRatio)
                                                .fillMaxHeight()
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                    if (reserveRatio > 0.01f) {
                                        Box(
                                            Modifier
                                                .weight(reserveRatio)
                                                .fillMaxHeight()
                                                .background(SolarAmber)
                                        )
                                    }
                                    val rem = (1f - loadRatio - reserveRatio).coerceAtLeast(0f)
                                    if (rem > 0.01f) {
                                        Spacer(Modifier.weight(rem))
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("${SolarSketchEngine.fmt1(loadKwh)} kWh", style = TabularNumeralStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold))
                                    Text("(Load)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${if (deltaKwh >= 0) "+" else ""}${SolarSketchEngine.fmt1(deltaKwh)} kWh",
                                        style = TabularNumeralStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                        color = if (deltaKwh >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )
                                    Text(if (deltaKwh >= 0) "(Reserve)" else "(Deficit)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${SolarSketchEngine.fmt1(genKwh)} kWh", style = TabularNumeralStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold))
                            Text("(Generated)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Optional Winter PSH Secondary Check (FR-06.1)
                    if (solar.winterDailyHarvestWh != null && solar.winterSurplusOrDeficitWh != null) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        val wDelta = solar.winterSurplusOrDeficitWh / 1000.0
                        Text(
                            text = "Winter Check (${SolarSketchEngine.fmt1(assumptions.winterPshOptional ?: 0.0)}h PSH): ${SolarSketchEngine.fmt1(solar.winterDailyHarvestWh / 1000.0)} kWh/d (${if (wDelta >= 0) "+" else ""}${SolarSketchEngine.fmt1(wDelta)} kWh/d)",
                            style = TabularNumeralStyle.copy(fontSize = 12.sp),
                            color = if (wDelta >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // Cold Voc Check Banner matching Mockup #4!
        if (solar.coldVocVolts != null) {
            item {
                val isUnsafe = solar.coldVocSafe == false
                val bg = if (isUnsafe) MaterialTheme.colorScheme.errorContainer else InfoBlueContainer
                val fg = if (isUnsafe) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onTertiaryContainer
                val iconTint = if (isUnsafe) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_COLD_VOC]) }
                        .testTag("cold_voc_check_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = bg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isUnsafe) Icons.Default.Warning else Icons.Default.Info,
                            contentDescription = "Cold Voc safety check",
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = buildString {
                                    append("Cold Voc Check: ${SolarSketchEngine.fmt1(solar.coldVocVolts)} V")
                                    solar.controllerVocLimit?.let { limit ->
                                        append(if (isUnsafe) " (> ${SolarSketchEngine.fmt0(limit)} V LIMIT!)" else " (≤ ${SolarSketchEngine.fmt0(limit)} V limit) ✓")
                                    }
                                },
                                style = TabularNumeralStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                                color = fg
                            )
                            Text(
                                text = "At ${assumptions.minAmbientTempC.roundToInt()}°C min ambient · Tap for formula",
                                style = MaterialTheme.typography.labelSmall,
                                color = fg.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        // Interactive Controls: PSH, Derate, Controller Type, Bank Recovery
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Peak Sun Hours: ${SolarSketchEngine.fmt1(assumptions.peakSunHours)} h/day", style = MaterialTheme.typography.titleSmall)
                        TextButton(onClick = { showPshGuide = true }) { Text("PSH Guide") }
                    }
                    Slider(
                        value = assumptions.peakSunHours.toFloat().coerceIn(0.5f, 10.0f),
                        onValueChange = { v ->
                            onUpdateAssumptions { it.copy(peakSunHours = (v * 10f).roundToInt() / 10.0) }
                        },
                        valueRange = 0.5f..10.0f
                    )
                    if (solar.lowPshWarning) {
                        Text(
                            "Warning: PSH < 1.0 h/day makes standalone solar difficult without backup charging.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (solar.highPshSanityWarning) {
                        Text(
                            "Sanity Check: PSH is equivalent 1,000 W/m² hours (typically 2–6.5h), NOT total daylight hours.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                    // Controller Topology
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Controller Type", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ControllerType.entries.forEach { t ->
                                FilterChip(
                                    selected = ccType == t,
                                    onClick = { onChangeControllerType(t) },
                                    label = { Text(t.label) }
                                )
                            }
                        }
                    }

                    // Simple vs Advanced PV Derate
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "PV System Derate (${(assumptions.toDomain(project.activeVoltageTier).effectivePvDerate * 100).roundToInt()}%)",
                            style = MaterialTheme.typography.labelLarge
                        )
                        TextButton(onClick = { onUpdateAssumptions { it.copy(useDetailedPvDerate = !it.useDetailedPvDerate) } }) {
                            Text(if (assumptions.useDetailedPvDerate) "Simple Mode" else "Detailed Factors")
                        }
                    }

                    if (!assumptions.useDetailedPvDerate) {
                        Slider(
                            value = assumptions.pvDerateComposite.toFloat().coerceIn(0.55f, 1.0f),
                            onValueChange = { v -> onUpdateAssumptions { it.copy(pvDerateComposite = (v * 100f).roundToInt() / 100.0) } },
                            valueRange = 0.55f..1.0f
                        )
                    } else {
                        Text("Module Temp Loss: ${(assumptions.pvTempLossFactor * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = assumptions.pvTempLossFactor.toFloat(),
                            onValueChange = { v -> onUpdateAssumptions { it.copy(pvTempLossFactor = (v * 100).roundToInt() / 100.0) } },
                            valueRange = 0.75f..1.0f
                        )
                        Text("Soiling / Shading: ${(assumptions.pvSoilingFactor * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = assumptions.pvSoilingFactor.toFloat(),
                            onValueChange = { v -> onUpdateAssumptions { it.copy(pvSoilingFactor = (v * 100).roundToInt() / 100.0) } },
                            valueRange = 0.75f..1.0f
                        )
                        Text("Wiring & Mismatch: ${(assumptions.pvWiringMismatchFactor * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = assumptions.pvWiringMismatchFactor.toFloat(),
                            onValueChange = { v -> onUpdateAssumptions { it.copy(pvWiringMismatchFactor = (v * 100).roundToInt() / 100.0) } },
                            valueRange = 0.85f..1.0f
                        )
                    }

                    // Bank Recovery Toggle (FR-06.3)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Battery Bank Recovery Margin", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = if (assumptions.recoveryFraction > 0.0) {
                                    "Recover ${(assumptions.recoveryFraction * 100).roundToInt()}% depleted bank over ${assumptions.recoveryDays} sunny days"
                                } else {
                                    "Off — steady-state daily replacement only"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = assumptions.recoveryFraction > 0.0,
                            onCheckedChange = { on ->
                                onUpdateAssumptions { it.copy(recoveryFraction = if (on) 0.50 else 0.0) }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }

        // Panel & Charge Controller Matching + Ns × Np Stringing (FR-06.4)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Panel & Controller Matching", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Solar Panel", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = solar.selectedPanel?.let { "${it.manufacturer} ${it.model} (${SolarSketchEngine.fmt0(it.ratedWatts)}W)" }
                                    ?: "Generic sizing (${SolarSketchEngine.fmt0(solar.minArrayWatts)}W min)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        OutlinedButton(onClick = { showPanelPicker = true }) { Text("Select") }
                    }

                    if (solar.selectedPanel != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Series Panels (Ns): ${assumptions.panelSeriesCount}S", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        if (assumptions.panelSeriesCount > 1) {
                                            onUpdateAssumptions { it.copy(panelSeriesCount = it.panelSeriesCount - 1) }
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) { Text("−") }
                                OutlinedButton(
                                    onClick = {
                                        onUpdateAssumptions { it.copy(panelSeriesCount = (it.panelSeriesCount + 1).coerceAtMost(12)) }
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) { Text("+") }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Charge Controller (Min ${SolarSketchEngine.fmt0(solar.minControllerAmps)} A)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = solar.selectedController?.let { "${it.manufacturer} ${it.model}" }
                                    ?: "Generic ${ccType.label} (${SolarSketchEngine.fmt0(solar.minControllerAmps)}A min)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        OutlinedButton(onClick = { showControllerPicker = true }) { Text("Select") }
                    }

                    if (solar.controllerCurrentSafe == false) {
                        Text(
                            text = "Controller current limit (${SolarSketchEngine.fmt0(solar.selectedController?.maxChargeAmps ?: 0.0)}A) is below required ${SolarSketchEngine.fmt0(solar.minControllerAmps)}A!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item {
            FormulaTriggerCard(
                label = "Solar Array & Controller Formulas",
                onClick = { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_SOLAR_ARRAY]) }
            )
        }

        item {
            PreliminaryDisclaimerBanner()
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showPshGuide) {
        AlertDialog(
            onDismissRequest = { showPshGuide = false },
            title = { Text("Offline Peak Sun Hours (PSH) Reference") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "PSH equals equivalent hours at 1,000 W/m² irradiance (NOT total daylight hours). Rough reference only — consult local irradiance tables & shading assessments.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SeedCatalogs.pshReferenceTable.forEach { band ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onUpdateAssumptions {
                                        it.copy(peakSunHours = band.annualAvgPsh, winterPshOptional = band.winterPsh)
                                    }
                                    showPshGuide = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${band.regionLabel} (${band.latitudeRange})", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Summer ${band.summerPsh}h · Avg ${band.annualAvgPsh}h · Winter ${band.winterPsh}h  (Tap to apply)",
                                    style = TabularNumeralStyle.copy(fontSize = 11.5.sp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPshGuide = false }) { Text("Close") } }
        )
    }

    if (showPanelPicker) {
        AlertDialog(
            onDismissRequest = { showPanelPicker = false },
            title = { Text("Select Solar Panel Model") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OutlinedButton(
                            onClick = { onSelectPanel(null); showPanelPicker = false },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Generic Sizing (No Specific Panel)") }
                    }
                    items(panels, key = { it.id }) { p ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (p.id == project.selectedPanelId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectPanel(p.id); showPanelPicker = false }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${p.manufacturer} ${p.model}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${SolarSketchEngine.fmt0(p.ratedWatts)}W · Voc ${p.voc}V · Vmp ${p.vmp}V · β ${p.vocTempCoeffPctPerC}%/°C",
                                    style = TabularNumeralStyle.copy(fontSize = 11.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPanelPicker = false }) { Text("Close") } }
        )
    }

    if (showControllerPicker) {
        AlertDialog(
            onDismissRequest = { showControllerPicker = false },
            title = { Text("Select Charge Controller") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OutlinedButton(
                            onClick = { onSelectController(null); showControllerPicker = false },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Generic Charge Controller") }
                    }
                    items(controllers, key = { it.id }) { cc ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (cc.id == project.selectedControllerId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectController(cc.id); showControllerPicker = false }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${cc.manufacturer} ${cc.model}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${cc.type} · Max ${SolarSketchEngine.fmt0(cc.maxPvVoc)}V / ${SolarSketchEngine.fmt0(cc.maxChargeAmps)}A · ${cc.supportedVoltageTiersCsv}V",
                                    style = TabularNumeralStyle.copy(fontSize = 11.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showControllerPicker = false }) { Text("Close") } }
        )
    }
}

// =============================================================================
// TAB 5: 12V / 24V / 48V VOLTAGE COMPARISON ENGINE (Matches Mockup #5)
// =============================================================================
@Composable
fun VoltageComparisonTab(
    project: ProjectEntity,
    assumptions: SystemAssumptionsEntity,
    report: CalculationReport,
    onSelectVoltage: (Int) -> Unit,
    onUpdateAssumptions: ((SystemAssumptionsEntity) -> SystemAssumptionsEntity) -> Unit,
    onOpenFormula: (FormulaStep?) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 3-Column Live Architectural Matrix matching Mockup #5!
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                report.voltageComparisons.forEach { tier ->
                    VoltageColumnCard(
                        tier = tier,
                        isActive = tier.voltageTier == project.activeVoltageTier,
                        onSelect = { onSelectVoltage(tier.voltageTier) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Info Callout Cards matching Mockup #5
        item {
            InfoCalloutRow(
                text = "Ah halves as voltage doubles — total stored energy (Wh) stays the same."
            )
        }

        if (report.loads.has12VDcLoads) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                            Text(
                                text = "12V DC loads on 24V/48V require a DC-DC buck converter (efficiency ${(assumptions.dcDcConverterEff * 100).roundToInt()}%).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (project.activeVoltageTier > 12) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Include DC-DC conversion loss", style = MaterialTheme.typography.labelMedium)
                                Switch(
                                    checked = assumptions.enableDcDcStepDownFor12VLoads,
                                    onCheckedChange = { on -> onUpdateAssumptions { it.copy(enableDcDcStepDownFor12VLoads = on) } },
                                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            FormulaTriggerCard(
                label = "Peak DC Current Formula",
                onClick = { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_PEAK_DC_CURRENT]) }
            )
        }

        item {
            PreliminaryDisclaimerBanner()
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun VoltageColumnCard(
    tier: VoltageTierReport,
    isActive: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (headerBg, headerFg, badgeText) = when {
        tier.isRecommended -> Triple(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary, "Recommended")
        tier.advisory == VoltageAdvisory.ELEVATED || tier.advisory == VoltageAdvisory.WARNING ->
            Triple(SolarAmber, Color(0xFF2B1800), "⚠ Caution")
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, "Standard")
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("voltage_column_${tier.voltageTier}v"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isActive) 3.dp else 1.dp,
        border = BorderStroke(
            width = if (isActive) 2.5.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        )
    ) {
        Column {
            // Colored Header Banner matching Mockup #5
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "${tier.voltageTier}V",
                        style = TabularNumeralStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        color = headerFg
                    )
                    if (isActive) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Active voltage",
                            tint = headerFg,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                    color = headerFg
                )
            }

            // Metrics Body matching Mockup #5
            Column(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                VoltageMetricCell("Battery", "${SolarSketchEngine.fmt0(tier.requiredBatteryAh)} Ah")
                VoltageMetricCell(
                    label = "Peak DC Current",
                    value = "~ ${SolarSketchEngine.fmt0(tier.peakDcCurrentNominalA)} A",
                    sub = "LVC ~${SolarSketchEngine.fmt0(tier.peakDcCurrentLvcA)}A"
                )
                VoltageMetricCell("Controller", "~ ${SolarSketchEngine.fmt0(tier.minMpptControllerAmps)} A")
                VoltageMetricCell("12V String", "${tier.standard12VSeriesCount}S")
                VoltageMetricCell("Suitability", tier.advisory.label)
            }
        }
    }
}

@Composable
private fun VoltageMetricCell(
    label: String,
    value: String,
    sub: String? = null
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = TabularNumeralStyle.copy(fontSize = 13.5.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        if (sub != null) {
            Text(
                text = sub,
                style = TabularNumeralStyle.copy(fontSize = 9.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun InfoCalloutRow(text: String) {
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
            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
