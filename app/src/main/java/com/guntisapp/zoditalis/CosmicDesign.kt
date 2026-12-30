package com.guntisapp.zoditalis

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

internal enum class Atmosphere(val title: String, val glow: Color, val accent: Color) {
    MIDNIGHT("Midnight Gold", Color(0xFF142D59), Color(0xFFFFD289)),
    ECLIPSE("Violet Eclipse", Color(0xFF38225D), Color(0xFFEAC1FF)),
    TIDE("Celestial Tide", Color(0xFF0B3C49), Color(0xFFA8E9DB))
}

internal val LocalAtmosphere = staticCompositionLocalOf { Atmosphere.MIDNIGHT }
internal val Ink = Color(0xFF080D1C)
internal val Frost = Color(0xFFC1CBE0)
internal val Ivory = Color(0xFFF9F2E9)
internal val Glass = Color(0xFF15213A)
private val StarField = Random(23).run { List(132) { Triple(nextFloat(), nextFloat(), nextFloat()) } }

@Composable
internal fun CosmicTheme(atmosphere: Atmosphere, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAtmosphere provides atmosphere) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = atmosphere.accent,
                onPrimary = Ink,
                primaryContainer = atmosphere.glow,
                onPrimaryContainer = Ivory,
                secondary = Frost,
                surface = Glass,
                onSurface = Ivory,
                onSurfaceVariant = Frost,
                background = Ink,
                onBackground = Ivory,
                outline = Color(0xFF7986A1),
                error = Color(0xFFFFB4AC)
            ),
            content = content
        )
    }
}

@Composable
internal fun NightSky(modifier: Modifier = Modifier) {
    val atmosphere = LocalAtmosphere.current
    Canvas(modifier.fillMaxSize().background(Ink)) {
        drawRect(Brush.radialGradient(
            listOf(atmosphere.glow, Ink.copy(alpha = 0f)),
            center = Offset(size.width * .78f, size.height * .18f),
            radius = size.maxDimension * .69f
        ))
        drawRect(Brush.radialGradient(
            listOf(atmosphere.glow.copy(alpha = .46f), Color.Transparent),
            center = Offset(size.width * .13f, size.height * .88f),
            radius = size.maxDimension * .55f
        ))
        StarField.forEachIndexed { index, (x, y, light) ->
            drawCircle(
                color = (if (index % 7 == 0) atmosphere.accent else Frost).copy(alpha = .08f + light * .38f),
                radius = (.45f + light * .9f).dp.toPx(),
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}

@Composable
internal fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val atmosphere = LocalAtmosphere.current
    val shape = RoundedCornerShape(26.dp)
    Box(modifier.fillMaxWidth().clip(shape).background(
        Brush.linearGradient(listOf(Color(0xE2223150), Color(0xE60B1426), atmosphere.glow.copy(alpha = .81f)))
    ).border(BorderStroke(1.dp, Brush.linearGradient(listOf(
        Color.White.copy(alpha = .34f), atmosphere.accent.copy(alpha = .15f), Color.White.copy(alpha = .17f)
    ))), shape)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
internal fun Eyebrow(text: String) {
    Text(text, color = LocalAtmosphere.current.accent, fontSize = 11.sp,
        letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
internal fun SerifTitle(text: String, hero: Boolean = false) {
    Text(text, modifier = Modifier.semantics { heading() }, color = Ivory, style = TextStyle(
        fontFamily = FontFamily.Serif,
        fontSize = if (hero) 37.sp else 26.sp,
        lineHeight = if (hero) 41.sp else 30.sp,
        letterSpacing = if (hero) (-.8).sp else 0.sp
    ))
}

@Composable
internal fun BodyCopy(text: String) {
    Text(text, color = Frost, style = MaterialTheme.typography.bodyMedium)
}
