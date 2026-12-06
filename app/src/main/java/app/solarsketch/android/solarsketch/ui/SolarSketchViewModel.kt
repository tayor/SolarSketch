package app.solarsketch.android.solarsketch.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.solarsketch.android.solarsketch.core.BatteryChemistry
import app.solarsketch.android.solarsketch.core.CalculationReport
import app.solarsketch.android.solarsketch.core.ControllerType
import app.solarsketch.android.solarsketch.core.FormulaStep
import app.solarsketch.android.solarsketch.core.SolarSketchEngine
import app.solarsketch.android.solarsketch.data.AppSettings
import app.solarsketch.android.solarsketch.data.AppThemeMode
import app.solarsketch.android.solarsketch.data.AppliancePresetEntity
import app.solarsketch.android.solarsketch.data.BatteryEntity
import app.solarsketch.android.solarsketch.data.ChargeControllerEntity
import app.solarsketch.android.solarsketch.data.DefaultConstants
import app.solarsketch.android.solarsketch.data.InverterEntity
import app.solarsketch.android.solarsketch.data.PdfPaperSize
import app.solarsketch.android.solarsketch.data.ProjectApplianceEntity
import app.solarsketch.android.solarsketch.data.ProjectEntity
import app.solarsketch.android.solarsketch.data.ProjectWithDetails
import app.solarsketch.android.solarsketch.data.SettingsStore
import app.solarsketch.android.solarsketch.data.SolarPanelEntity
import app.solarsketch.android.solarsketch.data.SolarSketchDatabase
import app.solarsketch.android.solarsketch.data.SolarSketchRepository
import app.solarsketch.android.solarsketch.data.SystemAssumptionsEntity
import app.solarsketch.android.solarsketch.data.TemperatureUnit
import app.solarsketch.android.solarsketch.data.WeightUnit
import app.solarsketch.android.solarsketch.io.DuplicateStrategy
import app.solarsketch.android.solarsketch.io.EquipmentCatalogType
import app.solarsketch.android.solarsketch.io.EquipmentIoCodec
import app.solarsketch.android.solarsketch.io.ImportPreviewResult
import app.solarsketch.android.solarsketch.pdf.SolarReportPdfGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class ProjectCardSummary(
    val details: ProjectWithDetails,
    val report: CalculationReport
)

data class SolarSketchUiState(
    val isReady: Boolean = false,
    val projects: List<ProjectCardSummary> = emptyList(),
    val appliancePresets: List<AppliancePresetEntity> = emptyList(),
    val panels: List<SolarPanelEntity> = emptyList(),
    val batteries: List<BatteryEntity> = emptyList(),
    val inverters: List<InverterEntity> = emptyList(),
    val controllers: List<ChargeControllerEntity> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val pendingImportPreview: ImportPreviewResult? = null,
    val activeFormulaStep: FormulaStep? = null,
    val isGeneratingPdf: Boolean = false
)

sealed class UiEvent {
    data class Snackbar(val message: String) : UiEvent()
    data class OpenPdfShare(val uri: Uri, val fileName: String) : UiEvent()
    data class NavigateToProject(val projectId: String) : UiEvent()
}

class SolarSketchViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SolarSketchDatabase.getInstance(application)
    private val settingsStore = SettingsStore(application)
    private val repository = SolarSketchRepository(database.dao(), settingsStore)

    private val _pendingImportPreview = MutableStateFlow<ImportPreviewResult?>(null)
    private val _activeFormulaStep = MutableStateFlow<FormulaStep?>(null)
    private val _isGeneratingPdf = MutableStateFlow(false)
    private val _isReady = MutableStateFlow(false)

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    // Track workspace tab programmatically when Formula Inspector jumps to a parameter tab
    private val _requestedWorkspaceTab = MutableStateFlow<Int?>(null)
    val requestedWorkspaceTab: StateFlow<Int?> = _requestedWorkspaceTab.asStateFlow()

    val uiState: StateFlow<SolarSketchUiState> = combine(
        combine(
            repository.activeProjects,
            repository.appliancePresets,
            repository.panels,
            repository.batteries,
            repository.inverters
        ) { projects, presets, panels, batteries, inverters ->
            EquipmentBundle(projects, presets, panels, batteries, inverters)
        },
        combine(
            repository.controllers,
            repository.settings,
            _pendingImportPreview,
            _activeFormulaStep,
            _isGeneratingPdf
        ) { controllers, settings, importPreview, formula, pdfBusy ->
            AuxiliaryBundle(controllers, settings, importPreview, formula, pdfBusy)
        },
        _isReady
    ) { eq, aux, ready ->
        val panelMap = eq.panels.associateBy { it.id }
        val batteryMap = eq.batteries.associateBy { it.id }
        val inverterMap = eq.inverters.associateBy { it.id }
        val controllerMap = aux.controllers.associateBy { it.id }

        val summaries = eq.projects.map { pwd ->
            val assumptions = (pwd.assumptions ?: SystemAssumptionsEntity(pwd.project.id))
                .toDomain(pwd.project.activeVoltageTier)
            val report = SolarSketchEngine.calculate(
                appliances = pwd.appliances.sortedBy { it.sortOrder }.map { it.toDomain() },
                assumptions = assumptions,
                selectedPanel = pwd.project.selectedPanelId?.let { panelMap[it]?.toDomain() },
                selectedBattery = pwd.project.selectedBatteryId?.let { batteryMap[it]?.toDomain() },
                selectedInverter = pwd.project.selectedInverterId?.let { inverterMap[it]?.toDomain() },
                selectedController = pwd.project.selectedControllerId?.let { controllerMap[it]?.toDomain() }
            )
            ProjectCardSummary(pwd, report)
        }

        SolarSketchUiState(
            isReady = ready,
            projects = summaries,
            appliancePresets = eq.presets,
            panels = eq.panels,
            batteries = eq.batteries,
            inverters = eq.inverters,
            controllers = aux.controllers,
            settings = aux.settings,
            pendingImportPreview = aux.importPreview,
            activeFormulaStep = aux.formula,
            isGeneratingPdf = aux.pdfBusy
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SolarSketchUiState()
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
            _isReady.value = true
        }
    }

    // -------------------------------------------------------------------------
    // Formula Inspector
    // -------------------------------------------------------------------------
    fun openFormula(step: FormulaStep?) {
        _activeFormulaStep.value = step
    }

    fun dismissFormula() {
        _activeFormulaStep.value = null
    }

    fun jumpToWorkspaceTab(tabKey: String) {
        _activeFormulaStep.value = null
        _requestedWorkspaceTab.value = when (tabKey) {
            "loads" -> 0
            "battery" -> 1
            "solar" -> 2
            "inverter" -> 3
            "voltage" -> 4
            else -> null
        }
    }

    fun consumeRequestedWorkspaceTab() {
        _requestedWorkspaceTab.value = null
    }

    // -------------------------------------------------------------------------
    // Project Actions
    // -------------------------------------------------------------------------
    fun createProject(name: String, category: String) {
        viewModelScope.launch {
            val id = repository.createProjectFromTemplate(
                name = name,
                category = category,
                defaults = uiState.value.settings.defaults
            )
            _events.emit(UiEvent.NavigateToProject(id))
        }
    }

    fun duplicateProject(summary: ProjectCardSummary) {
        viewModelScope.launch {
            repository.duplicateProject(summary.details)
            _events.emit(UiEvent.Snackbar("Duplicated '${summary.details.project.name}'"))
        }
    }

    fun updateProjectMeta(project: ProjectEntity, name: String, category: String, notes: String) {
        viewModelScope.launch {
            repository.updateProject(
                project.copy(
                    name = name.ifBlank { project.name },
                    category = category,
                    notes = notes
                )
            )
        }
    }

    fun deleteProject(projectId: String, name: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            _events.emit(UiEvent.Snackbar("Deleted '$name'"))
        }
    }

    fun setProjectVoltageTier(project: ProjectEntity, tier: Int) {
        viewModelScope.launch {
            repository.updateProject(project.copy(activeVoltageTier = tier))
        }
    }

    fun selectProjectEquipment(
        project: ProjectEntity,
        panelId: String? = project.selectedPanelId,
        batteryId: String? = project.selectedBatteryId,
        inverterId: String? = project.selectedInverterId,
        controllerId: String? = project.selectedControllerId
    ) {
        viewModelScope.launch {
            repository.updateProject(
                project.copy(
                    selectedPanelId = panelId,
                    selectedBatteryId = batteryId,
                    selectedInverterId = inverterId,
                    selectedControllerId = controllerId
                )
            )
        }
    }

    fun updateAssumptions(
        project: ProjectEntity,
        transform: (SystemAssumptionsEntity) -> SystemAssumptionsEntity
    ) {
        val current = uiState.value.projects.firstOrNull { it.details.project.id == project.id }
            ?.details?.assumptions ?: SystemAssumptionsEntity(project.id)
        viewModelScope.launch {
            repository.updateAssumptions(project, transform(current))
        }
    }

    fun changeBatteryChemistry(project: ProjectEntity, chemistry: BatteryChemistry) {
        updateAssumptions(project) { a ->
            val suggestedTempFactor = SolarSketchEngine.suggestedTempCapacityFactor(chemistry, a.minAmbientTempC)
            a.copy(
                batteryChemistry = chemistry.name,
                maxDoD = chemistry.defaultDoD,
                batteryRoundTripEff = chemistry.defaultRoundTripEff,
                tempCapacityFactor = suggestedTempFactor
            )
        }
    }

    fun changeControllerType(project: ProjectEntity, type: ControllerType) {
        updateAssumptions(project) { a ->
            a.copy(
                controllerType = type.name,
                controllerEff = type.defaultEfficiency
            )
        }
    }

    // -------------------------------------------------------------------------
    // Appliance Load Actions
    // -------------------------------------------------------------------------
    fun toggleAppliance(project: ProjectEntity, applianceId: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.setApplianceEnabled(project, applianceId, enabled)
        }
    }

    fun saveAppliance(project: ProjectEntity, appliance: ProjectApplianceEntity) {
        viewModelScope.launch {
            repository.upsertAppliance(project, appliance)
        }
    }

    fun addApplianceFromPreset(project: ProjectEntity, preset: AppliancePresetEntity, nextOrder: Int) {
        viewModelScope.launch {
            val entity = ProjectApplianceEntity(
                id = UUID.randomUUID().toString(),
                projectId = project.id,
                name = preset.name,
                category = preset.category,
                powerType = preset.powerType,
                watts = preset.watts,
                surgeWatts = preset.surgeWatts,
                quantity = 1,
                hoursPerDay = preset.defaultHoursPerDay,
                dutyCycle = preset.defaultDutyCycle,
                isEnabled = true,
                isSimultaneous = true,
                sortOrder = nextOrder
            )
            repository.upsertAppliance(project, entity)
        }
    }

    fun deleteAppliance(project: ProjectEntity, applianceId: String) {
        viewModelScope.launch {
            repository.deleteAppliance(project, applianceId)
        }
    }

    // -------------------------------------------------------------------------
    // Equipment Catalog CRUD
    // -------------------------------------------------------------------------
    fun saveAppliancePreset(preset: AppliancePresetEntity) = viewModelScope.launch {
        repository.upsertAppliancePreset(preset)
    }

    fun deleteAppliancePreset(id: String) = viewModelScope.launch {
        repository.deleteAppliancePreset(id)
    }

    fun savePanel(panel: SolarPanelEntity) = viewModelScope.launch {
        repository.upsertPanel(panel)
    }

    fun deletePanel(id: String) = viewModelScope.launch {
        repository.deletePanel(id)
    }

    fun saveBattery(battery: BatteryEntity) = viewModelScope.launch {
        repository.upsertBattery(battery)
    }

    fun deleteBattery(id: String) = viewModelScope.launch {
        repository.deleteBattery(id)
    }

    fun saveInverter(inverter: InverterEntity) = viewModelScope.launch {
        repository.upsertInverter(inverter)
    }

    fun deleteInverter(id: String) = viewModelScope.launch {
        repository.deleteInverter(id)
    }

    fun saveController(controller: ChargeControllerEntity) = viewModelScope.launch {
        repository.upsertController(controller)
    }

    fun deleteController(id: String) = viewModelScope.launch {
        repository.deleteController(id)
    }

    // -------------------------------------------------------------------------
    // SAF Offline JSON/CSV Import, Export & Full Backup
    // -------------------------------------------------------------------------
    fun previewImportFromUri(uri: Uri, expectedCsvType: EquipmentCatalogType?) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val raw = getApplication<Application>().contentResolver
                    .openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: run {
                        _events.emit(UiEvent.Snackbar("Could not read selected file."))
                        return@launch
                    }
                val trimmed = raw.trimStart()
                val preview = if (trimmed.startsWith("{") || expectedCsvType == null) {
                    EquipmentIoCodec.parseJsonImport(raw)
                } else {
                    EquipmentIoCodec.parseCsvImport(raw, expectedCsvType)
                }
                _pendingImportPreview.value = preview
            } catch (e: Exception) {
                _events.emit(UiEvent.Snackbar("Import read error: ${e.localizedMessage ?: "Unknown"}"))
            }
        }
    }

    fun dismissImportPreview() {
        _pendingImportPreview.value = null
    }

    fun commitImportPreview(strategy: DuplicateStrategy) {
        val preview = _pendingImportPreview.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            var importedCount = 0
            if (preview.appliances.isNotEmpty()) {
                val existingIds = repository.getAllAppliancePresetsOnce().map { it.id }.toSet()
                val resolved = preview.appliances.mapNotNull { item ->
                    when {
                        item.id !in existingIds -> item
                        strategy == DuplicateStrategy.SKIP -> null
                        strategy == DuplicateStrategy.OVERWRITE -> item
                        else -> item.copy(id = "app-${UUID.randomUUID()}")
                    }
                }
                repository.upsertAppliancePresets(resolved)
                importedCount += resolved.size
            }
            if (preview.panels.isNotEmpty()) {
                val existingIds = repository.getAllPanelsOnce().map { it.id }.toSet()
                val resolved = preview.panels.mapNotNull { item ->
                    when {
                        item.id !in existingIds -> item
                        strategy == DuplicateStrategy.SKIP -> null
                        strategy == DuplicateStrategy.OVERWRITE -> item
                        else -> item.copy(id = "panel-${UUID.randomUUID()}")
                    }
                }
                repository.upsertPanels(resolved)
                importedCount += resolved.size
            }
            if (preview.batteries.isNotEmpty()) {
                val existingIds = repository.getAllBatteriesOnce().map { it.id }.toSet()
                val resolved = preview.batteries.mapNotNull { item ->
                    when {
                        item.id !in existingIds -> item
                        strategy == DuplicateStrategy.SKIP -> null
                        strategy == DuplicateStrategy.OVERWRITE -> item
                        else -> item.copy(id = "batt-${UUID.randomUUID()}")
                    }
                }
                repository.upsertBatteries(resolved)
                importedCount += resolved.size
            }
            if (preview.inverters.isNotEmpty()) {
                val existingIds = repository.getAllInvertersOnce().map { it.id }.toSet()
                val resolved = preview.inverters.mapNotNull { item ->
                    when {
                        item.id !in existingIds -> item
                        strategy == DuplicateStrategy.SKIP -> null
                        strategy == DuplicateStrategy.OVERWRITE -> item
                        else -> item.copy(id = "inv-${UUID.randomUUID()}")
                    }
                }
                repository.upsertInverters(resolved)
                importedCount += resolved.size
            }
            if (preview.controllers.isNotEmpty()) {
                val existingIds = repository.getAllControllersOnce().map { it.id }.toSet()
                val resolved = preview.controllers.mapNotNull { item ->
                    when {
                        item.id !in existingIds -> item
                        strategy == DuplicateStrategy.SKIP -> null
                        strategy == DuplicateStrategy.OVERWRITE -> item
                        else -> item.copy(id = "cc-${UUID.randomUUID()}")
                    }
                }
                repository.upsertControllers(resolved)
                importedCount += resolved.size
            }
            if (preview.projects.isNotEmpty()) {
                val existingIds = repository.getAllProjectsOnce().map { it.project.id }.toSet()
                preview.projects.forEach { (proj, assumptions, loads) ->
                    when {
                        proj.id !in existingIds -> {
                            repository.insertFullProject(proj, assumptions, loads)
                            importedCount++
                        }
                        strategy == DuplicateStrategy.SKIP -> Unit
                        strategy == DuplicateStrategy.OVERWRITE -> {
                            repository.insertFullProject(proj, assumptions, loads)
                            importedCount++
                        }
                        else -> {
                            val newId = "proj-${UUID.randomUUID()}"
                            repository.insertFullProject(
                                proj.copy(id = newId, name = "${proj.name} (Imported)"),
                                assumptions.copy(projectId = newId),
                                loads.map { it.copy(id = UUID.randomUUID().toString(), projectId = newId) }
                            )
                            importedCount++
                        }
                    }
                }
            }
            _pendingImportPreview.value = null
            _events.emit(UiEvent.Snackbar("Imported $importedCount record(s) successfully."))
        }
    }

    fun exportEquipmentJsonToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val json = EquipmentIoCodec.exportEquipmentJson(
                    catalogName = "SolarSketch Equipment Catalog",
                    appliances = repository.getAllAppliancePresetsOnce(),
                    panels = repository.getAllPanelsOnce(),
                    batteries = repository.getAllBatteriesOnce(),
                    inverters = repository.getAllInvertersOnce(),
                    controllers = repository.getAllControllersOnce()
                )
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use {
                    it.write(json.toByteArray(Charsets.UTF_8))
                }
                _events.emit(UiEvent.Snackbar("Exported equipment catalog JSON."))
            } catch (e: Exception) {
                _events.emit(UiEvent.Snackbar("Export failed: ${e.localizedMessage ?: "Error"}"))
            }
        }
    }

    fun exportFullBackupToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val json = EquipmentIoCodec.exportFullBackupJson(
                    projects = repository.getAllProjectsOnce(),
                    appliances = repository.getAllAppliancePresetsOnce(),
                    panels = repository.getAllPanelsOnce(),
                    batteries = repository.getAllBatteriesOnce(),
                    inverters = repository.getAllInvertersOnce(),
                    controllers = repository.getAllControllersOnce()
                )
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use {
                    it.write(json.toByteArray(Charsets.UTF_8))
                }
                _events.emit(UiEvent.Snackbar("Saved full .solarsketch.json backup."))
            } catch (e: Exception) {
                _events.emit(UiEvent.Snackbar("Backup failed: ${e.localizedMessage ?: "Error"}"))
            }
        }
    }

    fun exportSampleCsvTemplateToUri(uri: Uri, type: EquipmentCatalogType) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val csv = EquipmentIoCodec.sampleCsvTemplate(type)
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use {
                    it.write(csv.toByteArray(Charsets.UTF_8))
                }
                _events.emit(UiEvent.Snackbar("Saved sample ${type.label} CSV template."))
            } catch (e: Exception) {
                _events.emit(UiEvent.Snackbar("Could not save template: ${e.localizedMessage ?: "Error"}"))
            }
        }
    }

    // -------------------------------------------------------------------------
    // Offline Vector PDF Engineering Report Generation
    // -------------------------------------------------------------------------
    fun generateAndSharePdf(summary: ProjectCardSummary) {
        viewModelScope.launch {
            _isGeneratingPdf.value = true
            try {
                val app = getApplication<Application>()
                val safeName = summary.details.project.name
                    .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                    .take(32)
                    .ifBlank { "SolarSketch_Report" }
                val fileName = "${safeName}_SolarSketch.pdf"
                val outFile = File(File(app.cacheDir, "exports"), fileName)

                withContext(Dispatchers.Default) {
                    SolarReportPdfGenerator.generateReportPdf(
                        context = app,
                        projectDetails = summary.details,
                        report = summary.report,
                        settings = uiState.value.settings,
                        outputFile = outFile
                    )
                }

                val contentUri = FileProvider.getUriForFile(
                    app,
                    "${app.packageName}.fileprovider",
                    outFile
                )
                _events.emit(UiEvent.OpenPdfShare(contentUri, fileName))
            } catch (e: Exception) {
                _events.emit(UiEvent.Snackbar("PDF generation failed: ${e.localizedMessage ?: "Error"}"))
            } finally {
                _isGeneratingPdf.value = false
            }
        }
    }

    fun exportPdfToSafUri(summary: ProjectCardSummary, uri: Uri) {
        viewModelScope.launch {
            _isGeneratingPdf.value = true
            try {
                val app = getApplication<Application>()
                val tmpFile = File(File(app.cacheDir, "exports"), "temp_export.pdf")
                withContext(Dispatchers.Default) {
                    SolarReportPdfGenerator.generateReportPdf(
                        context = app,
                        projectDetails = summary.details,
                        report = summary.report,
                        settings = uiState.value.settings,
                        outputFile = tmpFile
                    )
                    app.contentResolver.openOutputStream(uri)?.use { out ->
                        tmpFile.inputStream().use { input -> input.copyTo(out) }
                    }
                }
                _events.emit(UiEvent.Snackbar("Saved engineering PDF report."))
            } catch (e: Exception) {
                _events.emit(UiEvent.Snackbar("Could not save PDF: ${e.localizedMessage ?: "Error"}"))
            } finally {
                _isGeneratingPdf.value = false
            }
        }
    }

    // -------------------------------------------------------------------------
    // Settings Actions
    // -------------------------------------------------------------------------
    fun acceptSafetyDisclaimer() = viewModelScope.launch { settingsStore.acceptDisclaimer() }
    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch { settingsStore.setThemeMode(mode) }
    fun setTemperatureUnit(unit: TemperatureUnit) = viewModelScope.launch { settingsStore.setTemperatureUnit(unit) }
    fun setWeightUnit(unit: WeightUnit) = viewModelScope.launch { settingsStore.setWeightUnit(unit) }
    fun setCurrencySymbol(symbol: String) = viewModelScope.launch { settingsStore.setCurrencySymbol(symbol) }
    fun setPdfPaperSize(size: PdfPaperSize) = viewModelScope.launch { settingsStore.setPdfPaperSize(size) }
    fun updateDefaultConstants(defaults: DefaultConstants) = viewModelScope.launch {
        settingsStore.updateDefaultConstants(defaults)
    }

    private data class EquipmentBundle(
        val projects: List<ProjectWithDetails>,
        val presets: List<AppliancePresetEntity>,
        val panels: List<SolarPanelEntity>,
        val batteries: List<BatteryEntity>,
        val inverters: List<InverterEntity>
    )

    private data class AuxiliaryBundle(
        val controllers: List<ChargeControllerEntity>,
        val settings: AppSettings,
        val importPreview: ImportPreviewResult?,
        val formula: FormulaStep?,
        val pdfBusy: Boolean
    )
}
