package com.guntisapp.zoditalis.birthdata

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.zip.GZIPInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BirthDataTest {
    @Test
    fun packagedCitiesHaveDistinctLabelsCoordinatesAndResolvableZones() {
        val stream = checkNotNull(javaClass.getResourceAsStream("/zoditalis/cities.tsv.gz"))
        val labels = mutableSetOf<String>()
        GZIPInputStream(stream).bufferedReader().forEachLine {
            val fields = it.split('\t')
            assertTrue(fields[4], labels.add(fields[4]))
            assertTrue(fields[5].toDouble() in -90.0..90.0)
            assertTrue(fields[6].toDouble() in -180.0..180.0)
            ZoneId.of(fields[7])
        }
        assertTrue(labels.size > 7000)
    }

    @Test
    fun searchesAcrossDiacriticsLocalNamesAndRegions() {
        assertEquals("São Paulo", Birthplaces.search("  sAo  pAUlo ", 1).single().name)
        assertEquals("Europe/Riga", Birthplaces.search("Rīga").first().zoneId)
        assertEquals("Europe/Berlin", Birthplaces.search("München").first().zoneId)
        assertEquals("Europe/London", Birthplaces.search("London").first().zoneId)
        assertEquals("America/Toronto", Birthplaces.search("London, Ontario").first().zoneId)
        assertTrue(Birthplaces.search("Springfield").count { it.name == "Springfield" } > 1)
        assertTrue(Birthplaces.search("  ").isEmpty())
        assertTrue(Birthplaces.search("Riga", 0).isEmpty())
    }

    @Test
    fun newYorkGapAndOverlapAreNotSilentlyResolved() {
        val city = Birthplaces.search("New York City").first()
        assertTrue(BirthTimes.candidates(LocalDate.parse("2024-03-10"), LocalTime.of(2, 30), city).isEmpty())
        assertEquals(
            listOf(Instant.parse("2024-11-03T05:30:00Z"), Instant.parse("2024-11-03T06:30:00Z")),
            BirthTimes.candidates(LocalDate.parse("2024-11-03"), LocalTime.of(1, 30), city),
        )
    }

    @Test
    fun kathmanduUsesHistoricalOffsetBefore1986() {
        val city = Birthplaces.search("Kathmandu").first()
        assertEquals(
            listOf(Instant.parse("1980-01-01T06:30:00Z")),
            BirthTimes.candidates(LocalDate.parse("1980-01-01"), LocalTime.NOON, city),
        )
    }
}
