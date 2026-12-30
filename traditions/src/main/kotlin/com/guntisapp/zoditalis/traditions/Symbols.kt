package com.guntisapp.zoditalis.traditions

import java.time.LocalDate

internal class Sign(
    val start: Int,
    val name: String,
    val glyph: String,
    val ruler: String,
    val theme: String,
    val question: String,
    val charm: Charm,
)

internal fun signFor(date: LocalDate): Sign {
    val monthDay = date.monthValue * 100 + date.dayOfMonth
    return signs.lastOrNull { it.start <= monthDay } ?: signs.last()
}

private val signs = listOf(
    Sign(120, "Aquarius", "♒", "Saturn", "independent thinking",
        "Which rule would you redesign so more people could take part?", Charm.PILLAR),
    Sign(219, "Pisces", "♓", "Jupiter", "imaginative empathy",
        "How might a friend tell the story of a day you shared?", Charm.EYE),
    Sign(321, "Aries", "♈", "Mars", "the courage to begin",
        "What would you try if the first draft could stay private?", Charm.SCARAB),
    Sign(420, "Taurus", "♉", "Venus", "patient attention",
        "What small pleasure do you notice when you slow down?", Charm.PILLAR),
    Sign(521, "Gemini", "♊", "Mercury", "curiosity in conversation",
        "What question might change your mind about a familiar topic?", Charm.EYE),
    Sign(622, "Cancer", "♋", "Moon", "a sense of belonging",
        "What small gesture makes a place feel like home?", Charm.SCARAB),
    Sign(723, "Leo", "♌", "Sun", "generous self-expression",
        "Who would you invite to share the spotlight?", Charm.PILLAR),
    Sign(823, "Virgo", "♍", "Mercury", "practical discernment",
        "Which tiny adjustment would make a daily task easier?", Charm.EYE),
    Sign(923, "Libra", "♎", "Venus", "a feeling for fairness",
        "Whose perspective is missing from a decision?", Charm.SCARAB),
    Sign(1024, "Scorpio", "♏", "Mars", "quiet intensity",
        "Which interest keeps drawing you beneath the surface?", Charm.PILLAR),
    Sign(1122, "Sagittarius", "♐", "Jupiter", "an appetite for discovery",
        "Which belief would you like to test against a new experience?", Charm.EYE),
    Sign(1222, "Capricorn", "♑", "Saturn", "purposeful ambition",
        "Which long project deserves a small milestone celebration?", Charm.SCARAB),
)

internal enum class Charm(val label: String, val meaning: String, val objectId: Int, val history: String) {
    SCARAB(
        "Scarab", "A beetle at sunrise invites a fresh attempt.", 545636,
        "A jasper scarab from Thebes (c. 2030–1550 BCE) evokes Egyptian ideas about sunrise and rebirth.",
    ),
    PILLAR(
        "Djed pillar", "Picture the supports that keep a promise standing.", 329788,
        "This Egyptian faience pillar (664–30 BCE) represents permanence, a motif linked with Osiris.",
    ),
    EYE(
        "Wedjat eye", "Look again at something you thought was beyond repair.", 550997,
        "This Egyptian amulet (664–332 BCE) recalls the restored eye of Horus, a symbol of renewal.",
    ),
}

internal class Stone(val name: String, val image: String)

internal val stones = listOf(
    Stone("Garnet", "A red ember suggests the warmth of a friendship kept alive."),
    Stone("Amethyst", "Imagine a violet dusk, a pause between doing and resting."),
    Stone("Aquamarine", "A clear pool offers an image of an honest conversation."),
    Stone("Diamond", "Turn a question like a cut stone to find a different angle."),
    Stone("Emerald", "The green of new leaves calls to mind a skill still unfolding."),
    Stone("Pearl", "Think of patience as a surface built one fine layer at a time."),
    Stone("Ruby", "A flash of red marks something worth speaking up for."),
    Stone("Peridot", "A lime-green spark suggests play in the middle of routine."),
    Stone("Sapphire", "Picture a deep blue sky with room for a long thought."),
    Stone("Opal", "A shift of colour hints at more than one way to tell a story."),
    Stone("Citrine", "A patch of sunlight suggests a small kindness passed along."),
    Stone("Turquoise", "Where blue meets green, imagine two plans meeting halfway."),
)
