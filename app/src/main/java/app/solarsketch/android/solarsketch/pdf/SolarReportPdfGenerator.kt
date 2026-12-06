package app.solarsketch.android.solarsketch.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.res.ResourcesCompat
import app.solarsketch.android.R
import app.solarsketch.android.solarsketch.core.CalculationReport
import app.solarsketch.android.solarsketch.core.SolarSketchEngine
import app.solarsketch.android.solarsketch.data.AppSettings
import app.solarsketch.android.solarsketch.data.ProjectWithDetails
import app.solarsketch.android.solarsketch.data.TemperatureUnit
import app.solarsketch.android.solarsketch.data.WeightUnit
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pure offline multi-page vector PDF Engineering Report Generator using android.graphics.pdf.PdfDocument.
 *
 * Implements PRD FR-10, SAF-03 (mandatory Page 1 disclaimer + every-page footer), dynamic pagination
 * for 50+ appliances, symbolic+substituted formula parity from [CalculationReport], and Appendix A checklist.
 */
object SolarReportPdfGenerator {

    private const val LEGAL_DISCLAIMER =
        "PRELIMINARY PLANNING ESTIMATE ONLY — NOT CERTIFIED ELECTRICAL ENGINEERING ADVICE. " +
            "Calculations are based solely on user-provided assumptions and simplified off-grid models. " +
            "Final system design, conductor sizing, overcurrent protection (fuses/breakers), disconnects, " +
            "grounding, and installation must be verified against applicable electrical standards " +
            "(e.g., NEC, IEC, ABYC, and local regulations) by a qualified professional."

    private const val FOOTER_NOTE =
        "Preliminary Planning Estimate Only — Not Certified Electrical Engineering Advice. Verify per NEC/IEC/ABYC & local codes."

    private val ELECTRICIAN_CHECKLIST = listOf(
        "Verify Peak Sun Hours (PSH) and site shading (trees, roof vents, tilt angle) for worst-case operating month.",
        "Confirm nameplate wattage and locked-rotor/startup surge current on actual appliances.",
        "Verify array cold-weather open-circuit voltage (Voc,cold) remains strictly below charge controller maximum input voltage.",
        "Verify battery BMS maximum continuous discharge current meets peak inverter + DC load current at low-voltage cutoff.",
        "Have a qualified electrical professional verify wire gauges, insulation temperature ratings, fuses/circuit breakers (AIC rating for lithium banks), disconnects, and grounding per applicable codes."
    )

