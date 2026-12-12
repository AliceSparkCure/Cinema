package com.example.cinema.lab38.ui.theme

import androidx.compose.ui.graphics.Color

val Purple      = Color(0xFFAF5FAF)
val PurpleBlue  = Color(0xFF8787D7)
val TealMuted   = Color(0xFF87AFAF)
val LightTeal   = Color(0xFFAFD7D7)
val GreenLight  = Color(0xFFAFD7AF)
val GrayLight   = Color(0xFFBCBCBC)

val BgLight      = Color(0xFFF7F3F7)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurface    = Color(0xFF1C1B1F)
val OnPrimary    = Color(0xFFFFFFFF)

fun posterColor(movieId: Long): Color = when ((movieId % 6).toInt()) {
    0 -> Purple
    1 -> PurpleBlue
    2 -> TealMuted
    3 -> LightTeal
    4 -> GreenLight
    else -> GrayLight
}