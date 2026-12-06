package app.solarsketch.android.solarsketch.io

import app.solarsketch.android.solarsketch.core.BatteryChemistry
import app.solarsketch.android.solarsketch.core.ControllerType
import app.solarsketch.android.solarsketch.core.LoadCategory
import app.solarsketch.android.solarsketch.core.PowerType
import app.solarsketch.android.solarsketch.data.AppliancePresetEntity
import app.solarsketch.android.solarsketch.data.BatteryEntity
import app.solarsketch.android.solarsketch.data.ChargeControllerEntity
import app.solarsketch.android.solarsketch.data.InverterEntity
import app.solarsketch.android.solarsketch.data.ProjectApplianceEntity
import app.solarsketch.android.solarsketch.data.ProjectEntity
import app.solarsketch.android.solarsketch.data.ProjectWithDetails
import app.solarsketch.android.solarsketch.data.SolarPanelEntity
import app.solarsketch.android.solarsketch.data.SystemAssumptionsEntity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

enum class EquipmentCatalogType(val label: String) {
    APPLIANCES("Appliances"),
    PANELS("Panels"),
    BATTERIES("Batteries"),
    INVERTERS("Inverters"),
    CONTROLLERS("Controllers")
}

enum class DuplicateStrategy(val label: String) {
    SKIP("Skip Existing"),
    OVERWRITE("Overwrite Existing"),
    KEEP_BOTH("Keep Both (New ID)")
}

data class ImportRowIssue(
    val rowNumber: Int,
    val message: String,
    val isWarning: Boolean = false
)

data class ImportPreviewResult(
    val sourceFormat: String, // "JSON" or "CSV"
    val catalogName: String,
    val appliances: List<AppliancePresetEntity> = emptyList(),
    val panels: List<SolarPanelEntity> = emptyList(),
    val batteries: List<BatteryEntity> = emptyList(),
    val inverters: List<InverterEntity> = emptyList(),
    val controllers: List<ChargeControllerEntity> = emptyList(),
    val projects: List<Triple<ProjectEntity, SystemAssumptionsEntity, List<ProjectApplianceEntity>>> = emptyList(),
    val issues: List<ImportRowIssue> = emptyList()
) {
    val totalValidRecords: Int
        get() = appliances.size + panels.size + batteries.size + inverters.size + controllers.size + projects.size
    val errorCount: Int get() = issues.count { !it.isWarning }
    val warningCount: Int get() = issues.count { it.isWarning }
}

/**
 * Pure offline JSON (schemaVersion 1) and RFC-4180 CSV serializer/validator for
 * Equipment Libraries and Full `.solarsketch.json` Backups.
 */
object EquipmentIoCodec {