    fun generateReportPdf(
        context: Context,
        projectDetails: ProjectWithDetails,
        report: CalculationReport,
        settings: AppSettings,
        outputFile: File
    ): File {
        val paper = settings.pdfPaperSize
        val pageW = paper.widthPt
        val pageH = paper.heightPt
        val margin = 36f
        val contentW = pageW - margin * 2

        val bodyTypeface = runCatching { ResourcesCompat.getFont(context, R.font.inter) }.getOrNull()
            ?: Typeface.SANS_SERIF
        val monoTypeface = runCatching { ResourcesCompat.getFont(context, R.font.jetbrains_mono) }.getOrNull()
            ?: Typeface.MONOSPACE

        val forestGreen = Color.rgb(27, 94, 58)
        val softSage = Color.rgb(226, 239, 227)
        val parchment = Color.rgb(248, 245, 238)
        val amberBg = Color.rgb(253, 240, 213)
        val amberStroke = Color.rgb(214, 138, 26)
        val darkInk = Color.rgb(24, 34, 28)
        val mutedInk = Color.rgb(92, 104, 96)
        val ruleGray = Color.rgb(212, 218, 213)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(bodyTypeface, Typeface.BOLD)
            textSize = 19f
            color = forestGreen
        }
        val h2Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(bodyTypeface, Typeface.BOLD)
            textSize = 12.5f
            color = forestGreen
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bodyTypeface
            textSize = 9.5f
            color = darkInk
        }
        val bodyBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(bodyTypeface, Typeface.BOLD)
            textSize = 9.5f
            color = darkInk
        }
        val smallMutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bodyTypeface
            textSize = 8f
            color = mutedInk
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoTypeface
            textSize = 8.5f
            color = darkInk
        }
        val monoBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(monoTypeface, Typeface.BOLD)
            textSize = 9f
            color = darkInk
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
            color = ruleGray
        }

        val doc = PdfDocument()
        try {
        var pageNum = 0
        var currentPage: PdfDocument.Page? = null
        var canvas: Canvas? = null
        var y = 0f

        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

        fun finishCurrentPage() {
            val c = canvas ?: return
            val p = currentPage ?: return
            // Persistent safety footer on every page (SAF-03)
            strokePaint.color = ruleGray
            c.drawLine(margin, pageH - 34f, pageW - margin, pageH - 34f, strokePaint)
            c.drawText(FOOTER_NOTE, margin, pageH - 21f, smallMutedPaint)
            val pageLabel = "Page $pageNum · ${report.engineVersion}"
            val labelW = smallMutedPaint.measureText(pageLabel)
            c.drawText(pageLabel, pageW - margin - labelW, pageH - 21f, smallMutedPaint)
            doc.finishPage(p)
            currentPage = null
            canvas = null
        }

        fun startNewPage(sectionHeader: String? = null) {
            finishCurrentPage()
            pageNum++
            val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create()
            val page = doc.startPage(pageInfo)
            currentPage = page
            canvas = page.canvas
            y = margin

            if (sectionHeader != null) {
                val c = page.canvas
                fillPaint.color = forestGreen
                c.drawRoundRect(RectF(margin, y, pageW - margin, y + 22f), 4f, 4f, fillPaint)
                val headerTextPaint = Paint(bodyBoldPaint).apply {
                    color = Color.WHITE
                    textSize = 10f
                }
                c.drawText("${projectDetails.project.name}  —  $sectionHeader", margin + 8f, y + 14.5f, headerTextPaint)
                y += 32f
            }
        }

        fun requireCanvas(): Canvas = canvas ?: run { startNewPage(); checkNotNull(canvas) }

        fun ensureSpace(neededHeight: Float, sectionHeader: String) {
            if (y + neededHeight > pageH - 48f) {
                startNewPage(sectionHeader)
            }
        }

        fun drawWrappedText(
            c: Canvas,
            text: String,
            x: Float,
            startY: Float,
            maxW: Float,
            paint: Paint,
            lineHeight: Float
        ): Float {
            var cursorY = startY
            val words = text.split(" ")
            val line = StringBuilder()
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > maxW && line.isNotEmpty()) {
                    c.drawText(line.toString(), x, cursorY, paint)
                    cursorY += lineHeight
                    line.clear()
                    line.append(word)
                } else {
                    line.clear()
                    line.append(candidate)
                }
            }
            if (line.isNotEmpty()) {
                c.drawText(line.toString(), x, cursorY, paint)
                cursorY += lineHeight
            }
            return cursorY
        }

        // =====================================================================
        // PAGE 1 — Executive Summary & Safety Disclaimer
        // =====================================================================
        startNewPage(sectionHeader = null)
        run {
            val c = requireCanvas()
            // Top Brand Header Banner
            fillPaint.color = forestGreen
            c.drawRoundRect(RectF(margin, y, pageW - margin, y + 54f), 8f, 8f, fillPaint)
            val whiteTitle = Paint(titlePaint).apply { color = Color.WHITE }
            val whiteSub = Paint(bodyPaint).apply { color = Color.rgb(218, 238, 224); textSize = 9f }
            c.drawText("SolarSketch Engineering Summary", margin + 14f, y + 24f, whiteTitle)
            c.drawText(
                "Project: ${projectDetails.project.name} (${projectDetails.project.category})  |  Generated: $dateStr  |  Engine: ${report.engineVersion}",
                margin + 14f,
                y + 42f,
                whiteSub
            )
            y += 66f

            // Mandatory Prominent Legal Disclaimer Box (SAF-03)
            val discStartY = y
            fillPaint.color = amberBg
            val discHeight = 72f
            c.drawRoundRect(RectF(margin, discStartY, pageW - margin, discStartY + discHeight), 6f, 6f, fillPaint)
            strokePaint.color = amberStroke
            c.drawRoundRect(RectF(margin, discStartY, pageW - margin, discStartY + discHeight), 6f, 6f, strokePaint)
            val discTitlePaint = Paint(bodyBoldPaint).apply { color = Color.rgb(140, 82, 0); textSize = 9f }
            c.drawText("IMPORTANT SAFETY & ENGINEERING NOTICE", margin + 10f, discStartY + 14f, discTitlePaint)
            val discBodyPaint = Paint(bodyPaint).apply { color = Color.rgb(92, 56, 4); textSize = 8f }
            drawWrappedText(c, LEGAL_DISCLAIMER, margin + 10f, discStartY + 26f, contentW - 20f, discBodyPaint, 10.5f)
            y += discHeight + 16f

            // Key System KPI Dashboard Grid
            c.drawText("1. System KPI Dashboard", margin, y, h2Paint)
            y += 10f

            val kpis = listOf(
                Triple("Daily Battery Energy", "${SolarSketchEngine.fmt2(report.loads.totalDailyKwh)} kWh/day", "${SolarSketchEngine.fmt0(report.loads.totalDailyWh)} Wh/day (${SolarSketchEngine.fmt0(report.loads.totalDailyAh)} Ah)"),
                Triple("Active Bus Voltage", "${report.activeVoltageTier}V System", "Nominal ${SolarSketchEngine.fmtV(report.nominalVoltage)} · ${projectDetails.assumptions?.batteryChemistry ?: "LIFEPO4"}"),
                Triple("Battery Bank (Gross)", "${SolarSketchEngine.fmt0(report.battery.grossWh)} Wh", "${SolarSketchEngine.fmt0(report.battery.requiredAh)} Ah · ${report.battery.seriesCount}S × ${report.battery.parallelCount}P"),
                Triple("Solar PV Array", "${SolarSketchEngine.fmt0(report.solar.actualArrayWatts.coerceAtLeast(report.solar.minArrayWatts))} W", "Min ${SolarSketchEngine.fmt0(report.solar.minArrayWatts)} W · CC ≥ ${SolarSketchEngine.fmt0(report.solar.minControllerAmps)} A"),
                Triple("Inverter Continuous", if (report.inverter.enabled) "${SolarSketchEngine.fmt0(report.inverter.recommendedContinuousWatts)} W" else "DC-Only", if (report.inverter.enabled) "${SolarSketchEngine.fmt0(report.inverter.recommendedContinuousVA)} VA · Surge ${SolarSketchEngine.fmt0(report.inverter.recommendedSurgeWatts)} W" else "Inverter disabled"),
                Triple("Daily Energy Balance", "${SolarSketchEngine.fmt2(report.solar.estimatedDailyHarvestWh / 1000.0)} kWh/d", "Delta: ${if (report.solar.dailySurplusOrDeficitWh >= 0) "+" else ""}${SolarSketchEngine.fmt0(report.solar.dailySurplusOrDeficitWh)} Wh/d")
            )

            val cardGap = 10f
            val cardW = (contentW - cardGap) / 2f
            val cardH = 56f
            kpis.forEachIndexed { idx, (label, bigVal, sub) ->
                val col = idx % 2
                val row = idx / 2
                val cx = margin + col * (cardW + cardGap)
                val cy = y + row * (cardH + 8f)
                fillPaint.color = if (idx < 2) softSage else parchment
                c.drawRoundRect(RectF(cx, cy, cx + cardW, cy + cardH), 6f, 6f, fillPaint)
                strokePaint.color = ruleGray
                c.drawRoundRect(RectF(cx, cy, cx + cardW, cy + cardH), 6f, 6f, strokePaint)
                c.drawText(label, cx + 10f, cy + 15f, smallMutedPaint)
                val valPaint = Paint(monoBoldPaint).apply { textSize = 13.5f; color = forestGreen }
                c.drawText(bigVal, cx + 10f, cy + 33f, valPaint)
                c.drawText(sub, cx + 10f, cy + 47f, smallMutedPaint)
            }
            y += 3 * (cardH + 8f) + 14f

            // Design Notes
            c.drawText("2. Engineering & Site Notes", margin, y, h2Paint)
            y += 10f
            val notes = projectDetails.project.notes.ifBlank { "No project notes recorded." }
            fillPaint.color = parchment
            c.drawRoundRect(RectF(margin, y, pageW - margin, y + 66f), 6f, 6f, fillPaint)
            strokePaint.color = ruleGray
            c.drawRoundRect(RectF(margin, y, pageW - margin, y + 66f), 6f, 6f, strokePaint)
            drawWrappedText(c, notes, margin + 10f, y + 16f, contentW - 20f, bodyPaint, 12f)
            y += 80f

            // Energy Composition Summary
            c.drawText("3. Daily Energy Breakdown", margin, y, h2Paint)
            y += 12f
            val rows = listOf(
                "Raw DC Appliances" to "${SolarSketchEngine.fmt0(report.loads.rawDcWh)} Wh/day (${SolarSketchEngine.fmt1(report.loads.dcPercent)}%)",
                "Raw AC Appliances" to "${SolarSketchEngine.fmt0(report.loads.rawAcWh)} Wh/day (${SolarSketchEngine.fmt1(report.loads.acPercent)}%)",
                "AC Inverter Conversion Losses" to "${SolarSketchEngine.fmt0(report.loads.acConversionLossWh)} Wh/day",
                "Inverter Idle / Standby Draw" to "${SolarSketchEngine.fmt0(report.loads.inverterIdleWh)} Wh/day",
                "DC Wiring & Step-Down Losses" to "${SolarSketchEngine.fmt0(report.loads.dcLossWh)} Wh/day",
                "Total Daily Battery Demand" to "${SolarSketchEngine.fmt0(report.loads.totalDailyWh)} Wh/day (${SolarSketchEngine.fmt2(report.loads.totalDailyKwh)} kWh/day)"
            )
            rows.forEachIndexed { idx, (k, v) ->
                val isLast = idx == rows.lastIndex
                if (isLast) {
                    fillPaint.color = softSage
                    c.drawRect(margin, y - 10f, pageW - margin, y + 6f, fillPaint)
                }
                c.drawText(k, margin + 6f, y, if (isLast) bodyBoldPaint else bodyPaint)
                val p = if (isLast) monoBoldPaint else monoPaint
                c.drawText(v, pageW - margin - p.measureText(v) - 6f, y, p)
                y += 16f
            }
        }

        // =====================================================================
        // PAGE 2+ — Load Audit Schedule (Dynamic pagination for 50+ loads)
        // =====================================================================
        fun drawLoadTableHeader() {
            val c = requireCanvas()
            fillPaint.color = softSage
            c.drawRect(margin, y, pageW - margin, y + 18f, fillPaint)
            val cols = listOf(
                margin + 4f to "Appliance",
                margin + 178f to "Type",
                margin + 216f to "Qty",
                margin + 246f to "Run W",
                margin + 298f to "Surge W",
                margin + 356f to "Hrs/d",
                margin + 400f to "Duty",
                margin + 448f to "Wh/day"
            )
            cols.forEach { (xPos, label) -> c.drawText(label, xPos, y + 12.5f, bodyBoldPaint) }
            y += 22f
        }

        startNewPage("Load Audit & Appliance Schedule")
        drawLoadTableHeader()

        val sortedLoads = projectDetails.appliances.sortedBy { it.sortOrder }
        if (sortedLoads.isEmpty()) {
            requireCanvas().drawText("No appliances configured in this project.", margin + 6f, y + 8f, bodyPaint)
            y += 22f
        } else {
            sortedLoads.forEachIndexed { idx, load ->
                if (y + 18f > pageH - 52f) {
                    startNewPage("Load Audit & Appliance Schedule (cont.)")
                    drawLoadTableHeader()
                }
                val c = requireCanvas()
                if (idx % 2 == 1) {
                    fillPaint.color = parchment
                    c.drawRect(margin, y - 10f, pageW - margin, y + 5f, fillPaint)
                }
                val rowPaint = if (load.isEnabled) bodyPaint else smallMutedPaint
                val rowMono = if (load.isEnabled) monoPaint else smallMutedPaint
                val nameTrim = if (load.name.length > 28) load.name.take(26) + "…" else load.name
                val disabledTag = if (load.isEnabled) "" else " [OFF]"
                c.drawText("$nameTrim$disabledTag", margin + 4f, y, rowPaint)
                c.drawText(load.powerType, margin + 178f, y, rowMono)
                c.drawText("${load.quantity}", margin + 216f, y, rowMono)
                c.drawText(SolarSketchEngine.fmt0(load.watts), margin + 246f, y, rowMono)
                c.drawText(SolarSketchEngine.fmt0(load.surgeWatts), margin + 298f, y, rowMono)
                c.drawText(SolarSketchEngine.fmt1(load.hoursPerDay), margin + 356f, y, rowMono)
                c.drawText("${(load.dutyCycle * 100).toInt()}%", margin + 400f, y, rowMono)
                c.drawText(SolarSketchEngine.fmt0(load.toDomain().dailyWhRaw), margin + 448f, y, rowMono)
                y += 15f
            }
        }

        ensureSpace(50f, "Load Audit & Appliance Schedule")
        y += 8f
        requireCanvas().drawLine(margin, y, pageW - margin, y, strokePaint)
        y += 14f
        requireCanvas().drawText(
            "Subtotal Raw Loads: DC ${SolarSketchEngine.fmt0(report.loads.rawDcWh)} Wh + AC ${SolarSketchEngine.fmt0(report.loads.rawAcWh)} Wh  |  " +
                "Total with Losses & Idle: ${SolarSketchEngine.fmt0(report.loads.totalDailyWh)} Wh/day",
            margin + 4f,
            y,
            bodyBoldPaint
        )

        // =====================================================================
        // PAGE 3 — System Sizing Assumptions & Auditable Formulas
        // =====================================================================
        startNewPage("System Sizing Assumptions & Glass-Box Formulas")
        val a = projectDetails.assumptions?.toDomain(projectDetails.project.activeVoltageTier)
        if (a != null) {
            val c = requireCanvas()
            c.drawText("Active Engineering Parameters", margin, y, h2Paint)
            y += 12f
            val tempDisplay = if (settings.temperatureUnit == TemperatureUnit.FAHRENHEIT) {
                "${SolarSketchEngine.fmt0(a.minAmbientTempC * 9.0 / 5.0 + 32.0)} °F"
            } else {
                "${SolarSketchEngine.fmt0(a.minAmbientTempC)} °C"
            }
            val paramPairs = listOf(
                "Peak Sun Hours (PSH)" to "${SolarSketchEngine.fmt1(a.peakSunHours)} h/day",
                "Days of Autonomy" to "${SolarSketchEngine.fmt1(a.daysOfAutonomy)} days",
                "Battery Chemistry / DoD" to "${a.batteryChemistry.displayName} / ${SolarSketchEngine.fmtPct(a.maxDoD)}",
                "Min Temp / Temp Factor" to "$tempDisplay / ${SolarSketchEngine.fmt2(a.tempCapacityFactor)}",
                "Battery Round-Trip Eff." to SolarSketchEngine.fmtPct(a.batteryRoundTripEff),
                "PV Derate / Controller" to "${SolarSketchEngine.fmtPct(a.effectivePvDerate)} / ${a.controllerType.label} (${SolarSketchEngine.fmtPct(a.controllerEff)})",
                "Inverter Eff. / Idle" to if (a.inverterEnabled) "${SolarSketchEngine.fmtPct(a.inverterEff)} / ${SolarSketchEngine.fmt0(a.inverterIdleWatts)}W × ${SolarSketchEngine.fmt1(a.inverterIdleHours)}h" else "Disabled (DC-Only)",
                "Diversity / Headroom / PF" to "${SolarSketchEngine.fmt2(a.diversityFactor)} / ${SolarSketchEngine.fmt2(a.inverterHeadroom)}× / PF ${SolarSketchEngine.fmt2(a.powerFactor)}"
            )
            paramPairs.forEachIndexed { idx, (label, value) ->
                val col = idx % 2
                val row = idx / 2
                val px = margin + col * (contentW / 2f + 6f)
                val py = y + row * 16f
                c.drawText("$label:", px, py, bodyPaint)
                c.drawText(value, px + 128f, py, monoBoldPaint)
            }
            y += ((paramPairs.size + 1) / 2) * 16f + 14f
        }

        requireCanvas().drawText("Auditable Formula Trace (${report.engineVersion})", margin, y, h2Paint)
        y += 12f
        report.formulas.values.forEach { step ->
            ensureSpace(58f, "Glass-Box Formulas (cont.)")
            val c = requireCanvas()
            fillPaint.color = parchment
            c.drawRoundRect(RectF(margin, y, pageW - margin, y + 50f), 5f, 5f, fillPaint)
            strokePaint.color = ruleGray
            c.drawRoundRect(RectF(margin, y, pageW - margin, y + 50f), 5f, 5f, strokePaint)
            c.drawText("${step.title}  →  ${step.formattedResult}", margin + 8f, y + 13f, bodyBoldPaint)
            c.drawText("Formula: ${step.symbolicFormula}", margin + 8f, y + 26f, monoPaint)
            val subText = if (step.substitutedExpression.length > 96) {
                step.substitutedExpression.take(94) + "…"
            } else step.substitutedExpression
            c.drawText("Values:  $subText", margin + 8f, y + 39f, smallMutedPaint)
            y += 56f
        }

        // =====================================================================
        // PAGE 4 — 12V/24V/48V Tradeoff Matrix, Equipment BOM & Electrician Checklist
        // =====================================================================
        startNewPage("12V / 24V / 48V Architecture, Equipment & Verification Checklist")
        run {
            val c = requireCanvas()
            c.drawText("12V / 24V / 48V Voltage Tradeoff Matrix", margin, y, h2Paint)
            y += 12f

            fillPaint.color = softSage
            c.drawRect(margin, y, pageW - margin, y + 18f, fillPaint)
            c.drawText("Tier", margin + 6f, y + 12.5f, bodyBoldPaint)
            c.drawText("Battery Ah", margin + 62f, y + 12.5f, bodyBoldPaint)
            c.drawText("Peak DC (Nom)", margin + 146f, y + 12.5f, bodyBoldPaint)
            c.drawText("Peak DC (LVC)", margin + 236f, y + 12.5f, bodyBoldPaint)
            c.drawText("MPPT Rating", margin + 324f, y + 12.5f, bodyBoldPaint)
            c.drawText("Advisory", margin + 408f, y + 12.5f, bodyBoldPaint)
            y += 22f

            report.voltageComparisons.forEach { tier ->
                val activeMark = if (tier.voltageTier == report.activeVoltageTier) " *" else ""
                c.drawText("${tier.voltageTier}V$activeMark", margin + 6f, y, monoBoldPaint)
                c.drawText("${SolarSketchEngine.fmt0(tier.requiredBatteryAh)} Ah", margin + 62f, y, monoPaint)
                c.drawText("${SolarSketchEngine.fmt0(tier.peakDcCurrentNominalA)} A", margin + 146f, y, monoPaint)
                c.drawText("${SolarSketchEngine.fmt0(tier.peakDcCurrentLvcA)} A", margin + 236f, y, monoPaint)
                c.drawText("${SolarSketchEngine.fmt0(tier.minMpptControllerAmps)} A", margin + 324f, y, monoPaint)
                val advText = if (tier.isRecommended) "${tier.advisory.label} (Favored)" else tier.advisory.label
                c.drawText(advText, margin + 408f, y, bodyPaint)
                y += 16f
            }
            c.drawText("* Active project voltage tier.", margin + 6f, y + 2f, smallMutedPaint)
            y += 18f

            // Selected Equipment Summary & BOM
            c.drawText("Selected Equipment & String Verification", margin, y, h2Paint)
            y += 12f
            val eqLines = listOf(
                "Solar Panel: ${report.solar.selectedPanel?.let { "${it.manufacturer} ${it.model} (${report.solar.effectiveSeriesCount}S × ${report.solar.effectiveParallelCount}P = ${SolarSketchEngine.fmt0(report.solar.actualArrayWatts)}W)" } ?: "Generic sizing (${SolarSketchEngine.fmt0(report.solar.minArrayWatts)}W min)"}",
                "Cold Voc Check: ${report.solar.coldVocVolts?.let { voc -> "${SolarSketchEngine.fmt1(voc)} V vs ${report.solar.controllerVocLimit?.let { "${SolarSketchEngine.fmt0(it)} V limit" } ?: "No controller limit"} (${if (report.solar.coldVocSafe == false) "OVER-VOLTAGE RISK!" else "OK"})" } ?: "Select panel to verify cold Voc"}",
                "Battery Bank: ${report.battery.selectedBattery?.let { "${it.manufacturer} ${it.model} (${report.battery.seriesCount}S × ${report.battery.parallelCount}P = ${report.battery.totalUnits} units, ${SolarSketchEngine.fmt0(report.battery.actualGrossWh)} Wh)" } ?: "Generic (${SolarSketchEngine.fmt0(report.battery.requiredAh)} Ah @ ${report.activeVoltageTier}V)"}",
                "Inverter: ${if (!report.inverter.enabled) "None (DC-only)" else report.inverter.selectedInverter?.let { "${it.manufacturer} ${it.model} (${SolarSketchEngine.fmt0(it.continuousWatts)}W / ${SolarSketchEngine.fmt0(it.surgeWatts)}W surge)" } ?: "Generic (${SolarSketchEngine.fmt0(report.inverter.recommendedContinuousWatts)}W cont / ${SolarSketchEngine.fmt0(report.inverter.recommendedSurgeWatts)}W surge)"}",
                "Charge Controller: ${report.solar.selectedController?.let { "${it.manufacturer} ${it.model} (${it.type.label}, ${SolarSketchEngine.fmt0(it.maxPvVoc)}V / ${SolarSketchEngine.fmt0(it.maxChargeAmps)}A)" } ?: "Generic (${SolarSketchEngine.fmt0(report.solar.minControllerAmps)}A min)"}"
            )
            eqLines.forEach { line ->
                y = drawWrappedText(c, "• $line", margin + 4f, y, contentW - 8f, bodyPaint, 12.5f)
                y += 2f
            }

            if (report.bomRollup.hasAnyCost || report.bomRollup.hasAnyWeight) {
                y += 4f
                val costTxt = report.bomRollup.estimatedTotalCost?.let {
                    "${settings.currencySymbol}${SolarSketchEngine.fmt0(it)}"
                } ?: "—"
                val weightTxt = report.bomRollup.estimatedTotalWeightKg?.let { kg ->
                    if (settings.weightUnit == WeightUnit.LB) {
                        "${SolarSketchEngine.fmt1(kg * 2.20462)} lb"
                    } else "${SolarSketchEngine.fmt1(kg)} kg"
                } ?: "—"
                c.drawText("Estimated User-Entered BOM Rollup:  Cost $costTxt  |  Weight $weightTxt", margin + 4f, y, bodyBoldPaint)
                y += 18f
            } else {
                y += 10f
            }

            // Appendix A — Verification Checklist for Qualified Installer
            ensureSpace(140f, "Qualified Installer Verification Checklist")
            val chkCanvas = requireCanvas()
            chkCanvas.drawText("Appendix A: Minimum Verification Checklist (Qualified Professional Handoff)", margin, y, h2Paint)
            y += 14f
            ELECTRICIAN_CHECKLIST.forEach { item ->
                strokePaint.color = forestGreen
                chkCanvas.drawRect(margin + 4f, y - 8f, margin + 13f, y + 1f, strokePaint)
                y = drawWrappedText(chkCanvas, item, margin + 20f, y, contentW - 24f, bodyPaint, 12f)
                y += 5f
            }
        }

        finishCurrentPage()

        outputFile.parentFile?.mkdirs()
        FileOutputStream(outputFile).use { fos ->
            doc.writeTo(fos)
        }
        return outputFile
        } finally {
            doc.close()
        }
    }
}
