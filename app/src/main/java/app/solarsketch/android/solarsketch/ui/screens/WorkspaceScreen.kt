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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solarsketch.android.solarsketch.core.CompatibilityStatus
import app.solarsketch.android.solarsketch.core.FormulaStep
import app.solarsketch.android.solarsketch.core.LoadCategory
import app.solarsketch.android.solarsketch.core.PowerType
import app.solarsketch.android.solarsketch.core.SolarSketchEngine
import app.solarsketch.android.solarsketch.core.SurgeMode
import app.solarsketch.android.solarsketch.data.AppliancePresetEntity
import app.solarsketch.android.solarsketch.data.AppSettings
import app.solarsketch.android.solarsketch.data.BatteryEntity
import app.solarsketch.android.solarsketch.data.ChargeControllerEntity
import app.solarsketch.android.solarsketch.data.InverterEntity
import app.solarsketch.android.solarsketch.data.ProjectApplianceEntity
import app.solarsketch.android.solarsketch.data.ProjectEntity
import app.solarsketch.android.solarsketch.data.SolarPanelEntity
import app.solarsketch.android.solarsketch.data.SystemAssumptionsEntity
import app.solarsketch.android.solarsketch.ui.ProjectCardSummary
import app.solarsketch.android.solarsketch.ui.components.FormulaTriggerCard
import app.solarsketch.android.solarsketch.ui.components.PreliminaryDisclaimerBanner
import app.solarsketch.android.ui.theme.DangerRed
import app.solarsketch.android.ui.theme.ForestDark
import app.solarsketch.android.ui.theme.ForestPrimary
import app.solarsketch.android.ui.theme.InfoBlue
import app.solarsketch.android.ui.theme.LoadAcAmber
import app.solarsketch.android.ui.theme.LoadDcBlue
import app.solarsketch.android.ui.theme.LoadLossesGray
import app.solarsketch.android.ui.theme.SolarAmber
import app.solarsketch.android.ui.theme.SolarAmberDark
import app.solarsketch.android.ui.theme.TabularNumeralStyle
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun WorkspaceScreen(
    summary: ProjectCardSummary,
    appliancePresets: List<AppliancePresetEntity>,
    panels: List<SolarPanelEntity>,
    batteries: List<BatteryEntity>,
    inverters: List<InverterEntity>,
    controllers: List<ChargeControllerEntity>,
    settings: AppSettings,
    isGeneratingPdf: Boolean,
    requestedTab: Int?,
    onConsumeRequestedTab: () -> Unit,
    onBack: () -> Unit,
    onOpenFormula: (FormulaStep?) -> Unit,
    onUpdateProjectMeta: (ProjectEntity, String, String, String) -> Unit,
    onSetVoltageTier: (ProjectEntity, Int) -> Unit,
    onSelectEquipment: (ProjectEntity, String?, String?, String?, String?) -> Unit,
    onUpdateAssumptions: (ProjectEntity, (SystemAssumptionsEntity) -> SystemAssumptionsEntity) -> Unit,
    onChangeBatteryChemistry: (ProjectEntity, app.solarsketch.android.solarsketch.core.BatteryChemistry) -> Unit,
    onChangeControllerType: (ProjectEntity, app.solarsketch.android.solarsketch.core.ControllerType) -> Unit,
    onToggleAppliance: (ProjectEntity, String, Boolean) -> Unit,
    onSaveAppliance: (ProjectEntity, ProjectApplianceEntity) -> Unit,
    onAddPresetAppliance: (ProjectEntity, AppliancePresetEntity, Int) -> Unit,
    onDeleteAppliance: (ProjectEntity, String) -> Unit,
    onSharePdf: (ProjectCardSummary) -> Unit,
    onSavePdfSaf: (ProjectCardSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable { mutableIntStateOf(0) }
    var showEditProjectDialog by remember { mutableStateOf(false) }
    var topMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(requestedTab) {
        if (requestedTab != null) {
            activeTab = requestedTab.coerceIn(0, 4)
            onConsumeRequestedTab()
        }
    }

    val project = summary.details.project
    val assumptions = summary.details.assumptions ?: SystemAssumptionsEntity(project.id)
    val report = summary.report
    val tabs = listOf("Loads", "Battery", "Solar", "Inverter", "12/24/48V")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar matching Mockups #2-#5
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("workspace_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to projects")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { showEditProjectDialog = true },
                modifier = Modifier.testTag("workspace_edit_project_button")
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit project details")
            }
            IconButton(
                onClick = { onSharePdf(summary) },
                enabled = !isGeneratingPdf,
                modifier = Modifier.testTag("workspace_pdf_button")
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = "Export engineering PDF", tint = MaterialTheme.colorScheme.primary)
            }
            Box {
                IconButton(onClick = { topMenuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More workspace options")
                }
                DropdownMenu(expanded = topMenuExpanded, onDismissRequest = { topMenuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Share PDF Report") },
                        leadingIcon = { Icon(Icons.Default.PictureAsPdf, null) },
                        onClick = {
                            topMenuExpanded = false
                            onSharePdf(summary)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Save PDF to Files (SAF)") },
                        leadingIcon = { Icon(Icons.Default.Save, null) },
                        onClick = {
                            topMenuExpanded = false
                            onSavePdfSaf(summary)
                        }
                    )
                }
            }
        }

        if (isGeneratingPdf) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Persistent Top KPI Strip matching Mockup #2 (tappable for f(x) Glass-Box Inspector!)
        PersistentKpiStrip(
            summary = summary,
            onOpenFormula = onOpenFormula,
            onTapVoltage = { activeTab = 4 },
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        )

        // Pill-Style 5-Tab Navigation Bar matching Mockup #2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = activeTab == index
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { activeTab = index }
                        .testTag("workspace_tab_${label.lowercase().replace("/", "_")}")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Active Tab Body
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                0 -> LoadsTab(
                    project = project,
                    assumptions = assumptions,
                    appliances = summary.details.appliances.sortedBy { it.sortOrder },
                    report = report,
                    presets = appliancePresets,
                    onToggleAppliance = { id, enabled -> onToggleAppliance(project, id, enabled) },
                    onSaveAppliance = { onSaveAppliance(project, it) },
                    onAddPreset = { preset -> onAddPresetAppliance(project, preset, summary.details.appliances.size) },
                    onDeleteAppliance = { onDeleteAppliance(project, it) },
                    onUpdateAssumptions = { onUpdateAssumptions(project, it) },
                    onOpenFormula = onOpenFormula
                )
                1 -> BatteryTab(
                    project = project,
                    assumptions = assumptions,
                    report = report,
                    batteries = batteries,
                    settings = settings,
                    onChangeChemistry = { onChangeBatteryChemistry(project, it) },
                    onUpdateAssumptions = { onUpdateAssumptions(project, it) },
                    onSelectBattery = { battId ->
                        onSelectEquipment(project, project.selectedPanelId, battId, project.selectedInverterId, project.selectedControllerId)
                    },
                    onOpenFormula = onOpenFormula
                )
                2 -> SolarTab(
                    project = project,
                    assumptions = assumptions,
                    report = report,
                    panels = panels,
                    controllers = controllers,
                    settings = settings,
                    onUpdateAssumptions = { onUpdateAssumptions(project, it) },
                    onChangeControllerType = { onChangeControllerType(project, it) },
                    onSelectPanel = { panelId ->
                        onSelectEquipment(project, panelId, project.selectedBatteryId, project.selectedInverterId, project.selectedControllerId)
                    },
                    onSelectController = { ccId ->
                        onSelectEquipment(project, project.selectedPanelId, project.selectedBatteryId, project.selectedInverterId, ccId)
                    },
                    onOpenFormula = onOpenFormula
                )
                3 -> InverterTab(
                    project = project,
                    assumptions = assumptions,
                    report = report,
                    inverters = inverters,
                    onUpdateAssumptions = { onUpdateAssumptions(project, it) },
                    onSelectInverter = { invId ->
                        onSelectEquipment(project, project.selectedPanelId, project.selectedBatteryId, invId, project.selectedControllerId)
                    },
                    onOpenFormula = onOpenFormula
                )
                4 -> VoltageComparisonTab(
                    project = project,
                    assumptions = assumptions,
                    report = report,
                    onSelectVoltage = { tier -> onSetVoltageTier(project, tier) },
                    onUpdateAssumptions = { onUpdateAssumptions(project, it) },
                    onOpenFormula = onOpenFormula
                )
            }
        }
    }

    if (showEditProjectDialog) {
        EditProjectMetaDialog(
            project = project,
            onDismiss = { showEditProjectDialog = false },
            onSave = { name, cat, notes ->
                showEditProjectDialog = false
                onUpdateProjectMeta(project, name, cat, notes)
            }
        )
    }
}