    private fun isoNow(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    // -------------------------------------------------------------------------
    // JSON Equipment Catalog Export (PRD Section 8.2 Schema v1)
    // -------------------------------------------------------------------------
    fun exportEquipmentJson(
        catalogName: String,
        appliances: List<AppliancePresetEntity>,
        panels: List<SolarPanelEntity>,
        batteries: List<BatteryEntity>,
        inverters: List<InverterEntity>,
        controllers: List<ChargeControllerEntity>
    ): String {
        val root = JSONObject()
        root.put("schemaVersion", 1)
        root.put("catalogName", catalogName)
        root.put("exportedAt", isoNow())

        root.put("appliances", JSONArray().apply {
            appliances.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("name", a.name)
                    put("category", a.category)
                    put("powerType", a.powerType)
                    put("watts", a.watts)
                    put("surgeWatts", a.surgeWatts)
                    put("defaultHoursPerDay", a.defaultHoursPerDay)
                    put("defaultDutyCycle", a.defaultDutyCycle)
                })
            }
        })

        root.put("solarPanels", JSONArray().apply {
            panels.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("manufacturer", p.manufacturer)
                    put("model", p.model)
                    put("ratedWatts", p.ratedWatts)
                    put("vmp", p.vmp)
                    put("imp", p.imp)
                    put("voc", p.voc)
                    put("isc", p.isc)
                    put("vocTempCoeffPctPerC", p.vocTempCoeffPctPerC)
                    p.weightKg?.let { put("weightKg", it) }
                    p.unitCost?.let { put("unitCost", it) }
                })
            }
        })

        root.put("batteries", JSONArray().apply {
            batteries.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("manufacturer", b.manufacturer)
                    put("model", b.model)
                    put("chemistry", b.chemistry)
                    put("nominalVoltage", b.nominalVoltage)
                    put("voltageTier", b.voltageTier)
                    put("capacityAh", b.capacityAh)
                    put("recommendedMaxDoD", b.recommendedMaxDoD)
                    put("roundTripEfficiency", b.roundTripEfficiency)
                    b.maxContinuousDischargeA?.let { put("maxContinuousDischargeA", it) }
                    b.maxChargeA?.let { put("maxChargeA", it) }
                    b.weightKg?.let { put("weightKg", it) }
                    b.unitCost?.let { put("unitCost", it) }
                })
            }
        })

        root.put("inverters", JSONArray().apply {
            inverters.forEach { inv ->
                put(JSONObject().apply {
                    put("id", inv.id)
                    put("manufacturer", inv.manufacturer)
                    put("model", inv.model)
                    put("dcInputVoltageTier", inv.dcInputVoltageTier)
                    put("continuousWatts", inv.continuousWatts)
                    put("continuousVA", inv.continuousVA)
                    put("surgeWatts", inv.surgeWatts)
                    put("efficiency", inv.efficiency)
                    put("idleDrawWatts", inv.idleDrawWatts)
                    inv.weightKg?.let { put("weightKg", it) }
                    inv.unitCost?.let { put("unitCost", it) }
                })
            }
        })

        root.put("chargeControllers", JSONArray().apply {
            controllers.forEach { cc ->
                put(JSONObject().apply {
                    put("id", cc.id)
                    put("manufacturer", cc.manufacturer)
                    put("model", cc.model)
                    put("type", cc.type)
                    put("maxPvVoc", cc.maxPvVoc)
                    put("maxChargeAmps", cc.maxChargeAmps)
                    put("supportedVoltageTiers", JSONArray(cc.supportedVoltageTiersCsv.split(",").mapNotNull { it.trim().toIntOrNull() }))
                    put("efficiency", cc.efficiency)
                    cc.unitCost?.let { put("unitCost", it) }
                })
            }
        })

        return root.toString(2)
    }

    // -------------------------------------------------------------------------
    // Full `.solarsketch.json` Backup Export (Projects + Equipment)
    // -------------------------------------------------------------------------
    fun exportFullBackupJson(
        projects: List<ProjectWithDetails>,
        appliances: List<AppliancePresetEntity>,
        panels: List<SolarPanelEntity>,
        batteries: List<BatteryEntity>,
        inverters: List<InverterEntity>,
        controllers: List<ChargeControllerEntity>
    ): String {
        val root = JSONObject(
            exportEquipmentJson("SolarSketch Full Backup", appliances, panels, batteries, inverters, controllers)
        )
        root.put("backupType", "solarsketch_full_archive")
        root.put("projects", JSONArray().apply {
            projects.forEach { pwd ->
                val p = pwd.project
                val a = pwd.assumptions ?: SystemAssumptionsEntity(projectId = p.id)
                put(JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("category", p.category)
                    put("notes", p.notes)
                    put("activeVoltageTier", p.activeVoltageTier)
                    p.selectedPanelId?.let { put("selectedPanelId", it) }
                    p.selectedBatteryId?.let { put("selectedBatteryId", it) }
                    p.selectedInverterId?.let { put("selectedInverterId", it) }
                    p.selectedControllerId?.let { put("selectedControllerId", it) }
                    put("createdAtEpochMs", p.createdAtEpochMs)
                    put("updatedAtEpochMs", p.updatedAtEpochMs)

                    put("assumptions", JSONObject().apply {
                        put("peakSunHours", a.peakSunHours)
                        a.winterPshOptional?.let { put("winterPshOptional", it) }
                        put("daysOfAutonomy", a.daysOfAutonomy)
                        put("batteryChemistry", a.batteryChemistry)
                        put("useChemistryNominalVoltage", a.useChemistryNominalVoltage)
                        put("maxDoD", a.maxDoD)
                        put("minAmbientTempC", a.minAmbientTempC)
                        put("tempCapacityFactor", a.tempCapacityFactor)
                        put("batteryRoundTripEff", a.batteryRoundTripEff)
                        put("controllerType", a.controllerType)
                        put("controllerEff", a.controllerEff)
                        put("pvDerateComposite", a.pvDerateComposite)
                        put("useDetailedPvDerate", a.useDetailedPvDerate)
                        put("pvTempLossFactor", a.pvTempLossFactor)
                        put("pvSoilingFactor", a.pvSoilingFactor)
                        put("pvWiringMismatchFactor", a.pvWiringMismatchFactor)
                        put("pvAgingFactor", a.pvAgingFactor)
                        put("inverterEff", a.inverterEff)
                        put("inverterIdleWatts", a.inverterIdleWatts)
                        put("inverterIdleHours", a.inverterIdleHours)
                        put("inverterEnabled", a.inverterEnabled)
                        put("diversityFactor", a.diversityFactor)
                        put("inverterHeadroom", a.inverterHeadroom)
                        put("powerFactor", a.powerFactor)
                        put("dcWiringEff", a.dcWiringEff)
                        put("dcDcConverterEff", a.dcDcConverterEff)
                        put("enableDcDcStepDownFor12VLoads", a.enableDcDcStepDownFor12VLoads)
                        put("surgeMode", a.surgeMode)
                        put("recoveryFraction", a.recoveryFraction)
                        put("recoveryDays", a.recoveryDays)
                        put("panelSeriesCount", a.panelSeriesCount)
                        put("panelParallelCount", a.panelParallelCount)
                    })

                    put("appliances", JSONArray().apply {
                        pwd.appliances.forEach { load ->
                            put(JSONObject().apply {
                                put("id", load.id)
                                put("name", load.name)
                                put("category", load.category)
                                put("powerType", load.powerType)
                                put("watts", load.watts)
                                put("surgeWatts", load.surgeWatts)
                                put("quantity", load.quantity)
                                put("hoursPerDay", load.hoursPerDay)
                                put("dutyCycle", load.dutyCycle)
                                put("isEnabled", load.isEnabled)
                                put("isSimultaneous", load.isSimultaneous)
                                put("sortOrder", load.sortOrder)
                            })
                        }
                    })
                })
            }
        })
        return root.toString(2)
    }

    // -------------------------------------------------------------------------
    // JSON Import & Row-Level Validation
    // -------------------------------------------------------------------------
    fun parseJsonImport(rawText: String): ImportPreviewResult {
        val issues = mutableListOf<ImportRowIssue>()
        val root = try {
            JSONObject(rawText)
        } catch (e: Exception) {
            return ImportPreviewResult(
                sourceFormat = "JSON",
                catalogName = "Invalid JSON",
                issues = listOf(ImportRowIssue(1, "Malformed JSON syntax: ${e.localizedMessage ?: "Parse error"}"))
            )
        }

        val version = root.optInt("schemaVersion", 1)
        if (version != 1) {
            issues.add(ImportRowIssue(1, "Unsupported schemaVersion=$version (expected 1); attempting best-effort parse.", isWarning = true))
        }
        val catalogName = root.optString("catalogName", "Imported Catalog")

        val appliances = mutableListOf<AppliancePresetEntity>()
        root.optJSONArray("appliances")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                val watts = obj.optDouble("watts", -1.0)
                if (name.isEmpty() || watts <= 0.0) {
                    issues.add(ImportRowIssue(i + 1, "Appliance #${i + 1}: name required and watts must be > 0"))
                    continue
                }
                val surge = obj.optDouble("surgeWatts", watts).coerceAtLeast(watts)
                val hours = obj.optDouble("defaultHoursPerDay", obj.optDouble("hoursPerDay", 2.0)).coerceIn(0.0, 24.0)
                val duty = obj.optDouble("defaultDutyCycle", 1.0).let { if (it > 1.0) it / 100.0 else it }.coerceIn(0.05, 1.0)
                appliances.add(
                    AppliancePresetEntity(
                        id = obj.optString("id").ifBlank { "app-${UUID.randomUUID()}" },
                        name = name,
                        category = normalizeCategory(obj.optString("category")),
                        powerType = normalizePowerType(obj.optString("powerType")),
                        watts = watts,
                        surgeWatts = surge,
                        defaultHoursPerDay = hours,
                        defaultDutyCycle = duty,
                        isBuiltIn = false
                    )
                )
            }
        }

        val panels = mutableListOf<SolarPanelEntity>()
        root.optJSONArray("solarPanels")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val model = obj.optString("model").trim()
                val ratedW = obj.optDouble("ratedWatts", -1.0)
                val voc = obj.optDouble("voc", -1.0)
                if (model.isEmpty() || ratedW <= 0.0 || voc <= 0.0) {
                    issues.add(ImportRowIssue(i + 1, "Panel #${i + 1}: model, ratedWatts > 0, and voc > 0 are required"))
                    continue
                }
                val betaRaw = obj.optDouble("vocTempCoeffPctPerC", -0.30)
                val beta = if (betaRaw > 0.0) {
                    issues.add(ImportRowIssue(i + 1, "Panel '$model': positive β_Voc (+$betaRaw%/°C) normalized to -$betaRaw%/°C", isWarning = true))
                    -betaRaw
                } else betaRaw

                panels.add(
                    SolarPanelEntity(
                        id = obj.optString("id").ifBlank { "panel-${UUID.randomUUID()}" },
                        manufacturer = obj.optString("manufacturer", "Custom"),
                        model = model,
                        ratedWatts = ratedW,
                        vmp = obj.optDouble("vmp", voc * 0.82),
                        imp = obj.optDouble("imp", ratedW / (voc * 0.82).coerceAtLeast(1.0)),
                        voc = voc,
                        isc = obj.optDouble("isc", (ratedW / (voc * 0.82).coerceAtLeast(1.0)) * 1.06),
                        vocTempCoeffPctPerC = beta,
                        weightKg = obj.optNullableDouble("weightKg"),
                        unitCost = obj.optNullableDouble("unitCost")
                    )
                )
            }
        }

        val batteries = mutableListOf<BatteryEntity>()
        root.optJSONArray("batteries")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val model = obj.optString("model").trim()
                val ah = obj.optDouble("capacityAh", -1.0)
                val tier = obj.optInt("voltageTier", 12)
                if (model.isEmpty() || ah <= 0.0 || tier !in listOf(12, 24, 48)) {
                    issues.add(ImportRowIssue(i + 1, "Battery #${i + 1}: model, capacityAh > 0, and voltageTier (12/24/48) required"))
                    continue
                }
                val chem = normalizeChemistry(obj.optString("chemistry"))
                batteries.add(
                    BatteryEntity(
                        id = obj.optString("id").ifBlank { "batt-${UUID.randomUUID()}" },
                        manufacturer = obj.optString("manufacturer", "Custom"),
                        model = model,
                        chemistry = chem.name,
                        nominalVoltage = obj.optDouble("nominalVoltage", chem.nominalVoltageForTier(tier, true)),
                        voltageTier = tier,
                        capacityAh = ah,
                        recommendedMaxDoD = obj.optDouble("recommendedMaxDoD", chem.defaultDoD).coerceIn(0.10, 0.98),
                        roundTripEfficiency = obj.optDouble("roundTripEfficiency", chem.defaultRoundTripEff).coerceIn(0.60, 0.99),
                        maxContinuousDischargeA = obj.optNullableDouble("maxContinuousDischargeA"),
                        maxChargeA = obj.optNullableDouble("maxChargeA"),
                        weightKg = obj.optNullableDouble("weightKg"),
                        unitCost = obj.optNullableDouble("unitCost")
                    )
                )
            }
        }

        val inverters = mutableListOf<InverterEntity>()
        root.optJSONArray("inverters")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val model = obj.optString("model").trim()
                val contW = obj.optDouble("continuousWatts", -1.0)
                val tier = obj.optInt("dcInputVoltageTier", 12)
                if (model.isEmpty() || contW <= 0.0 || tier !in listOf(12, 24, 48)) {
                    issues.add(ImportRowIssue(i + 1, "Inverter #${i + 1}: model, continuousWatts > 0, and voltageTier (12/24/48) required"))
                    continue
                }
                inverters.add(
                    InverterEntity(
                        id = obj.optString("id").ifBlank { "inv-${UUID.randomUUID()}" },
                        manufacturer = obj.optString("manufacturer", "Custom"),
                        model = model,
                        dcInputVoltageTier = tier,
                        continuousWatts = contW,
                        continuousVA = obj.optDouble("continuousVA", contW),
                        surgeWatts = obj.optDouble("surgeWatts", contW * 2.0),
                        efficiency = obj.optDouble("efficiency", 0.91).coerceIn(0.50, 0.99),
                        idleDrawWatts = obj.optDouble("idleDrawWatts", 15.0).coerceAtLeast(0.0),
                        weightKg = obj.optNullableDouble("weightKg"),
                        unitCost = obj.optNullableDouble("unitCost")
                    )
                )
            }
        }

        val controllers = mutableListOf<ChargeControllerEntity>()
        root.optJSONArray("chargeControllers")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val model = obj.optString("model").trim()
                val voc = obj.optDouble("maxPvVoc", -1.0)
                val amps = obj.optDouble("maxChargeAmps", -1.0)
                if (model.isEmpty() || voc <= 0.0 || amps <= 0.0) {
                    issues.add(ImportRowIssue(i + 1, "Controller #${i + 1}: model, maxPvVoc > 0, maxChargeAmps > 0 required"))
                    continue
                }
                val tiersArr = obj.optJSONArray("supportedVoltageTiers")
                val tiersCsv = if (tiersArr != null && tiersArr.length() > 0) {
                    (0 until tiersArr.length()).mapNotNull { tiersArr.optInt(it, -1).takeIf { v -> v in listOf(12, 24, 48) } }
                        .joinToString(",").ifBlank { "12,24" }
                } else "12,24,48"

                val ccType = runCatching { ControllerType.valueOf(obj.optString("type", "MPPT").uppercase(Locale.US)) }
                    .getOrDefault(ControllerType.MPPT)
                controllers.add(
                    ChargeControllerEntity(
                        id = obj.optString("id").ifBlank { "cc-${UUID.randomUUID()}" },
                        manufacturer = obj.optString("manufacturer", "Custom"),
                        model = model,
                        type = ccType.name,
                        maxPvVoc = voc,
                        maxChargeAmps = amps,
                        supportedVoltageTiersCsv = tiersCsv,
                        efficiency = obj.optDouble("efficiency", ccType.defaultEfficiency).coerceIn(0.50, 0.99),
                        unitCost = obj.optNullableDouble("unitCost")
                    )
                )
            }
        }

        val projects = mutableListOf<Triple<ProjectEntity, SystemAssumptionsEntity, List<ProjectApplianceEntity>>>()
        root.optJSONArray("projects")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val pId = obj.optString("id").ifBlank { "proj-${UUID.randomUUID()}" }
                val pName = obj.optString("name").trim()
                if (pName.isEmpty()) continue
                val project = ProjectEntity(
                    id = pId,
                    name = pName,
                    category = obj.optString("category", "Cabin"),
                    notes = obj.optString("notes", ""),
                    activeVoltageTier = obj.optInt("activeVoltageTier", 12).takeIf { it in listOf(12, 24, 48) } ?: 12,
                    selectedPanelId = obj.optNullableString("selectedPanelId"),
                    selectedBatteryId = obj.optNullableString("selectedBatteryId"),
                    selectedInverterId = obj.optNullableString("selectedInverterId"),
                    selectedControllerId = obj.optNullableString("selectedControllerId"),
                    createdAtEpochMs = obj.optLong("createdAtEpochMs", System.currentTimeMillis()),
                    updatedAtEpochMs = obj.optLong("updatedAtEpochMs", System.currentTimeMillis())
                )
                val aObj = obj.optJSONObject("assumptions")
                val assumptions = if (aObj != null) {
                    SystemAssumptionsEntity(
                        projectId = pId,
                        peakSunHours = aObj.optDouble("peakSunHours", 4.5),
                        winterPshOptional = aObj.optNullableDouble("winterPshOptional"),
                        daysOfAutonomy = aObj.optDouble("daysOfAutonomy", 2.0),
                        batteryChemistry = aObj.optString("batteryChemistry", BatteryChemistry.LIFEPO4.name),
                        useChemistryNominalVoltage = aObj.optBoolean("useChemistryNominalVoltage", false),
                        maxDoD = aObj.optDouble("maxDoD", 0.80),
                        minAmbientTempC = aObj.optDouble("minAmbientTempC", 25.0),
                        tempCapacityFactor = aObj.optDouble("tempCapacityFactor", 1.0),
                        batteryRoundTripEff = aObj.optDouble("batteryRoundTripEff", 0.95),
                        controllerType = aObj.optString("controllerType", ControllerType.MPPT.name),
                        controllerEff = aObj.optDouble("controllerEff", 0.96),
                        pvDerateComposite = aObj.optDouble("pvDerateComposite", 0.80),
                        useDetailedPvDerate = aObj.optBoolean("useDetailedPvDerate", false),
                        pvTempLossFactor = aObj.optDouble("pvTempLossFactor", 0.90),
                        pvSoilingFactor = aObj.optDouble("pvSoilingFactor", 0.95),
                        pvWiringMismatchFactor = aObj.optDouble("pvWiringMismatchFactor", 0.96),
                        pvAgingFactor = aObj.optDouble("pvAgingFactor", 0.97),
                        inverterEff = aObj.optDouble("inverterEff", 0.90),
                        inverterIdleWatts = aObj.optDouble("inverterIdleWatts", 12.0),
                        inverterIdleHours = aObj.optDouble("inverterIdleHours", 8.0),
                        inverterEnabled = aObj.optBoolean("inverterEnabled", true),
                        diversityFactor = aObj.optDouble("diversityFactor", 1.0),
                        inverterHeadroom = aObj.optDouble("inverterHeadroom", 1.25),
                        powerFactor = aObj.optDouble("powerFactor", 0.85),
                        dcWiringEff = aObj.optDouble("dcWiringEff", 0.98),
                        dcDcConverterEff = aObj.optDouble("dcDcConverterEff", 0.94),
                        enableDcDcStepDownFor12VLoads = aObj.optBoolean("enableDcDcStepDownFor12VLoads", true),
                        surgeMode = aObj.optString("surgeMode", "SINGLE_LARGEST"),
                        recoveryFraction = aObj.optDouble("recoveryFraction", 0.0),
                        recoveryDays = aObj.optInt("recoveryDays", 3),
                        panelSeriesCount = aObj.optInt("panelSeriesCount", 1),
                        panelParallelCount = aObj.optInt("panelParallelCount", 1)
                    )
                } else SystemAssumptionsEntity(projectId = pId)

                val pLoads = mutableListOf<ProjectApplianceEntity>()
                obj.optJSONArray("appliances")?.let { lArr ->
                    for (j in 0 until lArr.length()) {
                        val lObj = lArr.optJSONObject(j) ?: continue
                        pLoads.add(
                            ProjectApplianceEntity(
                                id = lObj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                projectId = pId,
                                name = lObj.optString("name", "Appliance"),
                                category = normalizeCategory(lObj.optString("category")),
                                powerType = normalizePowerType(lObj.optString("powerType")),
                                watts = lObj.optDouble("watts", 50.0).coerceAtLeast(0.0),
                                surgeWatts = lObj.optDouble("surgeWatts", 50.0).coerceAtLeast(0.0),
                                quantity = lObj.optInt("quantity", 1).coerceAtLeast(1),
                                hoursPerDay = lObj.optDouble("hoursPerDay", 2.0).coerceIn(0.0, 24.0),
                                dutyCycle = lObj.optDouble("dutyCycle", 1.0).coerceIn(0.05, 1.0),
                                isEnabled = lObj.optBoolean("isEnabled", true),
                                isSimultaneous = lObj.optBoolean("isSimultaneous", true),
                                sortOrder = lObj.optInt("sortOrder", j)
                            )
                        )
                    }
                }
                projects.add(Triple(project, assumptions, pLoads))
            }
        }

        return ImportPreviewResult(
            sourceFormat = "JSON",
            catalogName = catalogName,
            appliances = appliances,
            panels = panels,
            batteries = batteries,
            inverters = inverters,
            controllers = controllers,
            projects = projects,
            issues = issues
        )
    }

    // -------------------------------------------------------------------------
    // RFC-4180 CSV Import & Sample Template Generation
    // -------------------------------------------------------------------------
    fun parseCsvImport(rawCsv: String, type: EquipmentCatalogType): ImportPreviewResult {
        val lines = rawCsv.lines().map { it.trimEnd('\r') }.filter { it.isNotBlank() }
        if (lines.size < 2) {
            return ImportPreviewResult(
                sourceFormat = "CSV",
                catalogName = "${type.label} CSV",
                issues = listOf(ImportRowIssue(1, "CSV must contain a header row and at least one data row."))
            )
        }

        val headers = parseCsvRow(lines.first()).map { it.trim().lowercase(Locale.US) }
        val issues = mutableListOf<ImportRowIssue>()

        fun mapRow(cells: List<String>): Map<String, String> =
            headers.mapIndexed { idx, key -> key to (cells.getOrNull(idx)?.trim() ?: "") }.toMap()

        return when (type) {
            EquipmentCatalogType.APPLIANCES -> {
                val list = mutableListOf<AppliancePresetEntity>()
                for (i in 1 until lines.size) {
                    val r = mapRow(parseCsvRow(lines[i]))
                    val name = r["name"].orEmpty()
                    val watts = r["watts"]?.toDoubleOrNull()
                    if (name.isBlank() || watts == null || watts <= 0.0) {
                        issues.add(ImportRowIssue(i + 1, "Row ${i + 1}: `name` required and `watts` must be > 0"))
                        continue
                    }
                    val surge = r["surgewatts"]?.toDoubleOrNull()?.coerceAtLeast(watts) ?: watts
                    val hours = r["hoursperday"]?.toDoubleOrNull()?.coerceIn(0.0, 24.0) ?: 2.0
                    val dutyPct = r["dutycyclepct"]?.toDoubleOrNull() ?: (r["dutycycle"]?.toDoubleOrNull()?.let { if (it <= 1.0) it * 100.0 else it } ?: 100.0)
                    list.add(
                        AppliancePresetEntity(
                            id = r["id"]?.ifBlank { null } ?: "app-${UUID.randomUUID()}",
                            name = name,
                            category = normalizeCategory(r["category"].orEmpty()),
                            powerType = normalizePowerType(r["powertype"].orEmpty()),
                            watts = watts,
                            surgeWatts = surge,
                            defaultHoursPerDay = hours,
                            defaultDutyCycle = (dutyPct / 100.0).coerceIn(0.05, 1.0),
                            isBuiltIn = false
                        )
                    )
                }
                ImportPreviewResult("CSV", "Appliances CSV", appliances = list, issues = issues)
            }

            EquipmentCatalogType.PANELS -> {
                val list = mutableListOf<SolarPanelEntity>()
                for (i in 1 until lines.size) {
                    val r = mapRow(parseCsvRow(lines[i]))
                    val model = r["model"].orEmpty()
                    val watts = r["ratedwatts"]?.toDoubleOrNull()
                    val voc = r["voc"]?.toDoubleOrNull()
                    if (model.isBlank() || watts == null || watts <= 0.0 || voc == null || voc <= 0.0) {
                        issues.add(ImportRowIssue(i + 1, "Row ${i + 1}: `model`, `ratedWatts > 0`, and `voc > 0` required"))
                        continue
                    }
                    val betaRaw = r["voctempcoeffpctperc"]?.toDoubleOrNull() ?: -0.30
                    val beta = if (betaRaw > 0.0) {
                        issues.add(ImportRowIssue(i + 1, "Row ${i + 1}: positive β_Voc normalized to -$betaRaw%/°C", isWarning = true))
                        -betaRaw
                    } else betaRaw
                    val vmp = r["vmp"]?.toDoubleOrNull() ?: (voc * 0.82)
                    val imp = r["imp"]?.toDoubleOrNull() ?: (watts / vmp.coerceAtLeast(1.0))
                    val isc = r["isc"]?.toDoubleOrNull() ?: (imp * 1.06)
                    list.add(
                        SolarPanelEntity(
                            id = r["id"]?.ifBlank { null } ?: "panel-${UUID.randomUUID()}",
                            manufacturer = r["manufacturer"]?.ifBlank { "Custom" } ?: "Custom",
                            model = model,
                            ratedWatts = watts,
                            vmp = vmp,
                            imp = imp,
                            voc = voc,
                            isc = isc,
                            vocTempCoeffPctPerC = beta,
                            weightKg = r["weightkg"]?.toDoubleOrNull(),
                            unitCost = r["unitcost"]?.toDoubleOrNull()
                        )
                    )
                }
                ImportPreviewResult("CSV", "Panels CSV", panels = list, issues = issues)
            }

            EquipmentCatalogType.BATTERIES -> {
                val list = mutableListOf<BatteryEntity>()
                for (i in 1 until lines.size) {
                    val r = mapRow(parseCsvRow(lines[i]))
                    val model = r["model"].orEmpty()
                    val ah = r["capacityah"]?.toDoubleOrNull()
                    val tier = r["voltagetier"]?.toIntOrNull() ?: 12
                    if (model.isBlank() || ah == null || ah <= 0.0 || tier !in listOf(12, 24, 48)) {
                        issues.add(ImportRowIssue(i + 1, "Row ${i + 1}: `model`, `capacityAh > 0`, and `voltageTier` (12/24/48) required"))
                        continue
                    }
                    val chem = normalizeChemistry(r["chemistry"].orEmpty())
                    list.add(
                        BatteryEntity(
                            id = r["id"]?.ifBlank { null } ?: "batt-${UUID.randomUUID()}",
                            manufacturer = r["manufacturer"]?.ifBlank { "Custom" } ?: "Custom",
                            model = model,
                            chemistry = chem.name,
                            nominalVoltage = r["nominalvoltage"]?.toDoubleOrNull() ?: chem.nominalVoltageForTier(tier, true),
                            voltageTier = tier,
                            capacityAh = ah,
                            recommendedMaxDoD = r["recommendedmaxdod"]?.toDoubleOrNull()?.coerceIn(0.10, 0.98) ?: chem.defaultDoD,
                            roundTripEfficiency = r["roundtripefficiency"]?.toDoubleOrNull()?.coerceIn(0.60, 0.99) ?: chem.defaultRoundTripEff,
                            maxContinuousDischargeA = r["maxcontinuousdischargea"]?.toDoubleOrNull(),
                            maxChargeA = r["maxchargea"]?.toDoubleOrNull(),
                            weightKg = r["weightkg"]?.toDoubleOrNull(),
                            unitCost = r["unitcost"]?.toDoubleOrNull()
                        )
                    )
                }
                ImportPreviewResult("CSV", "Batteries CSV", batteries = list, issues = issues)
            }

            EquipmentCatalogType.INVERTERS -> {
                val list = mutableListOf<InverterEntity>()
                for (i in 1 until lines.size) {
                    val r = mapRow(parseCsvRow(lines[i]))
                    val model = r["model"].orEmpty()
                    val contW = r["continuouswatts"]?.toDoubleOrNull()
                    val tier = r["dcinputvoltagetier"]?.toIntOrNull() ?: 12
                    if (model.isBlank() || contW == null || contW <= 0.0 || tier !in listOf(12, 24, 48)) {
                        issues.add(ImportRowIssue(i + 1, "Row ${i + 1}: `model`, `continuousWatts > 0`, and `dcInputVoltageTier` required"))
                        continue
                    }
                    list.add(
                        InverterEntity(
                            id = r["id"]?.ifBlank { null } ?: "inv-${UUID.randomUUID()}",
                            manufacturer = r["manufacturer"]?.ifBlank { "Custom" } ?: "Custom",
                            model = model,
                            dcInputVoltageTier = tier,
                            continuousWatts = contW,
                            continuousVA = r["continuousva"]?.toDoubleOrNull() ?: contW,
                            surgeWatts = r["surgewatts"]?.toDoubleOrNull() ?: (contW * 2.0),
                            efficiency = r["efficiency"]?.toDoubleOrNull()?.coerceIn(0.50, 0.99) ?: 0.91,
                            idleDrawWatts = r["idledrawwatts"]?.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 15.0,
                            weightKg = r["weightkg"]?.toDoubleOrNull(),
                            unitCost = r["unitcost"]?.toDoubleOrNull()
                        )
                    )
                }
                ImportPreviewResult("CSV", "Inverters CSV", inverters = list, issues = issues)
            }

            EquipmentCatalogType.CONTROLLERS -> {
                val list = mutableListOf<ChargeControllerEntity>()
                for (i in 1 until lines.size) {
                    val r = mapRow(parseCsvRow(lines[i]))
                    val model = r["model"].orEmpty()
                    val voc = r["maxpvvoc"]?.toDoubleOrNull()
                    val amps = r["maxchargeamps"]?.toDoubleOrNull()
                    if (model.isBlank() || voc == null || voc <= 0.0 || amps == null || amps <= 0.0) {
                        issues.add(ImportRowIssue(i + 1, "Row ${i + 1}: `model`, `maxPvVoc > 0`, `maxChargeAmps > 0` required"))
                        continue
                    }
                    val ccType = runCatching { ControllerType.valueOf(r["type"].orEmpty().uppercase(Locale.US)) }
                        .getOrDefault(ControllerType.MPPT)
                    list.add(
                        ChargeControllerEntity(
                            id = r["id"]?.ifBlank { null } ?: "cc-${UUID.randomUUID()}",
                            manufacturer = r["manufacturer"]?.ifBlank { "Custom" } ?: "Custom",
                            model = model,
                            type = ccType.name,
                            maxPvVoc = voc,
                            maxChargeAmps = amps,
                            supportedVoltageTiersCsv = r["supportedvoltagetiers"]?.replace(";", ",")?.ifBlank { "12,24,48" } ?: "12,24,48",
                            efficiency = r["efficiency"]?.toDoubleOrNull()?.coerceIn(0.50, 0.99) ?: ccType.defaultEfficiency,
                            unitCost = r["unitcost"]?.toDoubleOrNull()
                        )
                    )
                }
                ImportPreviewResult("CSV", "Controllers CSV", controllers = list, issues = issues)
            }
        }
    }

    fun sampleCsvTemplate(type: EquipmentCatalogType): String = when (type) {
        EquipmentCatalogType.APPLIANCES -> """
            name,category,powerType,watts,surgeWatts,hoursPerDay,dutyCyclePct
            12V 65L Compressor Fridge,Refrigeration,DC,55,110,24,35
            Induction Cooktop (Single),Cooking,AC,1400,1400,0.75,100
            LED Cabin Lights,Lighting,DC,18,18,5,100
            Deep Well Pump 0.5HP,Pumps/Tools,AC,750,2200,0.5,100
        """.trimIndent()
        EquipmentCatalogType.PANELS -> """
            manufacturer,model,ratedWatts,vmp,imp,voc,isc,vocTempCoeffPctPerC,weightKg,unitCost
            Generic Solar,400W Bifacial Mono,400,31.1,12.86,37.2,13.79,-0.27,21.5,185
            Generic Solar,200W Compact Mono,200,19.4,10.31,23.4,11.05,-0.29,11.8,139
        """.trimIndent()
        EquipmentCatalogType.BATTERIES -> """
            manufacturer,model,chemistry,nominalVoltage,voltageTier,capacityAh,recommendedMaxDoD,roundTripEfficiency,maxContinuousDischargeA,weightKg,unitCost
            Generic LFP,12.8V 100Ah Heated LiFePO4,LIFEPO4,12.8,12,100,0.80,0.95,100,11.2,299
            Generic LFP,51.2V 100Ah Server Rack,LIFEPO4,51.2,48,100,0.85,0.96,100,44.0,1150
        """.trimIndent()
        EquipmentCatalogType.INVERTERS -> """
            manufacturer,model,dcInputVoltageTier,continuousWatts,continuousVA,surgeWatts,efficiency,idleDrawWatts,weightKg,unitCost
            Generic Power,24V 3000W Pure Sine,24,3000,3200,6000,0.92,18,18.0,780
        """.trimIndent()
        EquipmentCatalogType.CONTROLLERS -> """
            manufacturer,model,type,maxPvVoc,maxChargeAmps,supportedVoltageTiers,efficiency,unitCost
            Generic MPPT,Smart MPPT 150V/60A,MPPT,150,60,"12,24,48",0.97,260
        """.trimIndent()
    }

    private fun parseCsvRow(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        result.add(current.toString())
        return result
    }

    private fun normalizePowerType(raw: String): String =
        if (raw.trim().equals("AC", ignoreCase = true)) PowerType.AC.name else PowerType.DC.name

    private fun normalizeCategory(raw: String): String {
        val cleaned = raw.trim().lowercase(Locale.US)
        return when {
            cleaned.contains("refrig") || cleaned.contains("fridge") -> LoadCategory.REFRIGERATION.name
            cleaned.contains("light") -> LoadCategory.LIGHTING.name
            cleaned.contains("comput") || cleaned.contains("elec") -> LoadCategory.COMPUTING.name
            cleaned.contains("cook") || cleaned.contains("kitchen") -> LoadCategory.COOKING.name
            cleaned.contains("clim") || cleaned.contains("heat") || cleaned.contains("hvac") -> LoadCategory.CLIMATE.name
            cleaned.contains("pump") || cleaned.contains("tool") -> LoadCategory.PUMPS_TOOLS.name
            else -> runCatching { LoadCategory.valueOf(raw.trim().uppercase(Locale.US)).name }.getOrDefault(LoadCategory.OTHER.name)
        }
    }

    private fun normalizeChemistry(raw: String): BatteryChemistry {
        val cleaned = raw.trim().uppercase(Locale.US)
        return when {
            cleaned.contains("LFP") || cleaned.contains("LIFEPO4") || cleaned.contains("LITH") -> BatteryChemistry.LIFEPO4
            cleaned.contains("AGM") || cleaned.contains("GEL") -> BatteryChemistry.AGM_GEL
            cleaned.contains("FLA") || cleaned.contains("FLOOD") -> BatteryChemistry.FLOODED_LEAD_ACID
            else -> runCatching { BatteryChemistry.valueOf(cleaned) }.getOrDefault(BatteryChemistry.CUSTOM)
        }
    }

    private fun JSONObject.optNullableDouble(key: String): Double? =
        if (has(key) && !isNull(key)) optDouble(key).takeIf { it.isFinite() } else null

    private fun JSONObject.optNullableString(key: String): String? =
        if (has(key) && !isNull(key)) optString(key).takeIf { it.isNotBlank() } else null
}
