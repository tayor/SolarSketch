package app.solarsketch.android.solarsketch.data

import app.solarsketch.android.solarsketch.core.BatteryChemistry
import app.solarsketch.android.solarsketch.core.ControllerType
import app.solarsketch.android.solarsketch.core.LoadCategory
import app.solarsketch.android.solarsketch.core.PowerType
import java.util.UUID

data class PshReferenceBand(
    val regionLabel: String,
    val latitudeRange: String,
    val summerPsh: Double,
    val annualAvgPsh: Double,
    val winterPsh: Double
)

object SeedCatalogs {

    val pshReferenceTable: List<PshReferenceBand> = listOf(
        PshReferenceBand("Equatorial / Tropical", "0° – 20°", 5.8, 5.2, 4.6),
        PshReferenceBand("Arid / Desert Belt (SW US, Med)", "20° – 35°", 6.8, 5.5, 3.8),
        PshReferenceBand("Temperate Mid-Latitude", "35° – 45°", 5.5, 4.2, 2.4),
        PshReferenceBand("Northern / Marine Temperate", "45° – 55°", 4.6, 3.2, 1.4),
        PshReferenceBand("High-Latitude Sub-Arctic", "55° – 65°", 4.2, 2.4, 0.8)
    )

    fun defaultAppliancePresets(): List<AppliancePresetEntity> = listOf(
        // Refrigeration
        AppliancePresetEntity("app-fridge-12v-65l", "12V 65L Compressor Fridge", LoadCategory.REFRIGERATION.name, PowerType.DC.name, 55.0, 110.0, 24.0, 0.35, true),
        AppliancePresetEntity("app-fridge-12v-95l", "12V 95L Dual-Zone Fridge/Freezer", LoadCategory.REFRIGERATION.name, PowerType.DC.name, 75.0, 140.0, 24.0, 0.40, true),
        AppliancePresetEntity("app-fridge-ac-apt", "Apartment AC Fridge (Energy Star)", LoadCategory.REFRIGERATION.name, PowerType.AC.name, 120.0, 480.0, 24.0, 0.33, true),
        AppliancePresetEntity("app-chest-freezer", "Chest Freezer (7 cu ft)", LoadCategory.REFRIGERATION.name, PowerType.AC.name, 100.0, 450.0, 24.0, 0.30, true),

        // Lighting
        AppliancePresetEntity("app-led-strip-dc", "LED Cabin/Van Lights (DC)", LoadCategory.LIGHTING.name, PowerType.DC.name, 18.0, 18.0, 6.0, 1.0, true),
        AppliancePresetEntity("app-led-reading", "LED Reading Lamps (×2)", LoadCategory.LIGHTING.name, PowerType.DC.name, 10.0, 10.0, 3.0, 1.0, true),
        AppliancePresetEntity("app-led-shop", "LED Workshop Overhead Lights", LoadCategory.LIGHTING.name, PowerType.AC.name, 80.0, 80.0, 4.0, 1.0, true),
        AppliancePresetEntity("app-nav-lights", "Marine LED Navigation Lights", LoadCategory.LIGHTING.name, PowerType.DC.name, 15.0, 15.0, 8.0, 1.0, true),
        AppliancePresetEntity("app-porch-flood", "Exterior Security LED Floodlight", LoadCategory.LIGHTING.name, PowerType.DC.name, 25.0, 25.0, 4.0, 1.0, true),

        // Computing & Communications
        AppliancePresetEntity("app-laptop-ac", "Laptop Charger (AC)", LoadCategory.COMPUTING.name, PowerType.AC.name, 90.0, 90.0, 4.0, 1.0, true),
        AppliancePresetEntity("app-laptop-usbc", "USB-C PD Laptop Charger (DC)", LoadCategory.COMPUTING.name, PowerType.DC.name, 65.0, 65.0, 4.0, 1.0, true),
        AppliancePresetEntity("app-starlink-std", "Starlink Standard Dish (AC)", LoadCategory.COMPUTING.name, PowerType.AC.name, 65.0, 110.0, 10.0, 1.0, true),
        AppliancePresetEntity("app-starlink-mini", "Starlink Mini (DC)", LoadCategory.COMPUTING.name, PowerType.DC.name, 30.0, 45.0, 8.0, 1.0, true),
        AppliancePresetEntity("app-router-lte", "4G/5G Cellular Router (DC)", LoadCategory.COMPUTING.name, PowerType.DC.name, 12.0, 15.0, 24.0, 1.0, true),
        AppliancePresetEntity("app-monitor-27", "27\" External Monitor", LoadCategory.COMPUTING.name, PowerType.AC.name, 35.0, 45.0, 6.0, 1.0, true),
        AppliancePresetEntity("app-phones-dc", "Phones & Tablets USB Charging", LoadCategory.COMPUTING.name, PowerType.DC.name, 20.0, 20.0, 3.0, 1.0, true),
        AppliancePresetEntity("app-chartplotter", "Marine Chartplotter & GPS", LoadCategory.COMPUTING.name, PowerType.DC.name, 24.0, 30.0, 8.0, 1.0, true),
        AppliancePresetEntity("app-vhf-radio", "Marine VHF Radio (Standby/Tx)", LoadCategory.COMPUTING.name, PowerType.DC.name, 15.0, 35.0, 10.0, 0.40, true),
        AppliancePresetEntity("app-tv-32", "32\" LED TV", LoadCategory.COMPUTING.name, PowerType.AC.name, 55.0, 65.0, 3.0, 1.0, true),

        // Cooking
        AppliancePresetEntity("app-induction", "Induction Cooktop (Single Burner)", LoadCategory.COOKING.name, PowerType.AC.name, 1400.0, 1400.0, 0.5, 1.0, true),
        AppliancePresetEntity("app-microwave", "Compact Microwave (700W output)", LoadCategory.COOKING.name, PowerType.AC.name, 1100.0, 1400.0, 0.25, 1.0, true),
        AppliancePresetEntity("app-kettle", "Electric Kettle (1L)", LoadCategory.COOKING.name, PowerType.AC.name, 1500.0, 1500.0, 0.2, 1.0, true),
        AppliancePresetEntity("app-coffee-maker", "Drip Coffee Maker", LoadCategory.COOKING.name, PowerType.AC.name, 900.0, 900.0, 0.25, 1.0, true),
        AppliancePresetEntity("app-air-fryer", "Compact Air Fryer", LoadCategory.COOKING.name, PowerType.AC.name, 1200.0, 1200.0, 0.4, 1.0, true),
        AppliancePresetEntity("app-blender", "Countertop Blender", LoadCategory.COOKING.name, PowerType.AC.name, 600.0, 1200.0, 0.1, 1.0, true),
        AppliancePresetEntity("app-instant-pot", "Electric Pressure Cooker", LoadCategory.COOKING.name, PowerType.AC.name, 1000.0, 1000.0, 0.75, 0.45, true),

        // Climate
        AppliancePresetEntity("app-roof-fan", "12V Roof Vent Fan (Maxxair)", LoadCategory.CLIMATE.name, PowerType.DC.name, 30.0, 40.0, 8.0, 1.0, true),
        AppliancePresetEntity("app-diesel-heater", "Diesel Air Heater (Running)", LoadCategory.CLIMATE.name, PowerType.DC.name, 25.0, 120.0, 10.0, 0.65, true),
        AppliancePresetEntity("app-mini-split", "9,000 BTU Inverter Mini-Split AC", LoadCategory.CLIMATE.name, PowerType.AC.name, 750.0, 1100.0, 6.0, 0.60, true),
        AppliancePresetEntity("app-dc-ac-van", "12V/24V Rooftop DC Air Conditioner", LoadCategory.CLIMATE.name, PowerType.DC.name, 650.0, 850.0, 4.0, 0.65, true),
        AppliancePresetEntity("app-box-fan", "Oscillating Cabin Fan", LoadCategory.CLIMATE.name, PowerType.AC.name, 45.0, 60.0, 6.0, 1.0, true),
        AppliancePresetEntity("app-electric-blanket", "12V Heated Blanket", LoadCategory.CLIMATE.name, PowerType.DC.name, 55.0, 55.0, 6.0, 0.50, true),

        // Pumps & Tools
        AppliancePresetEntity("app-water-pump-dc", "12V Shurflo Water Pressure Pump", LoadCategory.PUMPS_TOOLS.name, PowerType.DC.name, 85.0, 150.0, 0.4, 1.0, true),
        AppliancePresetEntity("app-well-pump", "Deep Well Pump (0.5 HP)", LoadCategory.PUMPS_TOOLS.name, PowerType.AC.name, 750.0, 2200.0, 0.5, 1.0, true),
        AppliancePresetEntity("app-sump-pump", "Basement Sump Pump (0.33 HP)", LoadCategory.PUMPS_TOOLS.name, PowerType.AC.name, 500.0, 1500.0, 1.0, 0.30, true),
        AppliancePresetEntity("app-circular-saw", "Circular Saw (7-1/4\")", LoadCategory.PUMPS_TOOLS.name, PowerType.AC.name, 1500.0, 4200.0, 0.25, 1.0, true),
        AppliancePresetEntity("app-air-compressor", "Workshop Air Compressor (1.5 HP)", LoadCategory.PUMPS_TOOLS.name, PowerType.AC.name, 1200.0, 3200.0, 0.5, 0.50, true),
        AppliancePresetEntity("app-tool-charger", "Cordless Tool Battery Chargers (×2)", LoadCategory.PUMPS_TOOLS.name, PowerType.AC.name, 140.0, 160.0, 2.0, 1.0, true),
        AppliancePresetEntity("app-watermaker", "12V Marine Watermaker", LoadCategory.PUMPS_TOOLS.name, PowerType.DC.name, 180.0, 260.0, 2.0, 1.0, true),
        AppliancePresetEntity("app-autopilot", "Marine Hydraulic Autopilot", LoadCategory.PUMPS_TOOLS.name, PowerType.DC.name, 65.0, 180.0, 8.0, 0.40, true),

        // Other / Health
        AppliancePresetEntity("app-cpap-dc", "CPAP Machine (DC, No Humidifier)", LoadCategory.OTHER.name, PowerType.DC.name, 30.0, 40.0, 8.0, 1.0, true),
        AppliancePresetEntity("app-cpap-ac", "CPAP Machine (With Heated Humidifier)", LoadCategory.OTHER.name, PowerType.AC.name, 65.0, 80.0, 8.0, 1.0, true),
        AppliancePresetEntity("app-washing-machine", "Compact Washing Machine (Cold)", LoadCategory.OTHER.name, PowerType.AC.name, 400.0, 900.0, 0.5, 1.0, true),
        AppliancePresetEntity("app-water-heater", "12V/AC Mini Tank Water Heater", LoadCategory.OTHER.name, PowerType.AC.name, 1440.0, 1440.0, 0.5, 1.0, true),
        AppliancePresetEntity("app-ebike-charger", "E-Bike Battery Charger", LoadCategory.OTHER.name, PowerType.AC.name, 160.0, 180.0, 3.0, 1.0, true)
    )

