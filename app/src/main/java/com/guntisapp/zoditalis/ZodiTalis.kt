package com.guntisapp.zoditalis

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.layout.DisplayFeature
import androidx.window.layout.FoldingFeature
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.ZoneOffset

private enum class Section(val title: String) {
    PROFILE("Profile"), CHART("Birth chart"), COMPATIBILITY("Compatibility")
}

@Composable
internal fun ZodiTalis(features: List<DisplayFeature>) {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("appearance", Context.MODE_PRIVATE) }
    var atmosphere by remember { mutableStateOf(
        Atmosphere.entries.firstOrNull { it.name == preferences.getString("atmosphere", null) }
            ?: Atmosphere.MIDNIGHT
    ) }
    var section by rememberSaveable { mutableStateOf(Section.PROFILE) }
    var profileDate by rememberSaveable { mutableStateOf<String?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val stateHolder = rememberSaveableStateHolder()
    val birthDate = profileDate?.let(LocalDate::parse)
    val fold = features.filterIsInstance<FoldingFeature>().firstOrNull {
        it.isSeparating || it.occlusionType == FoldingFeature.OcclusionType.FULL
    }

    CosmicTheme(atmosphere) {
        Box(Modifier.fillMaxSize()) {
            NightSky()
            Column(
                Modifier.align(Alignment.TopCenter).widthIn(max = 1440.dp).fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing).imePadding()
            ) {
                if (fold?.orientation != FoldingFeature.Orientation.VERTICAL) {
                    AppHeader(section, { section = it }, { showSettings = true })
                }
                stateHolder.SaveableStateProvider(section.name) {
                    val foldedHeader: @Composable ColumnScope.() -> Unit = {
                        if (fold?.orientation == FoldingFeature.Orientation.VERTICAL) {
                            AppHeader(section, { section = it }, { showSettings = true })
                        }
                    }
                    when (section) {
                        Section.PROFILE -> ProfileScreen(fold, birthDate, { profileDate = it.toString() },
                            { section = Section.CHART }, foldedHeader)
                        Section.CHART -> BirthChartScreen(fold, birthDate, foldedHeader)
                        Section.COMPATIBILITY -> CompatibilityScreen(fold, birthDate, foldedHeader)
                    }
                }
            }
        }
        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                title = { SerifTitle("Your atmosphere") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BodyCopy("Choose the glow that feels like yours. Only your appearance preference is saved; birth details aren’t uploaded or kept as a profile.")
                        Atmosphere.entries.forEach { option ->
                            FilterChip(selected = atmosphere == option, onClick = {
                                atmosphere = option
                                preferences.edit().putString("atmosphere", option.name).apply()
                            }, label = { Text(option.title) })
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done") } }
            )
        }
    }
}

@Composable
private fun AppHeader(section: Section, onSection: (Section) -> Unit, onSettings: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text("✦  ZodiTalis", fontFamily = FontFamily.Serif, fontSize = 25.sp, color = Ivory)
            TextButton(onClick = onSettings) { Text("Style") }
        }
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Section.entries.forEach { item ->
                FilterChip(selected = section == item, onClick = { onSection(item) }, label = { Text(item.title) })
            }
        }
    }
}

@Composable
internal fun CosmicPanes(
    fold: FoldingFeature?,
    primary: @Composable ColumnScope.() -> Unit,
    secondary: @Composable ColumnScope.() -> Unit
) {
    val density = LocalDensity.current
    var origin by remember { mutableStateOf(Offset.Zero) }
    val leftScroll = rememberScrollState()
    val rightScroll = rememberScrollState()
    val stackedScroll = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInWindow() }) {
        val w = maxWidth
        val h = maxHeight
        val inWindow = fold?.bounds
        val vertical = fold?.orientation == FoldingFeature.Orientation.VERTICAL
        val start = inWindow?.let { with(density) {
            (if (vertical) it.left - origin.x else it.top - origin.y).toDp()
        } }
        val end = inWindow?.let { with(density) {
            (if (vertical) it.right - origin.x else it.bottom - origin.y).toDp()
        } }
        val extent = if (vertical) w else h
        if (start != null && end != null && start > 0.dp && end < extent) {
            val split = start >= (if (vertical) 255.dp else 150.dp) &&
                extent - end >= (if (vertical) 255.dp else 150.dp)
            if (split && vertical) {
                Row {
                    Pane(Modifier.width(start).fillMaxHeight().verticalScroll(leftScroll), primary)
                    Box(Modifier.width(end - start))
                    Pane(Modifier.weight(1f).fillMaxHeight().verticalScroll(rightScroll), secondary)
                }
            } else if (split) {
                Column {
                    Pane(Modifier.fillMaxWidth().height(start).verticalScroll(leftScroll), primary)
                    Box(Modifier.height(end - start))
                    Pane(Modifier.fillMaxWidth().weight(1f).verticalScroll(rightScroll), secondary)
                }
            } else {
                val useStart = start >= extent - end
                val alignment = if (vertical) {
                    if (useStart) Alignment.TopStart else Alignment.TopEnd
                } else {
                    if (useStart) Alignment.TopStart else Alignment.BottomStart
                }
                val available = if (useStart) start else extent - end
                val size = if (vertical) Modifier.width(available).fillMaxHeight()
                    else Modifier.fillMaxWidth().height(available)
                Pane(Modifier.align(alignment).then(size).verticalScroll(stackedScroll)) {
                    primary()
                    secondary()
                }
            }
        } else if (w >= 700.dp) {
            Row(Modifier.fillMaxSize()) {
                Pane(Modifier.weight(.88f).fillMaxHeight().verticalScroll(leftScroll), primary)
                Pane(Modifier.weight(1.12f).fillMaxHeight().verticalScroll(rightScroll), secondary)
            }
        } else {
            Pane(Modifier.align(Alignment.TopCenter).widthIn(max = 560.dp).fillMaxSize()
                .verticalScroll(stackedScroll)) {
                primary()
                secondary()
            }
        }
    }
}

@Composable
private fun Pane(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
}

@Composable
internal fun DateInput(label: String, date: LocalDate?, onDate: (LocalDate) -> Unit) {
    val context = LocalContext.current
    val today = LocalDate.now()
    OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
        val initial = date ?: today.minusYears(25)
        DatePickerDialog(context, { _, year, month, day -> onDate(LocalDate.of(year, month + 1, day)) },
            initial.year, initial.monthValue - 1, initial.dayOfMonth).apply {
            datePicker.maxDate = System.currentTimeMillis()
            show()
        }
    }) {
        Text(date?.let { "$label · ${it.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))}" }
            ?: "Choose $label")
    }
}

@Composable
internal fun TimeInput(time: LocalTime?, onTime: (LocalTime) -> Unit) {
    val context = LocalContext.current
    OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
        TimePickerDialog(context, { _, hour, minute -> onTime(LocalTime.of(hour, minute)) },
            time?.hour ?: 12, time?.minute ?: 0, DateFormat.is24HourFormat(context)).show()
    }) {
        Text(time?.let { "Local time · ${it.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))}" }
            ?: "Choose exact local time")
    }
}

internal fun utcOffset(offset: ZoneOffset): String = "UTC${if (offset == ZoneOffset.UTC) "+00:00" else offset.id}"

@Composable
internal fun PrimaryAction(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(text) }
}

@Composable
internal fun InlineNotice(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
}
