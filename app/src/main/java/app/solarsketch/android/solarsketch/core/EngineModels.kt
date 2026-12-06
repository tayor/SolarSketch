package app.solarsketch.android.solarsketch.core

/**
 * Pure-Kotlin open-source calculation engine domain models (solarsketch-core).
 * Zero Android framework imports — deterministic double-precision math.
 */

enum class PowerType(val label: String) {
    DC("DC"),
    AC("AC")
}

enum class LoadCategory(val label: String) {
    REFRIGERATION("Refrigeration"),
    LIGHTING("Lighting"),
    COMPUTING("Computing"),
    COOKING("Cooking"),
    CLIMATE("Climate"),
    PUMPS_TOOLS("Pumps/Tools"),
    OTHER("Other")
}

enum class BatteryChemistry(
    val displayName: String,
    val defaultDoD: Double,
    val defaultRoundTripEff: Double,
    val cellNominal12V: Double,
    val cellNominal24V: Double,
    val cellNominal48V: Double
) {
    LIFEPO4("LiFePO4", 0.80, 0.95, 12.8, 25.6, 51.2),
    AGM_GEL("AGM / Gel", 0.50, 0.85, 12.0, 24.0, 48.0),
    FLOODED_LEAD_ACID("Flooded Lead-Acid", 0.50, 0.80, 12.0, 24.0, 48.0),
    CUSTOM("Custom", 0.80, 0.92, 12.0, 24.0, 48.0);

    fun nominalVoltageForTier(tier: Int, useChemistryNominal: Boolean): Double {
        if (!useChemistryNominal) return tier.toDouble()
        return when (tier) {
            12 -> cellNominal12V
            24 -> cellNominal24V
            48 -> cellNominal48V
            else -> tier.toDouble()
        }
    }
}

enum class ControllerType(val label: String, val defaultEfficiency: Double) {
    MPPT("MPPT", 0.96),
    PWM("PWM", 0.75)
}

enum class SurgeMode(val label: String) {
    SINGLE_LARGEST("Single-Largest Start"),
    ALL_SUM("All Surges Simultaneous")
}

enum class VoltageAdvisory(val label: String) {
    OPTIMAL("Standard"),
    ELEVATED("High current"),
    WARNING("Caution")
}

enum class CompatibilityStatus(val label: String) {
    PASS("Pass"),
    CAUTION("Caution"),
    FAIL("Fail")
}

data class ApplianceLoad(
    val id: String,
    val name: String,
    val category: LoadCategory,
    val powerType: PowerType,
    val watts: Double,
    val surgeWatts: Double,
    val quantity: Int = 1,
    val hoursPerDay: Double,
    val dutyCycle: Double = 1.0, // 0.0..1.0
    val isEnabled: Boolean = true,
    val isSimultaneous: Boolean = true
) {
    val dailyWhRaw: Double
        get() = if (!isEnabled) 0.0 else watts.coerceAtLeast(0.0) * quantity.coerceAtLeast(0) *
            hoursPerDay.coerceIn(0.0, 24.0) * dutyCycle.coerceIn(0.0, 1.0)
}

data class SystemAssumptions(
    val activeVoltageTier: Int = 12, // 12, 24, 48
    val peakSunHours: Double = 4.5,
    val winterPshOptional: Double? = null,
    val daysOfAutonomy: Double = 2.0,
    val batteryChemistry: BatteryChemistry = BatteryChemistry.LIFEPO4,
    val useChemistryNominalVoltage: Boolean = false,
    val maxDoD: Double = 0.80,
    val minAmbientTempC: Double = 25.0,
    val tempCapacityFactor: Double = 1.0,
    val batteryRoundTripEff: Double = 0.95,
    val controllerType: ControllerType = ControllerType.MPPT,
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
    val surgeMode: SurgeMode = SurgeMode.SINGLE_LARGEST,
    val recoveryFraction: Double = 0.0,
    val recoveryDays: Int = 3,
    val panelSeriesCount: Int = 1,
    val panelParallelCount: Int = 1
) {
    val effectivePvDerate: Double
        get() = if (useDetailedPvDerate) {
            (pvTempLossFactor * pvSoilingFactor * pvWiringMismatchFactor * pvAgingFactor)
                .coerceIn(0.40, 1.00)
        } else {
            pvDerateComposite.coerceIn(0.40, 1.00)
        }
}

data class SolarPanelSpec(
    val id: String,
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
)

data class BatterySpec(
    val id: String,
    val manufacturer: String,
    val model: String,
    val chemistry: BatteryChemistry,
    val nominalVoltage: Double,
    val voltageTier: Int,
    val capacityAh: Double,
    val recommendedMaxDoD: Double,
    val roundTripEfficiency: Double,
    val maxContinuousDischargeA: Double? = null,
    val maxChargeA: Double? = null,
    val weightKg: Double? = null,
    val unitCost: Double? = null
)

