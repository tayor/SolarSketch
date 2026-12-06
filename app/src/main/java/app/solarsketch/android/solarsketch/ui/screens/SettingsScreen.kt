package app.solarsketch.android.solarsketch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solarsketch.android.R
import app.solarsketch.android.solarsketch.core.SolarSketchEngine
import app.solarsketch.android.solarsketch.data.AppSettings
import app.solarsketch.android.solarsketch.data.AppThemeMode
import app.solarsketch.android.solarsketch.data.DefaultConstants
import app.solarsketch.android.solarsketch.data.PdfPaperSize
import app.solarsketch.android.solarsketch.data.TemperatureUnit
import app.solarsketch.android.solarsketch.data.WeightUnit
import app.solarsketch.android.solarsketch.ui.components.OfflinePillBadge
import app.solarsketch.android.ui.theme.ForestPrimary
import app.solarsketch.android.ui.theme.JetBrainsMonoFamily
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetTemperatureUnit: (TemperatureUnit) -> Unit,
    onSetWeightUnit: (WeightUnit) -> Unit,
    onSetCurrency: (String) -> Unit,
    onSetPdfPaperSize: (PdfPaperSize) -> Unit,
    onUpdateDefaults: (DefaultConstants) -> Unit,
    onBackupAllJson: () -> Unit,
    onRestoreBackupJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFormulaDocDialog by remember { mutableStateOf(false) }
    val currencies = listOf("$", "€", "£", "CAD$", "AUD$")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Settings & Transparency",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Zero network permissions · Zero telemetry",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OfflinePillBadge()
            }
        }

        // Theme & Field Readability
        item {
            SettingsCard(title = "Display & Field Readability") {
                Text("Theme Mode", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Units & PDF Paper Size
        item {
            SettingsCard(title = "Units & Report Format") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Temperature", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TemperatureUnit.entries.forEach { u ->
                            FilterChip(
                                selected = settings.temperatureUnit == u,
                                onClick = { onSetTemperatureUnit(u) },
                                label = { Text(u.symbol) }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Equipment Weight", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WeightUnit.entries.forEach { u ->
                            FilterChip(
                                selected = settings.weightUnit == u,
                                onClick = { onSetWeightUnit(u) },
                                label = { Text(u.symbol) }
                            )
                        }
                    }
                }
                Text("Currency Symbol (Optional BOM)", style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currencies.forEach { sym ->
                        FilterChip(
                            selected = settings.currencySymbol == sym,
                            onClick = { onSetCurrency(sym) },
                            label = { Text(sym) }
                        )
                    }
                }
                Text("PDF Paper Size", style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PdfPaperSize.entries.forEach { sz ->
                        FilterChip(
                            selected = settings.pdfPaperSize == sz,
                            onClick = { onSetPdfPaperSize(sz) },
                            label = { Text(sz.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        // Default Engineering Constants for New Projects
        item {
            val d = settings.defaults
            SettingsCard(title = "Default New-Project Constants") {
                Text("Default Peak Sun Hours: ${SolarSketchEngine.fmt1(d.peakSunHours)} h/day", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = d.peakSunHours.toFloat(),
                    onValueChange = { v -> onUpdateDefaults(d.copy(peakSunHours = (v * 10).roundToInt() / 10.0)) },
                    valueRange = 1.0f..8.0f
                )
                Text("Default Autonomy: ${SolarSketchEngine.fmt1(d.daysOfAutonomy)} days", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = d.daysOfAutonomy.toFloat(),
                    onValueChange = { v -> onUpdateDefaults(d.copy(daysOfAutonomy = (v * 2).roundToInt() / 2.0)) },
                    valueRange = 0.5f..7.0f
                )
                Text("Default PV Derate: ${(d.pvDerate * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = d.pvDerate.toFloat(),
                    onValueChange = { v -> onUpdateDefaults(d.copy(pvDerate = (v * 100).roundToInt() / 100.0)) },
                    valueRange = 0.60f..0.95f
                )
            }
        }

        // Offline Backup & Restore (.solarsketch.json)
        item {
            SettingsCard(title = "Offline Backup & Restore") {
                Text(
                    "Export all projects, appliances, assumptions, and custom equipment specs into a portable .solarsketch.json archive via Android SAF.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onBackupAllJson,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.weight(1f).testTag("backup_all_button")
                    ) {
                        Icon(Icons.Default.Backup, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Backup All")
                    }
                    OutlinedButton(
                        onClick = onRestoreBackupJson,
                        modifier = Modifier.weight(1f).testTag("restore_backup_button")
                    ) {
                        Icon(Icons.Default.Restore, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore")
                    }
                }
            }
        }

        // Open-Source Engine & Safety Transparency
        item {
            SettingsCard(title = "Open-Source Calculation Engine") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Code, null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("solarsketch-core (${SolarSketchEngine.ENGINE_VERSION})", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "License: Apache-2.0 · Pure Kotlin deterministic math",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showFormulaDocDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Complete Formula Specification")
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Security, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.preliminary_disclaimer_full),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showFormulaDocDialog) {
        AlertDialog(
            onDismissRequest = { showFormulaDocDialog = false },
            title = { Text("solarsketch-core Formulas") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val specs = listOf(
                        "Daily Energy" to "E_day = E_DC/(η_dc·η_dcdc) + E_AC/η_inv + P_idle·H_idle",
                        "Battery Gross" to "E_batt,gross = (E_day × D_auto) / (DoD × k_temp)",
                        "Battery Ah" to "C_batt,Ah = E_batt,gross / V_nom",
                        "Solar Array" to "P_PV,min = (E_day + E_rec) / (η_batt × η_cc × k_PV × PSH)",
                        "MPPT Current" to "I_cc,MPPT = ((P_PV × η_cc) / V_nom) × f_cc",
                        "Cold Voc" to "V_oc,cold = N_s × V_oc × [1 + (β_Voc/100) × (T_min - 25)]",
                        "Inverter Cont" to "P_inv,cont = (Σ P_AC,sim × f_div) × m_inv ; S_VA = P_inv,cont / PF",
                        "Peak DC Current" to "I_DC,peak = P_AC,cont/(V_nom·η_inv) + P_DC,peak/V_nom"
                    )
                    specs.forEach { (k, eq) ->
                        Column {
                            Text(k, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(eq, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily, fontSize = 11.sp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showFormulaDocDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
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
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            content()
        }
    }
}