@Composable
private fun PersistentKpiStrip(
    summary: ProjectCardSummary,
    onOpenFormula: (FormulaStep?) -> Unit,
    onTapVoltage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val report = summary.report
    val solarW = report.solar.actualArrayWatts.coerceAtLeast(report.solar.minArrayWatts)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("persistent_kpi_strip"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            KpiStripCell(
                icon = Icons.Default.Bolt,
                iconTint = MaterialTheme.colorScheme.tertiary,
                value = SolarSketchEngine.fmt1(report.loads.totalDailyKwh),
                subLabel = "kWh/day",
                onClick = { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_DAILY_ENERGY]) },
                modifier = Modifier.weight(1f)
            )
            KpiStripCell(
                icon = Icons.Default.BatteryChargingFull,
                iconTint = MaterialTheme.colorScheme.primary,
                value = "${report.activeVoltageTier}V",
                subLabel = "Bus",
                onClick = onTapVoltage,
                modifier = Modifier.weight(0.8f)
            )
            KpiStripCell(
                icon = Icons.Default.BatteryChargingFull,
                iconTint = MaterialTheme.colorScheme.primary,
                value = "${SolarSketchEngine.fmt0(report.battery.requiredAh)}Ah",
                subLabel = "Battery",
                onClick = { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_BATTERY_GROSS]) },
                modifier = Modifier.weight(1f)
            )
            KpiStripCell(
                icon = Icons.Default.SolarPower,
                iconTint = MaterialTheme.colorScheme.tertiary,
                value = "${SolarSketchEngine.fmt0(solarW)}W",
                subLabel = "Solar",
                onClick = { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_SOLAR_ARRAY]) },
                modifier = Modifier.weight(1f)
            )
            KpiStripCell(
                icon = Icons.Default.Waves,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                value = if (report.inverter.enabled) "${SolarSketchEngine.fmt0(report.inverter.recommendedContinuousWatts)}W" else "DC",
                subLabel = "Inverter",
                onClick = { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_INVERTER_CONT]) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun KpiStripCell(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    subLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, contentDescription = subLabel, tint = iconTint, modifier = Modifier.size(16.dp))
        Text(
            text = value,
            style = TabularNumeralStyle.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1
        )
        Text(
            text = subLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            maxLines = 1
        )
    }
}

