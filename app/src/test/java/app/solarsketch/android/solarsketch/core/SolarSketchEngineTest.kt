package app.solarsketch.android.solarsketch.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Golden Engineering Test Vectors for solarsketch-core (PRD Section 12.1 & 12.2).
 */
class SolarSketchEngineTest {

    @Test
    fun goldenVector1_standardVanBuild_12V_LiFePO4() {
        val loads = listOf(
            ApplianceLoad("1", "12V Fridge", LoadCategory.REFRIGERATION, PowerType.DC, 55.0, 110.0, 1, 24.0, 0.35, true, true),
            ApplianceLoad("2", "LED Lights", LoadCategory.LIGHTING, PowerType.DC, 18.0, 18.0, 1, 6.0, 1.0, true, true),
            ApplianceLoad("3", "Laptop AC", LoadCategory.COMPUTING, PowerType.AC, 90.0, 90.0, 1, 4.0, 1.0, true, true),
            ApplianceLoad("4", "Induction Cooktop", LoadCategory.COOKING, PowerType.AC, 1400.0, 1400.0, 1, 0.5, 1.0, true, true)
        )
        val assumptions = SystemAssumptions(
            activeVoltageTier = 12,
            peakSunHours = 4.5,
            daysOfAutonomy = 2.0,
            batteryChemistry = BatteryChemistry.LIFEPO4,
            maxDoD = 0.80,
            tempCapacityFactor = 1.0,
            batteryRoundTripEff = 0.95,
            controllerType = ControllerType.MPPT,
            controllerEff = 0.96,
            pvDerateComposite = 0.80,
            inverterEff = 0.90,
            inverterIdleWatts = 15.0,
            inverterIdleHours = 24.0,
            inverterEnabled = true,
            dcWiringEff = 0.98
        )

        val report = SolarSketchEngine.calculate(loads, assumptions)

        // Raw DC = 55*24*0.35 (462) + 18*6 (108) = 570 Wh
        assertEquals(570.0, report.loads.rawDcWh, 0.01)
        // Raw AC = 90*4 (360) + 1400*0.5 (700) = 1060 Wh
        assertEquals(1060.0, report.loads.rawAcWh, 0.01)
        // Inverter idle = 15 * 24 = 360 Wh
        assertEquals(360.0, report.loads.inverterIdleWh, 0.01)
        // Total daily Wh = 570/0.98 + 1060/0.90 + 360 = 581.63 + 1177.78 + 360 = 2119.41 Wh
        assertEquals(2119.41, report.loads.totalDailyWh, 0.5)
        // Gross battery Wh = (2119.41 * 2) / 0.80 = 5298.53 Wh
        assertEquals(5298.53, report.battery.grossWh, 1.5)
        // Required Ah @ 12V = 5298.53 / 12 = 441.54 Ah
        assertEquals(441.54, report.battery.requiredAh, 0.5)
        // Formulas emitted for Glass-Box & PDF parity
        assertTrue(report.formulas.containsKey(SolarSketchEngine.FORMULA_BATTERY_GROSS))
        assertTrue(report.formulas.containsKey(SolarSketchEngine.FORMULA_SOLAR_ARRAY))
    }

    @Test
    fun goldenVector2_allDcMarineSystem_inverterDisabled() {
        val loads = listOf(
            ApplianceLoad("1", "Chartplotter", LoadCategory.COMPUTING, PowerType.DC, 24.0, 24.0, 1, 10.0, 1.0),
            ApplianceLoad("2", "DC Fridge", LoadCategory.REFRIGERATION, PowerType.DC, 60.0, 100.0, 1, 24.0, 0.40),
            ApplianceLoad("3", "Unused AC Kettle", LoadCategory.COOKING, PowerType.AC, 1200.0, 1200.0, 1, 0.5, 1.0)
        )
        val assumptions = SystemAssumptions(
            activeVoltageTier = 12,
            inverterEnabled = false,
            inverterIdleWatts = 20.0,
            inverterIdleHours = 24.0
        )

        val report = SolarSketchEngine.calculate(loads, assumptions)

        assertEquals(0.0, report.loads.rawAcWh, 0.001)
        assertEquals(0.0, report.loads.inverterIdleWh, 0.001)
        assertEquals(0.0, report.inverter.recommendedContinuousWatts, 0.001)
        assertEquals(0.0, report.inverter.recommendedSurgeWatts, 0.001)
        assertFalse(report.loads.totalDailyWh.isNaN())
    }

    @Test
    fun goldenVector3_coldCabin_48V_AGM_coldVocOvervoltageFlag() {
        val loads = listOf(
            ApplianceLoad("1", "Cabin AC Essentials", LoadCategory.OTHER, PowerType.AC, 300.0, 600.0, 1, 10.0, 1.0)
        )
        val panel = SolarPanelSpec(
            id = "p1", manufacturer = "Test", model = "400W Mono",
            ratedWatts = 400.0, vmp = 31.1, imp = 12.86, voc = 38.5, isc = 13.8, vocTempCoeffPctPerC = -0.32
        )
        val controller = ChargeControllerSpec(
            id = "cc1", manufacturer = "Test", model = "MPPT 150/60",
            type = ControllerType.MPPT, maxPvVoc = 150.0, maxChargeAmps = 60.0,
            supportedVoltageTiers = listOf(12, 24, 48), efficiency = 0.96
        )
        val assumptions = SystemAssumptions(
            activeVoltageTier = 48,
            peakSunHours = 1.8,
            daysOfAutonomy = 3.0,
            batteryChemistry = BatteryChemistry.AGM_GEL,
            maxDoD = 0.50,
            minAmbientTempC = -10.0,
            tempCapacityFactor = 0.72,
            panelSeriesCount = 4,
            panelParallelCount = 2
        )

        val report = SolarSketchEngine.calculate(
            appliances = loads,
            assumptions = assumptions,
            selectedPanel = panel,
            selectedController = controller
        )

        // 4S * 38.5V * (1 + (-0.0032)*(-35)) = 154 * 1.112 = 171.25V > 150V limit!
        assertNotNull(report.solar.coldVocVolts)
        assertEquals(171.25, report.solar.coldVocVolts!!, 0.1)
        assertEquals(false, report.solar.coldVocSafe)
    }

