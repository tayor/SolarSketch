package app.solarsketch.android.solarsketch.core

import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Open-Source Off-Grid Solar Calculation Engine (solarsketch-core v1.0.0).
 *
 * Pure Kotlin / JVM implementation with zero Android dependencies.
 * Guarantees deterministic double-precision math, zero NaN/Infinity outputs,
 * and emits structured [FormulaStep] traces so UI KPIs, Glass-Box drawers,
 * and exported PDFs never diverge.
 */
object SolarSketchEngine {

    const val ENGINE_VERSION = "SS-CORE-1.0.0"

    const val FORMULA_DAILY_ENERGY = "daily_energy"
    const val FORMULA_BATTERY_GROSS = "battery_gross"
    const val FORMULA_BATTERY_AH = "battery_ah"
    const val FORMULA_SOLAR_ARRAY = "solar_array"
    const val FORMULA_CONTROLLER_AMPS = "controller_amps"
    const val FORMULA_COLD_VOC = "cold_voc"
    const val FORMULA_INVERTER_CONT = "inverter_continuous"
    const val FORMULA_INVERTER_SURGE = "inverter_surge"
    const val FORMULA_PEAK_DC_CURRENT = "peak_dc_current"

    fun calculate(
        appliances: List<ApplianceLoad>,
        assumptions: SystemAssumptions,
        selectedPanel: SolarPanelSpec? = null,
        selectedBattery: BatterySpec? = null,
        selectedInverter: InverterSpec? = null,
        selectedController: ChargeControllerSpec? = null
    ): CalculationReport {
        val voltageTier = when (assumptions.activeVoltageTier) {
            12, 24, 48 -> assumptions.activeVoltageTier
            else -> 12
        }

        val nominalVoltage = assumptions.batteryChemistry.nominalVoltageForTier(
            tier = voltageTier,
            useChemistryNominal = assumptions.useChemistryNominalVoltage
        ).safePositive(voltageTier.toDouble())

        val activeAppliances = appliances.filter { it.isEnabled }
        val dcLoads = activeAppliances.filter { it.powerType == PowerType.DC }
        val acLoads = activeAppliances.filter { it.powerType == PowerType.AC }

        val inverterEff = (selectedInverter?.efficiency ?: assumptions.inverterEff).coerceIn(0.50, 0.99)
        val inverterIdleW = (selectedInverter?.idleDrawWatts ?: assumptions.inverterIdleWatts).coerceAtLeast(0.0)
        val inverterIdleH = assumptions.inverterIdleHours.coerceIn(0.0, 24.0)
        val dcWiringEff = assumptions.dcWiringEff.coerceIn(0.80, 1.00)
        val dcDcEff = assumptions.dcDcConverterEff.coerceIn(0.70, 1.00)
        val battRoundTripEff = (selectedBattery?.roundTripEfficiency ?: assumptions.batteryRoundTripEff).coerceIn(0.60, 0.99)
        val controllerType = selectedController?.type ?: assumptions.controllerType
        val controllerEff = (selectedController?.efficiency ?: assumptions.controllerEff).coerceIn(0.50, 0.99)
        val pvDerate = assumptions.effectivePvDerate
        val dod = assumptions.maxDoD.coerceIn(0.10, 0.98)
        val tempFactor = assumptions.tempCapacityFactor.coerceIn(0.50, 1.00)
        val autonomyDays = assumptions.daysOfAutonomy.coerceIn(0.25, 14.0)
        val psh = assumptions.peakSunHours.coerceIn(0.1, 12.0)
        val diversityFactor = assumptions.diversityFactor.coerceIn(0.10, 1.00)
        val invHeadroom = assumptions.inverterHeadroom.coerceIn(1.00, 2.00)
        val powerFactor = assumptions.powerFactor.coerceIn(0.50, 1.00)
        val ccHeadroom = assumptions.chargeControllerHeadroomFactor.coerceIn(1.00, 1.50)

        // ---------------------------------------------------------------------
        // A. Daily Load & Energy Audit
        // ---------------------------------------------------------------------
        val rawDcWh = dcLoads.sumOf { it.dailyWhRaw }
        val rawAcWh = if (assumptions.inverterEnabled) acLoads.sumOf { it.dailyWhRaw } else 0.0

        val has12VDcLoads = dcLoads.isNotEmpty()
        val applyDcDc = voltageTier > 12 && has12VDcLoads && assumptions.enableDcDcStepDownFor12VLoads
        val effectiveDcDcEff = if (applyDcDc) dcDcEff else 1.0

        val dcBatteryWh = if (rawDcWh > 0.0) rawDcWh / (dcWiringEff * effectiveDcDcEff) else 0.0
        val dcLossWh = (dcBatteryWh - rawDcWh).coerceAtLeast(0.0)

        val acBatteryWh: Double
        val acConversionLossWh: Double
        val inverterIdleWh: Double
        if (assumptions.inverterEnabled) {
            val acBeforeIdle = rawAcWh / inverterEff
            acConversionLossWh = (acBeforeIdle - rawAcWh).coerceAtLeast(0.0)
            inverterIdleWh = if (acLoads.isNotEmpty() || inverterIdleW > 0.0) {
                inverterIdleW * inverterIdleH
            } else {
                0.0
            }
            acBatteryWh = acBeforeIdle + inverterIdleWh
        } else {
            acConversionLossWh = 0.0
            inverterIdleWh = 0.0
            acBatteryWh = 0.0
        }

        val totalDailyWh = (dcBatteryWh + acBatteryWh).finiteOrZero()
        val totalDailyKwh = totalDailyWh / 1000.0
        val totalDailyAh = (totalDailyWh / nominalVoltage).finiteOrZero()

        val totalLossesWh = (dcLossWh + acConversionLossWh + inverterIdleWh).coerceAtLeast(0.0)
        val dcPercent = if (totalDailyWh > 0.0) (rawDcWh / totalDailyWh) * 100.0 else 0.0
        val acPercent = if (totalDailyWh > 0.0) (rawAcWh / totalDailyWh) * 100.0 else 0.0
        val lossesPercent = if (totalDailyWh > 0.0) (totalLossesWh / totalDailyWh) * 100.0 else 0.0

        val peakDcWatts = dcLoads.filter { it.isSimultaneous }
            .sumOf { it.watts.coerceAtLeast(0.0) * it.quantity.coerceAtLeast(0) }

        val loadSummary = LoadSummaryResult(
            rawDcWh = rawDcWh,
            rawAcWh = rawAcWh,
            dcBatteryWh = dcBatteryWh,
            acConversionLossWh = acConversionLossWh,
            dcLossWh = dcLossWh,
            inverterIdleWh = inverterIdleWh,
            acBatteryWh = acBatteryWh,
            totalDailyWh = totalDailyWh,
            totalDailyKwh = totalDailyKwh,
            totalDailyAh = totalDailyAh,
            dcPercent = dcPercent,
            acPercent = acPercent,
            lossesPercent = lossesPercent,
            peakDcWatts = peakDcWatts,
            has12VDcLoads = has12VDcLoads,
            dcDcConversionApplied = applyDcDc
        )

        // ---------------------------------------------------------------------
        // D. Inverter Continuous & Surge Sizing (needed before Voltage Matrix)
        // ---------------------------------------------------------------------
        val simAcLoads = if (assumptions.inverterEnabled) acLoads.filter { it.isSimultaneous } else emptyList()
        val rawSimAcWatts = simAcLoads.sumOf { it.watts.coerceAtLeast(0.0) * it.quantity.coerceAtLeast(0) }
        val contAcWatts = rawSimAcWatts * diversityFactor
        val recommendedInvContW = contAcWatts * invHeadroom
        val recommendedInvVA = recommendedInvContW / powerFactor

        var largestDeltaW = 0.0
        var largestContributorName: String? = null
        for (load in simAcLoads) {
            val delta = (load.surgeWatts - load.watts).coerceAtLeast(0.0)
            if (delta > largestDeltaW) {
                largestDeltaW = delta
                largestContributorName = load.name
            }
        }

        val recommendedInvSurgeW = if (!assumptions.inverterEnabled) {
            0.0
        } else {
            when (assumptions.surgeMode) {
                SurgeMode.SINGLE_LARGEST -> contAcWatts + largestDeltaW
                SurgeMode.ALL_SUM -> simAcLoads.sumOf {
                    max(it.surgeWatts, it.watts).coerceAtLeast(0.0) * it.quantity.coerceAtLeast(0)
                }
            }
        }

        val contStatus = selectedInverter?.let { inv ->
            when {
                inv.continuousWatts >= recommendedInvContW -> CompatibilityStatus.PASS
                inv.continuousWatts >= contAcWatts -> CompatibilityStatus.CAUTION
                else -> CompatibilityStatus.FAIL
            }
        }
        val surgeStatus = selectedInverter?.let { inv ->
            when {
                inv.surgeWatts >= recommendedInvSurgeW -> CompatibilityStatus.PASS
                inv.surgeWatts >= recommendedInvSurgeW * 0.90 -> CompatibilityStatus.CAUTION
                else -> CompatibilityStatus.FAIL
            }
        }
        val invVoltStatus = selectedInverter?.let { inv ->
            if (inv.dcInputVoltageTier == voltageTier) CompatibilityStatus.PASS else CompatibilityStatus.FAIL
        }

        val inverterResult = InverterSizingResult(
            enabled = assumptions.inverterEnabled,
            simultaneousAcContinuousWatts = contAcWatts,
            recommendedContinuousWatts = recommendedInvContW,
            recommendedContinuousVA = recommendedInvVA,
            recommendedSurgeWatts = recommendedInvSurgeW,
            largestSurgeContributorName = largestContributorName,
            largestSurgeContributorDeltaW = largestDeltaW,
            selectedInverter = selectedInverter,
            continuousMatchStatus = contStatus,
            surgeMatchStatus = surgeStatus,
            voltageMatchStatus = invVoltStatus
        )

        // ---------------------------------------------------------------------
        // B. Battery Bank Capacity & Autonomy
        // ---------------------------------------------------------------------
        val usableWh = totalDailyWh * autonomyDays
        val grossWh = if (totalDailyWh > 0.0) usableWh / (dod * tempFactor) else 0.0
        val requiredAh = (grossWh / nominalVoltage).finiteOrZero()

        val batteryUnitVoltageTier = selectedBattery?.voltageTier ?: 12
        val batteryUnitNominalV = selectedBattery?.nominalVoltage ?: (nominalVoltage / (voltageTier / 12.0))
        val batteryUnitAh = (selectedBattery?.capacityAh ?: 100.0).safePositive(100.0)

        val voltageCompatible = voltageTier >= batteryUnitVoltageTier && (voltageTier % batteryUnitVoltageTier == 0)
        val nsBatt = if (voltageCompatible) {
            (voltageTier / batteryUnitVoltageTier).coerceAtLeast(1)
        } else {
            1
        }
        val npBatt = if (requiredAh > 0.0) {
            ceil(requiredAh / batteryUnitAh).toInt().coerceAtLeast(1)
        } else {
            0
        }
        val totalBattUnits = nsBatt * npBatt
        val actualGrossWh = if (totalBattUnits > 0) {
            nsBatt * npBatt * batteryUnitNominalV * batteryUnitAh
        } else {
            0.0
        }
        val actualUsableWh = actualGrossWh * dod * tempFactor
        val actualAutonomyDays = if (totalDailyWh > 0.0 && actualUsableWh > 0.0) {
            actualUsableWh / totalDailyWh
        } else {
            null
        }

        val coldChargingWarning = assumptions.batteryChemistry == BatteryChemistry.LIFEPO4 &&
            assumptions.minAmbientTempC < 0.0

        val peakDcCurrentNom = if (assumptions.inverterEnabled) {
            (contAcWatts / (nominalVoltage * inverterEff)) + (peakDcWatts / nominalVoltage)
        } else {
            peakDcWatts / nominalVoltage
        }.finiteOrZero()

        val dischargeWarning = selectedBattery?.maxContinuousDischargeA?.let { maxUnitA ->
            val bankMaxA = maxUnitA * npBatt.coerceAtLeast(1)
            peakDcCurrentNom > bankMaxA
        } ?: false

        val batteryResult = BatterySizingResult(
            nominalVoltage = nominalVoltage,
            usableWh = usableWh,
            grossWh = grossWh,
            requiredAh = requiredAh,
            seriesCount = nsBatt,
            parallelCount = npBatt,
            totalUnits = totalBattUnits,
            unitCapacityAh = batteryUnitAh,
            actualGrossWh = actualGrossWh,
            actualUsableWh = actualUsableWh,
            actualAutonomyDays = actualAutonomyDays,
            voltageCompatible = voltageCompatible,
            coldChargingWarning = coldChargingWarning,
            dischargeCurrentWarning = dischargeWarning,
            selectedBattery = selectedBattery
        )

        // ---------------------------------------------------------------------
        // C. Solar Array Sizing & Charge Controller Estimation
        // ---------------------------------------------------------------------
        val recoveryFraction = assumptions.recoveryFraction.coerceIn(0.0, 1.0)
        val recoveryDays = assumptions.recoveryDays.coerceIn(1, 14)
        val recoveryAddonWh = if (recoveryFraction > 0.0) {
            (usableWh * recoveryFraction) / recoveryDays.toDouble()
        } else {
            0.0
        }

        val dailyPvEnergyNeededWh = if (totalDailyWh > 0.0) {
            (totalDailyWh + recoveryAddonWh) / (battRoundTripEff * controllerEff * pvDerate)
        } else {
            0.0
        }.finiteOrZero()

        val minArrayWatts = (dailyPvEnergyNeededWh / psh).finiteOrZero()

        val panelWatts = selectedPanel?.ratedWatts?.safePositive(100.0)
        val autoPanelCount = if (panelWatts != null && minArrayWatts > 0.0) {
            ceil(minArrayWatts / panelWatts).toInt().coerceAtLeast(1)
        } else if (minArrayWatts > 0.0) {
            ceil(minArrayWatts / 200.0).toInt().coerceAtLeast(1)
        } else {
            0
        }

        val effSeries: Int
        val effParallel: Int
        val actualPanelCount: Int
        if (selectedPanel != null) {
            val userSeries = assumptions.panelSeriesCount.coerceAtLeast(1)
            val userParallel = assumptions.panelParallelCount.coerceAtLeast(1)
            if (userSeries * userParallel >= autoPanelCount && autoPanelCount > 0) {
                effSeries = userSeries
                effParallel = userParallel
            } else {
                effSeries = userSeries
                effParallel = if (autoPanelCount > 0) {
                    ceil(autoPanelCount.toDouble() / userSeries.toDouble()).toInt().coerceAtLeast(1)
                } else {
                    0
                }
            }
            actualPanelCount = effSeries * effParallel
        } else {
            effSeries = 1
            effParallel = autoPanelCount.coerceAtLeast(1)
            actualPanelCount = autoPanelCount
        }

        val actualArrayWatts = if (selectedPanel != null) {
            actualPanelCount * selectedPanel.ratedWatts
        } else {
            minArrayWatts
        }

        val estimatedDailyHarvestWh = actualArrayWatts * psh * pvDerate * controllerEff * battRoundTripEff
        val dailySurplusOrDeficitWh = estimatedDailyHarvestWh - totalDailyWh

        val winterPsh = assumptions.winterPshOptional?.takeIf { it > 0.0 }
        val winterHarvestWh = winterPsh?.let { wPsh ->
            actualArrayWatts * wPsh * pvDerate * controllerEff * battRoundTripEff
        }
        val winterDeltaWh = winterHarvestWh?.let { it - totalDailyWh }

        val minControllerAmps = when (controllerType) {
            ControllerType.MPPT -> {
                val arrayPowerForCc = if (actualArrayWatts > 0.0) actualArrayWatts else minArrayWatts
                ((arrayPowerForCc * controllerEff) / nominalVoltage) * ccHeadroom
            }
            ControllerType.PWM -> {
                if (selectedPanel != null) {
                    effParallel.coerceAtLeast(1) * selectedPanel.isc * ccHeadroom
                } else {
                    val arrayPowerForCc = if (actualArrayWatts > 0.0) actualArrayWatts else minArrayWatts
                    (arrayPowerForCc / nominalVoltage) * ccHeadroom
                }
            }
        }.finiteOrZero()

        val coldVocVolts: Double? = selectedPanel?.let { panel ->
            // Normalize positive coeff mistakes gracefully by warning/handling negative physics
            val beta = if (panel.vocTempCoeffPctPerC > 0.0) -panel.vocTempCoeffPctPerC else panel.vocTempCoeffPctPerC
            val deltaT = assumptions.minAmbientTempC - 25.0
            effSeries * panel.voc * (1.0 + (beta / 100.0) * deltaT)
        }

        val controllerVocLimit = selectedController?.maxPvVoc
        val coldVocSafe = if (coldVocVolts != null && controllerVocLimit != null) {
            coldVocVolts <= controllerVocLimit
        } else {
            null
        }
        val controllerCurrentSafe = selectedController?.let { cc ->
            minControllerAmps <= cc.maxChargeAmps
        }
        val controllerTierSupported = selectedController?.let { cc ->
            voltageTier in cc.supportedVoltageTiers
        }

        val solarResult = SolarSizingResult(
            dailyPvEnergyNeededWh = dailyPvEnergyNeededWh,
            minArrayWatts = minArrayWatts,
            panelCount = actualPanelCount,
            actualArrayWatts = actualArrayWatts,
            estimatedDailyHarvestWh = estimatedDailyHarvestWh,
            dailySurplusOrDeficitWh = dailySurplusOrDeficitWh,
            winterDailyHarvestWh = winterHarvestWh,
            winterSurplusOrDeficitWh = winterDeltaWh,
            minControllerAmps = minControllerAmps,
            coldVocVolts = coldVocVolts,
            controllerVocLimit = controllerVocLimit,
            coldVocSafe = coldVocSafe,
            controllerCurrentSafe = controllerCurrentSafe,
            controllerVoltageTierSupported = controllerTierSupported,
            lowPshWarning = assumptions.peakSunHours < 1.0,
            highPshSanityWarning = assumptions.peakSunHours > 8.0,
            effectiveSeriesCount = effSeries,
            effectiveParallelCount = effParallel,
            selectedPanel = selectedPanel,
            selectedController = selectedController
        )

        // ---------------------------------------------------------------------
        // E. 12V / 24V / 48V Comparison Matrix
        // ---------------------------------------------------------------------
        val candidateTiers = listOf(12 to 10.5, 24 to 21.0, 48 to 42.0)
        val rawTierReports = candidateTiers.map { (tier, lvc) ->
            val tierNominalV = assumptions.batteryChemistry.nominalVoltageForTier(
                tier = tier,
                useChemistryNominal = assumptions.useChemistryNominalVoltage
            )
            // Keep gross Wh consistent with this tier's DC-DC effect for honest comparison
            val tierDcDcEff = if (tier > 12 && has12VDcLoads && assumptions.enableDcDcStepDownFor12VLoads) dcDcEff else 1.0
            val tierDcWh = if (rawDcWh > 0.0) rawDcWh / (dcWiringEff * tierDcDcEff) else 0.0
            val tierDailyWh = tierDcWh + acBatteryWh
            val tierGrossWh = if (tierDailyWh > 0.0) (tierDailyWh * autonomyDays) / (dod * tempFactor) else 0.0
            val tierAh = (tierGrossWh / tierNominalV).finiteOrZero()

            val tierPeakNomA = if (assumptions.inverterEnabled) {
                (contAcWatts / (tierNominalV * inverterEff)) + (peakDcWatts / tierNominalV)
            } else {
                peakDcWatts / tierNominalV
            }.finiteOrZero()

            val tierPeakLvcA = if (assumptions.inverterEnabled) {
                (contAcWatts / (lvc * inverterEff)) + (peakDcWatts / lvc)
            } else {
                peakDcWatts / lvc
            }.finiteOrZero()

            val tierArrayW = if (actualArrayWatts > 0.0) actualArrayWatts else minArrayWatts
            val tierCcAmps = ((tierArrayW * controllerEff) / tierNominalV) * ccHeadroom

            val advisory = when {
                tierPeakNomA <= 125.0 -> VoltageAdvisory.OPTIMAL
                tierPeakNomA <= 225.0 -> VoltageAdvisory.ELEVATED
                else -> VoltageAdvisory.WARNING
            }

            VoltageTierReport(
                voltageTier = tier,
                nominalVoltage = tierNominalV,
                lowVoltageCutoff = lvc,
                requiredBatteryAh = tierAh,
                peakDcCurrentNominalA = tierPeakNomA,
                peakDcCurrentLvcA = tierPeakLvcA,
                minMpptControllerAmps = tierCcAmps.finiteOrZero(),
                standard12VSeriesCount = tier / 12,
                advisory = advisory,
                isRecommended = false
            )
        }

        // Determine recommended tier cleanly (lowest tier with OPTIMAL current, or 48V if all elevated)
        val recommendedTier = rawTierReports.firstOrNull { it.advisory == VoltageAdvisory.OPTIMAL }?.voltageTier ?: 48
        val voltageComparisons = rawTierReports.map { report ->
            report.copy(isRecommended = report.voltageTier == recommendedTier)
        }

        // ---------------------------------------------------------------------
        // Optional BOM Cost & Weight Rollup
        // ---------------------------------------------------------------------
        val costs = listOfNotNull(
            selectedPanel?.unitCost?.let { it * actualPanelCount.coerceAtLeast(1) },
            selectedBattery?.unitCost?.let { it * totalBattUnits.coerceAtLeast(1) },
            selectedInverter?.unitCost?.takeIf { assumptions.inverterEnabled },
            selectedController?.unitCost
        )
        val weights = listOfNotNull(
            selectedPanel?.weightKg?.let { it * actualPanelCount.coerceAtLeast(1) },
            selectedBattery?.weightKg?.let { it * totalBattUnits.coerceAtLeast(1) },
            selectedInverter?.weightKg?.takeIf { assumptions.inverterEnabled }
        )
        val bomRollup = BomRollup(
            estimatedTotalCost = if (costs.isNotEmpty()) costs.sum() else null,
            estimatedTotalWeightKg = if (weights.isNotEmpty()) weights.sum() else null,
            hasAnyCost = costs.isNotEmpty(),
            hasAnyWeight = weights.isNotEmpty()
        )

        // ---------------------------------------------------------------------
        // Glass-Box Formula Traces (100% Parity with UI & PDF)
        // ---------------------------------------------------------------------
        val formulas = buildFormulaTraces(
            assumptions = assumptions,
            nominalVoltage = nominalVoltage,
            inverterEff = inverterEff,
            inverterIdleW = inverterIdleW,
            inverterIdleH = inverterIdleH,
            dcWiringEff = dcWiringEff,
            effectiveDcDcEff = effectiveDcDcEff,
            dod = dod,
            tempFactor = tempFactor,
            autonomyDays = autonomyDays,
            battRoundTripEff = battRoundTripEff,
            controllerEff = controllerEff,
            controllerType = controllerType,
            pvDerate = pvDerate,
            psh = psh,
            recoveryAddonWh = recoveryAddonWh,
            ccHeadroom = ccHeadroom,
            diversityFactor = diversityFactor,
            invHeadroom = invHeadroom,
            powerFactor = powerFactor,
            loads = loadSummary,
            battery = batteryResult,
            solar = solarResult,
            inverter = inverterResult,
            peakDcCurrentNom = peakDcCurrentNom
        )

        return CalculationReport(
            engineVersion = ENGINE_VERSION,
            activeVoltageTier = voltageTier,
            nominalVoltage = nominalVoltage,
            loads = loadSummary,
            battery = batteryResult,
            solar = solarResult,
            inverter = inverterResult,
            voltageComparisons = voltageComparisons,
            bomRollup = bomRollup,
            formulas = formulas
        )
    }

