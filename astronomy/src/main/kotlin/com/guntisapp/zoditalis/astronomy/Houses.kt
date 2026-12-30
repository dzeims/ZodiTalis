package com.guntisapp.zoditalis.astronomy

import io.github.cosinekitty.astronomy.Time
import io.github.cosinekitty.astronomy.rotationEctEqd
import io.github.cosinekitty.astronomy.siderealTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

internal data class Houses(
    val ascendant: Double?,
    val midheaven: Double?,
    val cusps: List<Double>,
    val warning: String? = null
)

internal fun houses(time: Time, latitude: Double, longitude: Double, system: HouseSystem): Houses {
    if (abs(latitude) == 90.0) {
        return Houses(null, null, emptyList(), "Angles and houses are undefined at the geographic poles.")
    }
    val meridian = Math.toRadians(siderealTime(time) * 15.0 + longitude)
    val phi = Math.toRadians(latitude)
    val tilt = rotationEctEqd(time).rot[1]
    val cosEps = tilt[1]
    val sinEps = tilt[2]

    // Project the meridian onto the ecliptic and intersect the horizon with it.
    fun ecliptic(ra: Double) = normalize(Math.toDegrees(atan2(sin(ra), cosEps * cos(ra))))
    val mc = ecliptic(meridian)
    val x = -sin(meridian) * cosEps - tan(phi) * sinEps
    val y = cos(meridian)
    val east = cosEps + tan(phi) * sinEps * sin(meridian)
    if (abs(east) < 1e-12) {
        return Houses(null, mc, emptyList(), "No unique eastern Ascendant at this latitude and time.")
    }
    val asc = normalize(Math.toDegrees(atan2(y, x)) + if (east < 0) 180.0 else 0.0)
    if (system != HouseSystem.PLACIDUS) {
        val first = if (system == HouseSystem.EQUAL) asc else floor(asc / 30) * 30
        return Houses(asc, mc, List(12) { normalize(first + it * 30) })
    }
    val scale = tan(phi) * sinEps / cosEps
    if (abs(scale) >= 1.0) {
        return Houses(asc, mc, emptyList(), "Placidus is unavailable at polar latitudes. Choose Equal or Whole Sign.")
    }

    // For each candidate RA the rising hour angle H depends on that point's declination.
    // Trisect the diurnal [0, H] and nocturnal [H, π] arcs, solving for RA by bisection.
    fun cusp(third: Int, nocturnal: Boolean): Double {
        var low = 0.0
        var high = PI
        repeat(48) {
            val arc = (low + high) / 2
            val rise = acos(-scale * sin(meridian + arc))
            val target = if (nocturnal) rise + (PI - rise) * third / 3 else rise * third / 3
            if (arc < target) low = arc else high = arc
        }
        return ecliptic(meridian + (low + high) / 2)
    }

    val second = cusp(1, true)
    val third = cusp(2, true)
    val eleventh = cusp(1, false)
    val twelfth = cusp(2, false)
    fun opposite(degrees: Double) = normalize(degrees + 180.0)
    return Houses(
        asc, mc, listOf(
            asc, second, third, opposite(mc), opposite(eleventh), opposite(twelfth),
            opposite(asc), opposite(second), opposite(third), mc, eleventh, twelfth
        )
    )
}