// =============================================================================
// TAB 1: LOADS & APPLIANCES (Matches Mockup #2)
// =============================================================================
@Composable
private fun LoadsTab(
    project: ProjectEntity,
    assumptions: SystemAssumptionsEntity,
    appliances: List<ProjectApplianceEntity>,
    report: app.solarsketch.android.solarsketch.core.CalculationReport,
    presets: List<AppliancePresetEntity>,
    onToggleAppliance: (String, Boolean) -> Unit,
    onSaveAppliance: (ProjectApplianceEntity) -> Unit,
    onAddPreset: (AppliancePresetEntity) -> Unit,
    onDeleteAppliance: (String) -> Unit,
    onUpdateAssumptions: ((SystemAssumptionsEntity) -> SystemAssumptionsEntity) -> Unit,
    onOpenFormula: (FormulaStep?) -> Unit
) {
    var editingAppliance by remember { mutableStateOf<ProjectApplianceEntity?>(null) }
    var showCreateCustom by remember { mutableStateOf(false) }
    var showPresetPicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section Header + Add Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Appliances & Loads",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { showPresetPicker = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("add_preset_load_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ListAlt, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Presets", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = { showCreateCustom = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.testTag("add_custom_load_button")
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Custom", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Appliance List Card matching Mockup #2
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                if (appliances.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("No appliances added yet", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Add loads from the 45-item offline preset library or enter custom nameplate watts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column {
                        appliances.forEachIndexed { index, load ->
                            ApplianceRowItem(
                                load = load,
                                onToggle = { onToggleAppliance(load.id, it) },
                                onClick = { editingAppliance = load }
                            )
                            if (index < appliances.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Load Breakdown Stacked Bar matching Mockup #2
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
                        Text(
                            text = "Load Breakdown",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${SolarSketchEngine.fmt0(report.loads.totalDailyWh)} Wh/day",
                            style = TabularNumeralStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Stacked horizontal bar
                    val dcFrac = (report.loads.dcPercent / 100.0).toFloat().coerceAtLeast(0f)
                    val acFrac = (report.loads.acPercent / 100.0).toFloat().coerceAtLeast(0f)
                    val lossFrac = (report.loads.lossesPercent / 100.0).toFloat().coerceAtLeast(0f)
                    val totalFrac = dcFrac + acFrac + lossFrac

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        if (totalFrac > 0.001f) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                if (dcFrac > 0.005f) {
                                    Box(
                                        modifier = Modifier
                                            .weight(dcFrac)
                                            .fillMaxHeight()
                                            .background(LoadDcBlue)
                                    )
                                }
                                if (acFrac > 0.005f) {
                                    Box(
                                        modifier = Modifier
                                            .weight(acFrac)
                                            .fillMaxHeight()
                                            .background(LoadAcAmber)
                                    )
                                }
                                if (lossFrac > 0.005f) {
                                    Box(
                                        modifier = Modifier
                                            .weight(lossFrac)
                                            .fillMaxHeight()
                                            .background(LoadLossesGray)
                                    )
                                }
                            }
                        }
                    }

                    // Legend matching Mockup #2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LegendDot(LoadDcBlue, "DC ${report.loads.dcPercent.roundToInt()}%")
                        LegendDot(LoadAcAmber, "AC ${report.loads.acPercent.roundToInt()}%")
                        LegendDot(LoadLossesGray, "Losses ${report.loads.lossesPercent.roundToInt()}%")
                    }
                }
            }
        }

        // Inverter Standby / Idle Self-Consumption Config (FR-02.3)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Inverter & Standby Draw", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (assumptions.inverterEnabled) {
                                    "Idle: ${SolarSketchEngine.fmt0(assumptions.inverterIdleWatts)}W × ${SolarSketchEngine.fmt1(assumptions.inverterIdleHours)}h = ${SolarSketchEngine.fmt0(report.loads.inverterIdleWh)} Wh/day"
                                } else {
                                    "DC-only system (AC loads & inverter disabled)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = assumptions.inverterEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateAssumptions { it.copy(inverterEnabled = enabled) }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                        )
                    }

                    if (assumptions.inverterEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Idle Draw: ${SolarSketchEngine.fmt0(assumptions.inverterIdleWatts)} W", style = MaterialTheme.typography.labelMedium)
                                Slider(
                                    value = assumptions.inverterIdleWatts.toFloat().coerceIn(0f, 60f),
                                    onValueChange = { v -> onUpdateAssumptions { it.copy(inverterIdleWatts = v.roundToInt().toDouble()) } },
                                    valueRange = 0f..60f
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("On-Time: ${SolarSketchEngine.fmt0(assumptions.inverterIdleHours)} h/d", style = MaterialTheme.typography.labelMedium)
                                Slider(
                                    value = assumptions.inverterIdleHours.toFloat().coerceIn(0f, 24f),
                                    onValueChange = { v -> onUpdateAssumptions { it.copy(inverterIdleHours = v.roundToInt().toDouble()) } },
                                    valueRange = 0f..24f
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            FormulaTriggerCard(
                label = "Daily Energy Audit Formula",
                onClick = { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_DAILY_ENERGY]) }
            )
        }

        item {
            PreliminaryDisclaimerBanner()
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showCreateCustom) {
        ApplianceEditorDialog(
            projectId = project.id,
            existing = null,
            nextSortOrder = appliances.size,
            onDismiss = { showCreateCustom = false },
            onSave = {
                showCreateCustom = false
                onSaveAppliance(it)
            },
            onDelete = null
        )
    }

    editingAppliance?.let { load ->
        ApplianceEditorDialog(
            projectId = project.id,
            existing = load,
            nextSortOrder = load.sortOrder,
            onDismiss = { editingAppliance = null },
            onSave = {
                editingAppliance = null
                onSaveAppliance(it)
            },
            onDelete = {
                editingAppliance = null
                onDeleteAppliance(load.id)
            }
        )
    }

    if (showPresetPicker) {
        AppliancePresetPickerDialog(
            presets = presets,
            onDismiss = { showPresetPicker = false },
            onPick = { preset ->
                onAddPreset(preset)
                showPresetPicker = false
            }
        )
    }
}

