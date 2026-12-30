package com.guntisapp.zoditalis.traditions

import java.time.LocalDate

// MMDD of lunar month 1, day 1. Checked against the Hong Kong Observatory's
// Gregorian–Lunar conversion tables, T{year}e.txt, ten consecutive years per row.
private val newYear = intArrayOf(
    219, 208, 129, 216, 204, 125, 213, 202, 122, 210, // 1901–1910
    130, 218, 206, 126, 214, 203, 123, 211, 201, 220,
    208, 128, 216, 205, 124, 213, 202, 123, 210, 130,
    217, 206, 126, 214, 204, 124, 211, 131, 219, 208,
    127, 215, 205, 125, 213, 202, 122, 210, 129, 217,
    206, 127, 214, 203, 124, 212, 131, 218, 208, 128, // 1951–1960
    215, 205, 125, 213, 202, 121, 209, 130, 217, 206,
    127, 215, 203, 123, 211, 131, 218, 207, 128, 216,
    205, 125, 213, 202, 220, 209, 129, 217, 206, 127,
    215, 204, 123, 210, 131, 219, 207, 128, 216, 205,
    124, 212, 201, 122, 209, 129, 218, 207, 126, 214, // 2001–2010
    203, 123, 210, 131, 219, 208, 128, 216, 205, 125,
    212, 201, 122, 210, 129, 217, 206, 126, 213, 203,
    123, 211, 131, 219, 208, 128, 215, 204, 124, 212,
    201, 122, 210, 130, 217, 206, 126, 214, 202, 123,
    211, 201, 219, 208, 128, 215, 204, 124, 212, 202, // 2051–2060
    121, 209, 129, 217, 205, 126, 214, 203, 123, 211,
    131, 219, 207, 127, 215, 205, 124, 212, 202, 122,
    209, 129, 217, 206, 126, 214, 203, 124, 210, 130,
    218, 207, 127, 215, 205, 125, 212, 201, 121, 209,
)

private val animals = listOf(
    "Rat", "Ox", "Tiger", "Rabbit", "Dragon", "Snake",
    "Horse", "Goat", "Monkey", "Rooster", "Dog", "Pig",
)

internal fun animal(date: LocalDate): String {
    val start = newYear.getOrNull(date.year - 1901) ?: return "Unsupported date (1901–2100 only)"
    val year = if (date.monthValue * 100 + date.dayOfMonth < start) date.year - 1 else date.year
    return animals[(year - 1900) % animals.size]
}
