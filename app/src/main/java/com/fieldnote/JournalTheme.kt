package com.fieldnote

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Ink = Color(0xFF24242A)
val Paper = Color(0xFFFBF9F3)
val Muted = Color(0xFF64635F)
val Rule = Color(0xFFDCD9CF)
val Rust = Color(0xFFA63723)
val Green = Color(0xFF24694F)
val Corners = RoundedCornerShape(12.dp)

enum class Palette(val accent: Color, val wash: Color) {
    Indigo(Color(0xFF354BA2), Color(0xFFE7EAF9)),
    Clay(Color(0xFF9A4226), Color(0xFFF8E7DC)),
    Pine(Color(0xFF205C48), Color(0xFFDDEFE5))
}

@OptIn(ExperimentalTextApi::class)
private fun face(id: Int, weight: Int, opticalSize: Float) = Font(
    resId = id, weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight), FontVariation.opticalSizing(opticalSize.sp)
    )
)

private val sans = FontFamily(
    face(R.font.dmsans, 400, 14f), face(R.font.dmsans, 500, 14f),
    face(R.font.dmsans, 600, 16f), face(R.font.dmsans, 700, 18f)
)
private val serif = FontFamily(face(R.font.fraunces, 600, 36f))

private fun style(size: Int, leading: Int, weight: Int = 400, display: Boolean = false) =
    TextStyle(fontFamily = if (display) serif else sans, fontWeight = FontWeight(weight),
        fontSize = size.sp, lineHeight = leading.sp, letterSpacing = if (display) (-0.8).sp else 0.sp)

private val type = Typography(
    headlineLarge = style(34, 40, 600, true),
    headlineSmall = style(25, 31, 600, true),
    titleLarge = style(21, 28, 600, true),
    titleMedium = style(18, 23, 700),
    titleSmall = style(15, 21, 600),
    bodyLarge = style(16, 23),
    bodyMedium = style(15, 21),
    bodySmall = style(13, 18),
    labelLarge = style(16, 22, 600),
    labelMedium = style(13, 18, 600),
    labelSmall = style(12, 16, 600)
)

@Composable
fun JournalTheme(palette: Palette, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = palette.accent, onPrimary = Color.White,
            primaryContainer = palette.wash, onPrimaryContainer = palette.accent,
            surface = Paper, surfaceContainerLow = Paper, onSurface = Ink,
            background = Paper, onBackground = Ink, onSurfaceVariant = Muted,
            outline = Muted, outlineVariant = Rule, error = Rust, inverseSurface = Ink,
            inverseOnSurface = Paper
        ),
        typography = type, content = content
    )
}
