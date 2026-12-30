package com.guntisapp.zoditalis.traditions

import java.time.Month

internal fun sourcesFor(month: Month, stone: Stone, charm: Charm): List<TraditionSource> = listOf(
    TraditionSource(
        "Britannica · Zodiac",
        "https://www.britannica.com/topic/zodiac",
        "Western sun signs",
        "We use conventional fixed dates, not exact solar transitions or constellation boundaries. " +
            "Personality themes, daily prompts and comparisons are original reflections, not predictions.",
        "© Encyclopaedia Britannica. Reference only; no article text reproduced.",
    ),
    TraditionSource(
        "Ptolemy · Tetrabiblos I.20",
        "https://sacred-texts.com/book/ptolemy-s-tetrabiblos/chapter-xx-houses-of-the-planets",
        "Classical planetary rulers",
        "J. M. Ashmand’s 1822 translation describes the ancient scheme of planetary houses. " +
            "It includes the Sun and Moon as rulers, not as astronomical planets.",
        "1822 translation: public domain. Modern site material not reused.",
    ),
    TraditionSource(
        "Hong Kong Observatory · Gregorian–Lunar conversion",
        "https://www.hko.gov.hk/en/gts/time/conversion.htm",
        "Chinese lunisolar calendar",
        "The twelve-animal cycle advances here at Lunar New Year, not at the Start of Spring. " +
            "We compare the entered civil date directly to Hong Kong calendar dates for 1901–2100.",
        "Calendar data © Government of the Hong Kong SAR, Hong Kong Observatory. " +
            "Open data subject to DATA.GOV.HK terms and attribution.",
    ),
    TraditionSource(
        "L. Dow Balliett · The Philosophy of Numbers (1908)",
        "https://www.loc.gov/item/08001111/",
        "Western numerology",
        "Balliett explored symbolic links between numbers, sound and colour. " +
            "Our life path exercise sums all birth-date digits repeatedly to 1–9, including 11, 22 and 33 in the reduction. " +
            "The prompts are our own.",
        "Public domain, Library of Congress collection.",
    ),
    TraditionSource(
        "GIA · ${stone.name}",
        "https://www.gia.edu/birthstones/${month.name.lowercase()}-birthstones",
        "Modern birthstones",
        "Gem traditions vary. We select one stone per month from the Gemological Institute of America’s list. " +
            "The image in words is our own, not a claim about the stone’s powers.",
        "© Gemological Institute of America. Month association only; no copied text or media.",
    ),
    TraditionSource(
        "The Met · ${charm.label}",
        "https://www.metmuseum.org/art/collection/search/${charm.objectId}",
        "Ancient Egyptian amulets",
        "${charm.history} Pairing this motif with a Western sign is a modern ZodiTalis choice, not an Egyptian custom.",
        "The Met Open Access: CC0 for basic object data. No images or catalogue prose reproduced.",
    ),
)
