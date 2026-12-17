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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.input.KeyboardCapitalization

@Composable
fun LogVisitScreen(vm: VisitsViewModel) {
    val name by vm.name.collectAsStateWithLifecycle()
    val note by vm.note.collectAsStateWithLifecycle()
    val selected by vm.outcome.collectAsStateWithLifecycle()
    val photo by vm.photo.collectAsStateWithLifecycle()
    val type = MaterialTheme.typography
    val accent = MaterialTheme.colorScheme.primary
    val fieldColors = OutlinedTextFieldDefaults.colors(
        unfocusedBorderColor = Color(0xFFC5C2BA),
        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(vm::close, enabled = !vm.saving) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Log a visit", Modifier.weight(1f), style = type.headlineSmall)
        }
        HorizontalDivider(Modifier.padding(top = 6.dp), color = Rule)
        Spacer(Modifier.height(22.dp))
        Text("Shop name", style = type.titleSmall)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(name, vm::name, Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text("Enter shop name") }, shape = Corners, enabled = !vm.saving,
            colors = fieldColors, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
        Spacer(Modifier.height(22.dp))
        Text("Visit outcome", style = type.titleSmall)
        Column(Modifier.selectableGroup()) {
            Outcome.entries.chunked(2).forEach { options ->
                Row(Modifier.padding(top = 9.dp).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { option ->
                        val active = selected == option
                        Surface(selected = active, onClick = { vm.choose(option) }, enabled = !vm.saving,
                            modifier = Modifier.weight(1f).heightIn(min = 54.dp).fillMaxHeight(), shape = Corners,
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else Color.White,
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) accent else Rule)) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(18.dp).border(1.dp, if (active) accent else Muted, CircleShape),
                                    contentAlignment = Alignment.Center) {
                                    if (active) Box(Modifier.size(10.dp).background(accent, CircleShape))
                                }
                                Spacer(Modifier.width(9.dp))
                                Text(option.label, color = if (active) accent else Ink, style = type.titleSmall)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Notes", style = type.titleSmall)
            Text("  (optional)", Modifier.weight(1f), color = Muted, style = type.bodySmall)
            Text("${note.length}/500", style = type.bodySmall, color = Muted)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(note, vm::note, Modifier.fillMaxWidth(), placeholder = { Text("What should you remember?") },
            minLines = 3, maxLines = 7, shape = Corners, enabled = !vm.saving, colors = fieldColors,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
        Spacer(Modifier.height(14.dp))
        PhotoField(photo, !vm.saving, vm::attach)
        Spacer(Modifier.height(14.dp))
        Text("You can save this visit offline.", color = Muted, style = type.bodySmall)
    }
}
