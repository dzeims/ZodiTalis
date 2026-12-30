package com.guntisapp.zoditalis

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.guntisapp.zoditalis.astronomy.NatalChart
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val ZodiacNames = listOf("Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo", "Libra",
    "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces")
private val ZodiacGlyphs = "♈♉♊♋♌♍♎♏♐♑♒♓"
private val ElementColors = listOf(Color(0xFFFFCB94), Color(0xFFC9DFAD), Color(0xFFF0D5A9), Color(0xFFB6CEFF))

private fun normalized(degrees: Double): Double = ((degrees % 360) + 360) % 360
internal fun zodiacSign(degrees: Double): String = ZodiacNames[(normalized(degrees) / 30).toInt()]
internal fun zodiacPosition(degrees: Double): String {
    val minutes = (normalized(degrees) * 60).toInt() % 1800
    return "${zodiacSign(degrees)} ${minutes / 60}° ${minutes % 60}′"
}

private fun locate(center: Offset, radius: Float, longitude: Double, rotation: Double): Offset {
    val angle = (180.0 + rotation - longitude) * PI / 180
    return center + Offset((cos(angle) * radius).toFloat(), (sin(angle) * radius).toFloat())
}

private data class WheelMarker(val longitude: Double, val name: String, val glyph: String, val lane: Int = 0)

