package com.example.bookdiscovery.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val LightColors = lightColorScheme(
    primary = Color(0xFF004644),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1D5E5C),
    onPrimaryContainer = Color(0xFF98D5D2),
    secondary = Color(0xFF9A452D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFF9476),
    onSecondaryContainer = Color(0xFF772B15),
    tertiary = Color(0xFF5F321B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF7B4830),
    onTertiaryContainer = Color(0xFFFFBA9C),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFFEF9F1),
    onBackground = Color(0xFF1D1B17),
    surface = Color(0xFFFEF9F1),
    surfaceDim = Color(0xFFDED9D2),
    surfaceBright = Color(0xFFFEF9F1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F3EB),
    surfaceContainer = Color(0xFFF2EDE6),
    surfaceContainerHigh = Color(0xFFECE7E0),
    surfaceContainerHighest = Color(0xFFE7E2DA),
    onSurface = Color(0xFF1D1B17),
    surfaceVariant = Color(0xFFDBE4E3),
    onSurfaceVariant = Color(0xFF3F4948),
    outline = Color(0xFF6F7978),
    outlineVariant = Color(0xFFBFC8C7),
    inverseSurface = Color(0xFF32302B),
    inverseOnSurface = Color(0xFFF5F0E8),
    inversePrimary = Color(0xFF94D2CF),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF94D2CF),
    onPrimary = Color(0xFF003736),
    primaryContainer = Color(0xFF1D5E5C),
    onPrimaryContainer = Color(0xFF98D5D2),
    secondary = Color(0xFFFFB5A0),
    onSecondary = Color(0xFF5D1804),
    secondaryContainer = Color(0xFF7B2E18),
    onSecondaryContainer = Color(0xFFFF9B7F),
    tertiary = Color(0xFFFCB798),
    onTertiary = Color(0xFF4F250F),
    tertiaryContainer = Color(0xFF7B4830),
    onTertiaryContainer = Color(0xFFFFBA9C),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF14130F),
    onBackground = Color(0xFFE7E2DA),
    surface = Color(0xFF14130F),
    surfaceDim = Color(0xFF14130F),
    surfaceBright = Color(0xFF3B3934),
    surfaceContainerLowest = Color(0xFF0F0E0A),
    surfaceContainerLow = Color(0xFF1D1B17),
    surfaceContainer = Color(0xFF21201B),
    surfaceContainerHigh = Color(0xFF2B2A25),
    surfaceContainerHighest = Color(0xFF363530),
    onSurface = Color(0xFFE7E2DA),
    surfaceVariant = Color(0xFF3F4948),
    onSurfaceVariant = Color(0xFFBFC8C7),
    outline = Color(0xFF899392),
    outlineVariant = Color(0xFF3F4948),
    inverseSurface = Color(0xFFE7E2DA),
    inverseOnSurface = Color(0xFF32302B),
    inversePrimary = Color(0xFF296866),
)

// Sucesso (chip "Lido") — fora do ColorScheme do Material 3
val SuccessContainerLight = Color(0xFF9EF6B0)
val OnSuccessContainerLight = Color(0xFF00210B)
val SuccessContainerDark = Color(0xFF005226)
val OnSuccessContainerDark = Color(0xFF9EF6B0)