package br.com.minhasfinancas.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Paleta base do Material 3, fixa (D-004). Cor dinâmica desligada.
val Primary = Color(0xFF6750A4)
val Secondary = Color(0xFF625B71)
val Tertiary = Color(0xFF7D5260)
val PrimaryDark = Color(0xFFD0BCFF)
val SecondaryDark = Color(0xFFCCC2DC)
val TertiaryDark = Color(0xFFEFB8C8)

val LightColors = lightColorScheme(
    primary = Primary,
    secondary = Secondary,
    tertiary = Tertiary,
)

val DarkColors = darkColorScheme(
    primary = PrimaryDark,
    secondary = SecondaryDark,
    tertiary = TertiaryDark,
)
