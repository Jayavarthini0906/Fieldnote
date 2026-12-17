package com.fieldnote

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.text.format.DateFormat
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import java.time.Instant
import java.time.format.DateTimeFormatter

enum class VisitFilter(val label: String) {
    ALL("All"), OUTSTANDING("To sync"), SYNCED("Synced");

    fun includes(visit: Visit) = when (this) {
        ALL -> true
        OUTSTANDING -> visit.syncStatus != SyncStatus.SYNCED
        SYNCED -> visit.syncStatus == SyncStatus.SYNCED
    }
}

@Composable
fun VisitsScreen(vm: VisitsViewModel, failure: Boolean, settings: () -> Unit) {
    val online by vm.online.collectAsStateWithLifecycle()
    val journal by vm.journal.collectAsStateWithLifecycle()
    val data = journal
    if (data == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else {
        JournalPage(data, online, failure, settings, vm::retry)
    }
}

@Composable
fun JournalPage(data: Journal, online: Boolean, failure: Boolean, settings: () -> Unit, retry: () -> Unit) {
    val visits = data.visits
    var filter by rememberSaveable(data.day.date) { mutableStateOf(VisitFilter.ALL) }
    val visible = remember(visits, filter) { visits.filter(filter::includes) }
    val synced = visits.count { it.syncStatus == SyncStatus.SYNCED }
    val type = MaterialTheme.typography
    val accent = MaterialTheme.colorScheme.primary
    val locale = LocalConfiguration.current.locales[0]
    val is24 = DateFormat.is24HourFormat(LocalContext.current)
    val timeFormat = remember(locale, is24) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, if (is24) "Hm" else "hm"), locale)
    }
    val date = remember(data.day, locale) {
        data.day.date.format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"), locale))
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val scale = LocalDensity.current.fontScale
        val large = maxWidth < 300.dp * scale
        val stacked = maxWidth < 232.dp * scale
        val width = maxWidth
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!large) {
                        Icon(painterResource(R.drawable.book_logo), null, Modifier.size(24.dp), tint = accent)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text("Fieldnote", Modifier.weight(1f), style = if (stacked) type.titleLarge else type.headlineSmall, color = accent)
                    if (!stacked) {
                        Box(Modifier.size(8.dp).background(if (online) Green else Rust, CircleShape))
                        Text(if (online) "Online" else "Offline", Modifier.padding(start = 6.dp, end = 4.dp),
                            style = type.labelMedium, color = Muted)
                    }
                    IconButton(settings) { Icon(Icons.Default.Settings, "Sync settings", Modifier.size(22.dp)) }
                }
                HorizontalDivider(color = Rule)
                Row(Modifier.padding(top = 18.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(date, color = Muted, style = type.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text("Today’s visits", Modifier.semantics { heading() }, style = type.headlineLarge,
                            fontSize = if (width < 370.dp || large) 30.sp else 34.sp)
                    }
                    if (!large && visits.isNotEmpty()) {
                        Storefront(Modifier.width((width * .35f).coerceAtMost(142.dp)).aspectRatio(150f / 116))
                    }
                }
                if (!online) {
                    Text("Offline · Visits saved on this phone.",
                        Modifier.fillMaxWidth().padding(bottom = 12.dp).background(Color(0xFFFFEBC6), Corners)
                            .padding(14.dp), style = type.bodyMedium)
                }
                if (failure) {
                    Row(Modifier.fillMaxWidth().clip(Corners).background(Color(0xFFFFEDE4))
                        .clickable(onClickLabel = "Open sync settings", onClick = settings)
                        .heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(painterResource(R.drawable.alert), null, Modifier.size(20.dp), tint = Rust)
                        Text("Failure simulation is on", Modifier.weight(1f), style = type.labelMedium, color = Rust)
                        if (!stacked) Text("Manage", style = type.labelMedium, color = Rust)
                    }
                }
                if (visits.isNotEmpty()) {
                    FilterBar(filter, visits.size, synced, large, stacked) { filter = it }
                }
            }
            if (visits.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Storefront(Modifier.width(172.dp).aspectRatio(150f / 116))
                    Spacer(Modifier.height(20.dp))
                    Text("First stop of the day?", style = type.headlineSmall)
                    Text("Tap Log a visit to add your first shop.", color = Muted, style = type.bodyMedium)
                }
            } else if (visible.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (filter == VisitFilter.OUTSTANDING) "Everything’s synced" else "No synced visits yet",
                        style = type.titleLarge)
                    TextButton({ filter = VisitFilter.ALL }) { Text("Show all visits") }
                }
            }
            if (online && !failure && visible.any { it.syncStatus == SyncStatus.FAILED }) item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Auto-retry scheduled", Modifier.weight(1f),
                        style = type.bodySmall, color = Muted)
                    TextButton(retry) { Text("Retry now") }
                }
            }
            items(visible, key = { it.id }) { visit ->
                val local = Instant.ofEpochMilli(visit.createdAt).atZone(data.day.zone)
                VisitRow(visit, local.format(timeFormat), large)
                HorizontalDivider(color = Rule)
            }
        }
    }
}

