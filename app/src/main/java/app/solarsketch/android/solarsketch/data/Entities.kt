package app.solarsketch.android.solarsketch.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import app.solarsketch.android.solarsketch.core.ApplianceLoad
import app.solarsketch.android.solarsketch.core.BatteryChemistry
import app.solarsketch.android.solarsketch.core.BatterySpec
import app.solarsketch.android.solarsketch.core.ChargeControllerSpec
import app.solarsketch.android.solarsketch.core.ControllerType
import app.solarsketch.android.solarsketch.core.InverterSpec
import app.solarsketch.android.solarsketch.core.LoadCategory
import app.solarsketch.android.solarsketch.core.PowerType
import app.solarsketch.android.solarsketch.core.SolarPanelSpec
import app.solarsketch.android.solarsketch.core.SurgeMode
import app.solarsketch.android.solarsketch.core.SystemAssumptions

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // "Van", "Cabin", "Workshop", "Boat", "Backup"
    val notes: String = "",
    val activeVoltageTier: Int = 12,
    val selectedPanelId: String? = null,
    val selectedBatteryId: String? = null,
    val selectedInverterId: String? = null,
    val selectedControllerId: String? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)

@Entity(
    tableName = "project_appliances",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class ProjectApplianceEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val name: String,
    val category: String, // LoadCategory.name
    val powerType: String, // PowerType.name
    val watts: Double,
    val surgeWatts: Double,
    val quantity: Int = 1,
    val hoursPerDay: Double,
    val dutyCycle: Double = 1.0,
    val isEnabled: Boolean = true,
    val isSimultaneous: Boolean = true,
    val sortOrder: Int = 0
) {
    fun toDomain(): ApplianceLoad = ApplianceLoad(
        id = id,
        name = name,
        category = runCatching { LoadCategory.valueOf(category) }.getOrDefault(LoadCategory.OTHER),
        powerType = runCatching { PowerType.valueOf(powerType) }.getOrDefault(PowerType.DC),
        watts = watts,
        surgeWatts = surgeWatts,
        quantity = quantity,
        hoursPerDay = hoursPerDay,
        dutyCycle = dutyCycle,
        isEnabled = isEnabled,
        isSimultaneous = isSimultaneous
    )
}

@Entity(
    tableName = "system_assumptions",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SystemAssumptionsEntity(
    @PrimaryKey val projectId: String,
    val peakSunHours: Double = 4.5,
    val winterPshOptional: Double? = null,
    val daysOfAutonomy: Double = 2.0,
    val batteryChemistry: String = BatteryChemistry.LIFEPO4.name,
    val useChemistryNominalVoltage: Boolean = false,
    val maxDoD: Double = 0.80,
    val minAmbientTempC: Double = 25.0,
    val tempCapacityFactor: Double = 1.0,
    val batteryRoundTripEff: Double = 0.95,
    val controllerType: String = ControllerType.MPPT.name,
    val controllerEff: Double = 0.96,
    val pvDerateComposite: Double = 0.80,
    val useDetailedPvDerate: Boolean = false,
    val pvTempLossFactor: Double = 0.90,
    val pvSoilingFactor: Double = 0.95,
    val pvWiringMismatchFactor: Double = 0.96,
    val pvAgingFactor: Double = 0.97,
    val inverterEff: Double = 0.90,
    val inverterIdleWatts: Double = 12.0,
    val inverterIdleHours: Double = 8.0,
    val inverterEnabled: Boolean = true,
    val diversityFactor: Double = 1.0,
    val inverterHeadroom: Double = 1.25,
    val powerFactor: Double = 0.85,
    val dcWiringEff: Double = 0.98,
    val dcDcConverterEff: Double = 0.94,
    val enableDcDcStepDownFor12VLoads: Boolean = true,
    val chargeControllerHeadroomFactor: Double = 1.25,
    val surgeMode: String = SurgeMode.SINGLE_LARGEST.name,
    val recoveryFraction: Double = 0.0,
    val recoveryDays: Int = 3,
    val panelSeriesCount: Int = 1,
    val panelParallelCount: Int = 1
) {
    fun toDomain(activeVoltageTier: Int): SystemAssumptions = SystemAssumptions(
        activeVoltageTier = activeVoltageTier,
        peakSunHours = peakSunHours,
        winterPshOptional = winterPshOptional,
        daysOfAutonomy = daysOfAutonomy,
        batteryChemistry = runCatching { BatteryChemistry.valueOf(batteryChemistry) }
            .getOrDefault(BatteryChemistry.LIFEPO4),
        useChemistryNominalVoltage = useChemistryNominalVoltage,
        maxDoD = maxDoD,
        minAmbientTempC = minAmbientTempC,
        tempCapacityFactor = tempCapacityFactor,
        batteryRoundTripEff = batteryRoundTripEff,
        controllerType = runCatching { ControllerType.valueOf(controllerType) }
            .getOrDefault(ControllerType.MPPT),
        controllerEff = controllerEff,
        pvDerateComposite = pvDerateComposite,
        useDetailedPvDerate = useDetailedPvDerate,
        pvTempLossFactor = pvTempLossFactor,
        pvSoilingFactor = pvSoilingFactor,
        pvWiringMismatchFactor = pvWiringMismatchFactor,
        pvAgingFactor = pvAgingFactor,
        inverterEff = inverterEff,
        inverterIdleWatts = inverterIdleWatts,
        inverterIdleHours = inverterIdleHours,
        inverterEnabled = inverterEnabled,
        diversityFactor = diversityFactor,
        inverterHeadroom = inverterHeadroom,
        powerFactor = powerFactor,
        dcWiringEff = dcWiringEff,
        dcDcConverterEff = dcDcConverterEff,
        enableDcDcStepDownFor12VLoads = enableDcDcStepDownFor12VLoads,
        chargeControllerHeadroomFactor = chargeControllerHeadroomFactor,
        surgeMode = runCatching { SurgeMode.valueOf(surgeMode) }.getOrDefault(SurgeMode.SINGLE_LARGEST),
        recoveryFraction = recoveryFraction,
        recoveryDays = recoveryDays,
        panelSeriesCount = panelSeriesCount,
        panelParallelCount = panelParallelCount
    )
}

@Entity(tableName = "equipment_appliances")
data class AppliancePresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val powerType: String,
    val watts: Double,
    val surgeWatts: Double,
    val defaultHoursPerDay: Double,
    val defaultDutyCycle: Double = 1.0,
    val isBuiltIn: Boolean = false
)