    fun defaultPanels(): List<SolarPanelEntity> = listOf(
        SolarPanelEntity("panel-100w-mono", "Generic Solar", "100W 12V Compact Mono", 100.0, 18.6, 5.38, 22.3, 5.86, -0.30, 6.8, 79.0),
        SolarPanelEntity("panel-200w-mono", "Generic Solar", "200W High-Eff Mono", 200.0, 19.4, 10.31, 23.4, 11.05, -0.29, 11.8, 139.0),
        SolarPanelEntity("panel-325w-mono", "Generic Solar", "325W Roof Mono (60-Cell)", 325.0, 33.4, 9.73, 40.2, 10.25, -0.28, 18.5, 165.0),
        SolarPanelEntity("panel-400w-bifacial", "Generic Solar", "400W Bifacial Mono", 400.0, 31.1, 12.86, 37.2, 13.79, -0.27, 21.5, 185.0),
        SolarPanelEntity("panel-550w-comm", "Generic Solar", "550W Commercial PERC", 550.0, 41.9, 13.13, 49.8, 13.98, -0.26, 27.5, 230.0)
    )

    fun defaultBatteries(): List<BatteryEntity> = listOf(
        BatteryEntity("batt-lfp-12v-100", "Generic LFP", "12.8V 100Ah Heated LiFePO4", BatteryChemistry.LIFEPO4.name, 12.8, 12, 100.0, 0.80, 0.95, 100.0, 50.0, 11.2, 299.0),
        BatteryEntity("batt-lfp-12v-200", "Generic LFP", "12.8V 200Ah Deep-Cycle LiFePO4", BatteryChemistry.LIFEPO4.name, 12.8, 12, 200.0, 0.80, 0.95, 200.0, 100.0, 21.5, 549.0),
        BatteryEntity("batt-lfp-24v-100", "Generic LFP", "25.6V 100Ah LiFePO4", BatteryChemistry.LIFEPO4.name, 25.6, 24, 100.0, 0.80, 0.95, 100.0, 50.0, 22.0, 580.0),
        BatteryEntity("batt-lfp-48v-100", "Generic LFP", "51.2V 100Ah Server Rack LiFePO4", BatteryChemistry.LIFEPO4.name, 51.2, 48, 100.0, 0.85, 0.96, 100.0, 100.0, 44.0, 1150.0),
        BatteryEntity("batt-agm-12v-200", "Generic AGM", "12V 200Ah Sealed AGM", BatteryChemistry.AGM_GEL.name, 12.0, 12, 200.0, 0.50, 0.85, 150.0, 60.0, 59.0, 390.0),
        BatteryEntity("batt-fla-12v-225", "Generic FLA", "12V 225Ah Flooded Golf-Cart Pair", BatteryChemistry.FLOODED_LEAD_ACID.name, 12.0, 12, 225.0, 0.50, 0.80, 150.0, 45.0, 56.0, 310.0)
    )

