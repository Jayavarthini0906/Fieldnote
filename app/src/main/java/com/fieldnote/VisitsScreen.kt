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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalDensity
import java.time.Instant
import java.time.format.DateTimeFormatter

@Composable
fun VisitsScreen(vm: VisitsViewModel, failure: Boolean, settings: () -> Unit) {
    val online by vm.online.collectAsStateWithLifecycle()
    val journal by vm.journal.collectAsStateWithLifecycle()
    val data = journal ?: return CircularProgressIndicator()
    val visits = data.visits
    val synced = visits.count { it.syncStatus == SyncStatus.SYNCED }
    val accent = MaterialTheme.colorScheme.primary
    val type = MaterialTheme.typography
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Fieldnote", Modifier.weight(1f), style = type.headlineSmall, color = accent)
                Box(Modifier.size(7.dp).background(if (online) Green else Rust, CircleShape))
                Text(if (online) "Online" else "Offline", Modifier.padding(start = 6.dp, end = 4.dp),
                    style = type.labelMedium, color = Muted)
                IconButton(settings) { Icon(Icons.Default.Settings, "Sync settings", Modifier.size(22.dp)) }
            }
            HorizontalDivider(color = Rule)
            BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 22.dp)) {
                val available = maxWidth
                val compact = available < 325.dp || LocalDensity.current.fontScale > 1.15f
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(data.day.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                            color = accent, style = type.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text("Today’s visits", style = type.headlineLarge,
                            fontSize = if (available < 370.dp) 30.sp else 34.sp)
                    }
                    if (!compact && visits.isNotEmpty()) {
                        Storefront(Modifier.width((available * .31f).coerceAtMost(140.dp)).aspectRatio(150f / 116))
                    }
                }
            }
            if (visits.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer, Corners)
                    .padding(horizontal = 4.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Count("Visits", visits.size)
                    VerticalDivider(Modifier.height(28.dp), color = accent.copy(alpha = .22f))
                    Count("Synced", synced)
                    VerticalDivider(Modifier.height(28.dp), color = accent.copy(alpha = .22f))
                    Count("Unsynced", visits.size - synced)
                }
            }
        }
        if (!online) item {
            Text("Offline · Visits will sync when you reconnect.", Modifier.padding(top = 12.dp),
                color = Muted, style = type.bodyMedium)
        }
        if (failure) item { TextButton(settings) { Text("Server failure simulation is on", color = Rust) } }
        if (visits.isEmpty()) item {
            Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Storefront(Modifier.width(166.dp).aspectRatio(150f / 116))
                Spacer(Modifier.height(22.dp))
                Text("First stop of the day?", style = type.headlineSmall)
                Text("Log a visit when you’re ready.", color = Muted, style = type.bodyMedium)
            }
        } else item {
            Row(Modifier.padding(top = 14.dp).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Visit log", Modifier.weight(1f), style = type.titleLarge)
                if (visits.any { it.syncStatus == SyncStatus.FAILED }) {
                    TextButton(vm::retry) { Text("Retry now") }
                }
            }
            HorizontalDivider(color = Rule)
        }
        items(visits, key = { it.id }) { visit ->
            val local = Instant.ofEpochMilli(visit.createdAt).atZone(data.day.zone)
            VisitRow(visit, local.format(DateTimeFormatter.ofPattern("h:mm a")))
            HorizontalDivider(color = Rule)
        }
    }
}

@Composable
private fun RowScope.Count(label: String, value: Int) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun VisitRow(visit: Visit, time: String) {
    val (status, tint) = when (visit.syncStatus) {
        SyncStatus.PENDING -> "◷ Pending" to Color(0xFF805000)
        SyncStatus.SYNCING -> "↻ Syncing" to Color(0xFF1F57A2)
        SyncStatus.SYNCED -> "✓ Synced" to Green
        SyncStatus.FAILED -> "! Failed" to Rust
    }
    val type = MaterialTheme.typography
    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Text(visit.shopName, Modifier.weight(1f).padding(end = 10.dp), style = type.titleMedium)
            Text(time, Modifier.padding(top = 3.dp), color = Muted, style = type.bodySmall)
        }
        visit.photo?.let { ShopPhoto(it) }
        if (visit.note.isNotEmpty()) Text(visit.note, color = Muted, style = type.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(visit.outcome.label, Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, style = type.titleSmall)
            Text(status, color = tint, style = type.labelMedium)
        }
        visit.lastError?.let { Text("$it · Will retry", color = Rust, style = type.bodySmall) }
    }
}
