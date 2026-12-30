package com.guntisapp.zoditalis.traditions

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TraditionsTest {
    private fun profile(date: String) = Traditions.profile(LocalDate.parse(date))

    @Test
    fun lunarYearChangesOnTheFirstDayOfTheFirstMonth() {
        assertEquals("Rabbit", profile("2024-02-09").chinese)
        assertEquals("Dragon", profile("2024-02-10").chinese)
        assertEquals("Dragon", profile("2025-01-28").chinese)
        assertEquals("Snake", profile("2025-01-29").chinese)
        assertEquals("Snake", profile("2026-02-16").chinese)
        assertEquals("Horse", profile("2026-02-17").chinese)
    }

    @Test
    fun unsupportedYearsDoNotInventAnAnimalOrPreventOtherReadings() {
        assertEquals("Rat", profile("1901-01-01").chinese)
        assertEquals("Ox", profile("1901-02-19").chinese)
        assertEquals("Monkey", profile("2100-12-31").chinese)
        for (date in listOf("1900-12-31", "2101-01-01")) {
            val result = profile(date)
            assertTrue(result.chinese.contains("Unsupported"))
            assertEquals("Capricorn", result.western)
        }
    }

    @Test
    fun monthAndSignBoundariesAreIndependent() {
        val before = profile("2000-03-20")
        val after = profile("2000-03-21")
        assertEquals("Pisces", before.western)
        assertEquals("Jupiter", before.ruler)
        assertEquals("Aries", after.western)
        assertEquals("Mars", after.ruler)
        assertEquals(before.birthstone, after.birthstone)
        assertEquals("Diamond", profile("2000-04-01").birthstone)
        assertNotEquals(before.sources.last().url, after.sources.last().url)
        assertTrue(before.sources.any { it.url.endsWith("/march-birthstones") })
    }

    @Test
    fun reducesLeapDayAndDoubleDigitsFully() {
        assertEquals(6, profile("2000-02-29").lifePath)
        assertEquals(2, profile("2000-01-08").lifePath)
    }

    @Test
    fun promptsAreReproducibleAndComparisonIsMutual() {
        val a = LocalDate.parse("1992-02-29")
        val b = LocalDate.parse("2001-10-01")
        val today = LocalDate.parse("1969-12-31")
        val prompt = Traditions.reflection(a, today)
        assertEquals(prompt, Traditions.reflection(a, today))
        assertNotEquals(prompt, Traditions.reflection(a, today.plusDays(1)))
        val comparison = Traditions.compatibility(a, b)
        assertEquals(comparison, Traditions.compatibility(b, a))
        assertTrue(comparison.contains("Pisces") && comparison.contains("Libra"))
    }
}
