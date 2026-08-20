package com.shahriyar.nirmol.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NirmolScheme = darkColorScheme(
    primary = Amber,
    onPrimary = Ink,
    primaryContainer = AmberDim,
    onPrimaryContainer = Chalk,
    secondary = Teal,
    onSecondary = Ink,
    tertiary = Lilac,
    onTertiary = Ink,
    background = Ink,
    onBackground = Chalk,
    surface = Slate,
    onSurface = Chalk,
    surfaceVariant = SlateHigh,
    onSurfaceVariant = Muted,
    outline = SlateEdge,
    outlineVariant = SlateEdge,
    error = Ember,
    onError = Ink
)

/**
 * Dark only, on purpose. The whole interface is one lit dial on a dark chassis;
 * a light variant would make the amber readout meaningless.
 */
@Composable
fun NirmolTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NirmolScheme,
        typography = NirmolTypography,
        content = content
    )
}
