package app.solarsketch.android.solarsketch.data

import java.util.UUID
import kotlinx.coroutines.flow.Flow

class SolarSketchRepository(
    private val dao: SolarSketchDao,
    val settingsStore: SettingsStore
) {
    val activeProjects: Flow<List<ProjectWithDetails>> = dao.observeActiveProjectsWithDetails()
    val appliancePresets: Flow<List<AppliancePresetEntity>> = dao.observeAppliancePresets()
    val panels: Flow<List<SolarPanelEntity>> = dao.observePanels()
    val batteries: Flow<List<BatteryEntity>> = dao.observeBatteries()
    val inverters: Flow<List<InverterEntity>> = dao.observeInverters()
    val controllers: Flow<List<ChargeControllerEntity>> = dao.observeControllers()
    val settings: Flow<AppSettings> = settingsStore.settingsFlow

    fun observeProject(projectId: String): Flow<ProjectWithDetails?> = dao.observeProjectWithDetails(projectId)

    suspend fun ensureSeeded() {
        if (dao.getAppliancePresetsOnce().isEmpty()) {
            dao.upsertAppliancePresets(SeedCatalogs.defaultAppliancePresets())
        }
        if (dao.getPanelsOnce().isEmpty()) {
            dao.upsertPanels(SeedCatalogs.defaultPanels())
        }
        if (dao.getBatteriesOnce().isEmpty()) {
            dao.upsertBatteries(SeedCatalogs.defaultBatteries())
        }
        if (dao.getInvertersOnce().isEmpty()) {
            dao.upsertInverters(SeedCatalogs.defaultInverters())
        }
        if (dao.getControllersOnce().isEmpty()) {
            dao.upsertControllers(SeedCatalogs.defaultControllers())
        }
    }

    suspend fun createProjectFromTemplate(
        name: String,
        category: String,
        defaults: DefaultConstants
    ): String {
        val (project, assumptions, appliances) = SeedCatalogs.buildTemplateProject(name, category, defaults)
        dao.insertFullProject(project, assumptions, appliances)
        return project.id
    }

    suspend fun duplicateProject(source: ProjectWithDetails, newName: String? = null): String {
        val newId = "proj-${UUID.randomUUID()}"
        val now = System.currentTimeMillis()
        val clonedProject = source.project.copy(
            id = newId,
            name = newName?.ifBlank { "${source.project.name} (Copy)" } ?: "${source.project.name} (Copy)",
            createdAtEpochMs = now,
            updatedAtEpochMs = now
        )
        val clonedAssumptions = (source.assumptions ?: SystemAssumptionsEntity(projectId = newId))
            .copy(projectId = newId)
        val clonedAppliances = source.appliances.map {
            it.copy(id = UUID.randomUUID().toString(), projectId = newId)
        }
        dao.insertFullProject(clonedProject, clonedAssumptions, clonedAppliances)
        return newId
    }

    suspend fun updateProject(project: ProjectEntity) {
        dao.upsertProject(project.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun deleteProject(projectId: String) {
        dao.deleteProjectById(projectId)
    }

    suspend fun updateAssumptions(project: ProjectEntity, assumptions: SystemAssumptionsEntity) {
        dao.upsertAssumptions(assumptions)
        dao.upsertProject(project.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun upsertAppliance(project: ProjectEntity, appliance: ProjectApplianceEntity) {
        dao.upsertAppliance(appliance)
        dao.upsertProject(project.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun setApplianceEnabled(project: ProjectEntity, applianceId: String, enabled: Boolean) {
        dao.setApplianceEnabled(applianceId, enabled)
        dao.upsertProject(project.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    suspend fun deleteAppliance(project: ProjectEntity, applianceId: String) {
        dao.deleteApplianceById(applianceId)
        dao.upsertProject(project.copy(updatedAtEpochMs = System.currentTimeMillis()))
    }

    // Equipment CRUD
    suspend fun upsertAppliancePreset(preset: AppliancePresetEntity) = dao.upsertAppliancePreset(preset)
    suspend fun deleteAppliancePreset(id: String) = dao.deleteAppliancePreset(id)

    suspend fun upsertPanel(panel: SolarPanelEntity) = dao.upsertPanel(panel)
    suspend fun deletePanel(id: String) = dao.deletePanel(id)

    suspend fun upsertBattery(battery: BatteryEntity) = dao.upsertBattery(battery)
    suspend fun deleteBattery(id: String) = dao.deleteBattery(id)

    suspend fun upsertInverter(inverter: InverterEntity) = dao.upsertInverter(inverter)
    suspend fun deleteInverter(id: String) = dao.deleteInverter(id)

    suspend fun upsertController(controller: ChargeControllerEntity) = dao.upsertController(controller)
    suspend fun deleteController(id: String) = dao.deleteController(id)

    // Snapshots for Export/Import
    suspend fun getAllProjectsOnce() = dao.getAllProjectsWithDetailsOnce()
    suspend fun getAllAppliancePresetsOnce() = dao.getAppliancePresetsOnce()
    suspend fun getAllPanelsOnce() = dao.getPanelsOnce()
    suspend fun getAllBatteriesOnce() = dao.getBatteriesOnce()
    suspend fun getAllInvertersOnce() = dao.getInvertersOnce()
    suspend fun getAllControllersOnce() = dao.getControllersOnce()

    suspend fun insertFullProject(
        project: ProjectEntity,
        assumptions: SystemAssumptionsEntity,
        appliances: List<ProjectApplianceEntity>
    ) = dao.insertFullProject(project, assumptions, appliances)

    suspend fun upsertAppliancePresets(items: List<AppliancePresetEntity>) = dao.upsertAppliancePresets(items)
    suspend fun upsertPanels(items: List<SolarPanelEntity>) = dao.upsertPanels(items)
    suspend fun upsertBatteries(items: List<BatteryEntity>) = dao.upsertBatteries(items)
    suspend fun upsertInverters(items: List<InverterEntity>) = dao.upsertInverters(items)
    suspend fun upsertControllers(items: List<ChargeControllerEntity>) = dao.upsertControllers(items)
}
