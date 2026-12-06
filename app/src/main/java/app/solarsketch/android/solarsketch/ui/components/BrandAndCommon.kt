package app.solarsketch.android.solarsketch.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solarsketch.android.R
import app.solarsketch.android.solarsketch.core.FormulaStep
import app.solarsketch.android.ui.theme.ForestDark
import app.solarsketch.android.ui.theme.ForestPrimary
import app.solarsketch.android.ui.theme.JetBrainsMonoFamily
import app.solarsketch.android.ui.theme.SolarAmber
import app.solarsketch.android.ui.theme.SolarAmberContainer
import app.solarsketch.android.ui.theme.SolarAmberDark
import app.solarsketch.android.ui.theme.TabularNumeralStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom vector Canvas brand mark matching the SolarSketch mockup:
 * rising golden sun behind pine mountain peak integrated with solar grid lines.
 */
@Composable
fun SolarSketchLogoMark(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Warm golden sun & rays
        val sunCenter = Offset(w * 0.36f, h * 0.44f)
        val sunRadius = w * 0.19f
        drawCircle(color = SolarAmber, radius = sunRadius, center = sunCenter)
        val rayAngles = listOf(-155.0, -125.0, -95.0, -65.0, -35.0)
        rayAngles.forEach { deg ->
            val rad = deg * PI / 180.0
            val start = Offset(
                (sunCenter.x + cos(rad) * (sunRadius * 1.25f)).toFloat(),
                (sunCenter.y + sin(rad) * (sunRadius * 1.25f)).toFloat()
            )
            val end = Offset(
                (sunCenter.x + cos(rad) * (sunRadius * 1.72f)).toFloat(),
                (sunCenter.y + sin(rad) * (sunRadius * 1.72f)).toFloat()
            )
            drawLine(SolarAmber, start, end, strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        }

        // Mountain silhouette
        val mountain = Path().apply {
            moveTo(w * 0.06f, h * 0.86f)
            lineTo(w * 0.44f, h * 0.34f)
            lineTo(w * 0.64f, h * 0.60f)
            lineTo(w * 0.74f, h * 0.48f)
            lineTo(w * 0.94f, h * 0.86f)
            close()
        }
        drawPath(mountain, color = ForestDark)

        // Subtle solar grid accent lines on right slope
        val gridStroke = w * 0.035f
        drawLine(
            color = Color(0xFFE2EFE3),
            start = Offset(w * 0.42f, h * 0.62f),
            end = Offset(w * 0.82f, h * 0.62f),
            strokeWidth = gridStroke
        )
        drawLine(
            color = Color(0xFFE2EFE3),
            start = Offset(w * 0.32f, h * 0.75f),
            end = Offset(w * 0.88f, h * 0.75f),
            strokeWidth = gridStroke
        )
        drawLine(
            color = Color(0xFFE2EFE3),
            start = Offset(w * 0.54f, h * 0.50f),
            end = Offset(w * 0.48f, h * 0.86f),
            strokeWidth = gridStroke
        )
        drawLine(
            color = Color(0xFFE2EFE3),
            start = Offset(w * 0.68f, h * 0.54f),
            end = Offset(w * 0.70f, h * 0.86f),
            strokeWidth = gridStroke
        )
    }
}

/**
 * Crisp green OFFLINE pill badge shown in the top bar (PRD & Mockup #1).
 */
@Composable
fun OfflinePillBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.testTag("offline_pill_badge"),
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = stringResource(R.string.offline_badge),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = "100% Offline mode",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

/**
 * Persistent preliminary engineering notice banner (SAF-02).
 */
@Composable
fun PreliminaryDisclaimerBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("preliminary_disclaimer_banner"),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Engineering safety notice",
                tint = SolarAmberDark,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.preliminary_disclaimer_short),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

/**
 * Mandatory first-run safety acknowledgment modal (SAF-01).
 */
@Composable
fun FirstRunSafetyDialog(onAcknowledge: () -> Unit) {
    AlertDialog(
        onDismissRequest = { /* Mandatory explicit acknowledgment */ },
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Safety Warning",
                tint = SolarAmberDark,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Preliminary Planning Tool",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "SolarSketch is an offline preliminary sizing and estimation tool for off-grid solar systems — it is NOT certified electrical engineering software or advice.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Improperly configured battery and PV systems can cause fire, arc-flash, or shock hazards. Always verify wire ampacity, overcurrent protection (fuses/breakers), disconnects, grounding, and code compliance (NEC, IEC, ABYC, local codes) with a qualified professional before installation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAcknowledge,
                modifier = Modifier.testTag("safety_acknowledge_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("I Understand — Continue")
            }
        }
    )
}

