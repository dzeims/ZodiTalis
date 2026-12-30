package com.guntisapp.zoditalis.traditions

import java.time.LocalDate

data class CosmicProfile(
    val western: String,
    val glyph: String,
    val chinese: String,
    val ruler: String,
    val personality: String,
    val lifePath: Int,
    val numerology: String,
    val birthstone: String,
    val stoneSymbolism: String,
    val talisman: String,
    val talismanSymbolism: String,
    val sources: List<TraditionSource>,
)

data class TraditionSource(
    val title: String,
    val url: String,
    val tradition: String,
    val context: String,
    val license: String,
)

object Traditions {
    fun profile(date: LocalDate): CosmicProfile {
        val sign = signFor(date)
        val number = lifePath(date)
        val stone = stones[date.monthValue - 1]
        val charm = sign.charm
        return CosmicProfile(
            western = sign.name,
            glyph = sign.glyph,
            chinese = animal(date),
            ruler = sign.ruler,
            personality = "${sign.theme.replaceFirstChar { it.uppercase() }}. ${sign.question}",
            lifePath = number,
            numerology = paths[number - 1],
            birthstone = stone.name,
            stoneSymbolism = stone.image,
            talisman = charm.label,
            talismanSymbolism = charm.meaning,
            sources = sourcesFor(date.month, stone, charm),
        )
    }

    fun reflection(date: LocalDate, today: LocalDate): String {
        val sign = signFor(date)
        val stone = stones[date.monthValue - 1]
        val number = lifePath(date)
        val day = today.toEpochDay() + date.toEpochDay()
        val symbol = when (Math.floorMod(day, 4L)) {
            0L -> "${sign.name} · ${sign.theme}"
            1L -> "${stone.name} · ${stone.image}"
            2L -> "${sign.charm.label} · ${sign.charm.meaning}"
            else -> "Path $number · ${paths[number - 1]}"
        }
        return "$symbol\n${prompts[Math.floorMod(day, prompts.size.toLong()).toInt()]}"
    }

    fun compatibility(first: LocalDate, second: LocalDate): String {
        val a = signFor(minOf(first, second))
        val b = signFor(maxOf(first, second))
        if (a == b) {
            return "Two ${a.name} birthdays share the theme of ${a.theme}. " +
                "Take turns naming a time it fit you and a time it didn’t. What surprised you?"
        }
        val prompt = when {
            a.ruler == b.ruler -> "Both signs look to ${a.ruler}. What shared value could you put into practice differently?"
            a.charm == b.charm -> "You share the ${a.charm.label} motif. What would you each like it to stand for?"
            else -> "Pick a plan together. How could you make room for both approaches?"
        }
        return "${a.name} brings ${a.theme} to the story; ${b.name} brings ${b.theme}. $prompt"
    }
}

private fun lifePath(date: LocalDate): Int {
    fun digitSum(value: Int) = value.toString().filter(Char::isDigit).sumOf(Char::digitToInt)
    var total = digitSum(date.year) + digitSum(date.monthValue) + digitSum(date.dayOfMonth)
    while (total > 9) total = digitSum(total)
    return total
}

private val paths = listOf(
    "Initiative. Choose a first step small enough to take on your own.",
    "Partnership. Leave space for someone else to complete the idea.",
    "Expression. Give an ordinary moment a title, as if it were a painting.",
    "Structure. Find a simple routine that leaves more time for play.",
    "Exploration. Change one familiar route and see what you notice.",
    "Care. Ask what would help before offering to take over.",
    "Inquiry. Keep one good question open a little longer.",
    "Stewardship. Think about where your time goes and who benefits.",
    "Completion. Choose one loose end to tie up or let go.",
)

private val prompts = listOf(
    "What detail from this morning would you pair with this symbol?",
    "Who comes to mind, and what would you like to tell them?",
    "What could this look like in ten minutes of your day?",
    "Where would the opposite idea be more useful today?",
    "What memory would you put on the back of this card?",
    "Which part feels familiar, and which would you rewrite?",
    "What could you draw to carry this idea into tomorrow?",
)