    private fun buildFormulaTraces(
        assumptions: SystemAssumptions,
        nominalVoltage: Double,
        inverterEff: Double,
        inverterIdleW: Double,
        inverterIdleH: Double,
        dcWiringEff: Double,
        effectiveDcDcEff: Double,
        dod: Double,
        tempFactor: Double,
        autonomyDays: Double,
        battRoundTripEff: Double,
        controllerEff: Double,
        controllerType: ControllerType,
        pvDerate: Double,
        psh: Double,
        recoveryAddonWh: Double,
        ccHeadroom: Double,
        diversityFactor: Double,
        invHeadroom: Double,
        powerFactor: Double,
        loads: LoadSummaryResult,
        battery: BatterySizingResult,
        solar: SolarSizingResult,
        inverter: InverterSizingResult,
        peakDcCurrentNom: Double
    ): Map<String, FormulaStep> {
        val map = LinkedHashMap<String, FormulaStep>()

        map[FORMULA_DAILY_ENERGY] = FormulaStep(
            id = FORMULA_DAILY_ENERGY,
            title = "Total Daily Battery Energy",
            plainDescription = "Total watt-hours drawn from the battery bank per day, including DC wiring losses, AC inverter conversion losses, and inverter standby idle draw.",
            symbolicFormula = "E_day = (E_DC / (η_dc × η_dcdc)) + (E_AC / η_inv) + (P_idle × H_idle)",
            substitutedExpression = "(${fmt0(loads.rawDcWh)} / (${fmt2(dcWiringEff)} × ${fmt2(effectiveDcDcEff)})) + (${fmt0(loads.rawAcWh)} / ${fmt2(inverterEff)}) + (${fmt1(inverterIdleW)} × ${fmt1(inverterIdleH)}) = ${fmt0(loads.totalDailyWh)} Wh/day",
            resultValue = loads.totalDailyWh,
            formattedResult = "${fmt0(loads.totalDailyWh)} Wh/day",
            secondaryResult = "${fmt2(loads.totalDailyKwh)} kWh/day (${fmt0(loads.totalDailyAh)} Ah @ ${fmtV(nominalVoltage)})",
            unit = "Wh/day",
            inputsUsed = listOf(
                InputReference("E_DC", "Raw DC Loads", "${fmt0(loads.rawDcWh)} Wh", "loads"),
                InputReference("E_AC", "Raw AC Loads", "${fmt0(loads.rawAcWh)} Wh", "loads"),
                InputReference("η_inv", "Inverter Efficiency", "${fmtPct(inverterEff)}", "inverter"),
                InputReference("P_idle", "Inverter Idle", "${fmt1(inverterIdleW)} W × ${fmt1(inverterIdleH)} h", "loads")
            )
        )

        map[FORMULA_BATTERY_GROSS] = FormulaStep(
            id = FORMULA_BATTERY_GROSS,
            title = "Gross Battery Capacity",
            plainDescription = "Total nameplate battery capacity needed to supply your daily loads over your target days of autonomy while respecting maximum Depth of Discharge and cold-temperature derating.",
            symbolicFormula = "E_batt,gross = (E_day × D_auto) / (DoD × k_temp)",
            substitutedExpression = "(${fmt0(loads.totalDailyWh)} Wh/day × ${fmt1(autonomyDays)} d) / (${fmt2(dod)} × ${fmt2(tempFactor)}) = ${fmt0(battery.grossWh)} Wh",
            resultValue = battery.grossWh,
            formattedResult = "${fmt0(battery.grossWh)} Wh",
            secondaryResult = "${fmt0(battery.requiredAh)} Ah @ ${fmtV(nominalVoltage)}",
            unit = "Wh",
            inputsUsed = listOf(
                InputReference("E_day", "Daily Energy", "${fmt2(loads.totalDailyKwh)} kWh/d", "loads"),
                InputReference("D_auto", "Autonomy", "${fmt1(autonomyDays)} d", "battery"),
                InputReference("DoD", "Max DoD", fmtPct(dod), "battery"),
                InputReference("k_temp", "Temp Factor", fmt2(tempFactor), "battery")
            )
        )

        map[FORMULA_BATTERY_AH] = FormulaStep(
            id = FORMULA_BATTERY_AH,
            title = "Battery Capacity in Amp-Hours",
            plainDescription = "Amp-hour rating required at the active system nominal bus voltage. Doubling bus voltage halves required Amp-hours for the exact same watt-hour energy.",
            symbolicFormula = "C_batt,Ah = E_batt,gross / V_nom",
            substitutedExpression = "${fmt0(battery.grossWh)} Wh / ${fmtV(nominalVoltage)} = ${fmt1(battery.requiredAh)} Ah",
            resultValue = battery.requiredAh,
            formattedResult = "${fmt0(battery.requiredAh)} Ah",
            secondaryResult = "${battery.seriesCount}S × ${battery.parallelCount}P (${fmt0(battery.unitCapacityAh)} Ah units)",
            unit = "Ah",
            inputsUsed = listOf(
                InputReference("E_batt,gross", "Gross Capacity", "${fmt0(battery.grossWh)} Wh", "battery"),
                InputReference("V_nom", "System Voltage", fmtV(nominalVoltage), "voltage")
            )
        )

        val recoveryNote = if (recoveryAddonWh > 0.0) " + ${fmt0(recoveryAddonWh)} Wh recovery" else ""
        map[FORMULA_SOLAR_ARRAY] = FormulaStep(
            id = FORMULA_SOLAR_ARRAY,
            title = "Minimum Solar Array Wattage",
            plainDescription = "Standard Test Condition (STC) solar array power required to replenish daily battery consumption given user-entered Peak Sun Hours and real-world system losses.",
            symbolicFormula = "P_PV,min = (E_day + E_rec) / (η_batt × η_cc × k_PV × PSH)",
            substitutedExpression = "(${fmt0(loads.totalDailyWh)}$recoveryNote) / (${fmt2(battRoundTripEff)} × ${fmt2(controllerEff)} × ${fmt2(pvDerate)} × ${fmt1(psh)} h) = ${fmt0(solar.minArrayWatts)} W",
            resultValue = solar.minArrayWatts,
            formattedResult = "${fmt0(solar.minArrayWatts)} W",
            secondaryResult = if (solar.selectedPanel != null) {
                "${solar.panelCount} × ${fmt0(solar.selectedPanel.ratedWatts)}W = ${fmt0(solar.actualArrayWatts)} W actual"
            } else {
                "Daily PV input needed: ${fmt0(solar.dailyPvEnergyNeededWh)} Wh/day"
            },
            unit = "W",
            inputsUsed = listOf(
                InputReference("PSH", "Peak Sun Hours", "${fmt1(psh)} h/day", "solar"),
                InputReference("k_PV", "PV Derate", fmtPct(pvDerate), "solar"),
                InputReference("η_cc", "${controllerType.label} Eff.", fmtPct(controllerEff), "solar"),
                InputReference("η_batt", "Battery Eff.", fmtPct(battRoundTripEff), "battery")
            )
        )

        map[FORMULA_CONTROLLER_AMPS] = FormulaStep(
            id = FORMULA_CONTROLLER_AMPS,
            title = "Charge Controller Current Rating",
            plainDescription = "Minimum charge controller output current rating including safety headroom factor (${fmt2(ccHeadroom)}×).",
            symbolicFormula = if (controllerType == ControllerType.MPPT) {
                "I_cc,MPPT = ((P_PV × η_cc) / V_nom) × f_cc"
            } else {
                "I_cc,PWM = N_p × I_sc × f_cc"
            },
            substitutedExpression = if (controllerType == ControllerType.MPPT) {
                "((${fmt0(solar.actualArrayWatts)} W × ${fmt2(controllerEff)}) / ${fmtV(nominalVoltage)}) × ${fmt2(ccHeadroom)} = ${fmt1(solar.minControllerAmps)} A"
            } else {
                "${solar.effectiveParallelCount} × ${fmt1(solar.selectedPanel?.isc ?: (solar.actualArrayWatts / nominalVoltage))} A × ${fmt2(ccHeadroom)} = ${fmt1(solar.minControllerAmps)} A"
            },
            resultValue = solar.minControllerAmps,
            formattedResult = "${fmt0(solar.minControllerAmps)} A",
            secondaryResult = "${controllerType.label} @ ${fmtV(nominalVoltage)}",
            unit = "A",
            inputsUsed = listOf(
                InputReference("P_PV", "Array Power", "${fmt0(solar.actualArrayWatts)} W", "solar"),
                InputReference("V_nom", "Bus Voltage", fmtV(nominalVoltage), "voltage"),
                InputReference("f_cc", "Headroom", "${fmt2(ccHeadroom)}×", "solar")
            )
        )

        if (solar.coldVocVolts != null && solar.selectedPanel != null) {
            val beta = if (solar.selectedPanel.vocTempCoeffPctPerC > 0.0) {
                -solar.selectedPanel.vocTempCoeffPctPerC
            } else {
                solar.selectedPanel.vocTempCoeffPctPerC
            }
            map[FORMULA_COLD_VOC] = FormulaStep(
                id = FORMULA_COLD_VOC,
                title = "Cold-Weather Open-Circuit Voltage",
                plainDescription = "PV array open-circuit voltage rises in cold temperatures. This value must remain strictly below the charge controller's maximum PV input voltage to prevent permanent damage.",
                symbolicFormula = "V_oc,cold = N_s × V_oc × [1 + (β_Voc / 100) × (T_min - 25)]",
                substitutedExpression = "${solar.effectiveSeriesCount} × ${fmt1(solar.selectedPanel.voc)} V × [1 + (${fmt2(beta)}/100) × (${fmt1(assumptions.minAmbientTempC)} - 25)] = ${fmt1(solar.coldVocVolts)} V",
                resultValue = solar.coldVocVolts,
                formattedResult = "${fmt1(solar.coldVocVolts)} V",
                secondaryResult = solar.controllerVocLimit?.let { "Controller limit: ${fmt0(it)} V" },
                unit = "V",
                inputsUsed = listOf(
                    InputReference("N_s", "Panels in Series", "${solar.effectiveSeriesCount}S", "solar"),
                    InputReference("V_oc", "Panel Voc", "${fmt1(solar.selectedPanel.voc)} V", "solar"),
                    InputReference("T_min", "Min Temp", "${fmt0(assumptions.minAmbientTempC)} °C", "battery")
                )
            )
        }

        map[FORMULA_INVERTER_CONT] = FormulaStep(
            id = FORMULA_INVERTER_CONT,
            title = "Recommended Inverter Continuous Rating",
            plainDescription = "Minimum continuous AC inverter output capacity with diversity factor and continuous safety headroom applied, plus apparent power (VA) for inductive power factor.",
            symbolicFormula = "P_inv,cont = (Σ P_AC,sim × f_div) × m_inv ; S_VA = P_inv,cont / PF",
            substitutedExpression = "(${fmt0(inverter.simultaneousAcContinuousWatts)} W) × ${fmt2(invHeadroom)} = ${fmt0(inverter.recommendedContinuousWatts)} W (${fmt0(inverter.recommendedContinuousVA)} VA @ PF ${fmt2(powerFactor)})",
            resultValue = inverter.recommendedContinuousWatts,
            formattedResult = "${fmt0(inverter.recommendedContinuousWatts)} W",
            secondaryResult = "${fmt0(inverter.recommendedContinuousVA)} VA apparent power",
            unit = "W",
            inputsUsed = listOf(
                InputReference("P_AC,sim", "Simultaneous AC", "${fmt0(inverter.simultaneousAcContinuousWatts)} W", "loads"),
                InputReference("m_inv", "Headroom", "${fmtPct(invHeadroom - 1.0)} margin", "inverter"),
                InputReference("PF", "Power Factor", fmt2(powerFactor), "inverter")
            )
        )

        map[FORMULA_INVERTER_SURGE] = FormulaStep(
            id = FORMULA_INVERTER_SURGE,
            title = "Recommended Inverter Surge Rating",
            plainDescription = if (assumptions.surgeMode == SurgeMode.SINGLE_LARGEST) {
                "Realistic single-motor startup surge: simultaneous running AC loads plus the single largest inductive startup surge delta."
            } else {
                "Conservative all-simultaneous surge: sum of peak startup ratings for all simultaneous AC loads."
            },
            symbolicFormula = if (assumptions.surgeMode == SurgeMode.SINGLE_LARGEST) {
                "P_inv,surge = P_AC,cont + max(P_surge,k - P_k)"
            } else {
                "P_inv,surge = Σ max(P_surge,j, P_j) × Q_j"
            },
            substitutedExpression = if (assumptions.surgeMode == SurgeMode.SINGLE_LARGEST) {
                "${fmt0(inverter.simultaneousAcContinuousWatts)} W + ${fmt0(inverter.largestSurgeContributorDeltaW)} W = ${fmt0(inverter.recommendedSurgeWatts)} W"
            } else {
                "Σ(Surge AC loads) = ${fmt0(inverter.recommendedSurgeWatts)} W"
            },
            resultValue = inverter.recommendedSurgeWatts,
            formattedResult = "${fmt0(inverter.recommendedSurgeWatts)} W",
            secondaryResult = inverter.largestSurgeContributorName?.let { "Largest start delta: $it" },
            unit = "W",
            inputsUsed = listOf(
                InputReference("P_AC,cont", "Running AC Base", "${fmt0(inverter.simultaneousAcContinuousWatts)} W", "inverter"),
                InputReference("Mode", "Surge Model", assumptions.surgeMode.label, "inverter")
            )
        )

        map[FORMULA_PEAK_DC_CURRENT] = FormulaStep(
            id = FORMULA_PEAK_DC_CURRENT,
            title = "Peak DC Bus Current Draw",
            plainDescription = "Maximum DC current drawn from the battery bus when simultaneous AC and DC loads run together. Higher system voltage proportionally lowers DC current and cabling losses.",
            symbolicFormula = "I_DC,peak = (P_AC,cont / (V_nom × η_inv)) + (P_DC,peak / V_nom)",
            substitutedExpression = "(${fmt0(inverter.simultaneousAcContinuousWatts)} / (${fmtV(nominalVoltage)} × ${fmt2(inverterEff)})) + (${fmt0(loads.peakDcWatts)} / ${fmtV(nominalVoltage)}) = ${fmt1(peakDcCurrentNom)} A",
            resultValue = peakDcCurrentNom,
            formattedResult = "${fmt0(peakDcCurrentNom)} A",
            secondaryResult = "At nominal ${fmtV(nominalVoltage)}",
            unit = "A",
            inputsUsed = listOf(
                InputReference("P_AC,cont", "Running AC", "${fmt0(inverter.simultaneousAcContinuousWatts)} W", "inverter"),
                InputReference("P_DC,peak", "Peak DC", "${fmt0(loads.peakDcWatts)} W", "loads"),
                InputReference("V_nom", "Bus Voltage", fmtV(nominalVoltage), "voltage")
            )
        )

        return map
    }