@Composable
private fun FilterBar(
    current: VisitFilter, total: Int, synced: Int, large: Boolean, stacked: Boolean,
    change: (VisitFilter) -> Unit
) {
    val counts = listOf(total, total - synced, synced)
    val accent = MaterialTheme.colorScheme.primary
    val type = MaterialTheme.typography
    @Composable fun option(filter: VisitFilter, modifier: Modifier) {
        val active = current == filter
        val color = if (active) accent else Muted
        val count = counts[filter.ordinal].toString()
        Column(modifier.clip(Corners).selectable(active, role = Role.Tab) { change(filter) }
            .heightIn(min = 52.dp).padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (large) {
                Text(filter.label, color = color, style = type.labelMedium)
                Text(count, color = color, style = type.titleSmall)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(filter.label, color = color, style = type.titleSmall)
                    Text(count, Modifier.background(if (active) accent else Color(0xFFEDEBE5), CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                        color = if (active) Color.White else Ink, style = type.labelMedium)
                }
            }
        }
    }
    if (stacked) {
        var expanded by remember { mutableStateOf(false) }
        Box(Modifier.padding(vertical = 8.dp)) {
            OutlinedButton({ expanded = true }, Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = Corners) {
                Text("${current.label} (${counts[current.ordinal]})", Modifier.weight(1f))
                Icon(Icons.Default.ArrowDropDown, "Filter visits")
            }
            DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
                VisitFilter.entries.forEach { filter ->
                    DropdownMenuItem(
                        text = { Text(filter.label) },
                        trailingIcon = { Text(counts[filter.ordinal].toString()) },
                        onClick = { change(filter); expanded = false }
                    )
                }
            }
        }
    } else {
        Row(Modifier.selectableGroup()) {
            VisitFilter.entries.forEach { filter ->
                Column(Modifier.weight(1f)) {
                    option(filter, Modifier.fillMaxWidth())
                    Box(Modifier.fillMaxWidth().height(3.dp).background(
                        if (filter == current) accent else Color.Transparent, CircleShape))
                }
            }
        }
    }
    HorizontalDivider(color = Rule)
}

@Composable
private fun VisitRow(visit: Visit, time: String, large: Boolean) {
    val type = MaterialTheme.typography
    Row(Modifier.fillMaxWidth().padding(vertical = 17.dp).semantics(mergeDescendants = true) {}) {
        if (!large) {
            OutcomeMark(visit.outcome)
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (large) {
                Text(visit.shopName, style = type.titleMedium)
                Text(time, style = type.bodySmall, color = Muted)
                Text(visit.outcome.label, style = type.bodyMedium)
                SyncLabel(visit.syncStatus)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(visit.shopName, Modifier.weight(1f).padding(end = 8.dp), style = type.titleMedium)
                    Text(time, color = Muted, style = type.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(visit.outcome.label, Modifier.weight(1f), color = Muted, style = type.bodyMedium)
                    SyncLabel(visit.syncStatus)
                }
            }
            if (visit.note.isNotEmpty()) Text(visit.note, Modifier.padding(top = 4.dp), color = Ink, style = type.bodyMedium)
            visit.photo?.let { ShopPhoto(it) }
            visit.lastError?.let { Text(it, color = Rust, style = type.bodySmall) }
        }
    }
}
