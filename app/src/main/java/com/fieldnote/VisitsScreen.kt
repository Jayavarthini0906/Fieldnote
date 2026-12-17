package com.fieldnote

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.format.DateTimeFormatter

@Composable
fun VisitsScreen(vm: VisitsViewModel, failure: Boolean, settings: () -> Unit) {
    val online by vm.online.collectAsStateWithLifecycle()
    val journal by vm.journal.collectAsStateWithLifecycle()
    val data = journal ?: return CircularProgressIndicator()
    val visits = data.visits
    val synced = visits.count { it.syncStatus == SyncStatus.SYNCED }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 8.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, null, tint = Teal)
                Text("Fieldnote", Modifier.padding(start = 6.dp).weight(1f), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(if (online) "● Online" else "● Offline", fontSize = 13.sp, color = if (online) Teal else Rust)
                IconButton(settings) { Icon(Icons.Default.Settings, "Sync settings") }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Ink, RoundedCornerShape(24.dp)).padding(21.dp)) {
                Text(data.day.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), color = Mint, fontSize = 14.sp)
                Text("Today’s visits", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 28.sp)
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("Total" to visits.size, "Synced" to synced, "Unsynced" to visits.size - synced).forEach { (title, count) ->
                        Column {
                            Text(count.toString(), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Text(title, color = Mint, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        if (!online) item { Text("Offline · Your visits will sync when connected.", color = Muted) }
        if (failure) item { TextButton(settings) { Text("Server failure simulation is on", color = Rust) } }
        if (visits.isEmpty()) item {
            Column(Modifier.fillMaxWidth().padding(vertical = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Place, null, Modifier.background(Mint, Corners).padding(18.dp).size(32.dp), tint = Teal)
                Spacer(Modifier.height(18.dp))
                Text("No visits yet today", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Tap Log a visit to add your first stop.", color = Muted, fontSize = 14.sp)
            }
        } else item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Visit log", Modifier.weight(1f), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                if (visits.any { it.syncStatus == SyncStatus.FAILED }) {
                    TextButton(vm::retry) { Text("Retry now") }
                }
            }
        }
        items(visits, key = { it.id }) { visit ->
            val time = Instant.ofEpochMilli(visit.createdAt).atZone(data.day.zone)
            VisitCard(visit, time.format(DateTimeFormatter.ofPattern("h:mm a")))
        }
    }
}

@Composable
private fun VisitCard(visit: Visit, time: String) {
    val (status, tint) = when (visit.syncStatus) {
        SyncStatus.PENDING -> "◷ Pending" to Color(0xFF805000)
        SyncStatus.SYNCING -> "↻ Syncing" to Color(0xFF1F57A2)
        SyncStatus.SYNCED -> "✓ Synced" to Teal
        SyncStatus.FAILED -> "! Failed" to Rust
    }
    Column(Modifier.fillMaxWidth().background(Color.White, Corners).padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row {
            Text(visit.shopName, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(time, color = Muted, fontSize = 13.sp)
        }
        visit.photo?.let { ShopPhoto(it) }
        if (visit.note.isNotEmpty()) Text(visit.note, color = Muted)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(visit.outcome.label, Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(status, Modifier.background(tint.copy(alpha = .09f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 3.dp),
                color = tint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        visit.lastError?.let { Text("$it · Will retry", color = Rust, fontSize = 13.sp) }
    }
}