@Composable
private fun ApplianceRowItem(
    load: ProjectApplianceEntity,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val category = runCatching { LoadCategory.valueOf(load.category) }.getOrDefault(LoadCategory.OTHER)
    val icon = categoryIcon(category)
    val iconTint = when (category) {
        LoadCategory.REFRIGERATION -> LoadDcBlue
        LoadCategory.LIGHTING -> SolarAmber
        LoadCategory.COMPUTING -> MaterialTheme.colorScheme.tertiary
        LoadCategory.COOKING -> MaterialTheme.colorScheme.secondary
        LoadCategory.CLIMATE -> MaterialTheme.colorScheme.primary
        LoadCategory.PUMPS_TOOLS -> MaterialTheme.colorScheme.secondary
        LoadCategory.OTHER -> MaterialTheme.colorScheme.primary
    }

    val dutyNote = if (load.dutyCycle < 0.99) " · ${(load.dutyCycle * 100).roundToInt()}% duty" else ""
    val qtyNote = if (load.quantity > 1) "${load.quantity}× " else ""

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = category.label,
            tint = if (load.isEnabled) iconTint else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(26.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = load.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (load.isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (load.powerType == PowerType.DC.name) LoadDcBlue.copy(alpha = 0.14f) else LoadAcAmber.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = load.powerType,
                        style = TabularNumeralStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = if (load.powerType == PowerType.DC.name) LoadDcBlue else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            Text(
                text = "$qtyNote${SolarSketchEngine.fmt0(load.watts)} W · ${SolarSketchEngine.fmt1(load.hoursPerDay)} h$dutyNote  (${SolarSketchEngine.fmt0(load.toDomain().dailyWhRaw)} Wh)",
                style = TabularNumeralStyle.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = load.isEnabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag("toggle_load_${load.id}")
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun categoryIcon(cat: LoadCategory): ImageVector = when (cat) {
    LoadCategory.REFRIGERATION -> Icons.Default.AcUnit
    LoadCategory.LIGHTING -> Icons.Default.Lightbulb
    LoadCategory.COMPUTING -> Icons.Default.Laptop
    LoadCategory.COOKING -> Icons.Default.Restaurant
    LoadCategory.CLIMATE -> Icons.Default.Kitchen
    LoadCategory.PUMPS_TOOLS -> Icons.Default.Build
    LoadCategory.OTHER -> Icons.Default.Power
}

// =============================================================================
// TAB 4: INVERTER & SURGE SIZING (FR-07)
// =============================================================================
@Composable
private fun InverterTab(
    project: ProjectEntity,
    assumptions: SystemAssumptionsEntity,
    report: app.solarsketch.android.solarsketch.core.CalculationReport,
    inverters: List<InverterEntity>,
    onUpdateAssumptions: ((SystemAssumptionsEntity) -> SystemAssumptionsEntity) -> Unit,
    onSelectInverter: (String?) -> Unit,
    onOpenFormula: (FormulaStep?) -> Unit
) {
    val inv = report.inverter
    var showInverterPicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Enable/Disable Inverter Toggle
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AC Inverter Enabled", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (inv.enabled) "Active for AC appliances & standby calculation" else "DC-Only system — no inverter losses",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = assumptions.inverterEnabled,
                        onCheckedChange = { enabled -> onUpdateAssumptions { it.copy(inverterEnabled = enabled) } },
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        if (inv.enabled) {
            // Hero Continuous & Surge KPI Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_INVERTER_CONT]) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Continuous Rating", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "${SolarSketchEngine.fmt0(inv.recommendedContinuousWatts)} W",
                                style = TabularNumeralStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${SolarSketchEngine.fmt0(inv.recommendedContinuousVA)} VA (PF ${SolarSketchEngine.fmt2(assumptions.powerFactor)})",
                                style = TabularNumeralStyle.copy(fontSize = 11.5.sp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_INVERTER_SURGE]) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Peak Surge", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "${SolarSketchEngine.fmt0(inv.recommendedSurgeWatts)} W",
                                style = TabularNumeralStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = inv.largestSurgeContributorName?.let { "Peak: $it" } ?: "No motor surge delta",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Surge Model Selector + Parameters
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
                        Text("Surge & Headroom Parameters", style = MaterialTheme.typography.titleSmall)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SurgeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = assumptions.surgeMode == mode.name,
                                    onClick = { onUpdateAssumptions { it.copy(surgeMode = mode.name) } },
                                    label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) }
                                )
                            }
                        }

                        // Diversity Factor
                        Text(
                            "Simultaneous Diversity Factor: ${SolarSketchEngine.fmtPct(assumptions.diversityFactor)} (Base AC: ${SolarSketchEngine.fmt0(inv.simultaneousAcContinuousWatts)} W)",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = assumptions.diversityFactor.toFloat().coerceIn(0.25f, 1.0f),
                            onValueChange = { v -> onUpdateAssumptions { it.copy(diversityFactor = (v * 20).roundToInt() / 20.0) } },
                            valueRange = 0.25f..1.0f
                        )

                        // Headroom Margin
                        Text(
                            "Continuous Safety Headroom: +${((assumptions.inverterHeadroom - 1.0) * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = assumptions.inverterHeadroom.toFloat().coerceIn(1.0f, 1.60f),
                            onValueChange = { v -> onUpdateAssumptions { it.copy(inverterHeadroom = (v * 20).roundToInt() / 20.0) } },
                            valueRange = 1.0f..1.60f
                        )

                        // Power Factor & Efficiency
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Power Factor: ${SolarSketchEngine.fmt2(assumptions.powerFactor)}", style = MaterialTheme.typography.labelMedium)
                                Slider(
                                    value = assumptions.powerFactor.toFloat().coerceIn(0.60f, 1.0f),
                                    onValueChange = { v -> onUpdateAssumptions { it.copy(powerFactor = (v * 20).roundToInt() / 20.0) } },
                                    valueRange = 0.60f..1.0f
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Efficiency: ${SolarSketchEngine.fmtPct(assumptions.inverterEff)}", style = MaterialTheme.typography.labelMedium)
                                Slider(
                                    value = assumptions.inverterEff.toFloat().coerceIn(0.75f, 0.98f),
                                    onValueChange = { v -> onUpdateAssumptions { it.copy(inverterEff = (v * 100).roundToInt() / 100.0) } },
                                    valueRange = 0.75f..0.98f
                                )
                            }
                        }
                    }
                }
            }

            // Equipment Inverter Verification Card (FR-07.4)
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Equipment Verification", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = inv.selectedInverter?.let { "${it.manufacturer} ${it.model}" }
                                        ?: "No specific inverter selected (Generic sizing)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(onClick = { showInverterPicker = true }) {
                                Text(if (inv.selectedInverter != null) "Change" else "Select")
                            }
                        }

                        inv.selectedInverter?.let { spec ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusBadgePill("Cont: ${SolarSketchEngine.fmt0(spec.continuousWatts)}W", inv.continuousMatchStatus, Modifier.weight(1f))
                                StatusBadgePill("Surge: ${SolarSketchEngine.fmt0(spec.surgeWatts)}W", inv.surgeMatchStatus, Modifier.weight(1f))
                                StatusBadgePill("Bus: ${spec.dcInputVoltageTier}V", inv.voltageMatchStatus, Modifier.weight(0.8f))
                            }
                        }
                    }
                }
            }

            item {
                FormulaTriggerCard(
                    label = "Inverter Continuous & Surge Formulas",
                    onClick = { onOpenFormula(report.formulas[SolarSketchEngine.FORMULA_INVERTER_CONT]) }
                )
            }
        }

        item {
            PreliminaryDisclaimerBanner()
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showInverterPicker) {
        AlertDialog(
            onDismissRequest = { showInverterPicker = false },
            title = { Text("Select Inverter Model") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        OutlinedButton(
                            onClick = {
                                onSelectInverter(null)
                                showInverterPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Generic (No Specific Equipment)")
                        }
                    }
                    items(inverters, key = { it.id }) { spec ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (spec.id == project.selectedInverterId) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectInverter(spec.id)
                                    showInverterPicker = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${spec.manufacturer} ${spec.model}", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${spec.dcInputVoltageTier}V DC · ${SolarSketchEngine.fmt0(spec.continuousWatts)}W cont · ${SolarSketchEngine.fmt0(spec.surgeWatts)}W surge · Idle ${SolarSketchEngine.fmt0(spec.idleDrawWatts)}W",
                                    style = TabularNumeralStyle.copy(fontSize = 11.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInverterPicker = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun StatusBadgePill(
    label: String,
    status: CompatibilityStatus?,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (status) {
        CompatibilityStatus.PASS -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Icons.Default.CheckCircle)
        CompatibilityStatus.CAUTION -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, Icons.Default.Warning)
        CompatibilityStatus.FAIL -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, Icons.Default.Error)
        null -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, Icons.Default.ElectricBolt)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                style = TabularNumeralStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ApplianceEditorDialog(
    projectId: String,
    existing: ProjectApplianceEntity?,
    nextSortOrder: Int,
    onDismiss: () -> Unit,
    onSave: (ProjectApplianceEntity) -> Unit,
    onDelete: (() -> Unit)?
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var powerType by remember { mutableStateOf(existing?.powerType ?: PowerType.DC.name) }
    var category by remember { mutableStateOf(existing?.category ?: LoadCategory.OTHER.name) }
    var wattsStr by remember { mutableStateOf(existing?.watts?.toInt()?.toString() ?: "60") }
    var surgeStr by remember { mutableStateOf(existing?.surgeWatts?.toInt()?.toString() ?: "60") }
    var qtyStr by remember { mutableStateOf((existing?.quantity ?: 1).toString()) }
    var hoursStr by remember { mutableStateOf(existing?.hoursPerDay?.toString() ?: "4.0") }
    var dutyPctStr by remember { mutableStateOf(((existing?.dutyCycle ?: 1.0) * 100).roundToInt().toString()) }
    var isSimultaneous by remember { mutableStateOf(existing?.isSimultaneous ?: true) }

    // V × A Helper (FR-02.1)
    var showVaHelper by remember { mutableStateOf(false) }
    var helperVolts by remember { mutableStateOf("12") }
    var helperAmps by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Custom Appliance" else "Edit Appliance") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Appliance Name") },
                        placeholder = { Text("e.g. 12V Fridge, Starlink") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PowerType.entries.forEach { pt ->
                            FilterChip(
                                selected = powerType == pt.name,
                                onClick = { powerType = pt.name },
                                label = { Text("${pt.label} Load") }
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LoadCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat.name,
                                onClick = { category = cat.name },
                                label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = wattsStr,
                            onValueChange = { wattsStr = it },
                            label = { Text("Watts (W)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = surgeStr,
                            onValueChange = { surgeStr = it },
                            label = { Text("Surge (W)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    TextButton(onClick = { showVaHelper = !showVaHelper }) {
                        Text(if (showVaHelper) "Hide V × A Helper" else "Compute Watts from Volts × Amps")
                    }
                    if (showVaHelper) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = helperVolts,
                                onValueChange = { helperVolts = it },
                                label = { Text("Volts") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = helperAmps,
                                onValueChange = { helperAmps = it },
                                label = { Text("Amps") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val v = helperVolts.toDoubleOrNull() ?: 0.0
                                    val a = helperAmps.toDoubleOrNull() ?: 0.0
                                    if (v > 0 && a > 0) {
                                        val w = (v * a).roundToInt().toString()
                                        wattsStr = w
                                        if ((surgeStr.toDoubleOrNull() ?: 0.0) < v * a) surgeStr = w
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) { Text("Set") }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = qtyStr,
                            onValueChange = { qtyStr = it },
                            label = { Text("Qty") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                        OutlinedTextField(
                            value = hoursStr,
                            onValueChange = { hoursStr = it },
                            label = { Text("Hrs/day") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dutyPctStr,
                            onValueChange = { dutyPctStr = it },
                            label = { Text("Duty %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { isSimultaneous = !isSimultaneous }
                    ) {
                        Checkbox(checked = isSimultaneous, onCheckedChange = { isSimultaneous = it })
                        Text("Count toward simultaneous peak load", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = wattsStr.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    val s = (surgeStr.toDoubleOrNull() ?: w).coerceAtLeast(w)
                    val q = qtyStr.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val h = hoursStr.toDoubleOrNull()?.coerceIn(0.0, 24.0) ?: 1.0
                    val d = ((dutyPctStr.toDoubleOrNull() ?: 100.0) / 100.0).coerceIn(0.05, 1.0)
                    onSave(
                        ProjectApplianceEntity(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            projectId = projectId,
                            name = name.trim().ifBlank { "Custom Load" },
                            category = category,
                            powerType = powerType,
                            watts = w,
                            surgeWatts = s,
                            quantity = q,
                            hoursPerDay = h,
                            dutyCycle = d,
                            isEnabled = existing?.isEnabled ?: true,
                            isSimultaneous = isSimultaneous,
                            sortOrder = nextSortOrder
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
private fun AppliancePresetPickerDialog(
    presets: List<AppliancePresetEntity>,
    onDismiss: () -> Unit,
    onPick: (AppliancePresetEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(presets, query) {
        if (query.isBlank()) presets
        else presets.filter { it.name.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add from Preset Catalog") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Typical reference values — verify against actual appliance nameplate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search fridge, Starlink, pump...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { preset ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPick(preset) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(preset.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${preset.powerType} · ${SolarSketchEngine.fmt0(preset.watts)}W (surge ${SolarSketchEngine.fmt0(preset.surgeWatts)}W) · ${SolarSketchEngine.fmt1(preset.defaultHoursPerDay)}h",
                                        style = TabularNumeralStyle.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Default.Add, contentDescription = "Add preset", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun EditProjectMetaDialog(
    project: ProjectEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(project.name) }
    var category by remember { mutableStateOf(project.category) }
    var notes by remember { mutableStateOf(project.notes) }
    val categories = listOf("Van", "Cabin", "Boat", "Workshop", "Backup")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Project Details") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Project Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Engineering / Site Notes (included in PDF)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), category, notes.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