@Composable
internal fun ZodiacWheel(chart: NatalChart? = null) {
    val atmosphere = LocalAtmosphere.current
    val accent = atmosphere.accent
    var rotation by remember(chart) { mutableFloatStateOf(0f) }
    val zero = chart?.ascendant ?: 0.0
    var selected by remember(chart) { mutableStateOf<String?>(null) }
    val markers = remember(chart) {
        val placed = mutableListOf<WheelMarker>()
        chart?.positions?.sortedBy { it.longitude }?.forEach { position ->
            val lane = (0..3).firstOrNull { candidate ->
                placed.none {
                    if (it.lane != candidate) false else {
                        val gap = normalized(it.longitude - position.longitude)
                        min(gap, 360 - gap) < 14
                    }
                }
            } ?: (placed.size % 4)
            placed += WheelMarker(position.longitude, position.name, position.glyph, lane)
        }
        placed.toList()
    }
    val measurer = rememberTextMeasurer(cacheSize = 96)
    val touch = if (chart != null) {
        Modifier.pointerInput(markers, zero) {
            detectTapGestures { point ->
                val origin = Offset(size.width / 2f, size.height / 2f)
                val radius = min(size.width, size.height) / 2f
                val hit = markers.minByOrNull {
                    (point - locate(origin, radius * (.68f - .11f * it.lane), it.longitude, zero + rotation))
                        .getDistanceSquared()
                }
                val distance = hit?.let {
                    (point - locate(origin, radius * (.68f - .11f * it.lane), it.longitude, zero + rotation))
                        .getDistance()
                }
                selected = hit?.name?.takeIf { distance != null && distance <= 24.dp.toPx() }
            }
        }.pointerInput(chart) {
            detectHorizontalDragGestures { change, amount ->
                change.consume()
                rotation = (rotation + (amount / size.width) * 360f) % 360f
            }
        }
    } else Modifier

    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.widthIn(max = 480.dp).fillMaxWidth().aspectRatio(1f)
            .semantics {
                contentDescription = if (chart == null) "Decorative zodiac wheel"
                    else "Natal wheel. Drag horizontally to turn it, or select a planet below."
            }.then(touch)) {
            val radius = size.minDimension / 2
            val turn = zero + rotation
            drawCircle(Brush.radialGradient(listOf(atmosphere.glow.copy(alpha = .73f), Ink.copy(alpha = .7f)),
                center = center, radius = radius), radius * .96f)
            for (ring in listOf(.96f, .92f, .75f, .32f)) {
                drawCircle(accent.copy(alpha = if (ring == .92f || ring == .75f) .44f else .24f),
                    radius * ring, style = Stroke(1.dp.toPx()))
            }
            fun label(text: String, point: Offset, color: Color, fontSize: Int) {
                val layout = measurer.measure(text, style = TextStyle(color = color, fontSize = fontSize.sp))
                drawText(layout, topLeft = point - Offset(layout.size.width / 2f, layout.size.height / 2f))
            }
            for (degree in 0 until 360 step 5) {
                val edge = degree % 30 == 0
                drawLine(accent.copy(alpha = if (edge) .48f else .27f),
                    locate(center, radius * (if (edge) .75f else .893f), degree.toDouble(), turn),
                    locate(center, radius * .92f, degree.toDouble(), turn))
            }
            ZodiacGlyphs.forEachIndexed { index, glyph ->
                label(glyph.toString(), locate(center, radius * .826f, index * 30.0 + 15, turn),
                    ElementColors[index % 4], if (size.minDimension / density < 310) 17 else 22)
            }
            chart?.cusps?.forEachIndexed { index, longitude ->
                val edge = locate(center, radius * .748f, longitude, turn)
                drawLine(Frost.copy(alpha = .33f), locate(center, radius * .32f, longitude, turn), edge)
                val delta = normalized(chart.cusps[(index + 1) % chart.cusps.size] - longitude)
                label("${index + 1}", locate(center, radius * .285f, longitude + delta / 2, turn), Frost, 9)
            }
            if (chart == null) {
                listOf(0.0, 60.0, 120.0).forEach {
                    drawLine(accent.copy(alpha = .24f), locate(center, radius * .62f, it, turn),
                        locate(center, radius * .62f, it + 180, turn))
                }
                label("✧", center, accent, 58)
            } else {
                listOf(chart.ascendant to "AC", chart.midheaven to "MC").forEach { (longitude, code) ->
                    if (longitude != null) {
                        val point = locate(center, radius * .745f, longitude, turn)
                        drawCircle(accent, 3.dp.toPx(), point)
                        label(code, locate(center, radius * .7f, longitude + 5, turn), accent, 9)
                    }
                }
                chart.aspects.forEach { aspect ->
                    val a = markers.firstOrNull { it.name == aspect.first }
                    val b = markers.firstOrNull { it.name == aspect.second }
                    if (a != null && b != null && (selected == null || selected == a.name || selected == b.name)) {
                        val color = if (aspect.name.equals("square", true) || aspect.name.equals("opposition", true))
                            Color(0xFFFF9C9C) else Color(0xFF9ABEFF)
                        drawLine(color.copy(alpha = if (selected == null) .34f else .76f),
                            locate(center, radius * .249f, a.longitude, turn),
                            locate(center, radius * .249f, b.longitude, turn), 1.dp.toPx())
                    }
                }
                markers.forEach { marker ->
                    val active = selected == marker.name
                    val point = locate(center, radius * (.68f - .11f * marker.lane), marker.longitude, turn)
                    val rim = locate(center, radius * .749f, marker.longitude, turn)
                    drawLine(accent.copy(alpha = if (active) .95f else .35f), point, rim)
                    drawCircle(if (active) accent else Glass, (if (active) 12 else 10).dp.toPx(), point)
                    label(marker.glyph, point, if (active) Ink else Ivory, 15)
                }
            }
        }
    }
    if (chart != null) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            BodyCopy("Drag to rotate · tap to inspect")
            TextButton(onClick = { rotation = 0f; selected = null }) { Text("Reset wheel") }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            chart.positions.forEach { marker ->
                FilterChip(selected = selected == marker.name,
                    onClick = { selected = if (selected == marker.name) null else marker.name },
                    label = { Text("${marker.glyph} ${marker.name}") })
            }
        }
        chart.positions.firstOrNull { it.name == selected }?.let {
            BodyCopy("${it.name} · ${zodiacPosition(it.longitude)}${if (it.retrograde) " · Retrograde" else ""}")
        }
    }
}
