package com.guntisapp.zoditalis

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.window.layout.FoldingFeature
import com.guntisapp.zoditalis.traditions.Traditions
import java.time.LocalDate
import kotlinx.coroutines.delay

@Composable
internal fun ProfileScreen(
    fold: FoldingFeature?,
    date: LocalDate?,
    onDate: (LocalDate) -> Unit,
    openChart: () -> Unit,
    header: @Composable ColumnScope.() -> Unit
) {
    val profile = remember(date) { date?.let(Traditions::profile) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val today by produceState(LocalDate.now(), lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                value = LocalDate.now()
                delay(60_000)
            }
        }
    }
    var showSources by rememberSaveable { mutableStateOf(false) }
    CosmicPanes(fold, primary = {
        header()
        GlassPanel {
            Eyebrow("01  /  THE COSMIC PROFILE")
            SerifTitle(if (profile == null) "The sky at your beginning" else "${profile.glyph} ${profile.western}", hero = true)
            BodyCopy(if (profile == null)
                "Enter your birthday to explore the signs, stones, and stories people have read in the sky for centuries."
            else "${profile.chinese} in the Chinese zodiac · Ruled by ${profile.ruler} in Western astrology")
            DateInput("birthday", date, onDate)
        }
        GlassPanel {
            Eyebrow("THE NATAL ATLAS")
            SerifTitle("Go beyond your Sun sign")
            BodyCopy("An exact local birth time and city unlock your Moon, Rising sign, planets, and houses.")
            PrimaryAction("Open birth chart", onClick = openChart)
        }
        BodyCopy("Private by design. Calculations run on this device. Interpretations are symbolic, not predictions.")
    }, secondary = {
        if (profile == null) {
            GlassPanel {
                Eyebrow("THE ZODIAC")
                ZodiacWheel()
                SerifTitle("Twelve signs, one sky")
                BodyCopy("Explore Western and Chinese zodiac traditions, your life path, and the symbols associated with your birthday.")
            }
        } else if (date != null) {
            GlassPanel {
                Eyebrow("01  /  PERSONALITY")
                SerifTitle("Your archetype")
                BodyCopy(profile.personality)
            }
            GlassPanel {
                Eyebrow("02  /  NUMEROLOGY")
                SerifTitle("Life path ${profile.lifePath}")
                BodyCopy(profile.numerology)
            }
            GlassPanel {
                Eyebrow("03  /  STONES & TALISMANS")
                SerifTitle(profile.birthstone)
                BodyCopy(profile.stoneSymbolism)
                HorizontalDivider()
                SerifTitle(profile.talisman)
                BodyCopy(profile.talismanSymbolism)
            }
            GlassPanel {
                Eyebrow("04  /  DAILY REFLECTION")
                SerifTitle("A moment for yourself")
                BodyCopy(remember(date, today) { Traditions.reflection(date, today) })
            }
            GlassPanel {
                Eyebrow("SOURCE NOTES")
                SerifTitle("Where these stories come from")
                TextButton(onClick = { showSources = !showSources }) {
                    Text(if (showSources) "Hide sources" else "Show sources")
                }
                if (showSources) {
                    val uriHandler = LocalUriHandler.current
                    profile.sources.forEach { source ->
                        HorizontalDivider()
                        Text(source.title)
                        BodyCopy("${source.tradition} · ${source.context}")
                        BodyCopy(source.license)
                        TextButton(onClick = { uriHandler.openUri(source.url) }) { Text("Read ${source.title}") }
                    }
                }
            }
        }
    })
}

@Composable
internal fun CompatibilityScreen(
    fold: FoldingFeature?,
    profileDate: LocalDate?,
    header: @Composable ColumnScope.() -> Unit
) {
    var firstText by rememberSaveable { mutableStateOf<String?>(null) }
    var secondText by rememberSaveable { mutableStateOf<String?>(null) }
    val first = firstText?.let(LocalDate::parse) ?: profileDate
    val second = secondText?.let(LocalDate::parse)
    val pairing = remember(first, second) {
        if (first != null && second != null) {
            val names = "${Traditions.profile(first).western} & ${Traditions.profile(second).western}"
            names to Traditions.compatibility(first, second)
        } else null
    }

    CosmicPanes(fold, primary = {
        header()
        GlassPanel {
            Eyebrow("03  /  COMPATIBILITY")
            SerifTitle("Two skies meet", hero = true)
            BodyCopy("Compare two birthdays for a reflection on how your Western Sun-sign elements might relate.")
            DateInput("first birthday", first) { firstText = it.toString() }
            DateInput("second birthday", second) { secondText = it.toString() }
        }
    }, secondary = {
        GlassPanel {
            Eyebrow("THE CONNECTION")
            SerifTitle(pairing?.first ?: "A conversation starter")
            BodyCopy(pairing?.second ?: "Choose both birthdays to reveal the pairing.")
            HorizontalDivider()
            BodyCopy("Symbolic only: this is not a relationship score, prediction, or full chart comparison.")
        }
    })
}
