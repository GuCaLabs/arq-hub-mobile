package br.com.gucalabs.arqhub.core.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

@Immutable
data class AppShapes(
    val r1: RoundedCornerShape = RoundedCornerShape(4.dp),
    val r2: RoundedCornerShape = RoundedCornerShape(8.dp),
    val r3: RoundedCornerShape = RoundedCornerShape(12.dp),
    val r4: RoundedCornerShape = RoundedCornerShape(16.dp),
    val r5: RoundedCornerShape = RoundedCornerShape(20.dp),
)

val LocalAppShapes = staticCompositionLocalOf { AppShapes() }
