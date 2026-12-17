package com.fieldnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.foundation.selection.toggleable
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    private val model by viewModels<VisitsViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val selected by model.palette.collectAsStateWithLifecycle()
            val palette = Palette.entries.find { it.name == selected } ?: Palette.Indigo
            JournalTheme(palette) { Fieldnote(model, palette) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Fieldnote(vm: VisitsViewModel, palette: Palette) {
    val draft by vm.draft.collectAsStateWithLifecycle()
    val failure by vm.failure.collectAsStateWithLifecycle()
    var settings by rememberSaveable { mutableStateOf(false) }
    val host = remember { SnackbarHostState() }
    LaunchedEffect(vm.message) {
        vm.message?.let {
            host.showSnackbar(it)
            vm.notified()
        }
    }
    val focus = LocalFocusManager.current
    var confirmDiscard by rememberSaveable(draft) { mutableStateOf(false) }
    fun leaveForm() {
        if (vm.saving) return
        focus.clearFocus()
        if (vm.hasChanges()) confirmDiscard = true else vm.close()
    }
    BackHandler(draft != null) { leaveForm() }
    if (confirmDiscard && draft != null) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Discard this visit?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("This visit has not been saved. You can go back and finish it.") },
            confirmButton = { TextButton({ confirmDiscard = false }) { Text("Keep editing") } },
            dismissButton = {
                TextButton({ confirmDiscard = false; vm.close() }) { Text("Discard", color = Rust) }
            }
        )
    }
    Scaffold(
        modifier = Modifier.imePadding(),
        snackbarHost = { SnackbarHost(host) },
        bottomBar = {
            Column(Modifier.navigationBarsPadding().fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalDivider(color = Rule)
                if (draft != null) vm.error?.let {
                    Text(it, Modifier.padding(horizontal = 20.dp).padding(top = 8.dp), color = Rust, style = MaterialTheme.typography.bodyMedium)
                }
                Button(
                    onClick = {
                        focus.clearFocus()
                        if (draft == null) vm.open() else vm.save()
                    },
                    enabled = !vm.saving, shape = Corners,
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp).heightIn(min = 54.dp)
                ) {
                    Icon(if (draft == null) Icons.Default.Add else Icons.Default.Check, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (draft == null) "Log a visit" else if (vm.saving) "Saving…" else "Save visit")
                }
            }
        }
    ) { inset ->
        Box(Modifier.padding(inset).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = 600.dp).fillMaxSize().padding(horizontal = 20.dp)) {
                if (draft == null) VisitsScreen(vm, failure) { settings = true }
                else LogVisitScreen(vm, ::leaveForm)
            }
        }
    }
    if (settings) ModalBottomSheet(
        onDismissRequest = { settings = false },
        containerColor = Paper, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Journal colour", style = MaterialTheme.typography.headlineSmall)
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Palette.entries.forEach { option ->
                    val selected = palette == option
                    Column(Modifier.weight(1f)
                        .background(if (selected) option.wash else Paper, Corners)
                        .border(1.dp, if (selected) option.accent else Rule, Corners)
                        .selectable(selected, role = Role.RadioButton) { vm.usePalette(option.name) }
                        .padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(28.dp).background(option.accent, CircleShape), contentAlignment = Alignment.Center) {
                            if (selected) Icon(Icons.Default.Check, null, Modifier.size(18.dp), Color.White)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(option.name, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            HorizontalDivider(color = Rule)
            Text("Sync settings", style = MaterialTheme.typography.headlineSmall)
            Row(Modifier.fillMaxWidth().toggleable(failure, role = Role.Switch, onValueChange = vm::simulate)
                .heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Simulate server failure", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                Switch(checked = failure, onCheckedChange = null)
            }
            Text("The demo server will reject uploads. Your visits stay on this phone.",
                style = MaterialTheme.typography.bodyMedium, color = Muted)
            Button({ settings = false; vm.retry() }, Modifier.fillMaxWidth().heightIn(min = 50.dp), shape = Corners) {
                Text("Retry now")
            }
        }
    }
}
