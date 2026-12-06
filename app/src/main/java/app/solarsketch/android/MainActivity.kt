package app.solarsketch.android

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.solarsketch.android.solarsketch.io.EquipmentCatalogType
import app.solarsketch.android.solarsketch.ui.ProjectCardSummary
import app.solarsketch.android.solarsketch.ui.SolarSketchViewModel
import app.solarsketch.android.solarsketch.ui.UiEvent
import app.solarsketch.android.solarsketch.ui.components.FirstRunSafetyDialog
import app.solarsketch.android.solarsketch.ui.components.FormulaInspectorBottomSheet
import app.solarsketch.android.solarsketch.ui.screens.EquipmentLibraryScreen
import app.solarsketch.android.solarsketch.ui.screens.ImportValidationPreviewDialog
import app.solarsketch.android.solarsketch.ui.screens.ProjectsScreen
import app.solarsketch.android.solarsketch.ui.screens.SettingsScreen
import app.solarsketch.android.solarsketch.ui.screens.WorkspaceScreen
import app.solarsketch.android.ui.theme.ForestPrimary
import app.solarsketch.android.ui.theme.SolarSketchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SolarSketchApp()
        }
    }
}

@Composable
fun SolarSketchApp(viewModel: SolarSketchViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestedWorkspaceTab by viewModel.requestedWorkspaceTab.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var topTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var activeProjectId by rememberSaveable { mutableStateOf<String?>(null) }

    // SAF Activity Result Launchers (zero storage permissions!)
    var pendingCsvImportType by remember { mutableStateOf<EquipmentCatalogType?>(null) }
    var pendingSampleCsvType by remember { mutableStateOf(EquipmentCatalogType.APPLIANCES) }
    var pendingPdfExportSummary by remember { mutableStateOf<ProjectCardSummary?>(null) }

    val openImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.previewImportFromUri(uri, pendingCsvImportType)
        }
    }

    val saveEquipmentJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportEquipmentJsonToUri(uri)
    }

    val saveFullBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportFullBackupToUri(uri)
    }

    val saveSampleCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) viewModel.exportSampleCsvTemplateToUri(uri, pendingSampleCsvType)
    }

    val savePdfSafLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val summary = pendingPdfExportSummary
        if (uri != null && summary != null) {
            viewModel.exportPdfToSafUri(summary, uri)
        }
    }

    // Collect one-shot UI events (Snackbar, PDF Share Sheet, Navigate to newly created project)
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> snackbarHostState.showSnackbar(event.message)
                is UiEvent.NavigateToProject -> activeProjectId = event.projectId
                is UiEvent.OpenPdfShare -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, event.uri)
                        putExtra(Intent.EXTRA_SUBJECT, "SolarSketch Engineering Summary: ${event.fileName}")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, "Share or Open SolarSketch PDF"))
                    }.onFailure {
                        snackbarHostState.showSnackbar("Generated PDF: ${event.fileName}")
                    }
                }
            }
        }
    }

    // Back handler when inside Active Project Workspace
    BackHandler(enabled = activeProjectId != null) {
        activeProjectId = null
    }

    SolarSketchTheme(themeMode = uiState.settings.themeMode) {
        val activeSummary = activeProjectId?.let { id ->
            uiState.projects.firstOrNull { it.details.project.id == id }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (activeSummary == null) {
                    Column {
                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            tonalElevation = 0.dp
                        ) {
                            val navItems = listOf(
                                Triple("Projects", Icons.Filled.GridView, Icons.Outlined.GridView),
                                Triple("Equipment", Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
                                Triple("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
                            )
                            navItems.forEachIndexed { idx, (label, filled, outlined) ->
                                val selected = topTabIndex == idx
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { topTabIndex = idx },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) filled else outlined,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${label.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (!uiState.isReady) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (activeSummary != null) {
                WorkspaceScreen(
                    summary = activeSummary,
                    appliancePresets = uiState.appliancePresets,
                    panels = uiState.panels,
                    batteries = uiState.batteries,
                    inverters = uiState.inverters,
                    controllers = uiState.controllers,
                    settings = uiState.settings,
                    isGeneratingPdf = uiState.isGeneratingPdf,
                    requestedTab = requestedWorkspaceTab,
                    onConsumeRequestedTab = viewModel::consumeRequestedWorkspaceTab,
                    onBack = { activeProjectId = null },
                    onOpenFormula = viewModel::openFormula,
                    onUpdateProjectMeta = viewModel::updateProjectMeta,
                    onSetVoltageTier = viewModel::setProjectVoltageTier,
                    onSelectEquipment = viewModel::selectProjectEquipment,
                    onUpdateAssumptions = viewModel::updateAssumptions,
                    onChangeBatteryChemistry = viewModel::changeBatteryChemistry,
                    onChangeControllerType = viewModel::changeControllerType,
                    onToggleAppliance = viewModel::toggleAppliance,
                    onSaveAppliance = viewModel::saveAppliance,
                    onAddPresetAppliance = viewModel::addApplianceFromPreset,
                    onDeleteAppliance = viewModel::deleteAppliance,
                    onSharePdf = viewModel::generateAndSharePdf,
                    onSavePdfSaf = { sum ->
                        pendingPdfExportSummary = sum
                        val safe = sum.details.project.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "SolarSketch" }
                        savePdfSafLauncher.launch("${safe}_SolarSketch.pdf")
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                when (topTabIndex) {
                    0 -> ProjectsScreen(
                        projects = uiState.projects,
                        settings = uiState.settings,
                        onOpenProject = { activeProjectId = it },
                        onCreateProject = viewModel::createProject,
                        onDuplicateProject = viewModel::duplicateProject,
                        onDeleteProject = viewModel::deleteProject,
                        onExportPdf = viewModel::generateAndSharePdf,
                        modifier = Modifier.padding(innerPadding)
                    )
                    1 -> EquipmentLibraryScreen(
                        appliances = uiState.appliancePresets,
                        panels = uiState.panels,
                        batteries = uiState.batteries,
                        inverters = uiState.inverters,
                        controllers = uiState.controllers,
                        currencySymbol = uiState.settings.currencySymbol,
                        onSaveAppliance = viewModel::saveAppliancePreset,
                        onDeleteAppliance = viewModel::deleteAppliancePreset,
                        onSavePanel = viewModel::savePanel,
                        onDeletePanel = viewModel::deletePanel,
                        onSaveBattery = viewModel::saveBattery,
                        onDeleteBattery = viewModel::deleteBattery,
                        onSaveInverter = viewModel::saveInverter,
                        onDeleteInverter = viewModel::deleteInverter,
                        onSaveController = viewModel::saveController,
                        onDeleteController = viewModel::deleteController,
                        onRequestImportJsonOrCsv = { type ->
                            pendingCsvImportType = type
                            openImportLauncher.launch(arrayOf("application/json", "text/csv", "text/comma-separated-values", "text/plain", "*/*"))
                        },
                        onRequestExportJson = {
                            saveEquipmentJsonLauncher.launch("solarsketch_equipment_catalog.json")
                        },
                        onRequestSampleCsv = { type ->
                            pendingSampleCsvType = type
                            saveSampleCsvLauncher.launch("solarsketch_${type.name.lowercase()}_template.csv")
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                    2 -> SettingsScreen(
                        settings = uiState.settings,
                        onSetThemeMode = viewModel::setThemeMode,
                        onSetTemperatureUnit = viewModel::setTemperatureUnit,
                        onSetWeightUnit = viewModel::setWeightUnit,
                        onSetCurrency = viewModel::setCurrencySymbol,
                        onSetPdfPaperSize = viewModel::setPdfPaperSize,
                        onUpdateDefaults = viewModel::updateDefaultConstants,
                        onBackupAllJson = {
                            saveFullBackupLauncher.launch("backup.solarsketch.json")
                        },
                        onRestoreBackupJson = {
                            pendingCsvImportType = null
                            openImportLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

        // Mandatory First-Run Safety Disclaimer Modal (SAF-01)
        if (uiState.isReady && !uiState.settings.disclaimerAccepted) {
            FirstRunSafetyDialog(onAcknowledge = viewModel::acceptSafetyDisclaimer)
        }

        // Global Glass-Box Formula Inspector Bottom Sheet (FR-08)
        uiState.activeFormulaStep?.let { step ->
            FormulaInspectorBottomSheet(
                step = step,
                onDismiss = viewModel::dismissFormula,
                onNavigateToTab = viewModel::jumpToWorkspaceTab
            )
        }

        // Pre-Import Validation & Preview Modal (FR-09.2)
        uiState.pendingImportPreview?.let { preview ->
            ImportValidationPreviewDialog(
                preview = preview,
                onDismiss = viewModel::dismissImportPreview,
                onConfirmImport = viewModel::commitImportPreview
            )
        }
    }
}
