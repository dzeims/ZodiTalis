package com.guntisapp.zoditalis.birthdata

import java.text.Normalizer
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.zip.GZIPInputStream

data class BirthCity(
    val name: String,
    val label: String,
    val latitude: Double,
    val longitude: Double,
    val zoneId: String,
)

object Birthplaces {
    private data class Entry(
        val name: String,
        val location: String,
        val aliases: String,
        val city: BirthCity,
    )

    private val index by lazy {
        val stream = checkNotNull(Birthplaces::class.java.getResourceAsStream("/zoditalis/cities.tsv.gz"))
        GZIPInputStream(stream).bufferedReader().useLines { lines ->
            lines.map { line ->
                val fields = line.split('\t')
                Entry(
                    fields[0], fields[1], fields[2],
                    BirthCity(fields[3], fields[4], fields[5].toDouble(), fields[6].toDouble(), fields[7]),
                )
            }.toList()
        }
    }

    private val marks = Regex("\\p{M}+")
    private val separators = Regex("[^\\p{L}\\p{N}]+")

    /** Call off the UI thread. The first search reads the bundled index. */
    fun search(query: String, limit: Int = 20): List<BirthCity> {
        if (limit <= 0) return emptyList()
        val key = Normalizer.normalize(query.lowercase(), Normalizer.Form.NFD)
            .replace(marks, "").replace(separators, " ").trim()
        if (key.isEmpty()) return emptyList()

        // Keep the export's population order within each relevance group.
        val terms = key.split(' ')
        val aliasPrefix = "|$key"
        val groups = List(5) { mutableListOf<BirthCity>() }
        for (entry in index) {
            val rank = when {
                entry.name == key -> 0
                entry.name.startsWith(key) -> 1
                entry.aliases.startsWith(key) || aliasPrefix in entry.aliases -> 2
                key in entry.name -> 3
                terms.all { it in entry.location } -> 4
                else -> continue
            }
            if (groups[rank].size < limit) groups[rank].add(entry.city)
            if (groups[0].size == limit) break
        }
        return groups.asSequence().flatten().take(limit).toList()
    }
}

object BirthTimes {
    /** Gaps have no instant. For overlaps, present both occurrences in chronological order. */
    fun candidates(date: LocalDate, time: LocalTime, city: BirthCity): List<Instant> {
        val local = date.atTime(time)
        return ZoneId.of(city.zoneId).rules.getValidOffsets(local)
            .map { local.toInstant(it) }
            .sorted()
    }
}
