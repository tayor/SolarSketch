package app.solarsketch.android.solarsketch.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solarsketch.android.R
import app.solarsketch.android.solarsketch.core.SolarSketchEngine
import app.solarsketch.android.solarsketch.data.AppSettings
import app.solarsketch.android.solarsketch.data.WeightUnit
import app.solarsketch.android.solarsketch.ui.ProjectCardSummary
import app.solarsketch.android.solarsketch.ui.components.OfflinePillBadge
import app.solarsketch.android.solarsketch.ui.components.PreliminaryDisclaimerBanner
import app.solarsketch.android.solarsketch.ui.components.SolarSketchLogoMark
import androidx.compose.ui.graphics.Brush
import app.solarsketch.android.ui.theme.TabularNumeralStyle

@DrawableRes
fun projectThumbnailForCategory(category: String): Int = when (category.lowercase()) {
    "van" -> R.drawable.img_project_van_1796237768200
    "cabin" -> R.drawable.img_project_cabin_1796237768149
    "boat" -> R.drawable.img_project_boat_1796237769237
    else -> R.drawable.img_project_workshop_1796237767946
}

@Composable
fun ProjectsScreen(
    projects: List<ProjectCardSummary>,
    settings: AppSettings,
    onOpenProject: (String) -> Unit,
    onCreateProject: (name: String, category: String) -> Unit,
    onDuplicateProject: (ProjectCardSummary) -> Unit,
    onDeleteProject: (projectId: String, name: String) -> Unit,
    onExportPdf: (ProjectCardSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNewProjectDialog by remember { mutableStateOf(false) }
    var isCompareMode by remember { mutableStateOf(false) }
    val selectedForCompare = remember { mutableStateListOf<String>() }
    var showCompareMatrix by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Brand Header matching Mockup #1
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SolarSketchLogoMark(size = 38.dp)
                Text(
                    text = "SolarSketch",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            OfflinePillBadge()
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section Title + Action Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "My Projects",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (projects.size >= 2) {
                            OutlinedButton(
                                onClick = {
                                    isCompareMode = !isCompareMode
                                    if (!isCompareMode) selectedForCompare.clear()
                                },
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("toggle_compare_mode_button")
                            ) {
                                Icon(
                                    imageVector = if (isCompareMode) Icons.Default.Close else Icons.AutoMirrored.Filled.CompareArrows,
                                    contentDescription = "Compare projects",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isCompareMode) "Cancel" else "Compare",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    if (projects.isNotEmpty()) {
                        val totalArrayW = projects.sumOf {
                            it.report.solar.actualArrayWatts.coerceAtLeast(it.report.solar.minArrayWatts)
                        }
                        val totalUsableKwh = projects.sumOf { it.report.battery.actualUsableWh } / 1000.0
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.09f),
                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.06f)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "OFF-GRID PORTFOLIO",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${projects.size} ${if (projects.size == 1) "system" else "systems"} • ${SolarSketchEngine.fmt1(totalUsableKwh)} kWh storage",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = if (totalArrayW >= 1000.0) "${SolarSketchEngine.fmt1(totalArrayW / 1000.0)} kWp"
                                        else "${SolarSketchEngine.fmt0(totalArrayW)} Wp",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Action Button Row matching Mockup #1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (isCompareMode) {
                            Button(
                                onClick = { showCompareMatrix = true },
                                enabled = selectedForCompare.size in 2..4,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                                modifier = Modifier.testTag("open_compare_matrix_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Compare Selected (${selectedForCompare.size}/4)")
                            }
                        } else {
                            Button(
                                onClick = { showNewProjectDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                modifier = Modifier.testTag("new_project_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("New Project", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            if (projects.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SolarPower,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text("No solar projects yet", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tap + New Project to start from a Van, Cabin, Boat, Backup, or Blank template.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(projects, key = { it.details.project.id }) { summary ->
                    val projId = summary.details.project.id
                    val isSelected = projId in selectedForCompare
                    ProjectCard(
                        summary = summary,
                        isCompareMode = isCompareMode,
                        isSelectedForCompare = isSelected,
                        onClick = {
                            if (isCompareMode) {
                                if (isSelected) {
                                    selectedForCompare.remove(projId)
                                } else if (selectedForCompare.size < 4) {
                                    selectedForCompare.add(projId)
                                }
                            } else {
                                onOpenProject(projId)
                            }
                        },
                        onDuplicate = { onDuplicateProject(summary) },
                        onExportPdf = { onExportPdf(summary) },
                        onDelete = { onDeleteProject(projId, summary.details.project.name) }
                    )
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                PreliminaryDisclaimerBanner()
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showNewProjectDialog) {
        NewProjectDialog(
            onDismiss = { showNewProjectDialog = false },
            onCreate = { name, category ->
                showNewProjectDialog = false
                onCreateProject(name, category)
            }
        )
    }

    if (showCompareMatrix) {
        val compared = projects.filter { it.details.project.id in selectedForCompare }
        MultiProjectComparisonDialog(
            projects = compared,
            settings = settings,
            onDismiss = { showCompareMatrix = false }
        )
    }
}

@Composable
private fun ProjectCard(
    summary: ProjectCardSummary,
    isCompareMode: Boolean,
    isSelectedForCompare: Boolean,
    onClick: () -> Unit,
    onDuplicate: () -> Unit,
    onExportPdf: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val project = summary.details.project
    val report = summary.report

    val solarDisplayW = report.solar.actualArrayWatts.coerceAtLeast(report.solar.minArrayWatts)
    val solarLabel = if (solarDisplayW >= 1000.0) {
        "${SolarSketchEngine.fmt1(solarDisplayW / 1000.0)} kW PV"
    } else {
        "${SolarSketchEngine.fmt0(solarDisplayW)} W PV"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("project_card_${project.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 1.dp,
        border = BorderStroke(
            width = if (isSelectedForCompare) 2.dp else 1.dp,
            color = if (isSelectedForCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Editorial Thumbnail matching Mockup #1
            Box(
                modifier = Modifier
                    .size(width = 104.dp, height = 84.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(id = projectThumbnailForCategory(project.category)),
                    contentDescription = "${project.name} thumbnail",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (isCompareMode) {
                    Icon(
                        imageVector = if (isSelectedForCompare) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Select for comparison",
                        tint = if (isSelectedForCompare) MaterialTheme.colorScheme.primary else Color.White,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .size(22.dp)
                            .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(50))
                    )
                }
            }

            // Metrics Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isCompareMode) {
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Project options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Duplicate Project") },
                                    leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                    onClick = {
                                        menuExpanded = false
                                        onDuplicate()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Export PDF Summary") },
                                    leadingIcon = { Icon(Icons.Default.PictureAsPdf, null) },
                                    onClick = {
                                        menuExpanded = false
                                        onExportPdf()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete Project", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        menuExpanded = false
                                        onDelete()
                                    }
                                )
                            }
                        }
                    }
                }

                // Daily kWh row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Bolt, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                    Text(
                        text = "${SolarSketchEngine.fmt1(report.loads.totalDailyKwh)} kWh/day",
                        style = TabularNumeralStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Solar PV + Voltage Pill row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.SolarPower, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(15.dp))
                        Text(
                            text = solarLabel,
                            style = TabularNumeralStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "${project.activeVoltageTier}V",
                            style = TabularNumeralStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                // Battery Ah @ V row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.BatteryChargingFull, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                    Text(
                        text = "${SolarSketchEngine.fmt0(report.battery.requiredAh)} Ah @ ${project.activeVoltageTier}V",
                        style = TabularNumeralStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun NewProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, category: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Van") }
    val templates = listOf("Van", "Cabin", "Boat", "Workshop", "Backup", "Blank")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Off-Grid Project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Project Name") },
                    placeholder = { Text("e.g. Winter Cabin 24V") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_project_name_input")
                )
                Text("Start from Guided Template", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    templates.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Text(
                    text = "Templates pre-load typical appliances and assumptions that you can freely edit or toggle offline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        name.trim().ifBlank { "$selectedCategory Solar Plan" },
                        selectedCategory
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                modifier = Modifier.testTag("confirm_create_project_button")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun MultiProjectComparisonDialog(
    projects: List<ProjectCardSummary>,
    settings: AppSettings,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scenario Comparison (${projects.size})") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val labelW = 112.dp
                val colW = 104.dp

                // Header Row
                Row {
                    Text("Metric", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(labelW))
                    projects.forEach { p ->
                        Text(
                            text = p.details.project.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(colW)
                        )
                    }
                }
                HorizontalDivider()

                @Composable
                fun metricRow(label: String, valueSelector: (ProjectCardSummary) -> String) {
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(labelW)
                        )
                        projects.forEach { p ->
                            Text(
                                text = valueSelector(p),
                                style = TabularNumeralStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                                modifier = Modifier.width(colW)
                            )
                        }
                    }
                }

                metricRow("Daily Energy") { "${SolarSketchEngine.fmt2(it.report.loads.totalDailyKwh)} kWh" }
                metricRow("Bus Voltage") { "${it.report.activeVoltageTier}V" }
                metricRow("Battery Wh") { "${SolarSketchEngine.fmt0(it.report.battery.grossWh)} Wh" }
                metricRow("Battery Ah") { "${SolarSketchEngine.fmt0(it.report.battery.requiredAh)} Ah" }
                metricRow("Autonomy") { "${SolarSketchEngine.fmt1(it.details.assumptions?.daysOfAutonomy ?: 2.0)} d" }
                metricRow("Solar Array") { "${SolarSketchEngine.fmt0(it.report.solar.actualArrayWatts.coerceAtLeast(it.report.solar.minArrayWatts))} W" }
                metricRow("Assumed PSH") { "${SolarSketchEngine.fmt1(it.details.assumptions?.peakSunHours ?: 4.5)} h" }
                metricRow("Inverter Cont.") {
                    if (it.report.inverter.enabled) "${SolarSketchEngine.fmt0(it.report.inverter.recommendedContinuousWatts)} W" else "DC-Only"
                }
                metricRow("Inverter Surge") {
                    if (it.report.inverter.enabled) "${SolarSketchEngine.fmt0(it.report.inverter.recommendedSurgeWatts)} W" else "—"
                }
                metricRow("Peak DC Current") {
                    val activeTier = it.report.voltageComparisons.firstOrNull { v -> v.voltageTier == it.report.activeVoltageTier }
                    "${SolarSketchEngine.fmt0(activeTier?.peakDcCurrentNominalA ?: 0.0)} A"
                }
                metricRow("Est. BOM Cost") {
                    it.report.bomRollup.estimatedTotalCost?.let { c ->
                        "${settings.currencySymbol}${SolarSketchEngine.fmt0(c)}"
                    } ?: "—"
                }
                metricRow("Est. Weight") {
                    it.report.bomRollup.estimatedTotalWeightKg?.let { kg ->
                        if (settings.weightUnit == WeightUnit.LB) "${SolarSketchEngine.fmt0(kg * 2.20462)} lb"
                        else "${SolarSketchEngine.fmt0(kg)} kg"
                    } ?: "—"
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) {
                Text("Done")
            }
        }
    )
}
