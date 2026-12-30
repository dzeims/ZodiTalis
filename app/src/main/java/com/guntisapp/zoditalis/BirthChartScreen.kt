package com.guntisapp.zoditalis

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import com.guntisapp.zoditalis.astronomy.HouseSystem
import com.guntisapp.zoditalis.astronomy.NatalCalculator
import com.guntisapp.zoditalis.astronomy.NatalChart
import com.guntisapp.zoditalis.birthdata.BirthCity
import com.guntisapp.zoditalis.birthdata.BirthTimes
import com.guntisapp.zoditalis.birthdata.Birthplaces
import java.io.IOException
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val CitySaver = listSaver<BirthCity?, String>(
    save = { city -> city?.let {
        listOf(it.name, it.label, it.latitude.toString(), it.longitude.toString(), it.zoneId)
    }.orEmpty() },
    restore = { if (it.isEmpty()) null else BirthCity(it[0], it[1], it[2].toDouble(), it[3].toDouble(), it[4]) }
)

private data class ChartInput(val instant: Instant, val city: BirthCity, val system: HouseSystem)
private val HouseThemes = listOf("Identity", "Resources", "Learning", "Roots", "Creativity", "Routines",
    "Partnerships", "Shared resources", "Beliefs", "Vocation", "Community", "Solitude")

@Composable
internal fun BirthChartScreen(
    fold: FoldingFeature?,
    profileDate: LocalDate?,
    header: @Composable ColumnScope.() -> Unit
) {
    var dateText by rememberSaveable { mutableStateOf<String?>(null) }
    var timeText by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable(stateSaver = CitySaver) { mutableStateOf<BirthCity?>(null) }
    var system by rememberSaveable { mutableStateOf(HouseSystem.PLACIDUS) }
    val date = dateText?.let(LocalDate::parse) ?: profileDate
    val time = timeText?.let(LocalTime::parse)
    val birthplace = city
    val timeResolution = remember(date, time, birthplace) {
        if (date != null && time != null && birthplace != null) {
            try {
                BirthTimes.candidates(date, time, birthplace)
            } catch (error: DateTimeException) {
                Log.w("ZodiTalis", "Birthplace time zone is unavailable on this device", error)
                null
            }
        } else emptyList()
    }
    val candidates = timeResolution.orEmpty()
    var occurrence by rememberSaveable(date?.toString(), timeText, birthplace?.label) { mutableStateOf(-1) }
    val instant = if (candidates.size == 1) candidates.single() else candidates.getOrNull(occurrence)
    val currentInput = if (instant != null && birthplace != null) ChartInput(instant, birthplace, system) else null
    var requested by rememberSaveable(date?.toString(), timeText, birthplace?.label, occurrence) {
        mutableStateOf(false)
    }
    val activeRequest = currentInput?.takeIf { requested }
    val uriHandler = LocalUriHandler.current
    var chart by remember(activeRequest) { mutableStateOf<NatalChart?>(null) }
    var chartError by remember(activeRequest) { mutableStateOf(false) }
    LaunchedEffect(activeRequest) {
        if (activeRequest != null) {
            try {
                chart = withContext(Dispatchers.Default) {
                    NatalCalculator.calculate(activeRequest.instant, activeRequest.city.latitude,
                        activeRequest.city.longitude, activeRequest.system)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: IllegalArgumentException) {
                Log.e("ZodiTalis", "Natal calculation failed", error)
                chartError = true
            }
        }
    }

    CosmicPanes(fold, primary = {
        header()
        GlassPanel {
            Eyebrow("02  /  THE NATAL ATLAS")
            SerifTitle("Your birth chart", hero = true)
            BodyCopy("Map the sky for your moment and place of birth. Leave the time blank if you don’t know it; no Rising sign or houses will be invented.")
            DateInput("birth date", date) { dateText = it.toString() }
            TimeInput(time) { timeText = it.toString() }
            CityInput(query, birthplace, onQuery = { query = it; city = null }, onCity = { city = it; query = it.name })
            if (timeResolution == null) {
                InlineNotice("This birthplace’s time zone isn’t available on this device. Update Android or choose a city with the same historical time zone.")
            } else if (date != null && time != null && birthplace != null && candidates.isEmpty()) {
                InlineNotice("This local time did not occur in ${birthplace.zoneId} because the clocks moved forward. Check the recorded time.")
            }
            if (candidates.size > 1 && birthplace != null) {
                BodyCopy("The clocks turned back at this time. Choose the UTC offset shown on your birth record.")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    candidates.forEachIndexed { index, candidate ->
                        val offset = utcOffset(candidate.atZone(ZoneId.of(birthplace.zoneId)).offset)
                        FilterChip(selected = occurrence == index, onClick = { occurrence = index },
                            label = { Text(if (index == 0) "First · $offset" else "Second · $offset") })
                    }
                }
            }
            Eyebrow("HOUSE SYSTEM")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HouseSystem.entries.forEach { option ->
                    FilterChip(selected = system == option, onClick = { system = option }, label = { Text(option.label) })
                }
            }
            PrimaryAction("Calculate birth chart", currentInput != null && activeRequest == null) {
                requested = true
            }
        }
        GlassPanel {
            Eyebrow("THE METHOD")
            BodyCopy("Astronomy Engine calculates tropical planetary positions on this device. The city’s IANA time zone converts local birth time to UTC. House and aspect interpretations are symbolic.")
            BodyCopy("The offline index includes 34,322 places. Historical time-zone records, especially before 1970, may be incomplete.")
            TextButton(onClick = { uriHandler.openUri("https://www.geonames.org/") }) {
                Text("Birthplace data: GeoNames · CC BY 4.0")
            }
        }
    }, secondary = {
        val result = chart
        when {
            chartError -> GlassPanel {
                InlineNotice("The chart couldn’t be calculated for that input.")
                TextButton(onClick = { requested = false }) { Text("Return to inputs") }
            }
            activeRequest != null && result == null -> GlassPanel {
                CircularProgressIndicator()
                BodyCopy("Calculating sky positions…")
            }
            result != null && activeRequest != null -> ChartResults(result, activeRequest)
            else -> GlassPanel {
                Eyebrow("THE WHEEL")
                ZodiacWheel()
                SerifTitle("A snapshot of the sky")
                BodyCopy("Choose your birth date, time, and city to place the planets and calculate your Ascendant.")
            }
        }
    })
}