    @Test
    fun goldenVector4_highSurgeWorkshop_singleVsAllSurge() {
        val loads = listOf(
            ApplianceLoad("1", "Circular Saw", LoadCategory.PUMPS_TOOLS, PowerType.AC, 1500.0, 4200.0, 1, 0.5, 1.0, true, true),
            ApplianceLoad("2", "Air Compressor", LoadCategory.PUMPS_TOOLS, PowerType.AC, 1200.0, 3600.0, 1, 0.5, 1.0, true, true),
            ApplianceLoad("3", "Shop Lights", LoadCategory.LIGHTING, PowerType.AC, 100.0, 100.0, 1, 4.0, 1.0, true, true)
        )
        val singleReport = SolarSketchEngine.calculate(
            loads,
            SystemAssumptions(surgeMode = SurgeMode.SINGLE_LARGEST, diversityFactor = 1.0)
        )
        val allReport = SolarSketchEngine.calculate(
            loads,
            SystemAssumptions(surgeMode = SurgeMode.ALL_SUM, diversityFactor = 1.0)
        )

        // Single-largest: 2800W running + (4200-1500=2700W) = 5500W
        assertEquals(5500.0, singleReport.inverter.recommendedSurgeWatts, 0.01)
        assertEquals("Circular Saw", singleReport.inverter.largestSurgeContributorName)
        // All-sum: 4200 + 3600 + 100 = 7900W
        assertEquals(7900.0, allReport.inverter.recommendedSurgeWatts, 0.01)
    }

    @Test
    fun goldenVector5_voltageParity_12_24_48V() {
        val loads = listOf(
            ApplianceLoad("1", "AC Load", LoadCategory.OTHER, PowerType.AC, 1800.0, 1800.0, 1, 2.0, 1.0)
        )
        val assumptions = SystemAssumptions(
            activeVoltageTier = 12,
            inverterEff = 0.90,
            inverterIdleWatts = 0.0,
            enableDcDcStepDownFor12VLoads = false
        )

        val report = SolarSketchEngine.calculate(loads, assumptions)
        val v12 = report.voltageComparisons.first { it.voltageTier == 12 }
        val v24 = report.voltageComparisons.first { it.voltageTier == 24 }
        val v48 = report.voltageComparisons.first { it.voltageTier == 48 }

        // Ah scales strictly 1 : 0.5 : 0.25
        assertEquals(v12.requiredBatteryAh / 2.0, v24.requiredBatteryAh, 0.01)
        assertEquals(v12.requiredBatteryAh / 4.0, v48.requiredBatteryAh, 0.01)
        // Peak DC current scales inversely 1 : 0.5 : 0.25
        assertEquals(v12.peakDcCurrentNominalA / 2.0, v24.peakDcCurrentNominalA, 0.01)
        assertEquals(v12.peakDcCurrentNominalA / 4.0, v48.peakDcCurrentNominalA, 0.01)
    }

    @Test
    fun edgeCase_zeroEnabledAppliances_noNaNOrDivideByZero() {
        val report = SolarSketchEngine.calculate(
            appliances = emptyList(),
            assumptions = SystemAssumptions(inverterEnabled = false)
        )
        assertEquals(0.0, report.loads.totalDailyWh, 0.001)
        assertEquals(0.0, report.battery.grossWh, 0.001)
        assertEquals(0.0, report.battery.requiredAh, 0.001)
        assertEquals(0.0, report.solar.minArrayWatts, 0.001)
        assertNull(report.battery.actualAutonomyDays)
        assertFalse(report.loads.totalDailyWh.isNaN())
    }

    @Test
    fun edgeCase_incompatibleBatteryVoltageTier_flagged() {
        val loads = listOf(
            ApplianceLoad("1", "Light", LoadCategory.LIGHTING, PowerType.DC, 20.0, 20.0, 1, 5.0)
        )
        val batt48 = BatterySpec(
            id = "b48", manufacturer = "Test", model = "48V 100Ah Server Rack",
            chemistry = BatteryChemistry.LIFEPO4, nominalVoltage = 51.2, voltageTier = 48,
            capacityAh = 100.0, recommendedMaxDoD = 0.80, roundTripEfficiency = 0.95
        )
        val report = SolarSketchEngine.calculate(
            appliances = loads,
            assumptions = SystemAssumptions(activeVoltageTier = 12),
            selectedBattery = batt48
        )
        assertFalse(report.battery.voltageCompatible)
    }

    @Test
    fun edgeCase_lifepo4ColdChargingWarning() {
        val report = SolarSketchEngine.calculate(
            appliances = emptyList(),
            assumptions = SystemAssumptions(
                batteryChemistry = BatteryChemistry.LIFEPO4,
                minAmbientTempC = -5.0
            )
        )
        assertTrue(report.battery.coldChargingWarning)
    }
}
