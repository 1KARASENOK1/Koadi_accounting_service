package com.example.koadiaccountingservice.ui.theme

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

private val WarehouseColorScheme = lightColorScheme(
    primary = WarehouseGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E5D8),
    onPrimaryContainer = WarehouseGreenDark,
    background = WarehouseBackground,
    onBackground = WarehouseTextPrimary,
    surface = WarehouseSurface,
    onSurface = WarehouseTextPrimary,
    surfaceVariant = WarehouseQuantityChip,
    onSurfaceVariant = WarehouseTextSecondary,
    error = WarehouseError,
    onError = Color.White,
    outline = Color(0xFFD0CFC9),
)

@Composable
fun KoadiAccountingServiceTheme(
    content: @Composable () -> Unit
) {
    val selectionColors = remember {
        TextSelectionColors(
            handleColor = WarehouseGreen,
            backgroundColor = WarehouseGreen.copy(alpha = 0.22f),
        )
    }
    CompositionLocalProvider(LocalTextSelectionColors provides selectionColors) {
        MaterialTheme(
            colorScheme = WarehouseColorScheme,
            typography = Typography,
            content = content
        )
    }
}