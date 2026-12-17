package com.fieldnote

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

val Outcome.icon: Int get() = when (this) {
    Outcome.ORDER -> R.drawable.order
    Outcome.FOLLOW_UP -> R.drawable.follow_up
    Outcome.CLOSED -> R.drawable.closed
    Outcome.NO_ORDER -> R.drawable.no_order
}

@Composable
fun OutcomeMark(outcome: Outcome) {
    val (foreground, background) = when (outcome) {
        Outcome.ORDER -> Green to Color(0xFFDEF0E4)
        Outcome.FOLLOW_UP -> Color(0xFF905210) to Color(0xFFFAEACB)
        Outcome.CLOSED -> Color(0xFF675F70) to Color(0xFFEEE9EF)
        Outcome.NO_ORDER -> Color(0xFF4C6382) to Color(0xFFE3EBF4)
    }
    Box(Modifier.size(42.dp).background(background, Corners), contentAlignment = Alignment.Center) {
        Icon(painterResource(outcome.icon), null, Modifier.size(23.dp), tint = foreground)
    }
}

@Composable
fun SyncLabel(status: SyncStatus) {
    val (label, icon, tint) = when (status) {
        SyncStatus.PENDING -> Triple("Pending", R.drawable.waiting, Color(0xFF805000))
        SyncStatus.SYNCING -> Triple("Syncing", null, MaterialTheme.colorScheme.primary)
        SyncStatus.SYNCED -> Triple("Synced", R.drawable.synced, Green)
        SyncStatus.FAILED -> Triple("Failed", R.drawable.alert, Rust)
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (icon != null) Icon(painterResource(icon), null, Modifier.size(16.dp), tint = tint)
        else CircularProgressIndicator(Modifier.size(14.dp), color = tint, strokeWidth = 2.dp)
        Text(label, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}
