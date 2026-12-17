package com.fieldnote

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import java.util.UUID

private fun photoFile(context: Context, name: String) = File(context.filesDir, "shops/$name")

@Composable
fun ShopPhoto(name: String) {
    val file = photoFile(LocalContext.current, name)
    var missing by remember(name) { mutableStateOf(false) }
    if (missing) Text("Photo unavailable", color = Muted)
    else AsyncImage(file, "Shop front", Modifier.fillMaxWidth().height(156.dp).clip(Corners),
        contentScale = ContentScale.Crop, onError = { missing = true })
}

@Composable
fun PhotoField(current: String?, enabled: Boolean, attach: (String?) -> Unit) {
    val context = LocalContext.current
    var pending by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf(false) }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        pending?.let { name ->
            val file = photoFile(context, name)
            if (ok && file.length() > 0L) attach(name)
            else {
                file.delete()
                error = ok
            }
        }
        pending = null
    }
    current?.let { ShopPhoto(it) }
    Row {
        OutlinedButton(enabled = enabled, modifier = Modifier.weight(1f).heightIn(min = 50.dp),
            shape = Corners, border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary), onClick = {
            error = false
            val name = "${UUID.randomUUID()}.jpg"
            val file = photoFile(context, name)
            try {
                file.parentFile?.mkdirs()
                pending = name
                camera.launch(FileProvider.getUriForFile(context, "${context.packageName}.photos", file))
            } catch (_: Exception) {
                pending = null
                error = true
            }
        }) {
            Icon(painterResource(R.drawable.camera), null, Modifier.size(21.dp))
            Spacer(Modifier.width(9.dp))
            Text(if (current == null) "Add shop photo" else "Retake photo")
        }
        if (current != null) TextButton({ attach(null) }, enabled = enabled) { Text("Remove") }
    }
    if (error) Text("Couldn’t capture a photo. You can still save the visit.", color = Rust)
}
