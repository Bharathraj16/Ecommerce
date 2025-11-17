package com.example.ecommerce.ui.theme

import androidx.compose.ui.graphics.Color

/* ────────────────────────
   PRIMARY – Pure Black / White
   ──────────────────────── */
val Black          = Color(0xFF000000)
val White          = Color(0xFFFFFFFF)

/* ────────────────────────
   SURFACE / BACKGROUND
   ──────────────────────── */
val SurfaceLight   = Color(0xFFFAFAFA)   // very light gray
val SurfaceDark    = Color(0xFF121212)   // deep black‑gray

/* ────────────────────────
   ON‑SURFACE (text / icons)
   ──────────────────────── */
val OnSurfaceLight = Color(0xFF212121)   // dark gray for light mode
val OnSurfaceDark  = Color(0xFFE0E0E0)   // light gray for dark mode

/* ────────────────────────
   ACCENT – Subtle Red (optional)
   ──────────────────────── */
val AccentRed      = Color(0xFFE53935)   // vibrant red for CTA
val AccentRedDark  = Color(0xFFBF360C)

/* ────────────────────────
   ERROR
   ──────────────────────── */
val Error          = Color(0xFFB00020)

/* ────────────────────────
   MATERIAL 3 COLOR SCHEME
   ──────────────────────── */
val md_theme_light_primary       = Black
val md_theme_light_onPrimary     = White
val md_theme_light_primaryContainer = Color(0xFFE0E0E0)
val md_theme_light_onPrimaryContainer = Black

val md_theme_light_secondary     = Color(0xFF424242)
val md_theme_light_onSecondary   = White
val md_theme_light_secondaryContainer = Color(0xFFBDBDBD)
val md_theme_light_onSecondaryContainer = Black

val md_theme_light_surface       = SurfaceLight
val md_theme_light_onSurface     = OnSurfaceLight
val md_theme_light_error         = Error

val md_theme_dark_primary        = White
val md_theme_dark_onPrimary      = Black
val md_theme_dark_primaryContainer = Color(0xFF424242)
val md_theme_dark_onPrimaryContainer = White

val md_theme_dark_secondary      = Color(0xFFBDBDBD)
val md_theme_dark_onSecondary    = Black
val md_theme_dark_secondaryContainer = Color(0xFF616161)
val md_theme_dark_onSecondaryContainer = White

val md_theme_dark_surface        = SurfaceDark
val md_theme_dark_onSurface      = OnSurfaceDark
val md_theme_dark_error          = Error