@Entity(tableName = "equipment_panels")
data class SolarPanelEntity(
    @PrimaryKey val id: String,
    val manufacturer: String,
    val model: String,
    val ratedWatts: Double,
    val vmp: Double,
    val imp: Double,
    val voc: Double,
    val isc: Double,
    val vocTempCoeffPctPerC: Double = -0.30,
    val weightKg: Double? = null,
    val unitCost: Double? = null
) {
    fun toDomain(): SolarPanelSpec = SolarPanelSpec(
        id, manufacturer, model, ratedWatts, vmp, imp, voc, isc, vocTempCoeffPctPerC, weightKg, unitCost
    )
}

@Entity(tableName = "equipment_batteries")
data class BatteryEntity(
    @PrimaryKey val id: String,
    val manufacturer: String,
    val model: String,
    val chemistry: String,
    val nominalVoltage: Double,
    val voltageTier: Int,
    val capacityAh: Double,
    val recommendedMaxDoD: Double,
    val roundTripEfficiency: Double,
    val maxContinuousDischargeA: Double? = null,
    val maxChargeA: Double? = null,
    val weightKg: Double? = null,
    val unitCost: Double? = null
) {
    fun toDomain(): BatterySpec = BatterySpec(
        id = id,
        manufacturer = manufacturer,
        model = model,
        chemistry = runCatching { BatteryChemistry.valueOf(chemistry) }.getOrDefault(BatteryChemistry.LIFEPO4),
        nominalVoltage = nominalVoltage,
        voltageTier = voltageTier,
        capacityAh = capacityAh,
        recommendedMaxDoD = recommendedMaxDoD,
        roundTripEfficiency = roundTripEfficiency,
        maxContinuousDischargeA = maxContinuousDischargeA,
        maxChargeA = maxChargeA,
        weightKg = weightKg,
        unitCost = unitCost
    )
}

@Entity(tableName = "equipment_inverters")
data class InverterEntity(
    @PrimaryKey val id: String,
    val manufacturer: String,
    val model: String,
    val dcInputVoltageTier: Int,
    val continuousWatts: Double,
    val continuousVA: Double,
    val surgeWatts: Double,
    val efficiency: Double,
    val idleDrawWatts: Double,
    val weightKg: Double? = null,
    val unitCost: Double? = null
) {
    fun toDomain(): InverterSpec = InverterSpec(
        id, manufacturer, model, dcInputVoltageTier, continuousWatts, continuousVA,
        surgeWatts, efficiency, idleDrawWatts, weightKg, unitCost
    )
}

@Entity(tableName = "equipment_controllers")
data class ChargeControllerEntity(
    @PrimaryKey val id: String,
    val manufacturer: String,
    val model: String,
    val type: String,
    val maxPvVoc: Double,
    val maxChargeAmps: Double,
    val supportedVoltageTiersCsv: String, // e.g., "12,24,48"
    val efficiency: Double,
    val unitCost: Double? = null
) {
    fun toDomain(): ChargeControllerSpec = ChargeControllerSpec(
        id = id,
        manufacturer = manufacturer,
        model = model,
        type = runCatching { ControllerType.valueOf(type) }.getOrDefault(ControllerType.MPPT),
        maxPvVoc = maxPvVoc,
        maxChargeAmps = maxChargeAmps,
        supportedVoltageTiers = supportedVoltageTiersCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .ifEmpty { listOf(12, 24) },
        efficiency = efficiency,
        unitCost = unitCost
    )
}

data class ProjectWithDetails(
    @Embedded val project: ProjectEntity,
    @Relation(parentColumn = "id", entityColumn = "projectId")
    val assumptions: SystemAssumptionsEntity?,
    @Relation(parentColumn = "id", entityColumn = "projectId")
    val appliances: List<ProjectApplianceEntity>
)