    /**
     * Transparent cold-temperature battery capacity factor estimator (reference curve).
     * 1.00 at >= 25°C; gentle derating for LiFePO4, steeper derating for Lead-Acid below 20°C.
     */
    fun suggestedTempCapacityFactor(chemistry: BatteryChemistry, minTempC: Double): Double {
        if (minTempC >= 25.0) return 1.0
        val dropC = (25.0 - minTempC).coerceIn(0.0, 55.0)
        return when (chemistry) {
            BatteryChemistry.LIFEPO4 -> {
                // ~0.4% capacity drop per °C below 25°C down to 0.78 floor
                (1.0 - dropC * 0.004).coerceIn(0.75, 1.0)
            }
            BatteryChemistry.AGM_GEL, BatteryChemistry.FLOODED_LEAD_ACID -> {
                // ~0.9% capacity drop per °C below 25°C (classic IEEE 485 lead-acid curve)
                (1.0 - dropC * 0.009).coerceIn(0.55, 1.0)
            }
            BatteryChemistry.CUSTOM -> (1.0 - dropC * 0.005).coerceIn(0.65, 1.0)
        }
    }

    private fun Double.safePositive(fallback: Double): Double =
        if (this.isFinite() && this > 0.0) this else fallback

    private fun Double.finiteOrZero(): Double =
        if (this.isFinite() && this >= 0.0) this else 0.0

    fun fmt0(v: Double): String = String.format(Locale.US, "%,.0f", v.finiteOrZero())
    fun fmt1(v: Double): String = String.format(Locale.US, "%,.1f", v.finiteOrZero())
    fun fmt2(v: Double): String = String.format(Locale.US, "%.2f", v.finiteOrZero())
    fun fmtPct(v: Double): String = "${(v * 100.0).roundToInt()}%"
    fun fmtV(v: Double): String = if (v % 1.0 == 0.0) "${v.toInt()}V" else String.format(Locale.US, "%.1fV", v)
}