/**
 * Interactive `f(x)` Glass-Box Formula Inspector Bottom Sheet (PRD FR-08 & Mockup #6).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormulaInspectorBottomSheet(
    step: FormulaStep,
    onDismiss: () -> Unit,
    onNavigateToTab: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("formula_inspector_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "Formula",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp).size(22.dp)
                        )
                    }
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("formula_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close formula inspector")
                }
            }

            // Plain English Definition
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "What it means:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = step.plainDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Symbolic Equation Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Text(
                    text = step.symbolicFormula,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                )
            }

            // Live Substituted Values
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "With your values:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = step.substitutedExpression,
                    style = TabularNumeralStyle.copy(fontSize = 13.sp, lineHeight = 19.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Highlighted Result Pill (matches Mockup #6 sage highlight bar)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "≈ ${step.formattedResult}",
                        style = TabularNumeralStyle.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (!step.secondaryResult.isNullOrBlank()) {
                        Text(
                            text = step.secondaryResult,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // Clickable Linked Parameter Chips
            if (step.inputsUsed.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    step.inputsUsed.forEach { input ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onNavigateToTab(input.targetTab) }
                        ) {
                            Text(
                                text = "${input.symbol}: ${input.formattedValue}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Engine Reference ID
            Text(
                text = "Engine Ref: ${step.engineRef}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Safety Banner Footer
            PreliminaryDisclaimerBanner()
        }
    }
}

/**
 * Clickable `f(x)` Glass-Box formula trigger row matching Mockup #3.
 */
@Composable
fun FormulaTriggerCard(
    label: String = "Assumptions & Formula",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("formula_trigger_card"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "f(x)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Inspect →",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Vector Battery Bank `Ns × Np` visual illustration matching Mockup #3.
 */
@Composable
fun BatteryCellRowGraphic(
    count: Int,
    modifier: Modifier = Modifier
) {
    val visibleCount = count.coerceIn(1, 6)
    val cellColor = ForestDark
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(visibleCount) {
            Canvas(modifier = Modifier.size(width = 40.dp, height = 52.dp)) {
                val w = size.width
                val h = size.height
                // Terminal posts
                drawRoundRect(
                    color = cellColor,
                    topLeft = Offset(w * 0.18f, 0f),
                    size = Size(w * 0.22f, h * 0.12f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawRoundRect(
                    color = cellColor,
                    topLeft = Offset(w * 0.60f, 0f),
                    size = Size(w * 0.22f, h * 0.12f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                // Battery body
                drawRoundRect(
                    color = cellColor,
                    topLeft = Offset(0f, h * 0.12f),
                    size = Size(w, h * 0.88f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Plus symbol
                val cx = w * 0.5f
                val cy = h * 0.44f
                val arm = w * 0.14f
                drawLine(Color.White, Offset(cx - arm, cy), Offset(cx + arm, cy), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(cx, cy - arm), Offset(cx, cy + arm), strokeWidth = 4f, cap = StrokeCap.Round)
            }
        }
        if (count > 6) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "+${count - 6}",
                    style = TabularNumeralStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * Crisp tilted photovoltaic solar panel array Canvas graphic matching Mockup #4.
 */
@Composable
fun SolarPanelArrayGraphic(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Perspective trapezoid frame
        val topLeft = Offset(w * 0.14f, h * 0.08f)
        val topRight = Offset(w * 0.90f, h * 0.08f)
        val botRight = Offset(w * 0.96f, h * 0.78f)
        val botLeft = Offset(w * 0.04f, h * 0.78f)

        // Rear support legs
        drawLine(Color(0xFF8C97A4), Offset(w * 0.24f, h * 0.78f), Offset(w * 0.24f, h * 0.96f), strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(Color(0xFF8C97A4), Offset(w * 0.78f, h * 0.78f), Offset(w * 0.78f, h * 0.96f), strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(Color(0xFF6B7785), Offset(w * 0.24f, h * 0.88f), Offset(w * 0.78f, h * 0.88f), strokeWidth = 4f)

        val panelPath = Path().apply {
            moveTo(topLeft.x, topLeft.y)
            lineTo(topRight.x, topRight.y)
            lineTo(botRight.x, botRight.y)
            lineTo(botLeft.x, botLeft.y)
            close()
        }
        // Deep PV blue fill
        drawPath(panelPath, color = Color(0xFF1D4F8A))

        // Silver aluminum frame
        drawPath(panelPath, color = Color(0xFFD5DCE3), style = Stroke(width = 6f))

        // Internal cell grid (4 rows x 6 cols with perspective interpolation)
        val gridColor = Color(0xFF9AC0E8)
        for (r in 1..3) {
            val t = r / 4f
            val lx = topLeft.x + (botLeft.x - topLeft.x) * t
            val ly = topLeft.y + (botLeft.y - topLeft.y) * t
            val rx = topRight.x + (botRight.x - topRight.x) * t
            val ry = topRight.y + (botRight.y - topRight.y) * t
            drawLine(gridColor, Offset(lx, ly), Offset(rx, ry), strokeWidth = 2.2f)
        }
        for (c in 1..5) {
            val t = c / 6f
            val tx = topLeft.x + (topRight.x - topLeft.x) * t
            val ty = topLeft.y + (topRight.y - topLeft.y) * t
            val bx = botLeft.x + (botRight.x - botLeft.x) * t
            val by = botLeft.y + (botRight.y - botLeft.y) * t
            drawLine(gridColor, Offset(tx, ty), Offset(bx, by), strokeWidth = 2.2f)
        }
    }
}
