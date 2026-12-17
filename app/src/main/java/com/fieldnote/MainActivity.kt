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
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels

val Ink = Color(0xFF123B37)
val Teal = Color(0xFF006B59)
val Mint = Color(0xFFD9F5E8)
val Paper = Color(0xFFF5F7F3)
val Muted = Color(0xFF526863)
val Rust = Color(0xFFA23220)
val Corners = RoundedCornerShape(18.dp)

class MainActivity : ComponentActivity() {
    private val model by viewModels<VisitsViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Teal, background = Paper,
                onBackground = Ink, surface = Color.White, onSurface = Ink)) {
                Fieldnote(model)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Fieldnote(vm: VisitsViewModel) {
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
    BackHandler(draft != null) { vm.close() }
    Scaffold(Modifier.imePadding(), snackbarHost = { SnackbarHost(host) },
        bottomBar = {
            Button(
                onClick = { if (draft == null) vm.open() else vm.save() },
                enabled = !vm.saving, shape = Corners,
                modifier = Modifier.navigationBarsPadding().padding(18.dp).fillMaxWidth().height(56.dp)
            ) {
                Icon(if (draft == null) Icons.Default.Add else Icons.Default.Check, null)
                Spacer(Modifier.width(8.dp))
                Text(if (draft == null) "Log a visit" else if (vm.saving) "Saving…" else "Save visit", fontSize = 17.sp)
            }
        }) { inset ->
        Box(Modifier.padding(inset).fillMaxSize().padding(horizontal = 18.dp)) {
            if (draft == null) VisitsScreen(vm, failure) { settings = true }
            else LogVisitScreen(vm)
        }
    }
    if (settings) ModalBottomSheet(onDismissRequest = { settings = false }) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Sync settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Simulate server failure", Modifier.weight(1f))
                Switch(checked = failure, onCheckedChange = vm::simulate)
            }
            Text("When enabled, the local demo server rejects uploads. Your visits stay on this device.", color = Muted)
            OutlinedButton({ settings = false; vm.retry() }, Modifier.fillMaxWidth()) { Text("Retry now") }
        }
    }
}