    fun defaultInverters(): List<InverterEntity> = listOf(
        InverterEntity("inv-12v-1000", "Generic Power", "12V 1000W Pure Sine", 12, 1000.0, 1100.0, 2000.0, 0.91, 10.0, 4.2, 210.0),
        InverterEntity("inv-12v-2000", "Generic Power", "12V 2000W Pure Sine", 12, 2000.0, 2200.0, 4000.0, 0.91, 14.0, 8.5, 420.0),
        InverterEntity("inv-24v-3000", "Generic Power", "24V 3000W Pure Sine", 24, 3000.0, 3200.0, 6000.0, 0.92, 18.0, 18.0, 780.0),
        InverterEntity("inv-48v-5000", "Generic Power", "48V 5000W Pure Sine Hybrid", 48, 5000.0, 5500.0, 10000.0, 0.93, 25.0, 26.0, 1290.0)
    )

    fun defaultControllers(): List<ChargeControllerEntity> = listOf(
        ChargeControllerEntity("cc-mppt-100-50", "Generic MPPT", "Smart MPPT 100V / 50A", ControllerType.MPPT.name, 100.0, 50.0, "12,24", 0.96, 175.0),
        ChargeControllerEntity("cc-mppt-150-60", "Generic MPPT", "Smart MPPT 150V / 60A", ControllerType.MPPT.name, 150.0, 60.0, "12,24,48", 0.97, 260.0),
        ChargeControllerEntity("cc-mppt-250-100", "Generic MPPT", "Pro MPPT 250V / 100A", ControllerType.MPPT.name, 250.0, 100.0, "12,24,48", 0.98, 490.0),
        ChargeControllerEntity("cc-pwm-50-30", "Generic PWM", "Basic PWM 50V / 30A", ControllerType.PWM.name, 50.0, 30.0, "12,24", 0.75, 45.0)
    )


