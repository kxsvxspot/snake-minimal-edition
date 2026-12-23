package com.snakeminimal.edition.ui.theme

import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import com.snakeminimal.edition.domain.ThemeOption

// primary = serpiente y acciones; tertiary = comida; surfaceVariant = tablero.
private val LightColors = lightColorScheme(
    primary = Color(0xFF1F2421),
    onPrimary = Color(0xFFF7F5F0),
    secondaryContainer = Color(0xFFE4E0D7),
    onSecondaryContainer = Color(0xFF1F2421),
    tertiary = Color(0xFFC0582F),
    background = Color(0xFFF7F5F0),
    onBackground = Color(0xFF1F2421),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F2421),
    surfaceVariant = Color(0xFFECE9E1),
    onSurfaceVariant = Color(0xFF64675F),
    outline = Color(0xFFCBC7BC),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE8E6E1),
    onPrimary = Color(0xFF141516),
    secondaryContainer = Color(0xFF2A2C2E),
    onSecondaryContainer = Color(0xFFE8E6E1),
    tertiary = Color(0xFF8FBF9F),
    background = Color(0xFF101112),
    onBackground = Color(0xFFE8E6E1),
    surface = Color(0xFF1B1D1F),
    onSurface = Color(0xFFE8E6E1),
    surfaceVariant = Color(0xFF191B1D),
    onSurfaceVariant = Color(0xFF9A9C98),
    outline = Color(0xFF3A3D40),
)

private val BurgundyColors = darkColorScheme(
    primary = Color(0xFFF6E9E4),
    onPrimary = Color(0xFF3A0B17),
    secondaryContainer = Color(0xFF5C1A2C),
    onSecondaryContainer = Color(0xFFF6E9E4),
    tertiary = Color(0xFFE0A96D),
    background = Color(0xFF2B0812),
    onBackground = Color(0xFFF6E9E4),
    surface = Color(0xFF45101F),
    onSurface = Color(0xFFF6E9E4),
    surfaceVariant = Color(0xFF3A0D1A),
    onSurfaceVariant = Color(0xFFC9A5A9),
    outline = Color(0xFF7A3346),
)

private fun colorsFor(option: ThemeOption): ColorScheme = when (option) {
    ThemeOption.LIGHT -> LightColors
    ThemeOption.DARK -> DarkColors
    ThemeOption.BURGUNDY -> BurgundyColors
}

@Composable
fun SnakeTheme(option: ThemeOption, content: @Composable () -> Unit) {
    val activity = LocalActivity.current as? ComponentActivity
    LaunchedEffect(option, activity) {
        val transparent = AndroidColor.TRANSPARENT
        val style = if (option == ThemeOption.LIGHT) {
            SystemBarStyle.light(transparent, transparent)
        } else {
            SystemBarStyle.dark(transparent)
        }
        activity?.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
    MaterialTheme(colorScheme = colorsFor(option), content = content)
}
