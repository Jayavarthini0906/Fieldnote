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
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.ImeAction

@Composable
fun LogVisitScreen(vm: VisitsViewModel, back: () -> Unit) {
    val name by vm.name.collectAsStateWithLifecycle()
    val note by vm.note.collectAsStateWithLifecycle()
    val selected by vm.outcome.collectAsStateWithLifecycle()
    val photo by vm.photo.collectAsStateWithLifecycle()
    val type = MaterialTheme.typography
    val fieldColors = OutlinedTextFieldDefaults.colors(
        unfocusedBorderColor = Color(0xFFA6A39A),
        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
    )
    val missingName = vm.invalidAttempts > 0 && name.isBlank()
    val missingOutcome = vm.invalidAttempts > 0 && selected == null
    val scroll = rememberScrollState()
    val focus = LocalFocusManager.current
    val shop = remember { FocusRequester() }
    LaunchedEffect(vm.invalidAttempts) {
        if (vm.invalidAttempts > 0) {
            scroll.scrollTo(0)
            if (missingName) shop.requestFocus()
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(back, enabled = !vm.saving) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Log a visit", Modifier.weight(1f).semantics { heading() }, style = type.headlineSmall)
        }
        HorizontalDivider(Modifier.padding(top = 6.dp), color = Rule)
        Spacer(Modifier.height(22.dp))
        Text("Shop name", style = type.titleSmall)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(name, vm::name, Modifier.fillMaxWidth().focusRequester(shop)
            .semantics { contentDescription = "Shop name" }, singleLine = true,
            placeholder = { Text("Enter shop name") }, shape = Corners, enabled = !vm.saving,
            isError = missingName, colors = fieldColors,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done))
        if (missingName) FieldError("Enter a shop name.")
        Spacer(Modifier.height(22.dp))
        Text("Visit outcome", style = type.titleSmall)
        if (missingOutcome) FieldError("Choose an outcome.")
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 320.dp * LocalDensity.current.fontScale) 2 else 1
            Column(Modifier.selectableGroup()) {
                Outcome.entries.chunked(columns).forEach { options ->
                    Row(Modifier.padding(top = 10.dp).height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        options.forEach { option ->
                            OutcomeChoice(option, selected == option, !vm.saving) {
                                focus.clearFocus()
                                vm.choose(option)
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
        OutlinedTextField(note, vm::note, Modifier.fillMaxWidth().semantics { contentDescription = "Notes, optional" },
            placeholder = { Text("Add a reminder or next step") },
            minLines = 3, maxLines = 7, shape = Corners, enabled = !vm.saving, colors = fieldColors,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
        Spacer(Modifier.height(14.dp))
        PhotoField(photo, !vm.saving, vm::attach)
        Spacer(Modifier.height(14.dp))
        Text("You can save this visit offline.", color = Muted, style = type.bodySmall)
    }
}

@Composable
private fun FieldError(message: String) {
    Text(message, Modifier.padding(top = 5.dp).semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodyMedium, color = Rust)
}

@Composable
private fun RowScope.OutcomeChoice(option: Outcome, active: Boolean, enabled: Boolean, choose: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Row(Modifier.weight(1f).heightIn(min = 58.dp).fillMaxHeight()
        .clip(Corners).background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.White)
        .border(if (active) 2.dp else 1.dp, if (active) accent else Rule, Corners)
        .selectable(active, enabled, Role.RadioButton, choose)
        .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Icon(painterResource(if (active) R.drawable.synced else option.icon), null, Modifier.size(21.dp),
            tint = if (active) accent else Muted)
        Text(option.label, color = if (active) accent else Ink, style = MaterialTheme.typography.titleSmall)
    }
}
