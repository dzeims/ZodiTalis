package com.guntisapp.zoditalis.astronomy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import kotlin.math.abs

class NatalCalculatorTest {
    private val epoch = Instant.parse("2000-01-01T12:00:00Z")
    private val eclipse = Instant.parse("2024-04-08T18:00:00Z")
    private val greenwich = NatalCalculator.calculate(epoch, 51.4779, 0.0, HouseSystem.PLACIDUS)
    private val sydney = NatalCalculator.calculate(eclipse, -33.8688, 151.2093, HouseSystem.PLACIDUS)
    private val planets = listOf(
        "Sun", "Moon", "Mercury", "Venus", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune", "Pluto"
    )

    private fun NatalChart.body(name: String) = positions.single { it.name == name }

    private fun angle(label: String, expected: Double, actual: Double, tolerance: Double) {
        val error = abs(Math.IEEEremainder(actual - expected, 360.0))
        assertTrue("$label: expected $expected°, got $actual°", error <= tolerance)
    }

    private fun verifyPlanets(chart: NatalChart, expected: List<Double>) {
        planets.forEachIndexed { i, name -> angle(name, expected[i], chart.body(name).longitude, 0.01) }
    }

    // Horizons observer table, quantity 31; exact API parameters in README.
    @Test fun jplHorizonsAtEpoch() {
        verifyPlanets(greenwich, listOf(
            280.3689092, 223.3237860, 271.8892699, 241.5657794, 327.9632921,
            25.2530685, 40.3956366, 314.8091680, 303.1930007, 251.4547644
        ))
    }

    @Test fun swissEphemerisAtSolarEclipse() {
        verifyPlanets(sydney, listOf(
            19.3862081, 19.1826740, 24.8070937, 4.4272158, 343.0401714,
            49.0425974, 344.4537211, 51.1704014, 358.1895389, 301.9674403
        ))
        assertEquals(listOf("Mercury"), planets.filter { sydney.body(it).retrograde })
        assertEquals(listOf("Saturn"), planets.filter { greenwich.body(it).retrograde })
        val conjunction = sydney.aspects.single { it.first == "Sun" && it.second == "Moon" }
        assertEquals("Conjunction", conjunction.name)
        assertEquals(0.2035341, conjunction.orb, 0.02)
    }

    @Test fun swissLunarNodesAndReversal() {
        val direct = NatalCalculator.calculate(
            Instant.parse("2024-02-15T00:00:00Z"), 0.0, 0.0, HouseSystem.EQUAL
        )
        angle("True North", 123.9528954, greenwich.body("True North Node").longitude, 0.01)
        angle("Mean North", 125.0406461, greenwich.body("Mean North Node").longitude, 0.001)
        angle("True South", 195.6260156, sydney.body("True South Node").longitude, 0.01)
        angle("Mean South", 195.6477299, sydney.body("Mean South Node").longitude, 0.001)
        angle("True North direct", 16.9022955, direct.body("True North Node").longitude, 0.01)
        assertFalse(direct.body("True North Node").retrograde)
        assertTrue(direct.body("Mean North Node").retrograde)
        assertTrue(greenwich.body("True North Node").retrograde)
    }

    @Test fun swissPlacidusBothHemispheres() {
        fun verify(chart: NatalChart, expected: List<Double>) {
            assertNull(chart.houseWarning)
            assertEquals(12, chart.cusps.size)
            angle("ASC", expected[0], chart.ascendant!!, 0.001)
            angle("MC", expected[9], chart.midheaven!!, 0.001)
            expected.forEachIndexed { i, value -> angle("Cusp ${i+1}", value, chart.cusps[i], 0.001) }
        }
        verify(greenwich, listOf(
            24.2661892, 61.1424013, 82.0208144, 99.6110878, 119.0619094, 147.7006568,
            204.2661892, 241.1424013, 262.0208144, 279.6110878, 299.0619094, 327.7006568
        ))
        verify(sydney, listOf(
            350.4603018, 17.0174328, 47.2175322, 79.6049813, 112.0674860, 142.7368206,
            170.4603018, 197.0174328, 227.2175322, 259.6049813, 292.0674860, 322.7368206
        ))
    }

    @Test fun swissEqualAndWholeSignAcrossAries() {
        val equal = NatalCalculator.calculate(eclipse, -33.8688, 151.2093, HouseSystem.EQUAL)
        val whole = NatalCalculator.calculate(eclipse, -33.8688, 151.2093, HouseSystem.WHOLE_SIGN)
        for (i in 0..11) {
            angle("Equal ${i+1}", 350.4603018 + 30 * i, equal.cusps[i], 0.001)
            assertEquals((330 + 30 * i) % 360.0, whole.cusps[i], 0.0)
        }
        assertEquals(sydney.positions, equal.positions)
        assertEquals(sydney.midheaven, whole.midheaven)
    }

    @Test fun polarLimitsNeverSubstituteADifferentSystem() {
        val polar = NatalCalculator.calculate(epoch, 80.0, -10.0, HouseSystem.PLACIDUS)
        assertTrue(polar.cusps.isEmpty())
        assertNotNull(polar.houseWarning)
        angle("Polar ASC", 359.6584744, polar.ascendant!!, 0.001)
        val equal = NatalCalculator.calculate(epoch, 80.0, -10.0, HouseSystem.EQUAL)
        assertEquals(12, equal.cusps.size)
        assertNull(equal.houseWarning)
        val pole = NatalCalculator.calculate(epoch, -90.0, 0.0, HouseSystem.WHOLE_SIGN)
        assertNull(pole.ascendant)
        assertNull(pole.midheaven)
        assertTrue(pole.cusps.isEmpty())
        assertEquals(greenwich.positions, pole.positions)
    }

    @Test fun equinoxMotionAndAspectOrbsWrapCorrectly() {
        val equinox = NatalCalculator.calculate(
            Instant.parse("2024-03-20T03:06:00Z"), 0.0, 0.0, HouseSystem.EQUAL
        )
        assertFalse(equinox.body("Sun").retrograde)
        val pairs = aspects(listOf(
            PlanetPosition("A", "", 359.0, false), PlanetPosition("B", "", 1.0, false),
            PlanetPosition("C", "", 179.0, false), PlanetPosition("D", "", 49.0, false)
        ))
        assertEquals(listOf("Opposition", "Conjunction", "Opposition"), pairs.map { it.name })
        assertEquals(listOf(0.0, 2.0, 2.0), pairs.map { it.orb })
    }
}
