package com.alejandroroca.playzy.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// 1. Configuramos el esquema oscuro (El alma de PlayZy)
private val DarkColorScheme = darkColorScheme(
    primary = NeonPurple,        // El morado neón para botones y resaltados
    secondary = VividPurple,     // Un morado más oscuro para detalles
    tertiary = NeonPurple,       // Lo mantenemos en la gama
    background = DeepBlack,      // El fondo de la pantalla (negro puro)
    surface = SurfaceDark,       // El fondo de los campos de texto y tarjetas
    onPrimary = DeepBlack,       // Texto negro sobre botones morados (contraste pro)
    onBackground = TextWhite,    // Texto blanco/gris sobre fondo negro
    onSurface = TextWhite        // Texto blanco sobre campos de texto
)

// 2. Configuramos el esquema claro (Para que no sea una caca si el móvil no está en modo noche)
private val LightColorScheme = lightColorScheme(
    primary = VividPurple,
    secondary = NeonPurple,
    tertiary = VividPurple,
    background = Color.White,
    surface = Color(0xFFF2F2F2),
    onPrimary = Color.White,
    onBackground = DeepBlack,
    onSurface = DeepBlack
)

@Composable
fun PlayZyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Cambiamos dynamicColor a FALSE para que siempre use NUESTROS colores morados 🌹💀🙏
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}