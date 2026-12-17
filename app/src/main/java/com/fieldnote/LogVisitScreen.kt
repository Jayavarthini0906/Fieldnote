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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardCapitalization

@Composable
fun LogVisitScreen(vm: VisitsViewModel) {
    val name by vm.name.collectAsStateWithLifecycle()
    val note by vm.note.collectAsStateWithLifecycle()
    val selected by vm.outcome.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(vm::close) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Log a visit", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(name, vm::name, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Shop name *") }, shape = Corners, enabled = !vm.saving,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
        Text("Visit outcome *", fontWeight = FontWeight.SemiBold)
        Outcome.entries.chunked(2).forEach { options ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEach { option ->
                    val active = selected == option
                    Surface(selected = active, onClick = { vm.choose(option) },
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp), shape = Corners,
                        color = if (active) Mint else Color.White,
                        border = BorderStroke(1.dp, if (active) Teal else Color(0xFFD5DFDB))) {
                        Box(Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                            Text((if (active) "✓ " else "") + option.label, fontSize = 14.sp, color = Ink)
                        }
                    }
                }
            }
        }
        OutlinedTextField(note, vm::note, Modifier.fillMaxWidth(), label = { Text("Notes (optional)") },
            minLines = 4, maxLines = 7, shape = Corners, enabled = !vm.saving,
            supportingText = { Text("${note.length}/500") })
        val photo by vm.photo.collectAsStateWithLifecycle()
        PhotoField(photo, !vm.saving, vm::attach)
        vm.error?.let { Text(it, color = Rust) }
        Text("Saved on your phone, even offline.", color = Muted, fontSize = 14.sp)
    }
}