data class InverterSpec(
    val id: String,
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
)

data class ChargeControllerSpec(
    val id: String,
    val manufacturer: String,
    val model: String,
    val type: ControllerType,
    val maxPvVoc: Double,
    val maxChargeAmps: Double,
    val supportedVoltageTiers: List<Int>,
    val efficiency: Double,
    val unitCost: Double? = null
)

data class InputReference(
    val symbol: String,
    val label: String,
    val formattedValue: String,
    val targetTab: String // "loads", "battery", "solar", "inverter", "voltage"
)

data class FormulaStep(
    val id: String,
    val title: String,
    val plainDescription: String,
    val symbolicFormula: String,
    val substitutedExpression: String,
    val resultValue: Double,
    val formattedResult: String,
    val secondaryResult: String? = null,
    val unit: String,
    val inputsUsed: List<InputReference>,
    val engineRef: String = "SS-CORE-1.0.0"
)

data class LoadSummaryResult(
    val rawDcWh: Double,
    val rawAcWh: Double,
    val dcBatteryWh: Double,
    val acConversionLossWh: Double,
    val dcLossWh: Double,
    val inverterIdleWh: Double,
    val acBatteryWh: Double,
    val totalDailyWh: Double,
    val totalDailyKwh: Double,
    val totalDailyAh: Double,
    val dcPercent: Double,
    val acPercent: Double,
    val lossesPercent: Double,
    val peakDcWatts: Double,
    val has12VDcLoads: Boolean,
    val dcDcConversionApplied: Boolean
)

data class BatterySizingResult(
    val nominalVoltage: Double,
    val usableWh: Double,
    val grossWh: Double,
    val requiredAh: Double,
    val seriesCount: Int,
    val parallelCount: Int,
    val totalUnits: Int,
    val unitCapacityAh: Double,
    val actualGrossWh: Double,
    val actualUsableWh: Double,
    val actualAutonomyDays: Double?,
    val voltageCompatible: Boolean,
    val coldChargingWarning: Boolean,
    val dischargeCurrentWarning: Boolean,
    val selectedBattery: BatterySpec?
)

data class SolarSizingResult(
    val dailyPvEnergyNeededWh: Double,
    val minArrayWatts: Double,
    val panelCount: Int,
    val actualArrayWatts: Double,
    val estimatedDailyHarvestWh: Double,
    val dailySurplusOrDeficitWh: Double,
    val winterDailyHarvestWh: Double?,
    val winterSurplusOrDeficitWh: Double?,
    val minControllerAmps: Double,
    val coldVocVolts: Double?,
    val controllerVocLimit: Double?,
    val coldVocSafe: Boolean?,
    val controllerCurrentSafe: Boolean?,
    val controllerVoltageTierSupported: Boolean?,
    val lowPshWarning: Boolean,
    val highPshSanityWarning: Boolean,
    val effectiveSeriesCount: Int,
    val effectiveParallelCount: Int,
    val selectedPanel: SolarPanelSpec?,
    val selectedController: ChargeControllerSpec?
)

data class InverterSizingResult(
    val enabled: Boolean,
    val simultaneousAcContinuousWatts: Double,
    val recommendedContinuousWatts: Double,
    val recommendedContinuousVA: Double,
    val recommendedSurgeWatts: Double,
    val largestSurgeContributorName: String?,
    val largestSurgeContributorDeltaW: Double,
    val selectedInverter: InverterSpec?,
    val continuousMatchStatus: CompatibilityStatus?,
    val surgeMatchStatus: CompatibilityStatus?,
    val voltageMatchStatus: CompatibilityStatus?
)

data class VoltageTierReport(
    val voltageTier: Int,
    val nominalVoltage: Double,
    val lowVoltageCutoff: Double,
    val requiredBatteryAh: Double,
    val peakDcCurrentNominalA: Double,
    val peakDcCurrentLvcA: Double,
    val minMpptControllerAmps: Double,
    val standard12VSeriesCount: Int,
    val advisory: VoltageAdvisory,
    val isRecommended: Boolean
)

data class BomRollup(
    val estimatedTotalCost: Double?,
    val estimatedTotalWeightKg: Double?,
    val hasAnyCost: Boolean,
    val hasAnyWeight: Boolean
)

data class CalculationReport(
    val engineVersion: String,
    val activeVoltageTier: Int,
    val nominalVoltage: Double,
    val loads: LoadSummaryResult,
    val battery: BatterySizingResult,
    val solar: SolarSizingResult,
    val inverter: InverterSizingResult,
    val voltageComparisons: List<VoltageTierReport>,
    val bomRollup: BomRollup,
    val formulas: Map<String, FormulaStep>
)
