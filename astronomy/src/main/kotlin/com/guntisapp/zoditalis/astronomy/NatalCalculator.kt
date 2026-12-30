package com.guntisapp.zoditalis.astronomy

import io.github.cosinekitty.astronomy.Aberration
import io.github.cosinekitty.astronomy.Body
import io.github.cosinekitty.astronomy.Time
import io.github.cosinekitty.astronomy.equatorialToEcliptic
import io.github.cosinekitty.astronomy.geoMoonState
import io.github.cosinekitty.astronomy.geoVector
import io.github.cosinekitty.astronomy.rotationEqjEct
import java.time.Instant
import kotlin.math.abs
import kotlin.math.atan2

enum class HouseSystem(val label: String) {
    PLACIDUS("Placidus"), EQUAL("Equal"), WHOLE_SIGN("Whole Sign")
}

data class NatalChart(
    val positions: List<PlanetPosition>,
    val ascendant: Double?,
    val midheaven: Double?,
    val cusps: List<Double>,
    val aspects: List<Aspect>,
    val houseWarning: String?
)

data class PlanetPosition(
    val name: String,
    val glyph: String,
    val longitude: Double,
    val retrograde: Boolean
)

data class Aspect(
    val first: String,
    val second: String,
    val name: String,
    val orb: Double,
    val interpretation: String
)

internal fun normalize(angle: Double): Double = (angle % 360.0 + 360.0) % 360.0

private fun difference(first: Double, second: Double) = normalize(second - first + 180.0) - 180.0

object NatalCalculator {
    private val bodies = listOf(
        Body.Sun to "☉", Body.Moon to "☽", Body.Mercury to "☿", Body.Venus to "♀",
        Body.Mars to "♂", Body.Jupiter to "♃", Body.Saturn to "♄", Body.Uranus to "♅",
        Body.Neptune to "♆", Body.Pluto to "♇"
    )

    /** Coordinates are degrees north and east. All longitudes are tropical degrees of date. */
    fun calculate(instant: Instant, latitude: Double, longitude: Double, system: HouseSystem): NatalChart {
        require(latitude in -90.0..90.0) { "Latitude must be between −90° and 90°." }
        require(longitude in -180.0..180.0) { "Longitude must be between −180° and 180°." }
        val time = Time((instant.epochSecond - 946728000L + instant.nano / 1e9) / 86400.0)
        val before = time.addDays(-1.0 / 24)
        val after = time.addDays(1.0 / 24)
        fun position(name: String, glyph: String, angle: (Time) -> Double) =
            PlanetPosition(name, glyph, angle(time), difference(angle(before), angle(after)) < 0.0)

        val planets = bodies.map { (body, glyph) ->
            position(body.name, glyph) { t ->
                equatorialToEcliptic(geoVector(body, t, Aberration.Corrected)).elon
            }
        }
        val nodes = listOf(
            position("True North Node", "☊", ::trueNode),
            position("Mean North Node", "☊", ::meanNode)
        ).flatMap { north ->
            val south = north.copy(
                name = north.name.replace("North", "South"),
                glyph = "☋",
                longitude = normalize(north.longitude + 180.0)
            )
            listOf(north, south)
        }
        val houses = houses(time, latitude, longitude, system)
        return NatalChart(
            planets + nodes, houses.ascendant, houses.midheaven, houses.cusps,
            aspects(planets), houses.warning
        )
    }

    private fun trueNode(time: Time): Double {
        // The ascending intersection is k × (r × v) in true ecliptic-of-date axes.
        val state = rotationEqjEct(time).rotate(geoMoonState(time))
        return with(state) {
            normalize(Math.toDegrees(atan2(y * vz - z * vy, x * vz - z * vx)))
        }
    }

    private fun meanNode(time: Time): Double {
        // Meeus, Astronomical Algorithms, ch. 47; add nutation to refer to the true equinox.
        val t = time.tt / 36525.0
        val omega = 125.0445479 + t * (-1934.1362891 + t * (0.0020754 + t * (1.0 / 467441 - t / 60616000)))
        rotationEqjEct(time) // Astronomy Engine computes nutation lazily.
        return normalize(omega + time.nutationPsi() / 3600.0)
    }
}

private enum class MajorAspect(val angle: Int, val limit: Int, val label: String, val reading: String) {
    CONJUNCTION(0, 8, "Conjunction", "These themes combine. Where do they reinforce one another?"),
    SEXTILE(60, 4, "Sextile", "An opportunity to cooperate. What small step could connect these themes?"),
    SQUARE(90, 6, "Square", "Competing priorities invite a choice. Which needs attention first?"),
    TRINE(120, 6, "Trine", "These themes may work together easily. How could you use that ease?"),
    OPPOSITION(180, 8, "Opposition", "Two perspectives call for balance. What would make room for both?")
}

internal fun aspects(planets: List<PlanetPosition>): List<Aspect> = buildList {
    for ((index, first) in planets.withIndex()) {
        for (j in index + 1 until planets.size) {
            val second = planets[j]
            val separation = abs(difference(first.longitude, second.longitude))
            val kind = MajorAspect.entries.find { abs(separation - it.angle) <= it.limit } ?: continue
            add(Aspect(first.name, second.name, kind.label, abs(separation - kind.angle), kind.reading))
        }
    }
}.sortedBy { it.orb }