@Composable
private fun CityInput(query: String, city: BirthCity?, onQuery: (String) -> Unit, onCity: (BirthCity) -> Unit) {
    val focus = LocalFocusManager.current
    var matches by remember(query, city) { mutableStateOf<List<BirthCity>?>(null) }
    var failed by remember(query, city) { mutableStateOf(false) }
    val searching = city == null && query.trim().length >= 2
    LaunchedEffect(query, city) {
        if (searching) {
            delay(180)
            try {
                matches = withContext(Dispatchers.IO) { Birthplaces.search(query, limit = 7) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: IOException) {
                Log.e("ZodiTalis", "Could not read birthplace data", error)
                failed = true
            } catch (error: IllegalStateException) {
                Log.e("ZodiTalis", "Could not load birthplace data", error)
                failed = true
            }
        }
    }
    OutlinedTextField(
        value = city?.label ?: query,
        onValueChange = onQuery, label = { Text("Birthplace") },
        placeholder = { Text("Search cities offline") },
        singleLine = true, modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
        trailingIcon = if (city != null) {
            { TextButton(onClick = { onQuery("") }) { Text("Clear") } }
        } else null
    )
    val results = matches
    when {
        city != null -> BodyCopy(city.zoneId)
        failed -> InlineNotice("The offline city database is unavailable.")
        searching && results == null -> BodyCopy("Searching cities…")
        results?.isEmpty() == true -> BodyCopy("No cities match. Try a nearby city or a shorter spelling.")
        results != null -> results.forEach { match ->
            TextButton(onClick = { onCity(match); focus.clearFocus() }, modifier = Modifier.fillMaxWidth()) {
                Text(match.label, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ColumnScope.ChartResults(chart: NatalChart, request: ChartInput) {
    val sun = chart.positions.firstOrNull { it.name == "Sun" }
    val moon = chart.positions.firstOrNull { it.name == "Moon" }
    val title = remember { BringIntoViewRequester() }
    LaunchedEffect(request) {
        withFrameNanos { }
        title.bringIntoView()
    }
    GlassPanel {
        Box(Modifier.bringIntoViewRequester(title)) { Eyebrow("THE NATAL WHEEL  /  TROPICAL") }
        SerifTitle(request.city.name)
        BodyCopy("${request.system.label} houses · ${request.instant.toString().replace("T", " ").removeSuffix("Z")} UTC")
        ZodiacWheel(chart)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            sun?.let { BodyCopy("Sun · ${zodiacSign(it.longitude)}") }
            moon?.let { BodyCopy("Moon · ${zodiacSign(it.longitude)}") }
            BodyCopy("Rising · ${chart.ascendant?.let(::zodiacSign) ?: "Unavailable"}")
        }
        chart.houseWarning?.let { InlineNotice(it) }
    }
    GlassPanel {
        Eyebrow("PLANETARY POSITIONS & ANGLES")
        chart.positions.forEach {
            ChartLine("${it.glyph} ${it.name}", zodiacPosition(it.longitude) + if (it.retrograde) " · Rx" else "")
        }
        ChartLine("Ascendant", chart.ascendant?.let(::zodiacPosition) ?: "Unavailable")
        ChartLine("Midheaven", chart.midheaven?.let(::zodiacPosition) ?: "Unavailable")
        BodyCopy("Rx indicates retrograde motion.")
    }
    if (chart.cusps.isNotEmpty()) {
        GlassPanel {
            Eyebrow("THE TWELVE HOUSES  /  ${request.system.label.uppercase(Locale.ROOT)}")
            chart.cusps.forEachIndexed { index, cusp -> ChartLine("${index + 1} · ${HouseThemes[index]}", zodiacPosition(cusp)) }
        }
    }
    GlassPanel {
        Eyebrow("MAJOR ASPECTS")
        if (chart.aspects.isEmpty()) BodyCopy("No major aspects are within the chart’s orbs.")
        chart.aspects.forEach {
            HorizontalDivider()
            Text("${it.first} ${it.name.lowercase(Locale.ROOT)} ${it.second}")
            BodyCopy("${String.format(Locale.getDefault(), "%.1f", it.orb)}° orb · ${it.interpretation}")
        }
    }
}

@Composable
private fun ChartLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.weight(1f))
        BodyCopy(value)
    }
}
