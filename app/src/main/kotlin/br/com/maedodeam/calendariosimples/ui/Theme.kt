package br.com.maedodeam.calendariosimples.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Cores semânticas do calendário, além do esquema Material. */
@Immutable
data class CalendarColors(
    /** Domingos e feriados. */
    val holiday: Color,
    /** Pontos facultativos. */
    val optional: Color,
    /** Datas comemorativas. */
    val commemorative: Color,
    /** Texto secundário discreto. */
    val muted: Color,
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F1F1F),
    onPrimary = Color.White,
    secondary = Color(0xFF5E5E5E),
    background = Color(0xFFFCFCFC),
    onBackground = Color(0xFF1B1B1B),
    surface = Color(0xFFFCFCFC),
    onSurface = Color(0xFF1B1B1B),
    surfaceVariant = Color(0xFFEDEDED),
    onSurfaceVariant = Color(0xFF4A4A4A),
    surfaceContainerHigh = Color(0xFFF1F1F1),
    outline = Color(0xFF8A8A8A),
    outlineVariant = Color(0xFFDADADA),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE8E8E8),
    onPrimary = Color(0xFF121212),
    secondary = Color(0xFFB5B5B5),
    background = Color(0xFF121212),
    onBackground = Color(0xFFE6E6E6),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFE6E6E6),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFC4C4C4),
    surfaceContainerHigh = Color(0xFF232323),
    outline = Color(0xFF8F8F8F),
    outlineVariant = Color(0xFF3A3A3A),
)

private val LightCalendar = CalendarColors(
    holiday = Color(0xFFC62828),
    optional = Color(0xFF8A5300),
    commemorative = Color(0xFF5E5E5E),
    muted = Color(0xFF6B6B6B),
)

private val DarkCalendar = CalendarColors(
    holiday = Color(0xFFFF8A80),
    optional = Color(0xFFE6B35C),
    commemorative = Color(0xFFB0B0B0),
    muted = Color(0xFFA6A6A6),
)

val LocalCalendarColors = staticCompositionLocalOf { LightCalendar }

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalCalendarColors provides if (dark) DarkCalendar else LightCalendar) {
        MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
    }
}