    fun buildTemplateProject(
        name: String,
        templateCategory: String,
        defaults: DefaultConstants
    ): Triple<ProjectEntity, SystemAssumptionsEntity, List<ProjectApplianceEntity>> {
        val projectId = "proj-${UUID.randomUUID()}"
        val now = System.currentTimeMillis()

        val voltageTier = when (templateCategory) {
            "Cabin" -> 24
            "Workshop" -> 24
            "Backup" -> 48
            else -> 12
        }

        val project = ProjectEntity(
            id = projectId,
            name = name.ifBlank { "$templateCategory Solar Plan" },
            category = templateCategory,
            notes = when (templateCategory) {
                "Van" -> "Mobile van off-grid electrical plan."
                "Cabin" -> "Off-grid cabin primary power architecture."
                "Boat" -> "Marine house bank & solar charging plan."
                "Workshop" -> "Detached shop power & motor surge plan."
                "Backup" -> "Essential home outage backup sizing."
                else -> ""
            },
            activeVoltageTier = voltageTier,
            createdAtEpochMs = now,
            updatedAtEpochMs = now
        )

        val assumptions = SystemAssumptionsEntity(
            projectId = projectId,
            peakSunHours = defaults.peakSunHours,
            daysOfAutonomy = defaults.daysOfAutonomy,
            batteryChemistry = defaults.batteryChemistry.name,
            maxDoD = defaults.maxDoD,
            pvDerateComposite = defaults.pvDerate,
            inverterEff = defaults.inverterEff,
            inverterEnabled = templateCategory != "Boat"
        )

        val appliances = when (templateCategory) {
            "Van" -> listOf(
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "12V 65L Compressor Fridge", LoadCategory.REFRIGERATION.name, PowerType.DC.name, 55.0, 110.0, 1, 24.0, 0.35, true, true, 0),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "LED Cabin Lights", LoadCategory.LIGHTING.name, PowerType.DC.name, 18.0, 18.0, 1, 5.0, 1.0, true, true, 1),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Roof Vent Fan", LoadCategory.CLIMATE.name, PowerType.DC.name, 30.0, 40.0, 1, 8.0, 1.0, true, true, 2),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Laptop Charger", LoadCategory.COMPUTING.name, PowerType.AC.name, 90.0, 90.0, 1, 4.0, 1.0, true, true, 3)
            )
            "Cabin" -> listOf(
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Apartment AC Fridge", LoadCategory.REFRIGERATION.name, PowerType.AC.name, 120.0, 480.0, 1, 24.0, 0.35, true, true, 0),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Deep Well Pump 0.5HP", LoadCategory.PUMPS_TOOLS.name, PowerType.AC.name, 750.0, 2200.0, 1, 0.5, 1.0, true, true, 1),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "LED Cabin Lights", LoadCategory.LIGHTING.name, PowerType.DC.name, 35.0, 35.0, 1, 6.0, 1.0, true, true, 2),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Starlink Standard", LoadCategory.COMPUTING.name, PowerType.AC.name, 65.0, 110.0, 1, 10.0, 1.0, true, true, 3)
            )
            "Boat" -> listOf(
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Marine DC Fridge", LoadCategory.REFRIGERATION.name, PowerType.DC.name, 60.0, 110.0, 1, 24.0, 0.45, true, true, 0),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Chartplotter & GPS", LoadCategory.COMPUTING.name, PowerType.DC.name, 24.0, 30.0, 1, 10.0, 1.0, true, true, 1),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Hydraulic Autopilot", LoadCategory.PUMPS_TOOLS.name, PowerType.DC.name, 65.0, 180.0, 1, 8.0, 0.40, true, true, 2),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "LED Navigation Lights", LoadCategory.LIGHTING.name, PowerType.DC.name, 15.0, 15.0, 1, 8.0, 1.0, true, true, 3)
            )
            "Workshop", "Backup" -> listOf(
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Chest Freezer", LoadCategory.REFRIGERATION.name, PowerType.AC.name, 100.0, 450.0, 1, 24.0, 0.30, true, true, 0),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Sump Pump 1/3 HP", LoadCategory.PUMPS_TOOLS.name, PowerType.AC.name, 500.0, 1500.0, 1, 1.0, 0.35, true, true, 1),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "Internet Router & Modem", LoadCategory.COMPUTING.name, PowerType.AC.name, 25.0, 30.0, 1, 24.0, 1.0, true, true, 2),
                ProjectApplianceEntity(UUID.randomUUID().toString(), projectId, "LED Room Lights", LoadCategory.LIGHTING.name, PowerType.AC.name, 40.0, 40.0, 1, 6.0, 1.0, true, true, 3)
            )
            else -> emptyList()
        }

        return Triple(project, assumptions, appliances)
    }
}
