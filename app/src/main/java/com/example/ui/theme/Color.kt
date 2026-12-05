package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Fixed Button & Icon Palette (same dark-on-light / light-on-lightest style across themes):
// - Numbers: lighter slate on lightest pure white background
// - Operators (+, −, ×, ÷): same unified dark ink on light sky background
// - Cut button: dark red icon on light red background
// - Equals button: light green background with dark ink icon
val FixedNumberKeyBackground = Color(0xFFFFFFFF)    // Litest white
val FixedNumberKeyContent = Color(0xFF4B586B)       // Lite slate relative to dark symbols

val FixedOperatorKeyBackground = Color(0xFFD1E3FB)  // Unified light sky background
val FixedOperatorKeyContent = Color(0xFF0D1522)     // Unified dark ink icon

val FixedEqualsKeyBackground = Color(0xFFB7F0C8)    // Light green
val FixedEqualsKeyContent = Color(0xFF0A2914)       // Dark ink

val FixedCutKeyBackground = Color(0xFFFFCDD2)       // Light red
val FixedCutKeyContent = Color(0xFF8E0000)          // Dark red

// Light Background & Display Palette
val LightScreenBackground = Color(0xFFEFF3F8)
val LightDisplaySurfaceTop = Color(0xFFE9EFF7)
val LightDisplaySurfaceBottom = Color(0xFFE1E9F4)
val LightHistorySubtitle = Color(0xFF64748B)
val LightExpressionText = Color(0xFF263244)
val LightResultText = Color(0xFF0D1522)
val LightHistorySheetSurface = Color(0xFFF8FAFD)
val LightHistoryItemSurface = Color(0xFFFFFFFF)
val LightErrorText = Color(0xFFB3261E)
val LightDividerSubtle = Color(0xFFD6DFEB)

// Dark Background & Display Palette
val DarkScreenBackground = Color(0xFF0F131A)
val DarkDisplaySurfaceTop = Color(0xFF19202B)
val DarkDisplaySurfaceBottom = Color(0xFF141A24)
val DarkHistorySubtitle = Color(0xFF94A3B8)
val DarkExpressionText = Color(0xFFCBD5E1)
val DarkResultText = Color(0xFFF8FAFC)
val DarkHistorySheetSurface = Color(0xFF161C26)
val DarkHistoryItemSurface = Color(0xFF202836)
val DarkErrorText = Color(0xFFF2B8B5)
val DarkDividerSubtle = Color(0xFF2B3444)
