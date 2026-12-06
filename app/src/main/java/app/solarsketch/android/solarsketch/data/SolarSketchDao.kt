package app.solarsketch.android.solarsketch.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SolarSketchDao {

    // Projects
    @Transaction
    @Query("SELECT * FROM projects WHERE isArchived = 0 ORDER BY updatedAtEpochMs DESC")
    fun observeActiveProjectsWithDetails(): Flow<List<ProjectWithDetails>>

    @Transaction
    @Query("SELECT * FROM projects WHERE id = :projectId")
    fun observeProjectWithDetails(projectId: String): Flow<ProjectWithDetails?>

    @Transaction
    @Query("SELECT * FROM projects ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllProjectsWithDetailsOnce(): List<ProjectWithDetails>

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun getProjectCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProjectById(projectId: String)

    // Assumptions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAssumptions(assumptions: SystemAssumptionsEntity)

    // Appliances
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppliance(appliance: ProjectApplianceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppliances(appliances: List<ProjectApplianceEntity>)

    @Query("DELETE FROM project_appliances WHERE id = :applianceId")
    suspend fun deleteApplianceById(applianceId: String)

    @Query("UPDATE project_appliances SET isEnabled = :enabled WHERE id = :applianceId")
    suspend fun setApplianceEnabled(applianceId: String, enabled: Boolean)

    @Transaction
    suspend fun insertFullProject(
        project: ProjectEntity,
        assumptions: SystemAssumptionsEntity,
        appliances: List<ProjectApplianceEntity>
    ) {
        upsertProject(project)
        upsertAssumptions(assumptions)
        if (appliances.isNotEmpty()) {
            upsertAppliances(appliances)
        }
    }

    // Equipment: Appliance Presets
    @Query("SELECT * FROM equipment_appliances ORDER BY category ASC, name ASC")
    fun observeAppliancePresets(): Flow<List<AppliancePresetEntity>>

    @Query("SELECT * FROM equipment_appliances")
    suspend fun getAppliancePresetsOnce(): List<AppliancePresetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppliancePreset(preset: AppliancePresetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppliancePresets(presets: List<AppliancePresetEntity>)

    @Query("DELETE FROM equipment_appliances WHERE id = :id")
    suspend fun deleteAppliancePreset(id: String)

    // Equipment: Solar Panels
    @Query("SELECT * FROM equipment_panels ORDER BY ratedWatts ASC")
    fun observePanels(): Flow<List<SolarPanelEntity>>

    @Query("SELECT * FROM equipment_panels")
    suspend fun getPanelsOnce(): List<SolarPanelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPanel(panel: SolarPanelEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPanels(panels: List<SolarPanelEntity>)

    @Query("DELETE FROM equipment_panels WHERE id = :id")
    suspend fun deletePanel(id: String)

    // Equipment: Batteries
    @Query("SELECT * FROM equipment_batteries ORDER BY voltageTier ASC, capacityAh ASC")
    fun observeBatteries(): Flow<List<BatteryEntity>>

    @Query("SELECT * FROM equipment_batteries")
    suspend fun getBatteriesOnce(): List<BatteryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBattery(battery: BatteryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBatteries(batteries: List<BatteryEntity>)

    @Query("DELETE FROM equipment_batteries WHERE id = :id")
    suspend fun deleteBattery(id: String)

    // Equipment: Inverters
    @Query("SELECT * FROM equipment_inverters ORDER BY dcInputVoltageTier ASC, continuousWatts ASC")
    fun observeInverters(): Flow<List<InverterEntity>>

    @Query("SELECT * FROM equipment_inverters")
    suspend fun getInvertersOnce(): List<InverterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInverter(inverter: InverterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInverters(inverters: List<InverterEntity>)

    @Query("DELETE FROM equipment_inverters WHERE id = :id")
    suspend fun deleteInverter(id: String)

    // Equipment: Charge Controllers
    @Query("SELECT * FROM equipment_controllers ORDER BY maxChargeAmps ASC")
    fun observeControllers(): Flow<List<ChargeControllerEntity>>

    @Query("SELECT * FROM equipment_controllers")
    suspend fun getControllersOnce(): List<ChargeControllerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertController(controller: ChargeControllerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertControllers(controllers: List<ChargeControllerEntity>)

    @Query("DELETE FROM equipment_controllers WHERE id = :id")
    suspend fun deleteController(id: String)
}
